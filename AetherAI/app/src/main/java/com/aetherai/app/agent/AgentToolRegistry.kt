package com.aetherai.app.agent

import kotlinx.coroutines.CancellationException

enum class AgentActionRisk { READ_ONLY, LOCAL_WRITE, EXTERNAL_WRITE, DESTRUCTIVE, FINANCIAL }
enum class AgentToolAvailability { AVAILABLE, NEEDS_CONNECTION, NEEDS_PERMISSION, NEEDS_IMPLEMENTATION, BLOCKED }
enum class AgentArgumentType { STRING, BOOLEAN, NUMBER }
enum class AgentToolResultStatus { SUCCEEDED, NEEDS_APPROVAL, UNAVAILABLE, INVALID_ARGUMENTS, FAILED }

data class AgentToolSpec(
    val name: String,
    val description: String,
    val argumentTypes: Map<String, AgentArgumentType> = emptyMap(),
    val requiredArguments: Set<String> = emptySet(),
    val risk: AgentActionRisk = AgentActionRisk.READ_ONLY,
    val availability: AgentToolAvailability = AgentToolAvailability.NEEDS_IMPLEMENTATION,
    val capabilityTags: Set<String> = emptySet(),
    val capabilityRequirements: List<AgentCapabilityRequirement> = emptyList(),
    val targetArgument: String? = null,
    val destinationArgument: String? = null,
    val estimatedCostMicros: Long? = null,
    val cost: CapabilityCost = when {
        estimatedCostMicros == null -> CapabilityCost.UNKNOWN
        estimatedCostMicros > 0L -> CapabilityCost.PAID
        else -> CapabilityCost.FREE
    },
    val requiredConnections: Set<String> = emptySet(),
    val requiredPermissions: Set<String> = emptySet(),
    val stringArgumentAllowlist: Map<String, Set<String>> = emptyMap(),
    val numericArgumentRanges: Map<String, ClosedFloatingPointRange<Double>> = emptyMap(),
    val argumentMaxLengths: Map<String, Int> = emptyMap(),
    val approvalPreviewArguments: List<String> = emptyList()
) {
    init {
        require(name.matches(Regex("[a-z][a-z0-9_.-]{1,63}"))) { "Tool names must be stable lowercase identifiers." }
        require(description.isNotBlank()) { "Tool descriptions cannot be blank." }
        require(AgentCapabilityPolicy.validate(capabilityRequirements).decision != AgentCapabilityDecision.DENY_INVALID_REQUIREMENT) { "Tool capability requirements must be narrow and justified." }
        require(requiredArguments.all { it in argumentTypes }) { "Every required argument must have a declared type." }
        require(targetArgument == null || (targetArgument in argumentTypes && targetArgument in requiredArguments)) {
            "A target argument must be declared and required."
        }
        require(destinationArgument == null || (destinationArgument in argumentTypes && destinationArgument in requiredArguments)) {
            "A destination argument must be declared and required."
        }
        require(risk != AgentActionRisk.READ_ONLY || destinationArgument == null) {
            "Read-only tools must validate public destinations inside their handler; approval grants are reserved for consequential actions."
        }
        require(estimatedCostMicros == null || estimatedCostMicros >= 0L) { "Estimated action cost cannot be negative." }
        require(stringArgumentAllowlist.keys.all { argumentTypes[it] == AgentArgumentType.STRING }) { "String allowlists must target declared string arguments." }
        require(numericArgumentRanges.keys.all { argumentTypes[it] == AgentArgumentType.NUMBER }) { "Numeric ranges must target declared numeric arguments." }
        require(argumentMaxLengths.all { (key, limit) -> argumentTypes[key] == AgentArgumentType.STRING && limit in 1..16_384 }) { "Argument string limits must be bounded and target string arguments." }
        require(stringArgumentAllowlist.values.all { it.isNotEmpty() && it.all { value -> value.length <= 16_384 } }) { "String allowlists must contain bounded values." }
        require(numericArgumentRanges.values.all { it.start.isFinite() && it.endInclusive.isFinite() && it.start <= it.endInclusive }) { "Numeric ranges must be finite and ordered." }
        if (risk in setOf(AgentActionRisk.LOCAL_WRITE, AgentActionRisk.EXTERNAL_WRITE, AgentActionRisk.DESTRUCTIVE, AgentActionRisk.FINANCIAL)) {
            require(!targetArgument.isNullOrBlank()) { "Consequential tools must declare the target argument shown to the owner." }
        }
        if (risk == AgentActionRisk.EXTERNAL_WRITE || risk == AgentActionRisk.FINANCIAL) {
            require(!destinationArgument.isNullOrBlank()) { "External actions must declare the destination argument shown to the owner." }
        }
        if (risk == AgentActionRisk.FINANCIAL) {
            require(estimatedCostMicros != null) { "Financial actions must declare an estimated cost." }
        }
    }
    val requiresApproval: Boolean
        get() = risk in setOf(AgentActionRisk.LOCAL_WRITE, AgentActionRisk.EXTERNAL_WRITE, AgentActionRisk.DESTRUCTIVE, AgentActionRisk.FINANCIAL)
}

data class AgentToolResult(
    val status: AgentToolResultStatus,
    val message: String,
    val output: Map<String, Any?> = emptyMap(),
    val outputProvenance: Map<String, AgentDataProvenanceDescriptor> = emptyMap()
)

fun interface AgentToolHandler {
    suspend fun execute(arguments: Map<String, Any?>): AgentToolResult
}

/** App-owned execution gate. Model output is an untrusted request, never authority. */
class AgentToolRegistry(
    private val guestSessionManager: GuestSessionManager,
    private val approvalGrantManager: AgentApprovalGrantManager,
    private val provenanceLedger: AgentProvenanceLedger = AgentProvenanceLedger(),
    private val envelopeFactory: AgentActionAuthorizationEnvelopeFactory = AgentActionAuthorizationEnvelopeFactory(),
    private val authorizationPolicy: AgentActionAuthorizationPolicy = AgentActionAuthorizationPolicy(),
    private val isPaidUseAuthorized: (String) -> Boolean = { false },
    private val hasCapabilityGrant: (String, String) -> Boolean = { _, _ -> false },
    private val isOwnerSessionActive: (String) -> Boolean
) {
    private data class Registration(val spec: AgentToolSpec, val handler: AgentToolHandler?)
    private val registrations = linkedMapOf<String, Registration>()

    @Synchronized
    fun register(spec: AgentToolSpec, handler: AgentToolHandler? = null) {
        require(!registrations.containsKey(spec.name)) { "Tool '${spec.name}' is already registered." }
        registrations[spec.name] = Registration(spec, handler)
    }

    @Synchronized
    fun updateAvailability(name: String, availability: AgentToolAvailability) {
        val current = registrations[name] ?: throw IllegalArgumentException("Unknown tool '$name'.")
        registrations[name] = current.copy(spec = current.spec.copy(availability = availability))
    }

    @Synchronized fun listTools(): List<AgentToolSpec> = registrations.values.map { it.spec }
    @Synchronized fun find(name: String): AgentToolSpec? = registrations[name]?.spec
    @Synchronized fun isExecutable(name: String): Boolean {
        val registration = registrations[name] ?: return false
        return registration.spec.availability == AgentToolAvailability.AVAILABLE && registration.handler != null &&
            registration.spec.capabilityRequirements.isEmpty()
    }

    @Synchronized fun isExecutableForOwner(name: String, ownerSessionId: String): Boolean {
        val registration = registrations[name] ?: return false
        val spec = registration.spec
        if (spec.availability != AgentToolAvailability.AVAILABLE || registration.handler == null) return false
        if (ownerSessionId.isBlank() || !isOwnerSessionActive(ownerSessionId)) return false
        if (spec.capabilityRequirements.isEmpty()) return true
        return AgentCapabilityPolicy.evaluate(spec.capabilityRequirements) { scope ->
            hasCapabilityGrant(ownerSessionId, scope)
        }.decision == AgentCapabilityDecision.GRANTED
    }

    @Synchronized
    fun capabilityCatalog(): List<CapabilityDescriptor> = registrations.values.map { registration ->
        val spec = registration.spec
        val state = when {
            spec.availability == AgentToolAvailability.AVAILABLE && registration.handler != null -> CapabilityState.READY
            spec.availability == AgentToolAvailability.AVAILABLE -> CapabilityState.NEEDS_IMPLEMENTATION
            spec.availability == AgentToolAvailability.NEEDS_CONNECTION -> CapabilityState.NEEDS_CONNECTION
            spec.availability == AgentToolAvailability.NEEDS_PERMISSION -> CapabilityState.NEEDS_PERMISSION
            spec.availability == AgentToolAvailability.NEEDS_IMPLEMENTATION -> CapabilityState.NEEDS_IMPLEMENTATION
            spec.availability == AgentToolAvailability.BLOCKED -> CapabilityState.BLOCKED_BY_POLICY_OR_LAW
            else -> CapabilityState.NEEDS_IMPLEMENTATION
        }
        CapabilityDescriptor(
            id = spec.name,
            title = spec.name,
            description = spec.description,
            tags = spec.capabilityTags.ifEmpty { setOf("tool") },
            state = state,
            risk = when (spec.risk) {
                AgentActionRisk.READ_ONLY -> CapabilityRisk.READ_ONLY
                AgentActionRisk.LOCAL_WRITE -> CapabilityRisk.LOCAL_WRITE
                AgentActionRisk.EXTERNAL_WRITE -> CapabilityRisk.EXTERNAL_WRITE
                AgentActionRisk.DESTRUCTIVE -> CapabilityRisk.DESTRUCTIVE
                AgentActionRisk.FINANCIAL -> CapabilityRisk.FINANCIAL
            },
            cost = spec.cost,
            requiredConnections = spec.requiredConnections,
            requiredPermissions = spec.requiredPermissions
        )
    }

    fun resolveCapability(requirement: CapabilityRequirement): CapabilityResolution =
        CapabilityGapAnalyzer().analyze(requirement, capabilityCatalog())

    fun resolveToolCapability(spec: AgentToolSpec, ownerSessionId: String? = null): CapabilityResolution {
        val exactDescriptor = capabilityCatalog().filter { it.id == spec.name }
        return CapabilityGapAnalyzer().analyze(CapabilityRequirement(
            id = "tool.${spec.name}",
            goal = spec.description,
            tags = spec.capabilityTags.ifEmpty { setOf("tool") },
            paidUseAuthorized = ownerSessionId?.takeIf { it.isNotBlank() }?.let(isPaidUseAuthorized) ?: false
        ), exactDescriptor)
    }

    fun validateArgumentsFor(name: String, arguments: Map<String, Any?>): List<String> {
        val spec = find(name) ?: return listOf("Tool '$name' is not registered.")
        return validateArguments(spec, arguments)
    }

    fun hasValidApprovalMetadata(name: String, arguments: Map<String, Any?>): Boolean {
        val registration = synchronized(this) { registrations[name] } ?: return false
        val spec = registration.spec
        if (!spec.requiresApproval || spec.availability != AgentToolAvailability.AVAILABLE || registration.handler == null) return false
        if (validateArguments(spec, arguments).isNotEmpty()) return false
        if (spec.targetArgument.isNullOrBlank() || (arguments[spec.targetArgument] as? String).isNullOrBlank()) return false
        if ((spec.risk == AgentActionRisk.EXTERNAL_WRITE || spec.risk == AgentActionRisk.FINANCIAL) &&
            (spec.destinationArgument.isNullOrBlank() || (arguments[spec.destinationArgument] as? String).isNullOrBlank())) return false
        if (spec.risk == AgentActionRisk.FINANCIAL && spec.estimatedCostMicros == null) return false
        return true
    }

    fun createApprovalRequest(
        name: String,
        arguments: Map<String, Any?>,
        taskId: String,
        stepId: String,
        ownerSessionId: String,
        intent: String
    ): AgentApprovalRequest? {
        val registration = synchronized(this) { registrations[name] } ?: return null
        val spec = registration.spec
        if (!spec.requiresApproval || spec.availability != AgentToolAvailability.AVAILABLE || registration.handler == null) return null
        if (validateArguments(spec, arguments).isNotEmpty() || !isOwnerSessionActive(ownerSessionId)) return null
        val envelope = createEnvelope(spec, arguments, taskId, stepId, intent, ownerSessionId) ?: return null
        val decision = authorizationPolicy.evaluate(
            envelope,
            ownerSessionActive = isOwnerSessionActive(ownerSessionId),
            guestSessionActive = guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision != GuestDecision.NO_ACTIVE_SESSION,
            paidUseAuthorized = isPaidUseAuthorized(ownerSessionId)
        )
        if (decision != AgentActionAuthorizationDecision.REQUIRE_OWNER_APPROVAL) return null
        return envelope.toApprovalRequest(taskId, stepId, name, spec.risk)
    }

    fun recordVerifiedOutputProvenance(taskId: String, output: Map<String, Any?>, provenance: Map<String, AgentDataProvenanceDescriptor>) {
        provenanceLedger.recordVerifiedOutputs(taskId, output, provenance)
    }

    fun clearTaskProvenance(taskId: String) { provenanceLedger.clear(taskId) }

    private fun createEnvelope(
        spec: AgentToolSpec,
        arguments: Map<String, Any?>,
        taskId: String,
        stepId: String,
        intent: String,
        ownerSessionId: String
    ): AgentActionAuthorizationEnvelope? = envelopeFactory.create(
        taskId, stepId, intent, spec, arguments,
        provenanceLedger.resolveArguments(taskId, arguments),
        isPaidUseAuthorized(ownerSessionId)
    )

    private fun AgentActionAuthorizationEnvelope.toApprovalRequest(
        taskId: String, stepId: String, toolName: String, risk: AgentActionRisk
    ) = AgentApprovalRequest(
        taskId, stepId, toolName, argumentsSha256, risk, envelopeSha256, intentSha256,
        target, destination, provenance, estimatedCostMicros, createdAtMillis, expiresAtMillis, paidUseAuthorized, approvalPreview
    )

    suspend fun execute(
        name: String,
        arguments: Map<String, Any?>,
        ownerSessionId: String,
        taskId: String = "manual",
        stepId: String = "step-1",
        approvalGrant: AgentApprovalGrant? = null,
        intent: String = "Manual action"
    ): AgentToolResult {
        if (ownerSessionId.isBlank() || !isOwnerSessionActive(ownerSessionId)) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "An authenticated owner session is required before agent tools can execute.")
        }
        val guestDecision = guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision
        if (guestDecision != GuestDecision.NO_ACTIVE_SESSION) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Agent tools are unavailable during temporary guest sessions.")
        }
        val registration = synchronized(this) { registrations[name] }
            ?: return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Tool '$name' is not registered.")
        val spec = registration.spec
        if (spec.availability != AgentToolAvailability.AVAILABLE || registration.handler == null) {
            val reason = when (spec.availability) {
                AgentToolAvailability.NEEDS_CONNECTION -> "This tool needs an account connection."
                AgentToolAvailability.NEEDS_PERMISSION -> "This tool needs additional permission."
                AgentToolAvailability.NEEDS_IMPLEMENTATION -> "This capability has not been implemented yet."
                AgentToolAvailability.BLOCKED -> "This tool is blocked by its safety or availability policy."
                AgentToolAvailability.AVAILABLE -> "No trusted app handler is registered for this tool."
            }
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, reason)
        }
        if (spec.cost in setOf(CapabilityCost.PAID, CapabilityCost.UNKNOWN) && !isPaidUseAuthorized(ownerSessionId)) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Paid or unpriced tool use requires explicit owner authorization.")
        }
        val capabilityEvaluation = AgentCapabilityPolicy.evaluate(spec.capabilityRequirements) { scope ->
            hasCapabilityGrant(ownerSessionId, scope)
        }
        if (capabilityEvaluation.decision == AgentCapabilityDecision.DENY_INVALID_REQUIREMENT) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The tool declares an invalid capability requirement.")
        }
        if (capabilityEvaluation.decision == AgentCapabilityDecision.NEEDS_OWNER_PERMISSION) {
            return AgentToolResult(
                AgentToolResultStatus.UNAVAILABLE,
                "Owner permission required: ${capabilityEvaluation.missingScopes.joinToString(", ")}."
            )
        }
        val errors = validateArguments(spec, arguments)
        if (errors.isNotEmpty()) return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, errors.joinToString(" "))
        val envelope = createEnvelope(spec, arguments, taskId, stepId, intent, ownerSessionId)
            ?: return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "The action could not be bound to a complete authorization envelope.")
        val decision = authorizationPolicy.evaluate(
            envelope,
            ownerSessionActive = isOwnerSessionActive(ownerSessionId),
            guestSessionActive = guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision != GuestDecision.NO_ACTIVE_SESSION,
            paidUseAuthorized = isPaidUseAuthorized(ownerSessionId)
        )
        if (decision == AgentActionAuthorizationDecision.DENY) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The action failed the host authorization policy.")
        }
        if (decision == AgentActionAuthorizationDecision.REQUIRE_OWNER_APPROVAL) {
            val request = envelope.toApprovalRequest(taskId, stepId, name, spec.risk)
            if (!approvalGrantManager.consume(approvalGrant, request, ownerSessionId)) {
                return AgentToolResult(AgentToolResultStatus.NEEDS_APPROVAL, "Owner approval for this exact intent, target, destination and data provenance is required before '${spec.name}' can execute.")
            }
        }
        if (!isOwnerSessionActive(ownerSessionId)) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The owner session ended before this tool could execute.")
        }
        val latestRegistration = synchronized(this) { registrations[name] }
        if (latestRegistration !== registration || latestRegistration.spec.availability != AgentToolAvailability.AVAILABLE ||
            latestRegistration.handler == null || !isOwnerSessionActive(ownerSessionId)) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Tool availability or owner authorization changed before dispatch.")
        }
        val finalCapabilityEvaluation = AgentCapabilityPolicy.evaluate(latestRegistration.spec.capabilityRequirements) { scope ->
            hasCapabilityGrant(ownerSessionId, scope)
        }
        if (finalCapabilityEvaluation.decision != AgentCapabilityDecision.GRANTED) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Required owner permission is no longer available.")
        }
        if (latestRegistration.spec.cost in setOf(CapabilityCost.PAID, CapabilityCost.UNKNOWN) &&
            !isPaidUseAuthorized(ownerSessionId)) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Paid or unpriced tool use is no longer authorized.")
        }
        return try {
            // Handlers MUST revalidate live Android/account permissions immediately at the side-effect boundary.
            latestRegistration.handler.execute(arguments)
        } catch (_: CancellationException) {
            // Preserve cancellation semantics without leaking exception text from a handler.
            throw CancellationException("Tool execution cancelled.")
        } catch (_: Exception) {
            AgentToolResult(AgentToolResultStatus.FAILED, "Tool execution failed. Internal error details were withheld.")
        }
    }

    private fun validateArguments(spec: AgentToolSpec, arguments: Map<String, Any?>): List<String> {
        val errors = mutableListOf<String>()
        if (arguments.size > 32) errors += "A tool call cannot contain more than 32 arguments."
        val missing = spec.requiredArguments - arguments.keys
        if (missing.isNotEmpty()) errors += "Missing required arguments: ${missing.sorted().joinToString(", ")}."
        val unknown = arguments.keys - spec.argumentTypes.keys
        if (unknown.isNotEmpty()) errors += "Unknown arguments: ${unknown.sorted().joinToString(", ")}."
        arguments.forEach { (key, value) ->
            val expected = spec.argumentTypes[key] ?: return@forEach
            val valid = when (expected) {
                AgentArgumentType.STRING -> value is String &&
                    value.length <= (spec.argumentMaxLengths[key] ?: 16_384) &&
                    (spec.stringArgumentAllowlist[key].isNullOrEmpty() || value in spec.stringArgumentAllowlist.getValue(key))
                AgentArgumentType.BOOLEAN -> value is Boolean
                AgentArgumentType.NUMBER -> value is Number && value.toDouble().isFinite() &&
                    kotlin.math.abs(value.toDouble()) <= 1.0e15 &&
                    (spec.numericArgumentRanges[key]?.let { value.toDouble() in it } ?: true)
            }
            if (!valid) errors += "Argument '$key' must be a valid ${expected.name.lowercase()} within the permitted size and range."
        }
        return errors
    }
}

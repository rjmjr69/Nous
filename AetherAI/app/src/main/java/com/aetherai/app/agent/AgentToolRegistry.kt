package com.aetherai.app.agent

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.util.UUID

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
    private val idempotencyJournal: AgentActionIdempotencyJournal? = null,
    private val idempotencyClock: () -> Long = { System.currentTimeMillis() },
    private val isOwnerSessionActive: (String) -> Boolean
) {
    private data class Registration(val spec: AgentToolSpec, val handler: AgentToolHandler?)
    private data class StepKey(val taskId: String, val stepId: String)
    private val registrations = linkedMapOf<String, Registration>()
    private val pendingActionKeys = mutableMapOf<StepKey, String>()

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
        val dataEgress = when (spec.name) {
            "nous.web_search", "nous.fetch_source_preview" -> CapabilityDataEgress.OWNER_DATA_ALLOWED
            else -> CapabilityDataEgress.LOCAL_ONLY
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
            requiredPermissions = spec.requiredPermissions,
            source = CapabilitySource.BUILT_IN_TOOL,
            publisherId = "nous",
            protocol = CapabilityProtocol.NATIVE,
            executionLocation = CapabilityExecutionLocation.DEVICE,
            dataEgress = dataEgress,
            trust = CapabilityTrust.BUILT_IN,
            supportedModalities = setOf("text")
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

    /** Metadata-only unresolved actions; the runtime applies the owner/guest access boundary. */
    suspend fun listActionsRequiringOwnerReview(): List<AgentActionOutcomeReviewItem> =
        idempotencyJournal?.listUnresolvedForOwnerReview().orEmpty()

    /** Called only after AgentTaskExecutor independently verifies a successful tool result. */
    suspend fun confirmVerifiedAction(taskId: String, stepId: String, toolName: String): Boolean {
        if (find(toolName)?.requiresApproval != true) return true
        val stepKey = StepKey(taskId, stepId)
        val key = synchronized(this) { pendingActionKeys[stepKey] } ?: return false
        val journal = idempotencyJournal ?: return false
        val record = journal.find(key) ?: return false
        if (record.toolName != toolName || record.state != AgentActionDispatchState.DISPATCH_STARTED) return false
        val confirmed = journal.transition(
            key,
            AgentActionDispatchState.DISPATCH_STARTED,
            AgentActionDispatchState.CONFIRMED_SUCCEEDED,
            maxOf(idempotencyClock(), record.updatedAtMillis)
        )
        if (confirmed) synchronized(this) { pendingActionKeys.remove(stepKey, key) }
        return confirmed
    }

    /** An invoked action whose result was not verified is never made automatically retryable. */
    suspend fun markActionOutcomeUnknown(taskId: String, stepId: String, toolName: String) {
        if (find(toolName)?.requiresApproval != true) return
        val key = synchronized(this) { pendingActionKeys.remove(StepKey(taskId, stepId)) } ?: return
        val journal = idempotencyJournal ?: return
        try {
            withContext(NonCancellable) {
                val record = journal.find(key) ?: return@withContext
                if (record.state == AgentActionDispatchState.DISPATCH_STARTED) {
                    journal.transition(
                        key,
                        AgentActionDispatchState.DISPATCH_STARTED,
                        AgentActionDispatchState.OUTCOME_UNKNOWN,
                        maxOf(idempotencyClock(), record.updatedAtMillis)
                    )
                }
            }
        } catch (_: Exception) {
            // DISPATCH_STARTED remains durable and therefore continues to block replay.
        }
    }

    private suspend fun markNotApplied(key: String, taskId: String, stepId: String) {
        val journal = idempotencyJournal ?: return
        try {
            withContext(NonCancellable) {
                val record = journal.find(key) ?: return@withContext
                if (record.state == AgentActionDispatchState.DISPATCH_STARTED) {
                    journal.transition(
                        key,
                        AgentActionDispatchState.DISPATCH_STARTED,
                        AgentActionDispatchState.CONFIRMED_NOT_APPLIED,
                        maxOf(idempotencyClock(), record.updatedAtMillis)
                    )
                }
            }
        } catch (_: Exception) {
            // If this write fails, DISPATCH_STARTED remains and blocks all future dispatch.
        } finally {
            synchronized(this) { pendingActionKeys.remove(StepKey(taskId, stepId), key) }
        }
    }

    private suspend fun markUnknown(key: String, taskId: String, stepId: String) {
        val journal = idempotencyJournal ?: return
        try {
            withContext(NonCancellable) {
                val record = journal.find(key) ?: return@withContext
                if (record.state == AgentActionDispatchState.DISPATCH_STARTED) {
                    journal.transition(
                        key,
                        AgentActionDispatchState.DISPATCH_STARTED,
                        AgentActionDispatchState.OUTCOME_UNKNOWN,
                        maxOf(idempotencyClock(), record.updatedAtMillis)
                    )
                }
            }
        } catch (_: Exception) {
            // If this write fails, DISPATCH_STARTED remains and blocks all future dispatch.
        } finally {
            synchronized(this) { pendingActionKeys.remove(StepKey(taskId, stepId), key) }
        }
    }

    private suspend fun prepareIdempotentDispatch(
        spec: AgentToolSpec,
        envelope: AgentActionAuthorizationEnvelope,
        taskId: String,
        stepId: String
    ): Pair<String?, String?> {
        val journal = idempotencyJournal
            ?: return null to "The durable action journal is unavailable; this consequential action was not dispatched."
        val fingerprint = AgentActionIdempotencyPolicy.fingerprint(
            envelope.argumentsSha256,
            envelope.envelopeSha256
        )
        val previous = journal.findLatestForStep(taskId, stepId)
        if (previous != null) {
            if (previous.toolName != spec.name || previous.requestFingerprintSha256 != fingerprint) {
                return null to "This task step already has a different action identity; owner review is required."
            }
            when (previous.state) {
                AgentActionDispatchState.PREPARED -> {
                    val marked = journal.transition(
                        previous.idempotencyKey,
                        AgentActionDispatchState.PREPARED,
                        AgentActionDispatchState.CONFIRMED_NOT_APPLIED,
                        maxOf(idempotencyClock(), previous.updatedAtMillis)
                    )
                    if (!marked) return null to "The prior action changed concurrently; no duplicate was dispatched."
                }
                AgentActionDispatchState.DISPATCH_STARTED ->
                    return null to "A prior attempt may have been dispatched; its outcome requires owner review."
                AgentActionDispatchState.CONFIRMED_SUCCEEDED ->
                    return null to "This exact task step is already confirmed complete and will not be repeated."
                AgentActionDispatchState.CONFIRMED_NOT_APPLIED -> Unit
                AgentActionDispatchState.OUTCOME_UNKNOWN ->
                    return null to "The prior action outcome is unknown; owner review is required before another attempt."
            }
        }

        val now = maxOf(1L, idempotencyClock())
        val key = UUID.randomUUID().toString()
        val record = AgentActionIdempotencyRecord(
            idempotencyKey = key,
            requestFingerprintSha256 = fingerprint,
            taskId = taskId,
            stepId = stepId,
            toolName = spec.name,
            state = AgentActionDispatchState.PREPARED,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        if (!journal.reserve(record)) {
            return null to "The action journal could not reserve this task step; no action was dispatched."
        }
        val dispatchStarted = journal.transition(
            key,
            AgentActionDispatchState.PREPARED,
            AgentActionDispatchState.DISPATCH_STARTED,
            maxOf(now, idempotencyClock())
        )
        if (!dispatchStarted) {
            withContext(NonCancellable) {
                journal.transition(
                    key,
                    AgentActionDispatchState.PREPARED,
                    AgentActionDispatchState.CONFIRMED_NOT_APPLIED,
                    maxOf(now, idempotencyClock())
                )
            }
            return null to "The action journal could not durably authorize dispatch; no action was dispatched."
        }
        synchronized(this) { pendingActionKeys[StepKey(taskId, stepId)] = key }
        return key to null
    }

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
        intent: String = "Manual action",
        preDispatchAuthorization: () -> Boolean = { true }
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
        val actionKey = if (spec.requiresApproval) {
            val prepared = try {
                prepareIdempotentDispatch(spec, envelope, taskId, stepId)
            } catch (_: Exception) {
                return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The durable action journal could not be read or updated; no action was dispatched.")
            }
            if (prepared.second != null) {
                return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, prepared.second!!)
            }
            prepared.first ?: return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The durable action journal did not authorize dispatch.")
        } else {
            null
        }

        // Recheck the owner and guest boundary after DISPATCH_STARTED is durable and immediately before handler entry.
        val finalOwnerActive = isOwnerSessionActive(ownerSessionId)
        val finalGuestInactive = guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision == GuestDecision.NO_ACTIVE_SESSION
        val finalRegistration = synchronized(this) { registrations[name] }
        val finalPermissions = AgentCapabilityPolicy.evaluate(latestRegistration.spec.capabilityRequirements) { scope ->
            hasCapabilityGrant(ownerSessionId, scope)
        }.decision == AgentCapabilityDecision.GRANTED
        val finalPaidAuthorization = latestRegistration.spec.cost !in setOf(CapabilityCost.PAID, CapabilityCost.UNKNOWN) ||
            isPaidUseAuthorized(ownerSessionId)
        val finalCallerAuthorization = try {
            preDispatchAuthorization()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
        if (!finalOwnerActive || !finalGuestInactive || finalRegistration !== registration ||
            finalRegistration.handler == null || finalRegistration.spec.availability != AgentToolAvailability.AVAILABLE ||
            !finalPermissions || !finalPaidAuthorization || !finalCallerAuthorization) {
            if (actionKey != null) markNotApplied(actionKey, taskId, stepId)
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Owner session, guest state, tool availability, permissions or caller authorization changed before dispatch; no action was executed.")
        }

        return try {
            // Handlers MUST revalidate live Android/account permissions immediately at the side-effect boundary.
            val result = latestRegistration.handler.execute(arguments)
            if (actionKey != null && result.status != AgentToolResultStatus.SUCCEEDED) {
                markUnknown(actionKey, taskId, stepId)
            }
            result
        } catch (_: CancellationException) {
            if (actionKey != null) markUnknown(actionKey, taskId, stepId)
            // Preserve cancellation semantics without leaking exception text from a handler.
            throw CancellationException("Tool execution cancelled; action outcome requires review.")
        } catch (_: Exception) {
            if (actionKey != null) markUnknown(actionKey, taskId, stepId)
            AgentToolResult(AgentToolResultStatus.FAILED, "Tool execution failed. The action outcome may require owner review.")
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

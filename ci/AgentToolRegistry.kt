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
    val capabilityTags: Set<String> = emptySet()
) {
    init {
        require(name.matches(Regex("[a-z][a-z0-9_.-]{1,63}"))) { "Tool names must be stable lowercase identifiers." }
        require(description.isNotBlank()) { "Tool descriptions cannot be blank." }
        require(requiredArguments.all { it in argumentTypes }) { "Every required argument must have a declared type." }
    }

    // All writes require an approval checkpoint until a narrower per-tool policy exists.
    val requiresApproval: Boolean
        get() = risk != AgentActionRisk.READ_ONLY
}

data class AgentToolResult(
    val status: AgentToolResultStatus,
    val message: String,
    val output: Map<String, Any?> = emptyMap()
)

/**
 * Handlers must re-check their underlying platform/account permission immediately before
 * the protected side effect. Registry-level availability is an additional gate, not a
 * substitute for the platform permission check.
 */
fun interface AgentToolHandler {
    suspend fun execute(arguments: Map<String, Any?>): AgentToolResult
}

/** App-owned execution gate. Model output is an untrusted request, never authority. */
class AgentToolRegistry {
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

    @Synchronized
    fun listTools(): List<AgentToolSpec> = registrations.values.map { it.spec }

    @Synchronized
    fun find(name: String): AgentToolSpec? = registrations[name]?.spec

    suspend fun execute(
        name: String,
        arguments: Map<String, Any?>,
        userApproved: Boolean = false
    ): AgentToolResult {
        val initial = synchronized(this) { registrations[name] }
            ?: return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Tool is not registered.")
        if (initial.spec.availability != AgentToolAvailability.AVAILABLE || initial.handler == null) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, availabilityMessage(initial.spec.availability))
        }

        val errors = validateArguments(initial.spec, arguments)
        if (errors.isNotEmpty()) {
            return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, errors.joinToString(" "))
        }
        if (initial.spec.requiresApproval && !userApproved) {
            return AgentToolResult(
                AgentToolResultStatus.NEEDS_APPROVAL,
                "Owner approval is required before this action can execute."
            )
        }

        // Re-read immediately before dispatch so a permission revocation observed during
        // validation cannot use the stale registration snapshot.
        val current = synchronized(this) { registrations[name] }
        if (current == null || current !== initial ||
            current.spec.availability != AgentToolAvailability.AVAILABLE ||
            current.handler == null
        ) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Tool availability or permission changed.")
        }

        return try {
            current.handler.execute(arguments)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Never expose internal exception messages, paths, tokens or provider details
            // to the model-facing result.
            AgentToolResult(AgentToolResultStatus.FAILED, "Tool execution failed.")
        }
    }

    private fun availabilityMessage(availability: AgentToolAvailability): String = when (availability) {
        AgentToolAvailability.NEEDS_CONNECTION -> "This tool needs an account connection."
        AgentToolAvailability.NEEDS_PERMISSION -> "This tool needs additional permission."
        AgentToolAvailability.NEEDS_IMPLEMENTATION -> "This capability has not been implemented yet."
        AgentToolAvailability.BLOCKED -> "This tool is blocked by its safety or availability policy."
        AgentToolAvailability.AVAILABLE -> "No trusted app handler is registered for this tool."
    }

    private fun validateArguments(spec: AgentToolSpec, arguments: Map<String, Any?>): List<String> {
        val errors = mutableListOf<String>()
        val missing = spec.requiredArguments - arguments.keys
        if (missing.isNotEmpty()) errors += "Missing required arguments: ${missing.sorted().joinToString(", ")}."
        val unknown = arguments.keys - spec.argumentTypes.keys
        if (unknown.isNotEmpty()) errors += "Unknown arguments: ${unknown.sorted().joinToString(", ")}."
        arguments.forEach { (key, value) ->
            val expected = spec.argumentTypes[key] ?: return@forEach
            val valid = when (expected) {
                AgentArgumentType.STRING -> value is String && value.length <= MAX_STRING_LENGTH
                AgentArgumentType.BOOLEAN -> value is Boolean
                AgentArgumentType.NUMBER -> value is Number && value.toDouble().isFinite()
            }
            if (!valid) errors += "Argument '$key' must be a valid bounded ${expected.name.lowercase()}."
        }
        return errors
    }

    private companion object {
        const val MAX_STRING_LENGTH = 16_384
    }
}

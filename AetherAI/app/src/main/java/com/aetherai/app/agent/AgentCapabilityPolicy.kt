package com.aetherai.app.agent

/** A narrow, human-readable capability required by one registered host tool. */
data class AgentCapabilityRequirement(
    val scope: String,
    val rationale: String,
    val dataSensitivity: AgentDataSensitivity = AgentDataSensitivity.UNKNOWN
)

enum class AgentCapabilityDecision { GRANTED, NEEDS_OWNER_PERMISSION, DENY_INVALID_REQUIREMENT }

data class AgentCapabilityEvaluation(
    val decision: AgentCapabilityDecision,
    val missingScopes: List<String> = emptyList(),
    val reason: String? = null
)

/** Validates least-privilege declarations and evaluates only exact owner-granted scopes. */
object AgentCapabilityPolicy {
    const val MAX_REQUIREMENTS = 16
    private val scopePattern = Regex("[a-z][a-z0-9_.-]{1,63}")
    private val forbiddenBroadScopes = setOf("all", "owner", "admin", "root", "system", "*", "device")

    fun validate(requirements: List<AgentCapabilityRequirement>): AgentCapabilityEvaluation {
        if (requirements.size > MAX_REQUIREMENTS) return AgentCapabilityEvaluation(
            AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, reason = "Too many capability requirements."
        )
        if (requirements.map { it.scope }.distinct().size != requirements.size) return AgentCapabilityEvaluation(
            AgentCapabilityDecision.DENY_INVALID_REQUIREMENT, reason = "Duplicate capability scopes are not allowed."
        )
        for (requirement in requirements) {
            val scope = requirement.scope.trim()
            if (!scopePattern.matches(scope) || scope in forbiddenBroadScopes || scope.contains("*")) {
                return AgentCapabilityEvaluation(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT,
                    reason = "Capability scope is invalid or too broad.")
            }
            if (requirement.rationale.trim().length !in 12..240) {
                return AgentCapabilityEvaluation(AgentCapabilityDecision.DENY_INVALID_REQUIREMENT,
                    reason = "Every capability needs a specific owner-facing rationale.")
            }
        }
        return AgentCapabilityEvaluation(AgentCapabilityDecision.GRANTED)
    }

    fun evaluate(
        requirements: List<AgentCapabilityRequirement>,
        hasExactOwnerGrant: (String) -> Boolean
    ): AgentCapabilityEvaluation {
        val validation = validate(requirements)
        if (validation.decision == AgentCapabilityDecision.DENY_INVALID_REQUIREMENT) return validation
        val missing = requirements.map { it.scope }.filterNot(hasExactOwnerGrant).distinct().sorted()
        return if (missing.isEmpty()) AgentCapabilityEvaluation(AgentCapabilityDecision.GRANTED)
        else AgentCapabilityEvaluation(AgentCapabilityDecision.NEEDS_OWNER_PERMISSION, missing,
            "The owner has not granted every required capability.")
    }
}

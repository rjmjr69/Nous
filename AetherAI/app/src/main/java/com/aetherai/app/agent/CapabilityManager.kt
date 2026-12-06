package com.aetherai.app.agent

/**
 * App-owned capability catalog and deterministic gap resolver.
 * This layer describes capabilities; it never executes tools or grants permissions.
 */
enum class CapabilityState {
    READY,
    DISABLED,
    NEEDS_CONNECTION,
    NEEDS_PERMISSION,
    TEMPORARILY_UNAVAILABLE,
    ALTERNATIVE_AVAILABLE,
    NEEDS_MODULE,
    NEEDS_IMPLEMENTATION,
    BLOCKED_BY_POLICY_OR_LAW,
    NOT_FEASIBLE,
    NEEDS_OWNER_DECISION
}

enum class CapabilityRisk { READ_ONLY, LOCAL_WRITE, EXTERNAL_WRITE, DESTRUCTIVE, FINANCIAL }
enum class CapabilityCost { FREE, FREE_TIER_LIMITED, PAID, UNKNOWN }

data class CapabilityDescriptor(
    val id: String,
    val title: String,
    val description: String,
    val tags: Set<String>,
    val state: CapabilityState,
    val risk: CapabilityRisk = CapabilityRisk.READ_ONLY,
    val cost: CapabilityCost = CapabilityCost.FREE,
    val requiredConnections: Set<String> = emptySet(),
    val requiredPermissions: Set<String> = emptySet(),
    val moduleId: String? = null,
    val alternativeFor: Set<String> = emptySet()
) {
    init {
        require(id.matches(Regex("[a-z][a-z0-9_.-]{1,63}")))
        require(title.isNotBlank() && description.isNotBlank())
        require(tags.none { it.isBlank() })
        require(moduleId == null || moduleId.isNotBlank())
    }
}

data class CapabilityRequirement(
    val id: String,
    val goal: String,
    val tags: Set<String>,
    val allowLimitedFreeTier: Boolean = true,
    val paidUseAuthorized: Boolean = false
) {
    init {
        require(id.isNotBlank() && goal.isNotBlank())
        require(tags.isNotEmpty() && tags.none { it.isBlank() })
    }
}

enum class CapabilityResolutionKind {
    READY,
    NEEDS_OWNER_ACTION,
    TEMPORARILY_UNAVAILABLE,
    ALTERNATIVE_AVAILABLE,
    NEEDS_MODULE,
    NEEDS_IMPLEMENTATION,
    BLOCKED,
    NOT_FEASIBLE
}

data class CapabilityResolution(
    val requirementId: String,
    val kind: CapabilityResolutionKind,
    val selected: CapabilityDescriptor? = null,
    val alternatives: List<CapabilityDescriptor> = emptyList(),
    val missingTags: Set<String> = emptySet(),
    val explanation: String
)

/** Deterministic, side-effect-free resolver. It cannot authorize paid routes or blocked tools. */
class CapabilityGapAnalyzer {
    fun analyze(
        requirement: CapabilityRequirement,
        catalog: Collection<CapabilityDescriptor>
    ): CapabilityResolution {
        val relevant = catalog
            .map { it to it.tags.intersect(requirement.tags).size }
            .filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<CapabilityDescriptor, Int>> { it.second }
                .thenBy { statePriority(it.first.state) }
                .thenBy { it.first.id })

        val eligible = relevant.filter { (capability, _) ->
            capability.state != CapabilityState.BLOCKED_BY_POLICY_OR_LAW &&
                capability.state != CapabilityState.NOT_FEASIBLE &&
                (capability.cost != CapabilityCost.PAID || requirement.paidUseAuthorized) &&
                (capability.cost != CapabilityCost.UNKNOWN || requirement.paidUseAuthorized) &&
                (requirement.allowLimitedFreeTier || capability.cost != CapabilityCost.FREE_TIER_LIMITED)
        }

        val ready = eligible.firstOrNull { it.first.state == CapabilityState.READY }
        if (ready != null) {
            return CapabilityResolution(requirement.id, CapabilityResolutionKind.READY, ready.first,
                explanation = "A ready capability matches the requested goal.")
        }

        val candidate = eligible.firstOrNull()?.first
        if (candidate != null) {
            val kind = when (candidate.state) {
                CapabilityState.DISABLED,
                CapabilityState.NEEDS_CONNECTION,
                CapabilityState.NEEDS_PERMISSION,
                CapabilityState.NEEDS_OWNER_DECISION -> CapabilityResolutionKind.NEEDS_OWNER_ACTION
                CapabilityState.TEMPORARILY_UNAVAILABLE -> CapabilityResolutionKind.TEMPORARILY_UNAVAILABLE
                CapabilityState.ALTERNATIVE_AVAILABLE -> CapabilityResolutionKind.ALTERNATIVE_AVAILABLE
                CapabilityState.NEEDS_MODULE -> CapabilityResolutionKind.NEEDS_MODULE
                CapabilityState.NEEDS_IMPLEMENTATION -> CapabilityResolutionKind.NEEDS_IMPLEMENTATION
                CapabilityState.BLOCKED_BY_POLICY_OR_LAW -> CapabilityResolutionKind.BLOCKED
                CapabilityState.NOT_FEASIBLE -> CapabilityResolutionKind.NOT_FEASIBLE
                CapabilityState.READY -> CapabilityResolutionKind.READY
            }
            val alternatives = eligible.drop(1).map { it.first }
            return CapabilityResolution(requirement.id, kind, candidate, alternatives,
                explanation = explanationFor(candidate.state))
        }

        val blocked = relevant.firstOrNull { it.first.state == CapabilityState.BLOCKED_BY_POLICY_OR_LAW }?.first
        if (blocked != null) {
            return CapabilityResolution(requirement.id, CapabilityResolutionKind.BLOCKED, blocked,
                explanation = "The matching route is blocked by policy or law; it will not be bypassed.")
        }
        val paidOnly = relevant.firstOrNull {
            it.first.cost == CapabilityCost.PAID || it.first.cost == CapabilityCost.UNKNOWN
        }?.first
        if (paidOnly != null && !requirement.paidUseAuthorized) {
            return CapabilityResolution(requirement.id, CapabilityResolutionKind.NEEDS_OWNER_ACTION, paidOnly,
                explanation = "The matching route may incur charges or has unknown cost; explicit owner authorization is required before use.")
        }
        val missing = requirement.tags - catalog.flatMap { it.tags }.toSet()
        return CapabilityResolution(requirement.id, CapabilityResolutionKind.NEEDS_IMPLEMENTATION,
            missingTags = missing.ifEmpty { requirement.tags },
            explanation = "No eligible capability matches this goal. A legitimate implementation route must be researched.")
    }

    private fun statePriority(state: CapabilityState): Int = when (state) {
        CapabilityState.READY -> 0
        CapabilityState.ALTERNATIVE_AVAILABLE -> 1
        CapabilityState.DISABLED -> 2
        CapabilityState.NEEDS_CONNECTION -> 3
        CapabilityState.NEEDS_PERMISSION -> 4
        CapabilityState.TEMPORARILY_UNAVAILABLE -> 5
        CapabilityState.NEEDS_MODULE -> 6
        CapabilityState.NEEDS_OWNER_DECISION -> 7
        CapabilityState.NEEDS_IMPLEMENTATION -> 8
        CapabilityState.BLOCKED_BY_POLICY_OR_LAW -> 9
        CapabilityState.NOT_FEASIBLE -> 10
    }

    private fun explanationFor(state: CapabilityState): String = when (state) {
        CapabilityState.DISABLED -> "A matching capability exists but is disabled."
        CapabilityState.NEEDS_CONNECTION -> "A matching capability exists but needs an account connection."
        CapabilityState.NEEDS_PERMISSION -> "A matching capability exists but needs an owner-granted permission."
        CapabilityState.TEMPORARILY_UNAVAILABLE -> "A matching capability is temporarily unavailable."
        CapabilityState.ALTERNATIVE_AVAILABLE -> "A legitimate alternative capability is available."
        CapabilityState.NEEDS_MODULE -> "A matching optional module is available but not installed."
        CapabilityState.NEEDS_IMPLEMENTATION -> "The capability needs implementation work."
        CapabilityState.NEEDS_OWNER_DECISION -> "A matching capability requires an owner decision."
        CapabilityState.READY -> "A ready capability matches the requested goal."
        CapabilityState.BLOCKED_BY_POLICY_OR_LAW -> "The matching route is blocked by policy or law."
        CapabilityState.NOT_FEASIBLE -> "No technically feasible route is currently available."
    }
}

/** Reviewable proposal only. Creating a proposal never installs or activates code. */
data class CapabilityProposal(
    val id: String,
    val capabilityId: String,
    val summary: String,
    val implementationPlan: List<String>,
    val permissions: Set<String>,
    val dataAccess: Set<String>,
    val networkDestinations: Set<String>,
    val cost: CapabilityCost,
    val acceptanceCriteria: List<String>,
    val rollbackPlan: String,
    val requiresOwnerApproval: Boolean = true
) {
    init {
        require(id.isNotBlank() && capabilityId.isNotBlank() && summary.isNotBlank())
        require(implementationPlan.isNotEmpty() && implementationPlan.all { it.isNotBlank() })
        require(acceptanceCriteria.isNotEmpty() && acceptanceCriteria.all { it.isNotBlank() })
        require(rollbackPlan.isNotBlank())
        require(cost != CapabilityCost.PAID || requiresOwnerApproval) {
            "Paid capability proposals must require explicit owner approval."
        }
    }
}

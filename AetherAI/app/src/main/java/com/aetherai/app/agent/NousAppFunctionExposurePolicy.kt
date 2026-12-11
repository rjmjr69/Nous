package com.aetherai.app.agent

/**
 * First-stage boundary for the optional Android AppFunctions adapter.
 *
 * AppFunctions are a discovery/transport surface, not an authorization system.
 * Only explicitly allowlisted, already-implemented, free read-only tools may be
 * exposed. The normal AgentToolRegistry and owner-session checks remain the
 * execution authority. This policy deliberately does not add AppFunctions SDK
 * dependencies or register an Android service.
 */
object NousAppFunctionExposurePolicy {
    const val MINIMUM_API = 36

    fun eligibleTools(
        tools: List<AgentToolSpec>,
        explicitlyAllowlistedNames: Set<String>,
        sdkInt: Int,
        ownerUnlocked: Boolean,
        guestMode: Boolean,
        featureEnabled: Boolean
    ): List<AgentToolSpec> {
        if (sdkInt < MINIMUM_API || !ownerUnlocked || guestMode || !featureEnabled) {
            return emptyList()
        }
        if (explicitlyAllowlistedNames.isEmpty()) return emptyList()

        return tools.asSequence()
            .filter { it.name in explicitlyAllowlistedNames }
            .filter { it.availability == AgentToolAvailability.AVAILABLE }
            .filter { it.risk == AgentActionRisk.READ_ONLY }
            .filter { it.cost == CapabilityCost.FREE && it.estimatedCostMicros == 0L }
            .filter { it.capabilityRequirements.isEmpty() }
            .filter { it.requiredPermissions.isEmpty() && it.requiredConnections.isEmpty() }
            .distinctBy { it.name }
            .toList()
    }
}

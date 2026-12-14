package com.aetherai.app.agent

/**
 * First-stage boundary for the optional Android AppFunctions adapter.
 *
 * AppFunctions are a discovery/transport surface, not an authorization system.
 * Only explicitly allowlisted, actually executable, free read-only tools may be
 * exposed. The caller must derive executableToolNames from AgentToolRegistry
 * registrations with a non-null handler and AVAILABLE state; the registry and
 * owner-session checks remain the execution authority. The AppFunctions adapter uses the pinned Jetpack SDK and generated service. This policy remains
 * the independent exposure filter; the runtime repeats owner and guest checks immediately before dispatch.
 */
object NousAppFunctionExposurePolicy {
    const val MINIMUM_API = 36

    fun eligibleTools(
        tools: List<AgentToolSpec>,
        explicitlyAllowlistedNames: Set<String>,
        executableToolNames: Set<String>,
        sdkInt: Int,
        ownerUnlocked: Boolean,
        guestMode: Boolean,
        featureEnabled: Boolean
    ): List<AgentToolSpec> {
        if (sdkInt < MINIMUM_API || !ownerUnlocked || guestMode || !featureEnabled) {
            return emptyList()
        }
        if (explicitlyAllowlistedNames.isEmpty() || executableToolNames.isEmpty()) return emptyList()

        return tools.asSequence()
            .filter { it.name in explicitlyAllowlistedNames && it.name in executableToolNames }
            .filter { it.availability == AgentToolAvailability.AVAILABLE }
            .filter { it.risk == AgentActionRisk.READ_ONLY }
            .filter { it.cost == CapabilityCost.FREE && it.estimatedCostMicros == 0L }
            .filter { it.capabilityRequirements.isEmpty() }
            .filter { it.requiredPermissions.isEmpty() && it.requiredConnections.isEmpty() }
            .distinctBy { it.name }
            .toList()
    }
}

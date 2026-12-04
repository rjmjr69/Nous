package com.aetherai.app.agent

/** Read-only presentation policy for the owner-facing Capability Explorer. */
object CapabilityExplorerPolicy {
    fun visibleCatalog(
        catalog: Collection<CapabilityDescriptor>,
        ownerUnlocked: Boolean,
        guestMode: Boolean
    ): List<CapabilityDescriptor> {
        if (!ownerUnlocked || guestMode) return emptyList()
        return catalog.sortedWith(
            compareBy<CapabilityDescriptor> { statePriority(it.state) }
                .thenBy { it.title.lowercase() }
                .thenBy { it.id }
        )
    }

    fun canOfferResearch(capability: CapabilityDescriptor): Boolean =
        capability.state in setOf(
            CapabilityState.TEMPORARILY_UNAVAILABLE,
            CapabilityState.ALTERNATIVE_AVAILABLE,
            CapabilityState.NEEDS_MODULE,
            CapabilityState.NEEDS_IMPLEMENTATION,
            CapabilityState.NEEDS_OWNER_DECISION
        )

    /** Produces a chat research request only; it cannot install, enable or execute anything. */
    fun researchPrompt(capability: CapabilityDescriptor): String {
        require(canOfferResearch(capability)) {
            "This capability state does not permit a research shortcut."
        }
        return buildString {
            append("Research legitimate ways to address this NOUS capability gap: ")
            append(capability.title)
            append(". Current state: ")
            append(capability.state.name.lowercase().replace('_', ' '))
            append(". Explain existing reusable tools, official APIs, open-source options, licensing, permissions, privacy, cost, risks and maintenance. ")
            append("Do not install, enable, grant permissions, connect accounts, use paid services or execute actions. Prepare a reviewable proposal only.")
            if (capability.requiredConnections.isNotEmpty()) {
                append(" Required connections: ")
                append(capability.requiredConnections.sorted().joinToString(", "))
                append(".")
            }
            if (capability.requiredPermissions.isNotEmpty()) {
                append(" Required permissions: ")
                append(capability.requiredPermissions.sorted().joinToString(", "))
                append(".")
            }
        }
    }

    private fun statePriority(state: CapabilityState): Int = when (state) {
        CapabilityState.READY -> 0
        CapabilityState.TEMPORARILY_UNAVAILABLE -> 1
        CapabilityState.ALTERNATIVE_AVAILABLE -> 2
        CapabilityState.NEEDS_CONNECTION -> 3
        CapabilityState.NEEDS_PERMISSION -> 4
        CapabilityState.DISABLED -> 5
        CapabilityState.NEEDS_MODULE -> 6
        CapabilityState.NEEDS_IMPLEMENTATION -> 7
        CapabilityState.NEEDS_OWNER_DECISION -> 8
        CapabilityState.BLOCKED_BY_POLICY_OR_LAW -> 9
        CapabilityState.NOT_FEASIBLE -> 10
    }
}

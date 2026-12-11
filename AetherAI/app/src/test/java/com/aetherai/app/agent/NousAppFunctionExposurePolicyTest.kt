package com.aetherai.app.agent

import org.junit.Assert.assertEquals
import org.junit.Test

class NousAppFunctionExposurePolicyTest {
    private fun tool(
        name: String,
        risk: AgentActionRisk = AgentActionRisk.READ_ONLY,
        availability: AgentToolAvailability = AgentToolAvailability.AVAILABLE,
        cost: CapabilityCost = CapabilityCost.FREE,
        estimatedCostMicros: Long? = 0L,
        requiredPermissions: Set<String> = emptySet(),
        requiredConnections: Set<String> = emptySet()
    ) = AgentToolSpec(
        name = name,
        description = "Test tool $name",
        risk = risk,
        availability = availability,
        cost = cost,
        estimatedCostMicros = estimatedCostMicros,
        requiredPermissions = requiredPermissions,
        requiredConnections = requiredConnections
    )

    private fun expose(
        tools: List<AgentToolSpec>,
        allowlist: Set<String> = setOf("nous.status.read"),
        sdk: Int = 36,
        owner: Boolean = true,
        guest: Boolean = false,
        enabled: Boolean = true
    ) = NousAppFunctionExposurePolicy.eligibleTools(tools, allowlist, sdk, owner, guest, enabled)

    @Test fun exposesOnlyExplicitlyAllowlistedFreeReadOnlyImplementedTools() {
        val safe = tool("nous.status.read")
        val write = tool("nous.notes.create", risk = AgentActionRisk.LOCAL_WRITE)
        val paid = tool("nous.status.paid", estimatedCostMicros = 1L, cost = CapabilityCost.PAID)
        val unknownCost = tool("nous.status.unknown", cost = CapabilityCost.UNKNOWN, estimatedCostMicros = null)
        val unavailable = tool("nous.status.pending", availability = AgentToolAvailability.NEEDS_CONNECTION)

        assertEquals(
            listOf(safe),
            expose(listOf(safe, write, paid, unknownCost, unavailable), allowlist = setOf(
                "nous.status.read", "nous.notes.create", "nous.status.paid",
                "nous.status.unknown", "nous.status.pending"
            ))
        )
    }

    @Test fun failsClosedBelowAndroid16AndWithoutAnUnlockedOwnerSession() {
        val safe = tool("nous.status.read")
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(safe), sdk = 35))
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(safe), owner = false))
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(safe), guest = true))
    }

    @Test fun featureMustBeEnabledAndAllowlistMustBeExplicit() {
        val safe = tool("nous.status.read")
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(safe), enabled = false))
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(safe), allowlist = emptySet()))
    }

    @Test fun toolsNeedingPermissionsOrConnectionsAreNotExposed() {
        val permission = tool("nous.status.read", requiredPermissions = setOf("android.permission.READ_CONTACTS"))
        val connection = tool("nous.status.read", requiredConnections = setOf("gmail"))
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(permission)))
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(connection)))
    }

    @Test fun duplicateRegistrationsCannotCreateDuplicateExposedFunctions() {
        val safe = tool("nous.status.read")
        assertEquals(listOf(safe), expose(listOf(safe, safe)))
    }
}

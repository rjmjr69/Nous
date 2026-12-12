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
        requiredConnections: Set<String> = emptySet(),
        capabilityRequirements: List<AgentCapabilityRequirement> = emptyList()
    ) = AgentToolSpec(
        name = name,
        description = "Test tool $name",
        argumentTypes = if (risk == AgentActionRisk.READ_ONLY) emptyMap() else mapOf("target" to AgentArgumentType.STRING),
        requiredArguments = if (risk == AgentActionRisk.READ_ONLY) emptySet() else setOf("target"),
        targetArgument = if (risk == AgentActionRisk.READ_ONLY) null else "target",
        risk = risk,
        availability = availability,
        cost = cost,
        estimatedCostMicros = estimatedCostMicros,
        requiredPermissions = requiredPermissions,
        requiredConnections = requiredConnections,
        capabilityRequirements = capabilityRequirements
    )

    private fun expose(
        tools: List<AgentToolSpec>,
        allowlist: Set<String> = setOf("nous.status.read"),
        executable: Set<String> = tools.map { it.name }.toSet(),
        sdk: Int = 36,
        owner: Boolean = true,
        guest: Boolean = false,
        enabled: Boolean = true
    ) = NousAppFunctionExposurePolicy.eligibleTools(tools, allowlist, executable, sdk, owner, guest, enabled)

    @Test fun exposesOnlyExplicitlyAllowlistedFreeReadOnlyImplementedTools() {
        val safe = tool("nous.status.read")
        val write = tool("nous.notes.create", risk = AgentActionRisk.LOCAL_WRITE)
        val paid = tool("nous.status.paid", estimatedCostMicros = 1L, cost = CapabilityCost.PAID)
        val unknownCost = tool("nous.status.unknown", cost = CapabilityCost.UNKNOWN, estimatedCostMicros = null)
        val unavailable = tool("nous.status.pending", availability = AgentToolAvailability.NEEDS_CONNECTION)
        val unregistered = tool("nous.status.unregistered")

        assertEquals(
            listOf(safe),
            expose(listOf(safe, write, paid, unknownCost, unavailable, unregistered),
                allowlist = setOf(
                    "nous.status.read", "nous.notes.create", "nous.status.paid",
                    "nous.status.unknown", "nous.status.pending", "nous.status.unregistered"
                ),
                executable = setOf(
                    "nous.status.read", "nous.notes.create", "nous.status.paid",
                    "nous.status.unknown", "nous.status.pending"
                )
            )
        )
    }

    @Test fun knownFreeToolWithoutExplicitZeroEstimateRemainsHidden() {
        val missingEstimate = tool("nous.public.lookup", estimatedCostMicros = null)
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(missingEstimate), allowlist = setOf("nous.public.lookup")))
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
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(safe), executable = emptySet()))
    }

    @Test fun toolsNeedingPermissionsOrConnectionsAreNotExposed() {
        val permission = tool("nous.status.read", requiredPermissions = setOf("android.permission.READ_CONTACTS"))
        val connection = tool("nous.status.read", requiredConnections = setOf("gmail"))
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(permission)))
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(connection)))
    }

    @Test fun toolsNeedingOwnerCapabilityGrantsAreNotExposed() {
        val protectedTool = tool(
            "nous.status.read",
            capabilityRequirements = listOf(
                AgentCapabilityRequirement(
                    scope = "files.read_selected",
                    rationale = "Read only a file explicitly selected by the owner.",
                    dataSensitivity = AgentDataSensitivity.PERSONAL
                )
            )
        )
        assertEquals(emptyList<AgentToolSpec>(), expose(listOf(protectedTool)))
    }

    @Test fun duplicateRegistrationsCannotCreateDuplicateExposedFunctions() {
        val safe = tool("nous.status.read")
        assertEquals(listOf(safe), expose(listOf(safe, safe)))
    }
}

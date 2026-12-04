package com.aetherai.app.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CapabilityExplorerPolicyTest {
    private fun descriptor(
        id: String,
        state: CapabilityState,
        cost: CapabilityCost = CapabilityCost.FREE
    ) = CapabilityDescriptor(
        id = id,
        title = id,
        description = "Capability $id",
        tags = setOf("test"),
        state = state,
        cost = cost
    )

    @Test
    fun guestAndLockedSessionsNeverReceiveCapabilityInventory() {
        val catalog = listOf(descriptor("ready.tool", CapabilityState.READY))
        assertTrue(CapabilityExplorerPolicy.visibleCatalog(catalog, ownerUnlocked = false, guestMode = false).isEmpty())
        assertTrue(CapabilityExplorerPolicy.visibleCatalog(catalog, ownerUnlocked = true, guestMode = true).isEmpty())
    }

    @Test
    fun ownerCatalogIsStableAndReadyCapabilitiesAppearFirst() {
        val catalog = listOf(
            descriptor("z.missing", CapabilityState.NEEDS_IMPLEMENTATION),
            descriptor("b.ready", CapabilityState.READY),
            descriptor("a.ready", CapabilityState.READY)
        )
        val shown = CapabilityExplorerPolicy.visibleCatalog(catalog, ownerUnlocked = true, guestMode = false)
        assertEquals(listOf("a.ready", "b.ready", "z.missing"), shown.map { it.id })
    }

    @Test
    fun blockedAndNotFeasibleCapabilitiesCannotOfferResearchShortcut() {
        assertFalse(CapabilityExplorerPolicy.canOfferResearch(descriptor("blocked.tool", CapabilityState.BLOCKED_BY_POLICY_OR_LAW)))
        assertFalse(CapabilityExplorerPolicy.canOfferResearch(descriptor("no.route", CapabilityState.NOT_FEASIBLE)))
    }

    @Test
    fun ownerDecisionCanResearchPricingAndFreeAlternativesWithoutAuthorization() {
        val prompt = CapabilityExplorerPolicy.researchPrompt(
            descriptor("unknown.cost", CapabilityState.NEEDS_OWNER_DECISION, CapabilityCost.UNKNOWN)
        )
        assertTrue(prompt.contains("Do not install"))
        assertTrue(prompt.contains("paid services"))
        assertTrue(prompt.contains("reviewable proposal"))
    }

    @Test
    fun researchShortcutCreatesProposalPromptNotExecutionOrInstallation() {
        val prompt = CapabilityExplorerPolicy.researchPrompt(
            descriptor("missing.tool", CapabilityState.NEEDS_IMPLEMENTATION, CapabilityCost.UNKNOWN)
        )
        assertTrue(prompt.contains("Research legitimate ways"))
        assertTrue(prompt.contains("Do not install"))
        assertTrue(prompt.contains("Do not"))
        assertFalse(prompt.contains("execute the tool now"))
    }
}

package com.aetherai.app.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CapabilityGapAnalyzerTest {
    private val analyzer = CapabilityGapAnalyzer()
    private val requirement = CapabilityRequirement("mail.search", "Search email", setOf("email", "search"))

    @Test
    fun readyCapabilityWinsOverUnavailableMatch() {
        val result = analyzer.analyze(requirement, listOf(
            CapabilityDescriptor("mail.remote", "Remote mail", "Needs connection", setOf("email", "search"), CapabilityState.NEEDS_CONNECTION),
            CapabilityDescriptor("mail.local", "Local mail", "Ready search", setOf("email", "search"), CapabilityState.READY)
        ))
        assertEquals(CapabilityResolutionKind.READY, result.kind)
        assertEquals("mail.local", result.selected?.id)
    }

    @Test
    fun missingConnectionIsNotMisclassifiedAsMissingImplementation() {
        val result = analyzer.analyze(requirement, listOf(
            CapabilityDescriptor("mail.remote", "Remote mail", "Search mail", setOf("email", "search"), CapabilityState.NEEDS_CONNECTION)
        ))
        assertEquals(CapabilityResolutionKind.NEEDS_OWNER_ACTION, result.kind)
        assertTrue(result.explanation.contains("account connection"))
    }

    @Test
    fun paidCapabilityIsExcludedUnlessExplicitlyAuthorized() {
        val paid = CapabilityDescriptor("mail.paid", "Paid mail", "Paid connector", setOf("email", "search"),
            CapabilityState.READY, cost = CapabilityCost.PAID)
        val denied = analyzer.analyze(requirement, listOf(paid))
        assertEquals(CapabilityResolutionKind.NEEDS_OWNER_ACTION, denied.kind)
        assertTrue(denied.explanation.contains("explicit owner authorization"))
        val authorized = analyzer.analyze(requirement.copy(paidUseAuthorized = true), listOf(paid))
        assertEquals(CapabilityResolutionKind.READY, authorized.kind)
    }

    @Test
    fun unknownCostIsNotEligibleWithoutAuthorization() {
        val unknown = CapabilityDescriptor("mail.unknown", "Unknown-cost mail", "Cost not verified",
            setOf("email", "search"), CapabilityState.READY, cost = CapabilityCost.UNKNOWN)
        val denied = analyzer.analyze(requirement, listOf(unknown))
        assertEquals(CapabilityResolutionKind.NEEDS_OWNER_ACTION, denied.kind)
        assertTrue(denied.explanation.contains("unknown cost"))
    }

    @Test
    fun blockedRouteIsNeverSelectedAsAlternative() {
        val result = analyzer.analyze(requirement, listOf(
            CapabilityDescriptor("mail.blocked", "Blocked mail", "Prohibited route", setOf("email", "search"),
                CapabilityState.BLOCKED_BY_POLICY_OR_LAW)
        ))
        assertEquals(CapabilityResolutionKind.BLOCKED, result.kind)
        assertFalse(result.kind == CapabilityResolutionKind.READY)
    }

    @Test
    fun proposalCannotRepresentPaidUseWithoutOwnerApproval() {
        try {
            CapabilityProposal("p1", "mail.connector", "Build connector", listOf("Research official API"),
                emptySet(), emptySet(), emptySet(), CapabilityCost.PAID, listOf("Tests pass"),
                "Disable module", requiresOwnerApproval = false)
            throw AssertionError("Expected paid proposal validation to fail")
        } catch (_: IllegalArgumentException) {
            // Expected: paid use must remain owner-authorized.
        }
    }
}

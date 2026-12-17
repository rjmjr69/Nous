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
    @Test
    fun remoteOnlyDiagnosisRequiresRemoteCandidateToMeetAllOtherConstraints() {
        val remoteTextOnly = CapabilityDescriptor(
            id = "audio.remote.text",
            title = "Remote text model",
            description = "Cannot process audio.",
            tags = setOf("speech", "transcription"),
            state = CapabilityState.READY,
            source = CapabilitySource.CONNECTED_SERVICE,
            protocol = CapabilityProtocol.HTTPS_API,
            endpointOrigin = "https://api.example.com",
            executionLocation = CapabilityExecutionLocation.REMOTE,
            dataEgress = CapabilityDataEgress.OWNER_DATA_ALLOWED,
            trust = CapabilityTrust.OWNER_APPROVED,
            supportedModalities = setOf("text")
        )
        val requirement = CapabilityRequirement(
            id = "audio.transcribe",
            goal = "Transcribe audio locally",
            tags = setOf("speech", "transcription"),
            requireLocalExecution = true,
            requiredModalities = setOf("audio")
        )
        val result = analyzer.analyze(requirement, listOf(remoteTextOnly))
        assertEquals(CapabilityResolutionKind.NEEDS_IMPLEMENTATION, result.kind)
        assertTrue(result.missingTags.isEmpty())
        assertTrue(result.explanation.contains("all requested"))
        assertFalse(result.explanation.contains("Only remote capabilities match"))
    }

    @Test
    fun remoteOnlyDiagnosisIsUsedWhenRemoteCandidateMeetsOtherConstraints() {
        val remoteAudio = CapabilityDescriptor(
            id = "audio.remote",
            title = "Remote audio model",
            description = "Can process audio.",
            tags = setOf("speech", "transcription"),
            state = CapabilityState.READY,
            source = CapabilitySource.CONNECTED_SERVICE,
            protocol = CapabilityProtocol.HTTPS_API,
            endpointOrigin = "https://api.example.com",
            executionLocation = CapabilityExecutionLocation.REMOTE,
            dataEgress = CapabilityDataEgress.OWNER_DATA_ALLOWED,
            trust = CapabilityTrust.OWNER_APPROVED,
            supportedModalities = setOf("text", "audio")
        )
        val requirement = CapabilityRequirement(
            id = "audio.transcribe",
            goal = "Transcribe audio locally",
            tags = setOf("speech", "transcription"),
            requireLocalExecution = true,
            requiredModalities = setOf("audio")
        )
        val result = analyzer.analyze(requirement, listOf(remoteAudio))
        assertEquals(CapabilityResolutionKind.NOT_FEASIBLE, result.kind)
        assertTrue(result.explanation.contains("Only remote capabilities match"))
    }
    @Test
    fun eligibleLocalRouteWinsOverBlockedRemoteAlternative() {
        val local = CapabilityDescriptor(
            id = "mail.local",
            title = "Local mail search",
            description = "Ready local route.",
            tags = setOf("email", "search"),
            state = CapabilityState.READY
        )
        val blockedRemote = CapabilityDescriptor(
            id = "mail.blocked",
            title = "Blocked remote mail",
            description = "Blocked endpoint.",
            tags = setOf("email", "search"),
            state = CapabilityState.BLOCKED_BY_POLICY_OR_LAW,
            source = CapabilitySource.CONNECTED_SERVICE,
            protocol = CapabilityProtocol.HTTPS_API,
            endpointOrigin = "https://blocked.example.com",
            executionLocation = CapabilityExecutionLocation.REMOTE,
            dataEgress = CapabilityDataEgress.OWNER_DATA_ALLOWED,
            trust = CapabilityTrust.BLOCKED
        )
        val result = analyzer.analyze(requirement, listOf(blockedRemote, local))
        assertEquals(CapabilityResolutionKind.READY, result.kind)
        assertEquals("mail.local", result.selected?.id)
    }

    @Test
    fun eligibleLocalRouteWinsOverUnreviewedRemoteAlternative() {
        val local = CapabilityDescriptor(
            id = "mail.local",
            title = "Local mail search",
            description = "Ready local route.",
            tags = setOf("email", "search"),
            state = CapabilityState.READY
        )
        val unreviewedRemote = CapabilityDescriptor(
            id = "mail.remote",
            title = "Unreviewed remote mail",
            description = "Requires review.",
            tags = setOf("email", "search"),
            state = CapabilityState.READY,
            source = CapabilitySource.CONNECTED_SERVICE,
            protocol = CapabilityProtocol.HTTPS_API,
            endpointOrigin = "https://remote.example.com",
            executionLocation = CapabilityExecutionLocation.REMOTE,
            dataEgress = CapabilityDataEgress.OWNER_DATA_ALLOWED,
            trust = CapabilityTrust.REVIEW_REQUIRED
        )
        val result = analyzer.analyze(requirement, listOf(unreviewedRemote, local))
        assertEquals(CapabilityResolutionKind.READY, result.kind)
        assertEquals("mail.local", result.selected?.id)
    }

    @Test
    fun eligibleLocalRouteWinsOverUnknownEgressRemoteAlternative() {
        val local = CapabilityDescriptor(
            id = "mail.local",
            title = "Local mail search",
            description = "Ready local route.",
            tags = setOf("email", "search"),
            state = CapabilityState.READY
        )
        val unknownRemote = CapabilityDescriptor(
            id = "mail.remote",
            title = "Unknown egress mail",
            description = "Data handling not verified.",
            tags = setOf("email", "search"),
            state = CapabilityState.READY,
            source = CapabilitySource.CONNECTED_SERVICE,
            protocol = CapabilityProtocol.HTTPS_API,
            endpointOrigin = "https://remote.example.com",
            executionLocation = CapabilityExecutionLocation.REMOTE,
            dataEgress = CapabilityDataEgress.UNKNOWN,
            trust = CapabilityTrust.OWNER_APPROVED
        )
        val result = analyzer.analyze(requirement, listOf(unknownRemote, local))
        assertEquals(CapabilityResolutionKind.READY, result.kind)
        assertEquals("mail.local", result.selected?.id)
    }

    @Test
    fun nonDeviceCapabilitiesDefaultToUnknownEgress() {
        val remote = CapabilityDescriptor(
            id = "remote.default.egress",
            title = "Remote capability",
            description = "Remote descriptor without explicit egress metadata.",
            tags = setOf("research"),
            state = CapabilityState.READY,
            source = CapabilitySource.CONNECTED_SERVICE,
            protocol = CapabilityProtocol.HTTPS_API,
            endpointOrigin = "https://agent.example",
            executionLocation = CapabilityExecutionLocation.REMOTE,
            trust = CapabilityTrust.OWNER_APPROVED
        )
        val localNetwork = remote.copy(
            id = "network.default.egress",
            endpointOrigin = null,
            executionLocation = CapabilityExecutionLocation.LOCAL_NETWORK
        )
        val device = CapabilityDescriptor(
            id = "device.default.egress",
            title = "Device capability",
            description = "Device descriptor without explicit egress metadata.",
            tags = setOf("research"),
            state = CapabilityState.READY,
            source = CapabilitySource.BUILT_IN_TOOL,
            protocol = CapabilityProtocol.NATIVE,
            executionLocation = CapabilityExecutionLocation.DEVICE,
            trust = CapabilityTrust.BUILT_IN
        )

        assertEquals(CapabilityDataEgress.UNKNOWN, remote.dataEgress)
        assertEquals(CapabilityDataEgress.UNKNOWN, localNetwork.dataEgress)
        assertEquals(CapabilityDataEgress.LOCAL_ONLY, device.dataEgress)
    }

    @Test
    fun registeredHandlerlessCapabilityRemainsVisibleAsNeedsImplementation() {
        val stub = CapabilityDescriptor(
            id = "mail.stub",
            title = "Unimplemented mail search",
            description = "Registered capability without an execution adapter.",
            tags = setOf("email", "search"),
            state = CapabilityState.NEEDS_IMPLEMENTATION,
            source = CapabilitySource.BUILT_IN_TOOL,
            protocol = CapabilityProtocol.NATIVE,
            executionLocation = CapabilityExecutionLocation.DEVICE,
            dataEgress = CapabilityDataEgress.LOCAL_ONLY,
            trust = CapabilityTrust.BUILT_IN,
            cost = CapabilityCost.FREE
        )
        val requirement = CapabilityRequirement(
            id = "mail.search",
            goal = "Search mail",
            tags = setOf("email", "search")
        )

        val result = analyzer.analyze(requirement, listOf(stub))

        assertEquals(CapabilityResolutionKind.NEEDS_IMPLEMENTATION, result.kind)
        assertEquals("mail.stub", result.selected?.id)
        assertTrue(result.missingTags.isEmpty())
        assertTrue(result.explanation.contains("host-owned execution adapter"))
    }

}

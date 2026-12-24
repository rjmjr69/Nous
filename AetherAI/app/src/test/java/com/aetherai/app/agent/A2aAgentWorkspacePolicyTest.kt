package com.aetherai.app.agent

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class A2aAgentWorkspacePolicyTest {
    @Test
    fun chatDraftPrefillPreservesTextWithinTheTaskLimit() {
        assertTrue(A2aAgentWorkspacePolicy.initialTaskText("review this task") == "review this task")
    }

    @Test
    fun chatDraftPrefillIsBoundedToTheMaximumTaskLength() {
        val result = A2aAgentWorkspacePolicy.initialTaskText("x".repeat(A2aAgentWorkspacePolicy.MAX_TASK_TEXT_CHARS + 1))
        assertTrue(result.length == A2aAgentWorkspacePolicy.MAX_TASK_TEXT_CHARS)
    }

    @Test
    fun remoteTaskActionRequiresOwnerSessionAndFreshConsent() {
        assertTrue(
            A2aAgentWorkspacePolicy.canPerformRemoteTaskAction(
                ownerUnlocked = true,
                guestMode = false,
                paired = true,
                consentChecked = true,
                busy = false
            )
        )
    }

    @Test
    fun remoteTaskActionIsDeniedWithoutFreshConsent() {
        assertFalse(
            A2aAgentWorkspacePolicy.canPerformRemoteTaskAction(
                ownerUnlocked = true,
                guestMode = false,
                paired = true,
                consentChecked = false,
                busy = false
            )
        )
    }

    @Test
    fun remoteTaskActionIsDeniedForGuestOrLockedOwner() {
        assertFalse(
            A2aAgentWorkspacePolicy.canPerformRemoteTaskAction(
                ownerUnlocked = false,
                guestMode = false,
                paired = true,
                consentChecked = true,
                busy = false
            )
        )
        assertFalse(
            A2aAgentWorkspacePolicy.canPerformRemoteTaskAction(
                ownerUnlocked = true,
                guestMode = true,
                paired = true,
                consentChecked = true,
                busy = false
            )
        )
    }

    @Test
    fun remoteTaskActionIsDeniedWithoutPairingOrWhileBusy() {
        assertFalse(
            A2aAgentWorkspacePolicy.canPerformRemoteTaskAction(
                ownerUnlocked = true,
                guestMode = false,
                paired = false,
                consentChecked = true,
                busy = false
            )
        )
        assertFalse(
            A2aAgentWorkspacePolicy.canPerformRemoteTaskAction(
                ownerUnlocked = true,
                guestMode = false,
                paired = true,
                consentChecked = true,
                busy = true
            )
        )
    }
}

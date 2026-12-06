package com.aetherai.app.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GuestSessionManagerTest {
    private class FakeClock(var now: Long = 1_000_000L) {
        fun read(): Long = now
    }

    @Test
    fun ownerApprovalIsRequiredAndSessionIsTimeLimited() {
        val clock = FakeClock()
        val manager = GuestSessionManager(clock::read)
        try {
            manager.startSession(ownerApproved = false, durationMillis = GuestSessionManager.MIN_DURATION_MILLIS)
            throw AssertionError("A guest session must not start without owner approval.")
        } catch (_: IllegalArgumentException) {
            // Expected: no owner authorization.
        }

        val session = manager.startSession(
            ownerApproved = true,
            durationMillis = GuestSessionManager.MIN_DURATION_MILLIS
        )
        assertNotNull(manager.currentSession())
        clock.now = session.expiresAtMillis
        assertNull(manager.currentSession())
        assertEquals(GuestDecision.EXPIRED, manager.authorize(GuestOperation.CHAT).decision)
        manager.revokeSession()
        assertEquals(GuestDecision.NO_ACTIVE_SESSION, manager.authorize(GuestOperation.CHAT).decision)
    }

    @Test
    fun guestCanUseOnlyExplicitLowRiskCapabilities() {
        val manager = GuestSessionManager { 10_000L }
        manager.startSession(ownerApproved = true, durationMillis = GuestSessionManager.MIN_DURATION_MILLIS)

        assertTrue(manager.authorize(GuestOperation.CHAT).allowed)
        assertTrue(manager.authorize(GuestOperation.PUBLIC_WEB_RESEARCH).allowed)
        assertTrue(manager.authorize(GuestOperation.CREATE_EPHEMERAL_DRAFT).allowed)

        val blocked = listOf(
            GuestOperation.READ_OWNER_HISTORY,
            GuestOperation.READ_PROVIDER_SETTINGS,
            GuestOperation.READ_PROVIDER_CREDENTIALS,
            GuestOperation.READ_LINKED_ACCOUNTS,
            GuestOperation.READ_OWNER_MEMORY,
            GuestOperation.MODIFY_OWNER_SETTINGS,
            GuestOperation.EXECUTE_AGENT_TOOL,
            GuestOperation.ANDROID_DEVICE_ACTION,
            GuestOperation.PERSIST_CONVERSATION,
            GuestOperation.SEND_EXTERNAL_MESSAGE,
            GuestOperation.SHARE_FILE,
            GuestOperation.PURCHASE,
            GuestOperation.DELETE_DATA
        )
        blocked.forEach { operation ->
            assertEquals(operation.name, GuestDecision.OWNER_ONLY, manager.authorize(operation).decision)
        }
    }

    @Test
    fun ownerCanRevokeAndGuestConversationsAreNeverPersisted() {
        val manager = GuestSessionManager { 20_000L }
        manager.startSession(ownerApproved = true, durationMillis = GuestSessionManager.MIN_DURATION_MILLIS)
        assertFalse(manager.shouldPersistGuestConversation())
        manager.revokeSession()
        assertNull(manager.currentSession())
        assertEquals(GuestDecision.NO_ACTIVE_SESSION, manager.authorize(GuestOperation.CHAT).decision)
    }

    @Test
    fun invalidSessionDurationsAreRejected() {
        val manager = GuestSessionManager { 30_000L }
        listOf(0L, GuestSessionManager.MIN_DURATION_MILLIS - 1, GuestSessionManager.MAX_DURATION_MILLIS + 1)
            .forEach { duration ->
                try {
                    manager.startSession(ownerApproved = true, durationMillis = duration)
                    throw AssertionError("Invalid duration was accepted: $duration")
                } catch (_: IllegalArgumentException) {
                    // Expected.
                }
            }
    }
}

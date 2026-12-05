package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class PenpotSessionRegistryTest {
    @Before fun reset() = PenpotSessionRegistry.clear()

    @Test fun doesNotAssumeOAuthOrInitializationMeansAFileIsConnected() {
        assertEquals(PenpotSessionRegistry.Selection.NoSessions, PenpotSessionRegistry.selection())
        assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_123456", "NOUS concepts", 100L))
        assertEquals(
            PenpotSessionRegistry.Selection.OwnerSelectionRequired(1),
            PenpotSessionRegistry.selection()
        )
    }

    @Test fun requiresExplicitSelectionAcrossMultipleTabs() {
        assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_123456", "Design A", 100L))
        assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_abcdef", "Design B", 110L))
        assertEquals(
            PenpotSessionRegistry.Selection.OwnerSelectionRequired(2),
            PenpotSessionRegistry.selection()
        )
        assertTrue(PenpotSessionRegistry.selectSession("tab_abcdef"))
        assertEquals(
            PenpotSessionRegistry.Selection.Selected("tab_abcdef"),
            PenpotSessionRegistry.selection()
        )
    }

    @Test fun refusesUnknownOrInactiveSessionSelection() {
        assertFalse(PenpotSessionRegistry.selectSession("unknown_123"))
        assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_123456", "Design A", 100L))
        assertTrue(PenpotSessionRegistry.markRequestFailed(
            "tab_123456", PenpotSessionRegistry.FailureKind.TAB_SUSPENDED
        ))
        assertFalse(PenpotSessionRegistry.selectSession("tab_123456"))
        assertEquals(
            PenpotSessionRegistry.Selection.OwnerSelectionRequired(0),
            PenpotSessionRegistry.selection()
        )
    }

    @Test fun sessionMissingRequiresReconnectAndNeverAutoRetriesOrSelects() {
        assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_123456", "Design A", 100L))
        assertTrue(PenpotSessionRegistry.selectSession("tab_123456"))
        assertTrue(PenpotSessionRegistry.markRequestFailed(
            "tab_123456", PenpotSessionRegistry.FailureKind.SESSION_MISSING
        ))
        assertEquals(PenpotSessionRegistry.Status.RECONNECT_REQUIRED, PenpotSessionRegistry.snapshot().single().status)
        assertEquals(PenpotSessionRegistry.Selection.OwnerSelectionRequired(0), PenpotSessionRegistry.selection())
    }

    @Test fun authenticationFailureIsDistinctFromTabSessionFailure() {
        assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_123456", "Design A", 100L))
        assertTrue(PenpotSessionRegistry.markRequestFailed(
            "tab_123456", PenpotSessionRegistry.FailureKind.AUTHENTICATION
        ))
        assertEquals(PenpotSessionRegistry.Status.AUTH_REQUIRED, PenpotSessionRegistry.snapshot().single().status)
    }

    @Test fun successfulRequestRestoresActiveStateAndRefreshesLastSeen() {
        assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_123456", "Design A", 100L))
        assertTrue(PenpotSessionRegistry.markRequestFailed(
            "tab_123456", PenpotSessionRegistry.FailureKind.TRANSIENT
        ))
        assertTrue(PenpotSessionRegistry.markRequestSucceeded("tab_123456", 250L))
        val session = PenpotSessionRegistry.snapshot().single()
        assertEquals(PenpotSessionRegistry.Status.ACTIVE, session.status)
        assertEquals(250L, session.lastSeenAtEpochMs)
    }

    @Test fun refusesToEvictSessionsWhenInventoryIsFull() {
        repeat(PenpotSessionRegistry.MAX_SESSIONS) { index ->
            assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_$index", "Tab $index", index.toLong()))
        }
        assertFalse(PenpotSessionRegistry.observeConnectedSession("overflow_123", "Overflow", 999L))
        assertEquals(PenpotSessionRegistry.MAX_SESSIONS, PenpotSessionRegistry.snapshot().size)
    }

    @Test fun disconnectRemovesOnlyTheNamedSessionAndClearsItsSelection() {
        assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_123456", "Design A", 100L))
        assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_abcdef", "Design B", 110L))
        assertTrue(PenpotSessionRegistry.selectSession("tab_123456"))
        assertTrue(PenpotSessionRegistry.disconnectSession("tab_123456"))
        assertEquals(listOf("tab_abcdef"), PenpotSessionRegistry.snapshot().map { it.sessionId })
        assertEquals(PenpotSessionRegistry.Selection.OwnerSelectionRequired(1), PenpotSessionRegistry.selection())
    }

    @Test fun rejectsMalformedIdentifiersAndBoundsLabels() {
        assertFalse(PenpotSessionRegistry.isValidSessionId("bad id"))
        assertFalse(PenpotSessionRegistry.isValidSessionId("x"))
        assertTrue(PenpotSessionRegistry.isValidSessionId("o37vgcqsvt"))
        assertTrue(PenpotSessionRegistry.observeConnectedSession("tab_123456", "x".repeat(200), 1L))
        assertEquals(PenpotSessionRegistry.MAX_LABEL_LENGTH, PenpotSessionRegistry.snapshot().single().label.length)
    }
}

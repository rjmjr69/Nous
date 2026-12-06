package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class PenpotSessionRegistryTest {
    private fun sid(value: Int): String {
        val alphabet = "abcdefghijklmnopqrstuvwxyz234567"
        var number = value
        val chars = CharArray(10) { 'a' }
        for (index in chars.indices.reversed()) {
            chars[index] = alphabet[number % alphabet.length]
            number /= alphabet.length
        }
        return String(chars)
    }

    @Test fun acceptsPenpotGeneratedBase32SessionIdsOnly() {
        assertTrue(PenpotSessionRegistry.isValidSessionId("o37vgcqsvt"))
        assertFalse(PenpotSessionRegistry.isValidSessionId("tab_123456"))
        assertFalse(PenpotSessionRegistry.isValidSessionId("O37VGCQSVT"))
        assertFalse(PenpotSessionRegistry.isValidSessionId("1234567890"))
        assertFalse(PenpotSessionRegistry.isValidSessionId("short"))
    }

    @Test fun ownerMustSelectEvenWhenOnlyOneReadySessionExists() {
        PenpotSessionRegistry.clear()
        assertTrue(PenpotSessionRegistry.observeVerifiedSession(
            PenpotWorkspaceMetadata(sid(1), "file-1", "Main file", "ready"), 100L
        ))
        assertEquals(PenpotSessionRegistry.Selection.OwnerSelectionRequired(1), PenpotSessionRegistry.selection())
        assertTrue(PenpotSessionRegistry.selectSession(sid(1)))
        assertEquals(PenpotSessionRegistry.Selection.Selected(sid(1)), PenpotSessionRegistry.selection())
    }


    @Test fun fileChangeInvalidatesPreviouslySelectedTab() {
        PenpotSessionRegistry.clear()
        val id = sid(4)
        assertTrue(PenpotSessionRegistry.observeVerifiedSession(
            PenpotWorkspaceMetadata(id, "file-old", "Old file", "ready"), 100L
        ))
        assertTrue(PenpotSessionRegistry.selectSession(id))
        assertTrue(PenpotSessionRegistry.observeVerifiedSession(
            PenpotWorkspaceMetadata(id, "file-new", "New file", "ready"), 200L
        ))
        assertNull(PenpotSessionRegistry.selectedSessionId())
        assertEquals(PenpotSessionRegistry.Selection.OwnerSelectionRequired(1), PenpotSessionRegistry.selection())
    }

    @Test fun noWorkspaceAndLoadingSessionsCannotBeSelected() {
        PenpotSessionRegistry.clear()
        assertTrue(PenpotSessionRegistry.observeVerifiedSession(
            PenpotWorkspaceMetadata(sid(1), null, null, "none"), 100L
        ))
        assertTrue(PenpotSessionRegistry.observeVerifiedSession(
            PenpotWorkspaceMetadata(sid(2), null, "Loading file", "loading"), 101L
        ))
        assertEquals(PenpotSessionRegistry.Selection.NoReadySessions(2), PenpotSessionRegistry.selection())
        assertFalse(PenpotSessionRegistry.selectSession(sid(1)))
        assertFalse(PenpotSessionRegistry.selectSession(sid(2)))
    }

    @Test fun refreshCanPromoteDashboardSessionAfterFileOpens() {
        PenpotSessionRegistry.clear()
        val id = sid(3)
        assertTrue(PenpotSessionRegistry.observeVerifiedSession(
            PenpotWorkspaceMetadata(id, null, null, "none"), 100L
        ))
        assertTrue(PenpotSessionRegistry.observeVerifiedSession(
            PenpotWorkspaceMetadata(id, "file-3", "Design file", "ready"), 200L
        ))
        val session = PenpotSessionRegistry.snapshot().single()
        assertEquals("file-3", session.fileId)
        assertEquals("Design file", session.fileName)
        assertEquals(PenpotSessionRegistry.Status.ACTIVE, session.status)
        assertEquals(100L, session.connectedAtEpochMs)
        assertEquals(200L, session.lastSeenAtEpochMs)
    }

    @Test fun rejectsInvalidWorkspaceStateAndOversizedFileMetadata() {
        PenpotSessionRegistry.clear()
        assertTrue(runCatching {
            PenpotSessionRegistry.observeVerifiedSession(
                PenpotWorkspaceMetadata(sid(1), null, null, "unknown"), 100L
            )
        }.isFailure)
        assertTrue(runCatching {
            PenpotSessionRegistry.observeVerifiedSession(
                PenpotWorkspaceMetadata(sid(2), "x".repeat(129), null, "ready"), 100L
            )
        }.isFailure)
        assertTrue(runCatching {
            PenpotSessionRegistry.observeVerifiedSession(
                PenpotWorkspaceMetadata(sid(3), null, "x".repeat(257), "ready"), 100L
            )
        }.isFailure)
    }

    @Test fun requiresExplicitChoiceBetweenSessions() {
        PenpotSessionRegistry.clear()
        val first = sid(1)
        val second = sid(2)
        assertTrue(PenpotSessionRegistry.observeConnectedSession(first, "Tab one", 100L))
        assertTrue(PenpotSessionRegistry.observeConnectedSession(second, "Tab two", 101L))
        assertEquals(PenpotSessionRegistry.Selection.OwnerSelectionRequired(2), PenpotSessionRegistry.selection())
        assertTrue(PenpotSessionRegistry.selectSession(second))
        assertEquals(PenpotSessionRegistry.Selection.Selected(second), PenpotSessionRegistry.selection())
    }

    @Test fun neverSilentlyEvictsWhenAtCapacity() {
        PenpotSessionRegistry.clear()
        repeat(PenpotSessionRegistry.MAX_SESSIONS) { index ->
            assertTrue(PenpotSessionRegistry.observeConnectedSession(sid(index + 1), "Tab $index", index.toLong()))
        }
        assertFalse(PenpotSessionRegistry.observeConnectedSession(sid(20), "Overflow", 99L))
        assertEquals(PenpotSessionRegistry.MAX_SESSIONS, PenpotSessionRegistry.snapshot().size)
    }

    @Test fun failedSessionCannotRemainSelected() {
        PenpotSessionRegistry.clear()
        val id = sid(1)
        PenpotSessionRegistry.observeConnectedSession(id, "Design tab", 100L)
        assertTrue(PenpotSessionRegistry.selectSession(id))
        assertTrue(PenpotSessionRegistry.markRequestFailed(id, PenpotSessionRegistry.FailureKind.TAB_SUSPENDED))
        assertEquals(PenpotSessionRegistry.Selection.NoReadySessions(1), PenpotSessionRegistry.selection())
    }

    @Test fun disconnectClearsSelectedSession() {
        PenpotSessionRegistry.clear()
        val id = sid(1)
        PenpotSessionRegistry.observeConnectedSession(id, "Design tab", 100L)
        PenpotSessionRegistry.selectSession(id)
        assertTrue(PenpotSessionRegistry.disconnectSession(id))
        assertEquals(PenpotSessionRegistry.Selection.NoSessions, PenpotSessionRegistry.selection())
    }
}

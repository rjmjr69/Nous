package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PenpotConnectionHealthPolicyTest {
    @Test
    fun detectsOldPluginAgainstNewServerHandshake() {
        assertEquals(
            PenpotConnectionHealthPolicy.Failure.PLUGIN_PROTOCOL_MISMATCH,
            PenpotConnectionHealthPolicy.classify(
                IllegalStateException("WebSocket connection closed (code 1008): Expected connection metadata; please update the Penpot MCP plugin.")
            )
        )
    }

    @Test
    fun detectsNewPluginAgainstOldEditorApi() {
        assertEquals(
            PenpotConnectionHealthPolicy.Failure.EDITOR_API_MISMATCH,
            PenpotConnectionHealthPolicy.classify(
                IllegalStateException("The connected Penpot build is missing Plugin API support that this MCP plugin needs (for example penpot.waitForSave).")
            )
        )
    }

    @Test
    fun distinguishesAuthorizedClientFromUnreadyDesignTab() {
        assertEquals(
            PenpotConnectionHealthPolicy.Failure.TAB_NOT_READY,
            PenpotConnectionHealthPolicy.classify(
                IllegalStateException("No Penpot sessions are connected. Please connect the Penpot MCP plugin and retry.")
            )
        )
    }

    @Test
    fun detectsBrowserSuspensionAndHandshakeTimeout() {
        assertEquals(
            PenpotConnectionHealthPolicy.Failure.TAB_SUSPENDED,
            PenpotConnectionHealthPolicy.classify(
                IllegalStateException("The Penpot plugin tab has been frozen by the browser and cannot run tasks.")
            )
        )
        assertEquals(
            PenpotConnectionHealthPolicy.Failure.HANDSHAKE_TIMEOUT,
            PenpotConnectionHealthPolicy.classify(
                IllegalStateException("Connection initialization timed out after 10 seconds.")
            )
        )
    }

    @Test
    fun detectsOriginRejectionAndSessionReplacement() {
        assertEquals(
            PenpotConnectionHealthPolicy.Failure.ORIGIN_REJECTED,
            PenpotConnectionHealthPolicy.classify(
                IllegalStateException("Rejected WebSocket connection: Origin is not allowed by allowlist.")
            )
        )
        assertEquals(
            PenpotConnectionHealthPolicy.Failure.SESSION_REPLACED,
            PenpotConnectionHealthPolicy.classify(
                IllegalStateException("Connection replaced by a newer connection for this session.")
            )
        )
    }

    @Test
    fun detectsAuthenticationFailure() {
        assertEquals(
            PenpotConnectionHealthPolicy.Failure.AUTHENTICATION,
            PenpotConnectionHealthPolicy.classify(
                IllegalStateException("401 Unauthorized: invalid bearer token.")
            )
        )
    }

    @Test
    fun unknownErrorsNeverLeakRawServerText() {
        val raw = "internal proxy trace secret=should-not-appear"
        val diagnosis = PenpotConnectionHealthPolicy.asSafeException(IllegalStateException(raw))
        assertEquals(
            PenpotConnectionHealthPolicy.userMessage(PenpotConnectionHealthPolicy.Failure.UNKNOWN),
            diagnosis.message
        )
        assertFalse(diagnosis.message.orEmpty().contains("should-not-appear"))
        assertFalse(diagnosis.message.orEmpty().contains("internal proxy trace"))
    }

    @Test
    fun mapsMissingSessionToReconnectStateAndClearsSelection() {
        PenpotSessionRegistry.clear()
        assertTrue(PenpotSessionRegistry.observeVerifiedSession(
            PenpotWorkspaceMetadata("abcdefghij", null, "Test file", "ready"),
            100L
        ))
        assertTrue(PenpotSessionRegistry.selectSession("abcdefghij"))

        val safe = PenpotConnectionHealthPolicy.asSafeException(
            IllegalStateException("No Penpot sessions are connected."),
            "abcdefghij"
        )

        assertTrue(safe.message.orEmpty().contains("no design-tab plugin session is ready"))
        assertEquals(
            PenpotSessionRegistry.Status.RECONNECT_REQUIRED,
            PenpotSessionRegistry.snapshot().single().status
        )
        assertEquals(PenpotSessionRegistry.Selection.SelectedSessionUnavailable, PenpotSessionRegistry.selection())
        PenpotSessionRegistry.clear()
    }

    @Test
    fun leavesOtherSessionsAndTheirSelectionUntouched() {
        PenpotSessionRegistry.clear()
        PenpotSessionRegistry.observeVerifiedSession(
            PenpotWorkspaceMetadata("abcdefghij", null, "First", "ready"), 100L
        )
        PenpotSessionRegistry.observeVerifiedSession(
            PenpotWorkspaceMetadata("klmnopqrst", null, "Second", "ready"), 101L
        )
        assertTrue(PenpotSessionRegistry.selectSession("klmnopqrst"))

        PenpotConnectionHealthPolicy.asSafeException(
            IllegalStateException("No Penpot sessions are connected."),
            "abcdefghij"
        )

        assertEquals("klmnopqrst", PenpotSessionRegistry.selectedSessionId())
        PenpotSessionRegistry.clear()
    }
}

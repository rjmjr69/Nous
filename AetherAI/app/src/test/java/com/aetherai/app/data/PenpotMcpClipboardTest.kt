package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PenpotMcpClipboardTest {
    @Test
    fun clearsOnlyTheExactLabeledPenpotKeyClip() {
        assertTrue(PenpotMcpClipboard.matchesOwnedClip(
            PenpotMcpClipboard.CLIP_LABEL,
            "opaque-mcp-key",
            "opaque-mcp-key"
        ))
        assertFalse(PenpotMcpClipboard.matchesOwnedClip(
            "Other clipboard item",
            "opaque-mcp-key",
            "opaque-mcp-key"
        ))
        assertFalse(PenpotMcpClipboard.matchesOwnedClip(
            PenpotMcpClipboard.CLIP_LABEL,
            "new clipboard content",
            "opaque-mcp-key"
        ))
        assertFalse(PenpotMcpClipboard.matchesOwnedClip(
            PenpotMcpClipboard.CLIP_LABEL,
            "opaque-mcp-key",
            ""
        ))
    }

    @Test
    fun clipboardLifetimeIsBounded() {
        assertTrue(PenpotMcpClipboard.CLEAR_AFTER_MILLIS in 1_000L..120_000L)
    }
}

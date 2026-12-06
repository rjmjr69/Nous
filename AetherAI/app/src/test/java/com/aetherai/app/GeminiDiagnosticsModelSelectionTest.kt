package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class GeminiDiagnosticsModelSelectionTest {
    @Test fun onlyKnownModelsAreSelectedFromLiveCatalog() {
        val available = setOf("gemini-3.5-flash", "gemini-3.5-flash-lite", "gemini-2.5-flash")
        val preferred = listOf("gemini-3.5-flash", "gemini-3.5-flash-lite", "gemini-2.5-flash")
        assertEquals("gemini-3.5-flash", preferred.firstOrNull { it in available })
    }
    @Test fun unknownOrUnavailableModelsAreNotSelected() {
        val available = setOf("gemini-3.8-flash", "gemini-4-argon")
        val preferred = listOf("gemini-3.5-flash", "gemini-3.5-flash-lite", "gemini-2.5-flash")
        assertNull(preferred.firstOrNull { it in available })
    }
}

package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class GeminiDiagnosticsTest {
    @Test
    fun prefersCurrentStableGeminiFlashModel() {
        assertEquals(
            "gemini-3.8-flash",
            GeminiDiagnostics.selectPreferredTestModel(
                listOf("gemini-3.5-flash-lite", "gemini-3.8-flash", "gemini-3.6-flash")
            )
        )
    }

    @Test
    fun fallsBackToCurrentFreeTierFlashLiteWhen3Point8IsUnavailable() {
        assertEquals(
            "gemini-3.5-flash-lite",
            GeminiDiagnostics.selectPreferredTestModel(listOf("gemini-3.5-flash-lite", "gemini-2.5-flash"))
        )
    }

    @Test
    fun doesNotSelectRetiredOrUnverifiedLegacyModels() {
        assertEquals(
            "",
            GeminiDiagnostics.selectPreferredTestModel(listOf("gemini-2.5-flash", "gemini-2.5-flash-lite"))
        )
    }

    @Test
    fun acceptsModelNamesWithApiPrefix() {
        assertEquals(
            "gemini-3.8-flash",
            GeminiDiagnostics.selectPreferredTestModel(listOf("models/gemini-3.8-flash"))
        )
    }
}

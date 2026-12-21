package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ProviderAttributionFormatterTest {
    @Test fun missingActualProviderIsNotInferredFromConfiguredRoute() {
        assertEquals("Not reported", ProviderAttributionFormatter.actualServingProvider(null))
        assertEquals("Not reported", ProviderAttributionFormatter.actualServingProvider(""))
        assertEquals("Not reported", ProviderAttributionFormatter.actualServingProvider("   "))
    }

    @Test fun reportedActualProviderIsTrimmedAndPreserved() {
        assertEquals("Upstream-A", ProviderAttributionFormatter.actualServingProvider("  Upstream-A  "))
    }

    @Test fun providerLabelCannotInjectControlCharactersOrMultipleLines() {
        assertEquals(
            "Upstream-A served",
            ProviderAttributionFormatter.actualServingProvider("Upstream-A\nserved\u0000")
        )
    }

    @Test fun providerLabelCannotInjectBidirectionalOverrideOrIsolationControls() {
        assertEquals(
            "OpenAI Upstream",
            ProviderAttributionFormatter.actualServingProvider("OpenAI \u202EUpstream\u202C")
        )
        assertEquals(
            "Provider",
            ProviderAttributionFormatter.actualServingProvider("\u2066Provider\u2069")
        )
    }

    @Test fun providerLabelCannotReorderTextWithDirectionalMarks() {
        assertEquals(
            "Upstream Provider",
            ProviderAttributionFormatter.actualServingProvider("Upstream\u200F Provider\u200E")
        )
        assertEquals(
            "Provider",
            ProviderAttributionFormatter.actualServingProvider("\u061CProvider")
        )
    }

    @Test fun providerLabelIsBoundedForTranscriptAndDiagnostics() {
        assertEquals(
            "A".repeat(80),
            ProviderAttributionFormatter.actualServingProvider("A".repeat(120))
        )
    }
}

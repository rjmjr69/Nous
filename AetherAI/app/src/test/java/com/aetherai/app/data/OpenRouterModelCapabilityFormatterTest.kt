package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class OpenRouterModelCapabilityFormatterTest {
    @Test fun formatsMultimodalToolsAndContextCapabilities() {
        assertEquals(
            listOf("Vision", "Audio", "Video", "Tools", "128K context", "8K max output"),
            OpenRouterModelCapabilityFormatter.labels(
                setOf("text", "image", "audio", "video"),
                setOf("text", "audio"),
                true,
                131_072,
                8_192
            )
        )
    }

    @Test fun omitsCapabilitiesThatAreNotPresent() {
        assertEquals(
            emptyList<String>(),
            OpenRouterModelCapabilityFormatter.labels(setOf("text"), setOf("text"), false, null, null)
        )
    }

    @Test fun doesNotAdvertiseNonPositiveContextLimits() {
        assertEquals(
            emptyList<String>(),
            OpenRouterModelCapabilityFormatter.labels(setOf("text"), setOf("text"), false, 0, -1)
        )
    }
}

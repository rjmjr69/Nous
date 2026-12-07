package com.aetherai.app.ui

import com.aetherai.app.data.OpenRouterEndpointHealth
import com.aetherai.app.data.OpenRouterProviderEndpoint
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenRouterEndpointHealthPresentationTest {
    @Test
    fun displaysProviderReportedMetricsWithoutInterpretingStatusCode() {
        val endpoint = OpenRouterProviderEndpoint(
            modelId = "openai/example",
            providerTag = "provider-a",
            providerName = "Provider A",
            prices = mapOf("prompt" to "0", "completion" to "0", "request" to "0", "image" to "0"),
            supportsTools = false,
            contextLength = null,
            maxCompletionTokens = null,
            quantization = null,
            health = OpenRouterEndpointHealth(
                providerStatus = 0,
                uptimeLast30m = 99.5,
                latencyP50 = 0.25,
                throughputP50 = 45.2
            )
        )

        assertEquals(
            "Provider A: status code 0 · 30m uptime 99.5% · latency p50 0.25 · throughput p50 45.2",
            OpenRouterEndpointHealthPresentation.row(endpoint)
        )
    }

    @Test
    fun missingMetricsAreReportedAsUnavailableRatherThanHealthy() {
        val endpoint = OpenRouterProviderEndpoint(
            modelId = "openai/example",
            providerTag = "provider-a",
            providerName = "Provider A",
            prices = emptyMap(),
            supportsTools = false,
            contextLength = null,
            maxCompletionTokens = null,
            quantization = null
        )

        assertEquals(
            "Provider A: health metrics unavailable",
            OpenRouterEndpointHealthPresentation.row(endpoint)
        )
    }
}

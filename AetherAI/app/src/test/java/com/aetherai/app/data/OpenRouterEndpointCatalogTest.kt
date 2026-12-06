package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

class OpenRouterEndpointCatalogTest {
    private val model = "nous/test-model"

    @Test fun onlyCompleteZeroPricedEndpointsAreEligible() {
        val json = """{"data":{"endpoints":[
            {"tag":"free-a","provider_name":"Free A","pricing":{"prompt":"0","completion":"0","request":"0","image":"0"},"supported_parameters":["tools"]},
            {"tag":"paid-b","provider_name":"Paid B","pricing":{"prompt":"0","completion":"0","request":"0","image":"0.0001"},"supported_parameters":["tools"]},
            {"tag":"missing-c","provider_name":"Missing C","pricing":{"prompt":"0","completion":"0","request":"0"},"supported_parameters":["tools"]},
            {"tag":"bad-d","provider_name":"Bad D","pricing":{"prompt":"0","completion":"0","request":"0","image":"unknown"},"supported_parameters":["tools"]}
        ]}}"""
        val endpoints = OpenRouterEndpointCatalog.parse(model, json)
        assertEquals(4, endpoints.size)
        assertTrue(endpoints.first { it.providerTag == "free-a" }.isVerifiedFree())
        assertFalse(endpoints.first { it.providerTag == "paid-b" }.isVerifiedFree())
        assertFalse(endpoints.first { it.providerTag == "missing-c" }.isVerifiedFree())
        assertFalse(endpoints.first { it.providerTag == "bad-d" }.isVerifiedFree())
    }

    @Test fun toolAllowlistIsStrictSubsetOfVerifiedFreeEndpoints() {
        val json = """{"data":{"endpoints":[
            {"tag":"tool-free","pricing":{"prompt":"0","completion":"0","request":"0","image":"0"},"supported_parameters":["tools"]},
            {"tag":"chat-free","pricing":{"prompt":"0","completion":"0","request":"0","image":"0"},"supported_parameters":["temperature"]},
            {"tag":"paid-tool","pricing":{"prompt":"0","completion":"0","request":"0","image":"1"},"supported_parameters":["tools"]}
        ]}}"""
        val endpoints = OpenRouterEndpointCatalog.parse(model, json)
        OpenRouterEndpointCatalog.replace(model, endpoints, updatedAtMillis = 1_000L)
        assertEquals(listOf("chat-free", "tool-free"), OpenRouterEndpointCatalog.freeProviderTagsFor(model, now = 1_001L))
        assertEquals(listOf("tool-free"), OpenRouterEndpointCatalog.freeProviderTagsFor(model, requireTools = true, now = 1_001L))
    }

    @Test fun staleEndpointMetadataCannotAuthorizeFreeRoute() {
        val endpoints = OpenRouterEndpointCatalog.parse(model, """{"data":{"endpoints":[
            {"tag":"free","pricing":{"prompt":"0","completion":"0","request":"0","image":"0"}}
        ]}}""")
        OpenRouterEndpointCatalog.replace(model, endpoints, updatedAtMillis = 1_000L)
        assertTrue(OpenRouterEndpointCatalog.freeProviderTagsFor(model, now = 1_000L + OpenRouterEndpointCatalog.MAX_AGE_MILLIS + 1L).isEmpty())
    }

 
    @Test fun parsesProviderHealthMetricsWithoutChangingFreeRouteEligibility() {
        val json = """{"data":{"endpoints":[
            {
                "tag":"healthy-free",
                "provider_name":"Healthy Free",
                "pricing":{"prompt":"0","completion":"0","request":"0","image":"0"},
                "supported_parameters":["tools"],
                "status":0,
                "uptime_last_5m":100.0,
                "uptime_last_30m":99.5,
                "uptime_last_1d":99.8,
                "latency_last_30m":{"p50":0.25,"p75":0.35,"p90":0.48,"p99":0.85},
                "throughput_last_30m":{"p50":45.2,"p75":38.5,"p90":28.3,"p99":15.1}
            }
        ]}}"""
        val endpoint = OpenRouterEndpointCatalog.parse(model, json).single()

        assertEquals(0, endpoint.health.providerStatus)
        assertEquals(100.0, endpoint.health.uptimeLast5m!!, 0.001)
        assertEquals(99.5, endpoint.health.uptimeLast30m!!, 0.001)
        assertEquals(99.8, endpoint.health.uptimeLast1d!!, 0.001)
        assertEquals(0.25, endpoint.health.latencyP50!!, 0.001)
        assertEquals(0.85, endpoint.health.latencyP99!!, 0.001)
        assertEquals(45.2, endpoint.health.throughputP50!!, 0.001)
        assertEquals(15.1, endpoint.health.throughputP99!!, 0.001)
        assertTrue(endpoint.health.hasMetrics)

        OpenRouterEndpointCatalog.replace(model, listOf(endpoint), updatedAtMillis = 1_000L)
        assertEquals(listOf("healthy-free"), OpenRouterEndpointCatalog.freeProviderTagsFor(model, now = 1_001L))
    }

    @Test fun invalidHealthMetricsAreIgnoredWithoutChangingVerifiedPriceData() {
        val json = """{"data":{"endpoints":[
            {
                "tag":"bad-health",
                "pricing":{"prompt":"0","completion":"0","request":"0","image":"0"},
                "status":-1,
                "uptime_last_5m":101,
                "uptime_last_30m":-1,
                "latency_last_30m":{"p50":-0.1,"p90":"NaN"},
                "throughput_last_30m":{"p50":-5}
            }
        ]}}"""
        val endpoint = OpenRouterEndpointCatalog.parse(model, json).single()

        assertNull(endpoint.health.providerStatus)
        assertNull(endpoint.health.uptimeLast5m)
        assertNull(endpoint.health.uptimeLast30m)
        assertNull(endpoint.health.latencyP50)
        assertNull(endpoint.health.latencyP90)
        assertNull(endpoint.health.throughputP50)
        assertFalse(endpoint.health.hasMetrics)
        assertTrue(endpoint.isVerifiedFree())
    }

    @Test fun malformedProviderTagsAreRejected() {
        val endpoints = OpenRouterEndpointCatalog.parse(model, """{"data":{"endpoints":[
            {"tag":"../unexpected","pricing":{"prompt":"0","completion":"0","request":"0","image":"0"}},
            {"tag":"good-tag","pricing":{"prompt":"0","completion":"0","request":"0","image":"0"}}
        ]}}""")
        assertEquals(listOf("good-tag"), endpoints.map { it.providerTag })
    }
}

package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test fun malformedProviderTagsAreRejected() {
        val endpoints = OpenRouterEndpointCatalog.parse(model, """{"data":{"endpoints":[
            {"tag":"../unexpected","pricing":{"prompt":"0","completion":"0","request":"0","image":"0"}},
            {"tag":"good-tag","pricing":{"prompt":"0","completion":"0","request":"0","image":"0"}}
        ]}}""")
        assertEquals(listOf("good-tag"), endpoints.map { it.providerTag })
    }
}

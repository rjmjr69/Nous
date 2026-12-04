package com.aetherai.app

import com.aetherai.app.data.OpenRouterProviderEndpoint
import com.aetherai.app.data.OpenRouterProviderRoutingPolicy
import org.junit.Assert.*
import org.junit.Test

class OpenRouterProviderRoutingPolicyTest {
    private fun endpoint(
        tag: String,
        pricing: Map<String, String>,
        parameters: Set<String> = emptySet()
    ) = OpenRouterProviderEndpoint(tag, tag, pricing, parameters)

    private fun zeroPrices() = mapOf(
        "prompt" to "0",
        "completion" to "0",
        "request" to "0",
        "image" to "0"
    )

    @Test fun onlyCompleteZeroPricedEndpointsAreEligible() {
        val endpoints = listOf(
            endpoint("free-a", zeroPrices()),
            endpoint("paid", zeroPrices() + ("completion" to "0.000001")),
            endpoint("unknown", mapOf("prompt" to "0", "completion" to "0", "request" to "0")),
            endpoint("malformed", zeroPrices() + ("image" to "not-a-price"))
        )
        assertEquals(listOf("free-a"), OpenRouterProviderRoutingPolicy.verifiedFreeProviderTags(endpoints))
    }

    @Test fun requiredToolSupportIsCheckedPerEndpoint() {
        val endpoints = listOf(
            endpoint("free-text", zeroPrices(), setOf("response_format")),
            endpoint("free-tools", zeroPrices(), setOf("tools", "response_format"))
        )
        assertEquals(
            listOf("free-tools"),
            OpenRouterProviderRoutingPolicy.verifiedFreeProviderTags(endpoints, setOf("tools"))
        )
    }

    @Test fun freeOnlyConfigPinsProvidersDisablesFallbackAndSetsZeroCeilings() {
        val config = OpenRouterProviderRoutingPolicy.freeOnlyProviderConfig(listOf("free-b", "free-a", "free-a"))
        assertNotNull(config)
        assertEquals(listOf("free-a", "free-b"), (0 until config!!.getJSONArray("only").length()).map { config.getJSONArray("only").getString(it) })
        assertFalse(config.getBoolean("allow_fallbacks"))
        assertTrue(config.getBoolean("require_parameters"))
        val price = config.getJSONObject("max_price")
        listOf("prompt", "completion", "request", "image").forEach { assertEquals(0.0, price.getDouble(it), 0.0) }
    }

    @Test fun emptyOrInvalidAllowlistFailsClosed() {
        assertNull(OpenRouterProviderRoutingPolicy.freeOnlyProviderConfig(emptyList()))
        assertNull(OpenRouterProviderRoutingPolicy.freeOnlyProviderConfig(listOf("", " ")))
    }
}

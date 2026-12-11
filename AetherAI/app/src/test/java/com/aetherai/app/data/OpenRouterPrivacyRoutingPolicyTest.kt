package com.aetherai.app.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenRouterPrivacyRoutingPolicyTest {
    @Test
    fun disabledPrivacyModeDoesNotChangeProviderDefaults() {
        val payload = JSONObject("""{"model":"vendor/model","messages":[]}""")
        val result = OpenRouterPrivacyRoutingPolicy.apply(payload, enabled = false)
        assertSame(payload, result)
        assertFalse(result.has("provider"))
    }

    @Test
    fun strictPrivacyAddsZdrAndNoCollectionToSmartRouting() {
        val payload = JSONObject("""{"model":"vendor/model","messages":[]}""")
        OpenRouterPrivacyRoutingPolicy.apply(payload, enabled = true)
        val provider = payload.getJSONObject("provider")
        assertTrue(provider.getBoolean("zdr"))
        assertEquals("deny", provider.getString("data_collection"))
        assertEquals("vendor/model", payload.getString("model"))
    }

    @Test
    fun strictPrivacyPreservesFreeOnlyAllowlistZeroPriceAndNoFallbacks() {
        val payload = JSONObject("""{
            "provider":{
                "only":["free-a","free-b"],
                "allow_fallbacks":false,
                "max_price":{"prompt":0,"completion":0,"request":0,"image":0}
            }
        }""")
        OpenRouterPrivacyRoutingPolicy.apply(payload, enabled = true)
        val provider = payload.getJSONObject("provider")
        assertEquals(2, provider.getJSONArray("only").length())
        assertFalse(provider.getBoolean("allow_fallbacks"))
        assertEquals(0.0, provider.getJSONObject("max_price").getDouble("prompt"), 0.0)
        assertEquals(0.0, provider.getJSONObject("max_price").getDouble("completion"), 0.0)
        assertTrue(provider.getBoolean("zdr"))
        assertEquals("deny", provider.getString("data_collection"))
    }

    @Test
    fun strictPrivacyMergesWithCacheAwareFastestFreeOnlyConfig() {
        val providerConfig = OpenRouterProviderRoutingPolicy.buildProviderConfig(
            allowedTags = listOf("free-a"),
            requireParameters = false,
            preferredMaxLatencyP90Seconds =
                OpenRouterProviderRoutingPolicy.FASTEST_PREFERRED_MAX_LATENCY_P90_SECONDS
        )!!
        val payload = JSONObject().put("provider", providerConfig)

        OpenRouterPrivacyRoutingPolicy.apply(payload, enabled = true)

        val provider = payload.getJSONObject("provider")
        assertEquals("free-a", provider.getJSONArray("only").getString(0))
        assertTrue(provider.getBoolean("allow_fallbacks"))
        assertEquals(3.0, provider.getJSONObject("preferred_max_latency").getDouble("p90"), 0.0)
        assertFalse(provider.has("sort"))
        assertFalse(provider.has("order"))
        assertEquals(0.0, provider.getJSONObject("max_price").getDouble("prompt"), 0.0)
        assertEquals(0.0, provider.getJSONObject("max_price").getDouble("completion"), 0.0)
        assertTrue(provider.getBoolean("zdr"))
        assertEquals("deny", provider.getString("data_collection"))
    }
}

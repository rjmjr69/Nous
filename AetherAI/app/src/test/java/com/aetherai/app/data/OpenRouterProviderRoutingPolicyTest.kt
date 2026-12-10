package com.aetherai.app.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenRouterProviderRoutingPolicyTest {
    @Test fun freeOnlyRouteRequiresOwnerConfirmedByokExclusion() {
        val options = ChatOptions(freeOnlyMode = true, allowPaidApi = false)
        assertFalse(OpenRouterProviderRoutingPolicy.isFreeOnlyRouteEligible(options, listOf("free-a")))
        assertTrue(OpenRouterProviderRoutingPolicy.isFreeOnlyRouteEligible(
            options.copy(openRouterByokDisabledConfirmed = true), listOf("free-a")
        ))
        assertFalse(OpenRouterProviderRoutingPolicy.isFreeOnlyRouteEligible(
            options.copy(openRouterByokDisabledConfirmed = true), emptyList()
        ))
    }

    @Test fun requestRestrictsProvidersToVerifiedAllowlistAndAllowsSafeFailover() {
        val config = OpenRouterProviderRoutingPolicy.buildProviderConfig(listOf("free-a", "free-b"), requireParameters = false)!!
        assertEquals(2, config.getJSONArray("only").length())
        assertEquals("free-a", config.getJSONArray("only").getString(0))
        assertEquals("free-b", config.getJSONArray("only").getString(1))
        assertTrue(config.getBoolean("allow_fallbacks"))
        assertFalse(config.has("order"))
        assertEquals(0.0, config.getJSONObject("max_price").getDouble("prompt"), 0.0)
        assertEquals(0.0, config.getJSONObject("max_price").getDouble("completion"), 0.0)
        assertEquals(0.0, config.getJSONObject("max_price").getDouble("request"), 0.0)
        assertEquals(0.0, config.getJSONObject("max_price").getDouble("image"), 0.0)
        assertFalse(config.has("require_parameters"))
    }

    @Test fun toolRequestsRequireProviderParameterSupport() {
        val config = OpenRouterProviderRoutingPolicy.buildProviderConfig(listOf("tool-free"), requireParameters = true)!!
        assertTrue(config.getBoolean("require_parameters"))
    }

    @Test fun emptyOrMalformedAllowlistFailsClosed() {
        assertNull(OpenRouterProviderRoutingPolicy.buildProviderConfig(emptyList(), false))
        assertNull(OpenRouterProviderRoutingPolicy.buildProviderConfig(listOf("../provider"), false))
    }

    @Test fun paidAuthorizationAndFreeOnlyPreferenceRemainSeparate() {
        assertTrue(OpenRouterProviderRoutingPolicy.isFreeOnlyEnforced(ChatOptions(freeOnlyMode = true, allowPaidApi = true)))
        assertTrue(OpenRouterProviderRoutingPolicy.isFreeOnlyEnforced(ChatOptions(freeOnlyMode = false, allowPaidApi = false)))
        assertFalse(OpenRouterProviderRoutingPolicy.isFreeOnlyEnforced(ChatOptions(freeOnlyMode = false, allowPaidApi = true)))
    }
    @Test fun fastestUsesSoftLatencyPreferenceWithoutBypassingDefaultRouter() {
        val fastest = OpenRouterProviderRoutingPolicy.latencyPreferenceForRoutingMode(
            ChatOptions(routingModeLabel = "Fastest")
        )
        assertEquals(2.0, fastest?.p50Seconds ?: -1.0, 0.0)
        assertEquals(5.0, fastest?.p90Seconds ?: -1.0, 0.0)
        assertEquals(fastest, OpenRouterProviderRoutingPolicy.latencyPreferenceForRoutingMode(
            ChatOptions(routingModeLabel = "fastest")
        ))
        assertNull(OpenRouterProviderRoutingPolicy.latencyPreferenceForRoutingMode(
            ChatOptions(routingModeLabel = "Smart")
        ))
    }

    @Test fun providerConfigPreservesAdaptiveRoutingAndHardFreeOnlyGuards() {
        val fastest = OpenRouterProviderRoutingPolicy.buildProviderConfig(
            listOf("free-a"),
            requireParameters = false,
            latencyPreference = OpenRouterProviderRoutingPolicy.latencyPreferenceForRoutingMode(ChatOptions(routingModeLabel = "Fastest"))
        )!!
        assertTrue(fastest.has("preferred_max_latency"))
        assertEquals(2.0, fastest.getJSONObject("preferred_max_latency").getDouble("p50"), 0.0)
        assertEquals(5.0, fastest.getJSONObject("preferred_max_latency").getDouble("p90"), 0.0)
        assertFalse(fastest.has("sort"))
        assertFalse(fastest.has("order"))
        assertTrue(fastest.getBoolean("allow_fallbacks"))
        assertEquals("free-a", fastest.getJSONArray("only").getString(0))
        assertEquals(0.0, fastest.getJSONObject("max_price").getDouble("prompt"), 0.0)
        assertEquals(0.0, fastest.getJSONObject("max_price").getDouble("completion"), 0.0)

        val smart = OpenRouterProviderRoutingPolicy.buildProviderConfig(
            listOf("free-a"),
            requireParameters = false,
            latencyPreference = OpenRouterProviderRoutingPolicy.latencyPreferenceForRoutingMode(ChatOptions(routingModeLabel = "Smart"))
        )!!
        assertFalse(smart.has("preferred_max_latency"))
        assertFalse(smart.has("sort"))
        assertFalse(smart.has("order"))
        assertTrue(smart.getBoolean("allow_fallbacks"))
        assertEquals("free-a", smart.getJSONArray("only").getString(0))
    }

}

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
    @Test fun fastestUsesSoftLatencyPreferenceWithoutOverridingAdaptiveRouter() {
        assertEquals(
            3.0,
            OpenRouterProviderRoutingPolicy.preferredMaxLatencyP90SecondsForRoutingMode(
                ChatOptions(routingModeLabel = "Fastest")
            )!!,
            0.0
        )
        assertEquals(
            3.0,
            OpenRouterProviderRoutingPolicy.preferredMaxLatencyP90SecondsForRoutingMode(
                ChatOptions(routingModeLabel = "fastest")
            )!!,
            0.0
        )
        assertNull(
            OpenRouterProviderRoutingPolicy.preferredMaxLatencyP90SecondsForRoutingMode(
                ChatOptions(routingModeLabel = "Smart")
            )
        )
    }

    @Test fun fastestProviderConfigPreservesAllowlistZeroPriceCapAndAdaptiveRouting() {
        val fastest = OpenRouterProviderRoutingPolicy.buildProviderConfig(
            listOf("free-a", "free-b"),
            requireParameters = false,
            preferredMaxLatencyP90Seconds =
                OpenRouterProviderRoutingPolicy.preferredMaxLatencyP90SecondsForRoutingMode(
                    ChatOptions(routingModeLabel = "Fastest")
                )
        )!!
        assertEquals(2, fastest.getJSONArray("only").length())
        assertEquals("free-a", fastest.getJSONArray("only").getString(0))
        assertEquals("free-b", fastest.getJSONArray("only").getString(1))
        assertEquals(3.0, fastest.getJSONObject("preferred_max_latency").getDouble("p90"), 0.0)
        assertFalse(fastest.has("sort"))
        assertFalse(fastest.has("order"))
        assertTrue(fastest.getBoolean("allow_fallbacks"))
        assertEquals(0.0, fastest.getJSONObject("max_price").getDouble("prompt"), 0.0)
        assertEquals(0.0, fastest.getJSONObject("max_price").getDouble("completion"), 0.0)
        assertEquals(0.0, fastest.getJSONObject("max_price").getDouble("request"), 0.0)
        assertEquals(0.0, fastest.getJSONObject("max_price").getDouble("image"), 0.0)

        val smart = OpenRouterProviderRoutingPolicy.buildProviderConfig(
            listOf("free-a"),
            requireParameters = false,
            preferredMaxLatencyP90Seconds =
                OpenRouterProviderRoutingPolicy.preferredMaxLatencyP90SecondsForRoutingMode(
                    ChatOptions(routingModeLabel = "Smart")
                )
        )!!
        assertFalse(smart.has("preferred_max_latency"))
        assertFalse(smart.has("sort"))
        assertFalse(smart.has("order"))
        assertTrue(smart.getBoolean("allow_fallbacks"))
    }

    @Test fun invalidLatencyPreferenceDoesNotAlterOrBreakFreeOnlyConfig() {
        val invalid = listOf(Double.NaN, Double.POSITIVE_INFINITY, -1.0, 61.0)
        invalid.forEach { value ->
            val config = OpenRouterProviderRoutingPolicy.buildProviderConfig(
                listOf("free-a"),
                requireParameters = false,
                preferredMaxLatencyP90Seconds = value
            )!!
            assertFalse(config.has("preferred_max_latency"))
            assertFalse(config.has("sort"))
            assertEquals(0.0, config.getJSONObject("max_price").getDouble("prompt"), 0.0)
        }
    }

}

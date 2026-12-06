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

    @Test fun freeOnlyRestrictsEligibleProvidersWithoutDisablingOpenRouterDynamicRouting() {
        val config = OpenRouterProviderRoutingPolicy.buildProviderConfig(listOf("free-a", "free-b"), requireParameters = false)!!
        assertFalse(config.has("order"))
        assertEquals(2, config.getJSONArray("only").length())
        assertFalse(config.getBoolean("allow_fallbacks"))
        assertEquals(0.0, config.getJSONObject("max_price").getDouble("prompt"), 0.0)
        assertEquals(0.0, config.getJSONObject("max_price").getDouble("completion"), 0.0)
        assertEquals(0.0, config.getJSONObject("max_price").getDouble("request"), 0.0)
        assertEquals(0.0, config.getJSONObject("max_price").getDouble("image"), 0.0)
        assertFalse(config.has("require_parameters"))
    }

    @Test fun fastestModeRequestsLowestLatencyButSmartLeavesDefaultRouterUntouched() {
        assertEquals("latency", OpenRouterProviderRoutingPolicy.sortForRoutingMode(
            ChatOptions(routingModeLabel = "Fastest")
        ))
        assertNull(OpenRouterProviderRoutingPolicy.sortForRoutingMode(
            ChatOptions(routingModeLabel = "Smart")
        ))
        val fastest = OpenRouterProviderRoutingPolicy.buildProviderConfig(
            listOf("free-a"), requireParameters = false,
            sort = OpenRouterProviderRoutingPolicy.sortForRoutingMode(ChatOptions(routingModeLabel = "Fastest"))
        )!!
        assertEquals("latency", fastest.getString("sort"))
        val smart = OpenRouterProviderRoutingPolicy.buildProviderConfig(
            listOf("free-a"), requireParameters = false,
            sort = OpenRouterProviderRoutingPolicy.sortForRoutingMode(ChatOptions(routingModeLabel = "Smart"))
        )!!
        assertFalse(smart.has("sort"))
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
}

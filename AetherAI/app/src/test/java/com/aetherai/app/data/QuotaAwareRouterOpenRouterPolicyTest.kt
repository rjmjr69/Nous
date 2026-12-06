package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuotaAwareRouterOpenRouterPolicyTest {
    @Test fun freeOnlyRejectsModelLevelFreeRouteWithoutVerifiedEndpointAllowlist() {
        val router = QuotaAwareRouter(emptyMap(), emptyMap())
        val route = ProviderRoute("openrouter", "nous/model", isFreeTier = true)
        val options = ChatOptions(freeOnlyMode = true, allowPaidApi = true, openRouterByokDisabledConfirmed = true)
        val failure = runCatching { router.filterEligibleRoutes(listOf(route), options) }.exceptionOrNull()
        assertTrue(failure is IllegalStateException)
    }

    @Test fun paidAuthorizationOffStillRequiresEndpointAllowlistWhenFreeOnlySwitchIsOff() {
        val router = QuotaAwareRouter(emptyMap(), emptyMap())
        val route = ProviderRoute("openrouter", "nous/model", isFreeTier = true)
        val options = ChatOptions(freeOnlyMode = false, allowPaidApi = false, openRouterByokDisabledConfirmed = true)
        val failure = runCatching { router.filterEligibleRoutes(listOf(route), options) }.exceptionOrNull()
        assertTrue(failure is IllegalStateException)
    }

    @Test fun verifiedEndpointAllowlistAllowsOpenRouterUnderFreeOnly() {
        val router = QuotaAwareRouter(emptyMap(), emptyMap())
        val route = ProviderRoute(
            "openrouter", "nous/model", isFreeTier = false,
            openRouterAllowedProviders = listOf("verified-free")
        )
        val eligible = router.filterEligibleRoutes(listOf(route), ChatOptions(freeOnlyMode = true, openRouterByokDisabledConfirmed = true))
        assertEquals(listOf(route), eligible)
    }
    @Test fun explicitModelImageCapabilityOverridesProviderWideSupport() {
        assertFalse(routeSupportsImages(ProviderRoute("openrouter", "text-only", supportsImages = false), true))
        assertTrue(routeSupportsImages(ProviderRoute("openrouter", "vision", supportsImages = true), false))
        assertTrue(routeSupportsImages(ProviderRoute("legacy", "model"), true))
        assertFalse(routeSupportsImages(ProviderRoute("legacy", "model"), false))
    }

}

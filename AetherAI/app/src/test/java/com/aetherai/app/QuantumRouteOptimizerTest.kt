package com.aetherai.app

import com.aetherai.app.data.ChatOptions
import com.aetherai.app.data.ProviderRoute
import com.aetherai.app.data.ProviderRouteOptimizer
import com.aetherai.app.data.RouteTelemetry
import com.aetherai.app.data.RouteSelectionMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderRouteOptimizerTest {

    @Test
    fun keepsPrimaryRouteFirstAndRanksFreeLinkedHealthyFallbackAheadOfUnkeyedPaid() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("openai", "gpt-6-luna", isFreeTier = false),
            ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true),
            ProviderRoute("openrouter", "openrouter/free", isFreeTier = true)
        )
        val telemetry = mapOf(
            "gemini" to RouteTelemetry(recentLatencyMs = 750, recentErrors = 0, recentSuccesses = 4, isLinkedAccount = true, hasApiKey = true),
            "openai" to RouteTelemetry(recentLatencyMs = 900, recentErrors = 0, recentSuccesses = 2, isLinkedAccount = false, hasApiKey = false),
            "groq" to RouteTelemetry(recentLatencyMs = 380, recentErrors = 0, recentSuccesses = 6, isLinkedAccount = true, hasApiKey = true),
            "openrouter" to RouteTelemetry(recentLatencyMs = 1400, recentErrors = 2, recentSuccesses = 3, isLinkedAccount = false, hasApiKey = true)
        )
        val scored = ProviderRouteOptimizer.optimizeRoutes(
            routes = routes,
            primaryProviderId = "gemini",
            telemetryByProvider = telemetry,
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = false)
        )
        assertEquals("gemini", scored.first().route.providerId)
        assertEquals("groq", scored[1].route.providerId)
        assertTrue(scored[1].score < scored[2].score)
        assertTrue(scored[1].score.isFinite())
    }

    @Test
    fun penalizesNonVisionFallbackWhenImagePromptIsRequired() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("cerebras", "gpt-oss-120b", isFreeTier = true, supportsImages = false),
            ProviderRoute("openrouter", "nvidia/nemotron-3.5-super-vl:free", isFreeTier = true, supportsImages = true)
        )
        val telemetry = mapOf(
            "gemini" to RouteTelemetry(hasApiKey = true, isLinkedAccount = true),
            "cerebras" to RouteTelemetry(hasApiKey = true, isLinkedAccount = true, recentLatencyMs = 250),
            "openrouter" to RouteTelemetry(hasApiKey = true, isLinkedAccount = true, recentLatencyMs = 900)
        )
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes = routes,
            primaryProviderId = "gemini",
            telemetryByProvider = telemetry,
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true),
            requiresImages = true
        )
        assertEquals("gemini", ordered[0].providerId)
        assertEquals("openrouter", ordered[1].providerId)
    }


    @Test
    fun fastestModePromotesLowestMeasuredLatencyInsteadOfKeepingSelectedPrimary() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("groq", "llama-3.1-8b-instant", isFreeTier = true),
            ProviderRoute("cerebras", "llama3.1-8b", isFreeTier = true)
        )
        val telemetry = mapOf(
            "gemini" to RouteTelemetry(recentLatencyMs = 900, hasApiKey = true),
            "groq" to RouteTelemetry(recentLatencyMs = 180, hasApiKey = true),
            "cerebras" to RouteTelemetry(recentLatencyMs = 260, hasApiKey = true)
        )
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes, "gemini", telemetry,
            ChatOptions(freeOnlyMode = true),
            selectionMode = RouteSelectionMode.FASTEST
        )
        assertEquals("groq", ordered.first().providerId)
    }

    @Test
    fun reasoningModePromotesReasoningCapableFreeModel() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("groq", "openai/gpt-oss-120b", isFreeTier = true),
            ProviderRoute("cerebras", "llama3.1-8b", isFreeTier = true)
        )
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes, "gemini",
            telemetryByProvider = mapOf(
                "gemini" to RouteTelemetry(hasApiKey = true),
                "groq" to RouteTelemetry(hasApiKey = true),
                "cerebras" to RouteTelemetry(hasApiKey = true)
            ),
            options = ChatOptions(freeOnlyMode = true),
            selectionMode = RouteSelectionMode.REASONING
        )
        assertEquals("groq", ordered.first().providerId)
    }

    @Test
    fun freeOnlyModeExcludesPaidEvenWhenPaidAuthorizationIsPresent() {
        val routes = listOf(
            ProviderRoute("openai", "gpt-6.1-sol", isFreeTier = false),
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true)
        )
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes, "openai",
            telemetryByProvider = mapOf("gemini" to RouteTelemetry(hasApiKey = true)),
            options = ChatOptions(freeOnlyMode = true, allowPaidApi = true),
            selectionMode = RouteSelectionMode.FREE_ONLY
        )
        assertEquals(listOf("gemini"), ordered.map { it.providerId })
    }

    @org.junit.Test
    fun pinnedFallbackOrderOverridesHeuristicScore() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true),
            ProviderRoute("openrouter", "openrouter/auto", isFreeTier = true),
            ProviderRoute("anthropic", "claude-sonnet-4-6", isFreeTier = false)
        )
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes = routes,
            primaryProviderId = "gemini",
            telemetryByProvider = mapOf(
                "gemini" to RouteTelemetry(hasApiKey = true),
                "openrouter" to RouteTelemetry(hasApiKey = true),
                "groq" to RouteTelemetry(hasApiKey = true),
                "anthropic" to RouteTelemetry(hasApiKey = true)
            ),
            options = ChatOptions(freeOnlyMode = false, allowPaidApi = true),
            pinnedFallbackOrder = listOf("openrouter", "groq")
        )
        org.junit.Assert.assertEquals(
            listOf("gemini", "openrouter", "groq", "anthropic"),
            ordered.map { it.providerId }
        )
    }
    @Test
    fun smartFallbackKeepsPollinationsBehindOpenRouterAcrossTelemetryChanges() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("pollinations", "openai", isFreeTier = true),
            ProviderRoute("openrouter", "openrouter/free", isFreeTier = true)
        )
        val telemetrySnapshots = listOf(
            mapOf(
                "gemini" to RouteTelemetry(hasApiKey = true),
                "pollinations" to RouteTelemetry(recentLatencyMs = 120, recentSuccesses = 9, hasApiKey = true),
                "openrouter" to RouteTelemetry(recentLatencyMs = 1800, recentErrors = 3, hasApiKey = true)
            ),
            mapOf(
                "gemini" to RouteTelemetry(hasApiKey = true),
                "pollinations" to RouteTelemetry(recentLatencyMs = 2200, recentErrors = 4, hasApiKey = true),
                "openrouter" to RouteTelemetry(recentLatencyMs = 300, recentSuccesses = 8, hasApiKey = true)
            )
        )
        telemetrySnapshots.forEach { telemetry ->
            val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
                routes = routes,
                primaryProviderId = "gemini",
                telemetryByProvider = telemetry,
                options = ChatOptions(freeOnlyMode = true, automaticFallback = true),
                selectionMode = com.aetherai.app.data.RouteSelectionMode.SMART
            )
            assertEquals("gemini", ordered[0].providerId)
            assertTrue(
                ordered.indexOfFirst { it.providerId == "openrouter" } <
                    ordered.indexOfFirst { it.providerId == "pollinations" }
            )
        }
    }

    @Test
    fun imageFallbackUsesRouteSpecificModelCapabilityForOpenRouter() {
        val routes = listOf(
            ProviderRoute("openrouter", "text-only-free", isFreeTier = true, supportsImages = false),
            ProviderRoute("openrouter", "vision-free", isFreeTier = true, supportsImages = true)
        )
        val telemetry = mapOf("openrouter" to RouteTelemetry(hasApiKey = true))
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes, "openrouter", telemetry,
            ChatOptions(freeOnlyMode = true),
            requiresImages = true
        )
        assertEquals(listOf("vision-free"), ordered.map { it.model })
    }

    @Test
    fun imageCapabilityIsModelSpecificRatherThanProviderWide() {
        assertTrue(com.aetherai.app.data.ProviderCatalog.supportsImagesForModel("gemini", "gemini-3.5-flash"))
        assertFalse(com.aetherai.app.data.ProviderCatalog.supportsImagesForModel("groq", "deepseek-r1-distill-llama-70b"))
        assertTrue(com.aetherai.app.data.ProviderCatalog.supportsImagesForModel("groq", "meta-llama/llama-4-scout-17b-16e-instruct"))
        assertFalse(com.aetherai.app.data.ProviderCatalog.supportsImagesForModel("cerebras", "gpt-oss-120b"))
    }

    @Test
    fun fastestModeFiltersMissingCredentialsAndUnsupportedImagesBeforeRanking() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("groq", "deepseek-r1-distill-llama-70b", isFreeTier = true),
            ProviderRoute("openai", "gpt-4o", isFreeTier = false)
        )
        val telemetry = mapOf(
            "gemini" to RouteTelemetry(recentLatencyMs = 900, hasApiKey = true),
            "groq" to RouteTelemetry(recentLatencyMs = 100, hasApiKey = true),
            "openai" to RouteTelemetry(recentLatencyMs = 50, hasApiKey = false)
        )
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes, "openai", telemetry,
            ChatOptions(freeOnlyMode = false, allowPaidApi = true),
            requiresImages = true,
            selectionMode = RouteSelectionMode.FASTEST
        )
        assertEquals(listOf("gemini"), ordered.map { it.providerId })
    }

    @Test
    fun reasoningModeCannotPromoteAnUnkeyedReasoningModel() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("groq", "deepseek-r1-distill-llama-70b", isFreeTier = true)
        )
        val telemetry = mapOf(
            "gemini" to RouteTelemetry(hasApiKey = true),
            "groq" to RouteTelemetry(hasApiKey = false)
        )
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes, "gemini", telemetry,
            ChatOptions(freeOnlyMode = true),
            selectionMode = RouteSelectionMode.REASONING
        )
        assertEquals(listOf("gemini"), ordered.map { it.providerId })
    }

    @Test
    fun smartModeUsesLowestScoreEligibleRouteWhenPrimaryIsUnavailable() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true),
            ProviderRoute("pollinations", "openai", isFreeTier = true)
        )
        val telemetry = mapOf(
            "gemini" to RouteTelemetry(hasApiKey = false),
            "groq" to RouteTelemetry(recentLatencyMs = 120, hasApiKey = true),
            "pollinations" to RouteTelemetry(recentLatencyMs = 4000, hasApiKey = false)
        )
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes, "gemini", telemetry,
            ChatOptions(freeOnlyMode = true, allowPaidApi = false),
            selectionMode = RouteSelectionMode.SMART
        )
        assertEquals("groq", ordered.first().providerId)
    }

    @Test
    fun reasoningCapabilityUsesWholeModelTokensRatherThanSubstrings() {
        val routes = listOf(
            ProviderRoute("cerebras", "llama-3.3-70b", isFreeTier = true),
            ProviderRoute("groq", "provider-optimized-chat", isFreeTier = true)
        )
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes, "groq",
            telemetryByProvider = mapOf(
                "cerebras" to RouteTelemetry(hasApiKey = true),
                "groq" to RouteTelemetry(hasApiKey = true)
            ),
            options = ChatOptions(freeOnlyMode = true),
            selectionMode = RouteSelectionMode.REASONING
        )
        assertEquals("cerebras", ordered.first().providerId)
    }


    @Test
    fun freeOnlyDoesNotAssumeGroqPresetsAreFreeWithoutVerifiedAccountTier() {
        val selected = ProviderRoute("groq", "unlisted-paid-model", isFreeTier = false)
        val alternates = ProviderRouteOptimizer.buildFreeTierAlternates(
            configuredRoutes = listOf(selected),
            credentialedProviderIds = setOf("groq")
        )

        // A configured key proves authentication is possible, not that the account/model
        // has a free billing entitlement. Groq is intentionally fail-closed until that
        // entitlement can be verified from account-level metadata.
        assertTrue(alternates.isEmpty())
        val ordered = ProviderRouteOptimizer.buildOptimizedRouteList(
            routes = listOf(selected) + alternates,
            primaryProviderId = "groq",
            telemetryByProvider = mapOf("groq" to RouteTelemetry(hasApiKey = true)),
            options = ChatOptions(freeOnlyMode = true, allowPaidApi = false),
            selectionMode = RouteSelectionMode.FREE_ONLY
        )
        assertTrue(ordered.isEmpty())
    }

    @Test
    fun freeOnlyNeverBuildsFreeModelAlternatesWithoutOwnerConfiguredCredentials() {
        val alternates = ProviderRouteOptimizer.buildFreeTierAlternates(
            configuredRoutes = listOf(ProviderRoute("groq", "unlisted-paid-model", isFreeTier = false)),
            credentialedProviderIds = emptySet()
        )
        assertTrue(alternates.isEmpty())
    }


    @Test
    fun disabledAutomaticFallbackKeepsOnlySelectedProviderCandidates() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)
        )
        val selectedOnly = ProviderRouteOptimizer.applyFallbackPolicy(
            routes = routes,
            primaryProviderId = "gemini",
            automaticFallback = false
        )
        assertEquals(listOf("gemini"), selectedOnly.map { it.providerId })
        assertEquals(routes, ProviderRouteOptimizer.applyFallbackPolicy(
            routes = routes,
            primaryProviderId = "gemini",
            automaticFallback = true
        ))
    }

}

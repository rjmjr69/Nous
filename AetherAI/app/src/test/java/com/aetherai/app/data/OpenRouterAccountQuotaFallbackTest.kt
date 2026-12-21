package com.aetherai.app.data

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.toList
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenRouterAccountQuotaFallbackTest {
    private class FakeProvider(
        override val id: String,
        private val responder: suspend (String) -> String
    ) : AiProvider {
        override val displayName: String = id
        override val supportsImages: Boolean = false

        override suspend fun generateReply(
            history: List<ChatMessage>,
            apiKey: String,
            model: String,
            options: ChatOptions
        ): String = responder(model)
    }

    @After fun cleanup() {
        OpenRouterModelCatalog.replace(emptyList(), 0L)
    }

    private fun routes() = listOf(
        ProviderRoute("openrouter", "test/model-a:free", isFreeTier = true),
        ProviderRoute("openrouter", "test/model-b:free", isFreeTier = true),
        ProviderRoute("gemini", "gemini-2.5-flash", isFreeTier = true)
    )

    private fun options() = ChatOptions(
        freeOnlyMode = false,
        allowPaidApi = true,
        automaticFallback = true,
        openRouterBudgetCredits = 10.0,
        openRouterMonthSpendCredits = 0.0
    )

    private fun seedFreeModels() {
        OpenRouterModelCatalog.replace(
            listOf(
                OpenRouterModelInfo("test/model-a:free", "A", ModelBillingTier.FREE, "0", "0", false),
                OpenRouterModelInfo("test/model-b:free", "B", ModelBillingTier.FREE, "0", "0", false)
            ),
            System.currentTimeMillis()
        )
    }

    @Test fun accountScoped429SkipsAllRemainingOpenRouterModelsAndUsesOtherEligibleProvider() = runBlocking {
        seedFreeModels()
        var openRouterCalls = 0
        val openRouter = FakeProvider("openrouter") {
            openRouterCalls++
            throw ProviderException(
                providerId = "openrouter",
                model = it,
                kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
                message = "OpenRouter account free quota exhausted.",
                statusCode = 429,
                quotaScope = "account"
            )
        }
        val gemini = FakeProvider("gemini") { "fallback-from-gemini" }
        val router = QuotaAwareRouter(
            providers = mapOf("openrouter" to openRouter, "gemini" to gemini),
            apiKeys = mapOf("openrouter" to "test-key", "gemini" to "test-key")
        )

        val result = router.executeWithMetadata(routes(), emptyList(), options())
        assertEquals("gemini", result.providerId)
        assertEquals("fallback-from-gemini", result.text)
        assertEquals(1, openRouterCalls)
        assertTrue(result.didFailOver)
    }

    @Test fun providerScoped429CanTryAnotherOpenRouterEndpoint() = runBlocking {
        seedFreeModels()
        val attempts = mutableListOf<String>()
        val openRouter = FakeProvider("openrouter") { model ->
            attempts += model
            if (model == "test/model-a:free") {
                throw ProviderException(
                    providerId = "openrouter",
                    model = model,
                    kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
                    message = "Upstream provider is at capacity.",
                    statusCode = 429,
                    quotaScope = "model"
                )
            }
            "second-openrouter-model"
        }
        val gemini = FakeProvider("gemini") { "should-not-be-used" }
        val router = QuotaAwareRouter(
            providers = mapOf("openrouter" to openRouter, "gemini" to gemini),
            apiKeys = mapOf("openrouter" to "test-key", "gemini" to "test-key")
        )

        val result = router.executeWithMetadata(routes(), emptyList(), options())
        assertEquals("openrouter", result.providerId)
        assertEquals("second-openrouter-model", result.text)
        assertEquals(listOf("test/model-a:free", "test/model-b:free"), attempts)
    }
    @Test fun unsupportedOnDeviceCapabilityDoesNotSilentlyFallbackToCloud() = runBlocking {
        var cloudCalls = 0
        val nano = FakeProvider("gemini_nano") {
            throw ProviderException(
                providerId = "gemini_nano",
                model = it,
                kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                message = "This device does not expose Gemini Nano."
            )
        }
        val gemini = FakeProvider("gemini") {
            cloudCalls++
            "gemini-answer"
        }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini_nano" to nano, "gemini" to gemini),
            apiKeys = mapOf("gemini" to "test-gemini-key")
        )
        val routes = listOf(
            ProviderRoute("gemini_nano", "gemini-nano-system", isFreeTier = true),
            ProviderRoute("gemini", "gemini-2.5-flash", isFreeTier = true)
        )

        val failure = try {
            router.executeWithMetadata(routes, emptyList(), ChatOptions())
            throw AssertionError("Unsupported on-device capability must not silently send the prompt to a cloud provider.")
        } catch (error: ProviderException) {
            error
        }

        assertEquals(ProviderFailureKind.UNSUPPORTED_CAPABILITY, failure.kind)
        assertEquals(0, cloudCalls)
    }

    @Test fun streamingUnsupportedOnDeviceCapabilityDoesNotSilentlyFallbackToCloud() = runBlocking {
        var cloudCalls = 0
        val nano = FakeProvider("gemini_nano") {
            throw ProviderException(
                providerId = "gemini_nano",
                model = it,
                kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                message = "This device does not expose Gemini Nano."
            )
        }
        val gemini = FakeProvider("gemini") {
            cloudCalls++
            "streamed-gemini-answer"
        }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini_nano" to nano, "gemini" to gemini),
            apiKeys = mapOf("gemini" to "test-gemini-key")
        )
        val routes = listOf(
            ProviderRoute("gemini_nano", "gemini-nano-system", isFreeTier = true),
            ProviderRoute("gemini", "gemini-2.5-flash", isFreeTier = true)
        )

        val failure = try {
            router.streamExecute(routes, emptyList(), ChatOptions()).toList()
            throw AssertionError("Unsupported on-device capability must not silently stream the prompt to a cloud provider.")
        } catch (error: ProviderException) {
            error
        }

        assertEquals(ProviderFailureKind.UNSUPPORTED_CAPABILITY, failure.kind)
        assertEquals(0, cloudCalls)
    }
}

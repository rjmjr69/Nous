package com.aetherai.app.data

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.toList
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenRouterAccountQuotaFallbackTest {
    private class FakeProvider(
        override val id: String,
        private val historyObserver: ((List<ChatMessage>) -> Unit)? = null,
        private val responder: suspend (String) -> String
    ) : AiProvider {
        override val displayName: String = id
        override val supportsImages: Boolean = false

        override suspend fun generateReply(
            history: List<ChatMessage>,
            apiKey: String,
            model: String,
            options: ChatOptions
        ): String {
            historyObserver?.invoke(history)
            return responder(model)
        }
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
    @Test fun unavailableOnDeviceModelFallsBackToFreeCloudProvider() = runBlocking {
        val nano = FakeProvider("gemini_nano") {
            throw ProviderException(
                providerId = "gemini_nano",
                model = it,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = "Android AICore is temporarily unavailable."
            )
        }
        val pollinations = FakeProvider("pollinations") { "pollinations-answer" }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini_nano" to nano, "pollinations" to pollinations),
            apiKeys = mapOf("pollinations" to "test-key")
        )
        val routes = listOf(
            ProviderRoute("gemini_nano", "gemini-nano-system", isFreeTier = true),
            ProviderRoute("pollinations", "openai", isFreeTier = true)
        )

        val result = router.executeWithMetadata(routes, emptyList(), ChatOptions(automaticFallback = true))

        assertEquals("pollinations", result.providerId)
        assertEquals("pollinations-answer", result.text)
        assertTrue(result.didFailOver)
    }

    @Test fun streamingUnsupportedOnDeviceModelDoesNotSilentlyFallBackBeforeFirstChunk() = runBlocking {
        var cloudInvoked = false
        val nano = FakeProvider("gemini_nano") {
            throw ProviderException(
                providerId = "gemini_nano",
                model = it,
                kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                message = "This device does not expose Gemini Nano."
            )
        }
        val pollinations = FakeProvider("pollinations") { cloudInvoked = true; "must-not-run" }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini_nano" to nano, "pollinations" to pollinations),
            apiKeys = mapOf("pollinations" to "test-key")
        )
        val routes = listOf(
            ProviderRoute("gemini_nano", "gemini-nano-system", isFreeTier = true),
            ProviderRoute("pollinations", "openai", isFreeTier = true)
        )

        val failure = runCatching {
            router.streamExecute(routes, emptyList(), ChatOptions(automaticFallback = true)).toList()
        }.exceptionOrNull()

        assertTrue(failure is ProviderException)
        assertFalse(cloudInvoked)
    }

    @Test fun unsupportedOnDeviceModelDoesNotSilentlyFallBackToFreeCloudProvider() = runBlocking {
        var cloudInvoked = false
        val nano = FakeProvider("gemini_nano") {
            throw ProviderException(
                providerId = "gemini_nano",
                model = it,
                kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                message = "This device does not expose Gemini Nano."
            )
        }
        val pollinations = FakeProvider("pollinations") { cloudInvoked = true; "must-not-run" }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini_nano" to nano, "pollinations" to pollinations),
            apiKeys = mapOf("pollinations" to "test-key")
        )
        val routes = listOf(
            ProviderRoute("gemini_nano", "gemini-nano-system", isFreeTier = true),
            ProviderRoute("pollinations", "openai", isFreeTier = true)
        )

        val failure = runCatching {
            router.executeWithMetadata(routes, emptyList(), ChatOptions(automaticFallback = true))
        }.exceptionOrNull()

        assertTrue(failure is ProviderException)
        assertFalse(cloudInvoked)
    }

    @Test fun localSmsHistoryIsRetainedForOnDeviceAttemptAndRemovedBeforeRemoteFallback() = runBlocking {
        val smsResult = ChatMessage(text = "private SMS body", fromUser = false, modelId = "sms")
        val userRequest = ChatMessage(text = "Read my recent messages", fromUser = true)
        val localReply = ChatMessage(text = "Local result summary", fromUser = false, modelId = "local_device")
        val history = listOf(userRequest, smsResult, localReply)
        var localAttemptHistory: List<ChatMessage> = emptyList()
        var remoteAttemptHistory: List<ChatMessage> = emptyList()

        val local = FakeProvider(
            id = "local_device",
            historyObserver = { localAttemptHistory = it }
        ) {
            throw ProviderException(
                providerId = "local_device",
                model = it,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = "Local model temporarily unavailable."
            )
        }
        val remote = FakeProvider(
            id = "groq",
            historyObserver = { remoteAttemptHistory = it }
        ) { "remote fallback response" }
        val router = QuotaAwareRouter(
            providers = mapOf("local_device" to local, "groq" to remote),
            apiKeys = mapOf("groq" to "test-key")
        )

        val result = router.executeWithMetadata(
            routes = listOf(
                ProviderRoute("local_device", "auto-local", isFreeTier = true),
                ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)
            ),
            history = history,
            options = ChatOptions(automaticFallback = true)
        )

        assertEquals("groq", result.providerId)
        assertEquals(history, localAttemptHistory)
        assertEquals(listOf(userRequest, localReply), remoteAttemptHistory)
        assertFalse(remoteAttemptHistory.any { it.text.contains("private SMS body") })
    }

    @Test fun streamingFallbackFiltersSmsOnlyAtTheRemoteProviderBoundary() = runBlocking {
        val smsResult = ChatMessage(text = "private SMS body", fromUser = false, modelId = "sms")
        val userRequest = ChatMessage(text = "Summarize my last message", fromUser = true)
        val history = listOf(userRequest, smsResult)
        var localAttemptHistory: List<ChatMessage> = emptyList()
        var remoteAttemptHistory: List<ChatMessage> = emptyList()

        val local = FakeProvider(
            id = "local_device",
            historyObserver = { localAttemptHistory = it }
        ) {
            throw ProviderException(
                providerId = "local_device",
                model = it,
                kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                message = "Local model temporarily unavailable."
            )
        }
        val remote = FakeProvider(
            id = "groq",
            historyObserver = { remoteAttemptHistory = it }
        ) { "remote stream fallback response" }
        val router = QuotaAwareRouter(
            providers = mapOf("local_device" to local, "groq" to remote),
            apiKeys = mapOf("groq" to "test-key")
        )

        val events = router.streamExecute(
            routes = listOf(
                ProviderRoute("local_device", "auto-local", isFreeTier = true),
                ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)
            ),
            history = history,
            options = ChatOptions(automaticFallback = true)
        ).toList()

        assertEquals("groq", events.last().providerId)
        assertEquals(history, localAttemptHistory)
        assertEquals(listOf(userRequest), remoteAttemptHistory)
        assertFalse(remoteAttemptHistory.any { it.text.contains("private SMS body") })
    }

}

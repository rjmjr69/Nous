package com.aetherai.app

import com.aetherai.app.data.AiProvider
import com.aetherai.app.data.ChatMessage
import com.aetherai.app.data.ChatOptions
import com.aetherai.app.data.ImageAttachment
import com.aetherai.app.data.OpenAiCompatibleProvider
import com.aetherai.app.data.OpenRouterModelCatalog
import com.aetherai.app.data.OpenRouterModelInfo
import com.aetherai.app.data.ModelBillingTier
import com.aetherai.app.data.ProviderCatalog
import com.aetherai.app.data.ProviderException
import com.aetherai.app.data.ProviderFailureKind
import com.aetherai.app.data.ProviderRoute
import com.aetherai.app.data.QuotaAwareRouter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RouterAndExportTest {
    private class FakeProvider(
        override val id: String,
        override val displayName: String,
        override val supportsImages: Boolean = false,
        private val streamChunks: List<String>? = null,
        private val behavior: (String) -> String
    ) : AiProvider {
        override suspend fun generateReply(
            history: List<ChatMessage>,
            apiKey: String,
            model: String,
            options: ChatOptions
        ): String = behavior(model)

        override fun streamReply(
            history: List<ChatMessage>,
            apiKey: String,
            model: String,
            options: ChatOptions
        ): Flow<String> = flow {
            val chunks = streamChunks
            if (chunks != null) {
                var acc = ""
                for (c in chunks) {
                    acc += c
                    emit(acc)
                }
            } else {
                emit(behavior(model))
            }
        }
    }

    @Test
    fun fallsBackToNextFreeProviderOnQuotaErrorAndReportsMetadata() = runBlocking {
        val gemini = FakeProvider("gemini", "Gemini", supportsImages = true) {
            throw ProviderException("gemini", it, ProviderFailureKind.QUOTA_OR_RATE_LIMIT, "429 quota exceeded", 429)
        }
        val groq = FakeProvider("groq", "Groq") { "Reply from Groq ($it)" }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini" to gemini, "groq" to groq),
            apiKeys = mapOf("gemini" to "k1", "groq" to "k2")
        )
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)
        )
        val res = router.executeWithMetadata(
            routes = routes,
            history = listOf(ChatMessage(text = "Hello", fromUser = true)),
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = false)
        )
        assertEquals("Reply from Groq (llama-3.3-70b-versatile)", res.text)
        assertEquals("groq", res.providerId)
        assertTrue(res.didFailOver)
    }

    @Test
    fun streamsTokensLiveAndFailsOverBeforeFirstChunk() = runBlocking {
        OpenRouterModelCatalog.replace(listOf(OpenRouterModelInfo("openrouter/free","Free",ModelBillingTier.FREE,"0","0",true)))
        val gemini = FakeProvider("gemini", "Gemini", supportsImages = true) {
            throw ProviderException("gemini", it, ProviderFailureKind.QUOTA_OR_RATE_LIMIT, "429 quota exceeded", 429)
        }
        val openrouter = FakeProvider(
            id = "openrouter",
            displayName = "OpenRouter",
            supportsImages = true,
            streamChunks = listOf("Hello", " world", "!")
        ) { "Hello world!" }

        val router = QuotaAwareRouter(
            providers = mapOf("gemini" to gemini, "openrouter" to openrouter),
            apiKeys = mapOf("gemini" to "k1", "openrouter" to "k2")
        )
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("openrouter", "openrouter/free", isFreeTier = true, openRouterAllowedProviders = listOf("free-test"))
        )
        val events = router.streamExecute(
            routes = routes,
            history = listOf(ChatMessage(text = "Stream test", fromUser = true)),
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = false, openRouterByokDisabledConfirmed = true)
        ).toList()

        assertTrue(events.size >= 4)
        assertEquals("Hello", events.first().accumulatedText)
        assertEquals("Hello world!", events.last().accumulatedText)
        assertTrue(events.last().isDone)
        assertTrue(events.last().didFailOver)
    }

    @Test
    fun streamTraceShowsEachGeminiModelFailureBeforePollinationsSucceeds() = runBlocking {
        val gemini = FakeProvider("gemini", "Google Gemini", supportsImages = true) { model ->
            val code = if (model == "gemini-3.5-flash") 404 else 429
            val kind = if (code == 404) ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE else ProviderFailureKind.QUOTA_OR_RATE_LIMIT
            throw ProviderException("gemini", model, kind, if (code == 404) "Model not found" else "Quota exceeded", code)
        }
        val pollinations = FakeProvider("pollinations", "Pollinations") { "Actual Pollinations answer" }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini" to gemini, "pollinations" to pollinations),
            apiKeys = mapOf("gemini" to "gemini-key", "pollinations" to "pollinations-key")
        )
        val events = router.streamExecute(
            routes = listOf(
                ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
                ProviderRoute("gemini", "gemini-3.5-flash-lite", isFreeTier = true),
                ProviderRoute("pollinations", "openai", isFreeTier = true)
            ),
            history = listOf(ChatMessage(text = "Explain an alternator", fromUser = true)),
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true, routingModeLabel = "Smart")
        ).toList()
        val final = events.last()
        assertEquals("pollinations", final.providerId)
        assertTrue(final.didFailOver)
        assertTrue(final.routeExecutionTrace.contains("gemini-3.5-flash — failed: MODEL_OR_SERVICE_UNAVAILABLE HTTP 404"))
        assertTrue(final.routeExecutionTrace.contains("gemini-3.5-flash-lite — failed: QUOTA_OR_RATE_LIMIT HTTP 429"))
        assertTrue(final.routeExecutionTrace.contains("Pollinations:openai — succeeded"))
        assertTrue(final.fallbackReason.contains("Model not found"))
        assertTrue(final.fallbackReason.contains("Quota exceeded"))
    }

    @Test
    fun streamEventsExposeActualProviderModelAndRoutingPlan() = runBlocking {
        val groq = FakeProvider("groq", "Groq") { "Actual Groq response" }
        val router = QuotaAwareRouter(mapOf("groq" to groq), mapOf("groq" to "key"))
        val events = router.streamExecute(
            routes = listOf(ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)),
            history = listOf(ChatMessage(text = "Route metadata test", fromUser = true)),
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true,
                routingModeLabel = "Fastest",
                plannedRouteOrder = "groq:llama-3.3-70b-versatile", eligibleRouteCount = 1)
        ).toList()
        val completed = events.last()
        assertEquals("groq", completed.providerId)
        assertEquals("llama-3.3-70b-versatile", completed.modelId)
        assertEquals("Fastest", completed.routingModeLabel)
        assertEquals("groq:llama-3.3-70b-versatile", completed.plannedRouteOrder)
        assertEquals(1, completed.eligibleRouteCount)
        assertFalse(completed.didFailOver)
    }

    @Test
    fun failsOverImagePromptsToVisionCapableOpenAiCompatibleProvider() = runBlocking {
        OpenRouterModelCatalog.replace(listOf(OpenRouterModelInfo("nvidia/nemotron-3.5-super-vl:free","Vision",ModelBillingTier.FREE,"0","0",true)))
        val gemini = FakeProvider("gemini", "Gemini", supportsImages = true) {
            throw ProviderException("gemini", it, ProviderFailureKind.QUOTA_OR_RATE_LIMIT, "429 quota", 429)
        }
        val openrouter = FakeProvider("openrouter", "OpenRouter", supportsImages = true) {
            "Vision reply from OpenRouter"
        }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini" to gemini, "openrouter" to openrouter),
            apiKeys = mapOf("gemini" to "k1", "openrouter" to "k2")
        )
        val imgMsg = ChatMessage(
            text = "What is in this photo?",
            fromUser = true,
            images = listOf(ImageAttachment(dataBase64 = "AAAA", mimeType = "image/jpeg"))
        )
        val res = router.executeWithMetadata(
            routes = listOf(
                ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
                ProviderRoute("openrouter", "nvidia/nemotron-3.5-super-vl:free", isFreeTier = true, openRouterAllowedProviders = listOf("free-test"))
            ),
            history = listOf(imgMsg),
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true, openRouterByokDisabledConfirmed = true)
        )
        assertEquals("Vision reply from OpenRouter", res.text)
        assertFalse(!res.didFailOver)
    }

    @Test
    fun skipsPaidRoutesWhenFreeOnlyModeIsEnabled() = runBlocking {
        val gemini = FakeProvider("gemini", "Gemini", supportsImages = true) {
            throw ProviderException("gemini", it, ProviderFailureKind.QUOTA_OR_RATE_LIMIT, "429 quota exceeded", 429)
        }
        val openai = FakeProvider("openai", "OpenAI", supportsImages = true) { "Paid OpenAI reply" }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini" to gemini, "openai" to openai),
            apiKeys = mapOf("gemini" to "k1", "openai" to "k2")
        )
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("openai", "gpt-6-luna", isFreeTier = false)
        )
        var failedWithQuota = false
        try {
            router.execute(
                routes = routes,
                history = listOf(ChatMessage(text = "Hello", fromUser = true)),
                options = ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = false)
            )
        } catch (ex: ProviderException) {
            failedWithQuota = ex.kind == ProviderFailureKind.QUOTA_OR_RATE_LIMIT
        }
        assertTrue(failedWithQuota)
    }


    @Test
    fun freeOnlyModeBlocksPaidRouteEvenWhenPaidAuthorizationWasPreviouslyGranted() = runBlocking {
        var paidProviderCalled = false
        val openai = FakeProvider("openai", "OpenAI", supportsImages = true) {
            paidProviderCalled = true
            "Must not execute"
        }
        val router = QuotaAwareRouter(mapOf("openai" to openai), mapOf("openai" to "test-key"))
        var blocked = false
        try {
            router.execute(
                listOf(ProviderRoute("openai", "gpt-6-luna", isFreeTier = false)),
                listOf(ChatMessage(text = "Hello", fromUser = true)),
                ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = true)
            )
        } catch (_: IllegalStateException) { blocked = true }
        assertTrue(blocked)
        assertFalse(paidProviderCalled)
    }

    @Test
    fun paidRoutesStayBlockedWhenFreeOnlyToggleIsOffWithoutExplicitAuthorization() = runBlocking {
        var paidProviderCalled = false
        val openai = FakeProvider("openai", "OpenAI", supportsImages = true) {
            paidProviderCalled = true
            "Paid reply"
        }
        val router = QuotaAwareRouter(mapOf("openai" to openai), mapOf("openai" to "test-key"))
        var blocked = false
        try {
            router.execute(
                listOf(ProviderRoute("openai", "gpt-6-luna", isFreeTier = false)),
                listOf(ChatMessage(text = "Hello", fromUser = true)),
                ChatOptions(freeOnlyMode = false, automaticFallback = true, allowPaidApi = false)
            )
        } catch (_: IllegalStateException) { blocked = true }
        assertTrue(blocked)
        assertFalse(paidProviderCalled)
    }

    @Test
    fun paidRouteRunsOnlyAfterExplicitAuthorization() = runBlocking {
        val openai = FakeProvider("openai", "OpenAI", supportsImages = true) { "Authorized paid reply" }
        val router = QuotaAwareRouter(mapOf("openai" to openai), mapOf("openai" to "test-key"))
        val result = router.execute(
            listOf(ProviderRoute("openai", "gpt-6-luna", isFreeTier = false)),
            listOf(ChatMessage(text = "Hello", fromUser = true)),
            ChatOptions(freeOnlyMode = false, automaticFallback = true, allowPaidApi = true)
        )
        assertEquals("Authorized paid reply", result)
    }

    @Test
    fun missingCredentialSkipsOtherModelsFromSameProviderAndFallsBack() = runBlocking {
        var geminiCalls = 0
        val gemini = FakeProvider("gemini", "Gemini", supportsImages = true) {
            geminiCalls++
            "Unexpected Gemini call"
        }
        val groq = FakeProvider("groq", "Groq") { "Groq fallback" }
        val router = QuotaAwareRouter(
            mapOf("gemini" to gemini, "groq" to groq),
            mapOf("gemini" to "", "groq" to "groq-key")
        )
        val result = router.executeWithMetadata(
            listOf(
                ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
                ProviderRoute("gemini", "gemini-3.5-flash-lite", isFreeTier = true),
                ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)
            ),
            listOf(ChatMessage(text = "Hello", fromUser = true)),
            ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = false)
        )
        assertEquals("Groq fallback", result.text)
        assertEquals(0, geminiCalls)
        assertEquals("groq", result.providerId)
        assertTrue(result.didFailOver)
    }

    @Test
    fun geminiUnknownModelAndQuotaErrorsAreClassifiedForFallback() {
        val gemini = com.aetherai.app.data.GeminiProvider()
        assertEquals(ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
            gemini.classifyGeminiFailure(404, "models/gemini-test is not found"))
        assertEquals(ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
            gemini.classifyGeminiFailure(403, "RESOURCE_EXHAUSTED: quota exceeded"))
    }

    @Test
    fun unsupportedGeminiNanoFallsBackToConfiguredFreeProvider() = runBlocking {
        val nano = FakeProvider("gemini_nano", "Android On-Device AI") {
            throw ProviderException(
                "gemini_nano", it, ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                "Android AICore Gemini Nano is not supported on this device."
            )
        }
        val groq = FakeProvider("groq", "Groq") { "Groq fallback answer" }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini_nano" to nano, "groq" to groq),
            apiKeys = mapOf("groq" to "owner-configured-free-provider-key")
        )
        val result = router.executeWithMetadata(
            routes = listOf(
                ProviderRoute("gemini_nano", "gemini-nano-system", isFreeTier = true),
                ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)
            ),
            history = listOf(ChatMessage(text = "Answer a normal question.", fromUser = true)),
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = false)
        )
        assertEquals("Groq fallback answer", result.text)
        assertEquals("groq", result.providerId)
        assertTrue(result.didFailOver)
    }

    @Test
    fun unsupportedGeminiNanoFallsBackInStreamingBeforeAnyOutput() = runBlocking {
        val nano = FakeProvider("gemini_nano", "Android On-Device AI") {
            throw ProviderException(
                "gemini_nano", it, ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                "Android AICore Gemini Nano is not supported on this device."
            )
        }
        val groq = FakeProvider(
            id = "groq",
            displayName = "Groq",
            streamChunks = listOf("Free ", "provider ", "answer")
        ) { "Free provider answer" }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini_nano" to nano, "groq" to groq),
            apiKeys = mapOf("groq" to "owner-configured-free-provider-key")
        )
        val events = router.streamExecute(
            routes = listOf(
                ProviderRoute("gemini_nano", "gemini-nano-system", isFreeTier = true),
                ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)
            ),
            history = listOf(ChatMessage(text = "Answer a normal question.", fromUser = true)),
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = false)
        ).toList()
        val final = events.last()
        assertEquals("groq", final.providerId)
        assertEquals("Free provider answer", final.accumulatedText)
        assertTrue(final.didFailOver)
        assertTrue(final.routeExecutionTrace.contains("UNSUPPORTED_CAPABILITY"))
    }

    @Test
    fun unsupportedCapabilityDoesNotBypassDisabledAutomaticFallback() = runBlocking {
        var fallbackCalls = 0
        val nano = FakeProvider("gemini_nano", "Android On-Device AI") {
            throw ProviderException(
                "gemini_nano", it, ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                "Android AICore Gemini Nano is not supported on this device."
            )
        }
        val groq = FakeProvider("groq", "Groq") {
            fallbackCalls += 1
            "Must not execute"
        }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini_nano" to nano, "groq" to groq),
            apiKeys = mapOf("groq" to "owner-configured-free-provider-key")
        )
        val failure = runCatching {
            router.execute(
                routes = listOf(
                    ProviderRoute("gemini_nano", "gemini-nano-system", isFreeTier = true),
                    ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)
                ),
                history = listOf(ChatMessage(text = "Answer a normal question.", fromUser = true)),
                options = ChatOptions(freeOnlyMode = true, automaticFallback = false, allowPaidApi = false)
            )
        }.exceptionOrNull()
        assertTrue(failure is ProviderException)
        assertEquals(0, fallbackCalls)
    }

    @Test
    fun exportsConversationInMarkdownAndJson() {
        val msgs = listOf(
            ChatMessage(id = 1L, text = "Hi NOUS", fromUser = true, timestamp = 1700000000000L),
            ChatMessage(id = 2L, text = "Hello! How can I help?", fromUser = false, timestamp = 1700000005000L)
        )
        val md = ConversationExporter.formatConversation("Test Chat", msgs, ExportFormat.MARKDOWN)
        assertTrue(md.contains("# Test Chat"))
        assertTrue(md.contains("Hi NOUS"))
        assertTrue(md.contains("Hello! How can I help?"))

        val json = ConversationExporter.formatConversation("Test Chat", msgs, ExportFormat.JSON)
        assertTrue(json.contains("\"title\": \"Test Chat\""))
        assertTrue(json.contains("\"role\": \"assistant\""))
    }

    @Test
    fun unknownOpenRouterPricingCannotPassFreeOnly() = runBlocking {
        OpenRouterModelCatalog.replace(emptyList()); var called=false
        val fake=FakeProvider("openrouter","OpenRouter",supportsImages=true){called=true;"blocked"}
        val router=QuotaAwareRouter(mapOf("openrouter" to fake),mapOf("openrouter" to "key"))
        val result=runCatching{router.executeWithMetadata(listOf(ProviderRoute("openrouter","vendor/model:free",true)),listOf(ChatMessage(text="test",fromUser=true)),ChatOptions(freeOnlyMode=true,automaticFallback=true,allowPaidApi=false))}
        assertTrue(result.isFailure);assertFalse(called)
    }
    @Test
    fun catalogIncludesBuiltInProvidersAndModelPresets() {
        val ids = ProviderCatalog.builtIn.map { it.id }
        assertTrue(ids.containsAll(listOf("gemini", "openrouter", "kilo", "groq", "cerebras", "mistral", "deepseek", "openai", "custom")))
        assertTrue(ProviderCatalog.byId("gemini").presetModels.any { it.id == "gemini-3.5-flash" })
        assertFalse(ProviderCatalog.isModelFreeTier("gemini", "gemini-3.5-flash"))
        assertTrue(!ProviderCatalog.isModelFreeTier("gemini", "gemini-4-argon"))
        assertFalse(ProviderCatalog.isModelFreeTier("openrouter", "some/model:free"))
        assertTrue(ProviderCatalog.byId("openrouter").supportsImages)
    }
}

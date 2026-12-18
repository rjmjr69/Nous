package com.aetherai.app.data

import okio.Buffer
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KiloFreeOnlineProviderPolicyTest {
    private val modelId = "solar/model:free"
    @After fun tearDown() { KiloFreeModelCatalog.clearForTest() }

    private fun provider(
        accessAllowed: () -> Boolean = { true },
        quota: () -> KiloFreeQuotaDecision = { KiloFreeQuotaDecision(true) }
    ) = OpenAiCompatibleProvider(
        id = "kilo",
        displayName = "Kilo Free",
        chatCompletionsUrl = "https://ai-gateway.kilo.ai/api/v1/chat/completions",
        supportsImages = false,
        requiresApiKey = false,
        kiloAccessAllowed = accessAllowed,
        kiloQuotaAcquire = quota
    )

    private fun seed() {
        KiloFreeModelCatalog.replaceForTest(listOf(KiloFreeModelInfo(modelId, "Solar Free", 32000, 2048, true)))
    }

    @Test fun requestSendsOnlyLatestTextAndNeverSendsHistoryMemoryOrApiKey() {
        seed()
        val request = provider().buildRequest(
            history = listOf(
                ChatMessage(text = "old private conversation", fromUser = true),
                ChatMessage(text = "assistant memory and response", fromUser = false),
                ChatMessage(text = "current question", fromUser = true)
            ),
            apiKey = "must-not-be-forwarded",
            model = modelId,
            options = ChatOptions(systemPrompt = "PRIVATE MEMORY AND DEVICE CONTEXT"),
            stream = true
        )
        val buffer = Buffer()
        request.body!!.writeTo(buffer)
        val body = buffer.readUtf8()
        val messages = JSONObject(body).getJSONArray("messages")
        assertEquals("https://ai-gateway.kilo.ai/api/v1/chat/completions", request.url.toString())
        assertNull(request.header("Authorization"))
        assertEquals(2, messages.length())
        assertEquals("current question", messages.getJSONObject(1).getString("content"))
        assertEquals(2048, JSONObject(body).getInt("max_tokens"))
        assertFalse(body.contains("old private conversation"))
        assertFalse(body.contains("assistant memory"))
        assertFalse(body.contains("PRIVATE MEMORY"))
        assertTrue(body.contains("Only the current user message is available"))
    }

    @Test fun selectingKiloNeverFallsOverToAnotherProvider() {
        seed()
        val routes = listOf(
            ProviderRoute("kilo", modelId, isFreeTier = true),
            ProviderRoute("gemini", "gemini-free-looking-model", isFreeTier = true),
            ProviderRoute("openrouter", "some/model:free", isFreeTier = true)
        )
        val selected = KiloFreeModelRoutingPolicy.constrainRoutes("kilo", routes)
        assertEquals(listOf("kilo"), selected.map { it.providerId })
    }

    @Test fun staleKiloRouteIsRemovedWhenKiloIsOnlyAFallback() {
        seed()
        val routes = listOf(
            ProviderRoute("gemini", "gemini-primary", isFreeTier = true),
            ProviderRoute("kilo", modelId, isFreeTier = true)
        )
        assertEquals(listOf("gemini", "kilo"), KiloFreeModelRoutingPolicy.constrainRoutes("gemini", routes).map { it.providerId })
        KiloFreeModelCatalog.clearForTest()
        assertEquals(listOf("gemini"), KiloFreeModelRoutingPolicy.constrainRoutes("gemini", routes).map { it.providerId })
    }

    @Test fun requestFailsClosedWhenOwnerConsentIsDisabled() {
        seed()
        assertTrue(runCatching {
            provider(accessAllowed = { false }).buildRequest(
                listOf(ChatMessage(text = "hello", fromUser = true)), "", modelId, ChatOptions(), false
            )
        }.isFailure)
    }

    @Test fun requestFailsClosedWhenModelIsNotInFreshFreeCatalog() {
        seed()
        assertTrue(runCatching {
            provider().buildRequest(
                listOf(ChatMessage(text = "hello", fromUser = true)), "", "provider/paid-model", ChatOptions(), false
            )
        }.isFailure)
    }

    @Test fun requestFailsClosedWhenLocalQuotaIsExhausted() {
        seed()
        assertTrue(runCatching {
            provider(quota = { KiloFreeQuotaDecision(false, "local quota reached") }).buildRequest(
                listOf(ChatMessage(text = "hello", fromUser = true)), "", modelId, ChatOptions(), false
            )
        }.isFailure)
    }
}

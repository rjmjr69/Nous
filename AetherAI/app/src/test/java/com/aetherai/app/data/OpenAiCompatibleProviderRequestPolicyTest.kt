package com.aetherai.app.data

import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Exercise the serialized request body so policy wiring cannot pass only at helper level.
class OpenAiCompatibleProviderRequestPolicyTest {
    private fun requestPayload(options: ChatOptions): JSONObject {
        val provider = OpenAiCompatibleProvider(
            id = "openrouter",
            displayName = "OpenRouter",
            chatCompletionsUrl = "https://openrouter.ai/api/v1/chat/completions",
            requiresApiKey = false
        )
        val request = provider.buildRequest(
            history = listOf(ChatMessage(text = "Privacy request test", fromUser = true)),
            apiKey = "test-key",
            model = "vendor/model",
            options = options,
            stream = false
        )
        val body = Buffer()
        request.body!!.writeTo(body)
        return JSONObject(body.readUtf8())
    }

    @Test
    fun strictPrivacyOptionReachesActualSmartModeRequest() {
        val payload = requestPayload(
            ChatOptions(
                freeOnlyMode = false,
                allowPaidApi = true,
                openRouterStrictPrivacy = true
            )
        )
        val provider = payload.getJSONObject("provider")
        assertTrue(provider.getBoolean("zdr"))
        assertEquals("deny", provider.getString("data_collection"))
    }

    @Test
    fun strictPrivacyMergesWithFreeOnlyAllowlistZeroPriceCapsAndSoftFastestPreference() {
        val payload = requestPayload(
            ChatOptions(
                freeOnlyMode = true,
                allowPaidApi = false,
                openRouterByokDisabledConfirmed = true,
                openRouterAllowedProviders = listOf("free-a", "free-b"),
                routingModeLabel = "Fastest",
                openRouterStrictPrivacy = true
            )
        )
        val provider = payload.getJSONObject("provider")
        assertTrue(provider.getBoolean("zdr"))
        assertEquals("deny", provider.getString("data_collection"))
        assertEquals(2, provider.getJSONArray("only").length())
        assertEquals("free-a", provider.getJSONArray("only").getString(0))
        assertEquals("free-b", provider.getJSONArray("only").getString(1))
        assertEquals(3.0, provider.getJSONObject("preferred_max_latency").getDouble("p90"), 0.0)
        assertFalse(provider.has("sort"))
        assertFalse(provider.has("order"))
        assertTrue(provider.getBoolean("allow_fallbacks"))
        assertEquals(0.0, provider.getJSONObject("max_price").getDouble("prompt"), 0.0)
        assertEquals(0.0, provider.getJSONObject("max_price").getDouble("completion"), 0.0)
        assertEquals(0.0, provider.getJSONObject("max_price").getDouble("request"), 0.0)
        assertEquals(0.0, provider.getJSONObject("max_price").getDouble("image"), 0.0)
    }

    @Test
    fun disabledStrictPrivacyLeavesStandardRequestProviderDefaultsUntouched() {
        val payload = requestPayload(
            ChatOptions(
                freeOnlyMode = false,
                allowPaidApi = true,
                openRouterStrictPrivacy = false
            )
        )
        assertFalse(payload.has("provider"))
    }
    @Test
    fun selectedEndpointMetadataHeaderIsSentOnlyToOpenRouter() {
        val openRouter = OpenAiCompatibleProvider(
            id = "openrouter",
            displayName = "OpenRouter",
            chatCompletionsUrl = "https://openrouter.ai/api/v1/chat/completions",
            requiresApiKey = false
        ).buildRequest(
            history = listOf(ChatMessage(text = "metadata test", fromUser = true)),
            apiKey = "test-key",
            model = "vendor/model",
            options = ChatOptions(freeOnlyMode = false, allowPaidApi = true),
            stream = false
        )
        assertEquals("enabled", openRouter.header("X-OpenRouter-Metadata"))

        val otherProvider = OpenAiCompatibleProvider(
            id = "groq",
            displayName = "Groq",
            chatCompletionsUrl = "https://api.groq.com/openai/v1/chat/completions",
            requiresApiKey = false
        ).buildRequest(
            history = listOf(ChatMessage(text = "metadata test", fromUser = true)),
            apiKey = "test-key",
            model = "vendor/model",
            options = ChatOptions(freeOnlyMode = false, allowPaidApi = true),
            stream = false
        )
        assertNull(otherProvider.header("X-OpenRouter-Metadata"))
    }

    @Test
    fun strictPrivacyDoesNotInjectOpenRouterProviderFieldsIntoOtherProviders() {
        val provider = OpenAiCompatibleProvider(
            id = "groq",
            displayName = "Groq",
            chatCompletionsUrl = "https://api.groq.com/openai/v1/chat/completions",
            requiresApiKey = false
        )
        val request = provider.buildRequest(
            history = listOf(ChatMessage(text = "privacy scope test", fromUser = true)),
            apiKey = "test-key",
            model = "vendor/model",
            options = ChatOptions(
                freeOnlyMode = false,
                allowPaidApi = true,
                openRouterStrictPrivacy = true
            ),
            stream = false
        )
        val body = Buffer()
        request.body!!.writeTo(body)
        val payload = JSONObject(body.readUtf8())
        assertFalse(payload.has("provider"))
        assertNull(request.header("X-OpenRouter-Metadata"))
    }

}

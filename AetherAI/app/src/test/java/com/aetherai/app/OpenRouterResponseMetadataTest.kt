package com.aetherai.app

import com.aetherai.app.data.applyOpenRouterResponseMetadataHeader
import com.aetherai.app.data.mergeOpenRouterMetadata
import com.aetherai.app.data.parseOpenRouterResponseMetadata
import com.aetherai.app.data.supportsProviderResponseMetadata
import org.json.JSONObject
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenRouterResponseMetadataTest {
    @Test fun parsesActualModelProviderRequestUsageAndCost() {
        val response = JSONObject("""{
            "id":"gen-test-123",
            "model":"google/gemma-4-31b-it:free",
            "provider":"Google",
            "choices":[{"message":{"content":"An alternator generates electricity."}}],
            "usage":{"prompt_tokens":42,"completion_tokens":18,"total_tokens":60,"cost":0}
        }""")
        val metadata = parseOpenRouterResponseMetadata(response, "openrouter/free")
        assertEquals("google/gemma-4-31b-it:free", metadata.actualModel)
        assertEquals("Google", metadata.actualProvider)
        assertEquals("gen-test-123", metadata.requestId)
        assertEquals(42L, metadata.promptTokens)
        assertEquals(18L, metadata.completionTokens)
        assertEquals(60L, metadata.totalTokens)
        assertEquals("0", metadata.costCredits)
    }

    @Test fun freeAiAutoRouteCapturesActualServedModelProviderAndUsage() {
        val response = JSONObject("""{
            "id":"freeai-request-42",
            "model":"vendor/served-free-model",
            "provider":"Serving Provider",
            "usage":{"prompt_tokens":11,"completion_tokens":7,"total_tokens":18}
        }""")
        val metadata = parseOpenRouterResponseMetadata(response, "auto/chat:free")
        assertTrue(supportsProviderResponseMetadata("freeai"))
        assertTrue(supportsProviderResponseMetadata("openrouter"))
        assertEquals("vendor/served-free-model", metadata.actualModel)
        assertEquals("Serving Provider", metadata.actualProvider)
        assertEquals("freeai-request-42", metadata.requestId)
        assertEquals(11L, metadata.promptTokens)
        assertEquals(7L, metadata.completionTokens)
        assertEquals(18L, metadata.totalTokens)
    }

    @Test fun responseMetadataRemainsDisabledForUnrecognizedCompatibleProviders() {
        assertTrue(!supportsProviderResponseMetadata("groq"))
        assertTrue(!supportsProviderResponseMetadata("gemini"))
    }

    @Test fun streamingMetadataCanArriveAcrossDifferentSseChunks() {
        val first = parseOpenRouterResponseMetadata(JSONObject("""{"id":"gen-1","model":"vendor/model:free","provider":"Provider A"}"""), "openrouter/free")
        val terminal = parseOpenRouterResponseMetadata(JSONObject("""{"usage":{"prompt_tokens":7,"completion_tokens":9,"total_tokens":16,"cost":0}}"""), "openrouter/free")
        val merged = mergeOpenRouterMetadata(first, terminal)
        assertEquals("vendor/model:free", merged.actualModel)
        assertEquals("Provider A", merged.actualProvider)
        assertEquals("gen-1", merged.requestId)
        assertEquals(16L, merged.totalTokens)
        assertTrue(merged.costCredits == "0")
    }
    @Test fun selectedEndpointMetadataIsPreferredOverLegacyProviderField() {
        val response = JSONObject("""{
            "id":"gen-selected-1",
            "model":"google/gemma-4-31b-it:free",
            "provider":"Legacy Provider",
            "openrouter_metadata":{
                "requested":"openrouter/free",
                "endpoints":{
                    "available":[
                        {"model":"google/gemma-4-31b-it:free","provider":"Provider A","selected":false},
                        {"model":"google/gemma-4-31b-it:free","provider":"Provider B","selected":true}
                    ]
                }
            },
            "usage":{"prompt_tokens":4,"completion_tokens":8,"total_tokens":12,"cost":0}
        }""")
        val metadata = parseOpenRouterResponseMetadata(response, "openrouter/free")
        assertEquals("google/gemma-4-31b-it:free", metadata.actualModel)
        assertEquals("Provider B", metadata.actualProvider)
        assertEquals("gen-selected-1", metadata.requestId)
    }

    @Test fun selectedEndpointModelCanFillMissingTopLevelModel() {
        val response = JSONObject("""{
            "id":"gen-selected-2",
            "openrouter_metadata":{
                "endpoints":{"available":[
                    {"model":"vendor/served-model","provider":"Serving Provider","selected":true}
                ]}
            }
        }""")
        val metadata = parseOpenRouterResponseMetadata(response, "openrouter/requested-model")
        assertEquals("vendor/served-model", metadata.actualModel)
        assertEquals("Serving Provider", metadata.actualProvider)
    }

    @Test fun legacyProviderIsUsedOnlyWhenSelectedEndpointIsUnavailable() {
        val response = JSONObject("""{
            "provider":"Legacy Provider",
            "openrouter_metadata":{
                "endpoints":{"available":[
                    {"model":"vendor/model","provider":"Unselected Provider","selected":false}
                ]}
            }
        }""")
        val metadata = parseOpenRouterResponseMetadata(response, "vendor/requested")
        assertEquals("Legacy Provider", metadata.actualProvider)
    }

    @Test fun missingProviderMetadataRemainsUnknown() {
        val metadata = parseOpenRouterResponseMetadata(
            JSONObject("""{"id":"gen-unknown","model":"vendor/model"}"""),
            "vendor/requested"
        )
        assertEquals("", metadata.actualProvider)
        assertEquals("vendor/model", metadata.actualModel)
    }

    @Test fun streamingMergeAcceptsSelectedProviderFromTerminalMetadataChunk() {
        val first = parseOpenRouterResponseMetadata(
            JSONObject("""{"id":"gen-stream","model":"vendor/model"}"""),
            "openrouter/free"
        )
        val terminal = parseOpenRouterResponseMetadata(
            JSONObject("""{
                "openrouter_metadata":{"endpoints":{"available":[
                    {"model":"vendor/model","provider":"Selected Streaming Provider","selected":true}
                ]}},
                "usage":{"prompt_tokens":2,"completion_tokens":3,"total_tokens":5,"cost":0}
            }"""),
            "openrouter/free"
        )
        val merged = mergeOpenRouterMetadata(first, terminal)
        assertEquals("Selected Streaming Provider", merged.actualProvider)
        assertEquals("vendor/model", merged.actualModel)
        assertEquals("gen-stream", merged.requestId)
        assertEquals(5L, merged.totalTokens)
    }

    @Test fun metadataOptInHeaderIsAppliedOnlyToOpenRouter() {
        val openRouter = Request.Builder()
            .url("https://openrouter.ai/api/v1/chat/completions")
            .also { applyOpenRouterResponseMetadataHeader(it, "openrouter") }
            .build()
        assertEquals("enabled", openRouter.header("X-OpenRouter-Metadata"))

        val otherProvider = Request.Builder()
            .url("https://example.com/v1/chat/completions")
            .also { applyOpenRouterResponseMetadataHeader(it, "groq") }
            .build()
        assertNull(otherProvider.header("X-OpenRouter-Metadata"))
    }

}

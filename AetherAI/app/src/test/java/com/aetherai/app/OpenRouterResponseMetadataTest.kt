package com.aetherai.app

import com.aetherai.app.data.mergeOpenRouterMetadata
import com.aetherai.app.data.parseOpenRouterResponseMetadata
import org.json.JSONObject
import org.junit.Assert.assertEquals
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

    @Test fun selectedEndpointMetadataProvidesActualProviderWhenTopLevelOmitsIt() {
        val response = JSONObject("""{
            "id":"chatcmpl-route-9",
            "model":"requested/model",
            "openrouter_metadata":{
                "requested":"requested/model",
                "strategy":"latency",
                "region":"iad",
                "summary":"available=2, selected=Provider B",
                "attempt":1,
                "is_byok":false,
                "endpoints":{
                    "total":2,
                    "available":[
                        {"provider":"Provider A","model":"requested/model","selected":false},
                        {"provider":"Provider B","model":"requested/model","selected":true}
                    ]
                }
            },
            "usage":{"prompt_tokens":12,"completion_tokens":8,"total_tokens":20,"cost":0}
        }""")
        val metadata = parseOpenRouterResponseMetadata(response, "requested/model")
        assertEquals("Provider B", metadata.actualProvider)
        assertEquals("requested/model", metadata.actualModel)
        assertEquals("chatcmpl-route-9", metadata.requestId)
        assertEquals(20L, metadata.totalTokens)
    }

    @Test fun missingSelectedEndpointDoesNotInventProviderAttribution() {
        val response = JSONObject("""{
            "id":"chatcmpl-unknown",
            "openrouter_metadata":{"endpoints":{"available":[
                {"provider":"Provider A","model":"model/a","selected":false}
            ]}}
        }""")
        val metadata = parseOpenRouterResponseMetadata(response, "requested/model")
        assertEquals("", metadata.actualProvider)
        assertEquals("", metadata.actualModel)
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
}

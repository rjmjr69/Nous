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

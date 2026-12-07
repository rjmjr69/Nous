package com.aetherai.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class OpenRouterEndpointCatalogPersistenceTest {
    private val prefs by lazy {
        RuntimeEnvironment.getApplication().getSharedPreferences(
            "openrouter-endpoint-health-test",
            Context.MODE_PRIVATE
        )
    }

    @After
    fun cleanup() {
        OpenRouterEndpointCatalog.clear()
        prefs.edit().clear().commit()
    }

    @Test
    fun healthMetadataSurvivesPersistAndRestore() {
        val modelId = "openai/example"
        val endpoint = OpenRouterProviderEndpoint(
            modelId = modelId,
            providerTag = "provider-a",
            providerName = "Provider A",
            prices = mapOf("prompt" to "0", "completion" to "0", "request" to "0", "image" to "0"),
            supportsTools = true,
            contextLength = 128_000,
            maxCompletionTokens = 4_096,
            quantization = "fp8",
            health = OpenRouterEndpointHealth(
                providerStatus = 0,
                uptimeLast5m = 100.0,
                uptimeLast30m = 99.5,
                uptimeLast1d = 99.8,
                latencyP50 = 0.25,
                latencyP99 = 0.85,
                throughputP50 = 45.2,
                throughputP99 = 15.1
            )
        )

        OpenRouterEndpointCatalog.clear()
        OpenRouterEndpointCatalog.replace(modelId, listOf(endpoint), updatedAtMillis = 1_000L)
        OpenRouterEndpointCatalog.persist(prefs)
        OpenRouterEndpointCatalog.clear()
        OpenRouterEndpointCatalog.restore(prefs)

        val restored = OpenRouterEndpointCatalog.endpointsFor(modelId, now = 1_001L).single()
        assertEquals(0, restored.health.providerStatus)
        assertEquals(99.5, restored.health.uptimeLast30m!!, 0.001)
        assertEquals(0.25, restored.health.latencyP50!!, 0.001)
        assertEquals(15.1, restored.health.throughputP99!!, 0.001)
        assertTrue(restored.supportsTools)
        assertTrue(restored.isVerifiedFree())
    }

    @Test
    fun legacyCacheWithoutHealthObjectRestoresWithEmptyHealth() {
        val modelId = "openai/legacy-example"
        val legacyEndpoint = JSONObject()
            .put("tag", "legacy")
            .put("name", "Legacy Provider")
            .put(
                "prices",
                JSONObject()
                    .put("prompt", "0")
                    .put("completion", "0")
                    .put("request", "0")
                    .put("image", "0")
            )
            .put("tools", false)
            .put("context", 0)
            .put("maxCompletion", 0)
            .put("quantization", "")
        val legacyCache = JSONArray().put(
            JSONObject()
                .put("model", modelId)
                .put("updatedAt", 1_000L)
                .put("endpoints", JSONArray().put(legacyEndpoint))
        )

        prefs.edit().putString(OpenRouterEndpointCatalog.PREF_ENDPOINTS, legacyCache.toString()).commit()
        OpenRouterEndpointCatalog.clear()
        OpenRouterEndpointCatalog.restore(prefs)

        val restored = OpenRouterEndpointCatalog.endpointsFor(modelId, now = 1_001L).single()
        assertFalse(restored.health.hasMetrics)
        assertTrue(restored.isVerifiedFree())
    }
}

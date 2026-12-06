package com.aetherai.app.data

import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

data class OpenRouterProviderEndpoint(
    val modelId: String,
    val providerTag: String,
    val providerName: String,
    val prices: Map<String, String>,
    val supportsTools: Boolean,
    val contextLength: Int?,
    val maxCompletionTokens: Int?,
    val quantization: String?
) {
    fun isVerifiedFree(): Boolean {
        val required = setOf("prompt", "completion", "request", "image")
        if (!prices.keys.containsAll(required)) return false
        return prices.values.all { raw ->
            val value = raw.toBigDecimalOrNull() ?: return@all false
            value.signum() == 0
        }
    }
}

/** Host-owned provider endpoint catalog. Only fresh, complete, zero-priced endpoints are admitted. */
object OpenRouterEndpointCatalog {
    const val BASE_URL = "https://openrouter.ai/api/v1/models"
    const val PREF_ENDPOINTS = "openrouter_provider_endpoints_json"
    const val MAX_AGE_MILLIS = 12L * 60L * 60L * 1000L
    private const val MAX_MODELS = 32
    private const val MAX_ENDPOINTS_PER_MODEL = 64

    private data class Cached(val updatedAtMillis: Long, val endpoints: List<OpenRouterProviderEndpoint>)
    internal val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()
    @Volatile private var cache: Map<String, Cached> = emptyMap()

    fun parse(modelId: String, json: String): List<OpenRouterProviderEndpoint> {
        require(modelId.matches(Regex("[A-Za-z0-9_.-]{1,128}/[A-Za-z0-9_.-]{1,128}")))
        val root = JSONObject(json)
        val data = root.optJSONObject("data")
        val array = data?.optJSONArray("endpoints")
            ?: root.optJSONArray("endpoints")
            ?: JSONArray()
        val output = ArrayList<OpenRouterProviderEndpoint>(minOf(array.length(), MAX_ENDPOINTS_PER_MODEL))
        for (index in 0 until minOf(array.length(), MAX_ENDPOINTS_PER_MODEL)) {
            val item = array.optJSONObject(index) ?: continue
            val tag = item.optString("tag", "").trim().lowercase()
            if (!tag.matches(Regex("[a-z0-9_-]{1,64}"))) continue
            val pricing = item.optJSONObject("pricing") ?: continue
            val prices = linkedMapOf<String, String>()
            val keys = pricing.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                prices[key] = pricing.optString(key, "")
            }
            val parameters = item.optJSONArray("supported_parameters") ?: JSONArray()
            val supportsTools = (0 until parameters.length()).any {
                parameters.optString(it).equals("tools", ignoreCase = true)
            }
            output += OpenRouterProviderEndpoint(
                modelId = modelId,
                providerTag = tag,
                providerName = item.optString("provider_name", item.optString("name", tag)).take(160),
                prices = prices,
                supportsTools = supportsTools,
                contextLength = item.optInt("context_length", -1).takeIf { it > 0 },
                maxCompletionTokens = item.optInt("max_completion_tokens", -1).takeIf { it > 0 },
                quantization = item.optString("quantization", "").takeIf { it.isNotBlank() && it != "null" }?.take(80)
            )
        }
        return output.distinctBy { it.providerTag }
    }

    @Synchronized
    fun replace(modelId: String, endpoints: List<OpenRouterProviderEndpoint>, updatedAtMillis: Long = System.currentTimeMillis()) {
        require(modelId.isNotBlank() && updatedAtMillis > 0L)
        val next = cache.toMutableMap()
        next[modelId] = Cached(updatedAtMillis, endpoints.take(MAX_ENDPOINTS_PER_MODEL))
        cache = next.entries.sortedByDescending { it.value.updatedAtMillis }.take(MAX_MODELS).associate { it.toPair() }
    }

    fun isFresh(modelId: String, now: Long = System.currentTimeMillis()): Boolean {
        val cached = cache[modelId] ?: return false
        return cached.updatedAtMillis > 0L && now >= cached.updatedAtMillis && now - cached.updatedAtMillis <= MAX_AGE_MILLIS
    }

    fun freeProviderTagsFor(
        modelId: String,
        requireTools: Boolean = false,
        now: Long = System.currentTimeMillis()
    ): List<String> {
        if (!isFresh(modelId, now)) return emptyList()
        return cache[modelId]?.endpoints.orEmpty()
            .filter { it.isVerifiedFree() && (!requireTools || it.supportsTools) }
            .map { it.providerTag }
            .distinct()
            .sorted()
    }

    fun endpointsFor(modelId: String, now: Long = System.currentTimeMillis()): List<OpenRouterProviderEndpoint> =
        if (isFresh(modelId, now)) cache[modelId]?.endpoints.orEmpty() else emptyList()

    suspend fun refresh(modelId: String, apiKey: String = ""): List<OpenRouterProviderEndpoint> = withContext(Dispatchers.IO) {
        val parts = modelId.split('/')
        require(parts.size == 2 && parts.all { it.isNotBlank() })
        val encoded = parts.joinToString("/") { URLEncoder.encode(it, StandardCharsets.UTF_8.name()).replace("+", "%20") }
        val request = Request.Builder()
            .url("$BASE_URL/$encoded/endpoints")
            .header("Accept", "application/json")
            .header("HTTP-Referer", "https://github.com/rjmjr69/Nous")
            .header("X-Title", "NOUS")
            .apply { if (apiKey.isNotBlank()) header("Authorization", "Bearer $apiKey") }
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IllegalStateException("OpenRouter endpoint catalog failed, HTTP ${response.code}.")
            val endpoints = parse(modelId, body)
            if (endpoints.isEmpty()) throw IllegalStateException("OpenRouter returned no provider endpoints for this model.")
            replace(modelId, endpoints)
            endpoints
        }
    }

    fun persist(prefs: SharedPreferences) {
        val snapshot = cache
        val root = JSONArray()
        snapshot.forEach { (modelId, cached) ->
            val endpoints = JSONArray()
            cached.endpoints.forEach { endpoint ->
                val prices = JSONObject()
                endpoint.prices.forEach { (key, value) -> prices.put(key, value) }
                endpoints.put(JSONObject()
                    .put("tag", endpoint.providerTag)
                    .put("name", endpoint.providerName)
                    .put("prices", prices)
                    .put("tools", endpoint.supportsTools)
                    .put("context", endpoint.contextLength ?: 0)
                    .put("maxCompletion", endpoint.maxCompletionTokens ?: 0)
                    .put("quantization", endpoint.quantization ?: ""))
            }
            root.put(JSONObject().put("model", modelId).put("updatedAt", cached.updatedAtMillis).put("endpoints", endpoints))
        }
        prefs.edit().putString(PREF_ENDPOINTS, root.toString()).apply()
    }

    fun restore(prefs: SharedPreferences) {
        val raw = prefs.getString(PREF_ENDPOINTS, null) ?: return
        val restored = linkedMapOf<String, Cached>()
        runCatching {
            val root = JSONArray(raw)
            for (index in 0 until minOf(root.length(), MAX_MODELS)) {
                val item = root.optJSONObject(index) ?: continue
                val modelId = item.optString("model", "")
                val updatedAt = item.optLong("updatedAt", 0L)
                val array = item.optJSONArray("endpoints") ?: JSONArray()
                if (modelId.isBlank() || updatedAt <= 0L) continue
                val endpoints = ArrayList<OpenRouterProviderEndpoint>()
                for (endpointIndex in 0 until minOf(array.length(), MAX_ENDPOINTS_PER_MODEL)) {
                    val endpoint = array.optJSONObject(endpointIndex) ?: continue
                    val pricesJson = endpoint.optJSONObject("prices") ?: JSONObject()
                    val prices = linkedMapOf<String, String>()
                    val keys = pricesJson.keys()
                    while (keys.hasNext()) { val key = keys.next(); prices[key] = pricesJson.optString(key, "") }
                    val tag = endpoint.optString("tag", "")
                    if (!tag.matches(Regex("[a-z0-9_-]{1,64}"))) continue
                    endpoints += OpenRouterProviderEndpoint(
                        modelId, tag, endpoint.optString("name", tag), prices,
                        endpoint.optBoolean("tools", false),
                        endpoint.optInt("context", 0).takeIf { it > 0 },
                        endpoint.optInt("maxCompletion", 0).takeIf { it > 0 },
                        endpoint.optString("quantization", "").takeIf { it.isNotBlank() }
                    )
                }
                restored[modelId] = Cached(updatedAt, endpoints)
            }
        }
        cache = restored
    }

    @Synchronized fun clear() { cache = emptyMap() }
}

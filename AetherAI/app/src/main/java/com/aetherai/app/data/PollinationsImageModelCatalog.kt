package com.aetherai.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class PollinationsImageModelInfo(
    val id: String,
    val aliases: Set<String>,
    val paidOnly: Boolean,
    val healthStatus: String,
    val pricePollenPerImage: Double? = null
) {
    val questEligible: Boolean
        get() = !paidOnly && healthStatus.equals("healthy", ignoreCase = true)
}

/**
 * Live official image catalog. Unknown, paid-only or unhealthy models are never
 * selected by the Free Only image route.
 */
object PollinationsImageModelCatalog {
    const val PRIMARY_MODEL = "black-forest-labs/flux.1-schnell"
    const val FALLBACK_MODEL = "tongyi-mai/z-image-turbo"

    private const val CATALOG_TTL_MILLIS = 6L * 60L * 60L * 1000L
    private val client = OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .callTimeout(22, TimeUnit.SECONDS)
        .build()
    private val mutex = Mutex()

    @Volatile
    private var cachedAtMillis: Long = 0L

    @Volatile
    private var cachedModels: Map<String, PollinationsImageModelInfo> = emptyMap()

    suspend fun eligibleModelChain(policy: PollinationsKeyPolicy): List<String> = withContext(Dispatchers.IO) {
        val catalog = loadCatalog()
        listOf(PRIMARY_MODEL, FALLBACK_MODEL).filter { modelId ->
            val model = catalog[modelId]
            model != null && model.questEligible && policy.allowsModel(modelId)
        }
    }

    suspend fun modelInfo(modelId: String): PollinationsImageModelInfo? =
        loadCatalog()[modelId]

    suspend fun loadCatalog(forceRefresh: Boolean = false): Map<String, PollinationsImageModelInfo> =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            if (!forceRefresh && cachedModels.isNotEmpty() && now - cachedAtMillis < CATALOG_TTL_MILLIS) {
                return@withContext cachedModels
            }
            mutex.withLock {
                val refreshedNow = System.currentTimeMillis()
                if (!forceRefresh && cachedModels.isNotEmpty() &&
                    refreshedNow - cachedAtMillis < CATALOG_TTL_MILLIS
                ) {
                    return@withLock cachedModels
                }
                val request = Request.Builder()
                    .url("https://gen.pollinations.ai/image/models?source=official")
                    .header("User-Agent", "NOUS-Android")
                    .get()
                    .build()
                val parsed = client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("Pollinations image catalog failed (HTTP ${response.code}).")
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) throw IOException("Pollinations returned an empty image catalog.")
                    parseCatalog(body)
                }
                if (parsed.isEmpty()) {
                    throw IOException("Pollinations returned no usable official image models.")
                }
                cachedModels = parsed
                cachedAtMillis = refreshedNow
                parsed
            }
        }

    internal fun parseCatalog(rawJson: String): Map<String, PollinationsImageModelInfo> {
        val trimmed = rawJson.trim()
        val array = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> JSONObject(trimmed).optJSONArray("models")
                ?: throw IllegalArgumentException("Pollinations image catalog has no models array.")
            else -> throw IllegalArgumentException("Pollinations image catalog is not JSON.")
        }
        return buildMap {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val namedId = item.optString("name").trim().takeUnless { it.isBlank() || it == "null" }
                val id = (namedId ?: item.optString("id").trim()).trim()
                if (id.isBlank() || id == "null") continue
                val aliases = item.optJSONArray("aliases").toStringSetOrEmpty()
                val healthValue = item.opt("health")
                val health = when (healthValue) {
                    is JSONObject -> healthValue.optString("status").orEmpty()
                    is String -> healthValue
                    else -> item.optString("health_status").orEmpty()
                }
                val paidOnly = if (item.has("paid_only") && !item.isNull("paid_only")) {
                    item.optBoolean("paid_only", true)
                } else {
                    item.optBoolean("paidOnly", true)
                }
                val pricing = item.optJSONObject("pricing")
                val price = pricing?.optDoubleOrNull("completionImageTokens")
                val model = PollinationsImageModelInfo(
                    id = id,
                    aliases = aliases,
                    paidOnly = paidOnly,
                    healthStatus = health,
                    pricePollenPerImage = price
                )
                put(id, model)
                aliases.forEach { alias -> putIfAbsent(alias, model) }
            }
        }
    }

    private fun JSONArray?.toStringSetOrEmpty(): Set<String> =
        this?.toStringSet().orEmpty()

    internal fun clearCacheForTests() {
        cachedModels = emptyMap()
        cachedAtMillis = 0L
    }
}

package com.aetherai.app.data

import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Dns
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.net.Proxy
import java.util.concurrent.TimeUnit

data class KiloFreeModelInfo(
    val id: String,
    val name: String,
    val contextLength: Int?,
    val maxCompletionTokens: Int?,
    val mayTrainOnYourPrompts: Boolean,
    val pricingJson: String = ""
)

data class KiloFreeQuotaDecision(
    val allowed: Boolean,
    val reason: String = "",
    val retryAfterMillis: Long? = null
)

/** Strict live-catalog verifier for Kilo anonymous free model IDs. Dynamic auto routes are excluded. */
object KiloFreeModelCatalog {
    const val CATALOG_URL = "https://ai-gateway.kilo.ai/api/v1/models"
    const val PREF_CATALOG = "kilo_free_model_catalog_json_v1"
    const val PREF_UPDATED_AT = "kilo_free_model_catalog_updated_at_v1"
    const val MAX_AGE_MILLIS = 60L * 60L * 1000L
    private const val MAX_MODELS = 500
    private val client = OkHttpClient.Builder()
        .dns(Dns { hostname -> NousEndpointDnsPolicy.validateResolvedAddresses(hostname, "kilo", Dns.SYSTEM.lookup(hostname)) })
        .proxy(Proxy.NO_PROXY)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()
    @Volatile private var models: Map<String, KiloFreeModelInfo> = emptyMap()
    @Volatile private var verifiedAtMillis: Long = 0L

    fun parseCatalog(json: String): List<KiloFreeModelInfo> {
        val data = JSONObject(json).optJSONArray("data") ?: JSONArray()
        val result = ArrayList<KiloFreeModelInfo>()
        for (index in 0 until data.length()) {
            val item = data.optJSONObject(index) ?: continue
            val id = item.optString("id", "").trim()
            if (id.isBlank() || id.startsWith("kilo-auto/", ignoreCase = true)) continue
            if (!item.optBoolean("isFree", false)) continue
            val pricing = item.optJSONObject("pricing") ?: continue
            if (!hasVerifiedZeroPricing(pricing)) continue
            val topProvider = item.optJSONObject("top_provider") ?: JSONObject()
            result += KiloFreeModelInfo(
                id = id,
                name = item.optString("name", id).ifBlank { id }.take(180),
                contextLength = item.optInt("context_length", 0).takeIf { it > 0 },
                maxCompletionTokens = topProvider.optInt("max_completion_tokens", 0).takeIf { it > 0 },
                mayTrainOnYourPrompts = if (item.has("mayTrainOnYourPrompts")) item.optBoolean("mayTrainOnYourPrompts", true) else true,
                pricingJson = pricing.toString()
            )
            if (result.size >= MAX_MODELS) break
        }
        return result.distinctBy { it.id }.sortedBy { it.id }
    }

    private fun hasVerifiedZeroPricing(pricing: JSONObject): Boolean {
        if (!pricing.has("prompt") || !pricing.has("completion") || pricing.length() == 0) return false
        val keys = pricing.keys()
        while (keys.hasNext()) {
            val raw = pricing.opt(keys.next()) ?: return false
            if (raw == JSONObject.NULL) return false
            val price = raw.toString().trim().toBigDecimalOrNull() ?: return false
            if (price.compareTo(BigDecimal.ZERO) != 0) return false
        }
        return true
    }

    suspend fun refresh(prefs: SharedPreferences): List<KiloFreeModelInfo> = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(CATALOG_URL).header("Accept", "application/json").get().build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IllegalStateException("Kilo model catalog request failed, HTTP ${response.code}")
            val parsed = parseCatalog(body)
            if (parsed.isEmpty()) throw IllegalStateException("Kilo returned no models with verified zero-price :free metadata.")
            val now = System.currentTimeMillis()
            val json = JSONArray()
            parsed.forEach { model ->
                json.put(JSONObject()
                    .put("id", model.id)
                    .put("name", model.name)
                    .put("contextLength", model.contextLength ?: 0)
                    .put("maxCompletionTokens", model.maxCompletionTokens ?: 0)
                    .put("mayTrainOnYourPrompts", model.mayTrainOnYourPrompts)
                    .put("isFree", true)
                    .put("pricing", JSONObject(model.pricingJson)))
            }
            if (!prefs.edit().putString(PREF_CATALOG, json.toString()).putLong(PREF_UPDATED_AT, now).commit()) {
                throw IllegalStateException("Kilo catalog could not be saved safely; cached pricing remains unchanged.")
            }
            replace(parsed, now)
            parsed
        }
    }

    fun restore(prefs: SharedPreferences) {
        val raw = prefs.getString(PREF_CATALOG, null) ?: return
        val updatedAt = prefs.getLong(PREF_UPDATED_AT, 0L)
        val restored = runCatching { parseCachedCatalog(raw) }.getOrNull()
        if (restored == null || restored.isEmpty()) {
            replace(emptyList(), 0L)
            return
        }
        replace(restored, updatedAt)
    }

    internal fun parseCachedCatalog(json: String): List<KiloFreeModelInfo> {
        val cached = JSONArray(json)
        val data = JSONArray()
        for (index in 0 until minOf(cached.length(), MAX_MODELS)) {
            val item = cached.optJSONObject(index) ?: continue
            val pricing = item.optJSONObject("pricing") ?: continue
            data.put(JSONObject()
                .put("id", item.optString("id", ""))
                .put("name", item.optString("name", ""))
                .put("context_length", item.optInt("contextLength", 0))
                .put("isFree", item.optBoolean("isFree", false))
                .put("mayTrainOnYourPrompts", item.optBoolean("mayTrainOnYourPrompts", true))
                .put("pricing", pricing)
                .put("top_provider", JSONObject().put("max_completion_tokens", item.optInt("maxCompletionTokens", 0))))
        }
        return parseCatalog(JSONObject().put("data", data).toString())
    }

    @Synchronized private fun replace(items: List<KiloFreeModelInfo>, updatedAtMillis: Long) {
        models = items.associateBy { it.id }
        verifiedAtMillis = updatedAtMillis
    }

    fun isFresh(nowMillis: Long = System.currentTimeMillis()): Boolean =
        verifiedAtMillis > 0L && nowMillis >= verifiedAtMillis && nowMillis - verifiedAtMillis <= MAX_AGE_MILLIS

    fun modelFor(id: String, nowMillis: Long = System.currentTimeMillis()): KiloFreeModelInfo? =
        if (isFresh(nowMillis)) models[id.trim()] else null

    fun verifiedFreeModels(nowMillis: Long = System.currentTimeMillis()): List<KiloFreeModelInfo> =
        if (isFresh(nowMillis)) models.values.sortedBy { it.id } else emptyList()

    fun tierFor(id: String, nowMillis: Long = System.currentTimeMillis()): ModelBillingTier =
        if (modelFor(id, nowMillis) != null) ModelBillingTier.FREE else ModelBillingTier.UNKNOWN

    fun isVerifiedFreeModel(id: String, nowMillis: Long = System.currentTimeMillis()): Boolean =
        tierFor(id, nowMillis) == ModelBillingTier.FREE

    internal fun replaceForTest(items: List<KiloFreeModelInfo>, updatedAtMillis: Long = System.currentTimeMillis()) {
        replace(items, updatedAtMillis)
    }
    internal fun clearForTest() { replace(emptyList(), 0L) }
}

/** Explicit owner opt-in, versioned so material privacy changes can require renewed consent. */
object KiloFreeModelAccessPolicy {
    const val PREF_ENABLED = "kilo_free_online_enabled_v1"
    const val PREF_CONSENT_VERSION = "kilo_free_online_consent_version"
    const val CURRENT_CONSENT_VERSION = 1
    fun isEnabled(prefs: SharedPreferences): Boolean =
        prefs.getBoolean(PREF_ENABLED, false) && prefs.getInt(PREF_CONSENT_VERSION, 0) == CURRENT_CONSENT_VERSION
    fun setEnabled(prefs: SharedPreferences, enabled: Boolean): Boolean {
        val editor = prefs.edit().putBoolean(PREF_ENABLED, enabled)
        if (enabled) editor.putInt(PREF_CONSENT_VERSION, CURRENT_CONSENT_VERSION)
        return editor.commit()
    }
}

/** Conservative persistent per-installation throttle; upstream limits are shared by IP and can change. */
object KiloFreeQuotaManager {
    const val PREF_ATTEMPTS = "kilo_free_online_attempts_v1"
    const val MAX_REQUESTS_PER_MINUTE = 8
    const val MAX_REQUESTS_PER_HOUR = 80
    const val WINDOW_MINUTE_MILLIS = 60_000L
    const val WINDOW_HOUR_MILLIS = 60L * 60L * 1000L
    private val lock = Any()

    fun acquire(prefs: SharedPreferences, nowMillis: Long = System.currentTimeMillis()): KiloFreeQuotaDecision = synchronized(lock) {
        val raw = prefs.getString(PREF_ATTEMPTS, "[]") ?: "[]"
        val parsed = runCatching {
            val array = JSONArray(raw)
            (0 until minOf(array.length(), 512)).map { array.getLong(it) }
        }.getOrNull() ?: return@synchronized KiloFreeQuotaDecision(false, "Kilo local quota history is unreadable; requests are blocked until repaired.")
        if (parsed.any { it > nowMillis + 60_000L }) {
            return@synchronized KiloFreeQuotaDecision(false, "Device time changed unexpectedly; Kilo requests are paused.")
        }
        val recent = parsed.filter { it > nowMillis - WINDOW_HOUR_MILLIS && it <= nowMillis }.sorted()
        val minute = recent.filter { it > nowMillis - WINDOW_MINUTE_MILLIS }
        if (minute.size >= MAX_REQUESTS_PER_MINUTE) {
            val retry = (minute.first() + WINDOW_MINUTE_MILLIS - nowMillis).coerceAtLeast(1L)
            return@synchronized KiloFreeQuotaDecision(false, "Kilo local limit reached (8 requests/minute). Wait before retrying.", retry)
        }
        if (recent.size >= MAX_REQUESTS_PER_HOUR) {
            val retry = (recent.first() + WINDOW_HOUR_MILLIS - nowMillis).coerceAtLeast(1L)
            return@synchronized KiloFreeQuotaDecision(false, "Kilo local limit reached (80 requests/hour). Wait before retrying.", retry)
        }
        val next = JSONArray().apply { (recent + nowMillis).takeLast(256).forEach { put(it) } }
        if (!prefs.edit().putString(PREF_ATTEMPTS, next.toString()).commit()) {
            return@synchronized KiloFreeQuotaDecision(false, "Kilo quota guard could not persist safely; request blocked.")
        }
        KiloFreeQuotaDecision(true)
    }
}

/** Prevent a Kilo-selected request from silently falling over to another provider. */
object KiloFreeModelRoutingPolicy {
    fun constrainRoutes(selectedProviderId: String, routes: List<ProviderRoute>): List<ProviderRoute> {
        val verified = routes.filter { route ->
            route.providerId != "kilo" || KiloFreeModelCatalog.isVerifiedFreeModel(route.model)
        }
        return if (selectedProviderId.equals("kilo", ignoreCase = true)) {
            verified.filter { it.providerId == "kilo" }
        } else {
            verified
        }
    }
}

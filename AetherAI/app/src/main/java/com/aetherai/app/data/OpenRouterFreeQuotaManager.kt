package com.aetherai.app.data

import android.content.SharedPreferences
import com.aetherai.app.AetherSettingsPreferenceWriteLock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class OpenRouterFreeQuotaSnapshot(
    val used: Int,
    val limit: Int,
    val remaining: Int,
    val updatedAtMillis: Long,
    val utcDay: String
)

data class OpenRouterPaidSpendStatus(
    val usageMonthlyCredits: Double,
    val limitRemainingCredits: Double?,
    val effectiveBudgetRemainingCredits: Double?,
    val hasEffectiveBudget: Boolean,
    val updatedAtMillis: Long
)

data class OpenRouterQuotaAcquireDecision(
    val allowed: Boolean,
    val reason: String = "",
    val retryAfterMillis: Long? = null
)

/**
 * Host-owned account quota guard for OpenRouter model IDs ending in :free.
 *
 * The key metadata endpoint supplies a UTC daily counter, not a per-minute counter.
 * A local persisted sliding window conservatively enforces the documented 20 RPM cap.
 * Unknown/stale quota data fails closed; no model rotation can bypass an account-scoped 429.
 */
object OpenRouterFreeQuotaManager {
    const val KEY_METADATA_URL = "https://openrouter.ai/api/v1/key"
    const val MAX_AGE_MILLIS = 5L * 60L * 1000L
    const val MAX_REQUESTS_PER_MINUTE = 20
    const val WINDOW_MILLIS = 60_000L
    const val PREF_SNAPSHOT = "openrouter_free_quota_snapshot_v1"
    const val PREF_ATTEMPTS = "openrouter_free_quota_attempts_v1"
    const val PREF_BLOCKED_UNTIL = "openrouter_free_quota_blocked_until_v1"
    const val PREF_KEY_FINGERPRINT = "openrouter_free_quota_key_sha256_v1"

    private val lock = Any()
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    @Volatile private var preferences: SharedPreferences? = null
    @Volatile private var snapshot: OpenRouterFreeQuotaSnapshot? = null
    private var recentAttempts: List<Long> = emptyList()
    private var blockedUntilMillis: Long = 0L
    private var keyFingerprint: String = ""

    fun restore(prefs: SharedPreferences) {
        synchronized(lock) {
            preferences = prefs
            snapshot = runCatching {
                val raw = prefs.getString(PREF_SNAPSHOT, null) ?: return@runCatching null
                val obj = JSONObject(raw)
                OpenRouterFreeQuotaSnapshot(
                    used = obj.getInt("used"),
                    limit = obj.getInt("limit"),
                    remaining = obj.getInt("remaining"),
                    updatedAtMillis = obj.getLong("updatedAt"),
                    utcDay = obj.getString("utcDay")
                ).takeIf { it.used >= 0 && it.limit > 0 && it.remaining >= 0 && it.updatedAtMillis > 0L && it.utcDay.isNotBlank() }
            }.getOrNull()
            recentAttempts = runCatching {
                val raw = prefs.getString(PREF_ATTEMPTS, "[]") ?: "[]"
                val array = JSONArray(raw)
                (0 until minOf(array.length(), MAX_REQUESTS_PER_MINUTE * 2))
                    .mapNotNull { index -> array.optLong(index).takeIf { it > 0L } }
            }.getOrDefault(emptyList())
            blockedUntilMillis = prefs.getLong(PREF_BLOCKED_UNTIL, 0L)
            keyFingerprint = prefs.getString(PREF_KEY_FINGERPRINT, "").orEmpty()
        }
    }

    fun currentSnapshot(): OpenRouterFreeQuotaSnapshot? = snapshot

    fun isFresh(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val current = snapshot ?: return false
        return current.updatedAtMillis > 0L &&
            nowMillis >= current.updatedAtMillis &&
            nowMillis - current.updatedAtMillis <= MAX_AGE_MILLIS &&
            current.utcDay == utcDay(nowMillis)
    }

    suspend fun refreshIfStale(
        apiKey: String,
        nowMillis: Long = System.currentTimeMillis()
    ): OpenRouterFreeQuotaSnapshot? = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            clearAll()
            return@withContext null
        }
        val requestedFingerprint = fingerprint(apiKey)
        synchronized(lock) {
            if (keyFingerprint != requestedFingerprint) {
                snapshot = null
                recentAttempts = emptyList()
                blockedUntilMillis = 0L
            }
            keyFingerprint = requestedFingerprint
            persistLocked()
        }
        if (isFresh(nowMillis)) return@withContext snapshot
        val request = Request.Builder()
            .url(KEY_METADATA_URL)
            .header("Authorization", "Bearer $apiKey")
            .header("Accept", "application/json")
            .get()
            .build()
        runCatching {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    clearQuotaSnapshot()
                    return@withContext null
                }
                val parsed = parseSnapshot(body, nowMillis) ?: run {
                    clearQuotaSnapshot()
                    return@withContext null
                }
                val merged = synchronized(lock) {
                    val old = snapshot
                    val safe = if (old != null && old.utcDay == parsed.utcDay) {
                        parsed.copy(
                            used = maxOf(parsed.used, old.used),
                            remaining = minOf(parsed.remaining, old.remaining)
                        )
                    } else parsed
                    snapshot = safe
                    persistLocked()
                    safe
                }
                merged
            }
        }.getOrNull()
    }

    /**
     * Refresh the authoritative key spend/budget state before a paid request.
     * This is intentionally a live request rather than the five-minute free-quota cache.
     */
    suspend fun refreshPaidSpendStatus(
        apiKey: String,
        nowMillis: Long = System.currentTimeMillis()
    ): OpenRouterPaidSpendStatus? = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext null
        val request = Request.Builder()
            .url(KEY_METADATA_URL)
            .header("Authorization", "Bearer $apiKey")
            .header("Accept", "application/json")
            .get()
            .build()
        runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                parsePaidSpendStatus(response.body?.string().orEmpty(), nowMillis)
            }
        }.getOrNull()
    }

    fun parsePaidSpendStatus(
        json: String,
        nowMillis: Long = System.currentTimeMillis()
    ): OpenRouterPaidSpendStatus? = runCatching {
        val data = JSONObject(json).optJSONObject("data") ?: return null
        val monthlyUsage = data.optDouble("usage_monthly", Double.NaN)
            .takeIf { it.isFinite() && it >= 0.0 } ?: return null
        if (!data.has("limit_remaining") || !data.has("effective_budget")) return null
        val limitRemaining = if (data.isNull("limit_remaining")) null else
            data.optDouble("limit_remaining", Double.NaN).takeIf { it.isFinite() && it >= 0.0 }
                ?: return null
        val hasBudget = !data.isNull("effective_budget")
        val budgetRemaining = if (!hasBudget) null else {
            val budget = data.optJSONObject("effective_budget") ?: return null
            budget.optDouble("remaining_usd", Double.NaN)
                .takeIf { it.isFinite() && it >= 0.0 } ?: return null
        }
        OpenRouterPaidSpendStatus(
            usageMonthlyCredits = monthlyUsage,
            limitRemainingCredits = limitRemaining,
            effectiveBudgetRemainingCredits = budgetRemaining,
            hasEffectiveBudget = hasBudget,
            updatedAtMillis = nowMillis
        )
    }.getOrNull()

    fun parseSnapshot(json: String, nowMillis: Long = System.currentTimeMillis()): OpenRouterFreeQuotaSnapshot? =
        runCatching {
            val data = JSONObject(json).optJSONObject("data") ?: return null
            val quota = data.optJSONObject("free_model_daily_requests") ?: return null
            val used = quota.optInt("used", -1)
            val limit = quota.optInt("limit", -1)
            val remaining = quota.optInt("remaining", -1)
            if (used < 0 || limit <= 0 || remaining < 0 || remaining > limit) return null
            OpenRouterFreeQuotaSnapshot(used, limit, remaining, nowMillis, utcDay(nowMillis))
        }.getOrNull()

    fun storeSnapshotForTest(prefs: SharedPreferences, value: OpenRouterFreeQuotaSnapshot) {
        synchronized(lock) {
            preferences = prefs
            snapshot = value
            keyFingerprint = fingerprint("test-key")
            persistLocked()
        }
    }

    fun acquire(
        modelId: String,
        apiKey: String,
        nowMillis: Long = System.currentTimeMillis()
    ): OpenRouterQuotaAcquireDecision {
        if (!modelId.trim().lowercase(Locale.ROOT).endsWith(":free")) {
            return OpenRouterQuotaAcquireDecision(true)
        }
        if (apiKey.isBlank()) {
            return OpenRouterQuotaAcquireDecision(false, "OpenRouter API key is unavailable; free-model quota cannot be verified.")
        }
        synchronized(lock) {
            val requestedFingerprint = fingerprint(apiKey)
            if (keyFingerprint != requestedFingerprint) {
                snapshot = null
                recentAttempts = emptyList()
                blockedUntilMillis = 0L
                keyFingerprint = requestedFingerprint
                persistLocked()
                return OpenRouterQuotaAcquireDecision(false, "OpenRouter API key changed; refresh quota status before using free models.")
            }
            val current = snapshot
                ?: return OpenRouterQuotaAcquireDecision(false, "OpenRouter free-model quota status is unknown; the request was blocked.")
            if (!isFresh(nowMillis)) {
                return OpenRouterQuotaAcquireDecision(false, "OpenRouter free-model quota status is stale or unavailable; the request was blocked.")
            }
            if (recentAttempts.any { it > nowMillis }) {
                return OpenRouterQuotaAcquireDecision(false, "Device clock moved backward; OpenRouter free-model routing is paused until quota timing is reliable.")
            }
            if (blockedUntilMillis > nowMillis) {
                return OpenRouterQuotaAcquireDecision(
                    false,
                    "OpenRouter account rate limit is active; no other OpenRouter model will be tried.",
                    blockedUntilMillis - nowMillis
                )
            }
            if (current.remaining <= 0) {
                val retry = nextUtcDayReset(nowMillis) - nowMillis
                return OpenRouterQuotaAcquireDecision(false, "OpenRouter free-model daily request allowance is exhausted; paid models will not be substituted.", retry)
            }
            val recent = recentAttempts.filter { nowMillis >= it && nowMillis - it < WINDOW_MILLIS }
            if (recent.size >= MAX_REQUESTS_PER_MINUTE) {
                val retry = (WINDOW_MILLIS - (nowMillis - recent.first())).coerceAtLeast(1L)
                return OpenRouterQuotaAcquireDecision(false, "OpenRouter free-model request rate is at the local 20-per-minute safety limit.", retry)
            }
            recentAttempts = (recent + nowMillis).takeLast(MAX_REQUESTS_PER_MINUTE * 2)
            snapshot = current.copy(
                used = current.used + 1,
                remaining = (current.remaining - 1).coerceAtLeast(0)
            )
            persistLocked()
            return OpenRouterQuotaAcquireDecision(true)
        }
    }

    /**
     * OpenRouter X-RateLimit-Reset is a Unix timestamp in milliseconds.
     * Accept seconds timestamps defensively, and use Retry-After seconds or HTTP-date
     * only when the primary reset header is absent/invalid.
     */
    fun parsePlatformResetAtMillis(
        resetHeader: String?,
        retryAfterHeader: String?,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        val reset = resetHeader?.trim()?.toLongOrNull()
        val fromReset = when {
            reset == null || reset <= 0L -> null
            reset >= 10_000_000_000L -> reset
            reset <= Long.MAX_VALUE / 1000L -> reset * 1000L
            else -> null
        }?.takeIf { it > nowMillis }
        if (fromReset != null) return fromReset

        val retry = retryAfterHeader?.trim().orEmpty()
        val seconds = retry.toLongOrNull()
        if (seconds != null && seconds >= 0L && seconds <= 86_400L) {
            val target = nowMillis + seconds * 1000L
            if (target > nowMillis) return target
        }
        if (retry.isNotBlank()) {
            val httpDate = runCatching {
                java.time.ZonedDateTime.parse(
                    retry, java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME
                ).toInstant().toEpochMilli()
            }.getOrNull()
            if (httpDate != null && httpDate > nowMillis) return httpDate
        }
        return null
    }

    fun recordPlatformRateLimit(resetAtMillis: Long?, nowMillis: Long = System.currentTimeMillis()) {
        synchronized(lock) {
            val proposed = resetAtMillis?.takeIf { it > nowMillis } ?: (nowMillis + WINDOW_MILLIS)
            blockedUntilMillis = proposed.coerceAtMost(nowMillis + 24L * 60L * 60L * 1000L)
            persistLocked()
        }
    }

    /**
     * Extracts OpenRouter's documented error.metadata.limit_source from an HTTP error body.
     * Malformed/missing metadata deliberately falls back to the established conservative
     * classifier instead of assuming an upstream pool limit.
     */
    fun accountQuotaScopeFromErrorBody(httpCode: Int, body: String): String {
        val metadata = runCatching {
            JSONObject(body).optJSONObject("error")?.optJSONObject("metadata")
        }.getOrNull()
        return accountQuotaScope(httpCode, metadata)
    }

    fun accountQuotaScope(httpCode: Int, metadata: JSONObject?): String {
        // Explicit OpenRouter limit_source takes precedence over the legacy provider_code heuristic.
        when (metadata?.optString("limit_source").orEmpty()) {
            "openrouter_free_tier_per_minute", "openrouter_free_tier_daily",
            "openrouter_in_flight_budget", "openrouter_key_limit", "openrouter_credits" -> return "account"
            "upstream_provider_shared_pool" -> return "model"
        }
        if (httpCode == 402 || httpCode == 403) return "account"
        val isRateLimit = httpCode == 429 || metadata?.optString("error_type") == "rate_limit_exceeded"
        if (isRateLimit) {
            val providerCode = metadata?.opt("provider_code")
            return if (providerCode == null || providerCode == JSONObject.NULL) "account" else "model"
        }
        return "model"
    }

    fun clearQuotaSnapshot() {
        synchronized(lock) {
            snapshot = null
            preferences?.let { AetherSettingsPreferenceWriteLock.commit(it.edit().remove(PREF_SNAPSHOT)) }
        }
    }

    private fun clearAll() {
        synchronized(lock) {
            snapshot = null
            recentAttempts = emptyList()
            blockedUntilMillis = 0L
            keyFingerprint = ""
            preferences?.let { prefs ->
                AetherSettingsPreferenceWriteLock.commit(
                    prefs.edit().remove(PREF_SNAPSHOT).remove(PREF_ATTEMPTS)
                        .remove(PREF_BLOCKED_UNTIL).remove(PREF_KEY_FINGERPRINT)
                )
            }
        }
    }

    fun clearForTest(prefs: SharedPreferences) {
        synchronized(lock) {
            preferences = prefs
            snapshot = null
            recentAttempts = emptyList()
            blockedUntilMillis = 0L
            keyFingerprint = ""
            AetherSettingsPreferenceWriteLock.commit(
                prefs.edit().remove(PREF_SNAPSHOT).remove(PREF_ATTEMPTS).remove(PREF_BLOCKED_UNTIL)
                    .remove(PREF_KEY_FINGERPRINT)
            )
        }
    }

    private fun persistLocked() {
        val prefs = preferences ?: return
        val editor = prefs.edit()
        val current = snapshot
        if (current == null) editor.remove(PREF_SNAPSHOT)
        else editor.putString(PREF_SNAPSHOT, JSONObject()
            .put("used", current.used)
            .put("limit", current.limit)
            .put("remaining", current.remaining)
            .put("updatedAt", current.updatedAtMillis)
            .put("utcDay", current.utcDay)
            .toString())
        editor.putString(PREF_ATTEMPTS, JSONArray(recentAttempts).toString())
        editor.putLong(PREF_BLOCKED_UNTIL, blockedUntilMillis)
        if (keyFingerprint.isNotBlank()) editor.putString(PREF_KEY_FINGERPRINT, keyFingerprint)
        else editor.remove(PREF_KEY_FINGERPRINT)
        AetherSettingsPreferenceWriteLock.commit(editor)
    }

    private fun fingerprint(apiKey: String): String =
        java.security.MessageDigest.getInstance("SHA-256")
            .digest(apiKey.trim().toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(Locale.ROOT, byte.toInt() and 0xff) }

    private fun utcDay(nowMillis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(nowMillis))

    private fun nextUtcDayReset(nowMillis: Long): Long {
        val day = utcDay(nowMillis)
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }
        val start = parser.parse(day)?.time ?: nowMillis
        return start + 24L * 60L * 60L * 1000L
    }
}

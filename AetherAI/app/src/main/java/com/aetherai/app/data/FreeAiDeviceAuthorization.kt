package com.aetherai.app.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.net.Proxy
import java.util.concurrent.TimeUnit

/**
 * FreeAI's documented CLI/device authorization flow.
 *
 * The device_code and access_token are never returned in UI-facing status text.
 * Only the verification URL and user_code are intended for display.
 */
internal object FreeAiDeviceAuthorization {
    private const val DEVICE_URL = "https://www.freeai.com/api/cli/device?client=agent"
    private const val TOKEN_URL = "https://www.freeai.com/api/cli/token"
    private const val CHAT_URL = "https://www.freeai.com/api/v1/chat/completions"
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    data class DeviceSession(
        val deviceCode: String,
        val verificationUrl: String,
        val userCode: String,
        val intervalSeconds: Long,
        val expiresInSeconds: Long
    )

    enum class PollDecision { PENDING, SLOW_DOWN, DENIED, EXPIRED, AUTHORIZED, FAILED }

    private val client = OkHttpClient.Builder()
        .dns(Dns { hostname ->
            NousEndpointDnsPolicy.validateResolvedAddresses(hostname, "freeai", Dns.SYSTEM.lookup(hostname))
        })
        .proxy(Proxy.NO_PROXY)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    suspend fun begin(): DeviceSession = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(DEVICE_URL)
            .post(ByteArray(0).toRequestBody(null))
            .header("Accept", "application/json")
            .build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IOException("FreeAI authorization could not start (HTTP ${response.code}).")
            val json = JSONObject(body)
            val deviceCode = json.optString("device_code")
            val verificationUrl = json.optString("verification_uri_complete")
            val userCode = json.optString("user_code")
            if (deviceCode.isBlank() || verificationUrl.isBlank() || userCode.isBlank()) {
                throw IOException("FreeAI returned an incomplete device authorization response.")
            }
            if (!isTrustedVerificationUrl(verificationUrl)) {
                throw IOException("FreeAI returned an untrusted verification URL; authorization was stopped.")
            }
            DeviceSession(
                deviceCode = deviceCode,
                verificationUrl = verificationUrl,
                userCode = userCode,
                intervalSeconds = json.optLong("interval", 5L).coerceAtLeast(1L),
                expiresInSeconds = json.optLong("expires_in", 600L).coerceIn(30L, 900L)
            )
        }
    }

    suspend fun awaitApproval(session: DeviceSession): String = withContext(Dispatchers.IO) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(session.expiresInSeconds)
        var interval = session.intervalSeconds
        while (System.nanoTime() < deadline) {
            delay(TimeUnit.SECONDS.toMillis(interval))
            val payload = JSONObject().put("device_code", session.deviceCode)
            val request = Request.Builder()
                .url(TOKEN_URL)
                .post(payload.toString().toRequestBody(jsonType))
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(body) }.getOrNull()
                val error = json?.optString("error").orEmpty()
                when (parsePollDecision(response.code, error, json?.optString("access_token").orEmpty())) {
                    PollDecision.PENDING -> Unit
                    PollDecision.SLOW_DOWN -> interval += 5L
                    PollDecision.DENIED -> throw IOException("FreeAI authorization was denied.")
                    PollDecision.EXPIRED -> throw IOException("FreeAI authorization expired. Please try again.")
                    PollDecision.AUTHORIZED -> {
                        val token = json?.optString("access_token").orEmpty()
                        if (token.isBlank()) throw IOException("FreeAI authorization returned no credential.")
                        verifyToken(token)
                        return@withContext token
                    }
                    PollDecision.FAILED -> throw IOException("FreeAI authorization failed (HTTP ${response.code}).")
                }
            }
        }
        throw IOException("FreeAI authorization expired. Please try again.")
    }

    private fun verifyToken(token: String) {
        val payload = JSONObject()
            .put("model", "auto/chat:free")
            .put("messages", org.json.JSONArray().put(JSONObject()
                .put("role", "user").put("content", "Reply with only OK.")))
            .put("max_tokens", 16)
            .put("stream", false)
        val request = Request.Builder()
            .url(CHAT_URL)
            .header("Authorization", "Bearer $token")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(jsonType))
            .build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            val answer = runCatching {
                JSONObject(body).getJSONArray("choices").getJSONObject(0)
                    .getJSONObject("message").optString("content")
            }.getOrDefault("")
            if (!response.isSuccessful || answer.isBlank()) {
                throw IOException("FreeAI connection test did not return a valid reply (HTTP ${response.code}).")
            }
        }
    }

    internal fun isTrustedVerificationUrl(rawUrl: String): Boolean {
        val uri = runCatching { java.net.URI(rawUrl.trim()) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            host in setOf("freeai.com", "www.freeai.com") &&
            uri.userInfo.isNullOrBlank()
    }

    internal fun parsePollDecision(httpCode: Int, error: String, accessToken: String): PollDecision {
        return when (error.trim().lowercase()) {
            "authorization_pending" -> PollDecision.PENDING
            "slow_down" -> PollDecision.SLOW_DOWN
            "access_denied", "authorization_declined" -> PollDecision.DENIED
            "expired_token", "expired" -> PollDecision.EXPIRED
            else -> when {
                httpCode in 200..299 && accessToken.isNotBlank() -> PollDecision.AUTHORIZED
                else -> PollDecision.FAILED
            }
        }
    }
}

package com.aetherai.app.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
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
    private const val MAX_RESPONSE_BODY_BYTES = 64 * 1024
    private const val MAX_DEVICE_CODE_CHARS = 2_048
    private const val MAX_USER_CODE_CHARS = 64
    private const val MAX_VERIFICATION_URL_CHARS = 2_048
    private const val MAX_POLL_INTERVAL_SECONDS = 30L

    data class DeviceSession(
        val deviceCode: String,
        val verificationUrl: String,
        val userCode: String,
        val intervalSeconds: Long,
        val expiresInSeconds: Long
    )

    enum class PollDecision { PENDING, SLOW_DOWN, DENIED, EXPIRED, AUTHORIZED, FAILED }
    enum class TokenVerificationDecision { VERIFIED, CREDENTIAL_REJECTED, RETRYABLE }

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
            val body = readBoundedBody(response.body)
            if (!response.isSuccessful) throw IOException("FreeAI authorization could not start (HTTP ${response.code}).")
            val json = JSONObject(body)
            val deviceCode = json.optString("device_code")
            val verificationUrl = json.optString("verification_uri_complete")
            val userCode = json.optString("user_code")
            if (!areDeviceAuthorizationFieldsValid(deviceCode, verificationUrl, userCode)) {
                throw IOException("FreeAI returned invalid or oversized device authorization fields.")
            }
            if (!isTrustedVerificationUrl(verificationUrl)) {
                throw IOException("FreeAI returned an untrusted verification URL; authorization was stopped.")
            }
            DeviceSession(
                deviceCode = deviceCode,
                verificationUrl = verificationUrl,
                userCode = userCode,
                intervalSeconds = json.optLong("interval", 5L).coerceIn(1L, MAX_POLL_INTERVAL_SECONDS),
                expiresInSeconds = json.optLong("expires_in", 600L).coerceIn(30L, 900L)
            )
        }
    }

    suspend fun awaitApproval(session: DeviceSession): String = withContext(Dispatchers.IO) {
        val boundedExpiry = session.expiresInSeconds.coerceIn(30L, 900L)
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(boundedExpiry)
        var interval = session.intervalSeconds.coerceIn(1L, MAX_POLL_INTERVAL_SECONDS)
        while (System.nanoTime() < deadline) {
            val remainingNanos = deadline - System.nanoTime()
            if (remainingNanos <= 0L) break
            delay(pollDelayMillis(interval, remainingNanos))
            if (System.nanoTime() >= deadline) break
            val payload = JSONObject().put("device_code", session.deviceCode)
            val request = Request.Builder()
                .url(TOKEN_URL)
                .post(payload.toString().toRequestBody(jsonType))
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                val body = readBoundedBody(response.body)
                val json = runCatching { JSONObject(body) }.getOrNull()
                val error = json?.optString("error").orEmpty()
                when (parsePollDecision(response.code, error, json?.optString("access_token").orEmpty())) {
                    PollDecision.PENDING -> Unit
                    PollDecision.SLOW_DOWN -> interval = nextPollIntervalSeconds(interval)
                    PollDecision.DENIED -> throw IOException("FreeAI authorization was denied.")
                    PollDecision.EXPIRED -> throw IOException("FreeAI authorization expired. Please try again.")
                    PollDecision.AUTHORIZED -> {
                        val token = json?.optString("access_token").orEmpty()
                        if (token.isBlank()) throw IOException("FreeAI authorization returned no credential.")
                        return@withContext token
                    }
                    PollDecision.FAILED -> throw IOException("FreeAI authorization failed (HTTP ${response.code}).")
                }
            }
        }
        throw IOException("FreeAI authorization expired. Please try again.")
    }

    /**
     * Verify a credential only after the caller has persisted it to the encrypted vault.
     * Network/service failures are retryable and must not erase a user-approved credential.
     */
    suspend fun verifyToken(token: String): TokenVerificationDecision = withContext(Dispatchers.IO) {
        try {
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
                parseTokenVerificationDecision(response.code, readBoundedBody(response.body))
            }
        } catch (error: kotlinx.coroutines.CancellationException) {
            throw error
        } catch (_: Exception) {
            TokenVerificationDecision.RETRYABLE
        }
    }

    internal fun parseTokenVerificationDecision(httpCode: Int, responseBody: String): TokenVerificationDecision {
        if (httpCode == 401) return TokenVerificationDecision.CREDENTIAL_REJECTED
        val answer = runCatching {
            JSONObject(responseBody).getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").optString("content")
        }.getOrDefault("")
        return if (httpCode in 200..299 && answer.isNotBlank()) {
            TokenVerificationDecision.VERIFIED
        } else {
            TokenVerificationDecision.RETRYABLE
        }
    }

    internal fun boundedPollIntervalSeconds(serverIntervalSeconds: Long): Long =
        serverIntervalSeconds.coerceIn(1L, MAX_POLL_INTERVAL_SECONDS)

    internal fun nextPollIntervalSeconds(currentIntervalSeconds: Long): Long =
        (boundedPollIntervalSeconds(currentIntervalSeconds) + 5L).coerceAtMost(MAX_POLL_INTERVAL_SECONDS)

    internal fun pollDelayMillis(intervalSeconds: Long, remainingNanos: Long): Long {
        if (remainingNanos <= 0L) return 0L
        return minOf(
            TimeUnit.SECONDS.toMillis(boundedPollIntervalSeconds(intervalSeconds)),
            TimeUnit.NANOSECONDS.toMillis(remainingNanos).coerceAtLeast(1L)
        )
    }

    internal fun areDeviceAuthorizationFieldsValid(deviceCode: String, verificationUrl: String, userCode: String): Boolean =
        deviceCode.isNotBlank() && deviceCode.length <= MAX_DEVICE_CODE_CHARS &&
            verificationUrl.isNotBlank() && verificationUrl.length <= MAX_VERIFICATION_URL_CHARS &&
            userCode.isNotBlank() && userCode.length <= MAX_USER_CODE_CHARS

    internal fun readBoundedBody(body: ResponseBody?, maxBytes: Int = MAX_RESPONSE_BODY_BYTES): String {
        require(maxBytes >= 0) { "Response size limit must not be negative." }
        if (body == null) return ""
        body.source().use { source ->
            source.request(maxBytes.toLong() + 1L)
            if (source.buffer.size > maxBytes) {
                throw IOException("FreeAI returned an oversized authorization response.")
            }
            return source.readUtf8()
        }
    }

    internal fun isTrustedVerificationUrl(rawUrl: String): Boolean {
        if (rawUrl.length > MAX_VERIFICATION_URL_CHARS) return false
        val uri = runCatching { java.net.URI(rawUrl.trim()) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            host in setOf("freeai.com", "www.freeai.com") &&
            (uri.port == -1 || uri.port == 443) &&
            uri.userInfo.isNullOrBlank()
    }

    internal fun parsePollDecision(httpCode: Int, error: String, accessToken: String): PollDecision {
        return when (error.trim().lowercase()) {
            "authorization_pending" -> PollDecision.PENDING
            "slow_down" -> PollDecision.SLOW_DOWN
            "access_denied", "authorization_declined" -> PollDecision.DENIED
            "expired_token", "expired" -> PollDecision.EXPIRED
            else -> when {
                httpCode in 200..299 && error.isBlank() && accessToken.isNotBlank() -> PollDecision.AUTHORIZED
                else -> PollDecision.FAILED
            }
        }
    }
}

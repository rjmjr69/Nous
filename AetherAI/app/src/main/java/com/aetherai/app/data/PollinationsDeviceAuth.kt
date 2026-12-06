package com.aetherai.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * "Connect Pollinations" sign-in using Pollinations' documented device flow (BYOP):
 * 1. POST /api/device/code  -> user_code + verification page
 * 2. The user approves in the browser
 * 3. POST /api/device/token is polled until it returns the user's key
 *
 * The returned credential must be a user-authorized secret key (sk_). NOUS separately
 * verifies the server-attested Quest-only flag before any image request. Reconnect when
 * the key expires or its Quest-only policy is not enabled.
 */
object PollinationsDeviceAuth {
    /** Optional publishable App Key (pk_...) from enter.pollinations.ai. Blank works without app attribution. */
    const val APP_KEY: String = ""

    private const val CODE_URL = "https://enter.pollinations.ai/api/device/code"
    private const val TOKEN_URL = "https://enter.pollinations.ai/api/device/token"
    private const val DEFAULT_APPROVAL_URL = "https://enter.pollinations.ai/device"
    private const val APPROVAL_PREFIX = "https://enter.pollinations.ai/"

    private val jsonType = "application/json; charset=utf-8".toMediaType()
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    data class DeviceCode(
        val deviceCode: String,
        val userCode: String,
        val verificationUri: String,
        val verificationUriComplete: String,
        val expiresInSec: Int,
        val intervalSec: Int
    )

    sealed class PollOutcome {
        data class Granted(val key: String) : PollOutcome()
        object Pending : PollOutcome()
        object SlowDown : PollOutcome()
        data class Failed(val message: String) : PollOutcome()
    }

    fun parseDeviceCode(body: String): DeviceCode? {
        val o = runCatching { JSONObject(body) }.getOrNull() ?: return null
        val deviceCode = o.optString("device_code")
        val userCode = o.optString("user_code")
        if (deviceCode.isBlank() || userCode.isBlank()) return null
        return DeviceCode(
            deviceCode = deviceCode,
            userCode = userCode,
            verificationUri = o.optString("verification_uri").ifBlank { DEFAULT_APPROVAL_URL },
            verificationUriComplete = o.optString("verification_uri_complete"),
            expiresInSec = o.optInt("expires_in", 900).coerceIn(60, 3600),
            intervalSec = o.optInt("interval", 5).coerceIn(2, 30)
        )
    }

    /** Finds the issued key in a token response without depending on one exact field name. */
    fun extractKey(o: JSONObject): String? {
        for (name in listOf("access_token", "api_key", "key", "token")) {
            val v = o.optString(name).trim()
            if (isSecretKey(v)) return v
        }
        val names = o.keys()
        while (names.hasNext()) {
            val v = o.optString(names.next()).trim()
            if (isSecretKey(v)) return v
        }
        return null
    }

    private fun isSecretKey(value: String): Boolean =
        value.startsWith("sk_") && value.none(Char::isWhitespace)

    fun classifyPollOutcome(httpCode: Int, body: String): PollOutcome {
        val o = runCatching { JSONObject(body) }.getOrNull()
        if (o != null) {
            extractKey(o)?.let { return PollOutcome.Granted(it) }
            when (o.optString("error")) {
                "authorization_pending" -> return PollOutcome.Pending
                "slow_down" -> return PollOutcome.SlowDown
                "access_denied" -> return PollOutcome.Failed("You declined the request on the Pollinations page.")
                "expired_token" -> return PollOutcome.Failed("The sign-in code expired. Tap Connect to try again.")
            }
            val detail = o.optString("error_description").ifBlank { o.optString("error") }
            if (detail.isNotBlank()) return PollOutcome.Failed(detail)
        }
        return PollOutcome.Failed("Unexpected response from Pollinations (HTTP $httpCode).")
    }

    suspend fun requestCode(): DeviceCode = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply { if (APP_KEY.isNotBlank()) put("client_id", APP_KEY) }
        val request = Request.Builder()
            .url(CODE_URL)
            .post(payload.toString().toRequestBody(jsonType))
            .build()
        http.newCall(request).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw IOException("Pollinations returned HTTP ${resp.code} when starting sign-in.")
            parseDeviceCode(body) ?: throw IOException("Pollinations sent an unreadable sign-in code.")
        }
    }

    private fun pollOnce(deviceCode: String): PollOutcome {
        val payload = JSONObject().put("device_code", deviceCode)
        val request = Request.Builder()
            .url(TOKEN_URL)
            .post(payload.toString().toRequestBody(jsonType))
            .build()
        return try {
            http.newCall(request).execute().use { resp ->
                classifyPollOutcome(resp.code, resp.body?.string().orEmpty())
            }
        } catch (e: IOException) {
            PollOutcome.Pending // transient network problem: keep waiting
        }
    }

    /** Polls until the user approves. Throws IOException on denial, expiry, or an unexpected answer. */
    suspend fun pollForKey(code: DeviceCode): String {
        var intervalMs = code.intervalSec * 1000L
        val deadline = System.currentTimeMillis() + code.expiresInSec * 1000L
        while (System.currentTimeMillis() < deadline) {
            delay(intervalMs)
            when (val outcome = withContext(Dispatchers.IO) { pollOnce(code.deviceCode) }) {
                is PollOutcome.Granted -> return outcome.key
                PollOutcome.Pending -> Unit
                PollOutcome.SlowDown -> intervalMs += 5000L
                is PollOutcome.Failed -> throw IOException(outcome.message)
            }
        }
        throw IOException("The sign-in code expired before it was approved. Tap Connect to try again.")
    }

    /** Opens the approval page, but only ever on enter.pollinations.ai. */
    fun openApprovalPage(context: Context, url: String): Boolean {
        val safeUrl = url.takeIf { it.startsWith(APPROVAL_PREFIX) } ?: DEFAULT_APPROVAL_URL
        return runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.isSuccess
    }
}

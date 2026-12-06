package com.aetherai.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.URI
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

data class PenpotMcpToken(
    val accessToken: String,
    val scope: String,
    val expiresAtMillis: Long?
)

object PenpotOAuthTokenResponseParser {
    fun parse(jsonText: String, nowMillis: Long = System.currentTimeMillis()): PenpotMcpToken {
        require(jsonText.toByteArray(StandardCharsets.UTF_8).size <= MAX_RESPONSE_BYTES) {
            "Penpot token response exceeds the supported size."
        }
        val json = JSONObject(jsonText)
        val accessToken = json.optString("access_token", "")
        require(accessToken.isNotBlank() && accessToken.length <= MAX_ACCESS_TOKEN_LENGTH &&
            accessToken.matches(ACCESS_TOKEN_PATTERN)) {
            "Penpot returned an invalid access token."
        }
        require(json.optString("token_type", "").equals("Bearer", ignoreCase = true)) {
            "Penpot returned an unsupported token type."
        }
        val scope = json.optString("scope", "")
        require(scope.split(Regex("\\s+")).contains("mcp")) {
            "Penpot token response does not grant the MCP scope."
        }
        val expiresAt = if (json.has("expires_in") && !json.isNull("expires_in")) {
            val seconds = json.optLong("expires_in", -1L)
            require(seconds in 1..MAX_TOKEN_LIFETIME_SECONDS) {
                "Penpot returned an invalid token lifetime."
            }
            Math.addExact(nowMillis, Math.multiplyExact(seconds, 1000L))
        } else null
        return PenpotMcpToken(accessToken, scope, expiresAt)
    }

    const val MAX_RESPONSE_BYTES = 64 * 1024
    const val MAX_ACCESS_TOKEN_LENGTH = 4096
    const val MAX_TOKEN_LIFETIME_SECONDS = 31L * 24 * 60 * 60
    private val ACCESS_TOKEN_PATTERN = Regex("[A-Za-z0-9._~+/-]+=*")
}

/**
 * Public-client authorization-code exchange. No client secret or Authorization
 * header is accepted or sent. The caller must validate and consume the callback first.
 */
class PenpotOAuthTokenClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()
) {
    suspend fun exchange(
        authorization: ValidatedPenpotAuthorization
    ): Result<PenpotMcpToken> = withContext(Dispatchers.IO) {
        runCatching {
            val pending = authorization.pending
            require(isSafeHttpsEndpoint(pending.tokenEndpoint) &&
                isSameOrigin(pending.tokenEndpoint, pending.issuer))
            require(pending.issuer == PenpotOAuthClientMetadata.ISSUER)
            require(pending.clientId == PenpotOAuthClientMetadata.CLIENT_ID)
            require(pending.redirectUri == PenpotOAuthClientMetadata.REDIRECT_URI)
            require(pending.resource == PenpotOAuthClientMetadata.RESOURCE)
            require(authorization.authorizationCode.isNotBlank() &&
                authorization.authorizationCode.length <= 4096)

            val form = FormBody.Builder()
                .add("grant_type", "authorization_code")
                .add("code", authorization.authorizationCode)
                .add("redirect_uri", pending.redirectUri)
                .add("client_id", pending.clientId)
                .add("code_verifier", pending.codeVerifier)
                .add("resource", pending.resource)
                .build()
            val request = Request.Builder()
                .url(pending.tokenEndpoint)
                .post(form)
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                val body = response.body
                val contentType = body?.contentType()?.toString().orEmpty()
                    .substringBefore(';').trim().lowercase()
                require(response.code == 200) {
                    "Penpot token exchange failed (HTTP ${response.code})."
                }
                require(contentType == "application/json") {
                    "Penpot token endpoint did not return JSON."
                }
                val bytes = body?.byteStream()?.use { input ->
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(4096)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        require(output.size() + count <= PenpotOAuthTokenResponseParser.MAX_RESPONSE_BYTES) {
                            "Penpot token response exceeds the supported size."
                        }
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                } ?: ByteArray(0)
                PenpotOAuthTokenResponseParser.parse(
                    bytes.toString(StandardCharsets.UTF_8)
                )
            }
        }
    }

    private fun isSafeHttpsEndpoint(value: String): Boolean = runCatching {
        val uri = URI(value)
        uri.isAbsolute && uri.scheme.equals("https", true) &&
            !uri.host.isNullOrBlank() && uri.rawUserInfo == null &&
            uri.rawFragment == null && uri.rawQuery == null &&
            (uri.port == -1 || uri.port == 443)
    }.getOrDefault(false)

    private fun isSameOrigin(left: String, right: String): Boolean = runCatching {
        val a = URI(left)
        val b = URI(right)
        a.scheme.equals("https", true) && b.scheme.equals("https", true) &&
            a.host.equals(b.host, true) && (a.port == -1 || a.port == 443) &&
            (b.port == -1 || b.port == 443)
    }.getOrDefault(false)
}

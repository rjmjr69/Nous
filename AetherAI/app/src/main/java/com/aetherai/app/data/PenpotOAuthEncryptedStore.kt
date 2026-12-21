package com.aetherai.app.data

import com.aetherai.app.BuildConfig
import com.aetherai.app.SecureKeyVault
import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

object PenpotOAuthClientMetadata {
    const val CLIENT_ID =
        "https://cdn.jsdelivr.net/gh/rjmjr69/Nous@penpot-cimd-v3/oauth/penpot-client-metadata.json"
    val REDIRECT_URI: String
        get() = "${BuildConfig.APPLICATION_ID}://oauth/callback"

    internal fun isCallbackUri(scheme: String?, host: String?, path: String?, applicationId: String): Boolean =
        scheme == applicationId && host == "oauth" && path == "/callback"

    const val RESOURCE = "https://design.penpot.app/mcp/stream"
    const val ISSUER = "https://design.penpot.app/api/mcp/oauth"
    const val RESOURCE_METADATA_URL = "https://design.penpot.app/api/mcp/oauth/resource"
    const val PLUGIN_MANIFEST_URL = PenpotBridgeManifestChecker.MANIFEST_URL
}

data class PendingPenpotOAuth(
    val clientId: String,
    val redirectUri: String,
    val issuer: String,
    val resource: String,
    val authorizationEndpoint: String,
    val tokenEndpoint: String,
    val codeVerifier: String,
    val state: String,
    val requireIssuerParameter: Boolean,
    val createdAtMillis: Long,
    val expiresAtMillis: Long
)

data class ValidatedPenpotAuthorization(
    val pending: PendingPenpotOAuth,
    val authorizationCode: String
)

sealed class PenpotOAuthCallbackResult {
    data class Accepted(val authorization: ValidatedPenpotAuthorization) : PenpotOAuthCallbackResult()
    data class Rejected(val reason: String) : PenpotOAuthCallbackResult()
}

/** Strict callback checks for Penpot's reverse-domain native redirect and RFC 9207 issuer. */
object PenpotOAuthCallbackValidator {
    fun validate(
        callbackUrl: String,
        pending: PendingPenpotOAuth,
        nowMillis: Long = System.currentTimeMillis()
    ): PenpotOAuthCallbackResult {
        return runCatching {
            require(nowMillis >= pending.createdAtMillis && nowMillis < pending.expiresAtMillis) {
                "Pending Penpot authorization has expired."
            }
            require(pending.clientId == PenpotOAuthClientMetadata.CLIENT_ID) {
                "Unexpected Penpot OAuth client identifier."
            }
            require(pending.issuer == PenpotOAuthClientMetadata.ISSUER) {
                "Unexpected Penpot OAuth issuer."
            }
            require(pending.redirectUri == PenpotOAuthClientMetadata.REDIRECT_URI) {
                "Unexpected Penpot OAuth redirect URI."
            }
            require(pending.resource == PenpotOAuthClientMetadata.RESOURCE) {
                "Unexpected Penpot MCP resource."
            }
            require(isReverseDomainRedirect(pending.redirectUri)) {
                "Penpot native callback must use a reverse-domain URI scheme."
            }
            val callback = URI(callbackUrl)
            val params = parseUniqueQuery(callback.rawQuery.orEmpty())
            val returnedIssuer = params["iss"]
            if (pending.requireIssuerParameter) {
                require(!returnedIssuer.isNullOrBlank()) {
                    "Penpot OAuth callback is missing the required issuer parameter."
                }
            }
            if (!returnedIssuer.isNullOrBlank()) {
                require(constantTimeEquals(returnedIssuer, pending.issuer)) {
                    "Penpot OAuth callback issuer mismatch."
                }
            }
            when (val result = McpOAuthSecurity.validateCallback(
                callbackUrl = callbackUrl,
                expectedRedirectUri = pending.redirectUri,
                expectedState = pending.state
            )) {
                is McpOAuthSecurity.CallbackResult.Success ->
                    ValidatedPenpotAuthorization(pending, result.code)
                is McpOAuthSecurity.CallbackResult.Failure ->
                    error(result.error)
            }
        }.fold(
            onSuccess = { PenpotOAuthCallbackResult.Accepted(it) },
            onFailure = { PenpotOAuthCallbackResult.Rejected(it.message ?: "Invalid Penpot OAuth callback.") }
        )
    }

    fun isReverseDomainRedirect(value: String): Boolean = runCatching {
        val uri = URI(value)
        val scheme = uri.scheme.orEmpty()
        uri.isAbsolute && scheme.contains('.') && !uri.isOpaque &&
            uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null &&
            uri == URI(PenpotOAuthClientMetadata.REDIRECT_URI)
    }.getOrDefault(false)

    private fun parseUniqueQuery(query: String): Map<String, String> {
        require(query.length <= 8192) { "OAuth callback query exceeds the supported size." }
        val result = linkedMapOf<String, String>()
        if (query.isBlank()) return result
        val pairs = query.split("&")
        require(pairs.size <= 32) { "OAuth callback contains too many parameters." }
        pairs.forEach { pair ->
            val parts = pair.split("=", limit = 2)
            val key = URLDecoder.decode(parts[0], "UTF-8")
            val value = URLDecoder.decode(parts.getOrElse(1) { "" }, "UTF-8")
            require(key.isNotBlank() && !result.containsKey(key)) {
                "Duplicate OAuth callback parameter."
            }
            result[key] = value
        }
        return result
    }

    private fun constantTimeEquals(left: String, right: String): Boolean =
        MessageDigest.isEqual(
            left.toByteArray(StandardCharsets.UTF_8),
            right.toByteArray(StandardCharsets.UTF_8)
        )
}

/**
 * Pending PKCE data and the resulting Penpot bearer token are encrypted with
 * different SecureKeyVault purposes. SharedPreferences contains ciphertext only.
 */
class PenpotOAuthEncryptedStore(
    context: Context,
    private val clock: () -> Long = System::currentTimeMillis,
    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
) {
    private val appContext = context.applicationContext

    fun savePending(pending: PendingPenpotOAuth) {
        validatePending(pending)
        val encrypted = SecureKeyVault.encryptLocalData(
            appContext,
            PENDING_PURPOSE,
            pendingToJson(pending).toString()
        )
        check(preferences.edit().putString(PENDING_KEY, encrypted).commit()) {
            "Unable to persist encrypted Penpot authorization state."
        }
        val readBack = preferences.getString(PENDING_KEY, null)
            ?: error("Encrypted Penpot authorization state was not persisted.")
        val verified = pendingFromJson(
            JSONObject(SecureKeyVault.decryptLocalData(appContext, PENDING_PURPOSE, readBack))
        )
        check(verified == pending) {
            "Encrypted Penpot authorization state failed read-back verification."
        }
    }

    /** Consumes the ciphertext before validation, so callback replay cannot reuse it. */
    fun consumePending(callbackUrl: String): PenpotOAuthCallbackResult {
        val encrypted = preferences.getString(PENDING_KEY, null)
            ?: return PenpotOAuthCallbackResult.Rejected("No pending Penpot authorization exists.")
        if (!preferences.edit().remove(PENDING_KEY).commit()) {
            return PenpotOAuthCallbackResult.Rejected("Unable to consume pending Penpot authorization.")
        }
        return runCatching {
            val raw = SecureKeyVault.decryptLocalData(appContext, PENDING_PURPOSE, encrypted)
            val pending = pendingFromJson(JSONObject(raw))
            validatePending(pending)
            PenpotOAuthCallbackValidator.validate(callbackUrl, pending, clock())
        }.getOrElse {
            PenpotOAuthCallbackResult.Rejected(it.message ?: "Pending Penpot authorization could not be opened.")
        }
    }

    fun clearPending() {
        preferences.edit().remove(PENDING_KEY).commit()
    }

    fun saveToken(token: PenpotMcpToken, issuer: String, resource: String) {
        validateToken(token)
        require(issuer == PenpotOAuthClientMetadata.ISSUER &&
            resource == PenpotOAuthClientMetadata.RESOURCE)
        val payload = JSONObject().apply {
            put("accessToken", token.accessToken)
            put("tokenType", "Bearer")
            put("scope", token.scope)
            put("issuer", issuer)
            put("resource", resource)
            put("savedAtMillis", clock())
            put("expiresAtMillis", token.expiresAtMillis ?: JSONObject.NULL)
        }
        val encrypted = SecureKeyVault.encryptLocalData(
            appContext,
            TOKEN_PURPOSE,
            payload.toString()
        )
        check(preferences.edit().putString(TOKEN_KEY, encrypted).commit()) {
            "Unable to persist encrypted Penpot access token."
        }
        val readBack = preferences.getString(TOKEN_KEY, null)
            ?: error("Encrypted Penpot token was not persisted.")
        val verified = JSONObject(
            SecureKeyVault.decryptLocalData(appContext, TOKEN_PURPOSE, readBack)
        )
        check(verified.optString("accessToken") == token.accessToken &&
            verified.optString("tokenType") == "Bearer" &&
            verified.optString("scope") == token.scope &&
            verified.optString("issuer") == issuer &&
            verified.optString("resource") == resource) {
            "Encrypted Penpot token failed read-back verification."
        }
    }

    fun loadToken(expectedIssuer: String, expectedResource: String): StoredPenpotMcpToken? {
        val encrypted = preferences.getString(TOKEN_KEY, null) ?: return null
        return runCatching {
            val json = JSONObject(
                SecureKeyVault.decryptLocalData(appContext, TOKEN_PURPOSE, encrypted)
            )
            val token = StoredPenpotMcpToken(
                accessToken = json.optString("accessToken"),
                tokenType = json.optString("tokenType"),
                scope = json.optString("scope"),
                issuer = json.optString("issuer"),
                resource = json.optString("resource"),
                savedAtMillis = json.optLong("savedAtMillis"),
                expiresAtMillis = if (json.isNull("expiresAtMillis")) null else json.optLong("expiresAtMillis")
            )
            require(token.tokenType.equals("Bearer", true))
            require(token.savedAtMillis > 0)
            require(token.issuer == expectedIssuer && token.resource == expectedResource)
            require(token.scope.split(Regex("\\s+")).contains("mcp"))
            require(isValidAccessToken(token.accessToken))
            require(token.expiresAtMillis == null || token.expiresAtMillis > clock())
            token
        }.getOrElse {
            preferences.edit().remove(TOKEN_KEY).commit()
            null
        }
    }

    fun clearToken() {
        preferences.edit().remove(TOKEN_KEY).commit()
    }

    fun hasPendingAuthorization(): Boolean = !preferences.getString(PENDING_KEY, null).isNullOrBlank()
    fun hasStoredToken(): Boolean = !preferences.getString(TOKEN_KEY, null).isNullOrBlank()

    private fun validatePending(value: PendingPenpotOAuth) {
        require(value.clientId == PenpotOAuthClientMetadata.CLIENT_ID)
        require(value.redirectUri == PenpotOAuthClientMetadata.REDIRECT_URI)
        require(value.resource == PenpotOAuthClientMetadata.RESOURCE)
        require(value.issuer == PenpotOAuthClientMetadata.ISSUER)
        require(isSameOriginHttps(value.authorizationEndpoint, value.issuer) &&
            isSameOriginHttps(value.tokenEndpoint, value.issuer))
        require(value.codeVerifier.matches(Regex("[A-Za-z0-9_-]{43,128}")))
        require(value.state.matches(Regex("[A-Za-z0-9_-]{32,128}")))
        require(value.createdAtMillis > 0 && value.expiresAtMillis > value.createdAtMillis)
        require(clock() >= value.createdAtMillis && clock() < value.expiresAtMillis)
        require(value.expiresAtMillis - value.createdAtMillis <= MAX_PENDING_AGE_MILLIS)
        require(value.requireIssuerParameter)
    }

    private fun pendingToJson(value: PendingPenpotOAuth) = JSONObject().apply {
        put("clientId", value.clientId)
        put("redirectUri", value.redirectUri)
        put("issuer", value.issuer)
        put("resource", value.resource)
        put("authorizationEndpoint", value.authorizationEndpoint)
        put("tokenEndpoint", value.tokenEndpoint)
        put("codeVerifier", value.codeVerifier)
        put("state", value.state)
        put("requireIssuerParameter", value.requireIssuerParameter)
        put("createdAtMillis", value.createdAtMillis)
        put("expiresAtMillis", value.expiresAtMillis)
    }

    private fun pendingFromJson(json: JSONObject) = PendingPenpotOAuth(
        clientId = json.optString("clientId"),
        redirectUri = json.optString("redirectUri"),
        issuer = json.optString("issuer"),
        resource = json.optString("resource"),
        authorizationEndpoint = json.optString("authorizationEndpoint"),
        tokenEndpoint = json.optString("tokenEndpoint"),
        codeVerifier = json.optString("codeVerifier"),
        state = json.optString("state"),
        requireIssuerParameter = json.optBoolean("requireIssuerParameter", false),
        createdAtMillis = json.optLong("createdAtMillis"),
        expiresAtMillis = json.optLong("expiresAtMillis")
    )

    private fun validateToken(token: PenpotMcpToken) {
        require(isValidAccessToken(token.accessToken))
        require(token.scope.split(Regex("\\s+")).contains("mcp"))
        require(token.expiresAtMillis == null || token.expiresAtMillis > clock())
    }

    private fun isSameOriginHttps(value: String, issuer: String): Boolean = runCatching {
        val uri = URI(value)
        val issuerUri = URI(issuer)
        uri.isAbsolute && uri.scheme.equals("https", true) &&
            uri.host.equals(issuerUri.host, true) && uri.rawUserInfo == null &&
            uri.rawFragment == null && uri.rawQuery == null &&
            (uri.port == -1 || uri.port == 443)
    }.getOrDefault(false)

    private fun isValidAccessToken(value: String): Boolean =
        value.isNotBlank() && value.length <= 4096 &&
            value.matches(Regex("[A-Za-z0-9._~+/-]+=*"))

    companion object {
        private const val PREFS_NAME = "mcp_oauth_secure_v1"
        private const val PENDING_KEY = "penpot_pending_ciphertext"
        private const val TOKEN_KEY = "penpot_token_ciphertext"
        private const val PENDING_PURPOSE = "mcp_oauth_pending_v1"
        private const val TOKEN_PURPOSE = "mcp_oauth_tokens_v1"
        private const val MAX_PENDING_AGE_MILLIS = 10 * 60 * 1000L
    }
}

data class StoredPenpotMcpToken(
    val accessToken: String,
    val tokenType: String,
    val scope: String,
    val issuer: String,
    val resource: String,
    val savedAtMillis: Long,
    val expiresAtMillis: Long?
)

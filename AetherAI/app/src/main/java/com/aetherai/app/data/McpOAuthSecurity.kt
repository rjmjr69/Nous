package com.aetherai.app.data

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * Build258 OAuth security primitives for native MCP clients.
 *
 * This is deliberately UI- and network-client-agnostic. It does not fetch metadata,
 * open a browser, persist credentials, or authorize tools. Callers must use the
 * returned HTTPS URLs with bounded HTTP clients and the existing owner approval flow.
 */
object McpOAuthSecurity {
    data class PkceRequest(
        val authorizationUrl: String,
        val redirectUri: String,
        val state: String,
        val codeVerifier: String,
        val resource: String,
        val issuer: String
    )

    data class AuthorizationCode(val code: String, val state: String)

    data class ValidatedAuthorization(
        val code: String,
        val codeVerifier: String,
        val redirectUri: String,
        val resource: String,
        val issuer: String
    )

    sealed class PendingFlowResult {
        data class Accepted(val authorization: ValidatedAuthorization) : PendingFlowResult()
        data class Rejected(val reason: String) : PendingFlowResult()
    }

    /** One in-memory authorization; every callback attempt consumes it, even on failure. */
    /** A stale or forged callback cannot consume the owner's current authorization attempt. */
    class PendingAuthorizationStore {
        private val pending = java.util.concurrent.atomic.AtomicReference<PkceRequest?>(null)

        fun begin(request: PkceRequest) {
            pending.set(request)
        }

        fun cancel() {
            pending.getAndSet(null)
        }

        fun consume(callbackUrl: String): PendingFlowResult {
            val request = pending.get()
                ?: return PendingFlowResult.Rejected("No pending OAuth authorization exists.")
            return when (val callback = validateCallback(
                callbackUrl = callbackUrl,
                expectedRedirectUri = request.redirectUri,
                expectedState = request.state
            )) {
                is CallbackResult.Success -> {
                    if (!pending.compareAndSet(request, null)) {
                        return PendingFlowResult.Rejected("The pending OAuth authorization changed before the callback was accepted.")
                    }
                    PendingFlowResult.Accepted(
                        ValidatedAuthorization(
                            code = callback.code,
                            codeVerifier = request.codeVerifier,
                            redirectUri = request.redirectUri,
                            resource = request.resource,
                            issuer = request.issuer
                        )
                    )
                }
                is CallbackResult.Failure -> PendingFlowResult.Rejected(callback.error)
            }
        }
    }

    sealed class CallbackResult {
        data class Success(val code: String) : CallbackResult()
        data class Failure(val error: String) : CallbackResult()
    }

    private val random = SecureRandom()
    private val base64Url = Base64.getUrlEncoder().withoutPadding()

    fun protectedResourceMetadataCandidates(resourceUrl: String): List<String> {
        val resource = requireHttpsUri(resourceUrl)
        require(resource.rawQuery == null && resource.rawFragment == null) {
            "MCP resource URL must not contain query or fragment data."
        }
        val origin = origin(resource)
        val path = resource.rawPath.orEmpty().trimEnd('/')
        val pathSpecific = origin + "/.well-known/oauth-protected-resource" + path
        val root = origin + "/.well-known/oauth-protected-resource"
        return listOf(pathSpecific, root).distinct()
    }

    fun authorizationServerMetadataCandidates(issuerUrl: String): List<String> {
        val issuer = requireHttpsUri(issuerUrl)
        require(issuer.rawQuery == null && issuer.rawFragment == null) {
            "Authorization issuer must not contain query or fragment data."
        }
        val base = origin(issuer)
        val path = issuer.rawPath.orEmpty().trimEnd('/')
        if (path.isBlank()) {
            return listOf(
                base + "/.well-known/oauth-authorization-server",
                base + "/.well-known/openid-configuration"
            )
        }
        return listOf(
            base + "/.well-known/oauth-authorization-server" + path,
            base + "/.well-known/openid-configuration" + path,
            base + path + "/.well-known/openid-configuration"
        ).distinct()
    }

    /** RFC 8414 / OIDC issuer binding is exact; do not accept a different issuer. */
    fun validateMetadataIssuer(expectedIssuer: String, returnedIssuer: String): Boolean {
        return runCatching {
            val expected = requireHttpsUri(expectedIssuer)
            val returned = requireHttpsUri(returnedIssuer)
            expected.rawQuery == null && expected.rawFragment == null &&
                returned.rawQuery == null && returned.rawFragment == null &&
                expected.toASCIIString() == returned.toASCIIString()
        }.getOrDefault(false)
    }

    fun createPkceRequest(
        authorizationEndpoint: String,
        clientId: String,
        redirectUri: String,
        resource: String,
        issuer: String,
        scopes: List<String> = emptyList()
    ): PkceRequest {
        val endpoint = requireHttpsUri(authorizationEndpoint)
        require(endpoint.rawFragment == null && endpoint.rawQuery == null) {
            "Authorization endpoint cannot contain query or fragment data."
        }
        require(clientId.isNotBlank() && clientId.length <= 512) { "Invalid OAuth client ID." }
        val redirect = URI(redirectUri)
        val redirectScheme = redirect.scheme.orEmpty().lowercase()
        require(redirect.isAbsolute && redirectScheme !in setOf("http", "javascript", "file", "content", "data", "intent") &&
            redirect.rawQuery == null && redirect.rawFragment == null && redirect.rawUserInfo == null &&
            (redirectScheme != "https" || !redirect.host.isNullOrBlank())) {
            "Invalid OAuth redirect URI. Use a registered HTTPS app link or private-use app scheme."
        }
        val resourceUri = requireHttpsUri(resource)
        require(resourceUri.rawQuery == null && resourceUri.rawFragment == null) {
            "Protected resource identifier cannot contain query or fragment data."
        }
        val issuerUri = requireHttpsUri(issuer)
        require(issuerUri.rawQuery == null && issuerUri.rawFragment == null) {
            "Issuer cannot contain query or fragment data."
        }

        val verifier = randomToken(32)
        val state = randomToken(32)
        val challenge = base64Url.encodeToString(
            MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(StandardCharsets.US_ASCII))
        )
        val params = linkedMapOf(
            "response_type" to "code",
            "client_id" to clientId,
            "redirect_uri" to redirectUri,
            "code_challenge" to challenge,
            "code_challenge_method" to "S256",
            "state" to state,
            "resource" to resourceUri.toASCIIString()
        )
        if (scopes.isNotEmpty()) {
            require(scopes.size <= 32 && scopes.all { it.isNotBlank() && it.length <= 128 }) {
                "Invalid OAuth scope request."
            }
            params["scope"] = scopes.distinct().joinToString(" ")
        }
        val query = params.entries.joinToString("&") {
            encode(it.key) + "=" + encode(it.value)
        }
        val existing = endpoint.rawQuery
        val authUrl = endpoint.toASCIIString() + (if (existing.isNullOrBlank()) "?" else "&") + query
        return PkceRequest(authUrl, redirectUri, state, verifier, resourceUri.toASCIIString(), issuerUri.toASCIIString())
    }

    /**
     * Validates an OAuth callback and consumes its state exactly once.
     * The caller must additionally exchange the code over HTTPS and validate the token response.
     */
    fun validateCallback(
        callbackUrl: String,
        expectedRedirectUri: String,
        expectedState: String
    ): CallbackResult {
        return runCatching {
            val actual = URI(callbackUrl)
            val expected = URI(expectedRedirectUri)
            require(sameRedirect(actual, expected)) { "OAuth callback URI mismatch." }
            require(actual.rawFragment == null && actual.rawUserInfo == null) {
                "OAuth callback contains forbidden URI components."
            }
            val params = parseUniqueQuery(actual.rawQuery.orEmpty())
            val state = params["state"] ?: error("OAuth callback is missing state.")
            require(constantTimeEquals(state, expectedState)) { "OAuth state mismatch." }
            val error = params["error"]
            val code = params["code"]
            require(!(error != null && code != null)) { "OAuth callback contains both code and error." }
            if (error != null) CallbackResult.Failure(error.take(128))
            else CallbackResult.Success(code?.takeIf { it.isNotBlank() && it.length <= 4096 }
                ?: error("OAuth callback is missing a valid authorization code."))
        }.getOrElse { CallbackResult.Failure(it.message ?: "Invalid OAuth callback.") }
    }

    fun constantTimeEquals(left: String, right: String): Boolean {
        return MessageDigest.isEqual(
            left.toByteArray(StandardCharsets.UTF_8),
            right.toByteArray(StandardCharsets.UTF_8)
        )
    }

    private fun parseUniqueQuery(query: String): Map<String, String> {
        val result = linkedMapOf<String, String>()
        if (query.isBlank()) return result
        query.split("&").forEach { pair ->
            val parts = pair.split("=", limit = 2)
            val key = URLDecoder.decode(parts[0], "UTF-8")
            val value = URLDecoder.decode(parts.getOrElse(1) { "" }, "UTF-8")
            require(key.isNotBlank() && !result.containsKey(key)) { "Duplicate OAuth callback parameter." }
            result[key] = value
        }
        return result
    }

    private fun sameRedirect(actual: URI, expected: URI): Boolean {
        val hostsMatch = if (actual.host == null || expected.host == null) {
            actual.host == null && expected.host == null
        } else {
            actual.host.equals(expected.host, ignoreCase = true)
        }
        return actual.scheme.equals(expected.scheme, ignoreCase = true) &&
            hostsMatch &&
            effectivePort(actual) == effectivePort(expected) &&
            actual.rawPath.orEmpty() == expected.rawPath.orEmpty()
    }

    private fun effectivePort(uri: URI): Int = when {
        uri.port >= 0 -> uri.port
        uri.scheme.equals("https", true) -> 443
        uri.scheme.equals("http", true) -> 80
        else -> -1
    }

    private fun requireHttpsUri(value: String): URI {
        val uri = URI(value)
        require(uri.isAbsolute && uri.scheme.equals("https", true) &&
            !uri.host.isNullOrBlank() && uri.rawUserInfo == null &&
            (uri.port == -1 || uri.port == 443)) {
            "Only absolute HTTPS URLs on the default port without userinfo are allowed."
        }
        return uri
    }

    private fun origin(uri: URI): String = "https://" + uri.host.lowercase()

    private fun randomToken(bytes: Int): String {
        val value = ByteArray(bytes)
        random.nextBytes(value)
        return base64Url.encodeToString(value)
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")
}

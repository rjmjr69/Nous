package com.aetherai.app.data

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.net.URI
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit
import org.json.JSONArray
import org.json.JSONObject

/**
 * Build261 bounded OAuth metadata discovery.
 *
 * Metadata GETs never accept or attach bearer credentials. Redirects are limited to one
 * same-origin HTTPS hop, bodies are capped, and issuer/resource identifiers are bound
 * exactly before any registration or authorization decision is returned.
 *
 * Call discover() from Dispatchers.IO; it performs synchronous bounded HTTP requests.
 */
class McpOAuthMetadataDiscovery(
    private val transport: MetadataHttpTransport = OkHttpMetadataHttpTransport()
) {
    data class ProtectedResourceMetadata(
        val resource: String,
        val authorizationServers: List<String>,
        val scopesSupported: List<String>
    )

    data class AuthorizationServerMetadata(
        val issuer: String,
        val authorizationEndpoint: String,
        val tokenEndpoint: String,
        val registrationEndpoint: String?,
        val clientIdMetadataDocumentSupported: Boolean,
        val codeChallengeMethodsSupported: List<String>,
        val scopesSupported: List<String>,
        val authorizationResponseIssuerParameterSupported: Boolean
    )

    data class Discovery(
        val protectedResource: ProtectedResourceMetadata,
        val authorizationServer: AuthorizationServerMetadata
    )

    data class HttpResult(
        val statusCode: Int,
        val contentType: String?,
        val body: ByteArray,
        val location: String? = null
    )

    fun interface MetadataHttpTransport {
        /** URL only: this interface intentionally has no credential/header parameter. */
        fun get(url: String, maxBytes: Int): HttpResult
    }

    class MetadataHttpException(
        val statusCode: Int,
        message: String
    ) : IllegalStateException(message)

    fun discover(resourceUrl: String, challengeMetadataUrl: String? = null): Discovery {
        val resource = requireResourceUrl(resourceUrl)
        val prmUrls = if (challengeMetadataUrl != null) {
            requireSameOrigin(resource, challengeMetadataUrl)
            listOf(challengeMetadataUrl)
        } else {
            McpOAuthSecurity.protectedResourceMetadataCandidates(resource)
        }
        val prmJson = fetchFirstAvailable(prmUrls)
        val prm = parseProtectedResourceMetadata(prmJson, resource)
        require(prm.authorizationServers.isNotEmpty()) {
            "Protected resource metadata does not advertise an OAuth authorization server."
        }

        var lastNotFound: Throwable? = null
        for (issuer in prm.authorizationServers) {
            val urls = McpOAuthSecurity.authorizationServerMetadataCandidates(issuer)
            try {
                val asJson = fetchFirstAvailable(urls)
                return Discovery(prm, parseAuthorizationServerMetadata(asJson, issuer))
            } catch (error: MetadataHttpException) {
                if (error.statusCode == 404 || error.statusCode == 410) {
                    lastNotFound = error
                    continue
                }
                throw error
            }
        }
        throw IllegalStateException(
            "No advertised authorization server exposed valid OAuth metadata.",
            lastNotFound
        )
    }

    fun parseProtectedResourceMetadata(json: String, expectedResource: String): ProtectedResourceMetadata {
        require(json.toByteArray(StandardCharsets.UTF_8).size <= MAX_METADATA_BYTES) {
            "Protected resource metadata exceeds the supported size."
        }
        val expected = requireResourceUrl(expectedResource)
        val root = JSONObject(json)
        val resource = root.optString("resource", "")
        require(resource == expected) { "Protected resource metadata resource identifier mismatch." }
        val servers = readStringArray(root, "authorization_servers", MAX_AUTHORIZATION_SERVERS)
            .map { requireMetadataEndpoint(it, allowQuery = false) }
            .distinct()
        val scopes = readStringArray(root, "scopes_supported", MAX_SCOPES)
        require(scopes.all { it.length <= MAX_SCOPE_LENGTH && SCOPE_PATTERN.matches(it) }) {
            "Protected resource metadata contains an invalid scope."
        }
        return ProtectedResourceMetadata(expected, servers, scopes)
    }

    fun parseAuthorizationServerMetadata(json: String, expectedIssuer: String): AuthorizationServerMetadata {
        require(json.toByteArray(StandardCharsets.UTF_8).size <= MAX_METADATA_BYTES) {
            "Authorization server metadata exceeds the supported size."
        }
        val root = JSONObject(json)
        val issuer = root.optString("issuer", "")
        require(McpOAuthSecurity.validateMetadataIssuer(expectedIssuer, issuer)) {
            "Authorization server metadata issuer mismatch."
        }
        val authorizationEndpoint = requireMetadataEndpoint(
            root.optString("authorization_endpoint", ""),
            allowQuery = true
        )
        val tokenEndpoint = requireMetadataEndpoint(
            root.optString("token_endpoint", ""),
            allowQuery = false
        )
        val challengeMethods = readStringArray(root, "code_challenge_methods_supported", 16)
        require("S256" in challengeMethods) {
            "Authorization server does not advertise required PKCE S256 support."
        }
        val responseTypes = readStringArray(root, "response_types_supported", 32)
        require("code" in responseTypes) {
            "Authorization server does not advertise the authorization-code response type."
        }
        val grantTypes = readStringArray(root, "grant_types_supported", 32)
        require(grantTypes.isEmpty() || "authorization_code" in grantTypes) {
            "Authorization server does not advertise the authorization-code grant."
        }
        val tokenAuthMethods = readStringArray(root, "token_endpoint_auth_methods_supported", 32)
        require("none" in tokenAuthMethods) {
            "Authorization server does not advertise public-client token authentication."
        }
        val registration = root.optString("registration_endpoint", "")
            .takeIf { it.isNotBlank() }
            ?.let { requireMetadataEndpoint(it, allowQuery = false) }
        return AuthorizationServerMetadata(
            issuer = issuer,
            authorizationEndpoint = authorizationEndpoint,
            tokenEndpoint = tokenEndpoint,
            registrationEndpoint = registration,
            clientIdMetadataDocumentSupported =
                root.optBoolean("client_id_metadata_document_supported", false),
            codeChallengeMethodsSupported = challengeMethods,
            scopesSupported = readStringArray(root, "scopes_supported", MAX_SCOPES),
            authorizationResponseIssuerParameterSupported =
                root.optBoolean("authorization_response_iss_parameter_supported", false)
        )
    }

    private fun fetchFirstAvailable(urls: List<String>): String {
        require(urls.isNotEmpty() && urls.size <= MAX_METADATA_CANDIDATES) {
            "Invalid OAuth metadata candidate count."
        }
        var lastNotFound: Throwable? = null
        for (url in urls) {
            try {
                return fetchJson(url)
            } catch (error: MetadataHttpException) {
                if (error.statusCode == 404 || error.statusCode == 410) {
                    lastNotFound = error
                    continue
                }
                throw error
            }
        }
        throw IllegalStateException("OAuth metadata was not found at the advertised discovery locations.", lastNotFound)
    }

    private fun fetchJson(initialUrl: String): String {
        var current = requireMetadataEndpoint(initialUrl, allowQuery = false)
        val initialOrigin = origin(current)
        repeat(MAX_REDIRECTS + 1) { hop ->
            val result = transport.get(current, MAX_METADATA_BYTES)
            if (result.statusCode in REDIRECT_CODES) {
                require(hop < MAX_REDIRECTS) { "OAuth metadata redirect limit exceeded." }
                val location = result.location ?: error("OAuth metadata redirect omitted Location.")
                val next = URI(current).resolve(location).toASCIIString()
                requireMetadataEndpoint(next, allowQuery = false)
                require(origin(next) == initialOrigin) {
                    "Cross-origin OAuth metadata redirects are not permitted."
                }
                current = next
            } else {
                if (result.statusCode != 200) {
                    throw MetadataHttpException(
                        result.statusCode,
                        "OAuth metadata request failed with HTTP ${result.statusCode}."
                    )
                }
                require(result.body.size <= MAX_METADATA_BYTES) {
                    "OAuth metadata response exceeds the supported size."
                }
                val type = result.contentType?.substringBefore(';')?.trim()?.lowercase().orEmpty()
                require(type == "application/json" || type.endsWith("+json")) {
                    "OAuth metadata response is not JSON."
                }
                return result.body.toString(StandardCharsets.UTF_8)
            }
        }
        error("OAuth metadata redirect processing failed.")
    }

    private fun readStringArray(root: JSONObject, key: String, maxItems: Int): List<String> {
        if (!root.has(key) || root.isNull(key)) return emptyList()
        val array = root.optJSONArray(key) ?: error("OAuth metadata field '$key' must be an array.")
        require(array.length() <= maxItems) { "OAuth metadata field '$key' contains too many entries." }
        return buildList {
            for (index in 0 until array.length()) {
                val value = array.optString(index, "")
                require(value.isNotBlank() && value.length <= MAX_FIELD_LENGTH) {
                    "OAuth metadata field '$key' contains an invalid entry."
                }
                add(value)
            }
        }
    }

    private fun requireResourceUrl(value: String): String {
        val safe = requireMetadataEndpoint(value, allowQuery = false)
        require(URI(safe).rawFragment == null) { "MCP resource URL cannot contain a fragment." }
        return safe
    }

    private fun requireMetadataEndpoint(value: String, allowQuery: Boolean): String {
        val uri = URI(value)
        require(uri.isAbsolute && uri.scheme.equals("https", true) &&
            !uri.host.isNullOrBlank() && uri.rawUserInfo == null &&
            uri.rawFragment == null && (uri.port == -1 || uri.port == 443) &&
            (allowQuery || uri.rawQuery == null)) {
            "OAuth metadata endpoints must be absolute HTTPS URLs without credentials or fragments."
        }
        return uri.toASCIIString()
    }

    private fun requireSameOrigin(resource: String, metadataUrl: String) {
        val safeMetadata = requireMetadataEndpoint(metadataUrl, allowQuery = false)
        require(origin(resource) == origin(safeMetadata)) {
            "Protected resource metadata must be hosted on the MCP resource origin."
        }
    }

    private fun origin(value: String): String {
        val uri = URI(value)
        return "https://${uri.host.lowercase()}"
    }

    companion object {
        const val MAX_METADATA_BYTES = 64 * 1024
        const val MAX_AUTHORIZATION_SERVERS = 8
        const val MAX_SCOPES = 64
        const val MAX_SCOPE_LENGTH = 128
        const val MAX_FIELD_LENGTH = 2048
        const val MAX_METADATA_CANDIDATES = 4
        const val MAX_REDIRECTS = 1
        private val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
        private val SCOPE_PATTERN = Regex("[A-Za-z0-9:._/-]{1,128}")
    }
}

private class OkHttpMetadataHttpTransport : McpOAuthMetadataDiscovery.MetadataHttpTransport {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    override fun get(url: String, maxBytes: Int): McpOAuthMetadataDiscovery.HttpResult {
        val request = Request.Builder()
            .url(url)
            .get()
            .header("Accept", "application/json")
            .header("Cache-Control", "no-cache")
            .build()
        client.newCall(request).execute().use { response ->
            val body = response.body
            val declaredLength = body?.contentLength() ?: 0L
            require(declaredLength <= maxBytes.toLong() || declaredLength == -1L) {
                "OAuth metadata response exceeds the supported size."
            }
            val bytes = if (body == null) ByteArray(0) else body.byteStream().use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    require(output.size() + count <= maxBytes) {
                        "OAuth metadata response exceeds the supported size."
                    }
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
            return McpOAuthMetadataDiscovery.HttpResult(
                statusCode = response.code,
                contentType = body?.contentType()?.toString(),
                body = bytes,
                location = response.header("Location")
            )
        }
    }
}

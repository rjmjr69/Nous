package com.aetherai.app.data

import java.net.URI

/**
 * Build259 host-side MCP OAuth coordination primitives.
 *
 * These parsers do not perform network requests, open a browser, persist credentials,
 * or grant tool permissions. Network/registration/token actions remain host-coordinated.
 */
object McpOAuthCoordinatorPrimitives {
    data class BearerChallenge(
        val resourceMetadata: String?,
        val scopes: List<String>
    )

    enum class RegistrationMethod { PRE_REGISTERED, CLIENT_ID_METADATA_DOCUMENT, DYNAMIC_REGISTRATION, USER_ACTION_REQUIRED }

    /**
     * Parses bounded WWW-Authenticate values without splitting commas inside quoted strings.
     * Unknown schemes are ignored. Ambiguous/duplicate Bearer parameters are rejected.
     */
    fun parseBearerChallenges(headers: List<String>): List<BearerChallenge> {
        require(headers.size <= 8) { "Too many WWW-Authenticate header values." }
        val output = mutableListOf<BearerChallenge>()
        headers.forEach { header ->
            require(header.length <= 8192) { "WWW-Authenticate header exceeds the supported size." }
            var index = 0
            while (index < header.length) {
                while (index < header.length && (header[index].isWhitespace() || header[index] == ',')) index++
                val schemeStart = index
                while (index < header.length && isToken(header[index])) index++
                if (schemeStart == index) break
                val scheme = header.substring(schemeStart, index)
                while (index < header.length && header[index].isWhitespace()) index++
                if (!scheme.equals("Bearer", ignoreCase = true)) {
                    index = skipChallenge(header, index)
                    continue
                }

                val params = linkedMapOf<String, String>()
                var malformed = false
                while (index < header.length) {
                    while (index < header.length && header[index].isWhitespace()) index++
                    val keyStart = index
                    while (index < header.length && isToken(header[index])) index++
                    if (keyStart == index) break
                    val key = header.substring(keyStart, index).lowercase()
                    while (index < header.length && header[index].isWhitespace()) index++
                    if (index >= header.length || header[index] != '=') {
                        // A new auth scheme begins here (for example ", Basic realm=...").
                        break
                    }
                    index++
                    while (index < header.length && header[index].isWhitespace()) index++
                    val value = if (index < header.length && header[index] == '"') {
                        index++
                        val valueBuilder = StringBuilder()
                        var closed = false
                        while (index < header.length) {
                            val ch = header[index++]
                            when {
                                ch == '"' -> { closed = true; break }
                                ch == '\\' && index < header.length -> valueBuilder.append(header[index++])
                                ch == '\\' -> { malformed = true; break }
                                else -> valueBuilder.append(ch)
                            }
                        }
                        if (!closed) malformed = true
                        valueBuilder.toString()
                    } else {
                        val start = index
                        while (index < header.length && header[index] != ',' && !header[index].isWhitespace()) index++
                        header.substring(start, index)
                    }
                    if (params.put(key, value) != null) malformed = true
                    while (index < header.length && header[index].isWhitespace()) index++
                    if (index < header.length && header[index] == ',') {
                        index++
                        val lookahead = index
                        while (index < header.length && header[index].isWhitespace()) index++
                        val nextStart = index
                        while (index < header.length && isToken(header[index])) index++
                        val nextEnd = index
                        while (index < header.length && header[index].isWhitespace()) index++
                        val isAnotherParameter = nextStart < nextEnd && index < header.length && header[index] == '='
                        index = if (isAnotherParameter) nextEnd else lookahead
                        if (!isAnotherParameter) break
                    } else {
                        break
                    }
                }
                if (!malformed) {
                    val resource = params["resource_metadata"]
                    val scopes = params["scope"]?.split(Regex("\\s+"))?.filter { it.isNotBlank() }.orEmpty()
                    if (scopes.size <= 64 && scopes.all { it.length <= 128 }) {
                        val safeResource = resource?.takeIf(::isSafeMetadataUrl)
                        output += BearerChallenge(safeResource, scopes)
                    }
                }
                if (index < header.length && header[index] == ',') index++
            }
        }
        return output
    }

    /** RFC 9207: compare every present iss; require it when metadata advertises support. */
    fun validateAuthorizationResponseIssuer(
        expectedIssuer: String,
        returnedIssuer: String?,
        issuerParameterSupported: Boolean
    ): Boolean {
        if (returnedIssuer.isNullOrBlank()) return !issuerParameterSupported
        return expectedIssuer.isNotBlank() && expectedIssuer == returnedIssuer
    }

    /**
     * RFC 2026-07-28 registration preference:
     * existing issuer-bound registration, then CIMD, then legacy DCR, otherwise owner setup.
     */
    fun chooseRegistrationMethod(
        hasIssuerBoundPreRegistration: Boolean,
        cimdSupported: Boolean,
        registrationEndpoint: String?
    ): RegistrationMethod {
        if (hasIssuerBoundPreRegistration) return RegistrationMethod.PRE_REGISTERED
        if (cimdSupported) return RegistrationMethod.CLIENT_ID_METADATA_DOCUMENT
        if (!registrationEndpoint.isNullOrBlank() && isSafeMetadataUrl(registrationEndpoint)) {
            return RegistrationMethod.DYNAMIC_REGISTRATION
        }
        return RegistrationMethod.USER_ACTION_REQUIRED
    }

    fun isSafeMetadataUrl(value: String): Boolean = runCatching {
        val uri = URI(value)
        uri.isAbsolute && uri.scheme.equals("https", ignoreCase = true) &&
            !uri.host.isNullOrBlank() && uri.rawUserInfo == null &&
            uri.rawFragment == null && (uri.port == -1 || uri.port in 1..65535) &&
            uri.rawQuery == null
    }.getOrDefault(false)

    private fun skipChallenge(value: String, start: Int): Int {
        var index = start
        var quoted = false
        var escaped = false
        while (index < value.length) {
            val ch = value[index]
            if (escaped) escaped = false
            else if (quoted && ch == '\\') escaped = true
            else if (ch == '"') quoted = !quoted
            else if (ch == ',' && !quoted) return index + 1
            index++
        }
        return index
    }

    private fun isToken(ch: Char): Boolean =
        ch.isLetterOrDigit() || ch in "!#$%&'*+-.^_`|~"
}

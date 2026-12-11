package com.aetherai.app.data

/**
 * Redacts common credential formats from provider-controlled error text before it is
 * persisted in chat diagnostics or shown to the owner. Secrets should never be in errors.
 */
object ProviderDiagnosticRedactor {
    private val bearerToken = Regex("""(?i)\bBearer\s+[A-Za-z0-9._~+/=-]+""")
    private val namedSecret = Regex(
        """(?i)\b(api[_-]?key|access[_-]?token|refresh[_-]?token|authorization)["']?\s*[:=]\s*["']?[^,\s"'&}]+"""
    )
    private val querySecret = Regex(
        """(?i)([?&](?:key|token|api_key|access_token|refresh_token)=)[^&#\s]+"""
    )
    private val providerKey = Regex("""\b(?:sk[-_][A-Za-z0-9_-]{12,}|AIza[0-9A-Za-z_-]{20,})\b""")

    fun sanitize(input: String, maxChars: Int = 420): String {
        val normalized = input.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ')
        val bearerSafe = bearerToken.replace(normalized, "Bearer [REDACTED]")
        val namedSafe = namedSecret.replace(bearerSafe) { match ->
            match.groupValues[1] + "=[REDACTED]"
        }
        val querySafe = querySecret.replace(namedSafe) { match ->
            match.groupValues[1] + "[REDACTED]"
        }
        val keySafe = providerKey.replace(querySafe, "[REDACTED]")
        return keySafe.take(maxChars.coerceIn(0, 2_000))
    }
}

package com.aetherai.app.data

/**
 * Defense-in-depth sanitizer for owner-initiated diagnostic clipboard exports.
 * This is not a substitute for source sensitivity classification: private source
 * payloads must not be passed into diagnostic summaries in the first place.
 * Callers apply this before durable provenance storage and again at clipboard export.
 */
object DiagnosticExportRedactor {
    private const val MAX_EXPORT_CHARS = 48_000
    private const val TRUNCATION_MARKER = "\n[Diagnostic export truncated at the safety limit.]"

    private val pemPrivateKey = Regex(
        "-----BEGIN (?:RSA |EC |OPENSSH |DSA )?PRIVATE KEY-----[\\s\\S]*?-----END (?:RSA |EC |OPENSSH |DSA )?PRIVATE KEY-----",
        RegexOption.IGNORE_CASE
    )
    private val bearerCredential = Regex("(?i)\\b(Bearer\\s+)[A-Za-z0-9._~+/=-]{8,}")
    private val authorizationHeader = Regex(
        """(?im)(["']?\\bauthorization["']?\\s*:\\s*)("[^"\\\\]*(?:\\\\.[^"\\\\]*)*"|'[^'\\\\]*(?:\\\\.[^'\\\\]*)*'|[^\\r\\n]+)"""
    )
    private val cookieHeader = Regex(
        """(?im)(\b(?:cookie|set-cookie)["']?\s*:\s*)("(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|[^\r\n]+)"""
    )
    private val basicCredential = Regex("(?i)\\b(Basic\\s+)[A-Za-z0-9+/=]{8,}")
    private val credentialAssignment = Regex(
        "(?i)([\"']?(?:api[_-]?key|x-api-key|access[_-]?token|refresh[_-]?token|client[_-]?secret|token|secret|private[_-]?key|session[_-]?id|password|passwd)[\"']?\\s*[:=]\\s*)(?:\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|[^\\s,;<>]+)"
    )
    private val queryCredential = Regex(
        "(?i)([?&](?:api[_-]?key|access[_-]?token|refresh[_-]?token|client[_-]?secret|token|password)=)[^&#\\s]+"
    )
    // Device-derived location is useful to the model but must not be copied into durable
    // diagnostics or clipboard traces as if it were public source material.
    private val privateLocationLine = Regex(
        "(?im)(\\b(?:verified reverse-geocoded address|precise device location|device gps coordinates?)\\s*:\\s*)[^\\r\\n]+"
    )
    private val labeledCoordinates = Regex(
        "(?i)\\b(?:latitude|longitude|lat|lon)\\s*[:=]\\s*-?\\d{1,3}(?:\\.\\d+)?"
    )
    private val jwt = Regex("\\beyJ[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{8,}\\b")
    private val recognizableToken = Regex(
        "(?i)\\b(?:sk-[A-Za-z0-9_-]{16,}|AIza[A-Za-z0-9_-]{20,}|gh[pousr]_[A-Za-z0-9_]{20,}|github_pat_[A-Za-z0-9_]{20,}|xox[baprs]-[A-Za-z0-9-]{16,})\\b"
    )

    fun redact(value: String, maxChars: Int = MAX_EXPORT_CHARS): String {
        if (value.isEmpty()) return value
        val safeLimit = maxChars.coerceAtLeast(TRUNCATION_MARKER.length)
        var safe = value
            .replace(pemPrivateKey, "[REDACTED PRIVATE KEY]")
            .replace(cookieHeader) { match ->
                val rawValue = match.groupValues[2]
                val safeValue = when {
                    rawValue.startsWith('"') && rawValue.endsWith('"') -> "\"[REDACTED]\""
                    rawValue.startsWith('\'') && rawValue.endsWith('\'') -> "'[REDACTED]'"
                    else -> "[REDACTED]"
                }
                match.groupValues[1] + safeValue
            }
            .replace(authorizationHeader) { match ->
                val rawValue = match.groupValues[2]
                val safeValue = when {
                    rawValue.startsWith('"') && rawValue.endsWith('"') -> "\"[REDACTED]\""
                    rawValue.startsWith('\'') && rawValue.endsWith('\'') -> "'[REDACTED]'"
                    else -> "[REDACTED]"
                }
                match.groupValues[1] + safeValue
            }
            .replace(bearerCredential) { match -> match.groupValues[1] + "[REDACTED]" }
            .replace(basicCredential) { match -> match.groupValues[1] + "[REDACTED]" }
            .replace(credentialAssignment) { match -> match.groupValues[1] + "[REDACTED]" }
            .replace(queryCredential) { match -> match.groupValues[1] + "[REDACTED]" }
            .replace(privateLocationLine) { match -> match.groupValues[1] + "[REDACTED LOCATION]" }
            .replace(labeledCoordinates, "[REDACTED COORDINATE]")
            .replace(jwt, "[REDACTED JWT]")
            .replace(recognizableToken, "[REDACTED TOKEN]")
        if (safe.length > safeLimit) {
            safe = safe.take(safeLimit - TRUNCATION_MARKER.length) + TRUNCATION_MARKER
        }
        return safe
    }
}

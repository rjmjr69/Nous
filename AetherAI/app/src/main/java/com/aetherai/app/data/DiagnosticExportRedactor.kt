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
    // Match only the key and separator here. Values are scanned iteratively below so
    // long escaped strings cannot trigger catastrophic regex backtracking or stack growth.
    private val authorizationHeaderKey = Regex("""(?im)(["']?\bauthorization["']?\s*:\s*)""")
    private val cookieHeaderKey = Regex("""(?im)(\b(?:cookie|set-cookie)["']?\s*:\s*)""")
    private val credentialAssignmentKey = Regex(
        """(?im)(["']?(?:api[_-]?key|x-api-key|access[_-]?token|refresh[_-]?token|client[_-]?secret|token|secret|private[_-]?key|session[_-]?id|password|passwd)["']?\s*[:=]\s*)"""
    )
    private val basicCredential = Regex("(?i)\\b(Basic\\s+)[A-Za-z0-9+/=]{8,}")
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

    private fun redactKeyedValues(
        input: String,
        keyPattern: Regex,
        consumeUnquotedToLineEnd: Boolean
    ): String {
        val matches = keyPattern.findAll(input)
        val output = StringBuilder(input.length)
        var cursor = 0
        for (match in matches) {
            val keyStart = match.range.first
            if (keyStart < cursor) continue
            val keyEnd = match.range.last + 1
            output.append(input, cursor, keyEnd)
            var valueStart = keyEnd
            while (valueStart < input.length && input[valueStart].isWhitespace() &&
                input[valueStart] != '\r' && input[valueStart] != '\n'
            ) {
                valueStart++
            }
            output.append(input, keyEnd, valueStart)
            var valueEnd = valueStart
            val quote = input.getOrNull(valueStart)
            if (quote == '"' || quote == '\'') {
                valueEnd++
                while (valueEnd < input.length) {
                    when (input[valueEnd]) {
                        '\\' -> valueEnd = (valueEnd + 2).coerceAtMost(input.length)
                        quote -> {
                            valueEnd++
                            break
                        }
                        '\r', '\n' -> break
                        else -> valueEnd++
                    }
                }
                output.append(quote).append("[REDACTED]").append(quote)
            } else {
                if (consumeUnquotedToLineEnd) {
                    while (valueEnd < input.length && input[valueEnd] != '\r' && input[valueEnd] != '\n') {
                        valueEnd++
                    }
                } else {
                    while (valueEnd < input.length && !input[valueEnd].isWhitespace() &&
                        input[valueEnd] !in charArrayOf(',', ';', '<', '>')
                    ) {
                        valueEnd++
                    }
                }
                output.append("[REDACTED]")
            }
            cursor = valueEnd
        }
        output.append(input, cursor, input.length)
        return output.toString()
    }

    fun redact(value: String, maxChars: Int = MAX_EXPORT_CHARS): String {
        if (value.isEmpty()) return value
        val safeLimit = maxChars.coerceAtLeast(TRUNCATION_MARKER.length)
        var safe = value
            .replace(pemPrivateKey, "[REDACTED PRIVATE KEY]")
            .let { redactKeyedValues(it, cookieHeaderKey, consumeUnquotedToLineEnd = true) }
            .let { redactKeyedValues(it, authorizationHeaderKey, consumeUnquotedToLineEnd = true) }
            .let { redactKeyedValues(it, credentialAssignmentKey, consumeUnquotedToLineEnd = false) }
            .replace(bearerCredential) { match -> match.groupValues[1] + "[REDACTED]" }
            .replace(basicCredential) { match -> match.groupValues[1] + "[REDACTED]" }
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

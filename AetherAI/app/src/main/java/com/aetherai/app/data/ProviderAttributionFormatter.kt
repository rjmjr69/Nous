package com.aetherai.app.data

/**
 * Formats only upstream-reported serving-provider attribution.
 *
 * The configured route/provider is not evidence of which upstream provider actually served
 * a request, so missing response attribution must remain explicitly unknown. Provider-supplied
 * labels are also treated as untrusted display text: control characters are removed, whitespace
 * is collapsed, and the label is bounded before it reaches diagnostics or the transcript.
 */
object ProviderAttributionFormatter {
    private const val MAX_LABEL_CHARS = 80

    private fun isBidirectionalControl(character: Char): Boolean = when (character) {
        '\u061C', '\u200E', '\u200F',
        '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
        '\u2066', '\u2067', '\u2068', '\u2069' -> true
        else -> false
    }

    fun actualServingProvider(actualProviderName: String?): String {
        val raw = actualProviderName ?: return "Not reported"
        val normalized = buildString {
            var previousWasWhitespace = false
            for (character in raw) {
                if (character.isWhitespace()) {
                    if (isNotEmpty() && !previousWasWhitespace) append(' ')
                    previousWasWhitespace = true
                } else if (Character.isISOControl(character) || isBidirectionalControl(character)) {
                    continue
                } else {
                    append(character)
                    previousWasWhitespace = false
                }
                if (length >= MAX_LABEL_CHARS) break
            }
        }.trim()
        return normalized.ifEmpty { "Not reported" }
    }
}

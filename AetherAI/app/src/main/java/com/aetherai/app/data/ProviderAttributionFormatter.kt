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

    fun actualServingProvider(actualProviderName: String?): String {
        val raw = actualProviderName ?: return "Not reported"
        val normalized = buildString {
            var previousWasWhitespace = false
            for (character in raw) {
                if (character.isWhitespace()) {
                    if (isNotEmpty() && !previousWasWhitespace) append(' ')
                    previousWasWhitespace = true
                } else if (Character.isISOControl(character)) {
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

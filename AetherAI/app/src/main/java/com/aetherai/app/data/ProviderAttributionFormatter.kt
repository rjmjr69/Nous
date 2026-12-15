package com.aetherai.app.data

/**
 * Formats only upstream-reported serving-provider attribution.
 *
 * The configured route/provider is not evidence of which upstream provider actually served
 * a request, so missing response attribution must remain explicitly unknown.
 */
object ProviderAttributionFormatter {
    fun actualServingProvider(actualProviderName: String?): String =
        actualProviderName?.trim()?.takeIf { it.isNotEmpty() } ?: "Not reported"
}

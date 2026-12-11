package com.aetherai.app.data

import org.json.JSONArray
import org.json.JSONObject

/** Request-level OpenRouter endpoint restriction generated only from the host-owned endpoint catalog. */
object OpenRouterProviderRoutingPolicy {
    fun isFreeOnlyEnforced(options: ChatOptions): Boolean =
        options.freeOnlyMode || !options.allowPaidApi

    fun isFreeOnlyRouteEligible(options: ChatOptions, allowedProviders: List<String>): Boolean =
        isFreeOnlyEnforced(options) &&
            options.openRouterByokDisabledConfirmed &&
            allowedProviders.isNotEmpty()

    // A soft preference keeps OpenRouter's adaptive, cache-aware router active.
    // Three seconds at p90 follows OpenRouter's published preference example; it is
    // not a hard timeout, endpoint exclusion, or latency guarantee.
    const val FASTEST_PREFERRED_MAX_LATENCY_P90_SECONDS = 3.0

    fun preferredMaxLatencyP90SecondsForRoutingMode(options: ChatOptions): Double? =
        if (options.routingModeLabel.equals("Fastest", ignoreCase = true)) {
            FASTEST_PREFERRED_MAX_LATENCY_P90_SECONDS
        } else null

    fun buildProviderConfig(
        allowedTags: List<String>,
        requireParameters: Boolean,
        preferredMaxLatencyP90Seconds: Double? = null
    ): JSONObject? {
        val tags = allowedTags.map { it.trim().lowercase() }
            .filter { it.matches(Regex("[a-z0-9_-]{1,64}")) }
            .distinct()
            .take(64)
        if (tags.isEmpty()) return null
        // "only" is the hard allowlist. Do not set "order" or "sort": both would
        // bypass OpenRouter's adaptive provider router and its warm-cache affinity.
        // preferred_max_latency only moves slower endpoints behind preferred ones;
        // it does not remove them. Fallback stays inside "only"; max_price is a hard cap.
        val config = JSONObject()
            .put("only", JSONArray(tags))
            .put("allow_fallbacks", true)
            .put("max_price", JSONObject()
                .put("prompt", 0.0)
                .put("completion", 0.0)
                .put("request", 0.0)
                .put("image", 0.0))
        if (requireParameters) config.put("require_parameters", true)
        preferredMaxLatencyP90Seconds
            ?.takeIf { it.isFinite() && it in 0.1..60.0 }
            ?.let { seconds ->
                config.put("preferred_max_latency", JSONObject().put("p90", seconds))
            }
        return config
    }
}

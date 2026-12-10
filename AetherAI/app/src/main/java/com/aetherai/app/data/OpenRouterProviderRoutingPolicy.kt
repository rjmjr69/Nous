package com.aetherai.app.data

import org.json.JSONArray
import org.json.JSONObject

/** Request-level OpenRouter endpoint restriction generated only from the host-owned endpoint catalog. */
object OpenRouterProviderRoutingPolicy {
    data class LatencyPreference internal constructor(
        val p50Seconds: Double,
        val p90Seconds: Double
    ) {
        init {
            require(p50Seconds.isFinite() && p50Seconds in 0.1..60.0)
            require(p90Seconds.isFinite() && p90Seconds in p50Seconds..120.0)
        }
    }
    fun isFreeOnlyEnforced(options: ChatOptions): Boolean =
        options.freeOnlyMode || !options.allowPaidApi

    fun isFreeOnlyRouteEligible(options: ChatOptions, allowedProviders: List<String>): Boolean =
        isFreeOnlyEnforced(options) &&
            options.openRouterByokDisabledConfirmed &&
            allowedProviders.isNotEmpty()

    /**
     * Prefer responsive endpoints without setting provider.sort. Explicit sorting bypasses
     * OpenRouter's adaptive cache-aware router and can break provider stickiness across turns.
     * These are preferences, not hard limits; max_price and the verified allowlist remain hard.
     */
    fun latencyPreferenceForRoutingMode(options: ChatOptions): LatencyPreference? =
        if (options.routingModeLabel.equals("Fastest", ignoreCase = true)) {
            LatencyPreference(p50Seconds = 2.0, p90Seconds = 5.0)
        } else null

    fun buildProviderConfig(
        allowedTags: List<String>,
        requireParameters: Boolean,
        latencyPreference: LatencyPreference? = null
    ): JSONObject? {
        val tags = allowedTags.map { it.trim().lowercase() }
            .filter { it.matches(Regex("[a-z0-9_-]{1,64}")) }
            .distinct()
            .take(64)
        if (tags.isEmpty()) return null
        // "only" is the hard allowlist. Do not set "order" or "sort": both bypass
        // OpenRouter's default adaptive/cache-aware provider selection. Fastest adds only a
        // soft latency preference; fallback remains within the allowlist and max_price is hard.
        val config = JSONObject()
            .put("only", JSONArray(tags))
            .put("allow_fallbacks", true)
            .put("max_price", JSONObject()
                .put("prompt", 0.0)
                .put("completion", 0.0)
                .put("request", 0.0)
                .put("image", 0.0))
        if (requireParameters) config.put("require_parameters", true)
        latencyPreference?.let {
            config.put(
                "preferred_max_latency",
                JSONObject().put("p50", it.p50Seconds).put("p90", it.p90Seconds)
            )
        }
        return config
    }
}

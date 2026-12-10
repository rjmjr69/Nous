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

    fun sortForRoutingMode(options: ChatOptions): String? =
        if (options.routingModeLabel.equals("Fastest", ignoreCase = true)) "latency" else null

    fun buildProviderConfig(
        allowedTags: List<String>,
        requireParameters: Boolean,
        sort: String? = null
    ): JSONObject? {
        val tags = allowedTags.map { it.trim().lowercase() }
            .filter { it.matches(Regex("[a-z0-9_-]{1,64}")) }
            .distinct()
            .take(64)
        if (tags.isEmpty()) return null
        // "only" is the hard allowlist. Avoid "order" so Smart uses OpenRouter's
        // adaptive router and Fastest's explicit sort is not shadowed by a fixed order.
        // Fallback remains enabled only within the allowlist; max_price is a second hard cap.
        val config = JSONObject()
            .put("only", JSONArray(tags))
            .put("allow_fallbacks", true)
            .put("max_price", JSONObject()
                .put("prompt", 0.0)
                .put("completion", 0.0)
                .put("request", 0.0)
                .put("image", 0.0))
        if (requireParameters) config.put("require_parameters", true)
        sort?.takeIf { it in setOf("price", "throughput", "latency") }?.let { config.put("sort", it) }
        return config
    }
}

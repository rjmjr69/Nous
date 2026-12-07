package com.aetherai.app.ui

import com.aetherai.app.data.OpenRouterProviderEndpoint
import java.math.BigDecimal

/** User-facing, literal presentation of provider-reported endpoint telemetry. */
object OpenRouterEndpointHealthPresentation {
    fun row(endpoint: OpenRouterProviderEndpoint): String {
        val health = endpoint.health
        val fields = buildList {
            health.providerStatus?.let { add("status code $it") }
            health.uptimeLast30m?.let { add("30m uptime ${format(it)}%") }
            health.latencyP50?.let { add("latency p50 ${format(it)}") }
            health.throughputP50?.let { add("throughput p50 ${format(it)}") }
        }
        return if (fields.isEmpty()) {
            "${endpoint.providerName}: health metrics unavailable"
        } else {
            "${endpoint.providerName}: ${fields.joinToString(" · ")}"
        }
    }

    private fun format(value: Double): String =
        BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
}

package com.aetherai.app.data

import kotlin.math.exp

enum class RouteSelectionMode { SMART, FREE_ONLY, FASTEST, REASONING }

data class RouteTelemetry(
    val recentLatencyMs: Long = 850L,
    val recentErrors: Int = 0,
    val recentSuccesses: Int = 1,
    val isLinkedAccount: Boolean = false,
    val hasApiKey: Boolean = false,
    val latencyMeasured: Boolean = false
)

data class QuantumScoredRoute(
    val route: ProviderRoute,
    val hamiltonianCost: Double,
    val quantumBoltzmannWeight: Double,
    val rationale: String
)

/** Classical route scoring. Historical Quantum/Hamiltonian names remain for compatibility. */
object QuantumRouteOptimizer {
    fun computeHamiltonianCost(
        route: ProviderRoute,
        telemetry: RouteTelemetry = RouteTelemetry(),
        options: ChatOptions = ChatOptions(),
        requiresImages: Boolean = false
    ): Double {
        var energy = 0.0
        if (options.freeOnlyMode || !options.allowPaidApi) {
            energy += if (route.isFreeTier) -1.25 else 8.5
        } else {
            energy += if (route.isFreeTier) -0.4 else 0.35
        }
        if (!telemetry.hasApiKey) energy += 6.0 else energy -= 0.75
        if (telemetry.isLinkedAccount) energy -= 0.55
        val spec = ProviderCatalog.byId(route.providerId)
        if (requiresImages && !spec.supportsImages) energy += 5.0
        if (options.webSearch && route.providerId == "gemini") energy -= 0.45
        val latencyTerm = (telemetry.recentLatencyMs.coerceIn(100L, 10_000L) / 1000.0) * 0.45
        val totalCalls = (telemetry.recentErrors + telemetry.recentSuccesses).coerceAtLeast(1)
        val errorRate = telemetry.recentErrors.toDouble() / totalCalls.toDouble()
        val reliabilityTerm = (errorRate * 3.5) - ((1.0 - errorRate) * 0.5)
        return energy + latencyTerm + reliabilityTerm
    }

    private fun reasoningCapabilityScore(route: ProviderRoute): Int {
        val id = route.providerId.lowercase()
        val model = route.model.lowercase()
        var score = 0
        if (listOf("reason", "thinking", "pro", "opus", "sonnet", "deepseek", "gpt-oss", "qwen3").any { it in model }) score += 3
        if (id in setOf("deepseek", "anthropic")) score += 2
        if (id == "gemini" && listOf("pro", "carbon", "research").any { it in model }) score += 2
        if (id == "openrouter" && listOf("deepseek", "claude", "nemotron").any { it in model }) score += 2
        return score
    }

    /**
     * Smart preserves the user's primary route. Specialized modes deliberately promote
     * their best eligible route to the first position actually attempted by the router.
     */
    fun optimizeRoutes(
        routes: List<ProviderRoute>,
        primaryProviderId: String,
        telemetryByProvider: Map<String, RouteTelemetry> = emptyMap(),
        options: ChatOptions = ChatOptions(),
        requiresImages: Boolean = false,
        annealingTemperature: Double = 1.15,
        pinnedFallbackOrder: List<String> = emptyList(),
        selectionMode: RouteSelectionMode = RouteSelectionMode.SMART
    ): List<QuantumScoredRoute> {
        if (routes.isEmpty()) return emptyList()
        val eligible = when {
            selectionMode == RouteSelectionMode.FREE_ONLY || options.freeOnlyMode -> routes.filter { it.isFreeTier }
            else -> routes.filter { it.isFreeTier || options.allowPaidApi }
        }
        if (eligible.isEmpty()) return emptyList()

        val temperature = annealingTemperature.coerceAtLeast(0.15)
        val scored = eligible.map { route ->
            val telemetry = telemetryByProvider[route.providerId] ?: RouteTelemetry()
            val cost = computeHamiltonianCost(route, telemetry, options, requiresImages)
            QuantumScoredRoute(route, cost, 0.0, "")
        }
        val minCost = scored.minOf { it.hamiltonianCost }
        val weights = scored.map { exp(-((it.hamiltonianCost - minCost).coerceAtLeast(0.0)) / temperature) }
        val weightSum = weights.sum().coerceAtLeast(1e-9)
        val weighted = scored.mapIndexed { index, item ->
            item.copy(
                quantumBoltzmannWeight = weights[index] / weightSum,
                rationale = "${selectionMode.name} candidate · E=${String.format("%.2f", item.hamiltonianCost)}"
            )
        }

        val sorted = when (selectionMode) {
            RouteSelectionMode.SMART -> {
                val primary = eligible.firstOrNull { it.providerId == primaryProviderId } ?: eligible.first()
                val pinnedRank = pinnedFallbackOrder.map { it.trim().lowercase() }
                    .filter { it.isNotBlank() && it != primary.providerId.lowercase() }
                    .distinct().withIndex().associate { it.value to it.index }
                val primaryScore = weighted.first { it.route == primary }
                listOf(primaryScore) + weighted.filterNot { it.route == primary }.sortedWith(
                    compareBy<QuantumScoredRoute> { pinnedRank[it.route.providerId.lowercase()] ?: Int.MAX_VALUE }
                        .thenBy { if (it.route.providerId.equals("pollinations", ignoreCase = true)) 1 else 0 }
                        .thenBy { it.hamiltonianCost }
                        .thenByDescending { it.quantumBoltzmannWeight }
                )
            }
            RouteSelectionMode.FASTEST -> weighted.sortedWith(
                compareBy<QuantumScoredRoute> { if ((telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).latencyMeasured) 0 else 1 }
                    .thenBy { (telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).recentLatencyMs }
                    .thenBy { it.hamiltonianCost }
            )
            RouteSelectionMode.REASONING -> weighted.sortedWith(
                compareByDescending<QuantumScoredRoute> { reasoningCapabilityScore(it.route) }
                    .thenBy { it.hamiltonianCost }
            )
            RouteSelectionMode.FREE_ONLY -> weighted.sortedBy { it.hamiltonianCost }
        }
        return sorted
    }

    fun buildOptimizedRouteList(
        routes: List<ProviderRoute>,
        primaryProviderId: String,
        telemetryByProvider: Map<String, RouteTelemetry> = emptyMap(),
        options: ChatOptions = ChatOptions(),
        requiresImages: Boolean = false,
        pinnedFallbackOrder: List<String> = emptyList(),
        selectionMode: RouteSelectionMode = RouteSelectionMode.SMART
    ): List<ProviderRoute> = optimizeRoutes(
        routes = routes,
        primaryProviderId = primaryProviderId,
        telemetryByProvider = telemetryByProvider,
        options = options,
        requiresImages = requiresImages,
        pinnedFallbackOrder = pinnedFallbackOrder,
        selectionMode = selectionMode
    ).map { it.route }

    fun describePlan(scored: List<QuantumScoredRoute>): String {
        if (scored.isEmpty()) return "No routes configured."
        val fallbacks = scored.drop(1).take(3)
        if (fallbacks.isEmpty()) return scored.first().rationale
        val summary = fallbacks.joinToString(" → ") {
            "${ProviderCatalog.byId(it.route.providerId).displayName} (${String.format("%.2f", it.hamiltonianCost)})"
        }
        return "Smart fallback order: $summary"
    }
}

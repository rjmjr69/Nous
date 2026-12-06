package com.aetherai.app.data

import java.util.Locale
import kotlin.math.exp

enum class RouteSelectionMode { SMART, FREE_ONLY, FASTEST, REASONING }

data class RouteTelemetry(
    val recentLatencyMs: Long = 850L,
    val recentErrors: Int = 0,
    val recentSuccesses: Int = 0,
    val isLinkedAccount: Boolean = false,
    val hasApiKey: Boolean = false
)

data class QuantumScoredRoute(
    val route: ProviderRoute,
    val hamiltonianCost: Double,
    val quantumBoltzmannWeight: Double,
    val rationale: String
)

/** Classical route scoring. Historical Quantum/Hamiltonian names remain for compatibility. */
object QuantumRouteOptimizer {
    private fun telemetryFor(
        providerId: String,
        telemetryByProvider: Map<String, RouteTelemetry>
    ): RouteTelemetry = telemetryByProvider[providerId] ?: RouteTelemetry()

    /**
     * Hard eligibility is evaluated before any ranking. Unknown credentials are not
     * assumed available, and an image request can never be routed to a text-only provider.
     */
    private fun isEligible(
        route: ProviderRoute,
        telemetry: RouteTelemetry,
        options: ChatOptions,
        requiresImages: Boolean,
        selectionMode: RouteSelectionMode
    ): Boolean {
        if (!telemetry.hasApiKey && !telemetry.isLinkedAccount) return false
        if (requiresImages && !ProviderCatalog.byId(route.providerId).supportsImages) return false
        val freeOnly = selectionMode == RouteSelectionMode.FREE_ONLY || options.freeOnlyMode || !options.allowPaidApi
        if (freeOnly && !route.isFreeTier) return false
        return true
    }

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
        if (!telemetry.hasApiKey && !telemetry.isLinkedAccount) energy += 6.0
        else energy -= 0.75
        if (telemetry.isLinkedAccount) energy -= 0.55
        val spec = ProviderCatalog.byId(route.providerId)
        if (requiresImages && !spec.supportsImages) energy += 5.0
        if (options.webSearch && route.providerId == "gemini") energy -= 0.45
        val latencyTerm = (telemetry.recentLatencyMs.coerceIn(100L, 10_000L) / 1000.0) * 0.45
        val totalCalls = telemetry.recentErrors.coerceAtLeast(0) + telemetry.recentSuccesses.coerceAtLeast(0)
        // No observations means unknown reliability, not a synthetic successful history.
        val reliabilityTerm = if (totalCalls == 0) {
            0.0
        } else {
            val errorRate = telemetry.recentErrors.coerceAtLeast(0).toDouble() / totalCalls.toDouble()
            (errorRate * 3.5) - ((1.0 - errorRate) * 0.5)
        }
        return energy + latencyTerm + reliabilityTerm
    }

    private fun reasoningCapabilityScore(route: ProviderRoute): Int {
        val id = route.providerId.lowercase(Locale.ROOT)
        val model = route.model.lowercase(Locale.ROOT)
        val tokens = model.split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }.toSet()
        val hasReasoningToken = tokens.any {
            it in setOf("reason", "reasoning", "thinking", "pro", "opus", "sonnet", "deepseek", "qwen3", "research")
        } || model.contains("gpt-oss")
        var score = if (hasReasoningToken) 3 else 0
        if (id in setOf("deepseek", "anthropic")) score += 2
        if (id == "gemini" && tokens.any { it in setOf("pro", "research", "carbon") }) score += 2
        if (id == "openrouter" && tokens.any { it in setOf("deepseek", "claude", "nemotron") }) score += 2
        return score
    }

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
        val eligible = routes.filter { route ->
            isEligible(
                route = route,
                telemetry = telemetryFor(route.providerId, telemetryByProvider),
                options = options,
                requiresImages = requiresImages,
                selectionMode = selectionMode
            )
        }
        if (eligible.isEmpty()) return emptyList()

        val temperature = annealingTemperature.coerceAtLeast(0.15)
        val scored = eligible.map { route ->
            val telemetry = telemetryFor(route.providerId, telemetryByProvider)
            val cost = computeHamiltonianCost(route, telemetry, options, requiresImages)
            QuantumScoredRoute(route, cost, 0.0, "")
        }
        val minCost = scored.minOf { it.hamiltonianCost }
        val weights = scored.map { exp(-((it.hamiltonianCost - minCost).coerceAtLeast(0.0)) / temperature) }
        val weightSum = weights.sum().coerceAtLeast(1e-9)
        val weighted = scored.mapIndexed { index, item ->
            item.copy(
                quantumBoltzmannWeight = weights[index] / weightSum,
                rationale = "${selectionMode.name} candidate · E=${String.format(Locale.ROOT, "%.2f", item.hamiltonianCost)}"
            )
        }

        val stableCostOrder = compareBy<QuantumScoredRoute> { it.hamiltonianCost }
            .thenBy { it.route.providerId.lowercase(Locale.ROOT) }
            .thenBy { it.route.model.lowercase(Locale.ROOT) }

        val sorted = when (selectionMode) {
            RouteSelectionMode.SMART -> {
                val primary = eligible.firstOrNull { it.providerId == primaryProviderId }
                if (primary == null) {
                    // If the configured primary is unavailable, choose a deterministic
                    // lowest-cost eligible route rather than relying on input-list order.
                    weighted.sortedWith(stableCostOrder)
                } else {
                    val pinnedRank = pinnedFallbackOrder.map { it.trim().lowercase(Locale.ROOT) }
                        .filter { it.isNotBlank() && it != primary.providerId.lowercase(Locale.ROOT) }
                        .distinct().withIndex().associate { it.value to it.index }
                    val primaryScore = weighted.first { it.route == primary }
                    listOf(primaryScore) + weighted.filterNot { it.route == primary }.sortedWith(
                        compareBy<QuantumScoredRoute> { pinnedRank[it.route.providerId.lowercase(Locale.ROOT)] ?: Int.MAX_VALUE }
                            .thenBy { it.hamiltonianCost }
                            .thenBy { it.route.providerId.lowercase(Locale.ROOT) }
                            .thenBy { it.route.model.lowercase(Locale.ROOT) }
                    )
                }
            }
            RouteSelectionMode.FASTEST -> weighted.sortedWith(
                compareBy<QuantumScoredRoute> { telemetryFor(it.route.providerId, telemetryByProvider).recentLatencyMs }
                    .thenBy { it.hamiltonianCost }
                    .thenBy { it.route.providerId.lowercase(Locale.ROOT) }
                    .thenBy { it.route.model.lowercase(Locale.ROOT) }
            )
            RouteSelectionMode.REASONING -> weighted.sortedWith(
                compareByDescending<QuantumScoredRoute> { reasoningCapabilityScore(it.route) }
                    .thenBy { it.hamiltonianCost }
                    .thenBy { it.route.providerId.lowercase(Locale.ROOT) }
                    .thenBy { it.route.model.lowercase(Locale.ROOT) }
            )
            RouteSelectionMode.FREE_ONLY -> weighted.sortedWith(stableCostOrder)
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
            "${ProviderCatalog.byId(it.route.providerId).displayName} (${String.format(Locale.ROOT, "%.2f", it.hamiltonianCost)})"
        }
        return "Smart fallback order: $summary"
    }
}

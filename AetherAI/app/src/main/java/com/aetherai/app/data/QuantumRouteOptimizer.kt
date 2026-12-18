package com.aetherai.app.data

import java.util.Locale

enum class RouteSelectionMode { SMART, FREE_ONLY, FASTEST, REASONING }

data class RouteTelemetry(
    val recentLatencyMs: Long = 850L,
    val recentErrors: Int = 0,
    val recentSuccesses: Int = 0,
    val isLinkedAccount: Boolean = false,
    val hasApiKey: Boolean = false,
    val latencyMeasured: Boolean = false
)

data class ScoredProviderRoute(
    val route: ProviderRoute,
    val score: Double,
    val rationale: String
)

/** Deterministic, classical route eligibility and scoring. No quantum/annealing simulation is used. */
object ProviderRouteOptimizer {
    fun computeRouteScore(
        route: ProviderRoute,
        telemetry: RouteTelemetry = RouteTelemetry(),
        options: ChatOptions = ChatOptions(),
        requiresImages: Boolean = false
    ): Double {
        var score = 0.0
        score += if (route.isFreeTier) -0.4 else 0.35
        val spec = ProviderCatalog.byId(route.providerId)
        if (spec.requiresApiKey && !telemetry.hasApiKey && !telemetry.isLinkedAccount) score += 6.0
        if (telemetry.isLinkedAccount) score -= 0.55
        if (options.webSearch && route.providerId == "gemini") score -= 0.45
        val latencyTerm = (telemetry.recentLatencyMs.coerceIn(100L, 10_000L) / 1000.0) * 0.45
        val observations = telemetry.recentErrors.coerceAtLeast(0) + telemetry.recentSuccesses.coerceAtLeast(0)
        val reliabilityTerm = if (observations == 0) {
            0.0
        } else {
            val errorRate = telemetry.recentErrors.coerceAtLeast(0).toDouble() / observations.toDouble()
            (errorRate * 3.5) - ((1.0 - errorRate) * 0.5)
        }
        return score + latencyTerm + reliabilityTerm
    }

    private fun reasoningCapabilityScore(route: ProviderRoute): Int {
        val id = route.providerId.lowercase(Locale.ROOT)
        val model = route.model.lowercase(Locale.ROOT)
        val tokens = Regex("[a-z0-9]+").findAll(model).map { it.value }.toList()
        val hasGptOssModel = Regex("(^|[^a-z0-9])gpt-oss([^a-z0-9]|$)").containsMatchIn(model)
        var score = 0
        if (tokens.any { it in REASONING_MODEL_TOKENS } || hasGptOssModel) score += 3
        if (id in setOf("deepseek", "anthropic")) score += 2
        if (id == "gemini" && tokens.any { it in setOf("pro", "carbon", "research") }) score += 2
        if (id == "openrouter" && tokens.any { it in setOf("deepseek", "claude", "nemotron") }) score += 2
        return score
    }

    /**
     * Adds known-free model alternatives only for providers that already have an owner-configured
     * credential or linked account. This lets Free Only recover from a saved paid/unknown model
     * selection without inventing credentials, bypassing quotas, or enabling paid billing.
     */
    fun buildFreeTierAlternates(
        configuredRoutes: List<ProviderRoute>,
        credentialedProviderIds: Set<String>,
        openRouterFreeModelIds: List<String> = emptyList()
    ): List<ProviderRoute> {
        val existing = configuredRoutes.map { it.providerId to it.model }.toSet()
        val candidates = ProviderCatalog.builtIn.flatMap { spec ->
            when {
                spec.id == "openrouter" && spec.id in credentialedProviderIds ->
                    openRouterFreeModelIds.mapNotNull { modelId ->
                        val tags = OpenRouterEndpointCatalog.freeProviderTagsFor(modelId)
                        if (tags.isEmpty() || !ProviderCatalog.isModelFreeTier("openrouter", modelId)) {
                            null
                        } else {
                            ProviderRoute(
                                providerId = "openrouter",
                                model = modelId,
                                isFreeTier = true,
                                supportsWebSearch = true,
                                supportsTools = OpenRouterModelCatalog.supportsTools(modelId),
                                openRouterAllowedProviders = tags,
                                openRouterToolProviders = OpenRouterEndpointCatalog.freeProviderTagsFor(modelId, requireTools = true),
                                supportsImages = OpenRouterModelCatalog.supportsImages(modelId)
                            )
                        }
                    }
                spec.requiresApiKey && spec.id in credentialedProviderIds ->
                    spec.presetModels
                        .filter { ProviderCatalog.isModelFreeTier(spec.id, it.id) }
                        .map { preset ->
                            ProviderRoute(
                                providerId = spec.id,
                                model = preset.id,
                                isFreeTier = true,
                                supportsWebSearch = spec.supportsWebSearch,
                                supportsImages = ProviderCatalog.supportsImagesForModel(spec.id, preset.id)
                            )
                        }
                else -> emptyList()
            }
        }
        return candidates
            .filterNot { (it.providerId to it.model) in existing }
            .distinctBy { it.providerId to it.model }
    }

    /** Keeps a disabled automatic-fallback setting scoped to the selected provider. */
    fun applyFallbackPolicy(
        routes: List<ProviderRoute>,
        primaryProviderId: String,
        automaticFallback: Boolean
    ): List<ProviderRoute> = if (automaticFallback) {
        routes
    } else {
        routes.filter { it.providerId == primaryProviderId }
    }

    /**
     * Eligibility is applied before any mode-specific ranking. Missing credentials and unsupported
     * image requests are never promoted by FASTEST, REASONING, or SMART scoring.
     */
    fun optimizeRoutes(
        routes: List<ProviderRoute>,
        primaryProviderId: String,
        telemetryByProvider: Map<String, RouteTelemetry> = emptyMap(),
        options: ChatOptions = ChatOptions(),
        requiresImages: Boolean = false,
        pinnedFallbackOrder: List<String> = emptyList(),
        selectionMode: RouteSelectionMode = RouteSelectionMode.SMART
    ): List<ScoredProviderRoute> {
        if (routes.isEmpty()) return emptyList()
        val freeOnly = selectionMode == RouteSelectionMode.FREE_ONLY || options.freeOnlyMode || !options.allowPaidApi
        val eligible = routes.filter { route ->
            val spec = ProviderCatalog.byId(route.providerId)
            val telemetry = telemetryByProvider[route.providerId] ?: RouteTelemetry()
            val credentialReady = !spec.requiresApiKey || telemetry.hasApiKey || telemetry.isLinkedAccount
            val imageCapable = when (route.providerId.lowercase(Locale.ROOT)) {
                "openrouter" -> route.supportsImages ?: OpenRouterModelCatalog.supportsImages(route.model)
                "custom" -> route.supportsImages == true
                else -> ProviderCatalog.supportsImagesForModel(route.providerId, route.model)
            }
            val imageReady = !requiresImages || imageCapable
            val priceReady = !freeOnly || route.isFreeTier
            credentialReady && imageReady && priceReady
        }
        if (eligible.isEmpty()) return emptyList()

        val scored = eligible.map { route ->
            val telemetry = telemetryByProvider[route.providerId] ?: RouteTelemetry()
            ScoredProviderRoute(
                route = route,
                score = computeRouteScore(route, telemetry, options, requiresImages),
                rationale = ""
            )
        }
        val weighted = scored.map { item ->
            item.copy(
                rationale = "${selectionMode.name} eligible route · score=${String.format(Locale.US, "%.2f", item.score)}"
            )
        }

        val sorted = when (selectionMode) {
            RouteSelectionMode.SMART -> {
                val primary = eligible.firstOrNull { it.providerId == primaryProviderId }
                val pinnedRank = pinnedFallbackOrder.map { it.trim().lowercase(Locale.ROOT) }
                    .filter { it.isNotBlank() && it != primary?.providerId?.lowercase(Locale.ROOT) }
                    .distinct().withIndex().associate { it.value to it.index }
                val fallbacks = weighted.filterNot { it.route == primary }.sortedWith(
                    compareBy<ScoredProviderRoute> { pinnedRank[it.route.providerId.lowercase(Locale.ROOT)] ?: Int.MAX_VALUE }
                        .thenBy { if (it.route.providerId.equals("pollinations", ignoreCase = true)) 1 else 0 }
                        .thenBy { it.score }
                )
                if (primary == null) fallbacks
                else listOf(weighted.first { it.route == primary }) + fallbacks
            }
            RouteSelectionMode.FASTEST -> weighted.sortedWith(
                compareBy<ScoredProviderRoute> {
                    if ((telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).latencyMeasured) 0 else 1
                }.thenBy { (telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).recentLatencyMs }
                    .thenBy { it.score }
            )
            RouteSelectionMode.REASONING -> weighted.sortedWith(
                compareByDescending<ScoredProviderRoute> { reasoningCapabilityScore(it.route) }
                    .thenBy { it.score }
            )
            RouteSelectionMode.FREE_ONLY -> weighted.sortedBy { it.score }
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

    fun describePlan(scored: List<ScoredProviderRoute>): String {
        if (scored.isEmpty()) return "No eligible routes configured."
        val fallbacks = scored.drop(1).take(3)
        if (fallbacks.isEmpty()) return scored.first().rationale
        val summary = fallbacks.joinToString(" → ") {
            "${ProviderCatalog.byId(it.route.providerId).displayName} (${String.format(Locale.US, "%.2f", it.score)})"
        }
        return "Eligible fallback order: $summary"
    }

    private val REASONING_MODEL_TOKENS = setOf(
        "reason", "reasoning", "thinking", "pro", "opus", "sonnet",
        "deepseek", "gpt-oss", "qwen3", "r1", "o1", "o3", "o4",
        "nemotron", "research", "carbon"
    )
}

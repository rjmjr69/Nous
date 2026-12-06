from pathlib import Path
import sys

root = Path(sys.argv[1])

def read(rel):
    path = root / rel
    if not path.is_file():
        raise SystemExit(f"Build278 required source missing: {rel}")
    return path, path.read_text(encoding="utf-8")

def replace_once(text, old, new, label):
    if old in text:
        return text.replace(old, new, 1)
    if new in text:
        return text
    raise SystemExit(f"Build278 patch anchor missing: {label}")

def write(path, text):
    path.write_text(text, encoding="utf-8")

# Build278 is based on the verified Build276 application source archive.
gradle_path, gradle = read("app/build.gradle.kts")
if "versionCode = 276" in gradle and 'versionName = "1.10.230"' in gradle:
    gradle = gradle.replace("versionCode = 276", "versionCode = 278", 1)
    gradle = gradle.replace('versionName = "1.10.230"', 'versionName = "1.10.232"', 1)
elif "versionCode = 278" not in gradle or 'versionName = "1.10.232"' not in gradle:
    raise SystemExit("Build278 requires Build276 source (1.10.230 / 276).")
write(gradle_path, gradle)

# Provider-wide image flags are too broad: eligibility must be model-specific.
catalog_path, catalog = read("app/src/main/java/com/aetherai/app/data/ProviderCatalog.kt")
image_helper = '''    /** Conservative model-level image capability; unknown models fail closed. */
    fun supportsImagesForModel(providerId: String, modelId: String): Boolean {
        val provider = providerId.trim().lowercase(java.util.Locale.ROOT)
        val model = modelId.trim().lowercase(java.util.Locale.ROOT)
        if (model.isBlank()) return false
        return when (provider) {
            "gemini" -> model.startsWith("gemini-")
            "groq" -> model.contains("llama-4-scout") || model.contains("llama-4-maverick")
            "mistral" -> model.startsWith("pixtral") || model in setOf("mistral-small-latest", "ministral-3-14b-latest", "ministral-3-8b-latest", "ministral-3-3b-latest")
            "anthropic" -> model.startsWith("claude-3") || model.startsWith("claude-sonnet-5") || model.startsWith("claude-opus-5") || model.startsWith("claude-haiku-5")
            "openai" -> model.startsWith("gpt-4o") || model.startsWith("gpt-4.1") || model.startsWith("gpt-5") || model.startsWith("gpt-6")
            else -> false
        }
    }

'''
if "fun supportsImagesForModel(" not in catalog:
    catalog = replace_once(catalog, "    fun byId(id: String): ProviderSpec =", image_helper + "    fun byId(id: String): ProviderSpec =", "model-level image capability helper")
    write(catalog_path, catalog)

# Route optimizer: eligibility before ranking; deterministic, locale-safe ranking.
route_path, route = read("app/src/main/java/com/aetherai/app/data/QuantumRouteOptimizer.kt")
if "import java.util.Locale" not in route:
    route = replace_once(route, "import kotlin.math.exp", "import java.util.Locale\nimport kotlin.math.exp", "Locale import")
route = replace_once(route, "val recentSuccesses: Int = 1", "val recentSuccesses: Int = 0", "neutral telemetry default")
helper = '''    /** Hard gates are applied before any heuristic ranking. */
    private fun isRouteEligible(
        route: ProviderRoute,
        telemetry: RouteTelemetry,
        options: ChatOptions,
        requiresImages: Boolean,
        selectionMode: RouteSelectionMode
    ): Boolean {
        val provider = ProviderCatalog.byId(route.providerId)
        // A saved account label is not an API credential.
        if (provider.requiresApiKey && !telemetry.hasApiKey) return false
        if (requiresImages) {
            val supportsImages = if (route.providerId.equals("openrouter", ignoreCase = true)) {
                OpenRouterModelCatalog.allModels().firstOrNull { it.id == route.model }?.supportsImages == true
            } else {
                ProviderCatalog.supportsImagesForModel(route.providerId, route.model)
            }
            if (!supportsImages) return false
        }
        val freeOnly = selectionMode == RouteSelectionMode.FREE_ONLY || options.freeOnlyMode || !options.allowPaidApi
        if (freeOnly && !route.isFreeTier) return false
        return true
    }

'''
if "private fun isRouteEligible(" not in route:
    route = replace_once(route, "object QuantumRouteOptimizer {\n", "object QuantumRouteOptimizer {\n" + helper, "route eligibility helper")
old_reliability = '''        val totalCalls = (telemetry.recentErrors + telemetry.recentSuccesses).coerceAtLeast(1)
        val errorRate = telemetry.recentErrors.toDouble() / totalCalls.toDouble()
        val reliabilityTerm = (errorRate * 3.5) - ((1.0 - errorRate) * 0.5)
'''
new_reliability = '''        val totalCalls = telemetry.recentErrors.coerceAtLeast(0) + telemetry.recentSuccesses.coerceAtLeast(0)
        val reliabilityTerm = if (totalCalls == 0) {
            0.0 // No observations are unknown, not a synthetic successful history.
        } else {
            val errorRate = telemetry.recentErrors.coerceAtLeast(0).toDouble() / totalCalls.toDouble()
            (errorRate * 3.5) - ((1.0 - errorRate) * 0.5)
        }
'''
route = replace_once(route, old_reliability, new_reliability, "neutral reliability")
route = route.replace("        if (telemetry.isLinkedAccount) energy -= 0.55\n", "")
start = route.index("    private fun reasoningCapabilityScore(route: ProviderRoute): Int {")
end = route.index("\n    /**", start)
route = route[:start] + '''    private fun reasoningCapabilityScore(route: ProviderRoute): Int {
        val id = route.providerId.lowercase(Locale.ROOT)
        val tokens = route.model.lowercase(Locale.ROOT)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.isNotBlank() }
            .toSet()
        val hasGptOss = "gpt" in tokens && "oss" in tokens
        val reasoningTokens = setOf("reason", "reasoning", "thinking", "pro", "opus", "sonnet", "deepseek", "qwen3", "research")
        var score = if (tokens.any { it in reasoningTokens } || hasGptOss) 3 else 0
        if (id in setOf("deepseek", "anthropic")) score += 2
        if (id == "gemini" && tokens.any { it in setOf("pro", "carbon", "research") }) score += 2
        if (id == "openrouter" && tokens.any { it in setOf("deepseek", "claude", "nemotron") }) score += 2
        return score
    }
''' + route[end:]
old_eligible = '''        val eligible = when {
            selectionMode == RouteSelectionMode.FREE_ONLY || options.freeOnlyMode -> routes.filter { it.isFreeTier }
            else -> routes.filter { it.isFreeTier || options.allowPaidApi }
        }
'''
new_eligible = '''        val eligible = routes.filter { route ->
            isRouteEligible(
                route = route,
                telemetry = telemetryByProvider[route.providerId] ?: RouteTelemetry(),
                options = options,
                requiresImages = requiresImages,
                selectionMode = selectionMode
            )
        }
'''
route = replace_once(route, old_eligible, new_eligible, "hard eligibility before scoring")
old_smart = '''            RouteSelectionMode.SMART -> {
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
'''
new_smart = '''            RouteSelectionMode.SMART -> {
                val primary = eligible.firstOrNull { it.providerId == primaryProviderId }
                val stableCostOrder = compareBy<QuantumScoredRoute> { it.hamiltonianCost }
                    .thenBy { it.route.providerId.lowercase(Locale.ROOT) }
                    .thenBy { it.route.model.lowercase(Locale.ROOT) }
                if (primary == null) {
                    // The selected primary is ineligible: choose a deterministic lowest-cost route.
                    weighted.sortedWith(stableCostOrder)
                } else {
                    val pinnedRank = pinnedFallbackOrder.map { it.trim().lowercase(Locale.ROOT) }
                        .filter { it.isNotBlank() && it != primary.providerId.lowercase(Locale.ROOT) }
                        .distinct().withIndex().associate { it.value to it.index }
                    val primaryScore = weighted.first { it.route == primary }
                    listOf(primaryScore) + weighted.filterNot { it.route == primary }.sortedWith(
                        compareBy<QuantumScoredRoute> { pinnedRank[it.route.providerId.lowercase(Locale.ROOT)] ?: Int.MAX_VALUE }
                            .thenBy { if (it.route.providerId.equals("pollinations", ignoreCase = true)) 1 else 0 }
                            .thenBy { it.hamiltonianCost }
                            .thenByDescending { it.quantumBoltzmannWeight }
                    )
                }
            }
'''
route = replace_once(route, old_smart, new_smart, "deterministic SMART fallback")
route = route.replace('String.format("%.2f",', 'String.format(Locale.ROOT, "%.2f",')
old_sort = '''            RouteSelectionMode.FASTEST -> weighted.sortedWith(
                compareBy<QuantumScoredRoute> { if ((telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).latencyMeasured) 0 else 1 }
                    .thenBy { (telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).recentLatencyMs }
                    .thenBy { it.hamiltonianCost }
            )
            RouteSelectionMode.REASONING -> weighted.sortedWith(
                compareByDescending<QuantumScoredRoute> { reasoningCapabilityScore(it.route) }
                    .thenBy { it.hamiltonianCost }
            )
            RouteSelectionMode.FREE_ONLY -> weighted.sortedBy { it.hamiltonianCost }
'''
new_sort = '''            RouteSelectionMode.FASTEST -> weighted.sortedWith(
                compareBy<QuantumScoredRoute> { if ((telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).latencyMeasured) 0 else 1 }
                    .thenBy { (telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).recentLatencyMs }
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
            RouteSelectionMode.FREE_ONLY -> weighted.sortedWith(
                compareBy<QuantumScoredRoute> { it.hamiltonianCost }
                    .thenBy { it.route.providerId.lowercase(Locale.ROOT) }
                    .thenBy { it.route.model.lowercase(Locale.ROOT) }
            )
'''
route = replace_once(route, old_sort, new_sort, "stable specialized sorting")
write(route_path, route)

# Linked account tags are identity labels, not API authentication.
main_path, main = read("app/src/main/java/com/aetherai/app/MainActivity.kt")
main = replace_once(main, "recentSuccesses = providerLiveSuccesses[spec.id] ?: 1", "recentSuccesses = providerLiveSuccesses[spec.id] ?: 0", "neutral live telemetry")
main = replace_once(
    main,
    "(!spec.requiresApiKey || !providerKeys[spec.id].isNullOrBlank() || linkedAccounts.containsKey(spec.id))",
    "(!spec.requiresApiKey || !providerKeys[spec.id].isNullOrBlank())",
    "identity labels are not credentials"
)
main = main.replace("                        isLinkedAccount = linkedAccounts.containsKey(spec.id),\n", "")
write(main_path, main)

# Agent registry: review all writes, block unknown cost, revalidate dispatch and preserve cancellation.
registry_path, registry = read("app/src/main/java/com/aetherai/app/agent/AgentToolRegistry.kt")
if "import kotlinx.coroutines.CancellationException" not in registry:
    registry = replace_once(registry, "package com.aetherai.app.agent\n", "package com.aetherai.app.agent\n\nimport kotlinx.coroutines.CancellationException\n", "CancellationException import")
old_target = '''        if (risk == AgentActionRisk.EXTERNAL_WRITE || risk == AgentActionRisk.DESTRUCTIVE || risk == AgentActionRisk.FINANCIAL) {
            require(!targetArgument.isNullOrBlank()) { "Consequential tools must declare the target argument shown to the owner." }
        }
'''
new_target = '''        if (risk in setOf(AgentActionRisk.LOCAL_WRITE, AgentActionRisk.EXTERNAL_WRITE, AgentActionRisk.DESTRUCTIVE, AgentActionRisk.FINANCIAL)) {
            require(!targetArgument.isNullOrBlank()) { "Write and consequential tools must declare the exact target shown to the owner." }
        }
'''
registry = replace_once(registry, old_target, new_target, "local write target binding")
registry = replace_once(registry,
'''    val requiresApproval: Boolean
        get() = risk == AgentActionRisk.EXTERNAL_WRITE || risk == AgentActionRisk.DESTRUCTIVE || risk == AgentActionRisk.FINANCIAL
''',
'''    val requiresApproval: Boolean
        get() = risk != AgentActionRisk.READ_ONLY
''', "local write approval policy")
old_cost = '''        if (spec.cost in setOf(CapabilityCost.PAID, CapabilityCost.UNKNOWN) && !isPaidUseAuthorized(ownerSessionId)) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Paid or unpriced tool use requires explicit owner authorization.")
        }
'''
new_cost = '''        if (spec.cost == CapabilityCost.UNKNOWN) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Tool cost is unknown; unpriced tool execution is blocked.")
        }
        if (spec.cost == CapabilityCost.PAID && !isPaidUseAuthorized(ownerSessionId)) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Paid tool use requires explicit owner authorization.")
        }
'''
registry = replace_once(registry, old_cost, new_cost, "unknown cost fail-closed")
if "Handlers for writes or permissioned capabilities" not in registry:
    registry = replace_once(
        registry,
        "fun interface AgentToolHandler {\n",
        """/**
 * Handlers for writes or permissioned capabilities must re-check the underlying platform/account
 * permission immediately before the protected side effect; registry checks are an additional gate.
 */
fun interface AgentToolHandler {
""",
        "handler side-effect permission contract"
    )
old_dispatch = '''        if (!isOwnerSessionActive(ownerSessionId)) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The owner session ended before this tool could execute.")
        }
        return try {
            registration.handler.execute(arguments)
        } catch (error: Exception) {
            AgentToolResult(AgentToolResultStatus.FAILED, error.message ?: "Tool execution failed.")
        }
'''
new_dispatch = '''        // Revalidate the registration and owner boundary immediately before dispatch.
        // A handler must still enforce its platform/account permission at the actual side effect.
        val currentRegistration = synchronized(this) { registrations[name] }
        if (currentRegistration !== registration ||
            currentRegistration?.spec?.availability != AgentToolAvailability.AVAILABLE ||
            currentRegistration.handler == null
        ) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Tool availability or permission changed before execution.")
        }
        if (!isOwnerSessionActive(ownerSessionId) ||
            guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision != GuestDecision.NO_ACTIVE_SESSION
        ) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Owner authorization changed before tool execution.")
        }
        if (spec.cost == CapabilityCost.UNKNOWN ||
            (spec.cost == CapabilityCost.PAID && !isPaidUseAuthorized(ownerSessionId))
        ) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Tool cost authorization changed before execution.")
        }
        val dispatchCapability = AgentCapabilityPolicy.evaluate(spec.capabilityRequirements) { scope ->
            hasCapabilityGrant(ownerSessionId, scope)
        }
        if (dispatchCapability.decision != AgentCapabilityDecision.GRANTED) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Required owner capability was revoked before execution.")
        }
        return try {
            currentRegistration.handler.execute(arguments)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            AgentToolResult(AgentToolResultStatus.FAILED, "Tool execution failed.")
        }
'''
registry = replace_once(registry, old_dispatch, new_dispatch, "dispatch revalidation and sanitized errors")
write(registry_path, registry)

# Extend exact-action approvals to local writes.
approval_path, approval = read("app/src/main/java/com/aetherai/app/agent/AgentApprovalGrantManager.kt")
approval = replace_once(approval,
'''        require(request.risk in setOf(AgentActionRisk.EXTERNAL_WRITE, AgentActionRisk.DESTRUCTIVE, AgentActionRisk.FINANCIAL)) {
            "Approval grants are only issued for consequential actions."
        }
''',
'''        require(request.risk in setOf(AgentActionRisk.LOCAL_WRITE, AgentActionRisk.EXTERNAL_WRITE, AgentActionRisk.DESTRUCTIVE, AgentActionRisk.FINANCIAL)) {
            "Approval grants are only issued for write or consequential actions."
        }
''', "approval grant local write risk")
write(approval_path, approval)

policy_path, policy = read("app/src/main/java/com/aetherai/app/agent/AgentActionAuthorizationEnvelope.kt")
policy = replace_once(policy,
'''        if (envelope.risk in setOf(AgentActionRisk.EXTERNAL_WRITE, AgentActionRisk.DESTRUCTIVE, AgentActionRisk.FINANCIAL) || provenanceNeedsReview) {
''',
'''        if (envelope.risk in setOf(AgentActionRisk.LOCAL_WRITE, AgentActionRisk.EXTERNAL_WRITE, AgentActionRisk.DESTRUCTIVE, AgentActionRisk.FINANCIAL) || provenanceNeedsReview) {
''', "authorization policy local write review")
write(policy_path, policy)

# Route regression tests.
route_test_path, route_tests = read("app/src/test/java/com/aetherai/app/QuantumRouteOptimizerTest.kt")
for required_import in (
    "import com.aetherai.app.data.ModelBillingTier",
    "import com.aetherai.app.data.OpenRouterModelCatalog",
    "import com.aetherai.app.data.OpenRouterModelInfo",
):
    if required_import not in route_tests:
        route_tests = route_tests.replace(
            "import com.aetherai.app.data.RouteSelectionMode",
            required_import + "\nimport com.aetherai.app.data.RouteSelectionMode",
            1,
        )

# Existing Build276 route tests predate the hard credential gate. Model real API-key
# availability explicitly; do not weaken the production eligibility check.
for required_import in (
    "import com.aetherai.app.data.ModelBillingTier",
    "import com.aetherai.app.data.OpenRouterModelCatalog",
    "import com.aetherai.app.data.OpenRouterModelInfo",
    "import com.aetherai.app.data.RouteSelectionMode",
):
    if required_import not in route_tests:
        raise SystemExit(f"Build278 route tests missing required import: {required_import}")
if "\\nimport com.aetherai.app.data." in route_tests:
    raise SystemExit("Build278 route tests contain a literal escaped newline in the import block")

route_tests = replace_once(route_tests,
'''routes, "openai",
            options = ChatOptions(freeOnlyMode = true, allowPaidApi = true),''',
'''routes, "openai",
            telemetryByProvider = mapOf(
                "openai" to RouteTelemetry(hasApiKey = true),
                "gemini" to RouteTelemetry(hasApiKey = true)
            ),
            options = ChatOptions(freeOnlyMode = true, allowPaidApi = true),''',
"free-only credential fixture")
route_tests = replace_once(route_tests,
'''            primaryProviderId = "gemini",
            options = ChatOptions(freeOnlyMode = false, allowPaidApi = true),''',
'''            primaryProviderId = "gemini",
            telemetryByProvider = mapOf(
                "gemini" to RouteTelemetry(hasApiKey = true),
                "groq" to RouteTelemetry(hasApiKey = true),
                "openrouter" to RouteTelemetry(hasApiKey = true),
                "anthropic" to RouteTelemetry(hasApiKey = true)
            ),
            options = ChatOptions(freeOnlyMode = false, allowPaidApi = true),''',
"pinned fallback credential fixtures")
route_tests = replace_once(route_tests,
'''            mapOf(
                "pollinations" to RouteTelemetry(recentLatencyMs = 120, recentSuccesses = 9, hasApiKey = true),''',
'''            mapOf(
                "gemini" to RouteTelemetry(hasApiKey = true),
                "pollinations" to RouteTelemetry(recentLatencyMs = 120, recentSuccesses = 9, hasApiKey = true),''',
"smart fallback first snapshot credential")
route_tests = replace_once(route_tests,
'''            mapOf(
                "pollinations" to RouteTelemetry(recentLatencyMs = 2200, recentErrors = 4, hasApiKey = true),''',
'''            mapOf(
                "gemini" to RouteTelemetry(hasApiKey = true),
                "pollinations" to RouteTelemetry(recentLatencyMs = 2200, recentErrors = 4, hasApiKey = true),''',
"smart fallback second snapshot credential")
route_tests = replace_once(route_tests,
'''            routes, "gemini",
            options = ChatOptions(freeOnlyMode = true),
            selectionMode = RouteSelectionMode.REASONING''',
'''            routes, "gemini",
            telemetryByProvider = mapOf(
                "gemini" to RouteTelemetry(hasApiKey = true),
                "groq" to RouteTelemetry(hasApiKey = true),
                "cerebras" to RouteTelemetry(hasApiKey = true)
            ),
            options = ChatOptions(freeOnlyMode = true),
            selectionMode = RouteSelectionMode.REASONING''',
"reasoning route credential fixtures")
route_tests = replace_once(route_tests,
'''    fun penalizesNonVisionFallbackWhenImagePromptIsRequired() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
            ProviderRoute("cerebras", "gpt-oss-120b", isFreeTier = true),
            ProviderRoute("openrouter", "nvidia/nemotron-3.5-super-vl:free", isFreeTier = true)
        )
        val telemetry = mapOf(
            "gemini" to RouteTelemetry(hasApiKey = true, isLinkedAccount = true),
            "cerebras" to RouteTelemetry(hasApiKey = true, isLinkedAccount = true, recentLatencyMs = 250),
            "openrouter" to RouteTelemetry(hasApiKey = true, isLinkedAccount = true, recentLatencyMs = 900)
        )
        val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(
            routes = routes,
            primaryProviderId = "gemini",
            telemetryByProvider = telemetry,
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true),
            requiresImages = true
        )
        assertEquals("gemini", ordered[0].providerId)
        assertEquals("openrouter", ordered[1].providerId)
    }''',
'''    fun penalizesNonVisionFallbackWhenImagePromptIsRequired() {
        val modelId = "nvidia/nemotron-3.5-super-vl:free"
        OpenRouterModelCatalog.replace(
            listOf(OpenRouterModelInfo(modelId, "Nemotron Vision", ModelBillingTier.FREE, "0", "0", true)),
            updatedAt = System.currentTimeMillis()
        )
        try {
            val routes = listOf(
                ProviderRoute("gemini", "gemini-3.5-flash", isFreeTier = true),
                ProviderRoute("cerebras", "gpt-oss-120b", isFreeTier = true),
                ProviderRoute("openrouter", modelId, isFreeTier = true)
            )
            val telemetry = mapOf(
                "gemini" to RouteTelemetry(hasApiKey = true),
                "cerebras" to RouteTelemetry(hasApiKey = true, recentLatencyMs = 250),
                "openrouter" to RouteTelemetry(hasApiKey = true, recentLatencyMs = 900)
            )
            val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(
                routes = routes,
                primaryProviderId = "gemini",
                telemetryByProvider = telemetry,
                options = ChatOptions(freeOnlyMode = true, automaticFallback = true),
                requiresImages = true
            )
            assertEquals("gemini", ordered[0].providerId)
            assertEquals("openrouter", ordered[1].providerId)
        } finally {
            OpenRouterModelCatalog.replace(emptyList(), updatedAt = 0L)
        }
    }''',
"fresh OpenRouter vision catalog fixture")
route_additions = '''
    @Test
    fun fastestModeExcludesKeylessPrimaryBeforeRanking() {
        val routes = listOf(ProviderRoute("gemini", "gemini-3.5-flash", true), ProviderRoute("groq", "llama-3.1-8b-instant", true))
        val telemetry = mapOf("gemini" to RouteTelemetry(hasApiKey = false, recentLatencyMs = 100), "groq" to RouteTelemetry(hasApiKey = true, recentLatencyMs = 900))
        val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(routes, "gemini", telemetry, ChatOptions(freeOnlyMode = true), selectionMode = RouteSelectionMode.FASTEST)
        assertEquals(listOf("groq"), ordered.map { it.providerId })
    }

    @Test
    fun imageRequestsExcludeTextOnlyRoutesBeforeRanking() {
        val routes = listOf(ProviderRoute("pollinations", "openai", true), ProviderRoute("gemini", "gemini-3.5-flash", true))
        val telemetry = mapOf("pollinations" to RouteTelemetry(hasApiKey = true), "gemini" to RouteTelemetry(hasApiKey = true))
        val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(routes, "pollinations", telemetry, ChatOptions(freeOnlyMode = true), requiresImages = true, selectionMode = RouteSelectionMode.FASTEST)
        assertEquals(listOf("gemini"), ordered.map { it.providerId })
    }

    @Test
    fun providerWideVisionDoesNotAdmitTextOnlyModel() {
        val routes = listOf(
            ProviderRoute("groq", "deepseek-r1-distill-llama-70b", true),
            ProviderRoute("gemini", "gemini-3.5-flash", true)
        )
        val telemetry = mapOf("groq" to RouteTelemetry(hasApiKey = true), "gemini" to RouteTelemetry(hasApiKey = true))
        val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(
            routes, "groq", telemetry, ChatOptions(freeOnlyMode = true),
            requiresImages = true, selectionMode = RouteSelectionMode.FASTEST
        )
        assertEquals(listOf("gemini"), ordered.map { it.providerId })
    }

    @Test
    fun smartFallbackIsDeterministicWhenPrimaryIsIneligible() {
        val routes = listOf(ProviderRoute("gemini", "gemini-3.5-flash", true), ProviderRoute("cerebras", "llama3.1-8b", true), ProviderRoute("groq", "llama-3.1-8b-instant", true))
        val telemetry = mapOf("gemini" to RouteTelemetry(hasApiKey = false), "cerebras" to RouteTelemetry(hasApiKey = true, recentLatencyMs = 500), "groq" to RouteTelemetry(hasApiKey = true, recentLatencyMs = 250))
        val options = ChatOptions(freeOnlyMode = true, allowPaidApi = false)
        val first = QuantumRouteOptimizer.buildOptimizedRouteList(routes, "gemini", telemetry, options)
        val reversed = QuantumRouteOptimizer.buildOptimizedRouteList(routes.reversed(), "gemini", telemetry, options)
        assertEquals(first.map { it.providerId }, reversed.map { it.providerId })
        assertTrue(first.first().providerId != "gemini")
    }

    @Test
    fun missingTelemetryDoesNotReceiveSyntheticReliabilityBonus() {
        val route = ProviderRoute("groq", "llama-3.1-8b-instant", true)
        val unknown = QuantumRouteOptimizer.computeHamiltonianCost(route, RouteTelemetry(recentErrors = 0, recentSuccesses = 0))
        val observed = QuantumRouteOptimizer.computeHamiltonianCost(route, RouteTelemetry(recentErrors = 0, recentSuccesses = 4))
        assertTrue(unknown > observed)
    }

    @Test
    fun reasoningTokenMatchingDoesNotTreatPromptAsPro() {
        val routes = listOf(ProviderRoute("groq", "prompt-engine-7b", true), ProviderRoute("cerebras", "reasoning-llama-8b", true))
        val telemetry = mapOf("groq" to RouteTelemetry(hasApiKey = true), "cerebras" to RouteTelemetry(hasApiKey = true))
        val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(routes, "groq", telemetry, ChatOptions(freeOnlyMode = true), selectionMode = RouteSelectionMode.REASONING)
        assertEquals("cerebras", ordered.first().providerId)
    }

    @Test
    fun routeRationaleUsesLocaleIndependentDecimalSeparator() {
        val previous = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(java.util.Locale.GERMANY)
            val routes = listOf(ProviderRoute("groq", "llama-3.1-8b-instant", true))
            val result = QuantumRouteOptimizer.optimizeRoutes(routes, "groq", mapOf("groq" to RouteTelemetry(hasApiKey = true)), ChatOptions(freeOnlyMode = true)).single()
            assertTrue(result.rationale.contains("E=") && result.rationale.contains("."))
        } finally {
            java.util.Locale.setDefault(previous)
        }
    }

    @Test
    fun linkedAccountLabelDoesNotSatisfyApiKeyRequirement() {
        val routes = listOf(ProviderRoute("gemini", "gemini-3.5-flash", true))
        val telemetry = mapOf("gemini" to RouteTelemetry(hasApiKey = false, isLinkedAccount = true))
        val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(routes, "gemini", telemetry, ChatOptions(freeOnlyMode = true), selectionMode = RouteSelectionMode.FASTEST)
        assertTrue(ordered.isEmpty())
    }
'''
if "providerWideVisionDoesNotAdmitTextOnlyModel" not in route_tests:
    route_tests = route_tests.rsplit("}", 1)[0] + route_additions + "}\n"
write(route_test_path, route_tests)

# Agent registry regression tests.
registry_test_path, registry_tests = read("app/src/test/java/com/aetherai/app/agent/AgentToolRegistryTest.kt")
registry_additions = '''
    @Test
    fun localWriteRequiresExactOwnerApproval() = runBlocking {
        var now = 40_000L
        val approval = AgentApprovalGrantManager({ it == "owner-1" }) { now }
        val registry = AgentToolRegistry(GuestSessionManager(), approval,
            envelopeFactory = AgentActionAuthorizationEnvelopeFactory(clock = { now }),
            authorizationPolicy = AgentActionAuthorizationPolicy { now }) { it == "owner-1" }
        registry.register(AgentToolSpec("workspace.save", "Save a workspace file.",
            mapOf("path" to AgentArgumentType.STRING), setOf("path"), AgentActionRisk.LOCAL_WRITE,
            AgentToolAvailability.AVAILABLE, targetArgument = "path", cost = CapabilityCost.FREE),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Saved.") })
        val args = mapOf("path" to "research/notes.md")
        assertEquals(AgentToolResultStatus.NEEDS_APPROVAL, registry.execute("workspace.save", args, "owner-1").status)
        val request = registry.createApprovalRequest("workspace.save", args, "task-local", "step-local", "owner-1", "Save notes")!!
        val grant = approval.issueAfterOwnerConfirmation(request, "owner-1")
        assertEquals(AgentToolResultStatus.SUCCEEDED, registry.execute("workspace.save", args, "owner-1", "task-local", "step-local", grant).status)
    }

    @Test
    fun unknownCostIsBlockedEvenWhenPaidUseWasAuthorized() = runBlocking {
        var executed = false
        val registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ it == "owner-1" }),
            isPaidUseAuthorized = { true }, isOwnerSessionActive = { it == "owner-1" })
        registry.register(AgentToolSpec("tool.unpriced", "Unpriced tool.",
            mapOf("query" to AgentArgumentType.STRING), setOf("query"),
            availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.UNKNOWN),
            AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "done") })
        val result = registry.execute("tool.unpriced", mapOf("query" to "x"), "owner-1")
        assertEquals(AgentToolResultStatus.UNAVAILABLE, result.status)
        assertFalse(executed)
    }

    @Test
    fun cancellationIsRethrownAndInternalFailureTextIsSanitized() = runBlocking {
        val registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ true })) { true }
        registry.register(AgentToolSpec("tool.cancel", "Cancellation test.", availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE),
            AgentToolHandler { throw kotlinx.coroutines.CancellationException("private cancellation detail") })
        var cancelled = false
        try { registry.execute("tool.cancel", emptyMap(), "owner-1") }
        catch (_: kotlinx.coroutines.CancellationException) { cancelled = true }
        assertTrue(cancelled)
        registry.register(AgentToolSpec("tool.failure", "Sanitization test.", availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE),
            AgentToolHandler { throw IllegalStateException("private path /secret and token") })
        val failed = registry.execute("tool.failure", emptyMap(), "owner-1")
        assertEquals(AgentToolResultStatus.FAILED, failed.status)
        assertEquals("Tool execution failed.", failed.message)
    }

    @Test
    fun availabilityRevocationDuringAuthorizationPreventsDispatch() = runBlocking {
        lateinit var registry: AgentToolRegistry
        var revoked = false
        var executed = false
        registry = AgentToolRegistry(GuestSessionManager(), AgentApprovalGrantManager({ true }),
            isPaidUseAuthorized = {
                if (!revoked) { revoked = true; registry.updateAvailability("tool.paid-read", AgentToolAvailability.NEEDS_PERMISSION) }
                true
            }, isOwnerSessionActive = { true })
        registry.register(AgentToolSpec("tool.paid-read", "Paid read tool.",
            mapOf("query" to AgentArgumentType.STRING), setOf("query"),
            availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.PAID),
            AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "done") })
        val result = registry.execute("tool.paid-read", mapOf("query" to "x"), "owner-1")
        assertEquals(AgentToolResultStatus.UNAVAILABLE, result.status)
        assertFalse(executed)
    }
'''
if "localWriteRequiresExactOwnerApproval" not in registry_tests:
    registry_tests = registry_tests.rsplit("}", 1)[0] + registry_additions + "}\n"
registry_tests = replace_once(registry_tests, 'registry.execute("workspace.save", args, "owner-1", "task-local", "step-local", grant).status', 'registry.execute("workspace.save", args, "owner-1", "task-local", "step-local", grant, intent = "Save notes").status', "approval test reuses exact approved intent")
write(registry_test_path, registry_tests)

print("Build278 source patch applied: credential and modality gates, neutral telemetry, deterministic fallback, exact model tokens, locale safety, identity-label separation, LOCAL_WRITE approval, UNKNOWN-cost denial, cancellation, sanitization and dispatch revalidation.")

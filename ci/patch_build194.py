from pathlib import Path
import sys

root = Path(sys.argv[1])
optimizer = root / "app/src/main/java/com/aetherai/app/data/QuantumRouteOptimizer.kt"
source = optimizer.read_text()
anchor = """    /**
     * Smart preserves the user's primary route."""
helper = """    /** Stable tie-break for unpinned Smart fallbacks. OpenRouter is preferred over
     * Pollinations by default; explicit pinnedFallbackOrder still takes precedence.
     */
    private fun defaultSmartFallbackRank(providerId: String): Int = when (providerId.lowercase()) {
        "openrouter" -> 0
        "pollinations" -> 1
        else -> 2
    }

"""
if "defaultSmartFallbackRank" not in source:
    if anchor not in source:
        raise SystemExit("Build194: optimizer insertion point missing; refusing unsafe edit")
    source = source.replace(anchor, helper + anchor, 1)

start = source.index("RouteSelectionMode.SMART -> {")
end = source.index("RouteSelectionMode.FASTEST ->", start)
block = source[start:end]
old = ".thenBy { it.hamiltonianCost }"
if "defaultSmartFallbackRank" not in block:
    if old not in block:
        raise SystemExit("Build194: SMART comparator missing; refusing unsafe edit")
    block = block.replace(old, ".thenBy { defaultSmartFallbackRank(it.route.providerId) }\\n                        .thenBy { it.hamiltonianCost }", 1)
    source = source[:start] + block + source[end:]
optimizer.write_text(source)

test_file = root / "app/src/test/java/com/aetherai/app/QuantumRouteOptimizerTest.kt"
tests = test_file.read_text()
test = '''
    @Test
    fun smartModeKeepsOpenRouterAheadOfPollinationsAcrossChangingTelemetry() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.8-flash", isFreeTier = true),
            ProviderRoute("pollinations", "openai", isFreeTier = true),
            ProviderRoute("openrouter", "openrouter/free", isFreeTier = true)
        )
        val telemetrySnapshots = listOf(
            mapOf("pollinations" to RouteTelemetry(recentLatencyMs = 120, recentSuccesses = 9, hasApiKey = true),
                 "openrouter" to RouteTelemetry(recentLatencyMs = 1800, recentErrors = 3, hasApiKey = true)),
            mapOf("pollinations" to RouteTelemetry(recentLatencyMs = 2200, recentErrors = 4, hasApiKey = true),
                 "openrouter" to RouteTelemetry(recentLatencyMs = 300, recentSuccesses = 8, hasApiKey = true))
        )
        telemetrySnapshots.forEach { telemetry ->
            val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(
                routes = routes,
                primaryProviderId = "gemini",
                telemetryByProvider = telemetry,
                options = ChatOptions(freeOnlyMode = true),
                pinnedFallbackOrder = emptyList(),
                selectionMode = RouteSelectionMode.SMART
            )
            assertEquals(listOf("gemini", "openrouter", "pollinations"), ordered.map { it.providerId })
        }
    }
'''
if "smartModeKeepsOpenRouterAheadOfPollinationsAcrossChangingTelemetry" not in tests:
    test_file.write_text(tests.rstrip() + "\\n" + test + "\\n")

print("Build194 stable Smart fallback ordering and regression test applied.")

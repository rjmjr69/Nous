from pathlib import Path
import sys

root = Path(sys.argv[1])
optimizer = root / "app/src/main/java/com/aetherai/app/data/QuantumRouteOptimizer.kt"
source = optimizer.read_text()
old = """.thenBy { it.hamiltonianCost }"""
new = """.thenBy { if (it.route.providerId.equals("pollinations", ignoreCase = true)) 1 else 0 }
                        .thenBy { it.hamiltonianCost }"""
if 'it.route.providerId.equals("pollinations"' not in source:
    if old not in source:
        raise SystemExit("Build194: Smart comparator anchor missing; refusing unsafe edit")
    source = source.replace(old, new, 1)
optimizer.write_text(source)

test_file = root / "app/src/test/java/com/aetherai/app/QuantumRouteOptimizerTest.kt"
tests = test_file.read_text()
test = """
    @Test
    fun smartFallbackKeepsPollinationsBehindOpenRouterAcrossTelemetryChanges() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.8-flash", isFreeTier = true),
            ProviderRoute("pollinations", "openai", isFreeTier = true),
            ProviderRoute("openrouter", "openrouter/free", isFreeTier = true)
        )
        val telemetrySnapshots = listOf(
            mapOf(
                "pollinations" to RouteTelemetry(recentLatencyMs = 120, recentSuccesses = 9, hasApiKey = true),
                "openrouter" to RouteTelemetry(recentLatencyMs = 1800, recentErrors = 3, hasApiKey = true)
            ),
            mapOf(
                "pollinations" to RouteTelemetry(recentLatencyMs = 2200, recentErrors = 4, hasApiKey = true),
                "openrouter" to RouteTelemetry(recentLatencyMs = 300, recentSuccesses = 8, hasApiKey = true)
            )
        )
        telemetrySnapshots.forEach { telemetry ->
            val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(
                routes = routes,
                primaryProviderId = "gemini",
                telemetryByProvider = telemetry,
                options = ChatOptions(freeOnlyMode = true, automaticFallback = true),
                selectionMode = com.aetherai.app.data.RouteSelectionMode.SMART
            )
            assertEquals("gemini", ordered[0].providerId)
            assertTrue(
                ordered.indexOfFirst { it.providerId == "openrouter" } <
                    ordered.indexOfFirst { it.providerId == "pollinations" }
            )
        }
    }
"""
if "smartFallbackKeepsPollinationsBehindOpenRouterAcrossTelemetryChanges" not in tests:
    close = tests.rfind("\n}")
    if close < 0:
        raise SystemExit("Build194: test class closing brace not found")
    tests = tests[:close] + test + tests[close:]
    test_file.write_text(tests)

print("Build194 stable Smart fallback ordering and regression test applied.")

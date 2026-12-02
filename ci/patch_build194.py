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
    private fun defaultSmartFallbackRank(providerId: String): Int =
        if (providerId.equals("pollinations", ignoreCase = true)) 1 else 0test = '''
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
                options = ChatOptions(freeOnlyMode = true, automaticFallback = true)
            )
            assertEquals("gemini", ordered[0].providerId)
            assertTrue(ordered.indexOfFirst { it.providerId == "openrouter" } <
                ordered.indexOfFirst { it.providerId == "pollinations" })
        }
    }
'''om pathlib import Path
import sys

root = Path(sys.argv[1])
optimizer = root / "app/src/main/java/com/aetherai/app/data/QuantumRouteOptimizer.kt"
source = optimizer.read_text()
anchor = """    /**
     * Smart preserves the user's primary route."""
helper = """    /** Stable tie-break for unpinned Smart fallbacks. OpenRouter is preferred over
     * Pollinations by default; explicit pinnedFallbackOrder still takes precedence.
     */
    private fun defaultSmartFallbackRank(providerId: String): Int =
        if (providerId.equals("pollinations", ignoreCase = true)) 1 else 0if "smartFallbackKeepsPollinationsBehindOpenRouterAcrossTelemetryChanges" not in tests:
    close = tests.rfind("\\n}")
    if close < 0:
        raise SystemExit("Build194: test class closing brace not found")
    tests = tests[:close] + "\\n" + test[test.indexOf("\\n")+1:test.rfind("\\n'''")] + tests[close:]
    test_file.write_text(tests)



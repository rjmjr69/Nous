#!/usr/bin/env python3
"""Apply NOUS Build183 routing corrections and agent-tool foundation."""
from pathlib import Path
import re
import shutil
import sys

repo_root = Path(__file__).resolve().parents[1]
root = Path(sys.argv[1])
base = root / "app/src/main/java/com/aetherai/app"
test_base = root / "app/src/test/java/com/aetherai/app"

def replace_once(text, old, new, label):
    count = text.count(old)
    if count != 1:
        if new in text:
            return text
        raise SystemExit(f"Build183 patch anchor '{label}' expected once; found {count}.")
    return text.replace(old, new, 1)

# Replace the optimizer with the reviewed mode-aware implementation.
shutil.copyfile(repo_root / "ci/QuantumRouteOptimizer.kt", base / "data/QuantumRouteOptimizer.kt")

# Install the app-owned capability registry and its tests.
agent_dir = base / "agent"
agent_dir.mkdir(parents=True, exist_ok=True)
shutil.copyfile(repo_root / "ci/AgentToolRegistry.kt", agent_dir / "AgentToolRegistry.kt")
agent_test_dir = test_base / "agent"
agent_test_dir.mkdir(parents=True, exist_ok=True)
shutil.copyfile(repo_root / "ci/AgentToolRegistryTest.kt", agent_test_dir / "AgentToolRegistryTest.kt")

# Free Only is a hard gate even when a paid fallback authorization exists.
router_path = base / "data/OpenAiCompatibleProvider.kt"
router = router_path.read_text(encoding="utf-8")
router = replace_once(
    router,
    "val eligible = routes.filter { route -> route.isFreeTier || options.allowPaidApi }",
    "val eligible = routes.filter { route -> route.isFreeTier || (!options.freeOnlyMode && options.allowPaidApi) }",
    "Free Only paid-route hard gate"
)
router_path.write_text(router, encoding="utf-8")

# Connect the visible routing mode to the actual route order used by streaming.
main_path = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
main = main_path.read_text(encoding="utf-8")
main = replace_once(
    main,
    "import com.aetherai.app.data.RouteTelemetry\n",
    "import com.aetherai.app.data.RouteTelemetry\nimport com.aetherai.app.data.RouteSelectionMode\n",
    "routing mode import"
)
old_telemetry = '''                val modeTelemetry = when (effectiveRoutingMode) {
                    "speed" -> telemetryMap.mapValues { (pid, tel) ->
                        val speedBonus = if (pid in setOf("groq", "cerebras", "openrouter")) 250L else 600L
                        tel.copy(recentLatencyMs = (tel.recentLatencyMs - speedBonus).coerceAtLeast(150L))
                    }
                    else -> telemetryMap
                }
'''
new_telemetry = '''                val modeTelemetry = telemetryMap
                val routeSelectionMode = when (effectiveRoutingMode) {
                    "free_only" -> RouteSelectionMode.FREE_ONLY
                    "speed" -> RouteSelectionMode.FASTEST
                    "reasoning" -> RouteSelectionMode.REASONING
                    else -> RouteSelectionMode.SMART
                }
'''
main = replace_once(main, old_telemetry, new_telemetry, "routing mode strategy")
main = replace_once(
    main,
    "val modeRoutes = if (automaticFallback) {",
    "val modeRoutes = if (modeOptions.automaticFallback) {",
    "mode route fallback activation"
)
old_call = '''                        requiresImages = hasImagesInPrompt,
                        pinnedFallbackOrder = fallbackOrder
                    )
                } else {
                    optimizedRoutes
                }
'''
new_call = '''                        requiresImages = hasImagesInPrompt,
                        pinnedFallbackOrder = fallbackOrder,
                        selectionMode = routeSelectionMode
                    )
                } else {
                    optimizedRoutes
                }
'''
main = replace_once(main, old_call, new_call, "mode-aware route ordering")
old_catch = '''            } catch (e: Exception) {
                error = e.message ?: "Something went wrong."
'''
new_catch = '''            } catch (e: Exception) {
                (e as? com.aetherai.app.data.ProviderException)?.let { providerFailure ->
                    providerLiveErrors[providerFailure.providerId] = (providerLiveErrors[providerFailure.providerId] ?: 0) + 1
                }
                error = e.message ?: "Something went wrong."
'''
main = replace_once(main, old_catch, new_catch, "provider failure telemetry")
main_path.write_text(main, encoding="utf-8")

# Add deterministic route-selection regression tests.
optimizer_test_path = test_base / "QuantumRouteOptimizerTest.kt"
tests = optimizer_test_path.read_text(encoding="utf-8")
if "fastestModePromotesLowestMeasuredLatencyInsteadOfKeepingSelectedPrimary" not in tests:
    tests = replace_once(
        tests,
        "import com.aetherai.app.data.RouteTelemetry\n",
        "import com.aetherai.app.data.RouteTelemetry\nimport com.aetherai.app.data.RouteSelectionMode\n",
        "route mode test import"
    )
    tests = replace_once(
        tests,
        '''            primaryProviderId = "gemini",
            pinnedFallbackOrder = listOf("openrouter", "groq")
''',
        '''            primaryProviderId = "gemini",
            options = ChatOptions(freeOnlyMode = false, allowPaidApi = true),
            pinnedFallbackOrder = listOf("openrouter", "groq")
''',
        "explicit paid authorization in pinned-order test"
    )
    additions = '''
    @Test
    fun fastestModePromotesLowestMeasuredLatencyInsteadOfKeepingSelectedPrimary() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.8-flash", isFreeTier = true),
            ProviderRoute("groq", "llama-3.1-8b-instant", isFreeTier = true),
            ProviderRoute("cerebras", "llama3.1-8b", isFreeTier = true)
        )
        val telemetry = mapOf(
            "gemini" to RouteTelemetry(recentLatencyMs = 900, hasApiKey = true),
            "groq" to RouteTelemetry(recentLatencyMs = 180, hasApiKey = true),
            "cerebras" to RouteTelemetry(recentLatencyMs = 260, hasApiKey = true)
        )
        val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(
            routes, "gemini", telemetry,
            ChatOptions(freeOnlyMode = true),
            selectionMode = RouteSelectionMode.FASTEST
        )
        assertEquals("groq", ordered.first().providerId)
    }

    @Test
    fun reasoningModePromotesReasoningCapableFreeModel() {
        val routes = listOf(
            ProviderRoute("gemini", "gemini-3.8-flash", isFreeTier = true),
            ProviderRoute("groq", "openai/gpt-oss-120b", isFreeTier = true),
            ProviderRoute("cerebras", "llama3.1-8b", isFreeTier = true)
        )
        val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(
            routes, "gemini",
            options = ChatOptions(freeOnlyMode = true),
            selectionMode = RouteSelectionMode.REASONING
        )
        assertEquals("groq", ordered.first().providerId)
    }

    @Test
    fun freeOnlyModeExcludesPaidEvenWhenPaidAuthorizationIsPresent() {
        val routes = listOf(
            ProviderRoute("openai", "gpt-6.1-sol", isFreeTier = false),
            ProviderRoute("gemini", "gemini-3.8-flash", isFreeTier = true)
        )
        val ordered = QuantumRouteOptimizer.buildOptimizedRouteList(
            routes, "openai",
            options = ChatOptions(freeOnlyMode = true, allowPaidApi = true),
            selectionMode = RouteSelectionMode.FREE_ONLY
        )
        assertEquals(listOf("gemini"), ordered.map { it.providerId })
    }

'''
    tests = replace_once(tests, "    @org.junit.Test\n    fun pinnedFallbackOrderOverridesHeuristicScore()", additions + "    @org.junit.Test\n    fun pinnedFallbackOrderOverridesHeuristicScore()", "route mode test insertion")
    optimizer_test_path.write_text(tests, encoding="utf-8")

# Add router-level proof that Free Only overrides paid authorization.
router_test_path = test_base / "RouterAndExportTest.kt"
router_tests = router_test_path.read_text(encoding="utf-8")
if "freeOnlyModeBlocksPaidRouteEvenWhenPaidAuthorizationWasPreviouslyGranted" not in router_tests:
    marker = "    @Test\n    fun paidRoutesStayBlockedWhenFreeOnlyToggleIsOffWithoutExplicitAuthorization()"
    addition = '''    @Test
    fun freeOnlyModeBlocksPaidRouteEvenWhenPaidAuthorizationWasPreviouslyGranted() = runBlocking {
        var paidProviderCalled = false
        val openai = FakeProvider("openai", "OpenAI", supportsImages = true) {
            paidProviderCalled = true
            "Must not execute"
        }
        val router = QuotaAwareRouter(mapOf("openai" to openai), mapOf("openai" to "test-key"))
        var blocked = false
        try {
            router.execute(
                listOf(ProviderRoute("openai", "gpt-6-luna", isFreeTier = false)),
                listOf(ChatMessage(text = "Hello", fromUser = true)),
                ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = true)
            )
        } catch (_: IllegalStateException) { blocked = true }
        assertTrue(blocked)
        assertFalse(paidProviderCalled)
    }

'''
    router_tests = replace_once(router_tests, marker, addition + marker, "router free-only approval regression")
    router_test_path.write_text(router_tests, encoding="utf-8")

# Set Build183 metadata after the Build182 compatibility patch has run.
gradle_path = root / "app/build.gradle.kts"
gradle = gradle_path.read_text(encoding="utf-8")
gradle, code_count = re.subn(r"versionCode\\s*=\\s*\\d+", "versionCode = 183", gradle, count=1)
gradle, name_count = re.subn(r'versionName\\s*=\\s*"[^"]+"', 'versionName = "1.10.137"', gradle, count=1)
if code_count != 1 or name_count != 1:
    raise SystemExit("Could not safely set Build183 version metadata.")
gradle_path.write_text(gradle, encoding="utf-8")

(root / "BUILD183_CHANGELOG.md").write_text("""# NOUS Build 183 — Routing Corrections & Agent Foundation

- Fastest mode now promotes the lowest measured-latency eligible provider to first position.
- Reasoning mode promotes reasoning-capable model routes to first position.
- Free Only ranks only free routes and blocks paid routes even when a separate paid authorization is enabled.
- Smart mode preserves the user's selected primary provider and ranks fallbacks.
- Live streaming now uses the selected mode's actual route order.
- Provider failures increment live error telemetry; successful latency and success counters remain active.
- Adds an app-owned tool registry with typed argument validation, capability availability states, risk levels, approval gating, and trusted handler dispatch.
- Adds regression tests for route selection, paid-route policy, argument validation, unavailable connections, and approval enforcement.
- Version 1.10.137 (versionCode 183).

Gmail is not claimed as connected or implemented by this foundation build. It remains the first major connector milestone after the tool framework.
""", encoding="utf-8")

print("Applied NOUS Build183 routing corrections and agent tool foundation.")

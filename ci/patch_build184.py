#!/usr/bin/env python3
"""Apply Build184 runtime routing diagnostics."""
from pathlib import Path
import re, sys
root=Path(sys.argv[1]); app=root/'app/src/main/java/com/aetherai/app'; data=app/'data'
def replace(path, old, new, label):
    s=path.read_text()
    if s.count(old)!=1:
        if new in s: return
        raise SystemExit(f"{label}: expected one anchor, found {s.count(old)}")
    path.write_text(s.replace(old,new,1))

p=data/'AiProvider.kt'
replace(p,'    val allowPaidApi: Boolean = false\n)','    val allowPaidApi: Boolean = false,\n    val routingModeLabel: String = "Smart",\n    val plannedRouteOrder: String = "",\n    val eligibleRouteCount: Int = 0\n)','ChatOptions diagnostics')
replace(p,'    val accumulatedText: String,\n    val isDone: Boolean = false\n)','    val accumulatedText: String,\n    val isDone: Boolean = false,\n    val routingModeLabel: String = "Smart",\n    val plannedRouteOrder: String = "",\n    val eligibleRouteCount: Int = 0\n)','StreamRouteEvent diagnostics')

p=data/'OpenAiCompatibleProvider.kt'
replace(p,'                            accumulatedText = partial,\n                            isDone = false\n','                            accumulatedText = partial,\n                            isDone = false,\n                            routingModeLabel = options.routingModeLabel,\n                            plannedRouteOrder = options.plannedRouteOrder,\n                            eligibleRouteCount = eligibleRoutes.size\n','stream partial diagnostics')
replace(p,'                            accumulatedText = latestText,\n                            isDone = true\n','                            accumulatedText = latestText,\n                            isDone = true,\n                            routingModeLabel = options.routingModeLabel,\n                            plannedRouteOrder = options.plannedRouteOrder,\n                            eligibleRouteCount = eligibleRoutes.size\n','stream final diagnostics')

p=data/'ChatMessage.kt'
replace(p,'    val didFailOver: Boolean = false\n)','    val didFailOver: Boolean = false,\n    val routingModeLabel: String = "",\n    val plannedRouteOrder: String = "",\n    val eligibleRouteCount: Int = 0\n)','ChatMessage diagnostics')

p=app/'MainActivity.kt'
replace(p,'                val router = QuotaAwareRouter(\n','''                val diagnosticModeLabel = when (effectiveRoutingMode) {
                    "free_only" -> "Free Only"
                    "speed" -> "Fastest"
                    "reasoning" -> "Reasoning"
                    else -> "Smart"
                }
                val diagnosticRouteOrder = modeRoutes.joinToString(" → ") { "${it.providerId}:${it.model}" }
                val executionOptions = modeOptions.copy(
                    routingModeLabel = diagnosticModeLabel,
                    plannedRouteOrder = diagnosticRouteOrder,
                    eligibleRouteCount = modeRoutes.size
                )
                val router = QuotaAwareRouter(
''','build execution diagnostics')
replace(p,'router.streamExecute(modeRoutes, effectiveHistory, modeOptions).collect { event ->','router.streamExecute(modeRoutes, effectiveHistory, executionOptions).collect { event ->','pass execution diagnostics')
replace(p,'                        didFailOver = event.didFailOver\n                    )','                        didFailOver = event.didFailOver,\n                        routingModeLabel = event.routingModeLabel,\n                        plannedRouteOrder = event.plannedRouteOrder,\n                        eligibleRouteCount = event.eligibleRouteCount\n                    )','store response diagnostics')
replace(p,'                .put("didFailOver", message.didFailOver)\n','                .put("didFailOver", message.didFailOver)\n                .put("routingModeLabel", message.routingModeLabel)\n                .put("plannedRouteOrder", message.plannedRouteOrder)\n                .put("eligibleRouteCount", message.eligibleRouteCount)\n','serialize diagnostics')
replace(p,'            didFailOver = item.optBoolean("didFailOver", false)\n','            didFailOver = item.optBoolean("didFailOver", false),\n            routingModeLabel = item.optString("routingModeLabel", ""),\n            plannedRouteOrder = item.optString("plannedRouteOrder", ""),\n            eligibleRouteCount = item.optInt("eligibleRouteCount", 0)\n','deserialize diagnostics')
replace(p,'                Spacer(Modifier.height(6.dp))\n                if (message.images.isNotEmpty())','''                if (!message.fromUser && message.routingModeLabel.isNotBlank()) {
                    Text(
                        text = "Route: ${message.routingModeLabel} · ${message.eligibleRouteCount} eligible · ${if (message.didFailOver) "failover used" else "first route succeeded"}",
                        color = Muted,
                        fontSize = 10.sp
                    )
                    if (message.plannedRouteOrder.isNotBlank()) {
                        Text("Tried in order: ${message.plannedRouteOrder}", color = Muted.copy(alpha = 0.82f), fontSize = 9.sp, maxLines = 2)
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (message.images.isNotEmpty())''','render route diagnostics')

p=data/'QuantumRouteOptimizer.kt'
replace(p,'    val hasApiKey: Boolean = false\n)','    val hasApiKey: Boolean = false,\n    val latencyMeasured: Boolean = false\n)','latency measurement metadata')
replace(p,'                compareBy<QuantumScoredRoute> { (telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).recentLatencyMs }\n                    .thenBy { it.hamiltonianCost }','                compareBy<QuantumScoredRoute> { if ((telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).latencyMeasured) 0 else 1 }\n                    .thenBy { (telemetryByProvider[it.route.providerId] ?: RouteTelemetry()).recentLatencyMs }\n                    .thenBy { it.hamiltonianCost }','fastest measured latency')
replace(app/'MainActivity.kt','                        recentLatencyMs = providerLiveLatencyMs[spec.id] ?: defaultLatency,\n','                        recentLatencyMs = providerLiveLatencyMs[spec.id] ?: defaultLatency,\n                        latencyMeasured = providerLiveLatencyMs.containsKey(spec.id),\n','mark measured latency')

test=root/'app/src/test/java/com/aetherai/app/RouterAndExportTest.kt'
tests=test.read_text()
if 'streamEventsExposeActualProviderModelAndRoutingPlan' not in tests:
    anchor='    @Test\n    fun failsOverImagePromptsToVisionCapableOpenAiCompatibleProvider()'
    addition='''    @Test
    fun streamEventsExposeActualProviderModelAndRoutingPlan() = runBlocking {
        val groq = FakeProvider("groq", "Groq") { "Actual Groq response" }
        val router = QuotaAwareRouter(mapOf("groq" to groq), mapOf("groq" to "key"))
        val events = router.streamExecute(
            routes = listOf(ProviderRoute("groq", "llama-3.3-70b-versatile", isFreeTier = true)),
            history = listOf(ChatMessage(text = "Route metadata test", fromUser = true)),
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true,
                routingModeLabel = "Fastest",
                plannedRouteOrder = "groq:llama-3.3-70b-versatile", eligibleRouteCount = 1)
        ).toList()
        val completed = events.last()
        assertEquals("groq", completed.providerId)
        assertEquals("llama-3.3-70b-versatile", completed.modelId)
        assertEquals("Fastest", completed.routingModeLabel)
        assertEquals("groq:llama-3.3-70b-versatile", completed.plannedRouteOrder)
        assertEquals(1, completed.eligibleRouteCount)
        assertFalse(completed.didFailOver)
    }

'''
    if anchor not in tests: raise SystemExit("Build184 integration test anchor missing")
    test.write_text(tests.replace(anchor,addition+anchor,1))

g=root/'app/build.gradle.kts'; s=g.read_text()
s,n1=re.subn(r'versionCode\s*=\s*183','versionCode = 184',s,count=1)
s,n2=re.subn(r'versionName\s*=\s*"[^"]+"','versionName = "1.10.138"',s,count=1)
if n1!=1 or n2!=1: raise SystemExit("Could not set Build184 version metadata")
g.write_text(s)
(root/'BUILD184_CHANGELOG.md').write_text("""# NOUS Build 184 — Runtime Routing Diagnostics

- Carries the selected routing mode and exact planned provider/model order through ChatOptions into router execution events.
- Displays app-generated routing diagnostics on each assistant response: selected mode, eligible route count, planned order, actual provider/model, and failover status.
- Persists diagnostics with conversation messages.
- Fastest mode distinguishes measured latency from estimates and ranks unmeasured routes after measured routes.
- Adds a router integration test asserting actual emitted provider/model and route metadata.
- Version 1.10.138 (versionCode 184).
""")
print("Applied Build184 routing diagnostics patch.")

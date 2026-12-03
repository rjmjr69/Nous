#!/usr/bin/env python3
"""Apply Build215 testable OpenRouter tool-loop coordinator."""
from pathlib import Path
import sys

if len(sys.argv) != 2:
    raise SystemExit("Usage: patch_build215.py <AetherAI project directory>")

root = Path(sys.argv[1])
app = root / "app"
main = app / "src/main/java/com/aetherai/app/MainActivity.kt"
source_coordinator = Path("ci/build215/OpenRouterChatToolLoopCoordinator.kt")
source_test = Path("ci/build215/OpenRouterChatToolLoopCoordinatorTest.kt")
target_coordinator = app / "src/main/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinator.kt"
target_test = app / "src/test/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinatorTest.kt"
gradle = app / "build.gradle.kts"

for path in (main, source_coordinator, source_test, gradle):
    if not path.is_file():
        raise SystemExit(f"Required Build215 input is missing: {path}")

target_coordinator.parent.mkdir(parents=True, exist_ok=True)
target_test.parent.mkdir(parents=True, exist_ok=True)
target_coordinator.write_text(source_coordinator.read_text())
target_test.write_text(source_test.read_text())

# Chat-driven tool advertisement is deliberately narrower than the general
# registry: only executable READ_ONLY tools may be offered to a model.
builder = app / "src/main/java/com/aetherai/app/agent/AgentToolSchemaBuilder.kt"
runtime = app / "src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt"
builder_test = app / "src/test/java/com/aetherai/app/agent/AgentToolSchemaBuilderTest.kt"
backup_rules = app / "src/main/res/xml/backup_rules.xml"
data_extraction_rules = app / "src/main/res/xml/data_extraction_rules.xml"
for path in (builder, runtime, builder_test, backup_rules, data_extraction_rules):
    if not path.is_file():
        raise SystemExit(f"Required Build215 tool-schema source is missing: {path}")

s = builder.read_text()
if "fun executableReadOnlyDefinitions" not in s:
    method = '''
    /** Chat only advertises executable read-only handlers; approval-gated actions use a separate owner UI. */
    fun executableReadOnlyDefinitions(registry: AgentToolRegistry): List<ProviderToolDefinition> =
        registry.listTools()
            .filter { it.risk == AgentActionRisk.READ_ONLY && registry.isExecutable(it.name) }
            .map(::fromSpec)
'''
    marker = "    /** Only tools with registered trusted handlers are eligible for model advertisement. */"
    if marker not in s:
        raise SystemExit("Tool schema builder insertion point is missing")
    s = s.replace(marker, method + "\n" + marker, 1)
    builder.write_text(s)

s = runtime.read_text()
if "AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry)" not in s:
    old_definitions = "AgentToolSchemaBuilder.executableDefinitions(registry)"
    if old_definitions not in s:
        raise SystemExit("Runtime tool-definition call site is missing")
    s = s.replace(old_definitions, "AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry)", 1)
    runtime.write_text(s)

s = builder_test.read_text()
if "chatAdvertisementIncludesOnlyExecutableReadOnlyTools" not in s:
    new_test = '''
    @Test
    fun chatAdvertisementIncludesOnlyExecutableReadOnlyTools() {
        val grants = AgentApprovalGrantManager({ false })
        val registry = AgentToolRegistry(GuestSessionManager(), grants) { false }
        registry.register(
            AgentToolSpec(
                name = "nous.read",
                description = "Read-only test capability.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                risk = AgentActionRisk.READ_ONLY,
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        registry.register(
            AgentToolSpec(
                name = "gmail.send",
                description = "Approval-gated external write.",
                argumentTypes = mapOf("to" to AgentArgumentType.STRING),
                requiredArguments = setOf("to"),
                risk = AgentActionRisk.EXTERNAL_WRITE,
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") }
        )

        assertEquals(
            listOf("nous.read"),
            AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry).map { it.name }
        )
    }

'''
    marker = "    @Test\n    fun rejectsExtraArgumentsAtRegistryBoundary()"
    if marker not in s:
        raise SystemExit("Tool schema test insertion point is missing")
    s = s.replace(marker, new_test + marker, 1)
    builder_test.write_text(s)

# The backup allowlists include only the app settings file and explicit app
# directories. The Tink keyset is therefore already excluded; remove redundant
# exclusions that Android Lint correctly reports as outside included paths.
for rules_path in (backup_rules, data_extraction_rules):
    rules_text = rules_path.read_text()
    rules_text = rules_text.replace(
        '    <exclude domain="sharedpref" path="aether_tink_keyset_prefs.xml" />\\n',
        ''
    )
    rules_path.write_text(rules_text)

s = main.read_text()
import_line = "import com.aetherai.app.data.OpenRouterChatToolLoopCoordinator"
if import_line not in s:
    anchor = "import com.aetherai.app.data.OpenRouterToolTranscript"
    if anchor not in s:
        raise SystemExit("MainActivity Build214 tool transcript import anchor is missing")
    s = s.replace(anchor, anchor + "\n" + import_line, 1)

old_start = "                var lastAnsweredProviderId = selectedProvider\n                val loopHistory = effectiveHistory.toMutableList()"
end_marker = "                val elapsedMs = (android.os.SystemClock.elapsedRealtime() - requestStartMs).coerceAtLeast(1L)"
if old_start in s:
    start = s.index(old_start)
    end = s.index(end_marker, start)
    replacement = '''                var lastAnsweredProviderId = selectedProvider
                val coordinator = OpenRouterChatToolLoopCoordinator(
                    stream = { routes, history, options -> router.streamExecute(routes, history, options) },
                    currentOwnerSessionId = { agentToolRuntime?.currentOwnerSessionId().orEmpty() },
                    isGuestSession = { guestMode },
                    executeReadOnlyCall = { call, ownerSession ->
                        agentToolRuntime?.executeReadOnlyCall(call, ownerSession)
                            ?: com.aetherai.app.agent.AgentToolResult(
                                com.aetherai.app.agent.AgentToolResultStatus.UNAVAILABLE,
                                "Agent tools are unavailable in this session."
                            )
                    }
                )
                val loopResult = coordinator.execute(
                    initialHistory = effectiveHistory,
                    modeRoutes = modeRoutes,
                    toolCapableRoutes = toolCapableRoutes,
                    initialOptions = executionOptions,
                    onStreamEvent = { event ->
                        lastAnsweredProviderId = event.providerId
                        if (!guestMode && event.isDone && event.providerId == "openrouter") {
                            openRouterUsageLedger.record(com.aetherai.app.data.OpenRouterUsageEntry(
                                timestamp = System.currentTimeMillis(), model = event.actualModelId.ifBlank { event.modelId },
                                requestId = event.requestId, promptTokens = event.promptTokens,
                                completionTokens = event.completionTokens, totalTokens = event.totalTokens,
                                reportedCostCredits = event.costCredits
                            ))
                        }
                        val combinedText = if (!resumePartialThought.isNullOrBlank()) {
                            resumePartialThought.trimEnd() + "\n" + event.accumulatedText
                        } else {
                            event.accumulatedText
                        }
                        latestAccumulated = combinedText
                        pausedThoughtDraft = combinedText
                        val updatedMsg = ChatMessage(
                            id = streamMsgId, text = combinedText, fromUser = false,
                            providerName = event.providerName, modelId = event.modelId,
                            didFailOver = event.didFailOver, routingModeLabel = event.routingModeLabel,
                            plannedRouteOrder = event.plannedRouteOrder, eligibleRouteCount = event.eligibleRouteCount,
                            routeExecutionTrace = event.routeExecutionTrace, fallbackReason = event.fallbackReason,
                            actualModelId = event.actualModelId, actualProviderName = event.actualProviderName,
                            requestId = event.requestId, promptTokens = event.promptTokens,
                            completionTokens = event.completionTokens, totalTokens = event.totalTokens,
                            costCredits = event.costCredits
                        )
                        if (!insertedBubble) {
                            messages.add(updatedMsg)
                            insertedBubble = true
                        } else {
                            val idx = messages.indexOfLast { it.id == streamMsgId }
                            if (idx >= 0) messages[idx] = updatedMsg
                        }
                    },
                    onProgress = { progress ->
                        val idx = messages.indexOfLast { it.id == streamMsgId }
                        if (idx >= 0) messages[idx] = messages[idx].copy(text = progress)
                    }
                )
                if (loopResult.lastProviderId.isNotBlank()) {
                    lastAnsweredProviderId = loopResult.lastProviderId
                }
                if (!loopResult.stopReason.isNullOrBlank()) {
                    error = loopResult.stopReason
                }
'''
    s = s[:start] + replacement + s[end:]
elif "val loopResult = coordinator.execute(" not in s:
    raise SystemExit("Build214 MainActivity loop block is missing and Build215 coordinator wiring is absent")

old_cancel = '''            } catch (_: CancellationException) {
                if (latestAccumulated.isNotBlank()) {
                    pausedThoughtDraft = latestAccumulated
                }
'''
new_cancel = '''            } catch (_: CancellationException) {
                if (latestAccumulated.isNotBlank()) {
                    pausedThoughtDraft = latestAccumulated
                }
                val cancelledIndex = messages.indexOfLast { it.id == streamMsgId }
                if (cancelledIndex >= 0) {
                    messages[cancelledIndex] = messages[cancelledIndex].copy(
                        text = latestAccumulated.ifBlank { "Request cancelled." }
                    )
                }
'''
if "text = latestAccumulated.ifBlank { \"Request cancelled.\" }" in s:
    pass
elif old_cancel in s:
    s = s.replace(old_cancel, new_cancel, 1)
else:
    raise SystemExit("MainActivity cancellation cleanup anchor is missing")
main.write_text(s)

s = gradle.read_text()
s = s.replace('versionName = "1.10.168"', 'versionName = "1.10.169"', 1)
s = s.replace("versionCode = 214", "versionCode = 215", 1)
if 'versionName = "1.10.169"' not in s or "versionCode = 215" not in s:
    raise SystemExit("Build215 version metadata could not be applied")
gradle.write_text(s)

print("Applied Build215 testable tool-loop coordinator and end-to-end tests.")

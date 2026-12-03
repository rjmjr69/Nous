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

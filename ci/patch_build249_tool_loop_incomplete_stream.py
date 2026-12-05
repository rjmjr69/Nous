#!/usr/bin/env python3
"""Build249: cover incomplete OpenRouter tool-loop streams and fail-closed execution."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
test = root / "app/src/test/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinatorTest.kt"
for path in (gradle, test):
    if not path.is_file():
        raise SystemExit(f"Build249 required source missing: {path}")

g = gradle.read_text()
if 'versionCode = 249' in g and 'versionName = "1.10.203"' in g:
    print("Build249 already applied.")
    raise SystemExit(0)
if 'versionCode = 245' not in g or 'versionName = "1.10.199"' not in g:
    raise SystemExit("Build249 requires the verified Build245 source baseline.")

s = test.read_text()
marker = "partialToolCallFromStreamWithoutTerminalEventNeverExecutesHandler"
if marker not in s:
    addition = '''
    @Test
    fun partialToolCallFromStreamWithoutTerminalEventNeverExecutesHandler() = runBlocking {
        var executed = 0
        var observedPartial = false
        val coordinator = OpenRouterChatToolLoopCoordinator(
            stream = { _, _, _ ->
                flow {
                    emit(StreamRouteEvent(
                        providerId = "openrouter",
                        providerName = "OpenRouter",
                        modelId = "free-tool-model",
                        didFailOver = false,
                        accumulatedText = "",
                        isDone = false,
                        toolCalls = listOf(call)
                    ))
                }
            },
            currentOwnerSessionId = { "owner-session-1" },
            isGuestSession = { false },
            executeReadOnlyCall = { _, _, _ ->
                executed += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Must never execute.")
            }
        )

        val result = coordinator.execute(
            initialHistory = listOf(ChatMessage(text = "Find NOUS", fromUser = true)),
            modeRoutes = ordinaryRoutes,
            toolCapableRoutes = toolRoutes,
            initialOptions = toolOptions,
            onStreamEvent = { event -> if (!event.isDone && event.toolCalls.isNotEmpty()) observedPartial = true }
        )

        assertTrue(observedPartial)
        assertEquals(0, executed)
        assertEquals(0, result.toolCallsExecuted)
        assertTrue(result.stopReason.orEmpty().contains("before a final response"))
    }
'''
    closing = s.rfind("}")
    if closing < 0:
        raise SystemExit("Build249 could not locate the test class closing brace.")
    s = s[:closing] + addition + "\n" + s[closing:]
if s.count(marker) != 1:
    raise SystemExit("Build249 expected exactly one incomplete-stream regression test.")
test.write_text(s)

g = g.replace("versionCode = 245", "versionCode = 249", 1)
g = g.replace('versionName = "1.10.199"', 'versionName = "1.10.203"', 1)
gradle.write_text(g)
print("Build249 incomplete-stream tool execution regression test applied; version 1.10.203 / 249.")

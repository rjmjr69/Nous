#!/usr/bin/env python3
"""Validate Build249 incomplete-stream tool execution guard coverage."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
g = (root / "app/build.gradle.kts").read_text()
t = (root / "app/src/test/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinatorTest.kt").read_text()

if 'versionCode = 249' not in g or 'versionName = "1.10.203"' not in g:
    raise SystemExit("Build249 version identity mismatch.")
marker = "partialToolCallFromStreamWithoutTerminalEventNeverExecutesHandler"
if t.count(marker) != 1:
    raise SystemExit("Build249 incomplete-stream test missing or duplicated.")
start = t.index(marker)
end = t.find("@Test", start + len(marker))
test_body = t[start:end if end >= 0 else len(t)]
for required in (
    "isDone = false",
    "toolCalls = listOf(call)",
    "assertEquals(0, executed)",
    "assertEquals(0, result.toolCallsExecuted)",
    "before a final response",
):
    if required not in test_body:
        raise SystemExit(f"Build249 incomplete-stream test missing: {required}")
if t.rfind(marker) > t.rfind("}"):
    raise SystemExit("Build249 test placement invalid.")
print("Build249 incomplete stream is explicitly tested to block unfinalized tool execution.")

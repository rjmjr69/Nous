#!/usr/bin/env python3
"""Validate Build218 strict OpenRouter tool-call parsing and patch idempotency."""
from __future__ import annotations
import subprocess
import sys
from pathlib import Path

def snapshot(root: Path) -> dict[str, bytes]:
    files = list(root.rglob("*.kt")) + [root / "app/build.gradle.kts"]
    return {
        str(path.relative_to(root)): path.read_bytes()
        for path in sorted(files)
        if path.is_file()
    }

def require(text: str, needle: str, label: str) -> None:
    if needle not in text:
        raise SystemExit(f"Build218 validation failed: missing {label}")

def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("Usage: validate_build218_patch.py <extracted-project-root>")
    root = Path(sys.argv[1])
    tool = (root / "app/src/main/java/com/aetherai/app/data/OpenRouterToolCalling.kt").read_text(encoding="utf-8")
    provider = (root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt").read_text(encoding="utf-8")
    coordinator = (root / "app/src/main/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinator.kt").read_text(encoding="utf-8")
    tool_tests = (root / "app/src/test/java/com/aetherai/app/OpenRouterToolCallingTest.kt").read_text(encoding="utf-8")
    coordinator_tests = (root / "app/src/test/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinatorTest.kt").read_text(encoding="utf-8")
    gradle = (root / "app/build.gradle.kts").read_text(encoding="utf-8")

    checks = [
        (tool, "array.length() <= MAX_TOOL_CALLS", "strict non-stream batch count limit"),
        (tool, "OpenRouter tool_calls must be an array.", "wrong-type tool_calls rejection"),
        (tool, "require(runCatching { JSONObject(arguments) }.isSuccess)", "JSON-object argument validation"),
        (tool, "seenIds.add(id)", "duplicate tool-call ID rejection"),
        (tool, "indexesInChunk.add(index)", "duplicate streamed index rejection"),
        (tool, "index in 0 until MAX_TOOL_CALLS", "out-of-range streamed index rejection"),
        (tool, "partials.keys.toList() == (0 until partials.size).toList()", "contiguous streamed index validation"),
        (tool, "partial.arguments.length + argumentsFragment.length <= MAX_ARGUMENTS_CHARS", "streamed argument size rejection"),
        (provider, "OpenRouter streamed malformed JSON during a tool-enabled response.", "malformed SSE JSON rejection"),
        (provider, "deltaObject.optJSONArray(\"tool_calls\") == null", "wrong-type streamed tool_calls rejection"),
        (provider, "OpenRouter returned malformed or over-limit tool-call data.", "safe provider error conversion"),
        (coordinator, "!runCatching { JSONObject(it.argumentsJson) }.isSuccess", "coordinator argument JSON validation"),
        (tool_tests, "rejectsOverLimitMessageBatchInsteadOfTruncating", "over-limit non-stream regression test"),
        (tool_tests, "rejectsMalformedMessageCallInsteadOfSkippingIt", "malformed non-stream regression test"),
        (tool_tests, "rejectsNonObjectArgumentsInMessageCall", "non-object arguments regression test"),
        (tool_tests, "rejectsOverLimitStreamingBatchInsteadOfTruncating", "over-limit streaming regression test"),
        (tool_tests, "rejectsOutOfRangeStreamingIndexInsteadOfClamping", "stream index regression test"),
        (tool_tests, "rejectsOversizedStreamingArgumentsInsteadOfDroppingTheCall", "stream argument size regression test"),
        (tool_tests, "rejectsInvalidStreamingArgumentsAtBuild", "stream JSON validation regression test"),
        (tool_tests, "rejectsNonContiguousStreamingIndexes", "missing stream index regression test"),
        (coordinator_tests, "invalidJsonArgumentsStopBeforeAnyHandlerRuns", "coordinator invalid JSON test"),
        (coordinator_tests, "overLimitToolCallBatchStopsBeforeAnyHandlerRuns", "coordinator over-limit batch test"),
        (gradle, 'versionCode = 218', "Build218 version code"),
        (gradle, 'versionName = "1.10.172"', "Build218 version name"),
    ]
    for content, needle, label in checks:
        require(content, needle, label)

    patcher = Path(__file__).with_name("patch_build218.py")
    before = snapshot(root)
    subprocess.run([sys.executable, str(patcher), str(root)], check=True)
    after = snapshot(root)
    if before != after:
        raise SystemExit("Build218 validation failed: patcher is not idempotent.")
    print(f"Build218 strict tool-call validation passed ({len(checks)} assertions; patcher idempotent).")

if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Validate Build250 terminal-response health telemetry and focused unit tests."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
g = (root / "app/build.gradle.kts").read_text()
main = (root / "app/src/main/java/com/aetherai/app/MainActivity.kt").read_text()
policy = (root / "app/src/main/java/com/aetherai/app/data/ProviderExecutionOutcomePolicy.kt").read_text()
test = (root / "app/src/test/java/com/aetherai/app/data/ProviderExecutionOutcomePolicyTest.kt").read_text()

if 'versionCode = 250' not in g or 'versionName = "1.10.204"' not in g:
    raise SystemExit("Build250 version identity mismatch.")
if "loopResult.lastEvent?.isDone == true" not in main:
    raise SystemExit("Build250 success accounting is not gated by a terminal event.")
if "ProviderExecutionOutcome.COMPLETED" not in main or "ProviderExecutionOutcome.INCOMPLETE" not in main:
    raise SystemExit("Build250 terminal/incomplete telemetry branches missing.")
if "enum class ProviderExecutionOutcome" not in policy:
    raise SystemExit("Build250 outcome classifier missing.")
for marker in ("terminalProviderEventCountsAsCompleted", "partialStreamWithoutTerminalEventCountsAsIncomplete"):
    if test.count(marker) != 1:
        raise SystemExit(f"Build250 regression test missing or duplicated: {marker}")
if "providerLiveErrors[lastAnsweredProviderId]" not in main:
    raise SystemExit("Build250 incomplete provider response is not reflected in provider error telemetry.")
print("Build250 terminal response classification, success/error accounting and unit tests validated.")

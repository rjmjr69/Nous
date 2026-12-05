#!/usr/bin/env python3
"""Validate Build250 provider-attributed terminal response health telemetry."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
g = (root / "app/build.gradle.kts").read_text()
main = (root / "app/src/main/java/com/aetherai/app/MainActivity.kt").read_text()
policy = (root / "app/src/main/java/com/aetherai/app/data/ProviderExecutionOutcomePolicy.kt").read_text()
test = (root / "app/src/test/java/com/aetherai/app/data/ProviderExecutionOutcomePolicyTest.kt").read_text()

if 'versionCode = 250' not in g or 'versionName = "1.10.204"' not in g:
    raise SystemExit("Build250 version identity mismatch.")
if "loopResult.lastProviderId" not in main or "loopResult.lastEvent?.isDone == true" not in main:
    raise SystemExit("Build250 health accounting lacks observed-provider/terminal-event attribution.")
if "ProviderExecutionOutcome.COMPLETED" not in main or "ProviderExecutionOutcome.INCOMPLETE" not in main:
    raise SystemExit("Build250 terminal/incomplete telemetry branches missing.")
if "if (observedProvider.isBlank()) return null" not in policy:
    raise SystemExit("Build250 must not attribute an unobserved provider to the selected/default provider.")
for marker in (
    "terminalProviderEventCountsAsCompleted",
    "partialStreamWithKnownProviderCountsAsIncomplete",
    "unknownProviderAttributionDoesNotChangeHealthCounters",
):
    if test.count(marker) != 1:
        raise SystemExit(f"Build250 regression test missing or duplicated: {marker}")
if "providerLiveErrors[outcome.providerId]" not in main:
    raise SystemExit("Build250 incomplete provider response is not reflected in provider error telemetry.")
print("Build250 provider attribution, terminal/incomplete classification and unknown-provider no-op validated.")

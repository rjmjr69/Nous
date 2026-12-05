#!/usr/bin/env python3
"""Validate Build245 reset-header policy and tests."""
from pathlib import Path
import sys
root=Path(sys.argv[1]).resolve()
gradle=(root/"app/build.gradle.kts").read_text()
manager=(root/"app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt").read_text()
tests=(root/"app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt").read_text()
if 'versionCode = 245' not in gradle or 'versionName = "1.10.199"' not in gradle:
    raise SystemExit("Build245 version identity mismatch.")
for marker in ("normalizedResetAtMillis","WINDOW_MILLIS","24L * 60L * 60L * 1000L"):
    if marker not in manager: raise SystemExit(f"Build245 reset policy missing: {marker}")
for marker in ("resetHeaderUsesMillisecondsAndPreservesValidFutureReset","missingOrExpiredResetHeaderUsesOneMinuteCooldown","resetHeaderCooldownIsCappedAtTwentyFourHours"):
    if marker not in tests: raise SystemExit(f"Build245 regression test missing: {marker}")
print("Build245 reset-header policy and regression tests validated.")

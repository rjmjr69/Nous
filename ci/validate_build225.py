#!/usr/bin/env python3
"""Validate Build225's non-evicting bounded agent-job capacity behavior."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
store = root / "app/src/main/java/com/aetherai/app/agent/AgentJobStore.kt"
test = root / "app/src/test/java/com/aetherai/app/agent/AgentJobStoreTest.kt"
gradle = root / "app/build.gradle.kts"
for path in (store, test, gradle):
    if not path.is_file():
        raise SystemExit(f"Missing Build225 output: {path}")
source, tests, version = store.read_text(), test.read_text(), gradle.read_text()
for marker in (
    "check(retained.size < MAX_JOBS)",
    "Agent job capacity reached; delete a terminal job before creating another.",
    "check(write(retained + job))",
):
    if marker not in source:
        raise SystemExit(f"Missing Build225 invariant: {marker}")
if "sortedByDescending { it.updatedAt }.take(MAX_JOBS)" in source:
    raise SystemExit("Build225 still silently evicts the oldest job.")
if "capacityLimitRejectsOverflowWithoutEvictingExistingJobs" not in tests:
    raise SystemExit("Missing Build225 capacity-preservation regression test.")
if "onlyNewestTwentyJobsAreRetained" in tests:
    raise SystemExit("Obsolete eviction test remains in Build225 test source.")
if "versionCode = 225" not in version or 'versionName = "1.10.179"' not in version:
    raise SystemExit("Build225 version mismatch")
print("Build225 capacity policy, preservation test and version validated.")

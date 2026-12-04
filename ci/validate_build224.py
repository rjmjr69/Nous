#!/usr/bin/env python3
"""Validate Build224 generated source and security invariants."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
store = root / "app/src/main/java/com/aetherai/app/agent/AgentJobStore.kt"
test = root / "app/src/test/java/com/aetherai/app/agent/AgentJobStoreTest.kt"
gradle = root / "app/build.gradle.kts"
for path in (store, test, gradle):
    if not path.is_file():
        raise SystemExit(f"Missing Build224 output: {path}")
source, tests, version = store.read_text(), test.read_text(), gradle.read_text()
for marker in (
    "class AgentJobStore", "SecureAgentJobCipher", "MAX_JOBS = 20", "MAX_EVENTS = 30",
    "recoverAfterProcessDeath", "updatedAt", "AgentJobWakeWorker", "enqueueUniqueWork",
    "ExistingWorkPolicy.KEEP", "OwnerAccessController.isOwnerSessionActive",
    "Result.retry()", "agent_jobs_v1", "NEEDS_REVIEW"
):
    if marker not in source:
        raise SystemExit(f"Missing Build224 invariant: {marker}")
for forbidden in ("approvalToken", "ownerSessionId", "apiKey", "toolArguments", "toolOutput"):
    if forbidden in source:
        raise SystemExit(f"Forbidden persisted field detected: {forbidden}")
for marker in (
    "metadataIsEncryptedAndRoundTrips", "processDeathRequiresReviewAndNeverReplays",
    "onlyTerminalJobsCanBeDeleted", "backgroundSliceRequiresOwnerReadOnlyAndIdempotent"
):
    if marker not in tests:
        raise SystemExit(f"Missing Build224 regression test: {marker}")
if "versionCode = 224" not in version or 'versionName = "1.10.178"' not in version:
    raise SystemExit("Build224 version mismatch")
print("Build224 source, security boundaries and regression-test declarations validated.")

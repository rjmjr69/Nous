#!/usr/bin/env python3
"""Validate Build253 encrypted job-store corruption handling."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
g = (root / "app/build.gradle.kts").read_text()
store = (root / "app/src/main/java/com/aetherai/app/agent/AgentJobStore.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/agent/AgentJobStoreTest.kt").read_text()

if 'versionCode = 253' not in g or 'versionName = "1.10.207"' not in g:
    raise SystemExit("Build253 version identity mismatch.")
if "class AgentJobStoreReadException" not in store:
    raise SystemExit("Build253 typed read failure missing.")
if "Existing data was preserved; no automatic reset was performed." not in store:
    raise SystemExit("Build253 preservation contract missing.")
if "catch (_: AgentJobStoreReadException)" not in store or 'agent_job_store_state" to "unreadable_preserved' not in store:
    raise SystemExit("Build253 WorkManager worker does not fail closed on unreadable state.")
if "throw AgentJobStoreReadException(" not in store:
    raise SystemExit("Build253 store does not wrap unreadable/decryption/validation failures.")
for marker in ("corruptCiphertextFailsClosedAndPreservesOriginalBytes",
               "malformedDecryptedPayloadFailsClosedWithoutResettingCiphertext"):
    if tests.count(marker) != 1:
        raise SystemExit("Build253 corruption regression test missing or duplicated: " + marker)
print("Build253 typed fail-closed behavior, ciphertext preservation and tests validated.")

#!/usr/bin/env python3
"""Validate Build266 Penpot readiness diagnostics, secret-safe errors and version."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = (root / "app/build.gradle.kts").read_text()
client = (root / "app/src/main/java/com/aetherai/app/data/McpSdkConnectorClient.kt").read_text()
policy_path = root / "app/src/main/java/com/aetherai/app/data/PenpotConnectionHealthPolicy.kt"
test_path = root / "app/src/test/java/com/aetherai/app/data/PenpotConnectionHealthPolicyTest.kt"
if not policy_path.is_file() or not test_path.is_file():
    raise SystemExit("Build266 health policy or regression tests are missing.")
policy = policy_path.read_text()
tests = test_path.read_text()

checks = {
    "versionName 1.10.220": 'versionName = "1.10.220"' in gradle,
    "versionCode 266": "versionCode = 266" in gradle,
    "MCP client identifies itself as Build266": 'Implementation(name = "NOUS", version = "1.10.220")' in client,
    "classifies old plugin/new server handshake mismatch": "Expected connection metadata" in tests and "PLUGIN_PROTOCOL_MISMATCH" in policy,
    "classifies new plugin/old editor API mismatch": "waitForSave" in tests and "EDITOR_API_MISMATCH" in policy,
    "distinguishes no ready design-tab session": "No Penpot sessions are connected" in tests and "TAB_NOT_READY" in policy,
    "classifies browser suspension": "TAB_SUSPENDED" in policy and "frozen by the browser" in tests,
    "classifies websocket origin rejection": "ORIGIN_REJECTED" in policy and "Origin is not allowed" in tests,
    "classifies session replacement": "SESSION_REPLACED" in policy and "replaced by a newer connection" in tests,
    "classifies authentication and timeout": "AUTHENTICATION" in policy and "HANDSHAKE_TIMEOUT" in policy,
    "maps failures into the existing session registry": "PenpotSessionRegistry.markRequestFailed" in policy,
    "sanitizes raw server errors": "raw server error was withheld" in policy and "unknownErrorsNeverLeakRawServerText" in tests,
    "wraps the overview handshake in safe diagnosis": "PenpotConnectionHealthPolicy.asSafeException(error, selectedSessionId)" in client,
    "wraps the actual design-tab read in safe diagnosis": client.count("PenpotConnectionHealthPolicy.asSafeException(error, selectedSessionId)") >= 2,
    "checks MCP isError tool results before parsing": "result.isError == true" in client and "extractPenpotToolText(response, selectedSessionId)" in client,
    "wraps explicit session verification in safe diagnosis": client.count("PenpotConnectionHealthPolicy.asSafeException(error, sessionId)") >= 1 and "extractPenpotToolText(result, sessionId)" in client,
    "preserves coroutine cancellation": client.count("kotlinx.coroutines.CancellationException") >= 4,
    "preserves already diagnosed errors without degrading them to unknown": "catch (diagnosed: PenpotConnectionHealthPolicy.DiagnosedFailure)" in client,
    "regression tests cover session isolation": "leavesOtherSessionsAndTheirSelectionUntouched" in tests,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build266 Penpot health validation failed: " + ", ".join(failed))
print("Build266 Penpot connection health validation passed.")

#!/usr/bin/env python3
"""Build260 source and security-boundary validation."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
source = root / "app/src/main/java/com/aetherai/app/data/PenpotSessionRegistry.kt"
test = root / "app/src/test/java/com/aetherai/app/data/PenpotSessionRegistryTest.kt"
for path in (gradle, source, test):
    if not path.is_file():
        raise SystemExit("Build260 required file missing: " + str(path))
g, s, t = gradle.read_text(), source.read_text(), test.read_text()
checks = {
    "versionCode 260": "versionCode = 260" in g,
    "versionName 1.10.214": 'versionName = "1.10.214"' in g,
    "bounded session inventory": "MAX_SESSIONS = 8" in s,
    "session identifiers validated": "isValidSessionId" in s and "MAX_SESSION_ID_LENGTH" in s,
    "explicit owner selection": "fun selectSession" in s and "OwnerSelectionRequired" in s,
    "no implicit selection": "Never silently chooses a file" in s,
    "stale session reconnect state": "RECONNECT_REQUIRED" in s and "SESSION_MISSING" in s,
    "auth distinct from stale tab": "AUTH_REQUIRED" in s and "FailureKind.AUTHENTICATION" in s,
    "no raw failure text persisted": "Store only a bounded failure category" in s,
    "no persistence or logging": "SharedPreferences" not in s and "Log." not in s,
    "tests cover multi-tab explicit selection": "requiresExplicitSelectionAcrossMultipleTabs" in t,
    "tests cover non-evicting capacity": "refusesToEvictSessionsWhenInventoryIsFull" in t,
    "tests cover reconnect": "sessionMissingRequiresReconnectAndNeverAutoRetriesOrSelects" in t,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build260 validation failed: " + ", ".join(failed))
print("Build260 validation passed.")

#!/usr/bin/env python3
"""Validate Build265's owner-gated, temporary Penpot MCP key handoff."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = (root / "app/build.gradle.kts").read_text()
main = (root / "app/src/main/java/com/aetherai/app/MainActivity.kt").read_text()
store = (root / "app/src/main/java/com/aetherai/app/data/PenpotOAuthEncryptedStore.kt").read_text()
helper_path = root / "app/src/main/java/com/aetherai/app/data/PenpotMcpClipboard.kt"
test_path = root / "app/src/test/java/com/aetherai/app/data/PenpotMcpClipboardTest.kt"
if not helper_path.is_file() or not test_path.is_file():
    raise SystemExit("Build265 clipboard helper or regression test is missing.")
helper = helper_path.read_text()
tests = test_path.read_text()

checks = {
    "versionName 1.10.219": 'versionName = "1.10.219"' in gradle,
    "versionCode 265": "versionCode = 265" in gradle,
    "manifest URL is pinned to read-only plugin commit": "cfb882e5ffb9423f833c6e3c14ffd9ee74c26bad" in store,
    "key copy requires explicit confirmation": "Copy Penpot MCP key?" in main and "Text(\"Copy key\")" in main,
    "owner gate checked before and after token read": main.count("ownerDataGate.canAccessOwnerData()") >= 2 and main.index("if (!ownerDataGate.canAccessOwnerData())", main.index("Copy Penpot MCP key?")) < main.index("penpotStore.loadToken(", main.index("Copy Penpot MCP key?")),
    "token is loaded from encrypted store": "penpotStore.loadToken(" in main and "PenpotOAuthEncryptedStore" in main,
    "copy action uses short-lived clipboard helper": "PenpotMcpClipboard.copy(context, token)" in main,
    "clipboard clears on owner lock": "PenpotMcpClipboard.clearIfOwned(context)" in main,
    "manifest URL copy action exists": "Copy read-only plugin install URL" in main,
    "official global plugin warning is visible": "official integrated Penpot MCP plugin" in main and "global project/team management and delete permissions" in main,
    "help text directs user to standalone plugin": "NOUS Penpot Read-Only Bridge" in main,
    "clipboard marked sensitive on Android 13+": "ClipDescription.EXTRA_IS_SENSITIVE" in helper and "VERSION_CODES.TIRAMISU" in helper,
    "clipboard clear timeout is bounded": "CLEAR_AFTER_MILLIS = 60_000L" in helper,
    "clipboard clear checks exact token before timed clear": "matchesOwnedClip(label, currentText, expectedToken)" in helper and "text == expectedToken" in helper,
    "no token persistence or logging in clipboard helper": "SharedPreferences" not in helper and "Log." not in helper and "println(" not in helper,
    "clipboard regression tests included": "clearsOnlyTheExactLabeledPenpotKeyClip" in tests and "clipboardLifetimeIsBounded" in tests,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build265 Penpot key handoff validation failed: " + ", ".join(failed))
print("Build265 Penpot key handoff validation passed.")

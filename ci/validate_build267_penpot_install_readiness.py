#!/usr/bin/env python3
"""Validate Build267 pinned manifest, read-only permissions and owner-triggered UI."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = (root / "app/build.gradle.kts").read_text()
main = (root / "app/src/main/java/com/aetherai/app/MainActivity.kt").read_text()
checker_path = root / "app/src/main/java/com/aetherai/app/data/PenpotBridgeManifestChecker.kt"
test_path = root / "app/src/test/java/com/aetherai/app/data/PenpotBridgeManifestCheckerTest.kt"
store = (root / "app/src/main/java/com/aetherai/app/data/PenpotOAuthEncryptedStore.kt").read_text()
if not checker_path.is_file() or not test_path.is_file():
    raise SystemExit("Build267 manifest checker or tests are missing.")
checker = checker_path.read_text()
tests = test_path.read_text()

checks = {
    "versionName 1.10.221": 'versionName = "1.10.221"' in gradle,
    "versionCode 267": "versionCode = 267" in gradle,
    "manifest URL matches pinned OAuth metadata URL": 'MANIFEST_URL = "https://rjmjr69.github.io/Nous/manifest.json"' in checker and 'PLUGIN_MANIFEST_URL = "https://rjmjr69.github.io/Nous/manifest.json"' in store,
    "fixed HTTPS GitHub Pages host and path": "rjmjr69.github.io" in checker and 'uri.path == "/Nous/manifest.json"' in checker,
    "exact read-only permission set enforced": 'setOf("user:read", "content:read", "library:read")' in checker and "permissions.toSet() == expectedPermissions" in checker,
    "workspace scope enforced": 'EXPECTED_SCOPE = "workspace"' in checker,
    "only expected relative assets allowed": 'code == "plugin.js" && icon == "icon.svg"' in checker,
    "manifest body size bounded": "MAX_MANIFEST_BYTES = 64 * 1024" in checker,
    "network request has bounded timeouts": "CONNECT_TIMEOUT_MILLIS = 8_000" in checker and "READ_TIMEOUT_MILLIS = 8_000" in checker,
    "plugin assets checked with GET like Penpot runtime": 'request(codeUrl, "GET", 0)' in checker and 'request(iconUrl, "GET", 0)' in checker,
    "manifest and assets require CORS for Penpot origin": "Access-Control-Allow-Origin" in checker and "hasAllowedCorsHeader" in checker and 'PENPOT_ORIGIN = "https://design.penpot.app"' in checker,
    "CORS failure is distinct and actionable": "CORS_BLOCKED" in checker and "Use a static host that serves Access-Control-Allow-Origin" in checker,
    "no OAuth key or bearer token is used": "accessToken" not in checker and "Authorization" not in checker and "Bearer" not in checker,
    "check runs on IO dispatcher": "withContext(Dispatchers.IO)" in checker,
    "owner-invoked button exists": "Check plugin install readiness" in main,
    "owner access rechecked after public request": main.count("ownerDataGate.canAccessOwnerData()") >= 2,
    "result status displayed": "penpotBridgeCheckResult" in main and "checked.state.name" in main,
    "tests cover unsafe permissions, URLs, size and asset paths": "rejectsWriteAndGlobalPermissions" in tests and "rejectsOversizedManifest" in tests and "pinsManifestAndAssetUrlsToHttpsGitHubPages" in tests,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build267 Penpot install readiness validation failed: " + ", ".join(failed))
print("Build267 Penpot install readiness validation passed.")

#!/usr/bin/env python3
"""Build259 source-level OAuth coordinator policy validation."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
source = root / "app/src/main/java/com/aetherai/app/data/McpOAuthCoordinatorPrimitives.kt"
test = root / "app/src/test/java/com/aetherai/app/data/McpOAuthCoordinatorPrimitivesTest.kt"
for path in (gradle, source, test):
    if not path.is_file():
        raise SystemExit("Build259 required file missing: " + str(path))
g, s, t = gradle.read_text(), source.read_text(), test.read_text()
checks = {
    "versionCode 259": "versionCode = 259" in g,
    "versionName 1.10.213": 'versionName = "1.10.213"' in g,
    "bounded WWW-Authenticate count": "headers.size <= 8" in s,
    "bounded WWW-Authenticate bytes": "header.length <= 8192" in s,
    "quoted challenge parsing": "valueBuilder" in s and ("ch == '" + chr(34)) in s,
    "duplicate challenge parameter rejection": "params.put(key, value) != null" in s,
    "safe HTTPS metadata URL": "uri.scheme.equals(\"https\"" in s and "uri.rawUserInfo == null" in s,
    "RFC9207 issuer validation": "validateAuthorizationResponseIssuer" in s and "expectedIssuer == returnedIssuer" in s,
    "CIMD preferred over DCR": "if (cimdSupported)" in s and "DYNAMIC_REGISTRATION" in s,
    "unit tests for issuer and registration": "enforcesRfc9207IssuerRules" in t and ("prefersIssuerBoundRegistrationThenCimdThenLegacyDcr" in t or "prefersIssuerBoundRegistrationThenCimd" in t),
    "DCR requires explicit compatibility opt-in": "allowLegacyDynamicRegistration: Boolean = false" in s,
    "unsafe metadata challenge fails closed": "unsafe.isEmpty()" in t and "resource == null || isSafeMetadataUrl(resource)" in s,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build259 validation failed: " + ", ".join(failed))
print("Build259 validation passed.")

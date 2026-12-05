#!/usr/bin/env python3
"""Build258 source and security-policy validation."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
source = root / "app/src/main/java/com/aetherai/app/data/McpOAuthSecurity.kt"
test = root / "app/src/test/java/com/aetherai/app/data/McpOAuthSecurityTest.kt"
for p in (gradle, source, test):
    if not p.is_file():
        raise SystemExit("Build258 required file missing: " + str(p))
g, s, t = gradle.read_text(), source.read_text(), test.read_text()
checks = {
    "versionCode 258": "versionCode = 258" in g,
    "versionName 1.10.212": 'versionName = "1.10.212"' in g,
    "protected-resource metadata path and root": "oauth-protected-resource" in s and "pathSpecific, root" in s,
    "authorization server metadata discovery": "oauth-authorization-server" in s and "openid-configuration" in s,
    "exact issuer binding": "expected.toASCIIString() == returned.toASCIIString()" in s,
    "PKCE S256": '"code_challenge_method" to "S256"' in s,
    "resource indicator": '"resource" to resourceUri.toASCIIString()' in s,
    "callback state validation": "constantTimeEquals(state, expectedState)" in s,
    "single-use pending authorization": "pending.getAndSet(null)" in s and "class PendingAuthorizationStore" in s,
    "duplicate callback parameter rejection": "Duplicate OAuth callback parameter." in s,
    "HTTPS endpoint policy": "Only absolute HTTPS URLs" in s,
    "discovery tests": "authorizationMetadataSupportsPathIssuerOrdering" in t,
    "callback attack tests": "callbackRejectsStateMismatchRedirectMismatchAndDuplicateParameters" in t,
}
failed = [k for k, v in checks.items() if not v]
for k, v in checks.items():
    print(("PASS " if v else "FAIL ") + k)
if failed:
    raise SystemExit("Build258 validation failed: " + ", ".join(failed))
print("Build258 validation passed.")

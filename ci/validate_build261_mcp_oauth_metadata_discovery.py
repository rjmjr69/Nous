#!/usr/bin/env python3
"""Build261 source, metadata-boundary and registration-policy validation."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app/data"
tests = root / "app/src/test/java/com/aetherai/app/data"
files = {
    "metadata discovery": main / "McpOAuthMetadataDiscovery.kt",
    "metadata tests": tests / "McpOAuthMetadataDiscoveryTest.kt",
    "OAuth coordinator": main / "McpOAuthCoordinatorPrimitives.kt",
    "OAuth coordinator tests": tests / "McpOAuthCoordinatorPrimitivesTest.kt",
}
for path in [gradle, *files.values()]:
    if not path.is_file():
        raise SystemExit("Build261 required file missing: " + str(path))

g = gradle.read_text()
s = files["metadata discovery"].read_text()
t = files["metadata tests"].read_text()
p = files["OAuth coordinator"].read_text()
pt = files["OAuth coordinator tests"].read_text()
checks = {
    "versionCode 261": "versionCode = 261" in g,
    "versionName 1.10.215": 'versionName = "1.10.215"' in g,
    "bounded metadata body": "MAX_METADATA_BYTES = 64 * 1024" in s,
    "bounded metadata candidate count": "MAX_METADATA_CANDIDATES = 4" in s,
    "redirects disabled in HTTP client": ".followRedirects(false)" in s and ".followSslRedirects(false)" in s,
    "same-origin redirect enforcement": "Cross-origin OAuth metadata redirects are not permitted" in s,
    "no bearer credential transport parameter": "fun get(url: String, maxBytes: Int)" in s,
    "exact protected-resource binding": 'resource == expected' in s,
    "exact issuer binding": "validateMetadataIssuer(expectedIssuer, issuer)" in s,
    "PKCE S256 required": '"S256" in challengeMethods' in s,
    "authorization-code grant validated": '"authorization_code" in grantTypes' in s,
    "public-client auth method required": '"none" in tokenAuthMethods' in s,
    "response issuer capability captured": "authorizationResponseIssuerParameterSupported" in s,
    "CIMD metadata support parsed": "client_id_metadata_document_supported" in s,
    "discovery tests cover issuer and resource": "rejectsIssuerMismatch" in t and "rejectsResourceIdentifierMismatch" in t,
    "discovery tests cover redirect and size limits": "rejectsCrossOriginMetadataRedirect" in t and "rejectsOversizedMetadataDocument" in t,
    "DCR is opt-in only": "allowLegacyDynamicRegistration: Boolean = false" in p,
    "DCR opt-in regression test": "legacyDcrIsDisabledUnlessExplicitlyEnabled" in pt,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build261 validation failed: " + ", ".join(failed))
print("Build261 validation passed.")

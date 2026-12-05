#!/usr/bin/env python3
"""Build262 Penpot OAuth callback, token exchange and encrypted-storage checks."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app"
data = main / "data"
tests = root / "app/src/test/java/com/aetherai/app/data"
manifest = root / "app/src/main/AndroidManifest.xml"
activity = main / "MainActivity.kt"
files = [
    data / "PenpotOAuthEncryptedStore.kt",
    data / "PenpotOAuthTokenClient.kt",
    data / "PenpotOAuthFlowBuilder.kt",
    tests / "PenpotOAuthSecurityTest.kt",
    tests / "PenpotOAuthFlowBuilderTest.kt",
]
for path in [gradle, manifest, activity, *files]:
    if not path.is_file():
        raise SystemExit("Build262 required file missing: " + str(path))

g, m, a = gradle.read_text(), manifest.read_text(), activity.read_text()
vault = files[0].read_text()
client = files[1].read_text()
builder = files[2].read_text()
checks = {
    "versionCode 262": "versionCode = 262" in g,
    "versionName 1.10.216": 'versionName = "1.10.216"' in g,
    "public CIMD URL pinned": "penpot-cimd-v3/oauth/penpot-client-metadata.json" in vault,
    "reverse-domain callback": 'com.aetherai.app://oauth/callback' in vault,
    "separate Android callback intent filter": 'android:scheme="com.aetherai.app" android:host="oauth" android:path="/callback"' in m,
    "existing OpenRouter intent filter preserved": 'android:scheme="aetherai" android:host="oauth"' in m,
    "both callback schemes captured": 'it.scheme == "aetherai"' in a and 'it.scheme == "com.aetherai.app"' in a,
    "Penpot callback consumes encrypted pending state": "secureStore.consumePending(uri.toString())" in a,
    "owner gate protects Penpot callback": "isPenpotCallback && !ownerDataGate.canAccessOwnerData()" in a,
    "owner-triggered Penpot authorization UI": "Connect Penpot (OAuth)" in a,
    "guest/locked mode hides linked-account state": "val canAccessPenpot = ownerDataGate.canAccessOwnerData()" in a and "if (canAccessPenpot && penpotStore.hasStoredToken())" in a,
    "guest/locked mode hides Penpot OAuth status": "if (canAccessPenpot) {" in a and "oauthStatusBanner?.let" in a,
    "global OAuth status cleared outside owner mode": "if (!ownerDataGate.canAccessOwnerData()) oauthStatusBanner = null" in a,
    "CIMD and PKCE builder": "clientIdMetadataDocumentSupported" in builder and "createPkceRequest" in builder,
    "authorization and token endpoints issuer-bound": "isSameOrigin(server.authorizationEndpoint, server.issuer)" in builder,
    "fixed Penpot issuer bound": "PenpotOAuthClientMetadata.ISSUER" in vault,
    "pending state encrypted with distinct purpose": '"mcp_oauth_pending_v1"' in vault,
    "token encrypted with separate purpose": '"mcp_oauth_tokens_v1"' in vault,
    "pending callback consumed before validation": "remove(PENDING_KEY).commit()" in vault,
    "encrypted storage read-back verification": "read-back verification" in vault,
    "token exchange has no client secret": 'add("client_secret"' not in client and 'header("Authorization"' not in client,
    "token exchange includes PKCE and resource": 'add("code_verifier"' in client and 'add("resource"' in client,
    "token response scope and type validated": 'equals("Bearer"' in client and '"mcp"' in client,
    "design-tab authorization kept separate": "design-tab connection is a separate step" in a,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build262 validation failed: " + ", ".join(failed))
print("Build262 validation passed.")

#!/usr/bin/env python3
"""Build262: Penpot CIMD PKCE callback, token exchange and encrypted vault."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app"
data = main / "data"
tests = root / "app/src/test/java/com/aetherai/app/data"
manifest = root / "app/src/main/AndroidManifest.xml"
activity = main / "MainActivity.kt"
for path in (gradle, data, tests, manifest, activity):
    if not path.exists():
        raise SystemExit("Build262 required path missing: " + str(path))

g = gradle.read_text()
if 'versionCode = 262' in g and 'versionName = "1.10.216"' in g:
    print("Build262 already applied.")
    raise SystemExit(0)
if 'versionCode = 261' not in g or 'versionName = "1.10.215"' not in g:
    raise SystemExit("Build262 requires Build261 baseline (1.10.215 / 261).")

for name, target in [
    ("PenpotOAuthEncryptedStore.kt", data / "PenpotOAuthEncryptedStore.kt"),
    ("PenpotOAuthTokenClient.kt", data / "PenpotOAuthTokenClient.kt"),
    ("PenpotOAuthFlowBuilder.kt", data / "PenpotOAuthFlowBuilder.kt"),
    ("PenpotOAuthSecurityTest.kt", tests / "PenpotOAuthSecurityTest.kt"),
    ("PenpotOAuthFlowBuilderTest.kt", tests / "PenpotOAuthFlowBuilderTest.kt"),
]:
    source = repo / "ci/overlays/build262" / name
    if not source.is_file():
        raise SystemExit("Build262 overlay missing: " + str(source))
    shutil.copyfile(source, target)

old_filter = """            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="aetherai" android:host="oauth" android:pathPrefix="/callback" />
            </intent-filter>"""
new_filter = old_filter + """
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="com.aetherai.app" android:host="oauth" android:path="/callback" />
            </intent-filter>"""
manifest_text = manifest.read_text()
if new_filter not in manifest_text:
    if old_filter not in manifest_text:
        raise SystemExit("Build262 could not find existing OpenRouter callback filter.")
    manifest.write_text(manifest_text.replace(old_filter, new_filter, 1))

old_new_intent = 'intent.data?.takeIf { it.scheme == "aetherai" && it.host == "oauth" }?.let { uri ->'
new_new_intent = """intent.data?.takeIf {
            (it.scheme == "aetherai" && it.host == "oauth" && it.path == "/callback") ||
                (it.scheme == "com.aetherai.app" && it.host == "oauth" && it.path == "/callback")
        }?.let { uri ->"""
old_create_intent = 'intent?.data?.takeIf { it.scheme == "aetherai" && it.host == "oauth" }?.let { uri ->'
new_create_intent = """intent?.data?.takeIf {
            (it.scheme == "aetherai" && it.host == "oauth" && it.path == "/callback") ||
                (it.scheme == "com.aetherai.app" && it.host == "oauth" && it.path == "/callback")
        }?.let { uri ->"""
activity_text = activity.read_text()
if activity_text.count(old_new_intent) == 1 and activity_text.count(old_create_intent) == 1:
    activity_text = activity_text.replace(old_new_intent, new_new_intent, 1)
    activity_text = activity_text.replace(old_create_intent, new_create_intent, 1)
elif activity_text.count(new_new_intent) != 1 or activity_text.count(new_create_intent) != 1:
    raise SystemExit("Build262 expected one onCreate and one onNewIntent callback capture site.")

start = activity_text.find("    LaunchedEffect(oauthCallbackUri) {")
end = activity_text.find("    val cameraPrefs", start)
if start < 0 or end < 0:
    raise SystemExit("Build262 could not locate the OAuth callback effect.")
new_effect = """    LaunchedEffect(oauthCallbackUri, ownerDataGate.canAccessOwnerData()) {
        val uri = oauthCallbackUri ?: return@LaunchedEffect
        val isPenpotCallback = uri.scheme == "com.aetherai.app" &&
            uri.host == "oauth" && uri.path == "/callback"
        if (isPenpotCallback && !ownerDataGate.canAccessOwnerData()) {
            oauthStatusBanner = "Unlock NOUS owner mode to complete Penpot sign-in."
            return@LaunchedEffect
        }
        onConsumeOAuthCallback()
        if (isPenpotCallback) {
            oauthStatusBanner = "Validating Penpot OAuth callback and issuer…"
            val secureStore = PenpotOAuthEncryptedStore(context)
            when (val callback = secureStore.consumePending(uri.toString())) {
                is PenpotOAuthCallbackResult.Accepted -> {
                    oauthStatusBanner = "Exchanging Penpot authorization code securely…"
                    PenpotOAuthTokenClient().exchange(callback.authorization).onSuccess { token ->
                        runCatching {
                            secureStore.saveToken(
                                token,
                                callback.authorization.pending.issuer,
                                callback.authorization.pending.resource
                            )
                        }.onSuccess {
                            oauthStatusBanner = "Penpot account authorization saved securely. Open a Penpot design file and choose MCP → Connect; design-tab connection is a separate step."
                            showSettings = true
                        }.onFailure { err ->
                            oauthStatusBanner = err.message ?: "Penpot token could not be stored securely."
                            showSettings = true
                        }
                    }.onFailure { err ->
                        oauthStatusBanner = err.message ?: "Penpot token exchange failed."
                        showSettings = true
                    }
                }
                is PenpotOAuthCallbackResult.Rejected -> {
                    oauthStatusBanner = "Penpot sign-in rejected: " + callback.reason
                    showSettings = true
                }
            }
        } else {
            val code = uri.getQueryParameter("code").orEmpty()
            val returnedState = uri.getQueryParameter("state")
            val session = pendingOAuthSession
            if (session != null && !ProviderAccountLinker.validateOAuthState(returnedState, session)) {
                pendingOAuthSession = null
                oauthStatusBanner = "OAuth state mismatch rejected for security. Please start sign-in again."
                showSettings = true
            } else if (code.isNotBlank() && session != null && session.providerId == "openrouter") {
                oauthStatusBanner = "Completing OpenRouter OAuth PKCE sign-in…"
                val exchangeResult = ProviderAccountLinker.exchangeOpenRouterPkceCode(code, session.codeVerifier)
                exchangeResult.onSuccess { mintedKey ->
                    val updatedKeys = providerKeys + ("openrouter" to mintedKey)
                    val acct = LinkedProviderAccount(
                        providerId = "openrouter",
                        accountLabel = "OpenRouter OAuth Session",
                        identityBadge = IdentityBadge.GOOGLE,
                        authMethod = "OAuth PKCE",
                        linkedAtMillis = System.currentTimeMillis()
                    )
                    val updatedLinks = linkedAccounts + ("openrouter" to acct)
                    providerKeys = updatedKeys
                    linkedAccounts = updatedLinks
                    pendingOAuthSession = null
                    oauthStatusBanner = "OpenRouter signed in via OAuth PKCE and key saved."
                    showSettings = true
                    onSaveSettings(
                        selectedProvider,
                        updatedKeys,
                        updatedLinks,
                        providerModels,
                        customEndpointUrl,
                        upgradeServiceUrl,
                        instructions,
                        webSearch,
                        freeOnlyMode,
                        automaticFallback,
                        allowPaidApi,
                        fallbackOrder
                    )
                }.onFailure { err ->
                    pendingOAuthSession = null
                    oauthStatusBanner = err.message ?: "OAuth sign-in failed."
                    showSettings = true
                }
            } else if (code.isNotBlank()) {
                oauthStatusBanner = "Received OAuth authorization code, but no active PKCE session matched. Retry sign-in from Settings."
                showSettings = true
            }
        }
    }
"""
activity_text = activity_text[:start] + new_effect + activity_text[end:]
activity_text = activity_text.replace(
    "    val cameraPrefs",
    """    LaunchedEffect(ownerDataGate.canAccessOwnerData()) {
        if (!ownerDataGate.canAccessOwnerData()) oauthStatusBanner = null
    }

    val cameraPrefs""",
    1
)

imports = [
    "import com.aetherai.app.data.PenpotOAuthEncryptedStore",
    "import com.aetherai.app.data.PenpotOAuthTokenClient",
    "import com.aetherai.app.data.PenpotOAuthFlowBuilder",
    "import com.aetherai.app.data.McpOAuthMetadataDiscovery",
    "import com.aetherai.app.data.PenpotOAuthClientMetadata",
    "import com.aetherai.app.data.PenpotOAuthCallbackResult",
]
for item in imports:
    if item not in activity_text:
        anchor = "import com.aetherai.app.data.ProviderAccountLinker"
        if anchor not in activity_text:
            raise SystemExit("Build262 could not find MainActivity import anchor.")
        activity_text = activity_text.replace(anchor, anchor + "\n" + item, 1)

ui_marker = '                    Text("1. Workflow & Skill Packs ('
if ui_marker not in activity_text:
    raise SystemExit("Build262 could not find Skill Pack dialog insertion point.")
ui = """                    val penpotStore = remember { PenpotOAuthEncryptedStore(context) }
                    val canAccessPenpot = ownerDataGate.canAccessOwnerData()
                    if (canAccessPenpot) {
                        oauthStatusBanner?.let { status ->
                            Text(status, color = Cyan, fontSize = 11.sp)
                        }
                    }
                    Text(
                        if (!canAccessPenpot) "Unlock owner mode to manage Penpot authorization."
                        else if (penpotStore.hasStoredToken()) "Penpot account authorization: saved securely"
                        else "Penpot account authorization: not connected",
                        color = if (canAccessPenpot && penpotStore.hasStoredToken()) Cyan else Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(
                        onClick = {
                            if (!ownerDataGate.canAccessOwnerData()) {
                                packStatusMsg = "Unlock owner mode before connecting a personal Penpot account."
                            } else {
                                packStatusMsg = "Discovering Penpot OAuth capabilities…"
                                scope.launch {
                                    runCatching {
                                        val discovery = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            McpOAuthMetadataDiscovery().discover(
                                                PenpotOAuthClientMetadata.RESOURCE,
                                                PenpotOAuthClientMetadata.RESOURCE_METADATA_URL
                                            )
                                        }
                                        val prepared = PenpotOAuthFlowBuilder.prepare(discovery)
                                        penpotStore.savePending(prepared.pending)
                                        ProviderAccountLinker.launchCustomTab(context, Uri.parse(prepared.authorizationUrl))
                                    }.onSuccess {
                                        packStatusMsg = "Penpot sign-in opened. Review the NOUS client and approve only if you want to authorize this app."
                                    }.onFailure { err ->
                                        packStatusMsg = err.message ?: "Could not start Penpot sign-in."
                                    }
                                }
                            }
                        },
                        enabled = canAccessPenpot,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (canAccessPenpot && penpotStore.hasStoredToken()) "Reconnect Penpot" else "Connect Penpot (OAuth)", color = Cyan, fontSize = 11.sp)
                    }
                    if (canAccessPenpot && penpotStore.hasStoredToken()) {
                        OutlinedButton(
                            onClick = {
                                penpotStore.clearToken()
                                packStatusMsg = "Local Penpot token removed from NOUS secure storage. Revoke the authorization separately in Penpot if needed."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Remove local Penpot token", color = Color(0xFFFF8A80), fontSize = 11.sp)
                        }
                    }
                    Text(
                        "Account authorization does not connect a design file. Open a Penpot file and choose MCP → Connect before NOUS can inspect that tab.",
                        color = Muted,
                        fontSize = 10.sp
                    )

"""
if "Connect Penpot (OAuth)" not in activity_text:
    activity_text = activity_text.replace(ui_marker, ui + ui_marker, 1)

activity.write_text(activity_text)
g = g.replace("versionCode = 261", "versionCode = 262", 1)
g = g.replace('versionName = "1.10.215"', 'versionName = "1.10.216"', 1)
gradle.write_text(g)
print("Build262 Penpot OAuth callback, token exchange and encrypted vault applied.")

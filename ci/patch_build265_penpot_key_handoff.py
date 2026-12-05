#!/usr/bin/env python3
"""Build265: add owner-gated, short-lived Penpot MCP key handoff."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
store = root / "app/src/main/java/com/aetherai/app/data/PenpotOAuthEncryptedStore.kt"
helper = root / "app/src/main/java/com/aetherai/app/data/PenpotMcpClipboard.kt"
test = root / "app/src/test/java/com/aetherai/app/data/PenpotMcpClipboardTest.kt"
helper_overlay = Path(__file__).resolve().parent / "overlays/build265/PenpotMcpClipboard.kt"
test_overlay = Path(__file__).resolve().parent / "overlays/build265/PenpotMcpClipboardTest.kt"
for path in (gradle, main, store, helper_overlay, test_overlay):
    if not path.is_file():
        raise SystemExit("Build265 required file missing: " + str(path))

shutil.copyfile(helper_overlay, helper)
shutil.copyfile(test_overlay, test)

g = gradle.read_text()
if "versionCode = 265" not in g:
    if "versionCode = 264" not in g or 'versionName = "1.10.218"' not in g:
        raise SystemExit("Build265 expected the verified Build264 version baseline.")
    g = g.replace("versionCode = 264", "versionCode = 265", 1)
    g = g.replace('versionName = "1.10.218"', 'versionName = "1.10.219"', 1)
gradle.write_text(g)

s = store.read_text()
if "PLUGIN_MANIFEST_URL" not in s:
    anchor = '    const val RESOURCE_METADATA_URL = "https://design.penpot.app/api/mcp/oauth/resource"'
    addition = anchor + '\n    const val PLUGIN_MANIFEST_URL = "https://rjmjr69.github.io/Nous/manifest.json"'
    if anchor not in s:
        raise SystemExit("Build265 could not find Penpot metadata URL anchor.")
    s = s.replace(anchor, addition, 1)
store.write_text(s)

s = main.read_text()
if "import com.aetherai.app.data.PenpotMcpClipboard" not in s:
    anchor = "import com.aetherai.app.data.PenpotOAuthEncryptedStore"
    if anchor not in s:
        raise SystemExit("Build265 could not find Penpot store import.")
    s = s.replace(anchor, anchor + "\nimport com.aetherai.app.data.PenpotMcpClipboard", 1)

if "showPenpotKeyCopyDialog" not in s:
    anchor = '    var showSettings by remember { mutableStateOf(false) }'
    if anchor not in s:
        raise SystemExit("Build265 could not find settings state anchor.")
    s = s.replace(anchor, anchor + '\n    var showPenpotKeyCopyDialog by remember { mutableStateOf(false) }', 1)

# Clear the sensitive clipboard item when owner access closes or guest mode is entered.
s = s.replace(
    '''    LaunchedEffect(ownerDataGate.canAccessOwnerData()) {
        if (!ownerDataGate.canAccessOwnerData()) oauthStatusBanner = null
    }''',
    '''    LaunchedEffect(ownerDataGate.canAccessOwnerData()) {
        if (!ownerDataGate.canAccessOwnerData()) {
            oauthStatusBanner = null
            PenpotMcpClipboard.clearIfOwned(context)
        }
    }''',
    1
)

# Add an explicit, owner-gated copy action before the existing local-token removal button.
if "Copy MCP key for read-only plugin" not in s:
    anchor = '''                    if (canAccessPenpot && penpotStore.hasStoredToken()) {
                        OutlinedButton(
                            onClick = {
                                penpotStore.clearToken()'''
    addition = '''                    if (canAccessPenpot && penpotStore.hasStoredToken()) {
                        OutlinedButton(
                            onClick = { showPenpotKeyCopyDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Copy MCP key for read-only plugin", color = Cyan, fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                penpotStore.clearToken()'''
    if anchor not in s:
        raise SystemExit("Build265 could not find local token removal button anchor.")
    s = s.replace(anchor, addition, 1)

# Copy the public manifest URL without exposing the secret.
if "Copy read-only plugin install URL" not in s:
    anchor = '''                    Text(
                        "Account authorization does not connect a design file. Open a Penpot file and choose MCP → Connect before NOUS can inspect that tab.",'''
    addition = '''                    if (canAccessPenpot) {
                        OutlinedButton(
                            onClick = {
                                copyText(PenpotOAuthClientMetadata.PLUGIN_MANIFEST_URL)
                                packStatusMsg = "Copied the NOUS Penpot Read-Only Bridge manifest URL."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Copy read-only plugin install URL", color = Cyan, fontSize = 11.sp)
                        }
                    }
                    Text(
                        "Install the NOUS Penpot Read-Only Bridge from the copied manifest URL. First-time setup requires GitHub Pages enabled for the NOUS repository (Settings → Pages → Source: GitHub Actions). Paste the copied MCP key into its password field, connect, and keep the plugin UI and Penpot tab open.",'''
    if anchor not in s:
        raise SystemExit("Build265 could not find Penpot connection instructions anchor.")
    s = s.replace(anchor, addition, 1)

# Warn against the privileged integrated plugin.
if "official integrated Penpot MCP plugin" not in s:
    anchor = '''                    Text("Penpot design tabs", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)'''
    warning = '''                    Text(
                        "Security: use the NOUS Read-Only Bridge only. Penpot's official integrated MCP plugin requests global project/team management and delete permissions in addition to write access.",
                        color = Color(0xFFFFB86B),
                        fontSize = 10.sp
                    )
                    Text("Penpot design tabs", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)'''
    if anchor not in s:
        raise SystemExit("Build265 could not find Penpot tab section anchor.")
    s = s.replace(anchor, warning, 1)

# Confirmation dialog: key is read only after an explicit tap, never displayed or logged.
if "Copy Penpot MCP key?" not in s:
    anchor = '''                    Text("Penpot design tabs", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)'''
    dialog = '''                    if (showPenpotKeyCopyDialog) {
                        AlertDialog(
                            onDismissRequest = { showPenpotKeyCopyDialog = false },
                            title = { Text("Copy Penpot MCP key?") },
                            text = {
                                Text(
                                    "This copies the encrypted-stored Penpot bearer key to Android's clipboard so you can paste it into the NOUS Read-Only Bridge. The key is not shown or logged. NOUS marks it sensitive on supported Android versions and attempts to clear it after 60 seconds. Anyone with clipboard access could read it while present. Do not paste it into chat or the official integrated plugin."
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    showPenpotKeyCopyDialog = false
                                    if (!ownerDataGate.canAccessOwnerData()) {
                                        packStatusMsg = "Owner access closed; the Penpot key was not copied."
                                    } else {
                                        val token = penpotStore.loadToken(
                                            PenpotOAuthClientMetadata.ISSUER,
                                            PenpotOAuthClientMetadata.RESOURCE
                                        )?.accessToken
                                        if (token.isNullOrBlank()) {
                                            packStatusMsg = "No valid Penpot key is available. Reconnect Penpot first."
                                        } else if (!ownerDataGate.canAccessOwnerData()) {
                                            packStatusMsg = "Owner access closed; the Penpot key was not copied."
                                        } else if (PenpotMcpClipboard.copy(context, token)) {
                                            packStatusMsg = "Penpot MCP key copied. Paste it into the NOUS Read-Only Bridge within 60 seconds."
                                        } else {
                                            packStatusMsg = "Clipboard unavailable; the Penpot key was not copied."
                                        }
                                    }
                                }) {
                                    Text("Copy key")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showPenpotKeyCopyDialog = false }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                    Text("Penpot design tabs", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)'''
    if anchor not in s:
        raise SystemExit("Build265 could not find Penpot tab dialog insertion anchor.")
    s = s.replace(anchor, dialog, 1)

main.write_text(s)
print("Build265 Penpot key handoff applied.")

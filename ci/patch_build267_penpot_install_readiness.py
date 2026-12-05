#!/usr/bin/env python3
"""Build267: add an owner-triggered, pinned Penpot bridge install-readiness check."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
checker = root / "app/src/main/java/com/aetherai/app/data/PenpotBridgeManifestChecker.kt"
test = root / "app/src/test/java/com/aetherai/app/data/PenpotBridgeManifestCheckerTest.kt"
checker_overlay = repo / "ci/overlays/build267/PenpotBridgeManifestChecker.kt"
test_overlay = repo / "ci/overlays/build267/PenpotBridgeManifestCheckerTest.kt"

for path in (gradle, main, checker_overlay, test_overlay):
    if not path.is_file():
        raise SystemExit("Build267 required file missing: " + str(path))

shutil.copyfile(checker_overlay, checker)
shutil.copyfile(test_overlay, test)

store = root / "app/src/main/java/com/aetherai/app/data/PenpotOAuthEncryptedStore.kt"
if not store.is_file():
    raise SystemExit("Build267 could not find the Penpot OAuth metadata store.")
store_text = store.read_text()
old_manifest_url = "https://rjmjr69.github.io/Nous/manifest.json"
new_manifest_url = "https://raw.githubusercontent.com/rjmjr69/Nous/b743058ca4bb4d470ac3265687bac614a3337c37/penpot-readonly-plugin/dist/manifest.json"
if old_manifest_url in store_text:
    store_text = store_text.replace(old_manifest_url, new_manifest_url, 1)
elif new_manifest_url not in store_text:
    raise SystemExit("Build267 could not find the expected Penpot manifest URL constant.")
store.write_text(store_text)

g = gradle.read_text()
if "versionCode = 267" not in g:
    if "versionCode = 266" not in g or 'versionName = "1.10.220"' not in g:
        raise SystemExit("Build267 requires the Build266 version baseline.")
    g = g.replace("versionCode = 266", "versionCode = 267", 1)
    g = g.replace('versionName = "1.10.220"', 'versionName = "1.10.221"', 1)
    gradle.write_text(g)

s = main.read_text()
if "import com.aetherai.app.data.PenpotBridgeManifestChecker" not in s:
    anchor = "import com.aetherai.app.data.PenpotMcpClipboard"
    if anchor not in s:
        raise SystemExit("Build267 could not find Penpot clipboard import anchor.")
    s = s.replace(anchor, anchor + "\nimport com.aetherai.app.data.PenpotBridgeManifestChecker", 1)

if "penpotBridgeCheckLoading" not in s:
    anchor = "    var showPenpotKeyCopyDialog by remember { mutableStateOf(false) }"
    state = anchor + """
    var penpotBridgeCheckLoading by remember { mutableStateOf(false) }
    var penpotBridgeCheckResult by remember { mutableStateOf<PenpotBridgeManifestChecker.CheckResult?>(null) }"""
    if anchor not in s:
        raise SystemExit("Build267 could not find Penpot dialog state anchor.")
    s = s.replace(anchor, state, 1)

old = '''                    if (canAccessPenpot) {
                        OutlinedButton(
                            onClick = {
                                copyText(PenpotOAuthClientMetadata.PLUGIN_MANIFEST_URL)
                                packStatusMsg = "Copied the NOUS Penpot Read-Only Bridge manifest URL."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Copy read-only plugin install URL", color = Cyan, fontSize = 11.sp)
                        }
                    }'''
new = '''                    if (canAccessPenpot) {
                        OutlinedButton(
                            onClick = {
                                copyText(PenpotOAuthClientMetadata.PLUGIN_MANIFEST_URL)
                                packStatusMsg = "Copied the NOUS Penpot Read-Only Bridge manifest URL."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Copy read-only plugin install URL", color = Cyan, fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                if (!ownerDataGate.canAccessOwnerData()) {
                                    packStatusMsg = "Unlock owner mode before checking Penpot bridge availability."
                                } else {
                                    penpotBridgeCheckLoading = true
                                    scope.launch {
                                        val checked = PenpotBridgeManifestChecker.check()
                                        if (ownerDataGate.canAccessOwnerData()) {
                                            penpotBridgeCheckResult = checked
                                            packStatusMsg = checked.message
                                        }
                                        penpotBridgeCheckLoading = false
                                    }
                                }
                            },
                            enabled = canAccessPenpot && !penpotBridgeCheckLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (penpotBridgeCheckLoading) "Checking bridge availability…" else "Check plugin install readiness",
                                color = Cyan,
                                fontSize = 11.sp
                            )
                        }
                        penpotBridgeCheckResult?.let { checked ->
                            Text(
                                "Bridge status: " + checked.state.name,
                                color = if (checked.state == PenpotBridgeManifestChecker.State.AVAILABLE) Cyan else Color(0xFFFFB86B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(checked.message, color = Muted, fontSize = 10.sp)
                        }
                    }'''
if old in s:
    s = s.replace(old, new, 1)
elif "Check plugin install readiness" not in s:
    raise SystemExit("Build267 could not find plugin manifest URL button insertion point.")

main.write_text(s)
print("Build267 Penpot install-readiness check applied.")

from pathlib import Path
import sys

root = Path(sys.argv[1])
main = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
s = main.read_text()

def once(old, new, label):
    global s
    count = s.count(old)
    if count == 1:
        s = s.replace(old, new, 1)
        print("Applied:", label)
    elif count == 0 and new in s:
        print("Already applied:", label)
    else:
        raise SystemExit(f"Expected exactly one insertion point for {label}; found {count}")

once(
'''    var showVaultBackupDialog by showVaultBackupDialogState''',
'''    var showVaultBackupDialog by showVaultBackupDialogState
    var firstLaunchRestoreRequested by remember { mutableStateOf(false) }''',
"first-launch restore state"
)

once(
'''                vaultPendingRestoreJson = raw
                if (JSONObject(raw).optString("format") == "nous-workspace-bundle-v1") {''',
'''                vaultPendingRestoreJson = raw
                if (firstLaunchRestoreRequested) {
                    showVaultBackupDialog = true
                    firstLaunchRestoreRequested = false
                }
                if (JSONObject(raw).optString("format") == "nous-workspace-bundle-v1") {''',
"open restore dialog after file selection"
)

once(
'''                vaultStatusMsg = it.message ?: "Could not read selected backup file."
            }
        }
    }''',
'''                firstLaunchRestoreRequested = false
                vaultStatusMsg = it.message ?: "Could not read selected backup file."
            }
        } else {
            firstLaunchRestoreRequested = false
        }
    }''',
"cancel file picker safely"
)

once(
'''                            showFirstLaunchKeyPrompt = false
                            vaultStatusMsg = null
                            showVaultBackupDialog = true
                            importVaultLauncher.launch(arrayOf("application/json", "*/*"))''',
'''                            showFirstLaunchKeyPrompt = false
                            vaultStatusMsg = null
                            firstLaunchRestoreRequested = true
                            importVaultLauncher.launch(arrayOf("application/json", "*/*"))''',
"defer first-launch dialog until file is selected"
)

main.write_text(s)

gradle = root / "app/build.gradle.kts"
g = gradle.read_text()
if 'versionCode = 199' in g:
    g = g.replace('versionCode = 199', 'versionCode = 200', 1)
if 'versionName = "1.10.153"' in g:
    g = g.replace('versionName = "1.10.153"', 'versionName = "1.10.154"', 1)
if 'versionCode = 200' not in g or 'versionName = "1.10.154"' not in g:
    raise SystemExit("Could not verify Build200 version metadata.")
gradle.write_text(g)
print("Build200 version metadata set to 1.10.154 (200).")

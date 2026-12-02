from pathlib import Path
import re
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
code_matches = list(re.finditer(r'(?m)^\\s*versionCode\\s*=\\s*(\\d+)\\s*$', g))
name_matches = list(re.finditer(r'(?m)^\\s*versionName\\s*=\\s*"([^"]+)"\\s*$', g))
if len(code_matches) != 1 or len(name_matches) != 1:
    raise SystemExit(
        f"Expected one versionCode and one versionName in {gradle}; "
        f"found {len(code_matches)} and {len(name_matches)}."
    )

current_code = int(code_matches[0].group(1))
current_name = name_matches[0].group(1)
if current_code > 200:
    raise SystemExit(f"Refusing to downgrade versionCode {current_code} to 200.")
if current_code == 200 and current_name != "1.10.154":
    raise SystemExit(f"Build200 versionCode exists with unexpected versionName {current_name!r}.")
if current_code < 200:
    g = g[:code_matches[0].start(1)] + "200" + g[code_matches[0].end(1):]
    # Re-scan after the first replacement so offsets remain correct.
    name_matches = list(re.finditer(r'(?m)^\\s*versionName\\s*=\\s*"([^"]+)"\\s*$', g))
    if len(name_matches) != 1:
        raise SystemExit("Could not uniquely locate versionName after versionCode update.")
    g = g[:name_matches[0].start(1)] + "1.10.154" + g[name_matches[0].end(1):]
elif current_name != "1.10.154":
    g = g[:name_matches[0].start(1)] + "1.10.154" + g[name_matches[0].end(1):]

gradle.write_text(g)
verified = gradle.read_text()
if not re.search(r'(?m)^\\s*versionCode\\s*=\\s*200\\s*$', verified):
    raise SystemExit("Build200 versionCode verification failed.")
if not re.search(r'(?m)^\\s*versionName\\s*=\\s*"1\\.10\\.154"\\s*$', verified):
    raise SystemExit("Build200 versionName verification failed.")
print(f"Build200 version metadata set and verified (1.10.154 / 200; source was {current_name} / {current_code}).")

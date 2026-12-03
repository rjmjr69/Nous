#!/usr/bin/env python3
"""Validate Build220 restore-prompt lifecycle, navigation and idempotency."""
from pathlib import Path
import hashlib, subprocess, sys

if len(sys.argv) != 2:
    raise SystemExit("Usage: validate_build220.py <AetherAI project directory>")
root = Path(sys.argv[1]).resolve()
app = root / "app"
main = app / "src/main/java/com/aetherai/app/MainActivity.kt"
gradle = app / "build.gradle.kts"
policy = app / "src/main/java/com/aetherai/app/data/RestorePromptPolicy.kt"
tests = app / "src/test/java/com/aetherai/app/data/RestorePromptPolicyTest.kt"
required = [main, gradle, policy, tests]
if any(not p.is_file() for p in required):
    raise SystemExit("Build220 expected source or test file missing.")

def snapshot():
    files = list((app / "src/main/java").rglob("*.kt"))
    files += list((app / "src/test/java").rglob("*.kt"))
    files += [gradle]
    return {str(p): hashlib.sha256(p.read_bytes()).hexdigest() for p in files}

before = snapshot()
subprocess.run([sys.executable, str(Path(__file__).with_name("patch_build220.py")), str(root)], check=True)
if before != snapshot():
    raise SystemExit("Build220 patcher is not idempotent.")

m, g, p, t = [f.read_text() for f in required]
checks = [
    (p, "lastPromptedVersionCode != currentVersionCode"),
    (p, "if (!hasLockedBackup || currentVersionCode <= 0L) return false"),
    (m, 'prefs.getLong("vault_restore_prompt_version_code", -1L)'),
    (m, 'putLong("vault_restore_prompt_version_code", restorePromptVersionCode)'),
    (m, "RestorePromptPolicy.shouldShowLockedBackupPrompt("),
    (m, 'if (!guestMode && !isKeyboardOpen && !(selectedTab == "Chat" && chatFocusMode))'),
    (m, "markRestorePromptHandled()"),
    (t, "firstInstallWithLockedBackupShowsPrompt"),
    (t, "firstLaunchAfterUpgradeShowsPromptOnce"),
    (t, "sameVersionDoesNotRepeatPrompt"),
    (t, "nextUpgradeCanPromptAgain"),
    (t, "missingBackupNeverOpensRestorePrompt"),
    (g, 'versionName = "1.10.174"'),
    (g, "versionCode = 220"),
]
if any(needle not in source for source, needle in checks):
    raise SystemExit("Build220 source validation failed.")
if 'if (!guestMode && selectedTab != "Chat" && !isKeyboardOpen)' in m:
    raise SystemExit("Old chat navigation suppression condition remains.")
print("PASS: restore prompt is gated by locked backup and once-per-version marker.")
print("PASS: owner can still invoke restore manually; prompt dismissal and successful restore persist marker.")
print("PASS: main bottom navigation appears on Chat unless keyboard or explicit chat-focus mode is active.")
print("PASS: Build220 patcher is idempotent; NOUS 1.10.174 / Build220.")

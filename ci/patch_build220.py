#!/usr/bin/env python3
"""Build220: one-time-per-version restore prompt and persistent main navigation."""
from pathlib import Path
import sys

if len(sys.argv) != 2:
    raise SystemExit("Usage: patch_build220.py <AetherAI project directory>")
root = Path(sys.argv[1]).resolve()
app = root / "app"
main = app / "src/main/java/com/aetherai/app/MainActivity.kt"
gradle = app / "build.gradle.kts"
policy_file = app / "src/main/java/com/aetherai/app/data/RestorePromptPolicy.kt"
test_file = app / "src/test/java/com/aetherai/app/data/RestorePromptPolicyTest.kt"
for f in (main, gradle):
    if not f.is_file():
        raise SystemExit(f"Missing Build220 input: {f}")

def replace_once(source, old, new, label):
    if new in source:
        return source
    if old not in source:
        raise SystemExit(f"Missing {label}; refusing to guess.")
    return source.replace(old, new, 1)

policy = '''package com.aetherai.app.data

/**
 * Shows a discovered locked backup only once per installed app version.
 * A missing version marker covers both a fresh install and the first launch
 * after upgrading from a build that did not persist this marker.
 */
internal object RestorePromptPolicy {
    fun shouldShowLockedBackupPrompt(
        hasLockedBackup: Boolean,
        currentVersionCode: Long,
        lastPromptedVersionCode: Long
    ): Boolean {
        if (!hasLockedBackup || currentVersionCode <= 0L) return false
        return lastPromptedVersionCode != currentVersionCode
    }
}
'''
if policy_file.exists() and policy_file.read_text() != policy:
    raise SystemExit("Unexpected existing RestorePromptPolicy.kt.")
policy_file.write_text(policy)

tests = '''package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestorePromptPolicyTest {
    @Test fun firstInstallWithLockedBackupShowsPrompt() {
        assertTrue(RestorePromptPolicy.shouldShowLockedBackupPrompt(true, 220L, -1L))
    }

    @Test fun firstLaunchAfterUpgradeShowsPromptOnce() {
        assertTrue(RestorePromptPolicy.shouldShowLockedBackupPrompt(true, 220L, 219L))
    }

    @Test fun sameVersionDoesNotRepeatPrompt() {
        assertFalse(RestorePromptPolicy.shouldShowLockedBackupPrompt(true, 220L, 220L))
    }

    @Test fun nextUpgradeCanPromptAgain() {
        assertTrue(RestorePromptPolicy.shouldShowLockedBackupPrompt(true, 221L, 220L))
    }

    @Test fun missingBackupNeverOpensRestorePrompt() {
        assertFalse(RestorePromptPolicy.shouldShowLockedBackupPrompt(false, 220L, -1L))
    }

    @Test fun invalidVersionFailsClosed() {
        assertFalse(RestorePromptPolicy.shouldShowLockedBackupPrompt(true, 0L, -1L))
    }
}
'''
if test_file.exists() and test_file.read_text() != tests:
    raise SystemExit("Unexpected existing RestorePromptPolicyTest.kt.")
test_file.write_text(tests)

s = main.read_text()
s = replace_once(
    s,
    '    val showVaultBackupDialogState = remember { mutableStateOf(!initialLockedVaultJson.isNullOrBlank()) }\n',
    '''    val restorePromptVersionCode = remember(context) {
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionCode.toLong()
        }.getOrDefault(-1L)
    }
    val lastRestorePromptVersionCode = prefs.getLong("vault_restore_prompt_version_code", -1L)
    val showVaultBackupDialogState = remember(
        initialLockedVaultJson, restorePromptVersionCode, lastRestorePromptVersionCode
    ) {
        mutableStateOf(
            com.aetherai.app.data.RestorePromptPolicy.shouldShowLockedBackupPrompt(
                hasLockedBackup = !initialLockedVaultJson.isNullOrBlank(),
                currentVersionCode = restorePromptVersionCode,
                lastPromptedVersionCode = lastRestorePromptVersionCode
            )
        )
    }
    fun markRestorePromptHandled() {
        if (restorePromptVersionCode > 0L) {
            prefs.edit().putLong("vault_restore_prompt_version_code", restorePromptVersionCode).apply()
        }
    }
''',
    "restore dialog startup state"
)
s = replace_once(
    s,
    '            if (!guestMode && selectedTab != "Chat" && !isKeyboardOpen) {\n',
    '            if (!guestMode && !isKeyboardOpen && !(selectedTab == "Chat" && chatFocusMode)) {\n',
    "main chat navigation visibility condition"
)
s = replace_once(
    s,
    '''            onDismissRequest = {
                showVaultBackupDialog = false
                vaultPendingRestoreJson = null
            },
''',
    '''            onDismissRequest = {
                markRestorePromptHandled()
                showVaultBackupDialog = false
                vaultPendingRestoreJson = null
            },
''',
    "restore dialog dismiss handler"
)
s = replace_once(
    s,
    '''                                    vaultPendingRestoreJson = null
                                    vaultPassphrase = ""
                                    val manifest = JSONObject(restored.backupManifestJson)
''',
    '''                                    vaultPendingRestoreJson = null
                                    vaultPassphrase = ""
                                    markRestorePromptHandled()
                                    val manifest = JSONObject(restored.backupManifestJson)
''',
    "successful restore prompt completion"
)
s = replace_once(
    s,
    '''                TextButton(onClick = {
                    showVaultBackupDialog = false
                    vaultPendingRestoreJson = null
                }) { Text("Done", color = Cyan) }
''',
    '''                TextButton(onClick = {
                    markRestorePromptHandled()
                    showVaultBackupDialog = false
                    vaultPendingRestoreJson = null
                }) { Text("Done", color = Cyan) }
''',
    "restore dialog Done action"
)
main.write_text(s)

g = gradle.read_text()
g = replace_once(g, 'versionName = "1.10.173"', 'versionName = "1.10.174"', "Build219 versionName")
g = replace_once(g, 'versionCode = 219', 'versionCode = 220', "Build219 versionCode")
if 'versionName = "1.10.174"' not in g or 'versionCode = 220' not in g:
    raise SystemExit("Build220 version metadata was not set.")
gradle.write_text(g)
print("Build220: restore prompt is version-gated; bottom navigation is visible on the main chat screen.")

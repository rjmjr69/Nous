#!/usr/bin/env python3
"""Build212: verify encrypted backup credential round-trips and linked-account durability."""
from pathlib import Path
import sys

root = Path(sys.argv[1])
vault = root / "app/src/main/java/com/aetherai/app/SecureKeyVault.kt"
activity = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
test = root / "app/src/test/java/com/aetherai/app/SystemBackupCredentialRoundTripTest.kt"
gradle = root / "app/build.gradle.kts"

s = vault.read_text()
# Backup serialization is pure JVM crypto/JSON; use java.util.Base64 here so the
# round-trip tests do not need Robolectric (the app target SDK exceeds its API ceiling).
base64_replacements = {
    'Base64.encodeToString(salt, Base64.NO_WRAP)': 'java.util.Base64.getEncoder().encodeToString(salt)',
    'Base64.encodeToString(iv, Base64.NO_WRAP)': 'java.util.Base64.getEncoder().encodeToString(iv)',
    'Base64.encodeToString(cipherText, Base64.NO_WRAP)': 'java.util.Base64.getEncoder().encodeToString(cipherText)',
    'Base64.decode(wrapper.getString("saltB64"), Base64.NO_WRAP)': 'java.util.Base64.getDecoder().decode(wrapper.getString("saltB64"))',
    'Base64.decode(wrapper.getString("ivB64"), Base64.NO_WRAP)': 'java.util.Base64.getDecoder().decode(wrapper.getString("ivB64"))',
    'Base64.decode(wrapper.getString("cipherB64"), Base64.NO_WRAP)': 'java.util.Base64.getDecoder().decode(wrapper.getString("cipherB64"))',
}
for before, after in base64_replacements.items():
    if before in s:
        s = s.replace(before, after, 1)
    elif after not in s:
        raise SystemExit("Backup Base64 conversion anchor missing: " + before)
vault.write_text(s)
s = vault.read_text()
old = """        editor.apply()
    }

    fun serializeWorkspaceData"""
new = """        check(editor.commit()) { "Android could not persist encrypted linked-account credentials." }
        val persisted = loadLinkedAccountsJson(context, prefs).trim().ifBlank { "{}" }
        check(persisted == cleanJson) {
            "Encrypted linked-account credentials failed read-back verification."
        }
    }

    fun serializeWorkspaceData"""
if old in s:
    s = s.replace(old, new, 1)
elif "Encrypted linked-account credentials failed read-back verification." not in s:
    raise SystemExit("SecureKeyVault linked-account save anchor missing")
vault.write_text(s)

s = activity.read_text()
anchor = """                                        check(SecureKeyVault.providerKeyMapsMatch(cleanRestoredKeys, persistedProviderKeys)) {
                                            "Backup decrypted, but one or more restored API keys could not be saved securely. No successful credential-restore status was recorded."
                                        }
                                    }
                                    if (restoreSettingsSelected) prefs.edit().apply {"""
replacement = """                                        check(SecureKeyVault.providerKeyMapsMatch(cleanRestoredKeys, persistedProviderKeys)) {
                                            "Backup decrypted, but one or more restored API keys could not be saved securely. No successful credential-restore status was recorded."
                                        }
                                        val persistedLinkedAccounts = ProviderAccountLinker.parseLinkedAccountsJson(
                                            SecureKeyVault.loadLinkedAccountsJson(context, prefs)
                                        )
                                        check(persistedLinkedAccounts.keys.containsAll(restoredLinked.keys)) {
                                            "Backup decrypted, but one or more linked provider accounts could not be saved securely. No successful credential-restore status was recorded."
                                        }
                                    }
                                    if (restoreSettingsSelected) prefs.edit().apply {"""
if anchor in s:
    s = s.replace(anchor, replacement, 1)
elif "persistedLinkedAccounts = ProviderAccountLinker.parseLinkedAccountsJson" not in s:
    raise SystemExit("MainActivity linked-account restore verification anchor missing")
activity.write_text(s)

test.parent.mkdir(parents=True, exist_ok=True)
test.write_text("""package com.aetherai.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemBackupCredentialRoundTripTest {
    @Test
    fun encryptedSystemBackupPreservesProviderCredentials() {
        val originalKeys = mapOf(
            "gemini" to "test-gemini-credential",
            "openrouter" to "test-openrouter-credential",
            "blank-provider" to ""
        )
        val backup = SecureKeyVault.exportEncryptedVaultBackup(
            passphrase = "test-only-passphrase-212",
            keysMap = originalKeys,
            linkedAccountsJson = "{}",
            settingsMap = mapOf("free_only_mode" to true)
        )

        val restored = SecureKeyVault.importEncryptedVaultBackup(
            rawJson = backup,
            passphrase = "test-only-passphrase-212"
        )

        assertEquals(
            mapOf(
                "gemini" to "test-gemini-credential",
                "openrouter" to "test-openrouter-credential"
            ),
            restored.keys
        )
        assertTrue(SecureKeyVault.providerKeyMapsMatch(restored.keys, originalKeys))
        assertFalse(restored.keys.containsKey("blank-provider"))
    }

    @Test
    fun encryptedSystemBackupRejectsWrongPassphrase() {
        val backup = SecureKeyVault.exportEncryptedVaultBackup(
            passphrase = "correct-test-passphrase",
            keysMap = mapOf("gemini" to "test-only-secret"),
            linkedAccountsJson = "{}",
            settingsMap = emptyMap()
        )

        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.importEncryptedVaultBackup(
                rawJson = backup,
                passphrase = "incorrect-test-passphrase"
            )
        }
    }
}
""")

lines = gradle.read_text().splitlines(keepends=True)
code_i = next((i for i, line in enumerate(lines) if "versionCode" in line and "=" in line), None)
name_i = next((i for i, line in enumerate(lines) if "versionName" in line and "=" in line), None)
if code_i is None or name_i is None:
    raise SystemExit("Could not safely locate NOUS version declarations.")
code_line = lines[code_i]
left, right = code_line.split("=", 1)
current = int(right.strip())
if current == 211:
    lines[code_i] = left.rstrip() + " = 212" + ("\n" if code_line.endswith("\n") else "")
    name_line = lines[name_i]
    q1, q2 = name_line.find('"'), name_line.find('"', name_line.find('"') + 1)
    if q1 < 0 or q2 < 0:
        raise SystemExit("NOUS versionName is not a quoted string.")
    parts = name_line[q1 + 1:q2].split(".")
    if len(parts) < 3 or not parts[-1].isdigit():
        raise SystemExit("Unexpected NOUS versionName format.")
    parts[-1] = str(int(parts[-1]) + 1)
    lines[name_i] = name_line[:q1 + 1] + ".".join(parts) + name_line[q2:]
    gradle.write_text("".join(lines))
elif current != 212:
    raise SystemExit(f"Unexpected NOUS versionCode {current}; expected 211 or 212.")

print("Build212 encrypted backup round-trip tests and linked-account durability checks applied.")

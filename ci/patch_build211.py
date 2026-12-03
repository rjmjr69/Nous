#!/usr/bin/env python3
"""Build211: make provider-key restore durable and verifiable; persist PIN metadata."""
from pathlib import Path
import sys

root = Path(sys.argv[1])
vault = root / "app/src/main/java/com/aetherai/app/SecureKeyVault.kt"
activity = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
controller = root / "app/src/main/java/com/aetherai/app/data/OwnerAccessController.kt"
test = root / "app/src/test/java/com/aetherai/app/ProviderKeyRestoreVerificationTest.kt"

s = vault.read_text()
anchor = "    fun saveProviderKeys(context: Context, prefs: SharedPreferences, keysMap: Map<String, String>) {"
helper = """    /** Compares only nonblank provider credentials; never exposes or logs their values. */
    fun providerKeyMapsMatch(expected: Map<String, String>, actual: Map<String, String>): Boolean {
        val cleanExpected = expected.filterValues { it.isNotBlank() }
        val cleanActual = actual.filterValues { it.isNotBlank() }
        return cleanActual.keys.containsAll(cleanExpected.keys) &&
            cleanExpected.all { (provider, key) -> cleanActual[provider] == key }
    }

"""
if "fun providerKeyMapsMatch(" not in s:
    if anchor not in s: raise SystemExit("SecureKeyVault saveProviderKeys anchor missing")
    s = s.replace(anchor, helper + anchor, 1)
old = """        editor.apply()
    }

    fun loadLinkedAccountsJson"""
new = """        check(editor.commit()) { "Android could not persist encrypted provider credentials." }
        val persisted = loadProviderKeys(context, prefs)
        check(providerKeyMapsMatch(cleanMap, persisted)) {
            "Encrypted provider credentials failed read-back verification. The backup was not fully restored."
        }
    }

    fun loadLinkedAccountsJson"""
if old in s:
    s = s.replace(old, new, 1)
elif "Encrypted provider credentials failed read-back verification." not in s:
    raise SystemExit("SecureKeyVault provider-key persistence anchor missing")
vault.write_text(s)

s = activity.read_text()
old = """                                    if (restoreCredentialsSelected || restoreSettingsSelected) onSaveSettings(
                                        selectedProvider,
                                        mergedKeys,
                                        mergedLinked,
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
                                    if (restoreSettingsSelected) prefs.edit().apply {"""
new = """                                    if (restoreCredentialsSelected || restoreSettingsSelected) onSaveSettings(
                                        selectedProvider,
                                        mergedKeys,
                                        mergedLinked,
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
                                    if (restoreCredentialsSelected) {
                                        val persistedProviderKeys = SecureKeyVault.loadProviderKeys(context, prefs)
                                        check(SecureKeyVault.providerKeyMapsMatch(cleanRestoredKeys, persistedProviderKeys)) {
                                            "Backup decrypted, but one or more restored API keys could not be saved securely. No successful credential-restore status was recorded."
                                        }
                                    }
                                    if (restoreSettingsSelected) prefs.edit().apply {"""
if old in s:
    s = s.replace(old, new, 1)
elif "persistedProviderKeys = SecureKeyVault.loadProviderKeys" not in s:
    raise SystemExit("MainActivity restore save/read-back insertion point missing")
activity.write_text(s)

s = controller.read_text()
s2 = s.replace('p.edit().putInt(PIN_LENGTH, pin.length).apply()', 'check(p.edit().putInt(PIN_LENGTH, pin.length).commit()) { "Could not persist owner PIN length metadata." }', 1)
if s2 == s and 'Could not persist owner PIN length metadata.' not in s:
    raise SystemExit("Owner PIN successful-verification metadata write not found")
controller.write_text(s2)

test.parent.mkdir(parents=True, exist_ok=True)
test.write_text("""package com.aetherai.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderKeyRestoreVerificationTest {
    @Test
    fun acceptsExactPersistedNonblankCredentials() {
        assertTrue(SecureKeyVault.providerKeyMapsMatch(
            mapOf("gemini" to "secret-a", "openrouter" to "secret-b"),
            mapOf("gemini" to "secret-a", "openrouter" to "secret-b", "unused" to "")
        ))
    }

    @Test
    fun rejectsMissingOrChangedCredential() {
        assertFalse(SecureKeyVault.providerKeyMapsMatch(
            mapOf("gemini" to "secret-a", "openrouter" to "secret-b"),
            mapOf("gemini" to "secret-a")
        ))
        assertFalse(SecureKeyVault.providerKeyMapsMatch(
            mapOf("gemini" to "secret-a"),
            mapOf("gemini" to "different-secret")
        ))
    }

    @Test
    fun ignoresBlankExpectedValues() {
        assertTrue(SecureKeyVault.providerKeyMapsMatch(
            mapOf("gemini" to "", "openrouter" to "secret-b"),
            mapOf("openrouter" to "secret-b")
        ))
    }
}
""")
# Build number/version are advanced only once, after all source edits have been applied.
gradle_file = root / "app/build.gradle.kts"
lines = gradle_file.read_text().splitlines(keepends=True)
code_index = next((i for i, line in enumerate(lines) if "versionCode" in line and "=" in line), None)
name_index = next((i for i, line in enumerate(lines) if "versionName" in line and "=" in line), None)
if code_index is None or name_index is None:
    raise SystemExit("Could not safely locate NOUS version declarations.")
code_line = lines[code_index]
code_left, code_right = code_line.split("=", 1)
try:
    current = int(code_right.strip())
except ValueError:
    raise SystemExit("NOUS versionCode is not an integer.")
if current == 210:
    ending = chr(10) if code_line.endswith(chr(10)) else ""
    lines[code_index] = code_left.rstrip() + " = 211" + ending
    name_line = lines[name_index]
    first_quote = name_line.find('"')
    second_quote = name_line.find('"', first_quote + 1)
    if first_quote < 0 or second_quote < 0:
        raise SystemExit("NOUS versionName is not a quoted string.")
    old_version = name_line[first_quote + 1:second_quote]
    parts = old_version.split(".")
    if len(parts) >= 3 and parts[-1].isdigit():
        parts[-1] = str(int(parts[-1]) + 1)
        updated_version = ".".join(parts)
    else:
        updated_version = old_version + ".1"
    lines[name_index] = name_line[:first_quote + 1] + updated_version + name_line[second_quote:]
    gradle_file.write_text("".join(lines))
elif current != 211:
    raise SystemExit(f"Unexpected NOUS versionCode {current}; expected 210 or 211.")
print("Build211 version metadata verified.")

print("Build211 provider-key persistence and restore read-back verification patch applied.")

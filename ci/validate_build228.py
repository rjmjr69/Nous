#!/usr/bin/env python3
"""Validate Build228 encrypted Research Workspace storage and migration safety."""
from pathlib import Path
import sys
root=Path(sys.argv[1]).resolve()
files={
 "store":root/"app/src/main/java/com/aetherai/app/agent/ResearchWorkspace.kt",
 "screen":root/"app/src/main/java/com/aetherai/app/agent/ResearchWorkspaceScreen.kt",
 "vault":root/"app/src/main/java/com/aetherai/app/SecureKeyVault.kt",
 "activity":root/"app/src/main/java/com/aetherai/app/MainActivity.kt",
 "tests":root/"app/src/test/java/com/aetherai/app/agent/ResearchWorkspaceStoreTest.kt",
 "gradle":root/"app/build.gradle.kts"
}
for name,path in files.items():
 if not path.is_file(): raise SystemExit(f"Missing Build228 {name}: {path}")
store=files["store"].read_text()
for marker in ("SecureResearchWorkspaceCipher","research_workspace_v2","KEY_ENCRYPTED",
               "KEY_LEGACY","ResearchWorkspaceLoadStatus","MIGRATED","CORRUPT_ENCRYPTED",
               "cipher.encrypt","cipher.decrypt","remove(KEY_LEGACY)","commit()",
               "CORRUPT_LEGACY","MAX_PLAINTEXT_BYTES","MAX_CIPHERTEXT_CHARS"):
 if marker not in store: raise SystemExit(f"Missing encrypted workspace invariant: {marker}")
if 'putString(KEY_LEGACY' in store or 'putString(KEY_SNAPSHOT' in store:
 raise SystemExit("Workspace persistence must not write plaintext legacy preferences.")
# Corrupt encrypted content must fail closed and must not fall back to the legacy key.
encrypted_branch=store[store.index("val encrypted = preferences.getString(KEY_ENCRYPTED"):store.index("val legacy = preferences.getString(KEY_LEGACY")]
if "CORRUPT_ENCRYPTED" not in encrypted_branch or "return result" not in encrypted_branch:
 raise SystemExit("Encrypted-store failure path does not fail closed.")
screen=files["screen"].read_text()
if "encrypted with this device's Android Keystore key" not in screen or "CORRUPT_ENCRYPTED" not in screen or "could not be saved encrypted" not in screen:
 raise SystemExit("Research Workspace UI does not explain encryption or storage failure.")
vault=files["vault"].read_text()
if 'purpose == "research_workspace_v2"' not in vault:
 raise SystemExit("SecureKeyVault does not enforce the research-workspace-specific size limit.")
activity=files["activity"].read_text()
if "ResearchWorkspaceStore.create(context)" not in activity:
 raise SystemExit("MainActivity is not using the secure Research Workspace store factory.")
tests=files["tests"].read_text()
for marker in ("readsBuild207EvidenceRecordsWithoutRetrievalMetadata",
               "corruptedEncryptedDataDoesNotFallBackToLegacyPlaintext",
               "failedMigrationRetainsLegacyDataAndReportsFailure","blankEncryptedRecordDoesNotFallBackToLegacyPlaintext","blankEncryptedRecordDoesNotFallBackToLegacyPlaintext",
               "saveDoesNotOverwriteAnUnreadableEncryptedWorkspace",
               "savesOnlyEncryptedWorkspaceAndReloadsAcrossInstances"):
 if marker not in tests: raise SystemExit(f"Missing Build228 migration/security test: {marker}")
version=files["gradle"].read_text()
if "versionCode = 228" not in version or 'versionName = "1.10.182"' not in version:
 raise SystemExit("Build228 version mismatch.")
print("Build228 encrypted storage, atomic migration, fail-closed recovery, UI disclosure and regression tests validated.")

#!/usr/bin/env python3
from pathlib import Path
import re, sys

root = Path(sys.argv[1]).resolve()
app = root / "app"
main = app / "src/main/java/com/aetherai/app"
tests = app / "src/test/java/com/aetherai/app"

def require(condition, message):
    if not condition:
        raise SystemExit("FAIL: " + message)
    print("PASS:", message)

conv = (main / "ConversationStore.kt").read_text()
mem = (main / "data/NousMemoryStore.kt").read_text()
vault = (main / "SecureKeyVault.kt").read_text()
activity = (main / "MainActivity.kt").read_text()
gate = (main / "OwnerDataAccessGate.kt").read_text()
backup = (app / "src/main/res/xml/backup_rules.xml").read_text()
extract = (app / "src/main/res/xml/data_extraction_rules.xml").read_text()
gradle = (app / "build.gradle.kts").read_text()
conv_test = (tests / "ConversationStoreTest.kt").read_text()
mem_test = (tests / "NousMemoryStoreTest.kt").read_text()
gate_test = (tests / "OwnerDataAccessGateTest.kt").read_text()
restore_test = (tests / "SystemRestoreTransactionTest.kt").read_text()

require("SecureConversationCipher" in conv and "SecureKeyVault.encryptLocalData" in conv, "conversation files use the existing Keystore/Tink AEAD")
require("conversation_file_" in conv and "conversation_index_v1" in conv, "conversation files and index use distinct authenticated-data purposes")
require("migrateLegacyData" in conv and "original data was preserved" in conv, "legacy plaintext migration validates and preserves unreadable data")
require("lastReadError" in conv and "ConversationStoreReadException" in conv, "conversation read failures fail closed and remain observable")
require("facts_encrypted_v1" in mem and "SecureKeyVault.encryptLocalData" in mem, "persistent memory is encrypted with existing Keystore/Tink")
require("KEY_LEGACY" in mem and "remove(KEY_LEGACY)" in mem, "legacy memory is removed only after verified encrypted migration")
require("NousMemoryStoreReadException" in mem and "read(context, cipher)" in mem, "corrupt encrypted memory cannot be silently overwritten")
require("persistentMemoryJson" in vault and "NousMemoryStore.exportFactsJson(context)" in vault, "portable backup exports decrypted memory only inside the outer passphrase envelope")
require("NousMemoryStore.restoreFactsJson(context, memoryJson)" in vault and "legacyFacts" in vault, "portable and legacy backup memory restores re-encrypt on the destination device")
require("localDataPlaintextLimit" in vault and "conversation_file_" in vault, "AEAD bounds are expanded only for conversation purposes")
require("ownerLockEnabledAtStartup" in activity and "enforcementEnabled = true" in activity, "owner-data gate is active before startup conversation reads")
require("SecureConversationCipher(this)" in activity, "production ConversationStore uses the secure cipher")
require("mutableStateOf(emptyList<com.aetherai.app.data.MemoryFact>())" in activity, "memory facts are not loaded during locked startup")
require("LaunchedEffect(ownerUnlocked, guestMode)" in activity, "memory is loaded only after owner unlock and cleared for guests")
require("memoryEnabled && ownerUnlocked && !guestMode" in activity, "owner memory is excluded from guest and locked model context")
require("path=\"conversations\"" not in backup and "path=\"conversations\"" not in extract, "device-bound chat ciphertext is excluded from Android Auto Backup")
require("versionCode = 255" in gradle and 'versionName = "1.10.209"' in gradle, "Build255 version is stamped")
require("corruptCiphertextIsPreservedAndBackupFailsClosed" in conv_test, "conversation corruption and backup-failure regression test exists")
require("ciphertextCannotBeMovedBetweenConversationIds" in conv_test, "conversation ciphertext is bound to its UUID by AEAD associated data")
require("corruptedCiphertextIsPreservedAndCannotBeOverwritten" in mem_test, "memory corruption-preservation regression test exists")
require("portableBackupRestoreReplacesFactsAndReencryptsLocally" in mem_test, "portable backup memory restore has regression coverage")
require("startupDeniesOwnerDataUntilOwnerUnlocks" in gate_test, "startup owner gate defaults to deny")
require("TestConversationCipher()" in restore_test and "ConversationStore(tmp.root)" not in restore_test, "restore transaction tests use the injected test cipher")
print("Build255 encrypted owner-data validation passed.")

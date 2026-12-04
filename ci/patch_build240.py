#!/usr/bin/env python3
# CI trigger registration confirmed on main; Build240 patch remains isolated from prior builds. The full validator runs after the transactional security patch.
"""Build240: port authenticated portable backup v4 onto the verified Build239 OpenRouter/quota baseline."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
vault = root / "app/src/main/java/com/aetherai/app/SecureKeyVault.kt"
agent = root / "app/src/main/java/com/aetherai/app/agent"
tests = root / "app/src/test/java/com/aetherai/app/agent"
for path in (gradle, vault, agent.parent / "MainActivity.kt",
             root / "app/src/test/java/com/aetherai/app/SystemBackupCredentialRoundTripTest.kt"):
    if not path.is_file():
        raise SystemExit(f"Required Build240 source is missing: {path}")
version_text = gradle.read_text()
if "versionCode = 240" in version_text and 'versionName = "1.10.194"' in version_text:
    if 'BACKUP_V4_FORMAT = "nous_system_backup_v4"' in vault.read_text():
        print("Build240 authenticated backup v4 is already applied.")
        raise SystemExit(0)
if "versionCode = 239" not in version_text or 'versionName = "1.10.193"' not in version_text:
    raise SystemExit("Expected Build239 OpenRouter/quota baseline (1.10.193 / 239); refusing unknown source.")

# Build240 authenticated backup v4 envelope ported from verified Build233.
vault = root / "app/src/main/java/com/aetherai/app/SecureKeyVault.kt"
agent = root / "app/src/main/java/com/aetherai/app/agent"
tests = root / "app/src/test/java/com/aetherai/app/agent"
# Upgrade new exports to an authenticated v4 envelope while preserving v1/v2/v3 readers.
vault_text = vault.read_text()
export_start = vault_text.find("    fun exportEncryptedVaultBackup(")
data_class_start = vault_text.find("    data class RestoredVaultData(", export_start)
import_start = vault_text.find("    fun importEncryptedVaultBackup(", data_class_start)
import_end = vault_text.find("    private const val PREF_VAULT_URI", import_start)
if min(export_start, data_class_start, import_start, import_end) < 0:
    raise SystemExit("Could not locate SecureKeyVault backup export/import methods.")

crypto_helpers = '''
    private const val BACKUP_V4_FORMAT = "nous_system_backup_v4"
    private const val BACKUP_V4_TYPE = "FULL_SYSTEM_BACKUP"
    private const val BACKUP_V4_KDF = "PBKDF2-HMAC-SHA256"
    private const val BACKUP_V4_CIPHER = "AES-256-GCM"
    private const val BACKUP_V4_PURPOSE = "nous-system-backup-v4"
    private const val BACKUP_V4_SCHEMA = 4
    private const val BACKUP_V4_ITERATIONS = 600000
    private const val BACKUP_V4_MIN_ITERATIONS = 310000
    private const val BACKUP_V4_MAX_ITERATIONS = 600000
    private const val MAX_BACKUP_JSON_CHARS = 50_000_000
    private const val MAX_BACKUP_CIPHER_B64_CHARS = 49_000_000

    private fun deriveBackupAesKey(passphrase: String, salt: ByteArray, iterations: Int): SecretKeySpec {
        val passChars = passphrase.toCharArray()
        val spec = PBEKeySpec(passChars, salt, iterations, 256)
        val keyBytes = try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            passChars.fill('\\u0000')
        }
        return try {
            SecretKeySpec(keyBytes, "AES")
        } finally {
            keyBytes.fill(0)
        }
    }

    private fun backupV4AssociatedData(
        format: String,
        schemaVersion: Int,
        backupType: String,
        kdf: String,
        iterations: Int,
        cipherName: String,
        purpose: String,
        saltB64: String,
        ivB64: String
    ): ByteArray = listOf(
        "product=NOUS",
        "format=$format",
        "schemaVersion=$schemaVersion",
        "backupType=$backupType",
        "kdf=$kdf",
        "kdfIterations=$iterations",
        "cipher=$cipherName",
        "purpose=$purpose",
        "saltB64=$saltB64",
        "ivB64=$ivB64"
    ).joinToString("\\\\n").toByteArray(Charsets.UTF_8)

'''
export_method = '''
    fun exportEncryptedVaultBackup(
        passphrase: String,
        keysMap: Map<String, String>,
        linkedAccountsJson: String,
        settingsMap: Map<String, Any?>,
        conversationsJson: String = "",
        workspaceDataJson: String = ""
    ): String {
        val cleanPass = passphrase.trim()
        require(cleanPass.length >= 20) { "Use a memorable backup passphrase of at least 20 characters for new backups." }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val saltB64 = java.util.Base64.getEncoder().encodeToString(salt)
        val ivB64 = java.util.Base64.getEncoder().encodeToString(iv)
        val secretKey = deriveBackupAesKey(cleanPass, salt, BACKUP_V4_ITERATIONS)

        val payloadObj = JSONObject().apply {
            put("keys", JSONObject().apply {
                keysMap.filterValues { it.isNotBlank() }.forEach { (k, v) -> put(k, v) }
            })
            put("linkedAccountsJson", linkedAccountsJson.ifBlank { "{}" })
            put("settings", JSONObject().apply {
                settingsMap.forEach { (k, v) -> if (v != null) put(k, v) }
            })
            if (conversationsJson.isNotBlank()) put("conversationsJson", conversationsJson)
            if (workspaceDataJson.isNotBlank()) put("workspaceData", JSONObject(workspaceDataJson))
            put("backupManifest", JSONObject().apply {
                put("product", "NOUS")
                put("backupType", BACKUP_V4_TYPE)
                put("formatVersion", BACKUP_V4_SCHEMA)
                put("included", JSONArray(listOf(
                    "provider_api_keys", "linked_account_tokens", "provider_and_routing_settings",
                    "appearance_and_assistant_preferences", "conversation_history_and_saved_previews",
                    "trigger_rules", "pending_trigger_actions", "custom_skills_and_connectors",
                    "connector_credentials", "assistant_persona", "persistent_memory",
                    "safety_configuration", "research_workspace_portable"
                )))
                put("excluded", JSONArray(listOf(
                    "installed_apk_and_android_os", "downloaded_local_ai_models_and_rebuildable_cache",
                    "android_permission_grants_and_device_bound_keystore_keys",
                    "original_full_resolution_chat_attachments_not_retained_by_chat_history"
                )))
                put("notes", "NOUS system backup v4. PBKDF2-HMAC-SHA256 with 600000 iterations (imports accept 310000-600000) and AES-256-GCM. Header metadata is authenticated as GCM associated data. Credentials are re-encrypted on restore. Research Workspace records are serialized in memory and re-encrypted with the destination device Keystore key on restore.")
            })
            put("exportedAt", System.currentTimeMillis())
        }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
        cipher.updateAAD(backupV4AssociatedData(
            BACKUP_V4_FORMAT, BACKUP_V4_SCHEMA, BACKUP_V4_TYPE, BACKUP_V4_KDF,
            BACKUP_V4_ITERATIONS, BACKUP_V4_CIPHER, BACKUP_V4_PURPOSE, saltB64, ivB64
        ))
        val payloadBytes = payloadObj.toString().toByteArray(Charsets.UTF_8)
        require(payloadBytes.size <= MAX_BACKUP_CIPHER_B64_CHARS * 3 / 4) {
            "Backup contents exceed the supported size limit."
        }
        val cipherText = cipher.doFinal(payloadBytes)
        val cipherB64 = java.util.Base64.getEncoder().encodeToString(cipherText)
        val wrapper = JSONObject().apply {
            put("format", BACKUP_V4_FORMAT)
            put("schemaVersion", BACKUP_V4_SCHEMA)
            put("backupType", BACKUP_V4_TYPE)
            put("kdf", BACKUP_V4_KDF)
            put("kdfIterations", BACKUP_V4_ITERATIONS)
            put("cipher", BACKUP_V4_CIPHER)
            put("purpose", BACKUP_V4_PURPOSE)
            put("saltB64", saltB64)
            put("ivB64", ivB64)
            put("cipherB64", cipherB64)
        }.toString(2)
        require(wrapper.length <= MAX_BACKUP_JSON_CHARS) { "Encrypted backup exceeds the supported size limit." }
        return wrapper
    }

'''
import_method = '''
    fun importEncryptedVaultBackup(rawJson: String, passphrase: String): RestoredVaultData {
        require(rawJson.isNotBlank() && rawJson.length <= MAX_BACKUP_JSON_CHARS) {
            "Selected backup is empty or exceeds the supported size limit."
        }
        val cleanPass = passphrase.trim()
        require(cleanPass.isNotEmpty()) { "Enter the passphrase used when exporting this vault backup." }
        val wrapper = JSONObject(rawJson)
        val format = wrapper.optString("format")
        val isV4 = format == BACKUP_V4_FORMAT
        require(format == "aether_encrypted_vault_v1" ||
            format == "nous_system_backup_v2" ||
            format == "nous_system_backup_v3" ||
            isV4
        ) { "Selected file is not a supported NOUS backup." }

        val saltB64 = wrapper.getString("saltB64")
        val ivB64 = wrapper.getString("ivB64")
        val cipherB64 = wrapper.getString("cipherB64")
        require(cipherB64.isNotBlank() && cipherB64.length <= MAX_BACKUP_CIPHER_B64_CHARS) {
            "Encrypted backup payload is missing or too large."
        }
        if (isV4) {
            require(wrapper.optInt("schemaVersion", -1) == BACKUP_V4_SCHEMA) { "Unsupported backup schema version." }
            require(wrapper.optString("backupType") == BACKUP_V4_TYPE) { "Unsupported backup type." }
            require(wrapper.optString("kdf") == BACKUP_V4_KDF) { "Unsupported backup key-derivation algorithm." }
            require(wrapper.optString("cipher") == BACKUP_V4_CIPHER) { "Unsupported backup encryption algorithm." }
            require(wrapper.optString("purpose") == BACKUP_V4_PURPOSE) { "Unsupported backup purpose." }
            require(saltB64.length == 24 && ivB64.length == 16) { "Backup salt or nonce length is invalid." }
        }

        val salt = java.util.Base64.getDecoder().decode(saltB64)
        val iv = java.util.Base64.getDecoder().decode(ivB64)
        val cipherBytes = java.util.Base64.getDecoder().decode(cipherB64)
        if (isV4) {
            require(salt.size == 16 && iv.size == 12 && cipherBytes.size >= 16) {
                "Backup salt, nonce or authenticated payload is invalid."
            }
            require(java.util.Base64.getEncoder().encodeToString(salt) == saltB64 &&
                java.util.Base64.getEncoder().encodeToString(iv) == ivB64) {
                "Backup header encoding is not canonical."
            }
        }

        val iterations = if (isV4) {
            wrapper.optInt("kdfIterations", -1).also {
                require(it in BACKUP_V4_MIN_ITERATIONS..BACKUP_V4_MAX_ITERATIONS) {
                    "Backup key-derivation work factor is outside the supported range."
                }
            }
        } else {
            wrapper.optInt("kdfIterations", 65536).coerceIn(65536, 600000)
        }
        val secretKey = deriveBackupAesKey(cleanPass, salt, iterations)
        val plainBytes = runCatching {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            if (isV4) {
                cipher.updateAAD(backupV4AssociatedData(
                    format,
                    wrapper.getInt("schemaVersion"),
                    wrapper.getString("backupType"),
                    wrapper.getString("kdf"),
                    iterations,
                    wrapper.getString("cipher"),
                    wrapper.getString("purpose"),
                    saltB64,
                    ivB64
                ))
            }
            cipher.doFinal(cipherBytes)
        }.getOrElse {
            throw IllegalArgumentException("Incorrect passphrase, tampered backup header or corrupted backup file.")
        }

        val payload = JSONObject(String(plainBytes, Charsets.UTF_8))
        if (isV4) {
            require(payload.optJSONObject("backupManifest")?.optInt("formatVersion", -1) == BACKUP_V4_SCHEMA) {
                "Backup manifest version does not match the authenticated envelope."
            }
        }
        val keysObj = payload.optJSONObject("keys") ?: JSONObject()
        val restoredKeys = buildMap {
            keysObj.keys().forEach { k ->
                val v = keysObj.optString(k, "")
                if (v.isNotBlank()) put(k, v)
            }
        }
        val settingsObj = payload.optJSONObject("settings") ?: JSONObject()
        val restoredSettings = buildMap<String, Any?> {
            settingsObj.keys().forEach { k -> put(k, settingsObj.opt(k)) }
        }
        return RestoredVaultData(
            keys = restoredKeys,
            linkedAccountsJson = payload.optString("linkedAccountsJson", "{}"),
            settings = restoredSettings,
            conversationsJson = payload.optString("conversationsJson", ""),
            workspaceDataJson = payload.optJSONObject("workspaceData")?.toString().orEmpty(),
            backupManifestJson = payload.optJSONObject("backupManifest")?.toString().orEmpty().ifBlank { "{}" },
            formatVersion = payload.optJSONObject("backupManifest")?.optInt("formatVersion", 1) ?: 1
        )
    }

'''
vault_text = (vault_text[:export_start] + crypto_helpers + export_method +
              vault_text[data_class_start:import_start] + import_method + vault_text[import_end:])
vault.write_text(vault_text)

# New exports require a strong multi-word passphrase; restore continues to accept legacy phrases.
activity_text = (agent.parent / "MainActivity.kt").read_text()
activity_text = activity_text.replace(
    'label = { Text("System Backup Passphrase (12+ characters)") }',
    'label = { Text("System Backup Passphrase (20+ characters for new backups)") }',
    1
)
activity_text = activity_text.replace(
    'if (vaultPassphrase.trim().length < 12) {\\n                                    vaultStatusMsg = "Use a passphrase of at least 12 characters first."',
    'if (vaultPassphrase.trim().length < 20) {\\n                                    vaultStatusMsg = "Use a memorable backup passphrase of at least 20 characters for new backups."',
    1
)
(agent.parent / "MainActivity.kt").write_text(activity_text)

# Add v4 authenticated-header and legacy compatibility tests.
backup_tests = root / "app/src/test/java/com/aetherai/app/SystemBackupCredentialRoundTripTest.kt"
test_text = backup_tests.read_text()
if "v4RejectsTamperedAuthenticatedHeader" not in test_text:
    new_test_block = '''
    @Test fun newExportsUseV4AndAuthenticateHeaderMetadata() {
        val passphrase = "correct horse battery staple test phrase"
        val backup = SecureKeyVault.exportEncryptedVaultBackup(
            passphrase, mapOf("gemini" to "test-secret"), "{}", emptyMap()
        )
        val wrapper = org.json.JSONObject(backup)
        assertEquals("nous_system_backup_v4", wrapper.getString("format"))
        assertEquals(4, wrapper.getInt("schemaVersion"))
        assertEquals(600000, wrapper.getInt("kdfIterations"))
        assertEquals("PBKDF2-HMAC-SHA256", wrapper.getString("kdf"))
        assertEquals("AES-256-GCM", wrapper.getString("cipher"))
        assertEquals(4, SecureKeyVault.importEncryptedVaultBackup(backup, passphrase).formatVersion)
    }

    @Test fun v4RejectsTamperedAuthenticatedHeader() {
        val passphrase = "correct horse battery staple test phrase"
        val backup = SecureKeyVault.exportEncryptedVaultBackup(passphrase, emptyMap(), "{}", emptyMap())
        val original = org.json.JSONObject(backup)
        val tampered = listOf(
            org.json.JSONObject(backup).put("kdfIterations", 310001),
            org.json.JSONObject(backup).put("purpose", "different-purpose"),
            org.json.JSONObject(backup).put("backupType", "OTHER"),
            org.json.JSONObject(backup).put("schemaVersion", 3),
            org.json.JSONObject(backup).put("saltB64", java.util.Base64.getEncoder().encodeToString(ByteArray(16) { 7 })),
            org.json.JSONObject(backup).put("ivB64", java.util.Base64.getEncoder().encodeToString(ByteArray(12) { 9 }))
        )
        assertTrue(original.getString("cipherB64").isNotBlank())
        tampered.forEach { altered ->
            assertThrows(IllegalArgumentException::class.java) {
                SecureKeyVault.importEncryptedVaultBackup(altered.toString(), passphrase)
            }
        }
    }

    @Test fun v4RejectsKdfParametersOutsideBoundsBeforeDerivation() {
        val passphrase = "correct horse battery staple test phrase"
        val backup = SecureKeyVault.exportEncryptedVaultBackup(passphrase, emptyMap(), "{}", emptyMap())
        for (iterations in listOf(309999, 600001)) {
            val altered = org.json.JSONObject(backup).put("kdfIterations", iterations)
            assertThrows(IllegalArgumentException::class.java) {
                SecureKeyVault.importEncryptedVaultBackup(altered.toString(), passphrase)
            }
        }
    }

    @Test fun newExportsRequireTwentyCharacterPassphrase() {
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.exportEncryptedVaultBackup("short-passphrase", emptyMap(), "{}", emptyMap())
        }
    }

    @Test fun legacyV2AndV3BackupsRemainReadable() {
        val passphrase = "legacy-test-passphrase"
        for ((format, version) in listOf("nous_system_backup_v2" to 2, "nous_system_backup_v3" to 3)) {
            val legacy = createLegacyBackupFixture(format, version, passphrase)
            val restored = SecureKeyVault.importEncryptedVaultBackup(legacy, passphrase)
            assertEquals("legacy-value", restored.keys["legacy-provider"])
            assertEquals(version, restored.formatVersion)
        }
    }

    private fun createLegacyBackupFixture(format: String, version: Int, passphrase: String): String {
        val salt = ByteArray(16) { it.toByte() }
        val iv = ByteArray(12) { (it + 1).toByte() }
        val payload = org.json.JSONObject().apply {
            put("keys", org.json.JSONObject().put("legacy-provider", "legacy-value"))
            put("linkedAccountsJson", "{}")
            put("settings", org.json.JSONObject())
            put("backupManifest", org.json.JSONObject().put("formatVersion", version))
        }
        val chars = passphrase.toCharArray()
        val spec = javax.crypto.spec.PBEKeySpec(chars, salt, 65536, 256)
        val bytes = try {
            javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\\u0000')
        }
        val key = javax.crypto.spec.SecretKeySpec(bytes, "AES")
        bytes.fill(0)
        val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, key, javax.crypto.spec.GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(payload.toString().toByteArray(Charsets.UTF_8))
        return org.json.JSONObject().apply {
            put("format", format)
            put("kdfIterations", 65536)
            put("saltB64", java.util.Base64.getEncoder().encodeToString(salt))
            put("ivB64", java.util.Base64.getEncoder().encodeToString(iv))
            put("cipherB64", java.util.Base64.getEncoder().encodeToString(encrypted))
        }.toString()
    }

'''
    marker = "\n}"
    last = test_text.rfind(marker)
    if last < 0:
        raise SystemExit("Could not locate SystemBackupCredentialRoundTripTest class end.")
    test_text = test_text[:last] + "\n" + new_test_block + test_text[last:]
backup_tests.write_text(test_text)

# Bump the integrated OpenRouter + authenticated backup build only after all source anchors passed.
version_text = gradle.read_text()
if "versionCode = 240" in version_text and 'versionName = "1.10.194"' in version_text:
    print("Build240 backup-v4 patch is already applied.")
elif "versionCode = 239" in version_text and 'versionName = "1.10.193"' in version_text:
    version_text = version_text.replace("versionCode = 239", "versionCode = 240", 1)
    version_text = version_text.replace('versionName = "1.10.193"', 'versionName = "1.10.194"', 1)
    gradle.write_text(version_text)
else:
    raise SystemExit("Build240 expected NOUS 1.10.193 / 239 baseline; refusing unknown source.")


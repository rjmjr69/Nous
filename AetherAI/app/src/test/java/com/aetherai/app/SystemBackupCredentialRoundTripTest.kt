package com.aetherai.app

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

    @Test fun backupPreferenceRestoreUsesOnlyExporterOwnedFilesAndNonSecretKeys() {
        assertTrue(SecureKeyVault.isRestorableBackupPreferenceFile("aether_settings"))
        assertTrue(SecureKeyVault.isRestorableBackupPreferenceFile("nous_skill_packs_v1"))
        assertTrue(SecureKeyVault.isRestorableBackupPreferenceFile("nous_assistant_persona"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceFile("aether_tink_keyset_prefs"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceFile("nous_owner_access"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceFile("arbitrary_private_store"))

        assertTrue(SecureKeyVault.isRestorableBackupPreferenceKey("response_style"))
        assertTrue(SecureKeyVault.isRestorableBackupPreferenceKey("free_only_mode"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("provider_keys_json"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("openrouter_access_token"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("owner_password"))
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


    @Test fun v4ExportSizeGuardReservesGcmAuthenticationTagBytes() {
        // 49,000,000 base64 chars represent at most 36,750,000 ciphertext bytes.
        // AES-GCM adds a 16-byte tag, so plaintext must stop at 36,749,984 bytes.
        assertTrue(SecureKeyVault.isBackupPlaintextWithinCipherLimit(36_749_984L))
        assertFalse(SecureKeyVault.isBackupPlaintextWithinCipherLimit(36_749_985L))
        assertFalse(SecureKeyVault.isBackupPlaintextWithinCipherLimit(-1L))
    }


    @Test fun launchDiscoveryRecognizesV4AndLegacyBackupFormats() {
        val backup = SecureKeyVault.exportEncryptedVaultBackup(
            "correct horse battery staple test phrase", emptyMap(), "{}", emptyMap()
        )
        assertTrue(SecureKeyVault.isSupportedBackupFormat(backup))
        assertTrue(SecureKeyVault.isSupportedBackupFormat("""{"format":"nous_system_backup_v3"}"""))
        assertFalse(SecureKeyVault.isSupportedBackupFormat("""{"format":"unknown"}"""))
        assertFalse(SecureKeyVault.isSupportedBackupFormat("not-json nous_system_backup_v4"))
    }

    @Test fun launchDiscoveryRejectsOversizedCandidateBeforeReturningText() {
        val accepted = SecureKeyVault.readBoundedBackupCandidate(
            java.io.ByteArrayInputStream("12345".toByteArray()), maxBytes = 5
        )
        val rejected = SecureKeyVault.readBoundedBackupCandidate(
            java.io.ByteArrayInputStream("123456".toByteArray()), maxBytes = 5
        )
        assertEquals("12345", accepted)
        assertEquals(null, rejected)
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
            chars.fill('\u0000')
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


}

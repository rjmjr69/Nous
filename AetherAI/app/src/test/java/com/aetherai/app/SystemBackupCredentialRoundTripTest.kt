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

    @Test fun selectedWorkspacePreferenceCountsIgnoreUnselectedFilesAndBlockedKeys() {
        val workspace = org.json.JSONObject().put("preferenceFiles", org.json.JSONObject()
            .put("aether_settings", org.json.JSONObject()
                .put("theme_mode", "dark")
                .put("provider_keys_json", "must-not-import")
                .put("unsupported_value", org.json.JSONObject().put("nested", true)))
            .put("nous_assistant_persona", org.json.JSONObject()
                .put("assistant_name", "NOUS")
                .put("owner_app_lock_enabled", true))
            .put("arbitrary_private_store", org.json.JSONObject().put("private_value", "no")))
        assertEquals(1, SecureKeyVault.countRestorableWorkspacePreferenceValues(
            workspace.toString(), restoreSettings = true, restoreAssistantData = false
        ))
        assertEquals(1, SecureKeyVault.countRestorableWorkspacePreferenceValues(
            workspace.toString(), restoreSettings = false, restoreAssistantData = true
        ))
        assertEquals(2, SecureKeyVault.countRestorableWorkspacePreferenceValues(
            workspace.toString(), restoreSettings = true, restoreAssistantData = true
        ))
    }

    @Test fun selectedAssistantMemorySettingIsCountedWithoutPreferenceFiles() {
        val workspace = org.json.JSONObject()
            .put("persistentMemoryEnabled", false)
            .put("persistentMemoryJson", "[]")
        assertEquals(1, SecureKeyVault.countRestorableWorkspacePreferenceValues(
            workspace.toString(), restoreSettings = false, restoreAssistantData = true
        ))
        assertEquals(0, SecureKeyVault.countRestorableWorkspacePreferenceValues(
            workspace.toString(), restoreSettings = false, restoreAssistantData = false
        ))
    }

    @Test fun selectedTopLevelSettingsCountOnlyAllowedSupportedValues() {
        val settings = mapOf(
            "theme_mode" to "dark",
            "free_only_mode" to true,
            "provider_keys_json" to "blocked",
            "unsupported" to org.json.JSONObject().put("nested", true)
        )
        assertEquals(2, SecureKeyVault.countRestorableSettings(settings, selected = true))
        assertEquals(0, SecureKeyVault.countRestorableSettings(settings, selected = false))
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
    fun onlyPostCommitLegacyCleanupFailuresPermitCredentialSnapshotReadback() {
        assertTrue(
            SecureKeyVault.isDurableCredentialCleanupFailure(
                SecureKeyVault.CredentialCleanupException("verified ciphertext; cleanup failed")
            )
        )
        assertFalse(
            SecureKeyVault.isDurableCredentialCleanupFailure(
                IllegalStateException("Android could not persist encrypted provider credentials.")
            )
        )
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
            val failure = assertThrows(IllegalArgumentException::class.java) {
                SecureKeyVault.importEncryptedVaultBackup(altered.toString(), passphrase)
            }
            assertEquals("Backup key-derivation work factor is outside the supported range.", failure.message)
        }
    }

    @Test fun v4ImportsAnIndependentlyConstructedAuthenticatedFixture() {
        val fixture = createAuthenticatedV4Fixture(
            passphrase = "independent fixture passphrase",
            manifestProduct = "NOUS",
            manifestBackupType = "FULL_SYSTEM_BACKUP"
        )
        val restored = SecureKeyVault.importEncryptedVaultBackup(
            fixture, "independent fixture passphrase"
        )
        assertEquals("fixture-secret", restored.keys["fixture-provider"])
        assertEquals(4, restored.formatVersion)
    }

    @Test fun v4PreflightSummarizesRestorableCategoriesWithoutExposingSecrets() {
        val passphrase = "independent fixture passphrase"
        val workspace = org.json.JSONObject().apply {
            put("triggerRules", org.json.JSONArray().put(org.json.JSONObject().put("id", "rule-1")))
            put("pendingTriggerActions", org.json.JSONArray().put(org.json.JSONObject().put("id", "pending-1")))
            put("connectorTokens", org.json.JSONObject().put("github", "connector-secret-value"))
            put("preferenceFiles", org.json.JSONObject().put(
                "aether_settings", org.json.JSONObject().put("theme_mode", "dark")
            ))
            put("researchWorkspaceSnapshot", org.json.JSONObject().apply {
                put("projects", org.json.JSONArray().put(org.json.JSONObject()))
                put("tasks", org.json.JSONArray().put(org.json.JSONObject()))
                put("evidence", org.json.JSONArray())
            }.toString())
        }
        val conversations = org.json.JSONArray()
            .put(org.json.JSONObject().put("id", "conversation-1").put("messages", org.json.JSONArray().put(org.json.JSONObject())))
            .put(org.json.JSONObject().put("id", "conversation-2").put("messages", org.json.JSONArray()))
        val fixture = createAuthenticatedV4Fixture(
            passphrase = passphrase,
            manifestProduct = "NOUS",
            manifestBackupType = "FULL_SYSTEM_BACKUP",
            linkedAccountsJson = """{"github":{"token":"linked-secret-value"}}""",
            conversationsJson = conversations.toString(),
            workspaceDataValue = workspace
        )
        val restored = SecureKeyVault.importEncryptedVaultBackup(fixture, passphrase)
        val report = SecureKeyVault.preflightRestoredVaultData(restored)

        assertTrue(report.isValid)
        assertEquals(4, report.formatVersion)
        assertEquals(1, report.credentialCount)
        assertEquals(1, report.linkedAccountCount)
        assertEquals(0, report.settingCount)
        assertEquals(1, report.conversationCount)
        assertEquals(1, report.malformedConversationCount)
        assertEquals(1, report.triggerRuleCount)
        assertEquals(1, report.pendingActionCount)
        assertEquals(1, report.connectorCount)
        assertEquals(1, report.preferenceFileCount)
        assertEquals(1, report.preferenceValueCount)
        assertEquals(2, report.researchWorkspaceRecordCount)
        assertFalse(report.toString().contains("fixture-secret"))
        assertFalse(report.toString().contains("connector-secret-value"))
        assertFalse(report.toString().contains("linked-secret-value"))
    }

    @Test fun v4RejectsMalformedConversationJsonDuringPreflight() {
        val passphrase = "independent fixture passphrase"
        val fixture = createAuthenticatedV4Fixture(
            passphrase = passphrase,
            manifestProduct = "NOUS",
            manifestBackupType = "FULL_SYSTEM_BACKUP",
            conversationsJson = "not-json"
        )
        val failure = assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.importEncryptedVaultBackup(fixture, passphrase)
        }
        assertEquals("Backup conversation history is not a valid JSON array.", failure.message)
    }

    @Test fun v4RejectsWorkspaceDataWithWrongTopLevelType() {
        val passphrase = "independent fixture passphrase"
        val fixture = createAuthenticatedV4Fixture(
            passphrase = passphrase,
            manifestProduct = "NOUS",
            manifestBackupType = "FULL_SYSTEM_BACKUP",
            workspaceDataValue = "not-an-object"
        )
        val failure = assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.importEncryptedVaultBackup(fixture, passphrase)
        }
        assertEquals("Authenticated workspace data must be a JSON object.", failure.message)
    }

    @Test fun v4RejectsMalformedNestedRestoreCategoriesBeforeMutation() {
        val passphrase = "independent fixture passphrase"
        val workspace = org.json.JSONObject().put("connectorTokens", org.json.JSONArray())
        val fixture = createAuthenticatedV4Fixture(
            passphrase = passphrase,
            manifestProduct = "NOUS",
            manifestBackupType = "FULL_SYSTEM_BACKUP",
            workspaceDataValue = workspace
        )
        val failure = assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.importEncryptedVaultBackup(fixture, passphrase)
        }
        assertEquals("Backup connector data must be a JSON object.", failure.message)
    }

    @Test fun v4PreflightRejectsMoreThanFiveHundredConversations() {
        val passphrase = "independent fixture passphrase"
        val conversations = org.json.JSONArray()
        repeat(501) {
            conversations.put(org.json.JSONObject().put("messages", org.json.JSONArray().put(org.json.JSONObject())))
        }
        val fixture = createAuthenticatedV4Fixture(
            passphrase = passphrase,
            manifestProduct = "NOUS",
            manifestBackupType = "FULL_SYSTEM_BACKUP",
            conversationsJson = conversations.toString()
        )
        val failure = assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.importEncryptedVaultBackup(fixture, passphrase)
        }
        assertEquals("Backup contains more than the supported 500 conversations.", failure.message)
    }

    @Test fun v4RejectsAuthenticatedManifestForDifferentProduct() {
        val passphrase = "independent fixture passphrase"
        val fixture = createAuthenticatedV4Fixture(
            passphrase = passphrase,
            manifestProduct = "OTHER_APP",
            manifestBackupType = "FULL_SYSTEM_BACKUP"
        )
        val failure = assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.importEncryptedVaultBackup(fixture, passphrase)
        }
        assertEquals("Backup manifest product does not match NOUS.", failure.message)
    }

    @Test fun v4RejectsAuthenticatedManifestWithMismatchedBackupType() {
        val passphrase = "independent fixture passphrase"
        val fixture = createAuthenticatedV4Fixture(
            passphrase = passphrase,
            manifestProduct = "NOUS",
            manifestBackupType = "PARTIAL_EXPORT"
        )
        val failure = assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.importEncryptedVaultBackup(fixture, passphrase)
        }
        assertEquals("Backup manifest type does not match the authenticated backup type.", failure.message)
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

    private fun createAuthenticatedV4Fixture(
        passphrase: String,
        manifestProduct: String,
        manifestBackupType: String,
        linkedAccountsJson: String = "{}",
        conversationsJson: String = "[]",
        workspaceDataValue: Any = org.json.JSONObject()
    ): String {
        val iterations = 310000
        val salt = ByteArray(16) { (it + 3).toByte() }
        val iv = ByteArray(12) { (it + 17).toByte() }
        val saltB64 = java.util.Base64.getEncoder().encodeToString(salt)
        val ivB64 = java.util.Base64.getEncoder().encodeToString(iv)
        val payload = org.json.JSONObject().apply {
            put("keys", org.json.JSONObject().put("fixture-provider", "fixture-secret"))
            put("linkedAccountsJson", linkedAccountsJson)
            put("settings", org.json.JSONObject())
            put("conversationsJson", conversationsJson)
            put("workspaceData", workspaceDataValue)
            put("backupManifest", org.json.JSONObject().apply {
                put("product", manifestProduct)
                put("backupType", manifestBackupType)
                put("formatVersion", 4)
            })
        }.toString().toByteArray(Charsets.UTF_8)
        val passwordChars = passphrase.toCharArray()
        val keySpec = javax.crypto.spec.PBEKeySpec(passwordChars, salt, iterations, 256)
        val keyBytes = try {
            javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(keySpec).encoded
        } finally {
            keySpec.clearPassword()
            passwordChars.fill('\u0000')
        }
        val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
        try {
            cipher.init(
                javax.crypto.Cipher.ENCRYPT_MODE,
                javax.crypto.spec.SecretKeySpec(keyBytes, "AES"),
                javax.crypto.spec.GCMParameterSpec(128, iv)
            )
            val aad = listOf(
                "product=NOUS",
                "format=nous_system_backup_v4",
                "schemaVersion=4",
                "backupType=FULL_SYSTEM_BACKUP",
                "kdf=PBKDF2-HMAC-SHA256",
                "kdfIterations=$iterations",
                "cipher=AES-256-GCM",
                "purpose=nous-system-backup-v4",
                "saltB64=$saltB64",
                "ivB64=$ivB64"
            ).joinToString("\\n").toByteArray(Charsets.UTF_8)
            cipher.updateAAD(aad)
            val encrypted = cipher.doFinal(payload)
            return org.json.JSONObject().apply {
                put("format", "nous_system_backup_v4")
                put("schemaVersion", 4)
                put("backupType", "FULL_SYSTEM_BACKUP")
                put("kdf", "PBKDF2-HMAC-SHA256")
                put("kdfIterations", iterations)
                put("cipher", "AES-256-GCM")
                put("purpose", "nous-system-backup-v4")
                put("saltB64", saltB64)
                put("ivB64", ivB64)
                put("cipherB64", java.util.Base64.getEncoder().encodeToString(encrypted))
            }.toString()
        } finally {
            keyBytes.fill(0)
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

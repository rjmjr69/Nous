package com.aetherai.app

import android.util.Base64
import org.robolectric.RuntimeEnvironment
import com.google.crypto.tink.Aead
import java.security.GeneralSecurityException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SecureKeyVaultReadPolicyTest {
    private class FixedAead(private val plaintext: ByteArray?, private val fail: Boolean = false) : Aead {
        override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray = plaintext
        override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray {
            if (fail || plaintext == null) throw GeneralSecurityException("authentication failed")
            return plaintext
        }
    }

    private class PassThroughAead : Aead {
        override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray = plaintext
        override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray = ciphertext
    }

    private fun blob(): String = Base64.encodeToString(byteArrayOf(1, 2, 3), Base64.NO_WRAP)

    @After
    fun resetVaultTestHooks() {
        SecureKeyVault.aeadForTests = null
        SecureKeyVault.credentialBlobCommitForTests = null
        SecureKeyVault.credentialBlobRollbackForTests = null
        SecureKeyVault.beforeRestoreRollbackSnapshotPersistForTests = null
        AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests = null
        AetherSettingsPreferenceWriteLock.beforeWriteForTests = null
    }

    private fun awaitBlockedOnPreferenceMonitor(thread: Thread?, timeoutMillis: Long = 2_000L): Boolean {
        if (thread == null) return false
        val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis)
        while (System.nanoTime() < deadline) {
            if (thread.state == Thread.State.BLOCKED) return true
            Thread.yield()
        }
        return thread.state == Thread.State.BLOCKED
    }

    @Test
    fun failedProviderBlobCommitDoesNotAuthorizeCachedReadbackPublication() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("provider-nondurable-commit-test", 0)
        val previousJson = """{"gemini":"previous-secret"}"""
        val previousBlob = Base64.encodeToString(previousJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        prefs.edit().clear()
            .putString("encrypted_provider_keys_b64", previousBlob)
            .putBoolean("provider_replacement_authoritative_v1", true)
            .commit()
        SecureKeyVault.aeadForTests = PassThroughAead()
        SecureKeyVault.credentialBlobCommitForTests = { editor ->
            editor.commit() // Simulate SharedPreferences exposing the rejected edit before reporting failure.
            false
        }
        try {
            val error = assertThrows(CredentialCommitNotDurableException::class.java) {
                SecureKeyVault.saveProviderKeys(context, prefs, mapOf("gemini" to "draft-secret"))
            }

            assertFalse(SecureKeyVault.shouldRefreshCredentialSnapshotAfterWriteFailure(error))
            assertTrue((error as CredentialCommitNotDurableException).rollbackDiskCommitSucceeded)
            assertEquals(previousBlob, prefs.getString("encrypted_provider_keys_b64", null))
            assertTrue(prefs.getBoolean("provider_replacement_authoritative_v1", false))
            prefs.edit().putBoolean("unrelated_setting", true).commit()
            assertEquals(mapOf("gemini" to "previous-secret"), SecureKeyVault.loadProviderKeys(context, prefs))
        } finally {
            SecureKeyVault.credentialBlobCommitForTests = null
            SecureKeyVault.aeadForTests = null
        }
    }

    @Test
    fun concurrentCredentialReadWaitsUntilFailedCommitRollbackCompletes() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("provider-read-fence-test", 0)
        val previousJson = """{"gemini":"previous-secret"}"""
        val previousBlob = Base64.encodeToString(previousJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        prefs.edit().clear()
            .putString("encrypted_provider_keys_b64", previousBlob)
            .putBoolean("provider_replacement_authoritative_v1", true)
            .commit()
        SecureKeyVault.aeadForTests = PassThroughAead()

        val candidateCommitted = CountDownLatch(1)
        val releaseCommit = CountDownLatch(1)
        val saveFailure = AtomicReference<Throwable?>(null)
        val readFailure = AtomicReference<Throwable?>(null)
        val readResult = AtomicReference<Map<String, String>?>(null)
        val readFinished = CountDownLatch(1)
        val readLockAttempted = CountDownLatch(1)
        val readThreadReference = AtomicReference<Thread?>(null)
        SecureKeyVault.credentialBlobCommitForTests = { editor ->
            editor.commit()
            candidateCommitted.countDown()
            check(releaseCommit.await(5, TimeUnit.SECONDS)) { "Test did not release credential commit." }
            false
        }

        val saveThread = Thread {
            runCatching {
                SecureKeyVault.saveProviderKeys(context, prefs, mapOf("gemini" to "rejected-candidate"))
            }.onFailure { saveFailure.set(it) }
        }
        val readThread = Thread({
            runCatching { SecureKeyVault.loadProviderKeys(context, prefs) }
                .onSuccess { readResult.set(it) }
                .onFailure { readFailure.set(it) }
            readFinished.countDown()
        }, "credential-read-test")

        try {
            saveThread.start()
            assertTrue(candidateCommitted.await(5, TimeUnit.SECONDS))
            AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests = { thread ->
                if (thread.name == "credential-read-test") {
                    readThreadReference.set(thread)
                    readLockAttempted.countDown()
                }
            }
            readThread.start()
            assertTrue(readLockAttempted.await(5, TimeUnit.SECONDS))
            assertTrue(
                "The reader must be confirmed BLOCKED on the shared preference monitor before rollback is released.",
                awaitBlockedOnPreferenceMonitor(readThreadReference.get())
            )
            assertFalse(
                "A concurrent vault read observed the unverified SharedPreferences candidate.",
                readFinished.await(100, TimeUnit.MILLISECONDS)
            )
            releaseCommit.countDown()
            saveThread.join(5_000L)
            readThread.join(5_000L)

            assertFalse(saveThread.isAlive)
            assertFalse(readThread.isAlive)
            assertTrue(saveFailure.get() is CredentialCommitNotDurableException)
            assertEquals(null, readFailure.get())
            assertEquals(mapOf("gemini" to "previous-secret"), readResult.get())
        } finally {
            releaseCommit.countDown()
            SecureKeyVault.credentialBlobCommitForTests = null
            SecureKeyVault.aeadForTests = null
        }
    }

    @Test
    fun backupExportWaitsForCredentialPreferenceSnapshotFence() {
        val context = RuntimeEnvironment.getApplication()
        val lockHeld = CountDownLatch(1)
        val releaseLock = CountDownLatch(1)
        val exportLockAttempted = CountDownLatch(1)
        val exportFinished = CountDownLatch(1)
        val exportFailure = AtomicReference<Throwable?>(null)
        val exportThreadReference = AtomicReference<Thread?>(null)
        AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests = { thread ->
            if (thread.name == "backup-export-fence-test") {
                exportThreadReference.set(thread)
                exportLockAttempted.countDown()
            }
        }
        val writerThread = Thread({
            AetherSettingsPreferenceWriteLock.withLock {
                lockHeld.countDown()
                check(releaseLock.await(5, TimeUnit.SECONDS)) { "Test did not release preference snapshot fence." }
            }
        }, "credential-writer-fence-test")
        val exportThread = Thread({
            runCatching { SecureKeyVault.snapshotBackupPreferenceFile(context, "aether_settings") }
                .onFailure { exportFailure.set(it) }
            exportFinished.countDown()
        }, "backup-export-fence-test")

        try {
            writerThread.start()
            assertTrue(lockHeld.await(5, TimeUnit.SECONDS))
            exportThread.start()
            assertTrue(exportLockAttempted.await(5, TimeUnit.SECONDS))
            assertTrue(
                "Backup export must block on the credential preference fence before reading aether_settings.",
                awaitBlockedOnPreferenceMonitor(exportThreadReference.get())
            )
            assertFalse(
                "Backup export read the aether_settings cache while a credential write fence was held.",
                exportFinished.await(100, TimeUnit.MILLISECONDS)
            )
            releaseLock.countDown()
            writerThread.join(5_000L)
            exportThread.join(5_000L)
            assertFalse(writerThread.isAlive)
            assertFalse(exportThread.isAlive)
            assertEquals(null, exportFailure.get())
        } finally {
            releaseLock.countDown()
            AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests = null
        }
    }

    @Test
    fun credentialWriterCannotSlipBetweenRestoreSnapshotAndJournalPublication() {
        val context = RuntimeEnvironment.getApplication()
        SecureKeyVault.clearSystemRestoreRollbackSnapshot(context)
        val store = ConversationStore(
            context.filesDir,
            { true },
            object : ConversationCipher {
                override fun encrypt(plaintext: String, purpose: String): String = plaintext
                override fun decrypt(ciphertext: String, purpose: String): String = ciphertext
            }
        )
        val prefs = context.getSharedPreferences("aether_settings", 0)
        val snapshotReady = CountDownLatch(1)
        val releaseSnapshot = CountDownLatch(1)
        val writerLockAttempted = CountDownLatch(1)
        val writerThreadReference = AtomicReference<Thread?>(null)
        val captureFailure = AtomicReference<Throwable?>(null)
        val writerFailure = AtomicReference<Throwable?>(null)
        SecureKeyVault.beforeRestoreRollbackSnapshotPersistForTests = {
            snapshotReady.countDown()
            check(releaseSnapshot.await(5, TimeUnit.SECONDS)) { "Test did not release restore snapshot publication." }
        }
        AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests = { thread ->
            if (thread.name == "credential-during-restore-snapshot-test") {
                writerThreadReference.set(thread)
                writerLockAttempted.countDown()
            }
        }
        val captureThread = Thread({
            runCatching { SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store) }
                .onFailure { captureFailure.set(it) }
        }, "restore-snapshot-fence-test")
        val writerThread = Thread({
            runCatching {
                SecureKeyVault.saveProviderKeys(context, prefs, mapOf("gemini" to "must-not-write"))
            }.onFailure { writerFailure.set(it) }
        }, "credential-during-restore-snapshot-test")

        try {
            captureThread.start()
            assertTrue(snapshotReady.await(5, TimeUnit.SECONDS))
            writerThread.start()
            assertTrue(writerLockAttempted.await(5, TimeUnit.SECONDS))
            assertTrue(
                "Credential writer must block until rollback snapshot and journal are durably published.",
                awaitBlockedOnPreferenceMonitor(writerThreadReference.get())
            )
            releaseSnapshot.countDown()
            captureThread.join(5_000L)
            writerThread.join(5_000L)
            assertFalse(captureThread.isAlive)
            assertFalse(writerThread.isAlive)
            assertEquals(null, captureFailure.get())
            assertTrue("Credential writes must be rejected while restore rollback is unresolved.", writerFailure.get() is IllegalArgumentException)
            assertTrue(SecureKeyVault.hasUnresolvedSystemRestoreRollback(context))
        } finally {
            releaseSnapshot.countDown()
            captureThread.join(5_000L)
            writerThread.join(5_000L)
            SecureKeyVault.beforeRestoreRollbackSnapshotPersistForTests = null
            AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests = null
            SecureKeyVault.clearSystemRestoreRollbackSnapshot(context)
        }
    }

    @Test
    fun failedLinkedAccountBlobCommitDoesNotAuthorizeCachedReadbackPublication() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("linked-nondurable-commit-test", 0)
        val previousJson = """{"openrouter":{"providerId":"openrouter","accountLabel":"previous"}}"""
        val previousBlob = Base64.encodeToString(previousJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        prefs.edit().clear()
            .putString("encrypted_linked_accounts_b64", previousBlob)
            .putBoolean("linked_accounts_replacement_authoritative_v1", false)
            .commit()
        // SharedPreferences may expose a failed write in memory. Keep test decryption valid so
        // this regression isolates rollback and publication policy rather than AEAD failure.
        SecureKeyVault.aeadForTests = PassThroughAead()
        SecureKeyVault.credentialBlobCommitForTests = { editor ->
            editor.commit()
            false
        }
        try {
            val error = assertThrows(CredentialCommitNotDurableException::class.java) {
                SecureKeyVault.saveLinkedAccountsJson(
                    context,
                    prefs,
                    """{"openrouter":{"providerId":"openrouter","accountLabel":"draft"}}"""
                )
            }

            assertFalse(SecureKeyVault.shouldRefreshCredentialSnapshotAfterWriteFailure(error))
            assertTrue((error as CredentialCommitNotDurableException).rollbackDiskCommitSucceeded)
            assertEquals(previousBlob, prefs.getString("encrypted_linked_accounts_b64", null))
            assertFalse(prefs.getBoolean("linked_accounts_replacement_authoritative_v1", false))
            prefs.edit().putBoolean("unrelated_setting", true).commit()
            assertEquals(previousJson, SecureKeyVault.loadLinkedAccountsJson(context, prefs))
        } finally {
            SecureKeyVault.credentialBlobCommitForTests = null
            SecureKeyVault.aeadForTests = null
        }
    }

    @Test
    fun failedCredentialCommitRestoresMalformedAuthorityMarkerWithoutChangingItsType() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("provider-marker-type-rollback-test", 0)
        val previousJson = """{"gemini":"previous-secret"}"""
        val previousBlob = Base64.encodeToString(previousJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        prefs.edit().clear()
            .putString("encrypted_provider_keys_b64", previousBlob)
            .putString("provider_replacement_authoritative_v1", "legacy-corrupt-marker")
            .commit()
        SecureKeyVault.aeadForTests = PassThroughAead()
        SecureKeyVault.credentialBlobCommitForTests = { editor ->
            editor.commit()
            false
        }
        try {
            val error = assertThrows(CredentialCommitNotDurableException::class.java) {
                SecureKeyVault.saveProviderKeys(context, prefs, mapOf("gemini" to "rejected-draft"))
            }

            assertTrue(error.rollbackDiskCommitSucceeded)
            assertEquals(previousBlob, prefs.getString("encrypted_provider_keys_b64", null))
            assertEquals("legacy-corrupt-marker", prefs.getString("provider_replacement_authoritative_v1", null))
            assertThrows(SecureVaultReadException::class.java) { SecureKeyVault.loadProviderKeys(context, prefs) }
        } finally {
            SecureKeyVault.credentialBlobCommitForTests = null
            SecureKeyVault.aeadForTests = null
        }
    }

    @Test
    fun failedCacheRollbackIsReportedAndDoesNotPublishRejectedCredentialValue() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("provider-rollback-failure-test", 0)
        prefs.edit().clear().commit()
        SecureKeyVault.aeadForTests = PassThroughAead()
        SecureKeyVault.credentialBlobCommitForTests = { editor ->
            editor.commit()
            false
        }
        SecureKeyVault.credentialBlobRollbackForTests = { editor ->
            editor.commit() // Restore the in-memory/disk value, but report uncertain durability.
            false
        }
        try {
            val error = assertThrows(CredentialCommitNotDurableException::class.java) {
                SecureKeyVault.saveProviderKeys(context, prefs, mapOf("gemini" to "rejected-draft"))
            }

            assertFalse(error.rollbackDiskCommitSucceeded)
            assertEquals(emptyMap<String, String>(), SecureKeyVault.loadProviderKeys(context, prefs))
            assertFalse(prefs.contains("encrypted_provider_keys_b64"))
            assertFalse(prefs.getBoolean("provider_replacement_authoritative_v1", false))
            // A later unrelated writer may flush the in-memory preference map. It must
            // flush the restored snapshot, never the rejected credential candidate.
            assertTrue(
                AetherSettingsPreferenceWriteLock.commit(
                    prefs.edit().putBoolean("unrelated_setting", true)
                )
            )
            assertFalse(prefs.contains("encrypted_provider_keys_b64"))
            assertFalse(prefs.getBoolean("provider_replacement_authoritative_v1", false))
        } finally {
            SecureKeyVault.credentialBlobCommitForTests = null
            SecureKeyVault.credentialBlobRollbackForTests = null
            SecureKeyVault.aeadForTests = null
        }
    }

    @Test
    fun failedCredentialCommitRestoresAStringSetAuthorityMarkerWithoutCoercion() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("provider-rollback-set-marker-test", 0)
        val previousJson = """{"gemini":"previous-secret"}"""
        val previousBlob = Base64.encodeToString(previousJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        val malformedMarker = setOf("legacy-marker", "untrusted")
        prefs.edit().clear()
            .putString("encrypted_provider_keys_b64", previousBlob)
            .putStringSet("provider_replacement_authoritative_v1", malformedMarker)
            .commit()
        SecureKeyVault.aeadForTests = PassThroughAead()
        SecureKeyVault.credentialBlobCommitForTests = { editor ->
            editor.commit()
            false
        }
        try {
            val error = assertThrows(CredentialCommitNotDurableException::class.java) {
                SecureKeyVault.saveProviderKeys(context, prefs, mapOf("gemini" to "draft-secret"))
            }

            assertTrue((error as CredentialCommitNotDurableException).rollbackDiskCommitSucceeded)
            assertEquals(previousBlob, prefs.getString("encrypted_provider_keys_b64", null))
            assertEquals(malformedMarker, prefs.getStringSet("provider_replacement_authoritative_v1", emptySet()))
            assertThrows(SecureVaultReadException::class.java) {
                SecureKeyVault.loadProviderKeys(context, prefs)
            }
        } finally {
            SecureKeyVault.credentialBlobCommitForTests = null
            SecureKeyVault.credentialBlobRollbackForTests = null
            SecureKeyVault.aeadForTests = null
        }
    }

    @Test
    fun postCommitCleanupFailureStillAllowsAuthoritativeReadback() {
        assertTrue(
            SecureKeyVault.shouldRefreshCredentialSnapshotAfterWriteFailure(
                IllegalStateException("Legacy cleanup failed after encrypted blob commit.")
            )
        )
    }

    @Test fun interruptedProviderMigrationResumesPlaintextCleanupAfterAuthenticatedReplacement() {
        val prefs = RuntimeEnvironment.getApplication().getSharedPreferences("provider-cleanup-test", 0)
        prefs.edit().clear()
            .putBoolean("provider_replacement_authoritative_v1", true)
            .putString("encrypted_provider_keys_b64", blob())
            .putString("provider_keys_json", """{"gemini":"legacy"}""")
            .putString("gemini_key", "legacy")
            .commit()

        SecureKeyVault.resumeLegacyProviderCredentialCleanupIfNeeded(
            prefs, FixedAead("""{"gemini":"encrypted"}""".toByteArray())
        )

        assertFalse(prefs.contains("provider_keys_json"))
        assertFalse(prefs.contains("gemini_key"))
    }

    @Test fun providerMigrationDoesNotDeletePlaintextWhenEncryptedReplacementCannotAuthenticate() {
        val prefs = RuntimeEnvironment.getApplication().getSharedPreferences("provider-cleanup-auth-fail-test", 0)
        prefs.edit().clear()
            .putBoolean("provider_replacement_authoritative_v1", true)
            .putString("encrypted_provider_keys_b64", blob())
            .putString("gemini_key", "legacy")
            .commit()

        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.resumeLegacyProviderCredentialCleanupIfNeeded(prefs, FixedAead(null, fail = true))
        }
        assertTrue(prefs.contains("gemini_key"))
    }

    @Test fun authoritativeLinkedAccountMarkerWithoutEncryptedBlobFailsClosed() {
        val prefs = RuntimeEnvironment.getApplication().getSharedPreferences("linked-cleanup-missing-blob-test", 0)
        prefs.edit().clear()
            .putBoolean("linked_accounts_replacement_authoritative_v1", true)
            .putString("linked_provider_accounts_json", """{"openrouter":{"providerId":"openrouter"}}""")
            .commit()

        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.resumeLegacyLinkedAccountCleanupIfNeeded(prefs, FixedAead("{}".toByteArray()))
        }
        assertTrue(prefs.contains("linked_provider_accounts_json"))
    }

    @Test fun interruptedLinkedAccountMigrationResumesPlaintextCleanupAfterAuthenticatedReplacement() {
        val prefs = RuntimeEnvironment.getApplication().getSharedPreferences("linked-cleanup-test", 0)
        prefs.edit().clear()
            .putBoolean("linked_accounts_replacement_authoritative_v1", true)
            .putString("encrypted_linked_accounts_b64", blob())
            .putString("linked_provider_accounts_json", """{"openrouter":{"providerId":"openrouter"}}""")
            .commit()

        SecureKeyVault.resumeLegacyLinkedAccountCleanupIfNeeded(
            prefs, FixedAead("{}".toByteArray())
        )

        assertFalse(prefs.contains("linked_provider_accounts_json"))
    }

    @Test fun providerCredentialAuthenticationFailureIsNotConvertedToEmptyMap() {
        val error = assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeProviderKeysBlob(FixedAead(null, fail = true), blob())
        }
        assertEquals(true, error.message?.contains("original encrypted data was preserved") == true)
    }

    @Test fun malformedAuthenticatedProviderPayloadIsNotSilentlyDiscarded() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeProviderKeysBlob(FixedAead("not-json".toByteArray()), blob())
        }
    }

    @Test fun validProviderCredentialPayloadIsDecoded() {
        val aead = FixedAead("""{"gemini":"secret-value","openai":""}""".toByteArray())
        assertEquals(mapOf("gemini" to "secret-value"), SecureKeyVault.decodeProviderKeysBlob(aead, blob()))
    }

    @Test fun linkedAccountAuthenticationFailureIsNotConvertedToEmptyObject() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeLinkedAccountsBlob(FixedAead(null, fail = true), blob())
        }
    }

    @Test fun malformedAuthenticatedLinkedAccountPayloadIsNotSilentlyDiscarded() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.decodeLinkedAccountsBlob(FixedAead("[]".toByteArray()), blob())
        }
    }

    @Test fun ordinaryCredentialWritesAreRejectedAfterStartupReadFailure() {
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.requireProviderKeyWriteAllowed(
                startupReadFailureActive = true,
                allowUnreadableExisting = false
            )
        }
    }

    @Test fun authenticatedRestoreIsTheOnlyWritePathAllowedAfterStartupReadFailure() {
        SecureKeyVault.requireProviderKeyWriteAllowed(
            startupReadFailureActive = true,
            allowUnreadableExisting = true
        )
    }

    @Test fun emptyBackupCannotReplaceAnUnreadableCredentialDomain() {
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.requireNonEmptyRecoveryDomains(
                providerKeyCount = 0,
                linkedAccountCount = 0,
                providerReadFailureActive = true,
                linkedReadFailureActive = true
            )
        }
    }

    @Test fun authenticatedBackupMustContainDataForEachUnreadableDomain() {
        SecureKeyVault.requireNonEmptyRecoveryDomains(
            providerKeyCount = 1,
            linkedAccountCount = 1,
            providerReadFailureActive = true,
            linkedReadFailureActive = true
        )
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.requireNonEmptyRecoveryDomains(
                providerKeyCount = 1,
                linkedAccountCount = 0,
                providerReadFailureActive = false,
                linkedReadFailureActive = true
            )
        }
    }

    @Test fun portableBackupsRejectDeviceLocalCredentialReplacementAuthorityMarkers() {
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("provider_replacement_authoritative_v1"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("linked_accounts_replacement_authoritative_v1"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("providerReplacementAuthoritativeV1"))
    }

    @Test fun restorablePreferenceKeysRejectLegacyLinkedAccountAliasesCaseInsensitively() {
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("linked_provider_accounts_json"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("linkedProviderAccountsJson"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("encryptedLinkedAccountsB64"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("OWNER_APP_LOCK_ENABLED"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("android_assistant_bridge_enabled"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("androidAssistantBridgeEnabled"))
        assertTrue(SecureKeyVault.isRestorableBackupPreferenceKey("theme_mode"))
    }

    @Test fun successfulRestoreRollbackPreservesPreviousCredentialReadBarriers() {
        val state = SecureKeyVault.credentialReadFailureStateAfterRestoreRollback(
            previousProviderFailureActive = true,
            previousLinkedAccountsFailureActive = false,
            rollbackFailures = emptyList()
        )
        assertTrue(state.providerKeys)
        assertFalse(state.linkedAccounts)
    }

    @Test fun incompleteSettingsRollbackReactivatesBothCredentialWriteBarriers() {
        val state = SecureKeyVault.credentialReadFailureStateAfterRestoreRollback(
            previousProviderFailureActive = false,
            previousLinkedAccountsFailureActive = false,
            rollbackFailures = listOf("aether_settings")
        )
        assertTrue(state.providerKeys)
        assertTrue(state.linkedAccounts)
    }

    @Test fun conversationRollbackFailureBlocksCredentialWritesUntilJournalRecovery() {
        val state = SecureKeyVault.credentialReadFailureStateAfterRestoreRollback(
            previousProviderFailureActive = false,
            previousLinkedAccountsFailureActive = false,
            rollbackFailures = listOf("conversation_history")
        )
        assertTrue(state.providerKeys)
        assertTrue(state.linkedAccounts)
    }

    @Test fun fullBackupIsBlockedWhenEitherCredentialDomainIsUnreadableOrRollbackIsPending() {
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.requireFullBackupCredentialState(true, false, false)
        }
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.requireFullBackupCredentialState(false, true, false)
        }
        assertThrows(IllegalArgumentException::class.java) {
            SecureKeyVault.requireFullBackupCredentialState(false, false, true)
        }
    }

    @Test fun healthyEmptyCredentialDomainsRemainEligibleForFullBackup() {
        SecureKeyVault.requireFullBackupCredentialState(false, false, false)
    }

    @Test fun legacyLinkedAccountsAreMergedWithoutOverwritingEncryptedRecords() {
        val (mergedJson, rejected) = SecureKeyVault.mergeLinkedAccountsJsonPreservingInvalid(
            """{"gemini":{"providerId":"gemini","accountLabel":"encrypted"}}""",
            """{"gemini":{"providerId":"gemini","accountLabel":"legacy"},"openai":{"providerId":"openai","accountLabel":"legacy-openai"}}"""
        )
        assertEquals(false, rejected)
        val merged = org.json.JSONObject(mergedJson)
        assertEquals("encrypted", merged.getJSONObject("gemini").getString("accountLabel"))
        assertEquals("legacy-openai", merged.getJSONObject("openai").getString("accountLabel"))
    }

    @Test
    fun malformedProviderMarkerCanBeRepairedByAuthenticatedReplacement() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("malformed-provider-marker-repair", 0)
        val previousBlob = Base64.encodeToString("""{"gemini":"old"}""".toByteArray(), Base64.NO_WRAP)
        prefs.edit().clear()
            .putString("encrypted_provider_keys_b64", previousBlob)
            .putString("provider_replacement_authoritative_v1", "malformed-marker")
            .commit()
        SecureKeyVault.aeadForTests = PassThroughAead()

        SecureKeyVault.saveProviderKeysFromVerifiedRestore(
            context,
            prefs,
            mapOf("gemini" to "repaired"),
            replaceUnreadableExisting = true
        )

        assertEquals(true, prefs.getBoolean("provider_replacement_authoritative_v1", false))
        assertEquals(mapOf("gemini" to "repaired"), SecureKeyVault.loadProviderKeys(context, prefs))
    }

    @Test
    fun failedProviderReplacementRestoresMalformedMarkerRawValue() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("malformed-provider-marker-rollback", 0)
        val previousBlob = Base64.encodeToString("""{"gemini":"old"}""".toByteArray(), Base64.NO_WRAP)
        prefs.edit().clear()
            .putString("encrypted_provider_keys_b64", previousBlob)
            .putString("provider_replacement_authoritative_v1", "malformed-marker")
            .commit()
        SecureKeyVault.aeadForTests = PassThroughAead()
        SecureKeyVault.credentialBlobCommitForTests = { editor -> editor.commit(); false }

        val error = assertThrows(CredentialCommitNotDurableException::class.java) {
            SecureKeyVault.saveProviderKeysFromVerifiedRestore(
                context,
                prefs,
                mapOf("gemini" to "rejected"),
                replaceUnreadableExisting = true
            )
        }

        assertTrue(error.rollbackDiskCommitSucceeded)
        assertEquals(previousBlob, prefs.getString("encrypted_provider_keys_b64", null))
        assertEquals("malformed-marker", prefs.all["provider_replacement_authoritative_v1"])
        prefs.edit().putBoolean("unrelated-setting", true).commit()
        assertEquals("malformed-marker", prefs.all["provider_replacement_authoritative_v1"])
        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.loadProviderKeys(context, prefs)
        }
    }

    @Test
    fun malformedLinkedAccountMarkerCanBeRepairedByAuthenticatedRestore() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("malformed-linked-marker-repair", 0)
        val previousBlob = Base64.encodeToString("""{"old":{}}""".toByteArray(), Base64.NO_WRAP)
        prefs.edit().clear()
            .putString("encrypted_linked_accounts_b64", previousBlob)
            .putString("linked_accounts_replacement_authoritative_v1", "malformed-marker")
            .commit()
        SecureKeyVault.aeadForTests = PassThroughAead()

        SecureKeyVault.saveLinkedAccountsJsonFromVerifiedRestore(
            context,
            prefs,
            """{"gemini":{"accountId":"repaired"}}""",
            replaceUnreadableExisting = true
        )

        assertEquals(true, prefs.getBoolean("linked_accounts_replacement_authoritative_v1", false))
        assertEquals("""{"gemini":{"accountId":"repaired"}}""", SecureKeyVault.loadLinkedAccountsJson(context, prefs))
    }

    @Test
    fun failedLinkedAccountReplacementRestoresMalformedMarkerRawValue() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("malformed-linked-marker-rollback", 0)
        val previousBlob = Base64.encodeToString("""{"old":{}}""".toByteArray(), Base64.NO_WRAP)
        prefs.edit().clear()
            .putString("encrypted_linked_accounts_b64", previousBlob)
            .putString("linked_accounts_replacement_authoritative_v1", "malformed-marker")
            .commit()
        SecureKeyVault.aeadForTests = PassThroughAead()
        SecureKeyVault.credentialBlobCommitForTests = { editor -> editor.commit(); false }

        val error = assertThrows(CredentialCommitNotDurableException::class.java) {
            SecureKeyVault.saveLinkedAccountsJsonFromVerifiedRestore(
                context,
                prefs,
                """{"gemini":{"accountId":"rejected"}}""",
                replaceUnreadableExisting = true
            )
        }

        assertTrue(error.rollbackDiskCommitSucceeded)
        assertEquals(previousBlob, prefs.getString("encrypted_linked_accounts_b64", null))
        assertEquals("malformed-marker", prefs.all["linked_accounts_replacement_authoritative_v1"])
        prefs.edit().putBoolean("unrelated-setting", true).commit()
        assertEquals("malformed-marker", prefs.all["linked_accounts_replacement_authoritative_v1"])
    }

    @Test
    fun ordinaryCredentialReadFailsClosedForMalformedAuthorityMarker() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("malformed-provider-marker-read", 0)
        prefs.edit().clear().putString("provider_replacement_authoritative_v1", "malformed-marker").commit()
        SecureKeyVault.aeadForTests = PassThroughAead()

        assertThrows(SecureVaultReadException::class.java) {
            SecureKeyVault.loadProviderKeys(context, prefs)
        }
    }


    @Test
    fun concurrentAssistantConsentWriteCannotPersistCredentialCandidateBeforeRollback() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("credential-assistant-write-serialization-test", 0)
        val previousJson = """{"gemini":"previous-secret"}"""
        val previousBlob = Base64.encodeToString(previousJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        prefs.edit().clear()
            .putString("encrypted_provider_keys_b64", previousBlob)
            .putBoolean("provider_replacement_authoritative_v1", true)
            .commit()
        SecureKeyVault.aeadForTests = PassThroughAead()

        val primaryCommitEntered = CountDownLatch(1)
        val allowPrimaryFailure = CountDownLatch(1)
        val saveFailure = AtomicReference<Throwable?>(null)
        SecureKeyVault.credentialBlobCommitForTests = { editor ->
            editor.commit() // Expose the candidate in the cache and disk before simulating failure.
            primaryCommitEntered.countDown()
            check(allowPrimaryFailure.await(5, TimeUnit.SECONDS))
            false
        }

        val saveThread = Thread {
            try {
                SecureKeyVault.saveProviderKeys(context, prefs, mapOf("gemini" to "rejected-candidate"))
            } catch (error: Throwable) {
                saveFailure.set(error)
            }
        }
        saveThread.start()
        assertTrue(primaryCommitEntered.await(5, TimeUnit.SECONDS))

        val writerLockAttempted = CountDownLatch(1)
        val writerThreadReference = AtomicReference<Thread?>(null)
        val writerFinished = CountDownLatch(1)
        AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests = { thread ->
            if (thread.name == "assistant-consent-writer") {
                writerThreadReference.set(thread)
                writerLockAttempted.countDown()
            }
        }
        val assistantWriter = Thread({
            AetherSettingsPreferenceWriteLock.commitBoolean(
                prefs,
                "android_assistant_bridge_enabled",
                true
            )
            writerFinished.countDown()
        }, "assistant-consent-writer")
        assistantWriter.start()
        assertTrue(writerLockAttempted.await(5, TimeUnit.SECONDS))
        assertTrue(
            "The consent writer must be confirmed BLOCKED on the shared preference monitor before rollback is released.",
            awaitBlockedOnPreferenceMonitor(writerThreadReference.get())
        )
        // The assistant writer must remain outside the shared preference lock until rollback finishes.
        assertFalse(writerFinished.await(100, TimeUnit.MILLISECONDS))

        allowPrimaryFailure.countDown()
        saveThread.join(5_000)
        assistantWriter.join(5_000)

        assertFalse(saveThread.isAlive)
        assertFalse(assistantWriter.isAlive)
        assertTrue(saveFailure.get() is CredentialCommitNotDurableException)
        assertTrue(prefs.getBoolean("android_assistant_bridge_enabled", false))
        assertEquals(previousBlob, prefs.getString("encrypted_provider_keys_b64", null))
        assertTrue(prefs.getBoolean("provider_replacement_authoritative_v1", false))
        assertEquals(mapOf("gemini" to "previous-secret"), SecureKeyVault.loadProviderKeys(context, prefs))
    }


    @Test
    fun credentialCommitFailureRecoveryPolicyDistinguishesRollbackOutcome() {
        val rollbackFailed = CredentialCommitNotDurableException(
            "disk rollback not confirmed",
            rollbackDiskCommitSucceeded = false
        )
        val rollbackSucceeded = CredentialCommitNotDurableException(
            "previous value restored",
            rollbackDiskCommitSucceeded = true
        )
        val cleanupFailure = SecureKeyVault.CredentialCleanupException("legacy cleanup pending")

        assertTrue(SecureKeyVault.credentialCommitFailureRequiresRecovery(rollbackFailed))
        assertFalse(SecureKeyVault.credentialCommitFailureRequiresRecovery(rollbackSucceeded))
        assertFalse(SecureKeyVault.shouldRefreshCredentialSnapshotAfterWriteFailure(rollbackFailed))
        assertFalse(SecureKeyVault.shouldRefreshCredentialSnapshotAfterWriteFailure(rollbackSucceeded))
        assertTrue(SecureKeyVault.shouldRefreshCredentialSnapshotAfterWriteFailure(cleanupFailure))
    }
}

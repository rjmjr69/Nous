package com.aetherai.app

import android.content.Context
import com.google.crypto.tink.Aead
import com.aetherai.app.data.ChatMessage
import com.aetherai.app.data.NousDeepControlGuard
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.junit.rules.TemporaryFolder

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SystemRestoreTransactionTest {
    private class PassThroughAead : Aead {
        override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray = plaintext
        override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray = ciphertext
    }
    @get:Rule val tmp = TemporaryFolder()

    @After fun cleanup() {
        val context = RuntimeEnvironment.getApplication()
        SecureKeyVault.clearSystemRestoreRollbackSnapshot(context)
        val journal = java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.enc")
        if (journal.isDirectory) journal.deleteRecursively() else journal.delete()
        java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.committed").delete()
        java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.committed.tmp").delete()
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        prefs.edit().remove("build236_restore_rollback_test")
            .remove("build236_restore_rollback_test_set")
            .remove("build236_restore_crash_test")
            .remove("build236_restore_commit_test")
            .remove("build236_restore_rollback_terminal_test")
            .remove("restore_test_theme_mode")
            .remove("restore_test_top_level_setting")
            .remove("provider_keys_json").commit()
        context.getSharedPreferences("nous_assistant_persona", Context.MODE_PRIVATE)
            .edit().remove("restore_test_assistant_name").commit()
        context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
            .edit().clear().commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()
    }

    @Test fun topLevelSettingsRestoreWritesOnlyAllowedValuesAndVerifiesReadBack() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        prefs.edit().remove("restore_test_top_level_setting").remove("provider_keys_json").commit()
        val count = SecureKeyVault.restoreSettingsPreferenceValues(
            context,
            mapOf(
                "restore_test_top_level_setting" to "restored",
                "provider_keys_json" to "must-not-import"
            )
        )
        assertEquals(1, count)
        assertEquals("restored", prefs.getString("restore_test_top_level_setting", null))
        assertFalse(prefs.contains("provider_keys_json"))
    }

    @Test fun workspacePreferenceRestoreOnlyAppliesSelectedAllowlistedValuesAndVerifiesReadBack() {
        val context = RuntimeEnvironment.getApplication() as Context
        val settingsPrefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val personaPrefs = context.getSharedPreferences("nous_assistant_persona", Context.MODE_PRIVATE)
        settingsPrefs.edit().remove("restore_test_theme_mode").remove("provider_keys_json").commit()
        personaPrefs.edit().remove("restore_test_assistant_name").commit()
        val workspace = org.json.JSONObject().put("preferenceFiles", org.json.JSONObject()
            .put("aether_settings", org.json.JSONObject()
                .put("restore_test_theme_mode", "dark")
                .put("provider_keys_json", "must-not-import"))
            .put("nous_assistant_persona", org.json.JSONObject()
                .put("restore_test_assistant_name", "NOUS")))
        assertEquals(1, SecureKeyVault.countRestorableWorkspacePreferenceValues(
            workspace.toString(), restoreSettings = true, restoreAssistantData = false
        ))
        SecureKeyVault.restoreWorkspaceData(
            context = context,
            rawJson = workspace.toString(),
            restoreTriggers = false,
            restoreSettings = true,
            restoreAssistantData = false,
            restoreConnectorTokens = false,
            restoreResearchWorkspace = false
        )
        assertEquals("dark", settingsPrefs.getString("restore_test_theme_mode", null))
        assertFalse(settingsPrefs.contains("provider_keys_json"))
        assertFalse(personaPrefs.contains("restore_test_assistant_name"))
    }

    @Test fun rollbackRestoresExactPreferencesAndRemovesOnlyNewConversations() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val marker = "build236_restore_rollback_test"
        val setMarker = "build236_restore_rollback_test_set"
        prefs.edit().remove(marker).putStringSet(setMarker, setOf("original", "preserve")).commit()
        val store = ConversationStore(tmp.root, { true }, TestConversationCipher())
        val existingId = store.newId()
        store.save(existingId, listOf(ChatMessage(text = "Existing owner conversation", fromUser = true)))
        var snapshot = SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        prefs.edit().putString(marker, "mutated").putStringSet(setMarker, setOf("new")).commit()
        val addedId = store.newId()
        snapshot = SecureKeyVault.recordRestoreConversationIntent(context, snapshot, addedId)
        store.save(addedId, listOf(ChatMessage(text = "New imported conversation", fromUser = true)))
        // Simulate an unrelated chat autosaving while restore is in progress. It is not in the
        // restore journal and must survive a rollback.
        val concurrentId = store.newId()
        store.save(concurrentId, listOf(ChatMessage(text = "Concurrent owner conversation", fromUser = true)))
        val failures = SecureKeyVault.rollbackSystemRestore(context, store, snapshot)
        assertTrue("Rollback failures: $failures", failures.isEmpty())
        assertFalse(prefs.contains(marker))
        assertEquals(setOf("original", "preserve"), prefs.getStringSet(setMarker, emptySet()))
        assertEquals(setOf(existingId, concurrentId), store.list().map { it.id }.toSet())
        assertEquals("Existing owner conversation", store.load(existingId).single().text)
        assertEquals("Concurrent owner conversation", store.load(concurrentId).single().text)
        assertTrue(store.load(addedId).isEmpty())
    }

    @Test fun unresolvedRestoreNeverPublishesImportedDeepControlPolicy() {
        val context = RuntimeEnvironment.getApplication() as Context
        val policyPrefs = context.getSharedPreferences("nous_deep_control_guard_v1", Context.MODE_PRIVATE)
        policyPrefs.edit().clear().commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()
        val previousPolicy = NousDeepControlGuard.loadPolicy(context)
        val store = ConversationStore(tmp.newFolder("unresolved-policy"), { true }, TestConversationCipher())
        val snapshot = SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)

        val importedPolicy = org.json.JSONObject().apply {
            put("accessibilityUiEnabled", true)
            put("requirePerActionConfirm", false)
            put("allowedPackages", org.json.JSONArray(listOf("com.example.imported")))
            put("blockedPackages", org.json.JSONArray())
            put("scheduledHeartbeatEnabled", true)
            put("heartbeatIntervalMinutes", 15)
            put("assistantLockScreenAllowed", true)
            put("mediaControlEnabled", true)
            put("armedUntilMillis", System.currentTimeMillis() + 60_000L)
        }
        policyPrefs.edit().putString("policy_json", importedPolicy.toString()).commit()
        NousDeepControlGuard.resetPolicySnapshotForTests()

        val effectiveDuringRecovery = NousDeepControlGuard.loadPolicy(context)
        assertFalse(effectiveDuringRecovery.accessibilityUiEnabled)
        assertFalse(effectiveDuringRecovery.scheduledHeartbeatEnabled)
        assertFalse(
            NousDeepControlGuard.persistPolicyForReconciliation(
                context,
                effectiveDuringRecovery.copy(scheduledHeartbeatEnabled = true)
            ) != null
        )
        val authorization = NousDeepControlGuard.authorizeAndRecord(
            context,
            capability = "SMS_REPLY",
            target = "notification=restore-in-progress"
        )
        assertFalse(authorization.first)
        assertFalse(policyPrefs.contains("audit_json"))

        val failures = SecureKeyVault.rollbackSystemRestore(context, store, snapshot)
        assertTrue("Rollback failures: $failures", failures.isEmpty())
        assertEquals(previousPolicy, NousDeepControlGuard.reloadConfirmedPolicyFromStorage(context))
    }

    @Test fun startupRecoveryRollsBackInterruptedRestore() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val marker = "build236_restore_crash_test"
        prefs.edit().remove(marker).commit()
        val store = ConversationStore(tmp.newFolder("crash-recovery"), { true }, TestConversationCipher())
        var snapshot = SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        val importedId = store.newId()
        snapshot = SecureKeyVault.recordRestoreConversationIntent(context, snapshot, importedId)
        store.save(importedId, listOf(ChatMessage(text = "Interrupted imported chat", fromUser = true)))
        prefs.edit().putString(marker, "partially-restored").commit()
        val notice = SecureKeyVault.recoverPendingSystemRestore(context, store)
        assertTrue(notice?.contains("safely rolled back") == true)
        assertFalse(prefs.contains(marker))
        assertTrue(store.load(importedId).isEmpty())
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
    }

    @Test fun completedRollbackIsNotReplayedWhenJournalCleanupFails() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val markerKey = "build236_restore_rollback_terminal_test"
        prefs.edit().putString(markerKey, "original").commit()
        val store = ConversationStore(tmp.newFolder("rollback-terminal"), { true }, TestConversationCipher())
        val snapshot = SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        prefs.edit().putString(markerKey, "partially-restored").commit()

        val journal = java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.enc")
        val terminal = java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.committed")
        assertTrue(journal.delete())
        assertTrue(journal.mkdir())
        val blocker = java.io.File(journal, "blocker")
        blocker.writeText("keep journal undeletable")

        val failures = SecureKeyVault.rollbackSystemRestore(context, store, snapshot)
        assertTrue(failures.contains("restore_journal_cleanup"))
        assertTrue(terminal.exists())
        assertEquals("original", prefs.getString(markerKey, null))

        // A legitimate write after rollback must not be undone by startup recovery.
        prefs.edit().putString(markerKey, "post-rollback-write").commit()
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
        assertEquals("post-rollback-write", prefs.getString(markerKey, null))
        assertTrue(terminal.exists())

        assertTrue(blocker.delete())
        assertTrue(journal.delete())
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
        assertFalse(terminal.exists())
        prefs.edit().remove(markerKey).commit()
    }

    @Test fun committedRestoreJournalIsCleanedWithoutRollingBackSuccessfulData() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val marker = "build236_restore_commit_test"
        prefs.edit().remove(marker).commit()
        val store = ConversationStore(tmp.newFolder("committed-recovery"), { true }, TestConversationCipher())
        SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        prefs.edit().putString(marker, "restored").commit()
        assertTrue(SecureKeyVault.markSystemRestoreCommitted(context))
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
        assertEquals("restored", prefs.getString(marker, null))
    }

    @Test fun committedRestoreKeepsCommitMarkerWhenJournalCleanupFails() {
        val context = RuntimeEnvironment.getApplication() as Context
        val store = ConversationStore(tmp.newFolder("committed-cleanup-failure"), { true }, TestConversationCipher())
        SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        assertTrue(SecureKeyVault.markSystemRestoreCommitted(context))
        val journal = java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.enc")
        val marker = java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.committed")
        assertTrue(journal.delete())
        assertTrue(journal.mkdir())
        val blocker = java.io.File(journal, "blocker")
        blocker.writeText("keep journal undeletable")
        assertFalse(SecureKeyVault.clearSystemRestoreRollbackSnapshot(context))
        assertTrue(marker.exists())
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
        assertTrue(marker.exists())
        assertTrue(blocker.delete())
        assertTrue(journal.delete())
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
        assertFalse(marker.exists())
    }
    @Test fun committedRestoreCannotBeRolledBackByLaterFailureHandler() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val markerKey = "build378_restore_committed_finality_test"
        prefs.edit().putString(markerKey, "previous").commit()
        val store = ConversationStore(tmp.newFolder("committed-finality"), { true }, TestConversationCipher())
        val snapshot = SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)

        prefs.edit().putString(markerKey, "restored").commit()
        assertTrue(SecureKeyVault.markSystemRestoreCommitted(context))

        val failures = SecureKeyVault.rollbackSystemRestore(context, store, snapshot)
        assertEquals(listOf("restore_already_committed"), failures)
        assertEquals("restored", prefs.getString(markerKey, null))
        assertTrue(java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.committed").exists())

        // Startup cleanup recognizes COMMITTED as terminal and must never restore the old snapshot.
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
        assertEquals("restored", prefs.getString(markerKey, null))
        assertFalse(java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.committed").exists())
        prefs.edit().remove(markerKey).commit()
    }

    @Test fun schedulerGenerationAndPendingMarkersAreNeverPortableBackupPreferences() {
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("scheduler_reconciliation_generation"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("scheduler_reconciliation_pending"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("schedulerReconciliationGeneration"))
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("scheduler-reconciliation-pending"))
    }

    @Test fun memoryEnabledPreferenceRestoresWithoutFactsAndMissingFactIdsAreGeneratedOnce() {
        val context = RuntimeEnvironment.getApplication() as Context
        val memoryPrefs = context.getSharedPreferences("nous_persistent_memory", Context.MODE_PRIVATE)
        memoryPrefs.edit().clear().commit()
        SecureKeyVault.aeadForTests = PassThroughAead()
        try {
            val factsWithoutIds = org.json.JSONArray().put(
                org.json.JSONObject()
                    .put("category", "Preference")
                    .put("content", "Keep the memory setting independent of fact count.")
                    .put("updatedAtMs", 123L)
            ).toString()
            val workspace = org.json.JSONObject()
                .put("persistentMemoryJson", factsWithoutIds)
                .put("persistentMemoryEnabled", false)

            SecureKeyVault.restoreWorkspaceData(
                context = context,
                rawJson = workspace.toString(),
                restoreTriggers = false,
                restoreSettings = false,
                restoreAssistantData = true,
                restoreConnectorTokens = false,
                restoreResearchWorkspace = false
            )

            assertFalse(com.aetherai.app.data.NousMemoryStore.isMemoryEnabled(context))
            val restoredFacts = com.aetherai.app.data.NousMemoryStore.loadFacts(context)
            assertEquals(1, restoredFacts.size)
            assertTrue(restoredFacts.single().id.isNotBlank())
            assertEquals(
                "Keep the memory setting independent of fact count.",
                restoredFacts.single().content
            )
        } finally {
            SecureKeyVault.aeadForTests = null
            memoryPrefs.edit().clear().commit()
        }
    }

}

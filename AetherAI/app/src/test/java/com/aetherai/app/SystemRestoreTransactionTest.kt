package com.aetherai.app

import android.content.Context
import com.google.crypto.tink.Aead
import com.aetherai.app.data.ChatMessage
import com.aetherai.app.data.HeartbeatOccurrenceCommitCoordinator
import com.aetherai.app.data.HeartbeatOccurrenceCommitStatus
import com.aetherai.app.data.HeartbeatOccurrenceStore
import com.aetherai.app.data.NousDeepControlGuard
import com.aetherai.app.data.NousTriggerEngine
import com.aetherai.app.data.NousTriggerRule
import com.aetherai.app.data.PendingTriggerAction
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
        // Robolectric shares the application noBackupFilesDir across test classes.
        // Keep journal cleanup atomic with any other test's restore transaction.
        SecureKeyVault.withSystemRestoreLock {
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
            HeartbeatOccurrenceStore.resetForTests()
        }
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

    @Test fun heartbeatCommitDefersWhileRestoreJournalIsUnresolved() {
        val context = RuntimeEnvironment.getApplication() as Context
        val store = ConversationStore(tmp.newFolder("heartbeat-restore-defer"), { true }, TestConversationCipher())
        // Keep the journal and the commit probe in one restore transaction. Robolectric
        // shares the application noBackupFilesDir across test classes, so another test
        // must not be able to finalize/clear this journal between the two operations.
        SecureKeyVault.withSystemRestoreLock {
            val snapshot = SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
            assertTrue("The restore journal must remain unresolved until the heartbeat probe is rejected.", SecureKeyVault.hasUnresolvedSystemRestoreRollback(context))
            val rule = NousTriggerRule(
                id = "restore-race-rule",
                name = "Restore race",
                triggerType = "schedule",
                matchPattern = "",
                promptOrReplyTemplate = "Create a scheduled approval"
            )
            val occurrenceId = "manual_restore_race_00000000-0000-0000-0000-000000000001"
            val result = HeartbeatOccurrenceCommitCoordinator.commit(
                context = context,
                expectedRule = rule,
                occurrenceRuleId = rule.id,
                occurrenceId = occurrenceId,
                expectedOwnerSessionId = "",
                expectedIntervalMillis = 60_000L,
                action = PendingTriggerAction(
                    id = occurrenceId,
                    ruleName = "Manual: Restore race",
                    summary = "Owner-requested Run Now check",
                    draftReply = "Do not publish while restore is unresolved"
                ),
                manualRun = true,
                expectedManualRuleFingerprint = null,
                expectedManualPolicyGeneration = null
            )
            assertEquals(HeartbeatOccurrenceCommitStatus.RESTORE_PENDING, result.status)
            assertFalse(NousTriggerEngine.loadPendingActions(context).any { it.id == occurrenceId })
            assertTrue(SecureKeyVault.rollbackSystemRestore(context, store, snapshot).isEmpty())
        }
    }

    @Test fun rollbackRestoresHeartbeatOccurrenceLedgerWithTriggerApprovalQueue() {
        val context = RuntimeEnvironment.getApplication() as Context
        HeartbeatOccurrenceStore.resetForTests()
        NousTriggerEngine.reloadConfirmedSnapshotsFromStorage(context)
        val store = ConversationStore(tmp.newFolder("heartbeat-restore-rollback"), { true }, TestConversationCipher())
        val ruleId = "restore-race-" + java.util.UUID.randomUUID().toString()
        val intervalMillis = 60_000L
        val nowMillis = intervalMillis * 100L
        val reservation = HeartbeatOccurrenceStore.reserve(context, ruleId, intervalMillis, nowMillis)
        assertTrue(reservation.persistenceSucceeded)
        val occurrenceId = requireNotNull(reservation.occurrenceId)
        val snapshot = SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)

        // Simulate a legacy in-flight writer that committed after the restore snapshot.
        val action = PendingTriggerAction(
            id = occurrenceId,
            ruleName = "Scheduled: Restore race",
            summary = "Cron heartbeat triggered",
            draftReply = "A durable owner approval"
        )
        assertTrue(NousTriggerEngine.enqueuePendingActionForOccurrence(context, action, occurrenceId))
        assertTrue(HeartbeatOccurrenceStore.markCompleted(context, ruleId, occurrenceId))
        assertTrue(NousTriggerEngine.loadPendingActions(context).any { it.id == occurrenceId })

        val failures = SecureKeyVault.rollbackSystemRestore(context, store, snapshot)
        assertTrue("Rollback failures: $failures", failures.isEmpty())
        NousTriggerEngine.reloadConfirmedSnapshotsFromStorage(context)
        HeartbeatOccurrenceStore.reloadConfirmedStateFromStorage(context)

        assertFalse(NousTriggerEngine.loadPendingActions(context).any { it.id == occurrenceId })
        val retry = HeartbeatOccurrenceStore.reserve(context, ruleId, intervalMillis, nowMillis)
        assertTrue(retry.persistenceSucceeded)
        assertEquals(occurrenceId, retry.occurrenceId)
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
        // Keep capture, commit-marker publication and forced cleanup failure in one
        // transaction. Other Robolectric tests share this application's noBackupFilesDir.
        SecureKeyVault.withSystemRestoreLock {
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


    @Test fun normalizedProviderModelSettingsArePersistedAndReadBackDuringRestore() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val oldModels = prefs.getString("provider_models_json", null)
        val oldGeminiModel = prefs.getString("gemini_model", null)
        try {
            val normalized = com.aetherai.app.data.ProviderCatalog.normalizeRestoredProviderModelSettings(
                currentModels = mapOf("openrouter" to "openrouter/free-model"),
                restoredSettings = mapOf(
                    "provider_models_json" to """{"gemini":"gemini-2.5-flash"}""",
                    "gemini_model" to "gemini-2.5-flash"
                )
            )
            val written = SecureKeyVault.restoreSettingsPreferenceValues(context, normalized.settings)
            assertTrue(written >= 2)
            assertEquals(
                "gemini-3.5-flash-lite",
                prefs.getString("gemini_model", null)
            )
            val persisted = org.json.JSONObject(prefs.getString("provider_models_json", "{}").orEmpty())
            assertEquals("gemini-3.5-flash-lite", persisted.getString("gemini"))
            assertEquals("openrouter/free-model", persisted.getString("openrouter"))
        } finally {
            val editor = prefs.edit().remove("provider_models_json").remove("gemini_model")
            oldModels?.let { editor.putString("provider_models_json", it) }
            oldGeminiModel?.let { editor.putString("gemini_model", it) }
            assertTrue(editor.commit())
        }
    }
}

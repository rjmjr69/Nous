package com.aetherai.app

import android.content.Context
import com.aetherai.app.data.ChatMessage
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
            .remove("build236_restore_rollback_terminal_test").commit()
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
        val recovery = SecureKeyVault.recoverPendingSystemRestoreResult(context, store)
        val notice = recovery.notice
        assertFalse(recovery.incomplete)
        assertTrue(notice?.contains("safely rolled back") == true)
        assertFalse(prefs.contains(marker))
        assertTrue(store.load(importedId).isEmpty())
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
    }

    @Test fun unreadableStartupRollbackJournalIsReportedAsIncomplete() {
        val context = RuntimeEnvironment.getApplication() as Context
        val store = ConversationStore(tmp.newFolder("corrupt-recovery"), { true }, TestConversationCipher())
        val journal = java.io.File(context.noBackupFilesDir, "nous_restore_transaction_v1.enc")
        journal.writeText("not an authenticated encrypted rollback journal")

        val recovery = SecureKeyVault.recoverPendingSystemRestoreResult(context, store)

        assertTrue(recovery.incomplete)
        assertTrue(recovery.notice?.contains("could not be opened") == true)
        assertTrue(journal.exists())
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
}

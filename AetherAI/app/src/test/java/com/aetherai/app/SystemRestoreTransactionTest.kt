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
        SecureKeyVault.clearSystemRestoreRollbackSnapshot(RuntimeEnvironment.getApplication())
        val prefs = RuntimeEnvironment.getApplication().getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        prefs.edit().remove("build236_restore_rollback_test")
            .remove("build236_restore_rollback_test_set")
            .remove("build236_restore_crash_test")
            .remove("build236_restore_commit_test").commit()
    }

    @Test fun rollbackRestoresExactPreferencesAndRemovesOnlyNewConversations() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val marker = "build236_restore_rollback_test"
        val setMarker = "build236_restore_rollback_test_set"
        prefs.edit().remove(marker).remove(setMarker).commit()
        val store = ConversationStore(tmp.root, { true }, TestConversationCipher())
        val existingId = store.newId()
        store.save(existingId, listOf(ChatMessage(text = "Existing owner conversation", fromUser = true)))
        val snapshot = SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        prefs.edit().putString(marker, "mutated").putStringSet(setMarker, setOf("new")).commit()
        val addedId = store.newId()
        store.save(addedId, listOf(ChatMessage(text = "New imported conversation", fromUser = true)))
        val failures = SecureKeyVault.rollbackSystemRestore(context, store, snapshot)
        assertTrue("Rollback failures: $failures", failures.isEmpty())
        assertFalse(prefs.contains(marker))
        assertFalse(prefs.contains(setMarker))
        assertEquals(listOf(existingId), store.list().map { it.id })
        assertEquals("Existing owner conversation", store.load(existingId).single().text)
    }

    @Test fun startupRecoveryRollsBackInterruptedRestore() {
        val context = RuntimeEnvironment.getApplication() as Context
        val prefs = context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
        val marker = "build236_restore_crash_test"
        prefs.edit().remove(marker).commit()
        val store = ConversationStore(tmp.newFolder("crash-recovery"), { true }, TestConversationCipher())
        SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
        prefs.edit().putString(marker, "partially-restored").commit()
        val notice = SecureKeyVault.recoverPendingSystemRestore(context, store)
        assertTrue(notice?.contains("safely rolled back") == true)
        assertFalse(prefs.contains(marker))
        assertNull(SecureKeyVault.recoverPendingSystemRestore(context, store))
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

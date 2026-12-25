package com.aetherai.app

import com.aetherai.app.data.ChatMessage
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.util.UUID

class BackupRestoreReportTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun restoreOperationReportsImportsDuplicatesMalformedAndFailedSaves() {
        val duplicateId = UUID.randomUUID().toString()
        val newId = UUID.randomUUID().toString()
        val failedId = UUID.randomUUID().toString()
        val delegate = TestConversationCipher()
        val store = ConversationStore(tmp.root, { true }, object : ConversationCipher {
            override fun encrypt(plaintext: String, purpose: String): String {
                if (purpose == "conversation_file_${failedId.lowercase()}") {
                    throw IllegalStateException("Synthetic write failure.")
                }
                return delegate.encrypt(plaintext, purpose)
            }
            override fun decrypt(ciphertext: String, purpose: String): String =
                delegate.decrypt(ciphertext, purpose)
        })
        assertEquals(duplicateId, store.newId(duplicateId))
        store.save(duplicateId, listOf(ChatMessage(text = "Existing conversation", fromUser = true)))

        val messages = JSONArray().put(
            JSONObject().put("id", 1).put("text", "Restored message")
                .put("fromUser", true).put("timestamp", 1).put("images", JSONArray())
        )
        val backup = JSONArray()
            .put(JSONObject().put("id", duplicateId).put("title", "Duplicate").put("messages", messages))
            .put(JSONObject().put("id", newId).put("title", "New").put("messages", messages))
            .put(JSONObject().put("id", failedId).put("title", "Failed").put("messages", messages))
            .put(JSONObject().put("id", "malformed").put("title", "Malformed"))

        val report = SecureKeyVault.restoreAllConversationsDetailed(store, backup.toString())
        assertEquals(1, report.imported)
        assertEquals(1, report.duplicates)
        assertEquals(1, report.malformed)
        assertEquals(1, report.failed)
        assertEquals(4, report.total)
        assertTrue(store.list().map { it.id }.containsAll(listOf(duplicateId, newId)))
        assertEquals("Restored message", store.load(newId).single().text)
    }


    @Test fun explicitRestoreOfDeletedConversationUsesFreshIdWithoutResurrectingTombstone() {
        val store = ConversationStore(tmp.root, { true }, TestConversationCipher())
        val deletedId = store.newId()
        store.save(deletedId, listOf(ChatMessage(text = "Original private chat", fromUser = true)))
        store.delete(deletedId)

        val messages = JSONArray().put(
            JSONObject().put("id", 1).put("text", "Restored from explicit backup")
                .put("fromUser", true).put("timestamp", 2).put("images", JSONArray())
        )
        val backup = JSONArray().put(
            JSONObject().put("id", deletedId).put("title", "Restored")
                .put("messages", messages)
        )

        val report = SecureKeyVault.restoreAllConversationsDetailed(store, backup.toString())

        assertEquals(1, report.imported)
        assertTrue(store.load(deletedId).isEmpty())
        assertTrue(store.list().single().id != deletedId)
        assertEquals("Restored from explicit backup", store.load(store.list().single().id).single().text)
    }

    @Test fun backupRestoreCannotChangeTheDeviceLocalOwnerLockSetting() {
        assertFalse(SecureKeyVault.isRestorableBackupPreferenceKey("owner_app_lock_enabled"))
        assertTrue(SecureKeyVault.isRestorableBackupPreferenceKey("theme_mode"))
    }

    @Test fun blankBackupIsCountedThroughRestoreOperation() {
        val store = ConversationStore(tmp.root, { true }, TestConversationCipher())
        val report = SecureKeyVault.restoreAllConversationsDetailed(store, "")
        assertEquals(0, report.imported)
        assertEquals(0, report.duplicates)
        assertEquals(0, report.malformed)
        assertEquals(0, report.failed)
        assertEquals(0, report.total)
    }
}

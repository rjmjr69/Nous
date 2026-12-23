package com.aetherai.app

import com.aetherai.app.data.ChatMessage
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.util.Base64

class ConversationStoreTest {
    @get:Rule val tmp = TemporaryFolder()
    private fun store(
        root: java.io.File = tmp.root,
        gate: () -> Boolean = { true },
        cipher: ConversationCipher = TestConversationCipher(),
        deleteFile: (java.io.File) -> Boolean = { it.delete() }
    ) = ConversationStore(root, gate, cipher, deleteFile)

    @Test fun conversationSwitchAbortsWhenActiveSaveFails() {
        assertTrue(ConversationSwitchPolicy.shouldAbortAfterSave(saveSucceeded = false, storeError = null))
        assertTrue(ConversationSwitchPolicy.shouldAbortAfterSave(saveSucceeded = true, storeError = "Conversation index is unreadable."))
        assertFalse(ConversationSwitchPolicy.shouldAbortAfterSave(saveSucceeded = true, storeError = null))
    }

    @Test fun saveSearchRenameDelete() {
        val store = store()
        val id = store.newId()
        store.save(id, listOf(ChatMessage(text = "Plan a trip to Lisbon", fromUser = true), ChatMessage(text = "Sure", fromUser = false)))
        assertEquals("Plan a trip to Lisbon", store.list().single().title)
        assertEquals(1, store.search("lisbon").size)
        assertEquals(0, store.search("tokyo").size)
        store.rename(id, "Trip")
        assertEquals("Trip", store.list().single().title)
        store.delete(id)
        assertTrue(store.list().isEmpty())
    }

    @Test fun deletedConversationCannotBeResurrectedByAStaleSave() {
        val store = store()
        val id = store.newId()
        val original = listOf(ChatMessage(text = "Private transcript", fromUser = true))
        store.save(id, original)

        val dir = java.io.File(tmp.root, "conversations")
        val transcriptFile = java.io.File(dir, "$id.json")
        val indexFile = java.io.File(dir, "index.json")
        assertTrue(transcriptFile.exists())
        assertEquals(1, store.list().size)

        // Models an IO-dispatched snapshot that was queued before the owner tapped Delete.
        store.delete(id)
        store.save(id, listOf(ChatMessage(text = "Stale queued snapshot", fromUser = true)))

        assertFalse("deleted transcript must stay absent", transcriptFile.exists())
        assertTrue("deleted ID must stay absent from the index", store.list().none { it.id == id })
        assertTrue("deleted ID must not be loadable", store.load(id).isEmpty())
        assertTrue("deleted ID must not appear in search", store.search("private transcript").isEmpty())
        assertTrue("index file remains present and readable", indexFile.exists())
    }

    @Test fun deleteFailureRestoresIndexAndKeepsTranscriptReadable() {
        val store = store(deleteFile = { false })
        val id = store.newId()
        val transcript = listOf(ChatMessage(text = "Keep this transcript", fromUser = true))
        store.save(id, transcript)

        val failure = runCatching { store.delete(id) }.exceptionOrNull()
        assertNotNull("file deletion failure must be reported", failure)
        assertTrue(failure!!.message.orEmpty().contains("could not be deleted"))
        assertEquals(id, store.list().single().id)
        assertEquals("Keep this transcript", store.load(id).single().text)
    }

    @Test fun indexWriteFailureDoesNotTombstoneOrPretendDeletionSucceeded() {
        val delegate = TestConversationCipher()
        var failIndexWrites = false
        val cipher = object : ConversationCipher {
            override fun encrypt(plaintext: String, purpose: String): String {
                if (failIndexWrites && purpose == "conversation_index_v1") {
                    throw IllegalStateException("simulated index write failure")
                }
                return delegate.encrypt(plaintext, purpose)
            }
            override fun decrypt(ciphertext: String, purpose: String): String =
                delegate.decrypt(ciphertext, purpose)
        }
        val store = store(cipher = cipher)
        val id = store.newId()
        store.save(id, listOf(ChatMessage(text = "Preserve on failure", fromUser = true)))
        failIndexWrites = true

        val failure = runCatching { store.delete(id) }.exceptionOrNull()
        assertNotNull("index write failure must be reported", failure)
        assertTrue(failure!!.message.orEmpty().contains("simulated index write failure"))
        assertEquals(id, store.list().single().id)
        assertEquals("Preserve on failure", store.load(id).single().text)
    }

    @Test fun newlyAllocatedConversationIdCanStillBeSaved() {
        val store = store()
        val id = store.newId()
        store.save(id, listOf(ChatMessage(text = "Fresh conversation", fromUser = true)))
        assertEquals("Fresh conversation", store.load(id).single().text)
        assertEquals(id, store.list().single().id)
    }

    @Test fun oversizedOptionalDiagnosticsAreDroppedBeforeTranscript() {
        val store = store()
        val id = store.newId()
        val transcript = "A".repeat(1_490_000)
        val message = ChatMessage(
            text = transcript,
            fromUser = false,
            sourceContextSummary = "public source ".repeat(1_000),
            toolExecutionTrace = "tool result ".repeat(1_000),
            toolProposalTrace = "proposal ".repeat(1_000)
        )

        store.save(id, listOf(message))

        val restored = store.load(id).single()
        assertEquals(transcript, restored.text)
        assertTrue(restored.sourceContextSummary.isEmpty())
        assertTrue(restored.toolExecutionTrace.isEmpty())
        assertTrue(restored.toolProposalTrace.isEmpty())
        assertNull(store.lastReadError)
    }

    @Test fun conversationAndIndexAreEncryptedAtRest() {
        val store = store()
        val id = store.newId()
        store.save(id, listOf(ChatMessage(text = "Private owner conversation", fromUser = true)))
        val dir = java.io.File(tmp.root, "conversations")
        val file = java.io.File(dir, id + ".json")
        val index = java.io.File(dir, "index.json")
        assertTrue(file.readText().startsWith("nousenc:v1:"))
        assertTrue(index.readText().startsWith("nousenc:v1:"))
        assertFalse(file.readText().contains("Private owner conversation"))
        assertEquals("Private owner conversation", store.load(id).single().text)
    }

    @Test fun migratesLegacyPlaintextAndPreservesReadableContent() {
        val id = "123e4567-e89b-12d3-a456-426614174000"
        val dir = java.io.File(tmp.root, "conversations").apply { mkdirs() }
        java.io.File(dir, "index.json").writeText("""[{"id":"$id","title":"Legacy chat","updatedAt":1}]""")
        java.io.File(dir, id + ".json").writeText("""[{"id":1,"text":"Legacy message","fromUser":true,"timestamp":1,"images":[]}]""")
        val store = store()
        assertTrue(store.migrateLegacyData())
        assertTrue(java.io.File(dir, "index.json").readText().startsWith("nousenc:v1:"))
        assertTrue(java.io.File(dir, id + ".json").readText().startsWith("nousenc:v1:"))
        assertEquals("Legacy message", store.load(id).single().text)
    }


    @Test fun preferredConversationIdsAreCanonicalizedAndComparedCaseInsensitively() {
        val store = store()
        val preferred = java.util.UUID.randomUUID().toString()
        val reserved = store.newId("  ${preferred.uppercase()}  ")
        assertEquals(preferred, reserved)
        store.save(reserved, listOf(ChatMessage(text = "Existing canonical ID", fromUser = true)))
        val duplicate = store.newId(preferred.uppercase())
        assertTrue(duplicate != preferred)
    }

    @Test fun legacyUppercaseIndexAndFileAreOneCanonicalIdentityAndDeleteViaLowercase() {
        val store = store()
        val id = java.util.UUID.randomUUID().toString()
        assertEquals(id, store.newId(id.uppercase()))
        store.save(id, listOf(ChatMessage(text = "Legacy uppercase transcript", fromUser = true)))

        val directory = java.io.File(tmp.root, "conversations")
        val lowercaseFile = java.io.File(directory, "$id.json")
        val uppercaseFile = java.io.File(directory, "${id.uppercase()}.json")
        assertTrue(lowercaseFile.renameTo(uppercaseFile))

        val indexFile = java.io.File(directory, "index.json")
        val cipher = TestConversationCipher()
        val indexPlain = cipher.decrypt(indexFile.readText().removePrefix("nousenc:v1:"), "conversation_index_v1")
        val index = org.json.JSONArray(indexPlain)
        index.getJSONObject(0).put("id", id.uppercase())
        indexFile.writeText("nousenc:v1:" + cipher.encrypt(index.toString(), "conversation_index_v1"))

        assertEquals(id, store.list().single().id)
        assertEquals("Legacy uppercase transcript", store.load(id.uppercase()).single().text)
        store.rename(id.uppercase(), "Canonicalized legacy")
        assertEquals("Canonicalized legacy", store.list().single().title)

        assertTrue(store.delete(id))
        assertFalse(uppercaseFile.exists())
        assertTrue(store.list().isEmpty())
        store.save(id.uppercase(), listOf(ChatMessage(text = "Stale alternate-case save", fromUser = true)))
        assertTrue(store.load(id.uppercase()).isEmpty())
        assertFalse(store.delete(id.uppercase()))
        store.rename(id.uppercase(), "Must not reappear")
        assertTrue(store.list().isEmpty())
    }

    @Test fun ciphertextCannotBeMovedBetweenConversationIds() {
        val store = store()
        val first = store.newId()
        val second = store.newId()
        store.save(first, listOf(ChatMessage(text = "First conversation", fromUser = true)))
        store.save(second, listOf(ChatMessage(text = "Second conversation", fromUser = true)))
        val dir = java.io.File(tmp.root, "conversations")
        val firstFile = java.io.File(dir, first + ".json")
        val secondFile = java.io.File(dir, second + ".json")
        secondFile.writeText(firstFile.readText())
        assertTrue(store.load(second).isEmpty())
        assertNotNull(store.lastReadError)
        assertTrue(secondFile.readText().startsWith("nousenc:v1:"))
    }

    @Test fun corruptCiphertextIsPreservedAndBackupFailsClosed() {
        val store = store()
        val id = store.newId()
        store.save(id, listOf(ChatMessage(text = "Original message", fromUser = true)))
        val file = java.io.File(java.io.File(tmp.root, "conversations"), id + ".json")
        file.writeText("nousenc:v1:corrupted")
        assertTrue(store.load(id).isEmpty())
        assertNotNull(store.lastReadError)
        assertThrows(IllegalStateException::class.java) { SecureKeyVault.serializeAllConversations(store) }
        assertEquals("nousenc:v1:corrupted", file.readText())
    }

    @Test fun guestGateCannotReadOrMutateOwnerHistory() {
        var allowed = true
        val store = store(gate = { allowed })
        val id = store.newId()
        store.save(id, listOf(ChatMessage(text = "Owner private chat", fromUser = true)))
        allowed = false
        assertTrue(store.list().isEmpty())
        assertTrue(store.load(id).isEmpty())
        store.delete(id)
        store.save(id, listOf(ChatMessage(text = "Guest text", fromUser = true)))
        allowed = true
        assertEquals("Owner private chat", store.load(id).single().text)
    }
}

internal class TestConversationCipher : ConversationCipher {
    override fun encrypt(plaintext: String, purpose: String) =
        purpose + ":" + Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
    override fun decrypt(ciphertext: String, purpose: String): String {
        require(ciphertext.startsWith(purpose + ":")) { "Wrong purpose." }
        return String(Base64.getDecoder().decode(ciphertext.removePrefix(purpose + ":")), Charsets.UTF_8)
    }
}

package com.aetherai.app

import android.content.Context
import com.aetherai.app.data.ChatMessage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Locale
import java.util.UUID

interface ConversationCipher {
    fun encrypt(plaintext: String, purpose: String): String
    fun decrypt(ciphertext: String, purpose: String): String
}

class SecureConversationCipher(context: Context) : ConversationCipher {
    private val app = context.applicationContext
    override fun encrypt(plaintext: String, purpose: String) = SecureKeyVault.encryptLocalData(app, purpose, plaintext)
    override fun decrypt(ciphertext: String, purpose: String) = SecureKeyVault.decryptLocalData(app, purpose, ciphertext)
}

class ConversationStoreReadException(message: String, cause: Throwable) : IllegalStateException(message, cause)
data class ConversationInfo(val id: String, val title: String, val updatedAt: Long)

/** Pure guard used by chat navigation to avoid abandoning an unsaved active transcript. */
internal object ConversationSwitchPolicy {
    fun shouldAbortAfterSave(saveSucceeded: Boolean, storeError: String?): Boolean =
        !saveSucceeded || storeError != null
}

/** Device-bound encrypted chat files. Portable backup uses the passphrase-encrypted System Backup. */
class ConversationStore(
    root: File,
    private val canAccessOwnerData: () -> Boolean,
    private val cipher: ConversationCipher,
    private val deleteFile: (File) -> Boolean = { file -> file.delete() }
) {
    private val dir = File(root, "conversations").apply { mkdirs() }
    private val indexFile = File(dir, "index.json")
    @Volatile var lastReadError: String? = null
        private set

    // IDs are writable only after allocation or while already indexed. A deleted ID
    // remains tombstoned for this store's lifetime so queued stale saves cannot revive it.
    private val allocatedIds = mutableSetOf<String>()
    private val deletedIds = mutableSetOf<String>()

    @Synchronized
    fun newId(preferredId: String? = null): String {
        val normalizedPreferred = preferredId?.trim()?.lowercase(Locale.ROOT)
        val preferred = normalizedPreferred?.takeIf { candidate ->
            canAccessOwnerData() &&
                com.aetherai.app.data.NousSecurityHardening.isValidConversationId(candidate) &&
                allocatedIds.none { it.equals(candidate, ignoreCase = true) } &&
                deletedIds.none { it.equals(candidate, ignoreCase = true) } &&
                readIndexStrict().none { it.id == candidate } &&
                com.aetherai.app.data.NousSecurityHardening.resolveSafeConversationFile(dir, candidate)?.exists() != true
        }
        val id = preferred ?: run {
            var generated: String
            do { generated = UUID.randomUUID().toString() } while (
                generated in allocatedIds || generated in deletedIds
            )
            generated
        }
        allocatedIds.add(id)
        return id
    }

    private fun normalizeId(rawId: String): String? {
        val candidate = rawId.trim().lowercase(Locale.ROOT)
        return candidate.takeIf { com.aetherai.app.data.NousSecurityHardening.isValidConversationId(it) }
    }

    private fun purposeFor(id: String): String {
        val canonicalId = normalizeId(id) ?: throw IllegalArgumentException("Invalid conversation identifier.")
        return "conversation_file_" + canonicalId
    }

    private fun writeAtomically(target: File, content: String) {
        val temp = File(dir, "." + target.name + "." + UUID.randomUUID() + ".tmp")
        try {
            FileOutputStream(temp).use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
                stream.fd.sync()
            }
            try {
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            } catch (_: Exception) {
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            if (temp.exists()) temp.delete()
        }
    }

    private fun readValidated(file: File, purpose: String, validator: (String) -> Unit): String {
        val limit = if (purpose == INDEX_PURPOSE) MAX_INDEX_CIPHERTEXT_BYTES else MAX_CONVERSATION_CIPHERTEXT_BYTES
        if (file.length() > limit) throw ConversationStoreReadException("Conversation file exceeds its safe storage limit; original data was preserved.", IllegalArgumentException("Oversized file."))
        val stored = file.readText(Charsets.UTF_8)
        if (stored.startsWith(ENCRYPTED_PREFIX)) {
            val plain = try { cipher.decrypt(stored.removePrefix(ENCRYPTED_PREFIX), purpose) }
            catch (e: Throwable) { throw ConversationStoreReadException("Encrypted conversation data could not be authenticated; original files were preserved.", e) }
            try { validator(plain) } catch (e: Throwable) {
                throw ConversationStoreReadException("Decrypted conversation data failed validation; original files were preserved.", e)
            }
            return plain
        }
        try { validator(stored) } catch (e: Throwable) {
            throw ConversationStoreReadException("Legacy conversation data failed validation; original files were preserved.", e)
        }
        val encrypted = try { cipher.encrypt(stored, purpose) } catch (e: Throwable) {
            throw ConversationStoreReadException("Secure conversation storage is unavailable; legacy data was preserved.", e)
        }
        val verified = try { cipher.decrypt(encrypted, purpose) } catch (e: Throwable) {
            throw ConversationStoreReadException("Conversation encryption could not be verified; legacy data was preserved.", e)
        }
        if (verified != stored) throw ConversationStoreReadException("Conversation encryption read-back did not match; legacy data was preserved.", IllegalStateException("Cipher mismatch."))
        writeAtomically(file, ENCRYPTED_PREFIX + encrypted)
        val persisted = try { cipher.decrypt(file.readText(Charsets.UTF_8).removePrefix(ENCRYPTED_PREFIX), purpose) }
        catch (e: Throwable) {
            writeAtomically(file, stored)
            throw ConversationStoreReadException("Conversation migration verification failed; legacy data was restored.", e)
        }
        if (persisted != stored) {
            writeAtomically(file, stored)
            throw ConversationStoreReadException("Conversation migration verification failed; legacy data was restored.", IllegalStateException("Read-back mismatch."))
        }
        return stored
    }

    private fun parseIndex(raw: String): List<ConversationInfo> {
        val array = JSONArray(raw)
        require(array.length() <= MAX_CONVERSATIONS) { "Conversation index exceeds its record limit." }
        val normalized = (0 until array.length()).map { i ->
            val item = array.optJSONObject(i) ?: throw IllegalArgumentException("Invalid conversation index record.")
            val id = normalizeId(item.optString("id"))
                ?: throw IllegalArgumentException("Invalid conversation identifier.")
            ConversationInfo(id, item.optString("title", "New chat").take(60), item.optLong("updatedAt"))
        }
        // Legacy indexes may contain UUID case variants. Treat them as one identity
        // and retain the newest record instead of exposing duplicate conversations.
        return normalized.groupBy { it.id }.values
            .map { records -> records.maxBy { it.updatedAt } }
            .sortedByDescending { it.updatedAt }
    }

    private fun readIndexStrict(): List<ConversationInfo> {
        if (!indexFile.exists()) return emptyList()
        return parseIndex(readValidated(indexFile, INDEX_PURPOSE) { parseIndex(it) })
    }

    private fun encodeIndex(items: List<ConversationInfo>): String {
        require(items.size <= MAX_CONVERSATIONS) { "Conversation count exceeds its storage limit." }
        val array = JSONArray()
        items.forEach { array.put(JSONObject().put("id", it.id).put("title", it.title.take(60)).put("updatedAt", it.updatedAt)) }
        return array.toString()
    }

    private fun writeEncrypted(file: File, plain: String, purpose: String, maxBytes: Int) {
        require(plain.toByteArray(Charsets.UTF_8).size <= maxBytes) { "Conversation exceeds its encrypted storage limit." }
        val encrypted = cipher.encrypt(plain, purpose)
        check(cipher.decrypt(encrypted, purpose) == plain) { "Conversation encryption verification failed." }
        val previous = if (file.exists()) file.readText(Charsets.UTF_8) else null
        writeAtomically(file, ENCRYPTED_PREFIX + encrypted)
        val verified = runCatching { cipher.decrypt(file.readText(Charsets.UTF_8).removePrefix(ENCRYPTED_PREFIX), purpose) }.getOrNull()
        if (verified != plain) {
            if (previous != null) writeAtomically(file, previous) else file.delete()
            throw ConversationStoreReadException("Conversation write verification failed; previous data was preserved.", IllegalStateException("Read-back mismatch."))
        }
    }

    private fun writeIndex(items: List<ConversationInfo>) = writeEncrypted(indexFile, encodeIndex(items), INDEX_PURPOSE, MAX_INDEX_BYTES)

    @Synchronized
    fun list(): List<ConversationInfo> {
        if (!canAccessOwnerData()) return emptyList()
        lastReadError = null
        return try {
            val result = readIndexStrict().filterNot { it.id in deletedIds }
            if (canAccessOwnerData()) result else emptyList()
        } catch (e: Throwable) {
            lastReadError = e.message ?: "Conversation history is unavailable."
            emptyList()
        }
    }

    @Synchronized
    fun migrateLegacyData(): Boolean {
        if (!canAccessOwnerData()) return false
        lastReadError = null
        return try {
            val items = readIndexStrict()
            items.forEach { loadStrict(it.id) }
            canAccessOwnerData() && lastReadError == null
        } catch (e: Throwable) {
            lastReadError = e.message ?: "Conversation history migration failed."
            false
        }
    }

    private fun loadStrict(id: String): List<ChatMessage> {
        val canonicalId = normalizeId(id) ?: return emptyList()
        if (!canAccessOwnerData() || canonicalId in deletedIds) return emptyList()
        if (canonicalId !in allocatedIds && readIndexStrict().none { it.id == canonicalId }) return emptyList()
        val file = com.aetherai.app.data.NousSecurityHardening.resolveSafeConversationFile(dir, canonicalId) ?: return emptyList()
        if (!file.exists()) return emptyList()
        val raw = readValidated(file, purposeFor(canonicalId)) { JSONArray(it) }
        return if (canAccessOwnerData()) loadMessages(raw) else emptyList()
    }

    @Synchronized
    fun load(id: String): List<ChatMessage> {
        if (!canAccessOwnerData()) return emptyList()
        lastReadError = null
        return try { loadStrict(id) } catch (e: Throwable) {
            lastReadError = e.message ?: "Conversation could not be opened."
            emptyList()
        }
    }

    @Synchronized
    fun save(id: String, messages: List<ChatMessage>) {
        if (!canAccessOwnerData() || messages.isEmpty()) return
        val canonicalId = normalizeId(id) ?: return
        lastReadError = null
        if (canonicalId in deletedIds) return
        val items = readIndexStrict().toMutableList()
        if (!canAccessOwnerData()) return
        val at = items.indexOfFirst { it.id == canonicalId }
        // A missing ID is new only if this store issued it through newId().
        if (at < 0 && canonicalId !in allocatedIds) return
        val file = com.aetherai.app.data.NousSecurityHardening.resolveSafeConversationFile(dir, canonicalId) ?: return
        val fullJson = serializeMessages(messages)
        val json = if (fullJson.toByteArray(Charsets.UTF_8).size > MAX_CONVERSATION_BYTES) {
            // Optional provenance must never make the readable transcript unsavable.
            // Drop only the bounded source/tool summaries when the combined record is too large.
            val transcriptPreserving = serializeMessages(messages.map { message ->
                message.copy(
                    sourceContextSummary = "",
                    toolExecutionTrace = "",
                    toolProposalTrace = ""
                )
            })
            require(transcriptPreserving.toByteArray(Charsets.UTF_8).size <= MAX_CONVERSATION_BYTES) {
                "Conversation transcript exceeds its encrypted storage limit; previous data was preserved."
            }
            transcriptPreserving
        } else {
            fullJson
        }
        if (file.exists()) {
            val existing = readValidated(file, purposeFor(canonicalId)) { JSONArray(it) }
            if (existing == json) return
        }
        if (!canAccessOwnerData()) return
        writeEncrypted(file, json, purposeFor(canonicalId), MAX_CONVERSATION_BYTES)
        val info = ConversationInfo(canonicalId, if (at >= 0) items[at].title else titleFrom(messages), System.currentTimeMillis())
        if (at >= 0) items[at] = info else items.add(info)
        if (canAccessOwnerData()) {
            writeIndex(items)
            allocatedIds.remove(canonicalId)
        }
    }

    @Synchronized
    fun rename(id: String, title: String) {
        val canonicalId = normalizeId(id) ?: return
        if (!canAccessOwnerData() || canonicalId in deletedIds) return
        val clean = title.trim().ifBlank { return }.take(60)
        val updated = readIndexStrict().map { if (it.id == canonicalId) it.copy(title = clean) else it }
        if (canAccessOwnerData()) writeIndex(updated)
    }

    @Synchronized
    fun delete(id: String): Boolean {
        val canonicalId = normalizeId(id) ?: return false
        if (!canAccessOwnerData()) return false
        val file = com.aetherai.app.data.NousSecurityHardening.resolveSafeConversationFile(dir, canonicalId) ?: return false
        val existing = readIndexStrict()
        val updated = existing.filterNot { it.id == canonicalId }
        if (!canAccessOwnerData()) return false
        if (existing.none { it.id == canonicalId } && !file.exists()) return false

        // Serialize against save(), then tombstone before changing durable state so a
        // queued stale snapshot cannot recreate this ID after a successful deletion.
        deletedIds.add(canonicalId)
        allocatedIds.remove(canonicalId)
        try {
            writeIndex(updated)
        } catch (error: Exception) {
            // The durable index was not changed. Restore normal access because deletion
            // did not commit; the caller must keep the active transcript visible.
            deletedIds.remove(canonicalId)
            throw error
        }

        if (file.exists()) {
            val deleteFailure = runCatching { deleteFile(file) }.exceptionOrNull()
            val deleted = deleteFailure == null && !file.exists()
            if (!deleted) {
                // Roll back the index when the transcript still exists. If rollback itself
                // fails, keep the in-memory tombstone so this process cannot expose/save it.
                val rollbackSucceeded = runCatching { writeIndex(existing) }.isSuccess
                if (rollbackSucceeded) deletedIds.remove(canonicalId)
                throw IllegalStateException(
                    if (rollbackSucceeded) {
                        "Conversation transcript could not be deleted; the original conversation was restored."
                    } else {
                        "Conversation transcript could not be deleted and its index rollback failed; it remains hidden in this session."
                    },
                    deleteFailure
                )
            }
        }
        return true
    }

    @Synchronized
    fun search(query: String): List<ConversationInfo> {
        if (!canAccessOwnerData()) return emptyList()
        val q = query.trim().lowercase()
        if (q.isEmpty()) return list()
        return list().filter { info -> info.title.lowercase().contains(q) || load(info.id).any { it.text.lowercase().contains(q) } }
    }

    private fun titleFrom(messages: List<ChatMessage>): String =
        messages.firstOrNull { it.fromUser && it.text.isNotBlank() }?.text?.trim()?.replace("\n", " ")?.take(40) ?: "New chat"

    companion object {
        private const val ENCRYPTED_PREFIX = "nousenc:v1:"
        private const val INDEX_PURPOSE = "conversation_index_v1"
        private const val MAX_CONVERSATIONS = 500
        private const val MAX_INDEX_BYTES = 256 * 1024
        private const val MAX_INDEX_CIPHERTEXT_BYTES = 400 * 1024
        private const val MAX_CONVERSATION_BYTES = 1_500_000
        private const val MAX_CONVERSATION_CIPHERTEXT_BYTES = 3_000_000
    }
}

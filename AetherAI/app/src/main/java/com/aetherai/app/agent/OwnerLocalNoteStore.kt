package com.aetherai.app.agent

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.SecureKeyVault
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID

data class OwnerLocalNote(
    val id: String,
    val title: String,
    val body: String,
    val createdAtMillis: Long,
    val contentSha256: String
)

class SecureOwnerLocalNoteCipher(context: Context) : AgentTaskCheckpointCipher {
    private val appContext = context.applicationContext
    override fun encrypt(plaintext: String): String =
        SecureKeyVault.encryptLocalData(appContext, PURPOSE, plaintext)
    override fun decrypt(ciphertext: String): String =
        SecureKeyVault.decryptLocalData(appContext, PURPOSE, ciphertext)
    companion object { private const val PURPOSE = "owner_local_notes_v1" }
}

/** Bounded owner-private note store. Only encrypted JSON is persisted. */
class OwnerLocalNoteStore(
    private val preferences: SharedPreferences,
    private val cipher: AgentTaskCheckpointCipher,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    companion object {
        private const val KEY = "encrypted_owner_local_notes_v1"
        const val MAX_NOTES = 100
        const val MAX_TITLE_CHARS = 120
        const val DESTINATION_LABEL = "NOUS encrypted private notes"
        const val MAX_BODY_CHARS = 700
        private const val MAX_PLAINTEXT_BYTES = 128 * 1024
        private const val MAX_CIPHERTEXT_CHARS = 200_000

        /** Shared validation used before approval and again at the encrypted-storage boundary. */
        fun isValidContent(title: String, body: String): Boolean =
            title.isNotBlank() && body.isNotBlank() &&
                title.length <= MAX_TITLE_CHARS && body.length <= MAX_BODY_CHARS &&
                '\u0000' !in title && '\u0000' !in body

        fun create(context: Context): OwnerLocalNoteStore {
            val app = context.applicationContext
            return OwnerLocalNoteStore(
                app.getSharedPreferences("nous_owner_local_notes_v1", Context.MODE_PRIVATE),
                SecureOwnerLocalNoteCipher(app)
            )
        }
    }

    @Synchronized
    fun create(title: String, body: String): OwnerLocalNote? {
        if (!isValidContent(title, body)) return null
        val safeTitle = title.trim()
        val safeBody = body.trim()
        val current = readStrict() ?: return null
        if (current.size >= MAX_NOTES) return null
        val note = OwnerLocalNote(
            id = UUID.randomUUID().toString(),
            title = safeTitle,
            body = safeBody,
            createdAtMillis = clock(),
            contentSha256 = sha256("$safeTitle\u0000$safeBody")
        )
        val next = listOf(note) + current
        if (!writeVerified(next)) return null
        return note
    }

    @Synchronized
    fun findById(id: String): OwnerLocalNote? {
        if (id.isBlank() || id.length > 64) return null
        return readStrict()?.firstOrNull { it.id == id }
    }

    @Synchronized
    fun list(): List<OwnerLocalNote> = readStrict().orEmpty()

    private fun readStrict(): List<OwnerLocalNote>? {
        val encrypted = preferences.getString(KEY, null) ?: return emptyList()
        if (encrypted.isBlank() || encrypted.length > MAX_CIPHERTEXT_CHARS) return null
        val plaintext = runCatching { cipher.decrypt(encrypted) }.getOrNull() ?: return null
        if (plaintext.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) return null
        val array = runCatching { JSONArray(plaintext) }.getOrNull() ?: return null
        if (array.length() > MAX_NOTES) return null
        return runCatching {
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                val title = item.getString("title")
                val body = item.getString("body")
                val note = OwnerLocalNote(
                    id = item.getString("id"),
                    title = title,
                    body = body,
                    createdAtMillis = item.getLong("createdAtMillis"),
                    contentSha256 = item.getString("contentSha256")
                )
                require(note.id.isNotBlank() && note.id.length <= 64)
                require(title.isNotBlank() && title.length <= MAX_TITLE_CHARS)
                require(body.isNotBlank() && body.length <= MAX_BODY_CHARS)
                require(note.createdAtMillis > 0L)
                require(note.contentSha256 == sha256("$title\u0000$body"))
                note
            }
        }.getOrNull()
    }

    private fun writeVerified(notes: List<OwnerLocalNote>): Boolean {
        if (notes.size > MAX_NOTES) return false
        val payload = JSONArray().apply {
            notes.forEach { note ->
                put(JSONObject().apply {
                    put("id", note.id)
                    put("title", note.title)
                    put("body", note.body)
                    put("createdAtMillis", note.createdAtMillis)
                    put("contentSha256", note.contentSha256)
                })
            }
        }.toString()
        if (payload.toByteArray(Charsets.UTF_8).size > MAX_PLAINTEXT_BYTES) return false
        val previous = preferences.getString(KEY, null)
        val encrypted = runCatching { cipher.encrypt(payload) }.getOrNull()
            ?.takeIf { it.isNotBlank() && it.length <= MAX_CIPHERTEXT_CHARS } ?: return false
        if (!preferences.edit().putString(KEY, encrypted).commit()) {
            val rollback = preferences.edit()
            if (previous == null) rollback.remove(KEY) else rollback.putString(KEY, previous)
            rollback.commit()
            return false
        }
        val verified = readStrict()
        if (verified == notes) return true
        val rollback = preferences.edit()
        if (previous == null) rollback.remove(KEY) else rollback.putString(KEY, previous)
        rollback.commit()
        return false
    }

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
}

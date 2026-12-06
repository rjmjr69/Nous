package com.aetherai.app.data

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.SecureKeyVault
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class MemoryFact(val id: String, val category: String, val content: String, val updatedAtMs: Long)

interface NousMemoryCipher {
    fun encrypt(plaintext: String): String
    fun decrypt(ciphertext: String): String
}

class SecureNousMemoryCipher(context: Context) : NousMemoryCipher {
    private val app = context.applicationContext
    override fun encrypt(plaintext: String) = SecureKeyVault.encryptLocalData(app, "nous_memory_v1", plaintext)
    override fun decrypt(ciphertext: String) = SecureKeyVault.decryptLocalData(app, "nous_memory_v1", ciphertext)
}

class NousMemoryStoreReadException(message: String, cause: Throwable? = null) : IllegalStateException(message, cause)

object NousMemoryStore {
    private const val PREFS_NAME = "nous_persistent_memory"
    private const val KEY_LEGACY = "facts_json"
    private const val KEY_ENCRYPTED = "facts_encrypted_v1"
    private const val KEY_ENABLED = "memory_enabled"
    private const val MAX_FACTS = 60
    private const val MAX_BYTES = 64 * 1024

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isMemoryEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_ENABLED, true)
    fun setMemoryEnabled(context: Context, enabled: Boolean) {
        check(prefs(context).edit().putBoolean(KEY_ENABLED, enabled).commit())
    }

    private fun parseStrict(raw: String): List<MemoryFact> {
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { "Saved memory exceeds its storage limit." }
        val array = JSONArray(raw)
        require(array.length() <= MAX_FACTS) { "Saved memory exceeds its record limit." }
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: throw IllegalArgumentException("Invalid memory record.")
                val content = item.optString("content").trim()
                if (content.isNotBlank()) {
                    add(MemoryFact(
                        item.optString("id").ifBlank { UUID.randomUUID().toString() },
                        item.optString("category", "General").ifBlank { "General" }.take(40),
                        content.take(280),
                        item.optLong("updatedAtMs", 0L)
                    ))
                }
            }
        }
    }

    private fun read(context: Context, cipher: NousMemoryCipher): List<MemoryFact> {
        val p = prefs(context)
        if (p.contains(KEY_ENCRYPTED)) {
            val encrypted = p.getString(KEY_ENCRYPTED, "").orEmpty()
            if (encrypted.isBlank()) throw NousMemoryStoreReadException("Encrypted saved memory is unreadable; original data was preserved.")
            val plain = try { cipher.decrypt(encrypted) } catch (e: Throwable) {
                throw NousMemoryStoreReadException("Encrypted saved memory could not be authenticated; original data was preserved.", e)
            }
            return try { parseStrict(plain) } catch (e: Throwable) {
                throw NousMemoryStoreReadException("Decrypted saved memory failed validation; original data was preserved.", e)
            }
        }
        if (!p.contains(KEY_LEGACY)) return emptyList()
        val legacy = p.getString(KEY_LEGACY, "[]").orEmpty()
        val facts = try { parseStrict(legacy) } catch (e: Throwable) {
            throw NousMemoryStoreReadException("Legacy saved memory failed validation; original data was preserved.", e)
        }
        val json = serializeFactsJson(facts)
        val encrypted = try { cipher.encrypt(json) } catch (e: Throwable) {
            throw NousMemoryStoreReadException("Secure memory storage is unavailable; legacy memory was preserved.", e)
        }
        check(cipher.decrypt(encrypted) == json) { "Memory encryption verification failed; legacy memory was preserved." }
        check(p.edit().putString(KEY_ENCRYPTED, encrypted).commit()) { "Could not persist encrypted memory; legacy memory was preserved." }
        val persisted = try { cipher.decrypt(p.getString(KEY_ENCRYPTED, "").orEmpty()) } catch (e: Throwable) {
            throw NousMemoryStoreReadException("Encrypted memory migration could not be verified; legacy memory was preserved.", e)
        }
        check(persisted == json) { "Encrypted memory migration read-back mismatch; legacy memory was preserved." }
        check(p.edit().remove(KEY_LEGACY).commit()) { "Encrypted memory is saved, but legacy plaintext cleanup failed." }
        return facts
    }

    fun loadFacts(context: Context, cipher: NousMemoryCipher = SecureNousMemoryCipher(context)): List<MemoryFact> =
        read(context, cipher)

    fun saveFacts(context: Context, facts: List<MemoryFact>, cipher: NousMemoryCipher = SecureNousMemoryCipher(context)) {
        val p = prefs(context)
        if (p.contains(KEY_ENCRYPTED)) read(context, cipher) // Never overwrite unreadable authenticated data.
        val json = serializeFactsJson(facts.takeLast(MAX_FACTS))
        val encrypted = cipher.encrypt(json)
        check(cipher.decrypt(encrypted) == json) { "Memory encryption verification failed." }
        check(p.edit().putString(KEY_ENCRYPTED, encrypted).commit()) { "Could not persist encrypted memory." }
        check(cipher.decrypt(p.getString(KEY_ENCRYPTED, "").orEmpty()) == json) { "Encrypted memory failed read-back verification." }
        check(p.edit().remove(KEY_LEGACY).commit()) { "Could not remove legacy plaintext memory after encryption." }
    }

    fun addFact(context: Context, content: String, category: String = "General", cipher: NousMemoryCipher = SecureNousMemoryCipher(context)): List<MemoryFact> {
        val clean = content.trim()
        if (clean.isBlank()) return loadFacts(context, cipher)
        val current = loadFacts(context, cipher).filterNot { it.content.equals(clean, true) }.toMutableList()
        current.add(MemoryFact(UUID.randomUUID().toString(), category.trim().ifBlank { "General" }.take(40), clean.take(280), System.currentTimeMillis()))
        saveFacts(context, current, cipher)
        return loadFacts(context, cipher)
    }

    fun removeFact(context: Context, factId: String, cipher: NousMemoryCipher = SecureNousMemoryCipher(context)): List<MemoryFact> {
        val updated = loadFacts(context, cipher).filterNot { it.id == factId }
        saveFacts(context, updated, cipher)
        return updated
    }

    fun clearFacts(context: Context, cipher: NousMemoryCipher = SecureNousMemoryCipher(context)) =
        saveFacts(context, emptyList(), cipher)

    fun extractMemoryCommand(prompt: String): Pair<String, String>? {
        val patterns = listOf(
            Regex("""^(?:please\s+)?remember\s+(?:that\s+)?(.+)$""", RegexOption.IGNORE_CASE),
            Regex("""^(?:save|add)\s+(?:this\s+)?to\s+memory\s*[:\-]\s*(.+)$""", RegexOption.IGNORE_CASE),
            Regex("""^memorize\s*[:\-]?\s*(.+)$""", RegexOption.IGNORE_CASE)
        )
        for (regex in patterns) {
            val match = regex.find(prompt.trim()) ?: continue
            val fact = match.groupValues[1].trim().trimEnd('.')
            if (fact.length in 3..280) return classifyCategory(fact) to fact
        }
        return null
    }

    fun classifyCategory(fact: String): String {
        val lower = fact.lowercase()
        return when {
            listOf("prefer", "always", "never", "style", "format", "tone", "concise", "metric").any { lower.contains(it) } -> "Preference"
            listOf("project", "app", "nous", "kotlin", "code", "build", "repo").any { lower.contains(it) } -> "Project"
            listOf("live", "city", "state", "florida", "car", "vehicle", "work", "job").any { lower.contains(it) } -> "Profile"
            else -> "General"
        }
    }

    fun buildMemorySystemBlock(facts: List<MemoryFact>): String? {
        if (facts.isEmpty()) return null
        val lines = facts.takeLast(25).joinToString("\n") { "- [" + it.category + "] " + it.content }
        return "Persistent User Memory (apply seamlessly when relevant):\n" + lines
    }

    fun parseFactsJson(raw: String): List<MemoryFact> = runCatching { parseStrict(raw) }.getOrDefault(emptyList())

    fun serializeFactsJson(facts: List<MemoryFact>): String {
        val array = JSONArray()
        facts.takeLast(MAX_FACTS).forEach { item ->
            array.put(JSONObject().put("id", item.id).put("category", item.category.take(40))
                .put("content", item.content.take(280)).put("updatedAtMs", item.updatedAtMs))
        }
        return array.toString()
    }

    fun exportFactsJson(context: Context, cipher: NousMemoryCipher = SecureNousMemoryCipher(context)) =
        serializeFactsJson(loadFacts(context, cipher))

    /** Replace local facts from plaintext that was already inside the outer passphrase-encrypted backup. */
    fun restoreFactsJson(context: Context, rawJson: String, cipher: NousMemoryCipher = SecureNousMemoryCipher(context)): List<MemoryFact> {
        val restored = parseStrict(rawJson)
        saveFacts(context, restored, cipher)
        val verified = loadFacts(context, cipher)
        check(verified == restored) { "Restored persistent memory failed local Keystore read-back verification." }
        return verified
    }

    fun importFactsJson(context: Context, rawJson: String, cipher: NousMemoryCipher = SecureNousMemoryCipher(context)): List<MemoryFact> {
        val imported = parseStrict(rawJson)
        val current = loadFacts(context, cipher).toMutableList()
        imported.forEach { item ->
            val index = current.indexOfFirst { it.content.equals(item.content, true) }
            if (index >= 0) current[index] = item else current.add(item)
        }
        val trimmed = current.takeLast(MAX_FACTS)
        saveFacts(context, trimmed, cipher)
        return trimmed
    }
}

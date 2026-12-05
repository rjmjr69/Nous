package com.aetherai.app

import android.content.Context
import com.aetherai.app.data.MemoryFact
import com.aetherai.app.data.NousMemoryCipher
import com.aetherai.app.data.NousMemoryStore
import com.aetherai.app.data.NousMemoryStoreReadException
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Base64

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class NousMemoryStoreTest {
    private val context get() = RuntimeEnvironment.getApplication() as Context
    private val cipher = object : NousMemoryCipher {
        override fun encrypt(plaintext: String) = Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
        override fun decrypt(ciphertext: String) = String(Base64.getDecoder().decode(ciphertext), Charsets.UTF_8)
    }
    private fun prefs() = context.getSharedPreferences("nous_persistent_memory", Context.MODE_PRIVATE)
    @Before fun reset() { prefs().edit().clear().commit() }

    @Test fun memorySerializationAndPromptBlockRemainCompatible() {
        val facts = listOf(MemoryFact("1", "Profile", "Resides in Melrose, Florida", 100L))
        val parsed = NousMemoryStore.parseFactsJson(NousMemoryStore.serializeFactsJson(facts))
        assertEquals(facts, parsed)
        assertTrue(NousMemoryStore.buildMemorySystemBlock(parsed)!!.contains("[Profile] Resides in Melrose, Florida"))
    }

    @Test fun legacyPlaintextMigratesToEncryptedPreference() {
        val p = prefs()
        p.edit().putString("facts_json", """[{"id":"legacy","category":"Profile","content":"Private memory fact","updatedAtMs":1}]""").commit()
        assertEquals("Private memory fact", NousMemoryStore.loadFacts(context, cipher).single().content)
        val encrypted = p.getString("facts_encrypted_v1", "").orEmpty()
        assertTrue(encrypted.isNotBlank())
        assertFalse(encrypted.contains("Private memory fact"))
        assertFalse(p.contains("facts_json"))
    }

    @Test fun corruptedCiphertextIsPreservedAndCannotBeOverwritten() {
        val p = prefs()
        p.edit().putString("facts_encrypted_v1", "not-valid-base64!!!").commit()
        val original = p.getString("facts_encrypted_v1", null)
        assertThrows(NousMemoryStoreReadException::class.java) { NousMemoryStore.loadFacts(context, cipher) }
        assertThrows(NousMemoryStoreReadException::class.java) {
            NousMemoryStore.saveFacts(context, listOf(MemoryFact("new", "General", "replacement", 2L)), cipher)
        }
        assertEquals(original, p.getString("facts_encrypted_v1", null))
    }

    @Test fun portableBackupRestoreReplacesFactsAndReencryptsLocally() {
        NousMemoryStore.saveFacts(context, listOf(MemoryFact("old", "Profile", "Old fact", 1L)), cipher)
        val restored = NousMemoryStore.restoreFactsJson(
            context,
            """[{"id":"new","category":"Project","content":"Restored portable fact","updatedAtMs":2}]""",
            cipher
        )
        assertEquals(listOf("Restored portable fact"), restored.map { it.content })
        assertEquals("Restored portable fact", NousMemoryStore.loadFacts(context, cipher).single().content)
        assertFalse(prefs().getString("facts_encrypted_v1", "").orEmpty().contains("Restored portable fact"))
    }

    @Test fun newMemoryIsNotStoredAsPlaintext() {
        val p = prefs()
        NousMemoryStore.saveFacts(context, listOf(MemoryFact("id", "Profile", "Sensitive detail", 1L)), cipher)
        val raw = p.getString("facts_encrypted_v1", "").orEmpty()
        assertFalse(raw.contains("Sensitive detail"))
        assertEquals("Sensitive detail", NousMemoryStore.loadFacts(context, cipher).single().content)
    }
}

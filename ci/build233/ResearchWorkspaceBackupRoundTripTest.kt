package com.aetherai.app.agent

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class ResearchWorkspaceBackupRoundTripTest {
    private fun sample(title: String) = ResearchWorkspaceSnapshot(
        projects = listOf(ResearchProject("p1", title, createdAtMillis = 10L)),
        tasks = listOf(ResearchTask("t1", "p1", "Task", createdAtMillis = 11L)),
        evidence = listOf(ResearchEvidence("e1", "p1", "Source", "https://example.org", capturedAtMillis = 12L))
    )

    @Test fun exportReturnsNormalizedPortableJsonNotDeviceCiphertext() {
        val prefs = MemoryPrefs()
        val store = ResearchWorkspaceStore(prefs, FakeWorkspaceCipher())
        assertTrue(store.save(sample("Portable project")))
        val exported = store.exportSnapshotJson()
        assertNotNull(exported)
        assertTrue(exported!!.contains("\"schemaVersion\":2"))
        assertTrue(exported.contains("Portable project"))
        assertFalse(exported.contains("test-cipher:"))
        assertTrue(exported.contains("\"evidence\""))
    }

    @Test fun importRequiresExplicitReplacementAndPreservesExistingRecords() {
        val prefs = MemoryPrefs()
        val cipher = FakeWorkspaceCipher()
        val store = ResearchWorkspaceStore(prefs, cipher)
        assertTrue(store.save(sample("Existing project")))
        val incoming = sample("Imported project")
        val denied = store.importSnapshot(incoming, replaceExisting = false)
        assertNotNull(denied)
        assertEquals("Existing project", store.load().projects.single().title)

        assertNull(store.importSnapshot(incoming, replaceExisting = true))
        assertEquals("Imported project", store.load().projects.single().title)
        assertEquals(1, store.load().tasks.size)
        assertEquals(1, store.load().evidence.size)
    }

    @Test fun importRejectsMalformedUnknownVersionAndOversizedSnapshots() {
        val store = ResearchWorkspaceStore(MemoryPrefs(), FakeWorkspaceCipher())
        assertNull(store.prepareImportSnapshot("{not-json"))
        assertNull(store.prepareImportSnapshot("""{"schemaVersion":99,"projects":[],"tasks":[],"evidence":[]}"""))
        assertNull(store.prepareImportSnapshot(" ".repeat(1_500_001)))
    }

    @Test fun corruptDestinationCiphertextIsNeverOverwrittenByImport() {
        val prefs = MemoryPrefs()
        prefs.edit().putString("research_workspace_snapshot_encrypted_v2", "corrupt-device-ciphertext").commit()
        val store = ResearchWorkspaceStore(prefs, FakeWorkspaceCipher())
        val error = store.importSnapshot(sample("Incoming"), replaceExisting = true)
        assertNotNull(error)
        assertEquals("corrupt-device-ciphertext", prefs.getString("research_workspace_snapshot_encrypted_v2", null))
    }

    @Test fun failedDestinationEncryptionPreservesExistingCiphertext() {
        val prefs = MemoryPrefs()
        val goodCipher = FakeWorkspaceCipher()
        val original = ResearchWorkspaceStore(prefs, goodCipher)
        assertTrue(original.save(sample("Keep this")))
        val originalCiphertext = prefs.getString("research_workspace_snapshot_encrypted_v2", null)

        val failingStore = ResearchWorkspaceStore(prefs, FakeWorkspaceCipher(failEncrypt = true))
        val error = failingStore.importSnapshot(sample("Do not commit"), replaceExisting = true)
        assertNotNull(error)
        assertEquals(originalCiphertext, prefs.getString("research_workspace_snapshot_encrypted_v2", null))
        assertEquals("Keep this", ResearchWorkspaceStore(prefs, goodCipher).load().projects.single().title)
    }
}

private class FakeWorkspaceCipher(private val failEncrypt: Boolean = false) : AgentTaskCheckpointCipher {
    override fun encrypt(plaintext: String): String {
        check(!failEncrypt) { "simulated destination encryption failure" }
        return "test-cipher:" + Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
    }
    override fun decrypt(ciphertext: String): String {
        require(ciphertext.startsWith("test-cipher:"))
        return String(Base64.getDecoder().decode(ciphertext.removePrefix("test-cipher:")), Charsets.UTF_8)
    }
}

private class MemoryPrefs : SharedPreferences {
    private val values = mutableMapOf<String, Any>()
    override fun getAll(): MutableMap<String, *> = values.toMutableMap()
    override fun getString(key: String, defValue: String?): String? = values[key] as? String ?: defValue
    override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? = (values[key] as? Set<String>)?.toMutableSet() ?: defValues?.toMutableSet()
    override fun getInt(key: String, defValue: Int): Int = values[key] as? Int ?: defValue
    override fun getLong(key: String, defValue: Long): Long = values[key] as? Long ?: defValue
    override fun getFloat(key: String, defValue: Float): Float = values[key] as? Float ?: defValue
    override fun getBoolean(key: String, defValue: Boolean): Boolean = values[key] as? Boolean ?: defValue
    override fun contains(key: String): Boolean = values.containsKey(key)
    override fun edit(): SharedPreferences.Editor = Editor()
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    private inner class Editor : SharedPreferences.Editor {
        private val updates = mutableMapOf<String, Any?>()
        private val removals = mutableSetOf<String>()
        override fun putString(key: String, value: String?): SharedPreferences.Editor = update(key, value)
        override fun putStringSet(key: String, values: MutableSet<String>?): SharedPreferences.Editor = update(key, values?.toSet())
        override fun putInt(key: String, value: Int): SharedPreferences.Editor = update(key, value)
        override fun putLong(key: String, value: Long): SharedPreferences.Editor = update(key, value)
        override fun putFloat(key: String, value: Float): SharedPreferences.Editor = update(key, value)
        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor = update(key, value)
        override fun remove(key: String): SharedPreferences.Editor { removals += key; updates.remove(key); return this }
        override fun clear(): SharedPreferences.Editor { values.clear(); return this }
        override fun commit(): Boolean { apply(); return true }
        override fun apply() { removals.forEach(values::remove); updates.forEach { (k, v) -> if (v == null) values.remove(k) else values[k] = v } }
        private fun update(key: String, value: Any?): SharedPreferences.Editor { updates[key] = value; removals.remove(key); return this }
    }
}

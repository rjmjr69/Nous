package com.aetherai.app.agent

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class ResearchWorkspaceStoreTest {
    @Test fun persistsProjectsTasksAndEvidenceAcrossStoreInstances() {
        val preferences = MemorySharedPreferences()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        val project = ResearchProject("p1", "Google integration", "Compare official APIs", ResearchProjectStatus.ACTIVE, 10L, 11L)
        val task = ResearchTask("t1", "p1", "Review OAuth scopes", "Find least-privilege scopes", listOf("Read-only first"), ResearchTaskStatus.READY, 12L, 13L)
        val evidence = ResearchEvidence("e1", "p1", "Google OAuth docs", "https://developers.google.com/identity", ResearchEvidenceKind.OFFICIAL_DOCUMENTATION, "Official source", ResearchEvidenceStatus.REVIEWED, 14L, 15L, "https://developers.google.com/identity", "OAuth guide", "Read-only scope excerpt", "a".repeat(64), ResearchRetrievalState.SUCCEEDED)
        store.save(ResearchWorkspaceSnapshot(listOf(project), listOf(task), listOf(evidence)))

        val loaded = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher()).load()
        assertEquals(listOf(project), loaded.projects)
        assertEquals(listOf(task), loaded.tasks)
        assertEquals(listOf(evidence), loaded.evidence)
    }

    @Test fun readsBuild207EvidenceRecordsWithoutRetrievalMetadata() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString(
            "research_workspace_snapshot_v1",
            """{"schemaVersion":1,"projects":[{"id":"p1","title":"Legacy","createdAt":1}],"tasks":[],"evidence":[{"id":"e1","projectId":"p1","title":"Legacy source","url":"https://example.org","capturedAt":2}]}"""
        ).commit()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        val loaded = store.load()
        assertEquals(ResearchWorkspaceLoadStatus.MIGRATED, store.lastLoadStatus)
        assertEquals(null, preferences.getString("research_workspace_snapshot_v1", null))
        assertTrue(preferences.getString("research_workspace_snapshot_encrypted_v2", null)!!.startsWith("test.v1:"))
        assertEquals(ResearchRetrievalState.NOT_FETCHED, loaded.evidence.single().retrievalState)
        assertEquals(null, loaded.evidence.single().retrievedAtMillis)
        assertTrue(loaded.evidence.single().retrievedExcerpt.isEmpty())
    }

    @Test fun malformedStoredJsonFailsClosedToAnEmptyWorkspace() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString("research_workspace_snapshot_v1", "{not-json").commit()
        val loaded = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher()).load()
        assertTrue(loaded.projects.isEmpty())
        assertTrue(loaded.tasks.isEmpty())
        assertTrue(loaded.evidence.isEmpty())
    }

    @Test fun persistedOrphanRecordsAreDiscardedOnLoad() {
        val preferences = MemorySharedPreferences()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        val project = ResearchProject("p1", "Project", createdAtMillis = 1L)
        store.save(ResearchWorkspaceSnapshot(
            projects = listOf(project),
            tasks = listOf(ResearchTask("t1", "unknown-project", "Orphan task", createdAtMillis = 2L)),
            evidence = listOf(ResearchEvidence("e1", "unknown-project", "Orphan source", "https://example.org", capturedAtMillis = 3L))
        ))
        val loaded = store.load()
        assertEquals(1, loaded.projects.size)
        assertTrue(loaded.tasks.isEmpty())
        assertTrue(loaded.evidence.isEmpty())
    }

    @Test fun corruptedEncryptedDataDoesNotFallBackToLegacyPlaintext() {
        val preferences = MemorySharedPreferences()
        preferences.edit()
            .putString("research_workspace_snapshot_encrypted_v2", "test.v1:not-valid")
            .putString("research_workspace_snapshot_v1", """{"projects":[{"id":"p1","title":"Legacy","createdAt":1}],"tasks":[],"evidence":[]}""")
            .commit()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        val result = store.loadResult()
        assertEquals(ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED, result.status)
        assertTrue(result.snapshot.projects.isEmpty())
        assertTrue(preferences.contains("research_workspace_snapshot_v1"))
    }

    @Test fun blankEncryptedRecordDoesNotFallBackToLegacyPlaintext() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString("research_workspace_snapshot_encrypted_v2", "")
            .putString("research_workspace_snapshot_v1", """{"projects":[{"id":"p1","title":"Legacy","createdAt":1}],"tasks":[],"evidence":[]}""").commit()
        val result = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher()).loadResult()
        assertEquals(ResearchWorkspaceLoadStatus.CORRUPT_ENCRYPTED, result.status)
        assertTrue(result.snapshot.projects.isEmpty())
        assertTrue(preferences.contains("research_workspace_snapshot_v1"))
    }

    @Test fun failedMigrationRetainsLegacyDataAndReportsFailure() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString("research_workspace_snapshot_v1",
            """{"projects":[{"id":"p1","title":"Legacy","createdAt":1}],"tasks":[],"evidence":[]}""").commit()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher(failEncrypt = true))
        val result = store.loadResult()
        assertEquals(ResearchWorkspaceLoadStatus.MIGRATION_FAILED, result.status)
        assertEquals("Legacy", result.snapshot.projects.single().title)
        assertTrue(preferences.contains("research_workspace_snapshot_v1"))
        assertEquals(null, preferences.getString("research_workspace_snapshot_encrypted_v2", null))
    }

    @Test fun saveDoesNotOverwriteAnUnreadableEncryptedWorkspace() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString("research_workspace_snapshot_encrypted_v2", "corrupt-ciphertext").commit()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        assertTrue(!store.save(ResearchWorkspaceSnapshot(projects = listOf(ResearchProject("p1", "New", createdAtMillis = 1L)))))
        assertEquals("corrupt-ciphertext", preferences.getString("research_workspace_snapshot_encrypted_v2", null))
    }

    @Test fun backupExportContainsPortableJsonButNeverDeviceCiphertext() {
        val preferences = MemorySharedPreferences()
        val cipher = TestResearchWorkspaceCipher()
        val store = ResearchWorkspaceStore(preferences, cipher)
        val project = ResearchProject("p1", "Portable research", createdAtMillis = 1L)
        assertTrue(store.save(ResearchWorkspaceSnapshot(projects = listOf(project))))
        val encryptedBefore = preferences.getString("research_workspace_snapshot_encrypted_v2", null)
        val exported = store.exportForBackup()
        assertTrue(exported.contains("Portable research"))
        assertTrue(!exported.contains("test.v1:"))
        assertEquals(encryptedBefore, preferences.getString("research_workspace_snapshot_encrypted_v2", null))
    }

    @Test fun portableBackupRestoresAndReencryptsWithDestinationCipher() {
        val sourcePrefs = MemorySharedPreferences()
        val sourceCipher = TestResearchWorkspaceCipher()
        val source = ResearchWorkspaceStore(sourcePrefs, sourceCipher)
        val snapshot = ResearchWorkspaceSnapshot(
            projects = listOf(ResearchProject("p1", "Move to new phone", createdAtMillis = 1L)),
            tasks = listOf(ResearchTask("t1", "p1", "Verify imported project", createdAtMillis = 2L)),
            evidence = listOf(ResearchEvidence("e1", "p1", "Android Keystore docs", "https://developer.android.com/privacy-and-security/keystore", capturedAtMillis = 3L))
        )
        assertTrue(source.save(snapshot))
        val portableJson = source.exportForBackup()

        val destinationPrefs = MemorySharedPreferences()
        val destinationCipher = TestResearchWorkspaceCipher(prefix = "destination.v1:")
        val destination = ResearchWorkspaceStore(destinationPrefs, destinationCipher)
        assertTrue(destination.restoreFromBackup(portableJson))
        assertTrue(destinationPrefs.getString("research_workspace_snapshot_encrypted_v2", null)!!.startsWith("destination.v1:"))
        assertEquals(snapshot.projects, destination.load().projects)
        assertEquals(snapshot.tasks, destination.load().tasks)
        assertEquals(snapshot.evidence, destination.load().evidence)
    }

    @Test fun restoreDoesNotOverwriteCorruptDeviceWorkspace() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString("research_workspace_snapshot_encrypted_v2", "preserve-this-corrupt-ciphertext").commit()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        val portable = """{"format":"nous_research_workspace_portable_v1","schemaVersion":1,"snapshot":{"schemaVersion":2,"projects":[{"id":"p1","title":"Imported","createdAt":1}],"tasks":[],"evidence":[]}}"""
        assertTrue(!store.restoreFromBackup(portable))
        assertEquals("preserve-this-corrupt-ciphertext", preferences.getString("research_workspace_snapshot_encrypted_v2", null))
    }

    @Test fun restoreRejectsIncompleteOrOversizedPortableSnapshot() {
        val preferences = MemorySharedPreferences()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        assertTrue(!store.restoreFromBackup("""{"format":"nous_research_workspace_portable_v1","schemaVersion":1,"snapshot":{"schemaVersion":2,"projects":[],"tasks":[]}}"""))
        assertTrue(!store.restoreFromBackup("""{"format":"unknown","schemaVersion":1,"snapshot":{"schemaVersion":2,"projects":[],"tasks":[],"evidence":[]}}"""))
        val tooManyProjects = (1..(ResearchWorkspacePolicy.MAX_PROJECTS + 1)).joinToString(",") { index ->
            """{"id":"p$index","title":"Project $index","createdAt":1}"""
        }
        val oversized = """{"format":"nous_research_workspace_portable_v1","schemaVersion":1,"snapshot":{"schemaVersion":2,"projects":[$tooManyProjects],"tasks":[],"evidence":[]}}"""
        assertTrue(!store.restoreFromBackup(oversized))
        assertTrue(!preferences.contains("research_workspace_snapshot_encrypted_v2"))
    }

    @Test fun exportFailsClosedWhenLocalEncryptedWorkspaceIsUnreadable() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString("research_workspace_snapshot_encrypted_v2", "corrupt-ciphertext").commit()
        val store = ResearchWorkspaceStore(preferences, TestResearchWorkspaceCipher())
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) { store.exportForBackup() }
        assertEquals("corrupt-ciphertext", preferences.getString("research_workspace_snapshot_encrypted_v2", null))
    }

    @Test fun savesOnlyEncryptedWorkspaceAndReloadsAcrossInstances() {
        val preferences = MemorySharedPreferences()
        val cipher = TestResearchWorkspaceCipher()
        val store = ResearchWorkspaceStore(preferences, cipher)
        val snapshot = ResearchWorkspaceSnapshot(projects = listOf(ResearchProject("p1", "Encrypted project", createdAtMillis = 1L)))
        assertTrue(store.save(snapshot))
        val encrypted = preferences.getString("research_workspace_snapshot_encrypted_v2", null)
        assertTrue(encrypted!!.startsWith("test.v1:"))
        assertEquals(null, preferences.getString("research_workspace_snapshot_v1", null))
        assertEquals(snapshot.projects, ResearchWorkspaceStore(preferences, cipher).load().projects)
    }

    @Test fun restoreRollsBackPreviousWorkspaceWhenPostCommitReadBackFails() {
        val preferences = MemorySharedPreferences()
        val stableCipher = TestResearchWorkspaceCipher()
        val original = ResearchWorkspaceSnapshot(
            projects = listOf(ResearchProject("old", "Keep existing workspace", createdAtMillis = 1L))
        )
        val stableStore = ResearchWorkspaceStore(preferences, stableCipher)
        assertTrue(stableStore.save(original))
        val originalCiphertext = preferences.getString("research_workspace_snapshot_encrypted_v2", null)
        val incomingStore = ResearchWorkspaceStore(MemorySharedPreferences(), stableCipher)
        assertTrue(incomingStore.save(ResearchWorkspaceSnapshot(
            projects = listOf(ResearchProject("new", "Incoming workspace", createdAtMillis = 2L))
        )))
        val incoming = incomingStore.exportForBackup()

        val failingReadBackCipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String): String = stableCipher.encrypt(plaintext)
            override fun decrypt(ciphertext: String): String {
                if (preferences.getString("research_workspace_snapshot_encrypted_v2", null) != originalCiphertext) {
                    throw IllegalStateException("Forced post-commit verification failure.")
                }
                return stableCipher.decrypt(ciphertext)
            }
        }
        val restoringStore = ResearchWorkspaceStore(preferences, failingReadBackCipher)
        assertFalse(restoringStore.restoreFromBackup(incoming, replaceExisting = true))
        assertEquals(originalCiphertext, preferences.getString("research_workspace_snapshot_encrypted_v2", null))
        assertEquals(original, ResearchWorkspaceStore(preferences, stableCipher).load())
    }


}

class OwnerLocalNoteStoreTest {
    @Test fun storesOnlyEncryptedNoteContentAndVerifiesReadBack() {
        val preferences = MemorySharedPreferences()
        val cipher = TestResearchWorkspaceCipher()
        val store = OwnerLocalNoteStore(preferences, cipher) { 1234L }
        val note = store.create("Private title", "Sensitive note body")
        assertNotNull(note)
        assertEquals("Private title", note!!.title)
        assertEquals("Sensitive note body", note.body)
        assertEquals(note, OwnerLocalNoteStore(preferences, cipher).findById(note.id))
        val encrypted = preferences.getString("encrypted_owner_local_notes_v1", null)
        assertTrue(encrypted!!.startsWith("test.v1:"))
        assertFalse(encrypted.contains("Sensitive note body"))
        assertEquals(1, store.list().size)
    }

    @Test fun invalidAndOversizedNotesAreRejectedWithoutChangingStoredData() {
        val preferences = MemorySharedPreferences()
        val cipher = TestResearchWorkspaceCipher()
        val store = OwnerLocalNoteStore(preferences, cipher)
        val note = store.create("Keep", "Existing note")!!
        assertEquals(null, store.create("", "No title"))
        assertEquals(null, store.create("Oversized", "x".repeat(OwnerLocalNoteStore.MAX_BODY_CHARS + 1)))
        assertEquals(listOf(note), store.list())
    }

    @Test fun corruptEncryptedStoreFailsClosedAndIsNotOverwritten() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString("encrypted_owner_local_notes_v1", "corrupt").commit()
        val store = OwnerLocalNoteStore(preferences, TestResearchWorkspaceCipher())
        assertEquals(null, store.create("Do not overwrite", "Corrupt data"))
        assertEquals("corrupt", preferences.getString("encrypted_owner_local_notes_v1", null))
        assertTrue(store.list().isEmpty())
    }

}

private class TestResearchWorkspaceCipher(private val failEncrypt: Boolean = false, private val prefix: String = "test.v1:") : AgentTaskCheckpointCipher {
    override fun encrypt(plaintext: String): String {
        check(!failEncrypt) { "test encryption failure" }
        return prefix + Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
    }
    override fun decrypt(ciphertext: String): String {
        require(ciphertext.startsWith(prefix))
        return String(Base64.getDecoder().decode(ciphertext.removePrefix(prefix)), Charsets.UTF_8)
    }
}

/** Lightweight fake avoids Robolectric's SDK ceiling and exercises only the SharedPreferences contract. */
private class MemorySharedPreferences : SharedPreferences {
    private val values = mutableMapOf<String, Any>()

    override fun getAll(): MutableMap<String, *> = values.toMutableMap()
    override fun getString(key: String, defValue: String?): String? = values[key] as? String ?: defValue
    override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? =
        (values[key] as? Set<String>)?.toMutableSet() ?: defValues?.toMutableSet()
    override fun getInt(key: String, defValue: Int): Int = values[key] as? Int ?: defValue
    override fun getLong(key: String, defValue: Long): Long = values[key] as? Long ?: defValue
    override fun getFloat(key: String, defValue: Float): Float = values[key] as? Float ?: defValue
    override fun getBoolean(key: String, defValue: Boolean): Boolean = values[key] as? Boolean ?: defValue
    override fun contains(key: String): Boolean = values.containsKey(key)
    override fun edit(): SharedPreferences.Editor = MemoryEditor()
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

    private inner class MemoryEditor : SharedPreferences.Editor {
        private val updates = mutableMapOf<String, Any?>()
        private val removals = mutableSetOf<String>()
        private var clearRequested = false
        override fun putString(key: String, value: String?): SharedPreferences.Editor = update(key, value)
        override fun putStringSet(key: String, values: MutableSet<String>?): SharedPreferences.Editor = update(key, values?.toSet())
        override fun putInt(key: String, value: Int): SharedPreferences.Editor = update(key, value)
        override fun putLong(key: String, value: Long): SharedPreferences.Editor = update(key, value)
        override fun putFloat(key: String, value: Float): SharedPreferences.Editor = update(key, value)
        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor = update(key, value)
        override fun remove(key: String): SharedPreferences.Editor { removals += key; updates.remove(key); return this }
        override fun clear(): SharedPreferences.Editor { clearRequested = true; return this }
        override fun commit(): Boolean { applyChanges(); return true }
        override fun apply() = applyChanges()
        private fun update(key: String, value: Any?): SharedPreferences.Editor { updates[key] = value; removals.remove(key); return this }
        private fun applyChanges() {
            if (clearRequested) values.clear()
            removals.forEach(values::remove)
            updates.forEach { (key, value) -> if (value == null) values.remove(key) else values[key] = value }
        }
    }
}

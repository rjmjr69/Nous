package com.aetherai.app.agent

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResearchWorkspaceStoreTest {
    @Test fun persistsProjectsTasksAndEvidenceAcrossStoreInstances() {
        val preferences = MemorySharedPreferences()
        val store = ResearchWorkspaceStore(preferences)
        val project = ResearchProject("p1", "Google integration", "Compare official APIs", ResearchProjectStatus.ACTIVE, 10L, 11L)
        val task = ResearchTask("t1", "p1", "Review OAuth scopes", "Find least-privilege scopes", listOf("Read-only first"), ResearchTaskStatus.READY, 12L, 13L)
        val evidence = ResearchEvidence("e1", "p1", "Google OAuth docs", "https://developers.google.com/identity", ResearchEvidenceKind.OFFICIAL_DOCUMENTATION, "Official source", ResearchEvidenceStatus.REVIEWED, 14L)
        store.save(ResearchWorkspaceSnapshot(listOf(project), listOf(task), listOf(evidence)))

        val loaded = ResearchWorkspaceStore(preferences).load()
        assertEquals(listOf(project), loaded.projects)
        assertEquals(listOf(task), loaded.tasks)
        assertEquals(listOf(evidence), loaded.evidence)
    }

    @Test fun malformedStoredJsonFailsClosedToAnEmptyWorkspace() {
        val preferences = MemorySharedPreferences()
        preferences.edit().putString("research_workspace_snapshot_v1", "{not-json").commit()
        val loaded = ResearchWorkspaceStore(preferences).load()
        assertTrue(loaded.projects.isEmpty())
        assertTrue(loaded.tasks.isEmpty())
        assertTrue(loaded.evidence.isEmpty())
    }

    @Test fun persistedOrphanRecordsAreDiscardedOnLoad() {
        val preferences = MemorySharedPreferences()
        val store = ResearchWorkspaceStore(preferences)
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

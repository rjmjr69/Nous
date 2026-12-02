package com.aetherai.app.agent

import android.content.Context
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ResearchWorkspaceStoreTest {
    private val preferences by lazy {
        RuntimeEnvironment.getApplication().getSharedPreferences("research_workspace_store_test", Context.MODE_PRIVATE)
    }
    private lateinit var store: ResearchWorkspaceStore

    @Before fun setUp() {
        preferences.edit().clear().commit()
        store = ResearchWorkspaceStore(preferences)
    }

    @After fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test fun persistsProjectsTasksAndEvidenceAcrossStoreInstances() {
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
        preferences.edit().putString("research_workspace_snapshot_v1", "{not-json").commit()
        val loaded = store.load()
        assertTrue(loaded.projects.isEmpty())
        assertTrue(loaded.tasks.isEmpty())
        assertTrue(loaded.evidence.isEmpty())
    }

    @Test fun persistedOrphanRecordsAreDiscardedOnLoad() {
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

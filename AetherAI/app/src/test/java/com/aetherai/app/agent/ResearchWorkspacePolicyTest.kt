package com.aetherai.app.agent

import com.aetherai.app.data.HtmlReadableTextResult

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResearchWorkspacePolicyTest {
    @Test fun warningOnlyHtmlDoesNotProduceAReplacementSourceCapture() {
        val preview = ResearchSourceIntelligence.buildPreviewExcerpt(
            HtmlReadableTextResult(
                text = "",
                inputTruncated = false,
                malformedInput = true,
                outputTruncated = false
            )
        )

        assertNull(preview)
    }

    @Test fun partialHtmlCaptureContainsOnlyTheTextActuallyExtracted() {
        val preview = ResearchSourceIntelligence.buildPreviewExcerpt(
            HtmlReadableTextResult(
                text = "safe prefix",
                inputTruncated = false,
                malformedInput = true,
                outputTruncated = false
            )
        )

        assertNotNull(preview)
        assertTrue(preview!!.isPartial)
        assertTrue(preview.text.contains("safe prefix"))
        assertFalse(preview.text.contains("original attachment remains available"))
    }

    @Test fun onlyPublicHttpAndHttpsEvidenceUrlsAreAccepted() {
        assertTrue(ResearchWorkspacePolicy.isAllowedEvidenceUrl("https://developer.android.com/guide"))
        assertTrue(ResearchWorkspacePolicy.isAllowedEvidenceUrl("http://example.org/reference"))
        assertFalse(ResearchWorkspacePolicy.isAllowedEvidenceUrl("file:///data/private.txt"))
        assertFalse(ResearchWorkspacePolicy.isAllowedEvidenceUrl("javascript:alert(1)"))
        assertFalse(ResearchWorkspacePolicy.isAllowedEvidenceUrl("https://user:pass@example.org/private"))
        assertFalse(ResearchWorkspacePolicy.isAllowedEvidenceUrl("not a url"))
    }

    @Test fun projectAndTaskRequireARealOwnerDefinedGoal() {
        assertNotNull(ResearchWorkspacePolicy.validateProject("  ", "description"))
        assertNull(ResearchWorkspacePolicy.validateProject("Gmail research", "Compare official APIs"))
        assertNotNull(ResearchWorkspacePolicy.validateTask("", "Inspect OAuth", "", emptyList()))
        assertNull(ResearchWorkspacePolicy.validateTask("project-1", "Inspect OAuth", "Compare scopes", listOf("Least privilege")))
    }

    @Test fun evidenceRequiresAProjectTitleAndSafeSourceUrl() {
        assertNotNull(ResearchWorkspacePolicy.validateEvidence("p1", "Android docs", "file:///secret", ""))
        assertNotNull(ResearchWorkspacePolicy.validateEvidence("", "Android docs", "https://developer.android.com", ""))
        assertNull(ResearchWorkspacePolicy.validateEvidence("p1", "Android docs", "https://developer.android.com", "Official documentation"))
    }

    @Test fun normalizationDropsOrphanedTasksAndEvidence() {
        val project = ResearchProject("p1", "Project", createdAtMillis = 1L)
        val snapshot = ResearchWorkspaceSnapshot(
            projects = listOf(project),
            tasks = listOf(
                ResearchTask("t1", "p1", "Keep", createdAtMillis = 1L),
                ResearchTask("t2", "missing", "Drop", createdAtMillis = 1L)
            ),
            evidence = listOf(
                ResearchEvidence("e1", "p1", "Docs", "https://developer.android.com", capturedAtMillis = 1L),
                ResearchEvidence("e2", "missing", "Orphan", "https://example.org", capturedAtMillis = 1L)
            )
        )
        val normalized = ResearchWorkspacePolicy.normalize(snapshot)
        assertEquals(listOf("t1"), normalized.tasks.map { it.id })
        assertEquals(listOf("e1"), normalized.evidence.map { it.id })
    }

    @Test fun normalizationBoundsCollectionsAndText() {
        val projects = (1..(ResearchWorkspacePolicy.MAX_PROJECTS + 5)).map {
            ResearchProject("p$it", " P$it ", createdAtMillis = it.toLong())
        }
        val normalized = ResearchWorkspacePolicy.normalize(ResearchWorkspaceSnapshot(projects = projects))
        assertEquals(ResearchWorkspacePolicy.MAX_PROJECTS, normalized.projects.size)
        assertEquals("P1", normalized.projects.first().title)
        assertTrue(normalized.projects.all { it.title.length <= ResearchWorkspacePolicy.MAX_TITLE_LENGTH })
    }

    @Test fun normalizationPreservesExcerptBoundaryWhitespaceAndRehashesStoredBytes() {
        val excerpt = " x "
        val project = ResearchProject("p1", "Project", createdAtMillis = 1L)
        val evidence = ResearchEvidence(
            id = "e1",
            projectId = "p1",
            title = "Docs",
            url = "https://developer.android.com",
            capturedAtMillis = 1L,
            retrievedExcerpt = excerpt,
            contentSha256 = "0".repeat(64)
        )

        val normalized = ResearchWorkspacePolicy.normalize(
            ResearchWorkspaceSnapshot(projects = listOf(project), evidence = listOf(evidence))
        ).evidence.single()
        val expectedHash = java.security.MessageDigest.getInstance("SHA-256")
            .digest(excerpt.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }

        assertEquals(excerpt, normalized.retrievedExcerpt)
        assertEquals(expectedHash, normalized.contentSha256)
    }

    @Test fun statusEnumsExposeReviewAndExecutionStatesWithoutClaimingVerification() {
        assertEquals(ResearchTaskStatus.BLOCKED, ResearchTaskStatus.valueOf("BLOCKED"))
        assertEquals(ResearchEvidenceStatus.UNREVIEWED, ResearchEvidenceStatus.valueOf("UNREVIEWED"))
        assertEquals(ResearchEvidenceStatus.CONFLICTED, ResearchEvidenceStatus.valueOf("CONFLICTED"))
        assertEquals(ResearchEvidenceStatus.OUTDATED, ResearchEvidenceStatus.valueOf("OUTDATED"))
    }
}

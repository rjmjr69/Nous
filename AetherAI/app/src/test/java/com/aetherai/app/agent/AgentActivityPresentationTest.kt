package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentActivityPresentationTest {
    @Test fun runningStateUsesRecordedDetailAndDoesNotInventProgress() {
        val view = AgentActivityPresentationFactory.from(AgentJobStatus.RUNNING, "Searching the approved source list.")
        assertEquals("Working", view.title)
        assertEquals("Searching the approved source list.", view.explanation)
        assertFalse(view.requiresOwner)
        assertFalse(view.terminal)
    }

    @Test fun waitingAndReviewStatesClearlyRequireOwner() {
        assertTrue(AgentActivityPresentationFactory.from(AgentJobStatus.WAITING_FOR_OWNER, "Owner session inactive.").requiresOwner)
        assertTrue(AgentActivityPresentationFactory.from(AgentJobStatus.NEEDS_REVIEW, "Interrupted by restart.").requiresOwner)
    }

    @Test fun completionIsTerminalAndUsesOnlyRecordedSummary() {
        val view = AgentActivityPresentationFactory.from(AgentJobStatus.COMPLETED, "Verified read-only result saved.")
        assertEquals("Completed", view.title)
        assertTrue(view.terminal)
        assertEquals("Verified read-only result saved.", view.explanation)
    }

    @Test fun missingSummaryDoesNotInventAnAction() {
        val view = AgentActivityPresentationFactory.from(AgentJobStatus.RUNNING, "  ")
        assertEquals("No additional activity detail was recorded.", view.explanation)
    }

    @Test fun summaryIsBounded() {
        val view = AgentActivityPresentationFactory.from(AgentJobStatus.FAILED, "x".repeat(700))
        assertEquals(500, view.explanation.length)
    }
}

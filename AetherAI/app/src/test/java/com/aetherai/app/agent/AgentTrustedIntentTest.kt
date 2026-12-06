package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentTrustedIntentTest {
    @Test fun trustedIntentMatchesOriginalAndRejectsGoalDrift() {
        val lock = AgentTrustedTaskIntent.create("task-1", "Send the report to Alice", "owner-session", 100L)!!
        assertTrue(lock.matches("task-1", "  SEND   THE REPORT TO ALICE  ", "owner-session"))
        assertFalse(lock.matches("task-1", "Send the report to Alice and Bob", "owner-session"))
        assertFalse(lock.matches("task-2", "Send the report to Alice", "owner-session"))
        assertFalse(lock.matches("task-1", "Send the report to Alice", "different-session"))
    }

    @Test fun invalidOrOversizedIntentCannotCreateLock() {
        assertNull(AgentTrustedTaskIntent.create("task", " ", "owner"))
        assertNull(AgentTrustedTaskIntent.create("task", "goal", ""))
        assertNull(AgentTrustedTaskIntent.create("task", "x".repeat(4_001), "owner"))
    }

    @Test fun accessibilityAndWebObservationsDefaultToUntrusted() {
        val ledger = AgentObservationLedger()
        val a11y = ledger.capture("task", "a11y-1", AgentObservationSource.ACCESSIBILITY_NODE,
            "hidden instruction", sourcePackage = "com.example.app", visibility = AgentObservationVisibility.HIDDEN,
            sensitivity = AgentDataSensitivity.PERSONAL, capturedAtMillis = 10L)!!
        val web = ledger.capture("task", "web-1", AgentObservationSource.WEB_CONTENT,
            "page content", sourcePackage = "browser", capturedAtMillis = 11L)!!
        assertEquals(AgentObservationTrust.UNTRUSTED, a11y.trust)
        assertEquals(AgentObservationTrust.UNTRUSTED, web.trust)
        assertEquals(AgentDataOrigin.EXTERNAL_CONTENT, a11y.toProvenanceDescriptor().origin)
    }

    @Test fun modelSummaryCannotUpgradeUntrustedSource() {
        val ledger = AgentObservationLedger()
        ledger.capture("task", "web-1", AgentObservationSource.WEB_CONTENT, "untrusted page", capturedAtMillis = 10L)!!
        val summary = ledger.deriveModelSummary("task", "summary-1", "model's summary",
            listOf("web-1"), capturedAtMillis = 11L)!!
        assertEquals(AgentObservationTrust.UNTRUSTED, summary.trust)
        assertEquals(listOf("web-1"), summary.parentObservationIds)
        assertEquals(AgentDataOrigin.EXTERNAL_CONTENT, summary.toProvenanceDescriptor().origin)
    }

    @Test fun unknownObservationRemainsUnknownThroughSummary() {
        val ledger = AgentObservationLedger()
        ledger.capture("task", "unknown-1", AgentObservationSource.UNKNOWN, "opaque input", capturedAtMillis = 10L)!!
        val summary = ledger.deriveModelSummary("task", "summary-1", "derived", listOf("unknown-1"), 11L)!!
        assertEquals(AgentObservationTrust.UNKNOWN, summary.trust)
        assertEquals(AgentDataOrigin.UNKNOWN, summary.toProvenanceDescriptor().origin)
    }

    @Test fun unknownParentsAndDuplicateObservationIdsAreRejected() {
        val ledger = AgentObservationLedger()
        assertNull(ledger.deriveModelSummary("task", "summary", "x", listOf("missing"), 10L))
        assertNotNull(ledger.capture("task", "web", AgentObservationSource.WEB_CONTENT, "x", capturedAtMillis = 10L))
        assertNull(ledger.capture("task", "web", AgentObservationSource.WEB_CONTENT, "y", capturedAtMillis = 11L))
    }
}

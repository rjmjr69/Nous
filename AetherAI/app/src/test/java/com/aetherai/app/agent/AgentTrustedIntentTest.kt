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

    @Test fun modelSummaryInheritsMostRestrictiveSensitivityVisibilityAndSourceOrigin() {
        val ledger = AgentObservationLedger()
        val public = ledger.capture(
            "task-summary", "public-parent", AgentObservationSource.USER_REQUEST, "public",
            visibility = AgentObservationVisibility.VISIBLE,
            sensitivity = AgentDataSensitivity.PUBLIC, capturedAtMillis = 10L
        )!!
        val secret = ledger.capture(
            "task-summary", "secret-parent", AgentObservationSource.MESSAGE_CONTENT, "private",
            visibility = AgentObservationVisibility.HIDDEN,
            sensitivity = AgentDataSensitivity.SECRET, capturedAtMillis = 11L
        )!!
        val summary = ledger.deriveModelSummary(
            "task-summary", "summary", "combined summary",
            listOf(public.observationId, secret.observationId), 12L
        )!!
        assertEquals(AgentDataSensitivity.SECRET, summary.sensitivity)
        assertEquals(AgentObservationVisibility.HIDDEN, summary.visibility)
        assertEquals(AgentObservationTrust.UNTRUSTED, summary.trust)
        assertEquals(AgentDataOrigin.MODEL_GENERATED, summary.toProvenanceDescriptor().origin)
        val lineage = ledger.resolveLineage("task-summary", "summary")!!
        assertEquals(listOf("public-parent", "secret-parent", "summary"), lineage.map { it.observationId })
    }

    @Test fun connectedServiceAndToolObservationsKeepTheirOrigin() {
        val ledger = AgentObservationLedger()
        val connected = ledger.capture(
            "task-origin", "connected", AgentObservationSource.MESSAGE_CONTENT, "message", capturedAtMillis = 10L
        )!!
        val tool = ledger.capture(
            "task-origin", "tool", AgentObservationSource.TOOL_OUTPUT, "tool result", capturedAtMillis = 11L
        )!!
        assertEquals(AgentDataOrigin.CONNECTED_SERVICE, connected.toProvenanceDescriptor().origin)
        assertEquals(AgentDataOrigin.TOOL_OUTPUT, tool.toProvenanceDescriptor().origin)
    }

    @Test fun observationOverflowFailsClosedUntilTaskCleanup() {
        val ledger = AgentObservationLedger()
        repeat(256) { index ->
            assertNotNull(
                ledger.capture(
                    "task-overflow", "observation-$index", AgentObservationSource.USER_REQUEST,
                    "owner-authored observation $index", capturedAtMillis = 1_000L + index
                )
            )
        }
        assertNotNull(ledger.get("task-overflow", "observation-0"))
        assertNull(
            ledger.capture(
                "task-overflow", "observation-overflow", AgentObservationSource.HOST_STATE,
                "host state after overflow", capturedAtMillis = 2_000L
            )
        )
        assertNull(ledger.get("task-overflow", "observation-255"))
        assertNull(ledger.resolveLineage("task-overflow", "observation-255"))
        assertNull(
            ledger.capture(
                "task-overflow", "later-owner-request", AgentObservationSource.USER_REQUEST,
                "later owner request", capturedAtMillis = 2_001L
            )
        )
        assertNull(
            ledger.deriveModelSummary(
                "task-overflow", "summary-after-overflow", "summary",
                listOf("observation-255"), 2_002L
            )
        )
        ledger.clear("task-overflow")
        val afterCleanup = ledger.capture(
            "task-overflow", "fresh-observation", AgentObservationSource.USER_REQUEST,
            "fresh task observation", capturedAtMillis = 2_003L
        )
        assertEquals(AgentObservationTrust.USER_AUTHORED, afterCleanup?.trust)
        assertNotNull(ledger.resolveLineage("task-overflow", "fresh-observation"))
    }

}
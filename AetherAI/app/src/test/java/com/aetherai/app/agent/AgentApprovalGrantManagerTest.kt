package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentApprovalGrantManagerTest {
    private fun request(
        task: String, step: String, tool: String, arguments: Map<String, Any?>,
        risk: AgentActionRisk, now: () -> Long,
        targetArgument: String? = null, destinationArgument: String? = null
    ): AgentApprovalRequest {
        val types = arguments.mapValues { AgentArgumentType.STRING }
        val spec = AgentToolSpec(
            tool, "Test approval action.", types, arguments.keys, risk, AgentToolAvailability.AVAILABLE,
            targetArgument = targetArgument, destinationArgument = destinationArgument
        )
        val envelope = AgentActionAuthorizationEnvelopeFactory(now).create(
            task, step, "Owner-requested test action", spec, arguments, emptyList(), false
        )!!
        return AgentApprovalRequest(task, step, tool, envelope.argumentsSha256, risk, envelope.envelopeSha256,
            envelope.intentSha256, envelope.target, envelope.destination, envelope.provenance,
            envelope.estimatedCostMicros, envelope.createdAtMillis, envelope.expiresAtMillis, envelope.paidUseAuthorized)
    }


    @Test fun revokeGrantRemovesOnlyTheUnclaimedGrant() {
        val manager = AgentApprovalGrantManager({ it == "owner" }) { 10_000L }
        val request = request("task", "step", "files.delete", mapOf("file" to "note.txt"),
            AgentActionRisk.LOCAL_WRITE, { 10_000L }, "file")
        val first = manager.issueAfterOwnerConfirmation(request, "owner")
        val second = manager.issueAfterOwnerConfirmation(request.copy(stepId = "step-2"), "owner")
        manager.revokeGrant(first)
        assertFalse(manager.consume(first, request, "owner"))
        assertTrue(manager.consume(second, request.copy(stepId = "step-2"), "owner"))
    }

    @Test fun grantExpiresAndCannotBeReplayed() {
        var now = 1_000L
        val manager = AgentApprovalGrantManager({ it == "owner" }) { now }
        val request = request("task", "step", "gmail.send", mapOf("to" to "a@example.com"), AgentActionRisk.EXTERNAL_WRITE, { now }, "to", "to")
        val grant = manager.issueAfterOwnerConfirmation(request, "owner", 1_000L)
        assertTrue(manager.consume(grant, request, "owner"))
        assertFalse(manager.consume(grant, request, "owner"))
        val second = manager.issueAfterOwnerConfirmation(request, "owner", 1_000L)
        now += 1_000L
        assertFalse(manager.consume(second, request, "owner"))
    }


    @Test fun grantDeadlineNeverOutlivesTheAuthorizationEnvelope() {
        var now = 1_000L
        val request = request("task", "step", "gmail.send", mapOf("to" to "a@example.com"),
            AgentActionRisk.EXTERNAL_WRITE, { now }, "to", "to")
        val manager = AgentApprovalGrantManager({ now = 170_000L; true }) { now }
        val grant = manager.issueAfterOwnerConfirmation(request, "owner")
        assertEquals(request.expiresAtMillis, grant.expiresAtMillis)
    }

    @Test fun grantIsRejectedWhenLessThanMinimumEnvelopeLifetimeRemains() {
        var now = 1_000L
        val request = request("task", "step", "gmail.send", mapOf("to" to "a@example.com"),
            AgentActionRisk.EXTERNAL_WRITE, { now }, "to", "to")
        val manager = AgentApprovalGrantManager({ now = request.expiresAtMillis - 500L; true }) { now }
        assertThrows(IllegalArgumentException::class.java) { manager.issueAfterOwnerConfirmation(request, "owner") }
    }

    @Test fun grantIsBoundToOwnerSessionAndExactRiskAndTool() {
        val manager = AgentApprovalGrantManager({ it == "owner-A" }) { 10_000L }
        val request = request("task", "step", "files.delete", mapOf("file" to "report.pdf"), AgentActionRisk.DESTRUCTIVE, { 10_000L }, "file")
        val grant = manager.issueAfterOwnerConfirmation(request, "owner-A")
        assertFalse(manager.consume(grant, request.copy(toolName = "files.share"), "owner-A"))
        val changedArgumentsGrant = manager.issueAfterOwnerConfirmation(request, "owner-A")
        assertFalse(manager.consume(changedArgumentsGrant, request.copy(argumentsSha256 = "f".repeat(64)), "owner-A"))
        val second = manager.issueAfterOwnerConfirmation(request, "owner-A")
        assertFalse(manager.consume(second, request, "owner-B"))
    }

    @Test fun revokedOwnerSessionCannotConsumeGrant() {
        var activeOwner = "owner-A"
        val manager = AgentApprovalGrantManager({ it == activeOwner }) { 10_000L }
        val request = request("task", "step", "files.delete", mapOf("file" to "report.pdf"), AgentActionRisk.DESTRUCTIVE, { 10_000L }, "file")
        val grant = manager.issueAfterOwnerConfirmation(request, "owner-A")
        activeOwner = "owner-B"
        assertFalse(manager.consume(grant, request, "owner-A"))
    }

    @Test fun cannotIssueForReadOnlyOrInactiveOwner() {
        val manager = AgentApprovalGrantManager({ false })
        val read = request("task", "step", "web.search", mapOf("query" to "x"), AgentActionRisk.READ_ONLY, { System.nanoTime() / 1_000_000L })
        val write = request("task", "step", "gmail.send", mapOf("to" to "report.pdf"), AgentActionRisk.EXTERNAL_WRITE, { System.nanoTime() / 1_000_000L }, "to", "to")
        assertThrows(IllegalArgumentException::class.java) { manager.issueAfterOwnerConfirmation(read, "owner") }
        assertThrows(IllegalArgumentException::class.java) { manager.issueAfterOwnerConfirmation(write, "owner") }
    }

    @Test fun argumentHashIsOrderIndependentAndValueSensitive() {
        val a = AgentApprovalGrantManager.hashArguments(mapOf("to" to "a@example.com", "body" to "Hello"))
        val b = AgentApprovalGrantManager.hashArguments(linkedMapOf("body" to "Hello", "to" to "a@example.com"))
        val c = AgentApprovalGrantManager.hashArguments(mapOf("to" to "b@example.com", "body" to "Hello"))
        assertEquals(a, b)
        assertNotEquals(a, c)
    }
}

package com.aetherai.app.agent

import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test

class AgentApprovalInboxControllerTest {
    private fun request(
        task: String = "task",
        now: () -> Long,
        provenance: List<AgentDataProvenance> = emptyList()
    ): AgentApprovalRequest {
        val arguments = mapOf("title" to "Owner note", "body" to "Remember this")
        val spec = AgentToolSpec(
            "nous.notes.create", "Create an encrypted local note.",
            arguments.mapValues { AgentArgumentType.STRING }, arguments.keys,
            AgentActionRisk.LOCAL_WRITE, AgentToolAvailability.AVAILABLE,
            targetArgument = "title",
            approvalPreviewArguments = listOf("title", "body")
        )
        val envelope = AgentActionAuthorizationEnvelopeFactory(now).create(
            task, "step-1", "Create a private note", spec, arguments, provenance, false
        )!!
        return AgentApprovalRequest(
            task, "step-1", spec.name, envelope.argumentsSha256, envelope.risk,
            envelope.envelopeSha256, envelope.intentSha256, envelope.target, envelope.destination,
            envelope.provenance, envelope.estimatedCostMicros, envelope.createdAtMillis,
            envelope.expiresAtMillis, envelope.paidUseAuthorized, envelope.approvalPreview
        )
    }

    @Test fun approvalRequestCarriesExactBoundedNotePreview() {
        val now = System.nanoTime() / 1_000_000L
        val request = request(now = { now })
        assertTrue(request.approvalPreview.contains("title:"))
        assertTrue(request.approvalPreview.contains("Owner note"))
        assertTrue(request.approvalPreview.contains("body:"))
        assertTrue(request.approvalPreview.contains("Remember this"))
        assertTrue(request.approvalPreview.length <= 1_600)
        assertFalse(request.sameAction(request.copy(approvalPreview = "changed preview")))
    }

    @Test fun explicitOwnerApprovalReturnsSingleUseGrant() = runBlocking {
        val now = System.nanoTime() / 1_000_000L
        val activeOwner = { _: String -> true }
        val manager = AgentApprovalGrantManager(activeOwner) { now }
        val inbox = AgentApprovalInboxController(manager, activeOwner, { false }, { now })
        val request = request(now = { now })
        val waiting = async { inbox.requestApproval(request, "owner-A") }
        withTimeout(1_000) { inbox.pendingRequests.first { it.isNotEmpty() } }
        assertTrue(inbox.approve(request, "owner-A"))
        val grant = waiting.await()
        assertNotNull(grant)
        assertTrue(manager.consume(grant, request, "owner-A"))
        assertFalse(manager.consume(grant, request, "owner-A"))
    }

    @Test fun denialReturnsNoGrant() = runBlocking {
        val now = System.nanoTime() / 1_000_000L
        val manager = AgentApprovalGrantManager({ true }) { now }
        val inbox = AgentApprovalInboxController(manager, { true }, { false }, { now })
        val request = request(now = { now })
        val waiting = async { inbox.requestApproval(request, "owner-A") }
        withTimeout(1_000) { inbox.pendingRequests.first { it.isNotEmpty() } }
        assertTrue(inbox.deny(request, "owner-A"))
        assertNull(waiting.await())
        assertEquals(0, inbox.pendingCount())
        assertEquals(0, manager.pendingCount())
    }

    @Test fun missingOwnerOrGuestSessionCannotCreateApproval() = runBlocking {
        val now = System.nanoTime() / 1_000_000L
        val request = request(now = { now })
        val inactive = AgentApprovalInboxController(AgentApprovalGrantManager({ false }) { now }, { false }, { false }, { now })
        val guest = AgentApprovalInboxController(AgentApprovalGrantManager({ true }) { now }, { true }, { true }, { now })
        assertNull(inactive.requestApproval(request, "owner-A"))
        assertNull(guest.requestApproval(request, "owner-A"))
        assertTrue(inactive.pendingRequests.value.isEmpty())
        assertTrue(guest.pendingRequests.value.isEmpty())
    }

    @Test fun changedActionCannotApprovePendingRequest() = runBlocking {
        val now = System.nanoTime() / 1_000_000L
        val manager = AgentApprovalGrantManager({ true }) { now }
        val inbox = AgentApprovalInboxController(manager, { true }, { false }, { now })
        val request = request(now = { now })
        val waiting = async { inbox.requestApproval(request, "owner-A") }
        withTimeout(1_000) { inbox.pendingRequests.first { it.isNotEmpty() } }
        assertFalse(inbox.approve(request.copy(target = "different note"), "owner-A"))
        assertTrue(inbox.deny(request, "owner-A"))
        assertNull(waiting.await())
    }

    @Test fun duplicateAndOverflowRequestsFailClosed() = runBlocking {
        val now = System.nanoTime() / 1_000_000L
        val manager = AgentApprovalGrantManager({ true }) { now }
        val inbox = AgentApprovalInboxController(manager, { true }, { false }, { now }, maxPendingRequests = 1)
        val first = request(now = { now })
        val second = request(task = "task-2", now = { now })
        val waiting = async { inbox.requestApproval(first, "owner-A") }
        withTimeout(1_000) { inbox.pendingRequests.first { it.size == 1 } }
        assertNull(inbox.requestApproval(first, "owner-A"))
        assertNull(inbox.requestApproval(second, "owner-A"))
        assertTrue(inbox.deny(first, "owner-A"))
        assertNull(waiting.await())
    }

    @Test fun timeoutAndTaskCancellationRemovePendingRequests() = runBlocking {
        val now = System.nanoTime() / 1_000_000L
        val manager = AgentApprovalGrantManager({ true }) { now }
        val short = AgentApprovalInboxController(manager, { true }, { false }, { now }, approvalTimeoutMillis = 5)
        assertNull(short.requestApproval(request(now = { now }), "owner-A"))
        assertTrue(short.pendingRequests.value.isEmpty())

        val inbox = AgentApprovalInboxController(manager, { true }, { false }, { now })
        val waiting = async { inbox.requestApproval(request(task = "cancel", now = { now }), "owner-A") }
        withTimeout(1_000) { inbox.pendingRequests.first { it.isNotEmpty() } }
        waiting.cancelAndJoin()
        assertTrue(inbox.pendingRequests.value.isEmpty())
    }



    @Test fun paidActionCannotReceiveGrantWithoutFreshBudgetVerification() = runBlocking {
        val now = System.nanoTime() / 1_000_000L
        val manager = AgentApprovalGrantManager({ true }) { now }
        val inbox = AgentApprovalInboxController(manager, { true }, { false }, { now })
        val paidRequest = request(now = { now }).copy(
            estimatedCostMicros = 1L,
            paidUseAuthorized = true
        )
        val waiting = async { inbox.requestApproval(paidRequest, "owner-A") }
        withTimeout(1_000) { inbox.pendingRequests.first { it.isNotEmpty() } }
        assertFalse(inbox.approve(paidRequest, "owner-A"))
        assertNull(waiting.await())
        assertEquals(0, manager.pendingCount())
    }

    @Test fun ownerAndGuestStateReadFailuresFailClosed() = runBlocking {
        val now = System.nanoTime() / 1_000_000L
        val request = request(now = { now })
        val ownerStateFailure = AgentApprovalInboxController(
            AgentApprovalGrantManager({ true }) { now },
            { throw IllegalStateException("owner state unavailable") },
            { false },
            { now }
        )
        val guestStateFailure = AgentApprovalInboxController(
            AgentApprovalGrantManager({ true }) { now },
            { true },
            { throw IllegalStateException("guest state unavailable") },
            { now }
        )
        assertNull(ownerStateFailure.requestApproval(request, "owner-A"))
        assertNull(guestStateFailure.requestApproval(request, "owner-A"))
        assertTrue(ownerStateFailure.pendingRequests.value.isEmpty())
        assertTrue(guestStateFailure.pendingRequests.value.isEmpty())
    }

    @Test fun ownerLogoutAndGuestActivationCancelPendingRequestsAndGrants() = runBlocking {
        val now = System.nanoTime() / 1_000_000L
        var ownerActive = true
        var guestActive = false
        val manager = AgentApprovalGrantManager({ ownerActive && it == "owner-A" }) { now }
        val inbox = AgentApprovalInboxController(manager, { ownerActive && it == "owner-A" }, { guestActive }, { now })
        val request = request(now = { now })
        val waiting = async { inbox.requestApproval(request, "owner-A") }
        withTimeout(1_000) { inbox.pendingRequests.first { it.isNotEmpty() } }
        ownerActive = false
        inbox.cancelOwnerSession("owner-A")
        assertNull(waiting.await())
        assertTrue(inbox.pendingRequests.value.isEmpty())

        ownerActive = true
        val second = async { inbox.requestApproval(request(task = "guest", now = { now }), "owner-A") }
        withTimeout(1_000) { inbox.pendingRequests.first { it.isNotEmpty() } }
        guestActive = true
        inbox.onGuestSessionActivated()
        assertNull(second.await())
        assertTrue(inbox.pendingRequests.value.isEmpty())
    }

    @Test fun externalProvenanceRequiresTheExactEnvelopeDigestAtGrantBoundary() = runBlocking {
        val now = System.nanoTime() / 1_000_000L
        val manager = AgentApprovalGrantManager({ it == "owner-A" }) { now }
        val inbox = AgentApprovalInboxController(manager, { it == "owner-A" }, { false }, { now })
        val source = AgentDataProvenance(
            "web-source", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC, "f".repeat(64)
        )
        val external = request(now = { now }, provenance = listOf(source))

        val firstWait = async { inbox.requestApproval(external, "owner-A") }
        withTimeout(1_000) { inbox.pendingRequests.first { it.isNotEmpty() } }
        assertFalse(inbox.approve(external, "owner-A", acknowledgedEnvelopeSha256 = "e".repeat(64)))
        assertNull(firstWait.await())
        assertEquals(0, manager.pendingCount())

        val secondWait = async { inbox.requestApproval(external, "owner-A") }
        withTimeout(1_000) { inbox.pendingRequests.first { it.isNotEmpty() } }
        assertTrue(inbox.approve(
            external, "owner-A", acknowledgedEnvelopeSha256 = external.authorizationEnvelopeSha256
        ))
        val grant = secondWait.await()
        assertNotNull(grant)
        assertTrue(manager.consume(grant, external, "owner-A"))
    }

}

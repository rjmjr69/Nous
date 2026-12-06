package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentApprovalReviewPolicyTest {
    private val now = 10_000L

    private fun request(
        risk: AgentActionRisk = AgentActionRisk.EXTERNAL_WRITE,
        cost: Long? = 0L,
        paidAuthorized: Boolean = false,
        target: String = "Example contact",
        destination: String? = "approved@example.test",
        provenance: List<AgentDataProvenance> = emptyList(),
        created: Long = now - 100L,
        expires: Long = now + 60_000L
    ) = AgentApprovalRequest(
        taskId = "task-1", stepId = "step-1", toolName = "nous_test_action",
        argumentsSha256 = "a".repeat(64), risk = risk,
        authorizationEnvelopeSha256 = "b".repeat(64), intentSha256 = "c".repeat(64),
        target = target, destination = destination, provenance = provenance,
        estimatedCostMicros = cost, createdAtMillis = created, expiresAtMillis = expires,
        paidUseAuthorized = paidAuthorized
    )

    @Test fun validOwnerReviewCanApproveFreeExternalAction() {
        val result = AgentApprovalReviewPolicy.evaluate(request(), now, true, false)
        assertTrue(result.canApprove); assertNull(result.blockReason); assertEquals(60_000L, result.remainingMillis)
    }

    @Test fun expiredRequestFailsClosed() {
        val result = AgentApprovalReviewPolicy.evaluate(request(expires = now), now, true, true)
        assertFalse(result.canApprove); assertTrue(result.blockReason!!.contains("expired"))
    }

    @Test fun inactiveOwnerSessionFailsClosed() {
        val result = AgentApprovalReviewPolicy.evaluate(request(), now, false, true)
        assertFalse(result.canApprove); assertTrue(result.blockReason!!.contains("owner session"))
    }

    @Test fun paidActionRequiresExplicitPaidAuthorization() {
        val result = AgentApprovalReviewPolicy.evaluate(request(cost = 1_000L), now, true, true)
        assertFalse(result.canApprove); assertTrue(result.blockReason!!.contains("not explicitly authorized"))
    }


    @Test fun explicitlyAuthorizedPaidActionRequiresKnownCostAndFreshBudget() {
        val unknownCost = AgentApprovalReviewPolicy.evaluate(
            request(cost = null, paidAuthorized = true), now, true, true
        )
        assertFalse(unknownCost.canApprove)
        assertTrue(unknownCost.blockReason!!.contains("cost is unknown"))

        val noBudget = AgentApprovalReviewPolicy.evaluate(
            request(cost = 1_000L, paidAuthorized = true), now, true, false
        )
        assertFalse(noBudget.canApprove)
        assertTrue(noBudget.blockReason!!.contains("budget"))

        val verified = AgentApprovalReviewPolicy.evaluate(
            request(cost = 1_000L, paidAuthorized = true), now, true, true
        )
        assertTrue(verified.canApprove)
    }

    @Test fun paidActionRequiresCurrentBudgetEvidence() {
        val result = AgentApprovalReviewPolicy.evaluate(request(cost = 1_000L, paidAuthorized = true), now, true, false)
        assertFalse(result.canApprove); assertTrue(result.blockReason!!.contains("budget"))
    }

    @Test fun explicitlyAuthorizedPaidActionCanBeReviewedAfterBudgetCheck() {
        val result = AgentApprovalReviewPolicy.evaluate(request(cost = 1_000L, paidAuthorized = true), now, true, true)
        assertTrue(result.canApprove)
    }

    @Test fun financialActionWithUnknownCostFailsClosed() {
        val result = AgentApprovalReviewPolicy.evaluate(request(risk = AgentActionRisk.FINANCIAL, cost = null), now, true, true)
        assertFalse(result.canApprove); assertTrue(result.blockReason!!.contains("cost is unknown"))
    }

    @Test fun missingExternalDestinationFailsClosed() {
        val result = AgentApprovalReviewPolicy.evaluate(request(destination = null), now, true, true)
        assertFalse(result.canApprove); assertTrue(result.blockReason!!.contains("destination"))
    }

    @Test fun unknownProvenanceFailsClosed() {
        val unknown = AgentDataProvenance("unclassified:input", AgentDataOrigin.UNKNOWN, AgentDataSensitivity.UNKNOWN, "d".repeat(64))
        val result = AgentApprovalReviewPolicy.evaluate(request(provenance = listOf(unknown)), now, true, true)
        assertFalse(result.canApprove); assertTrue(result.blockReason!!.contains("unclassified"))
    }

    @Test fun secretProvenanceFailsClosed() {
        val secret = AgentDataProvenance("credential-store", AgentDataOrigin.APP_PRIVATE, AgentDataSensitivity.SECRET, "e".repeat(64))
        val result = AgentApprovalReviewPolicy.evaluate(request(provenance = listOf(secret)), now, true, true)
        assertFalse(result.canApprove)
    }

    @Test fun missingTargetFailsClosed() {
        val result = AgentApprovalReviewPolicy.evaluate(request(target = " "), now, true, true)
        assertFalse(result.canApprove); assertTrue(result.blockReason!!.contains("target"))
    }

    @Test fun negativeCostFailsClosed() {
        val result = AgentApprovalReviewPolicy.evaluate(request(cost = -1L), now, true, true)
        assertFalse(result.canApprove); assertTrue(result.blockReason!!.contains("cost is invalid"))
    }

    @Test fun requestFromFutureFailsClosed() {
        val result = AgentApprovalReviewPolicy.evaluate(request(created = now + 1L), now, true, true)
        assertFalse(result.canApprove); assertTrue(result.blockReason!!.contains("not yet valid"))
    }
}

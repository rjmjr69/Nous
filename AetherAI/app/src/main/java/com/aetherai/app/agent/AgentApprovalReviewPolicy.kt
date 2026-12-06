package com.aetherai.app.agent

/** Fail-closed decision for displaying an owner approval action. This never issues a grant. */
data class AgentApprovalReviewDecision(
    val canApprove: Boolean,
    val blockReason: String?,
    val remainingMillis: Long
)

object AgentApprovalReviewPolicy {
    fun evaluate(
        request: AgentApprovalRequest,
        nowElapsedMillis: Long,
        ownerSessionActive: Boolean,
        paidBudgetVerified: Boolean
    ): AgentApprovalReviewDecision {
        val remaining = (request.expiresAtMillis - nowElapsedMillis).coerceAtLeast(0L)
        fun blocked(reason: String) = AgentApprovalReviewDecision(false, reason, remaining)
        if (nowElapsedMillis < request.createdAtMillis) return blocked("Approval request is not yet valid.")
        if (remaining == 0L) return blocked("This approval request has expired. Create a fresh plan.")
        if (!ownerSessionActive) return blocked("An active owner session is required.")
        if (request.estimatedCostMicros != null && request.estimatedCostMicros < 0L) return blocked("The estimated cost is invalid.")
        if (request.risk == AgentActionRisk.FINANCIAL && request.estimatedCostMicros == null) {
            return blocked("Financial approval is blocked because its estimated cost is unknown.")
        }
        val positiveCost = request.estimatedCostMicros?.let { it > 0L } == true
        if (positiveCost && !request.paidUseAuthorized) return blocked("Paid use was not explicitly authorized for this action.")
        if (request.paidUseAuthorized && request.estimatedCostMicros == null) {
            return blocked("The paid action cost is unknown. A cost estimate is required before approval.")
        }
        val paid = request.paidUseAuthorized || positiveCost
        if (paid && !paidBudgetVerified) return blocked("A current paid-budget check is required before approval.")
        if (request.target.isBlank()) return blocked("The exact action target is missing.")
        if (request.risk in setOf(AgentActionRisk.EXTERNAL_WRITE, AgentActionRisk.FINANCIAL) && request.destination.isNullOrBlank()) {
            return blocked("The exact external destination is missing.")
        }
        if (request.provenance.any {
                it.origin == AgentDataOrigin.UNKNOWN ||
                    it.sensitivity in setOf(AgentDataSensitivity.UNKNOWN, AgentDataSensitivity.SECRET)
            }) return blocked("The action includes unclassified or secret data. Review is blocked.")
        return AgentApprovalReviewDecision(true, null, remaining)
    }
}

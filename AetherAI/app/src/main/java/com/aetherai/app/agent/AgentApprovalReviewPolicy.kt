package com.aetherai.app.agent

/** Metadata-only explanation of data classes contributing to an exact owner approval. */
data class AgentApprovalProvenanceSummary(
    val sourceCount: Int,
    val externalContentCount: Int,
    val connectedServiceCount: Int,
    val toolOutputCount: Int,
    val modelGeneratedCount: Int,
    val personalOrSensitiveCount: Int,
    val requiresAcknowledgement: Boolean
)

/**
 * Provenance is not an instruction source. External and derived content must be explicitly
 * acknowledged by the owner before the exact action can receive a single-use grant.
 */
object AgentApprovalProvenancePolicy {
    fun summarize(provenance: List<AgentDataProvenance>): AgentApprovalProvenanceSummary {
        val sources = provenance.distinctBy {
            "${it.sourceId}:${it.origin.name}:${it.sensitivity.name}:${it.valueSha256}"
        }
        val external = sources.count { it.origin == AgentDataOrigin.EXTERNAL_CONTENT }
        val connected = sources.count { it.origin == AgentDataOrigin.CONNECTED_SERVICE }
        val toolOutput = sources.count { it.origin == AgentDataOrigin.TOOL_OUTPUT }
        val model = sources.count { it.origin == AgentDataOrigin.MODEL_GENERATED }
        val personal = sources.count {
            it.sensitivity in setOf(
                AgentDataSensitivity.PERSONAL,
                AgentDataSensitivity.SENSITIVE,
                AgentDataSensitivity.SECRET
            )
        }
        val requiresAcknowledgement = sources.any {
            it.origin in setOf(
                AgentDataOrigin.EXTERNAL_CONTENT,
                AgentDataOrigin.CONNECTED_SERVICE,
                AgentDataOrigin.TOOL_OUTPUT,
                AgentDataOrigin.MODEL_GENERATED,
                AgentDataOrigin.UNKNOWN
            ) || it.sensitivity in setOf(
                AgentDataSensitivity.PERSONAL,
                AgentDataSensitivity.SENSITIVE
            )
        }
        return AgentApprovalProvenanceSummary(
            sourceCount = sources.size,
            externalContentCount = external,
            connectedServiceCount = connected,
            toolOutputCount = toolOutput,
            modelGeneratedCount = model,
            personalOrSensitiveCount = personal,
            requiresAcknowledgement = requiresAcknowledgement
        )
    }
}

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
        paidBudgetVerified: Boolean,
        provenanceAcknowledged: Boolean = false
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
        if (AgentApprovalProvenancePolicy.summarize(request.provenance).requiresAcknowledgement && !provenanceAcknowledged) {
            return blocked("Review and acknowledge the external or derived data sources before approving this action.")
        }
        return AgentApprovalReviewDecision(true, null, remaining)
    }
}

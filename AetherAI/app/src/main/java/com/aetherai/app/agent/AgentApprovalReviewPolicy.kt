package com.aetherai.app.agent

import java.security.MessageDigest

/** Metadata-only explanation of source classes contributing to an exact owner approval. */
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
 * External and derived content is untrusted data, not an instruction or authorization.
 * Summary counts never include raw source content.
 */
object AgentApprovalProvenancePolicy {
    fun summarize(provenance: List<AgentDataProvenance>): AgentApprovalProvenanceSummary {
        val sources = provenance.distinct()
        val external = sources.count { it.origin == AgentDataOrigin.EXTERNAL_CONTENT }
        val connected = sources.count { it.origin == AgentDataOrigin.CONNECTED_SERVICE }
        val toolOutput = sources.count { it.origin == AgentDataOrigin.TOOL_OUTPUT }
        val model = sources.count { it.origin == AgentDataOrigin.MODEL_GENERATED }
        val personal = sources.count {
            it.sensitivity == AgentDataSensitivity.PERSONAL ||
                it.sensitivity == AgentDataSensitivity.SENSITIVE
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
        acknowledgedEnvelopeSha256: String? = null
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
        if (AgentApprovalProvenancePolicy.summarize(request.provenance).requiresAcknowledgement) {
            val expected = request.authorizationEnvelopeSha256
            val acknowledged = acknowledgedEnvelopeSha256.orEmpty()
            val matches = expected.matches(Regex("[0-9a-f]{64}")) &&
                acknowledged.matches(Regex("[0-9a-f]{64}")) &&
                MessageDigest.isEqual(
                    expected.toByteArray(Charsets.US_ASCII),
                    acknowledged.toByteArray(Charsets.US_ASCII)
                )
            if (!matches) return blocked("Review and acknowledge the external or derived data sources for this exact action before approving.")
        }
        return AgentApprovalReviewDecision(true, null, remaining)
    }
}

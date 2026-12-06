package com.aetherai.app.agent

import java.math.BigDecimal
import java.security.MessageDigest
import java.util.UUID

/** Exact action proposal shown to the owner before a consequential tool call. */
data class AgentApprovalRequest internal constructor(
    val taskId: String,
    val stepId: String,
    val toolName: String,
    val argumentsSha256: String,
    val risk: AgentActionRisk,
    val authorizationEnvelopeSha256: String,
    val intentSha256: String,
    val target: String,
    val destination: String?,
    val provenance: List<AgentDataProvenance>,
    val estimatedCostMicros: Long?,
    val createdAtMillis: Long,
    val expiresAtMillis: Long,
    val paidUseAuthorized: Boolean = false,
    val approvalPreview: String = ""
) {
    internal fun sameAction(other: AgentApprovalRequest): Boolean =
        taskId == other.taskId && stepId == other.stepId && toolName == other.toolName &&
            argumentsSha256 == other.argumentsSha256 && risk == other.risk &&
            authorizationEnvelopeSha256 == other.authorizationEnvelopeSha256 && intentSha256 == other.intentSha256 &&
            target == other.target && destination == other.destination && provenance == other.provenance &&
            estimatedCostMicros == other.estimatedCostMicros && paidUseAuthorized == other.paidUseAuthorized &&
            approvalPreview == other.approvalPreview
}

/** Opaque, process-local, single-use authorization. It is never serialized or supplied by a model. */
class AgentApprovalGrant internal constructor(
    internal val nonce: String,
    internal val request: AgentApprovalRequest,
    internal val ownerSessionId: String,
    val expiresAtMillis: Long
)

/**
 * Issues grants only after the app's owner-confirmation UI calls issueAfterOwnerConfirmation.
 * A grant is bound to the exact task, step, tool, argument hash, risk and owner session.
 */
class AgentApprovalGrantManager(
    private val isOwnerSessionActive: (String) -> Boolean,
    private val clock: () -> Long = { System.nanoTime() / 1_000_000L }
) {
    companion object {
        const val DEFAULT_TTL_MILLIS = 120_000L
        const val MAX_PENDING_GRANTS = 32

        fun hashArguments(arguments: Map<String, Any?>): String {
            val canonical = arguments.toSortedMap().entries.joinToString(separator = "") { (key, value) ->
                val (type, encoded) = when (value) {
                    null -> "null" to ""
                    is String -> "string" to value
                    is Boolean -> "boolean" to value.toString()
                    is Number -> "number" to BigDecimal(value.toString()).stripTrailingZeros().toPlainString()
                    else -> throw IllegalArgumentException("Approval arguments must use declared primitive types.")
                }
                "${key.length}:$key|$type|${encoded.length}:$encoded;"
            }
            val digest = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }

    private val pending = linkedMapOf<String, AgentApprovalGrant>()

    @Synchronized
    fun issueAfterOwnerConfirmation(
        request: AgentApprovalRequest,
        ownerSessionId: String,
        ttlMillis: Long = DEFAULT_TTL_MILLIS
    ): AgentApprovalGrant {
        require(request.taskId.isNotBlank() && request.stepId.isNotBlank()) { "Task and step IDs are required." }
        require(request.toolName.isNotBlank() && request.toolName.length <= 64) { "A valid tool name is required." }
        require(request.argumentsSha256.matches(Regex("[0-9a-f]{64}"))) { "A valid SHA-256 argument hash is required." }
        require(request.taskId.length <= 128 && request.stepId.length <= 128) { "Task and step identifiers are too long." }
        require(request.authorizationEnvelopeSha256.matches(Regex("[0-9a-f]{64}"))) { "A valid authorization envelope is required." }
        require(request.intentSha256.matches(Regex("[0-9a-f]{64}"))) { "A valid user-intent hash is required." }
        require(ttlMillis in 1_000L..DEFAULT_TTL_MILLIS) { "Approval lifetime must be between 1 second and 2 minutes." }
        val validationNow = clock()
        require(request.createdAtMillis <= validationNow && request.expiresAtMillis > validationNow) {
            "The authorization envelope is expired or from the future."
        }
        require(request.target.isNotBlank() && request.target.length <= 512) { "The exact action target must be shown to the owner." }
        require(request.provenance.size <= 32) { "Too many provenance records are attached to one action." }
        if (request.risk == AgentActionRisk.EXTERNAL_WRITE || request.risk == AgentActionRisk.FINANCIAL) {
            require(!request.destination.isNullOrBlank() && request.destination.length <= 512) { "The exact external destination must be shown to the owner." }
        }
        if (request.risk == AgentActionRisk.FINANCIAL) require(request.estimatedCostMicros != null && request.estimatedCostMicros >= 0L) {
            "Financial approval must include a valid estimated cost."
        }
        require(request.risk in setOf(AgentActionRisk.LOCAL_WRITE, AgentActionRisk.EXTERNAL_WRITE, AgentActionRisk.DESTRUCTIVE, AgentActionRisk.FINANCIAL)) {
            "Approval grants are only issued for consequential actions."
        }
        require(ownerSessionId.isNotBlank() && isOwnerSessionActive(ownerSessionId)) {
            "An authenticated owner session is required to approve this action."
        }
        pruneExpired()
        val grantNow = clock()
        val remainingEnvelopeMillis = request.expiresAtMillis - grantNow
        require(remainingEnvelopeMillis >= 1_000L) {
            "The authorization envelope expires too soon to issue a usable approval grant."
        }
        val grantTtlMillis = minOf(ttlMillis, remainingEnvelopeMillis)
        while (pending.size >= MAX_PENDING_GRANTS) pending.remove(pending.keys.first())
        val grant = AgentApprovalGrant(
            UUID.randomUUID().toString(), request, ownerSessionId, grantNow + grantTtlMillis
        )
        pending[grant.nonce] = grant
        return grant
    }

    @Synchronized
    fun consume(
        grant: AgentApprovalGrant?,
        request: AgentApprovalRequest,
        ownerSessionId: String?
    ): Boolean {
        if (grant == null || ownerSessionId.isNullOrBlank()) return false
        val stored = pending.remove(grant.nonce) ?: return false
        if (clock() >= stored.expiresAtMillis) return false
        if (stored !== grant || !stored.request.sameAction(request) || stored.ownerSessionId != ownerSessionId) return false
        return isOwnerSessionActive(ownerSessionId)
    }

    @Synchronized
    fun revokeGrant(grant: AgentApprovalGrant?) {
        if (grant == null) return
        pending.remove(grant.nonce)?.let { stored ->
            if (stored !== grant) pending[stored.nonce] = stored
        }
    }

    @Synchronized
    fun revokeForOwnerSession(ownerSessionId: String) {
        pending.entries.removeAll { it.value.ownerSessionId == ownerSessionId }
    }

    @Synchronized
    fun revokeAll() { pending.clear() }

    @Synchronized
    fun pendingCount(): Int { pruneExpired(); return pending.size }

    private fun pruneExpired() {
        val now = clock()
        pending.entries.removeAll { now >= it.value.expiresAtMillis || !isOwnerSessionActive(it.value.ownerSessionId) }
    }
}

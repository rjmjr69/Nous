package com.aetherai.app.agent

/**
 * Durable, metadata-only contract for consequential agent actions.
 *
 * This file defines the domain contract and policy. The encrypted DataStore journal and
 * AgentToolRegistry dispatch boundary enforce durable dispatch state. This prevents local
 * duplicate dispatch for a task step, but remote APIs without server-side idempotency can still
 * have ambiguous outcomes. Do not replace the transactional journal with SharedPreferences.
 */
enum class AgentActionDispatchState {
    PREPARED,
    DISPATCH_STARTED,
    CONFIRMED_SUCCEEDED,
    CONFIRMED_NOT_APPLIED,
    OUTCOME_UNKNOWN
}

enum class AgentActionIdempotencyDecision {
    RESERVE_NEW_ACTION,
    DISPATCH_ONCE,
    BLOCK_DUPLICATE_IN_FLIGHT,
    DO_NOT_DISPATCH_ALREADY_SUCCEEDED,
    REQUIRE_OWNER_REVIEW,
    REJECT_KEY_REUSE,
    RETRY_REQUIRES_NEW_KEY
}

/**
 * Contains no raw arguments, tool output, credentials, approval grants, or owner-session IDs.
 * The fingerprint must be derived from the complete host-created authorization envelope.
 */
data class AgentActionIdempotencyRecord(
    val idempotencyKey: String,
    val requestFingerprintSha256: String,
    val taskId: String,
    val stepId: String,
    val toolName: String,
    val state: AgentActionDispatchState,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    init {
        require(idempotencyKey.matches(Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"))) { "Idempotency keys must be UUIDs." }
        require(requestFingerprintSha256.matches(Regex("[0-9a-f]{64}"))) { "Request fingerprints must be SHA-256 hex." }
        require(taskId.isNotBlank() && taskId.length <= 128)
        require(stepId.isNotBlank() && stepId.length <= 128)
        require(toolName.matches(Regex("[a-z][a-z0-9_.-]{1,63}")))
        require(createdAtMillis > 0L && updatedAtMillis >= createdAtMillis)
    }
}

object AgentActionIdempotencyPolicy {
    /**
     * Bind the idempotency fingerprint to the complete app-owned authorization envelope.
     * The caller supplies the existing SHA-256 digests; no arguments are serialized or stored.
     */
    fun fingerprint(argumentsSha256: String, envelopeSha256: String): String {
        require(argumentsSha256.matches(Regex("[0-9a-f]{64}")))
        require(envelopeSha256.matches(Regex("[0-9a-f]{64}")))
        val input = "nous-agent-action-v1:$argumentsSha256:$envelopeSha256"
        return java.security.MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    fun evaluate(
        existing: AgentActionIdempotencyRecord?,
        requestedKey: String,
        requestedFingerprintSha256: String
    ): AgentActionIdempotencyDecision {
        require(requestedKey.matches(Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"))) { "Idempotency keys must be UUIDs." }
        require(requestedFingerprintSha256.matches(Regex("[0-9a-f]{64}"))) { "Request fingerprints must be SHA-256 hex." }
        if (existing == null) return AgentActionIdempotencyDecision.RESERVE_NEW_ACTION
        if (existing.requestFingerprintSha256 != requestedFingerprintSha256) {
            return AgentActionIdempotencyDecision.REJECT_KEY_REUSE
        }
        if (existing.idempotencyKey != requestedKey) {
            return when (existing.state) {
                AgentActionDispatchState.PREPARED,
                AgentActionDispatchState.DISPATCH_STARTED -> AgentActionIdempotencyDecision.BLOCK_DUPLICATE_IN_FLIGHT
                AgentActionDispatchState.CONFIRMED_SUCCEEDED -> AgentActionIdempotencyDecision.DO_NOT_DISPATCH_ALREADY_SUCCEEDED
                AgentActionDispatchState.CONFIRMED_NOT_APPLIED -> AgentActionIdempotencyDecision.RESERVE_NEW_ACTION
                AgentActionDispatchState.OUTCOME_UNKNOWN -> AgentActionIdempotencyDecision.REQUIRE_OWNER_REVIEW
            }
        }
        return when (existing.state) {
            AgentActionDispatchState.PREPARED -> AgentActionIdempotencyDecision.DISPATCH_ONCE
            AgentActionDispatchState.DISPATCH_STARTED -> AgentActionIdempotencyDecision.BLOCK_DUPLICATE_IN_FLIGHT
            AgentActionDispatchState.CONFIRMED_SUCCEEDED -> AgentActionIdempotencyDecision.DO_NOT_DISPATCH_ALREADY_SUCCEEDED
            AgentActionDispatchState.CONFIRMED_NOT_APPLIED -> AgentActionIdempotencyDecision.RETRY_REQUIRES_NEW_KEY
            AgentActionDispatchState.OUTCOME_UNKNOWN -> AgentActionIdempotencyDecision.REQUIRE_OWNER_REVIEW
        }
    }

    fun canTransition(from: AgentActionDispatchState, to: AgentActionDispatchState): Boolean = when (from) {
        AgentActionDispatchState.PREPARED -> to in setOf(
            AgentActionDispatchState.DISPATCH_STARTED,
            AgentActionDispatchState.CONFIRMED_NOT_APPLIED
        )
        AgentActionDispatchState.DISPATCH_STARTED -> to in setOf(
            AgentActionDispatchState.CONFIRMED_SUCCEEDED,
            AgentActionDispatchState.CONFIRMED_NOT_APPLIED,
            AgentActionDispatchState.OUTCOME_UNKNOWN
        )
        AgentActionDispatchState.CONFIRMED_SUCCEEDED,
        AgentActionDispatchState.CONFIRMED_NOT_APPLIED,
        AgentActionDispatchState.OUTCOME_UNKNOWN -> false
    }
}

/** Safe, metadata-only projection for the unlocked owner's action-outcome review queue. */
data class AgentActionOutcomeReviewItem(
    val taskId: String,
    val stepId: String,
    val toolName: String,
    val state: AgentActionDispatchState,
    val updatedAtMillis: Long
) {
    init {
        require(taskId.isNotBlank() && taskId.length <= 128)
        require(stepId.isNotBlank() && stepId.length <= 128)
        require(toolName.matches(Regex("[a-z][a-z0-9_.-]{1,63}")))
        require(state in setOf(AgentActionDispatchState.DISPATCH_STARTED, AgentActionDispatchState.OUTCOME_UNKNOWN))
        require(updatedAtMillis > 0L)
    }
}

/**
 * Persistence contract for the encrypted DataStore journal and test implementations.
 *
 * Implementations must provide atomic compare-and-set semantics and durable completion
 * before returning. The registry persists DISPATCH_STARTED before invoking a side-effecting
 * handler. If the process dies after that point, recovery treats the outcome as unknown
 * unless an authoritative remote lookup or server-side idempotency contract resolves it.
 */
interface AgentActionIdempotencyJournal {
    suspend fun reserve(record: AgentActionIdempotencyRecord): Boolean
    suspend fun transition(
        idempotencyKey: String,
        expectedState: AgentActionDispatchState,
        nextState: AgentActionDispatchState,
        updatedAtMillis: Long
    ): Boolean
    suspend fun find(idempotencyKey: String): AgentActionIdempotencyRecord?
    suspend fun findLatestForStep(taskId: String, stepId: String): AgentActionIdempotencyRecord?
    suspend fun listUnresolvedForOwnerReview(): List<AgentActionOutcomeReviewItem>
}

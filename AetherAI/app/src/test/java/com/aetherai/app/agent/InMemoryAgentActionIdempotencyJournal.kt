package com.aetherai.app.agent

/** Test-only atomic journal; production runtime always injects the encrypted DataStore journal. */
class InMemoryAgentActionIdempotencyJournal : AgentActionIdempotencyJournal {
    private val lock = Any()
    private val records = mutableListOf<AgentActionIdempotencyRecord>()

    override suspend fun reserve(record: AgentActionIdempotencyRecord): Boolean = synchronized(lock) {
        if (records.any { it.idempotencyKey == record.idempotencyKey }) return@synchronized false
        val latest = records.lastOrNull { it.taskId == record.taskId && it.stepId == record.stepId }
        if (latest != null && (
            latest.state != AgentActionDispatchState.CONFIRMED_NOT_APPLIED ||
                latest.requestFingerprintSha256 != record.requestFingerprintSha256 ||
                latest.toolName != record.toolName
            )
        ) return@synchronized false
        records += record
        true
    }

    override suspend fun transition(
        idempotencyKey: String,
        expectedState: AgentActionDispatchState,
        nextState: AgentActionDispatchState,
        updatedAtMillis: Long
    ): Boolean = synchronized(lock) {
        if (!AgentActionIdempotencyPolicy.canTransition(expectedState, nextState)) return@synchronized false
        val index = records.indexOfFirst { it.idempotencyKey == idempotencyKey }
        if (index < 0) return@synchronized false
        val current = records[index]
        if (current.state != expectedState || updatedAtMillis < current.updatedAtMillis) return@synchronized false
        records[index] = current.copy(state = nextState, updatedAtMillis = updatedAtMillis)
        true
    }

    override suspend fun find(idempotencyKey: String): AgentActionIdempotencyRecord? = synchronized(lock) {
        records.firstOrNull { it.idempotencyKey == idempotencyKey }
    }

    override suspend fun findLatestForStep(taskId: String, stepId: String): AgentActionIdempotencyRecord? = synchronized(lock) {
        records.lastOrNull { it.taskId == taskId && it.stepId == stepId }
    }

    override suspend fun listUnresolvedForOwnerReview(): List<AgentActionOutcomeReviewItem> = synchronized(lock) {
        records.filter { it.state in setOf(AgentActionDispatchState.DISPATCH_STARTED, AgentActionDispatchState.OUTCOME_UNKNOWN) }
            .sortedByDescending { it.updatedAtMillis }
            .map { AgentActionOutcomeReviewItem(it.taskId, it.stepId, it.toolName, it.state, it.updatedAtMillis) }
    }
}

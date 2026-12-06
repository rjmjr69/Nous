package com.aetherai.app.agent

import java.util.UUID

/** App-owned task lifecycle. Model output cannot directly mark a task complete. */
enum class AgentTaskStatus {
    DRAFT, PLANNING, VALIDATING, AWAITING_APPROVAL, READY, RUNNING, VERIFYING,
    COMPLETED, PARTIALLY_COMPLETED, FAILED, CANCELLED, BLOCKED, NEEDS_USER_INPUT
}

data class AgentTaskEvent(
    val eventId: String,
    val taskId: String,
    val from: AgentTaskStatus,
    val to: AgentTaskStatus,
    val timestampMillis: Long,
    val detail: String
)

class AgentTaskStateMachine(
    val taskId: String = UUID.randomUUID().toString(),
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    companion object {
        private val transitions = mapOf(
            AgentTaskStatus.DRAFT to setOf(AgentTaskStatus.PLANNING, AgentTaskStatus.CANCELLED),
            AgentTaskStatus.PLANNING to setOf(AgentTaskStatus.VALIDATING, AgentTaskStatus.NEEDS_USER_INPUT, AgentTaskStatus.BLOCKED, AgentTaskStatus.FAILED, AgentTaskStatus.CANCELLED),
            AgentTaskStatus.VALIDATING to setOf(AgentTaskStatus.AWAITING_APPROVAL, AgentTaskStatus.READY, AgentTaskStatus.BLOCKED, AgentTaskStatus.FAILED, AgentTaskStatus.CANCELLED),
            AgentTaskStatus.AWAITING_APPROVAL to setOf(AgentTaskStatus.READY, AgentTaskStatus.RUNNING, AgentTaskStatus.BLOCKED, AgentTaskStatus.PARTIALLY_COMPLETED, AgentTaskStatus.CANCELLED, AgentTaskStatus.NEEDS_USER_INPUT),
            AgentTaskStatus.READY to setOf(AgentTaskStatus.RUNNING, AgentTaskStatus.AWAITING_APPROVAL, AgentTaskStatus.CANCELLED, AgentTaskStatus.BLOCKED),
            AgentTaskStatus.RUNNING to setOf(AgentTaskStatus.VERIFYING, AgentTaskStatus.AWAITING_APPROVAL, AgentTaskStatus.PARTIALLY_COMPLETED, AgentTaskStatus.FAILED, AgentTaskStatus.CANCELLED, AgentTaskStatus.BLOCKED, AgentTaskStatus.NEEDS_USER_INPUT),
            AgentTaskStatus.VERIFYING to setOf(AgentTaskStatus.COMPLETED, AgentTaskStatus.PARTIALLY_COMPLETED, AgentTaskStatus.FAILED, AgentTaskStatus.CANCELLED, AgentTaskStatus.NEEDS_USER_INPUT),
            AgentTaskStatus.NEEDS_USER_INPUT to setOf(AgentTaskStatus.PLANNING, AgentTaskStatus.VALIDATING, AgentTaskStatus.READY, AgentTaskStatus.CANCELLED)
        )
    }

    private var current = AgentTaskStatus.DRAFT
    private val history = mutableListOf<AgentTaskEvent>()

    @Synchronized fun status(): AgentTaskStatus = current
    @Synchronized fun events(): List<AgentTaskEvent> = history.toList()

    @Synchronized
    fun transition(next: AgentTaskStatus, detail: String = ""): AgentTaskEvent {
        require(next in transitions[current].orEmpty()) { "Invalid task transition: $current -> $next." }
        val event = AgentTaskEvent(UUID.randomUUID().toString(), taskId, current, next, clock(), detail.take(500))
        current = next
        history += event
        return event
    }
}

package com.aetherai.app.agent

/** A truthful, presentation-only projection of app-owned durable job state. */
data class AgentActivityPresentation(
    val title: String,
    val explanation: String,
    val requiresOwner: Boolean,
    val terminal: Boolean
)

object AgentActivityPresentationFactory {
    fun from(status: AgentJobStatus, recordedSummary: String): AgentActivityPresentation {
        val explanation = recordedSummary.trim().take(500).ifBlank {
            "No additional activity detail was recorded."
        }
        return when (status) {
            AgentJobStatus.QUEUED -> AgentActivityPresentation("Queued", explanation, false, false)
            AgentJobStatus.SCHEDULED -> AgentActivityPresentation("Scheduled", explanation, false, false)
            AgentJobStatus.WAITING_FOR_OWNER -> AgentActivityPresentation("Waiting for you", explanation, true, false)
            AgentJobStatus.READY_FOR_OWNER -> AgentActivityPresentation("Ready for your review", explanation, true, false)
            AgentJobStatus.RUNNING -> AgentActivityPresentation("Working", explanation, false, false)
            AgentJobStatus.PAUSED -> AgentActivityPresentation("Paused", explanation, true, false)
            AgentJobStatus.NEEDS_REVIEW -> AgentActivityPresentation("Review required", explanation, true, false)
            AgentJobStatus.COMPLETED -> AgentActivityPresentation("Completed", explanation, false, true)
            AgentJobStatus.PARTIALLY_COMPLETED -> AgentActivityPresentation("Partially completed", explanation, true, true)
            AgentJobStatus.FAILED -> AgentActivityPresentation("Could not complete", explanation, true, true)
            AgentJobStatus.CANCELLED -> AgentActivityPresentation("Cancelled", explanation, false, true)
        }
    }
}

package com.aetherai.app.data

/** Provider-health outcome for an observed provider stream. */
enum class ProviderExecutionOutcome { COMPLETED, INCOMPLETE }

data class ProviderExecutionHealthEvent(
    val providerId: String,
    val outcome: ProviderExecutionOutcome
)

object ProviderExecutionOutcomePolicy {
    /** Unknown provider attribution must not be charged to the user-selected/default provider. */
    fun classify(providerId: String, lastEventIsDone: Boolean): ProviderExecutionHealthEvent? {
        val observedProvider = providerId.trim()
        if (observedProvider.isBlank()) return null
        val outcome = if (lastEventIsDone) ProviderExecutionOutcome.COMPLETED else ProviderExecutionOutcome.INCOMPLETE
        return ProviderExecutionHealthEvent(observedProvider, outcome)
    }
}

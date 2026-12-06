package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProviderExecutionOutcomePolicyTest {
    @Test fun terminalProviderEventCountsAsCompleted() {
        assertEquals(
            ProviderExecutionHealthEvent("openrouter", ProviderExecutionOutcome.COMPLETED),
            ProviderExecutionOutcomePolicy.classify("openrouter", true)
        )
    }

    @Test fun partialStreamWithKnownProviderCountsAsIncomplete() {
        assertEquals(
            ProviderExecutionHealthEvent("openrouter", ProviderExecutionOutcome.INCOMPLETE),
            ProviderExecutionOutcomePolicy.classify("openrouter", false)
        )
    }

    @Test fun unknownProviderAttributionDoesNotChangeHealthCounters() {
        assertNull(ProviderExecutionOutcomePolicy.classify("", false))
        assertNull(ProviderExecutionOutcomePolicy.classify("   ", true))
    }
}

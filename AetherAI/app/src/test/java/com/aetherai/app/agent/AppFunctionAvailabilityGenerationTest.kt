package com.aetherai.app.agent

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppFunctionAvailabilityGenerationTest {
    @Test fun newerDisableInvalidatesEarlierEnableCompletion() {
        val requests = AppFunctionAvailabilityGeneration()
        val enable = requests.begin()
        val disable = requests.begin()

        assertFalse(requests.isCurrent(enable))
        assertTrue(requests.isCurrent(disable))
    }

    @Test fun latestEnableSupersedesEarlierDisableCompletion() {
        val requests = AppFunctionAvailabilityGeneration()
        val disable = requests.begin()
        val enable = requests.begin()

        assertFalse(requests.isCurrent(disable))
        assertTrue(requests.isCurrent(enable))
    }
}

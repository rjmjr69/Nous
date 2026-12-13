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

    @Test fun inFlightRequestCannotResumeAfterDisableThenReenable() {
        val requests = AppFunctionAvailabilityGeneration()
        val requestEpoch = requests.snapshot()

        requests.begin() // owner disables external assistant access
        requests.begin() // owner explicitly enables it again

        assertFalse(requests.isCurrent(requestEpoch))
        assertTrue(requests.isCurrent(requests.snapshot()))
    }

    @Test fun latestEnableSupersedesEarlierDisableCompletion() {
        val requests = AppFunctionAvailabilityGeneration()
        val disable = requests.begin()
        val enable = requests.begin()

        assertFalse(requests.isCurrent(disable))
        assertTrue(requests.isCurrent(enable))
    }
    @Test fun enableCommitClearsDenyOnlyForTheCurrentGeneration() {
        val requests = AppFunctionAvailabilityGeneration()
        val enable = requests.begin()
        assertTrue(requests.isDenied())
        assertTrue(requests.enableIfCurrent(enable) { true })
        assertFalse(requests.isDenied())

        val disable = requests.begin()
        assertTrue(requests.isDenied())
        assertFalse(requests.enableIfCurrent(enable) { true })
        assertTrue(requests.isCurrent(disable))
        assertTrue(requests.isDenied())
    }

    @Test fun concurrentDisableCannotBeOverwrittenByAnOlderEnableCommit() {
        val requests = AppFunctionAvailabilityGeneration()
        val enable = requests.begin()
        val enteredCommit = java.util.concurrent.CountDownLatch(1)
        val releaseCommit = java.util.concurrent.CountDownLatch(1)
        val enableThread = kotlin.concurrent.thread {
            requests.enableIfCurrent(enable) {
                enteredCommit.countDown()
                releaseCommit.await(5, java.util.concurrent.TimeUnit.SECONDS)
            }
        }
        assertTrue(enteredCommit.await(5, java.util.concurrent.TimeUnit.SECONDS))
        val disableThread = kotlin.concurrent.thread { requests.begin() }
        releaseCommit.countDown()
        enableThread.join(5_000)
        disableThread.join(5_000)

        assertFalse(enableThread.isAlive)
        assertFalse(disableThread.isAlive)
        assertFalse(requests.isCurrent(enable))
        assertTrue(requests.isDenied())
    }

}

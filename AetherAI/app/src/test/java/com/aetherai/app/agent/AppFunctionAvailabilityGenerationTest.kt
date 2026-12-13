package com.aetherai.app.agent

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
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
    @Test fun initialRevocationPersistenceIsSerializedWithEnableCommit() {
        val requests = AppFunctionAvailabilityGeneration()
        val generation = requests.begin()
        val enteredCommit = java.util.concurrent.CountDownLatch(1)
        val releaseCommit = java.util.concurrent.CountDownLatch(1)
        val fallbackStarted = java.util.concurrent.CountDownLatch(1)
        val fallbackWrites = java.util.concurrent.atomic.AtomicBoolean(false)
        val enableThread = kotlin.concurrent.thread {
            requests.enableIfCurrent(generation) {
                enteredCommit.countDown()
                releaseCommit.await(5, java.util.concurrent.TimeUnit.SECONDS)
                true
            }
        }
        var fallbackThread: Thread? = null
        try {
            assertTrue(enteredCommit.await(5, java.util.concurrent.TimeUnit.SECONDS))
            fallbackThread = kotlin.concurrent.thread {
                fallbackStarted.countDown()
                requests.beginWithPersistence { fallbackWrites.set(true) }
            }
            assertTrue(fallbackStarted.await(5, java.util.concurrent.TimeUnit.SECONDS))
            val deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5)
            while (fallbackThread.state != Thread.State.BLOCKED &&
                fallbackThread.isAlive && System.nanoTime() < deadline
            ) Thread.yield()
            assertTrue("Initial fallback writes must wait behind the in-flight enable commit.",
                fallbackThread.state == Thread.State.BLOCKED)
        } finally {
            releaseCommit.countDown()
            enableThread.join(5_000)
            fallbackThread?.join(5_000)
        }
        assertFalse(enableThread.isAlive)
        assertFalse(fallbackThread?.isAlive ?: false)
        assertTrue(fallbackWrites.get())
        assertTrue(requests.isDenied())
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

    @Test fun availabilityReadersDoNotWaitForDurableEnableCommit() {
        val requests = AppFunctionAvailabilityGeneration()
        val generation = requests.begin()
        val enteredCommit = java.util.concurrent.CountDownLatch(1)
        val releaseCommit = java.util.concurrent.CountDownLatch(1)
        val readCompleted = java.util.concurrent.CountDownLatch(1)
        var observedSnapshot = -1L
        var observedDenied = false
        val enableThread = kotlin.concurrent.thread {
            requests.enableIfCurrent(generation) {
                enteredCommit.countDown()
                releaseCommit.await(5, java.util.concurrent.TimeUnit.SECONDS)
                true
            }
        }
        var readerThread: Thread? = null
        try {
            assertTrue(enteredCommit.await(5, java.util.concurrent.TimeUnit.SECONDS))
            readerThread = kotlin.concurrent.thread {
                observedSnapshot = requests.snapshot()
                observedDenied = requests.isDenied()
                readCompleted.countDown()
            }
            assertTrue(readCompleted.await(1, java.util.concurrent.TimeUnit.SECONDS))
        } finally {
            releaseCommit.countDown()
            enableThread.join(5_000)
            readerThread?.join(5_000)
        }
        assertFalse(enableThread.isAlive)
        assertFalse(readerThread?.isAlive ?: false)
        assertEquals(generation, observedSnapshot)
        assertTrue(observedDenied)
    }
    @Test fun concurrentDisableCannotBeOverwrittenByAnOlderEnableCommit() {
        val requests = AppFunctionAvailabilityGeneration()
        val enable = requests.begin()
        val enteredCommit = java.util.concurrent.CountDownLatch(1)
        val releaseCommit = java.util.concurrent.CountDownLatch(1)
        val disableStarted = java.util.concurrent.CountDownLatch(1)
        val enableThread = kotlin.concurrent.thread {
            requests.enableIfCurrent(enable) {
                enteredCommit.countDown()
                releaseCommit.await(5, java.util.concurrent.TimeUnit.SECONDS)
                true
            }
        }
        var disableThread: Thread? = null
        try {
            assertTrue(enteredCommit.await(5, java.util.concurrent.TimeUnit.SECONDS))
            disableThread = kotlin.concurrent.thread {
                disableStarted.countDown()
                requests.begin()
            }
            assertTrue(disableStarted.await(5, java.util.concurrent.TimeUnit.SECONDS))
            val deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5)
            while (disableThread.state != Thread.State.BLOCKED &&
                disableThread.isAlive && System.nanoTime() < deadline
            ) {
                Thread.yield()
            }
            assertTrue(
                "Disable must be contending for the generation monitor before enable is released.",
                disableThread.state == Thread.State.BLOCKED
            )
        } finally {
            // Never strand the enable worker if a bounded assertion fails.
            releaseCommit.countDown()
            enableThread.join(5_000)
            disableThread?.join(5_000)
        }

        assertFalse(enableThread.isAlive)
        assertFalse(disableThread?.isAlive ?: false)
        assertFalse(requests.isCurrent(enable))
        assertTrue(requests.isDenied())
    }

}

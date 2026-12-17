package com.aetherai.app.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class LocalEngineSessionGateTest {
    @Test
    fun closeWaitsForActiveInferenceAndRejectsNewSessions() = runBlocking {
        val gate = LocalEngineSessionGate()
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val closeAttempted = CompletableDeferred<Unit>()
        var closeCount = 0

        val inference = async {
            gate.withOpenSession {
                entered.complete(Unit)
                release.await()
                "completed"
            }
        }
        entered.await()

        val close = async {
            closeAttempted.complete(Unit)
            gate.close { closeCount++ }
        }
        closeAttempted.await()
        yield()
        assertFalse("close must wait while an inference owns the session", close.isCompleted)
        assertEquals(0, closeCount)

        release.complete(Unit)
        assertEquals("completed", inference.await())
        close.await()
        assertEquals(1, closeCount)

        try {
            gate.withOpenSession { Unit }
            fail("A closed model session must reject new operations.")
        } catch (_: IllegalStateException) {
            // Expected: the engine was closed before its model file can be deleted.
        }
    }

    @Test
    fun cancelledInferenceReleasesGateAndCloseIsIdempotent() = runBlocking {
        val gate = LocalEngineSessionGate()
        val inference = async {
            gate.withOpenSession {
                throw CancellationException("owner cancelled inference")
            }
        }
        try {
            inference.await()
            fail("Expected cancellation.")
        } catch (cancelled: CancellationException) {
            assertEquals("owner cancelled inference", cancelled.message)
        }

        var closeCount = 0
        gate.close { closeCount++ }
        gate.close { closeCount++ }
        assertEquals(1, closeCount)
        assertTrue(true)
    }
}

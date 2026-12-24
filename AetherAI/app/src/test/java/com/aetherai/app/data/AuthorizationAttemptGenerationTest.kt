package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthorizationAttemptGenerationTest {
    @Test
    fun startingNewAttemptInvalidatesPreviousAttempt() {
        val generations = AuthorizationAttemptGeneration()

        val attemptA = generations.begin()
        val attemptB = generations.begin()

        assertFalse(generations.isCurrent(attemptA))
        assertTrue(generations.isCurrent(attemptB))
    }

    @Test
    fun cancellationInvalidatesCurrentAttempt() {
        val generations = AuthorizationAttemptGeneration()
        val attempt = generations.begin()

        generations.invalidate()

        assertFalse(generations.isCurrent(attempt))
    }

    @Test
    fun staleAttemptCannotBecomeCurrentAgainAfterLaterAttemptCompletes() {
        val generations = AuthorizationAttemptGeneration()
        val attemptA = generations.begin()
        val attemptB = generations.begin()

        generations.invalidate()

        assertFalse(generations.isCurrent(attemptA))
        assertFalse(generations.isCurrent(attemptB))
        assertFalse(generations.isCurrent(0L))
    }
}

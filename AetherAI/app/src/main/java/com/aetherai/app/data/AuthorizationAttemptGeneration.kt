package com.aetherai.app.data

import java.util.concurrent.atomic.AtomicLong

/**
 * Gives each provider authorization attempt exclusive ownership of its asynchronous UI effects.
 *
 * Starting or invalidating an attempt advances the generation. A coroutine may commit credentials
 * or update UI state only while its captured generation remains current.
 */
internal class AuthorizationAttemptGeneration {
    private val generation = AtomicLong(0L)

    fun begin(): Long = generation.incrementAndGet()

    fun invalidate(): Long = generation.incrementAndGet()

    fun isCurrent(attemptId: Long): Boolean = attemptId != 0L && generation.get() == attemptId
}

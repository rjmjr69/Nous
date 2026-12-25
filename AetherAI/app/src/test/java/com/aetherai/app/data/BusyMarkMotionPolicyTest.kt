package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BusyMarkMotionPolicyTest {
    @Test
    fun idleNeverAnimates() {
        assertFalse(BusyMarkMotionPolicy.shouldAnimate(false, true))
        assertFalse(BusyMarkMotionPolicy.shouldAnimate(false, false))
    }

    @Test
    fun activeOperationAnimatesOnlyWhenSystemAnimationsAreEnabled() {
        assertTrue(BusyMarkMotionPolicy.shouldAnimate(true, true))
        assertFalse(BusyMarkMotionPolicy.shouldAnimate(true, false))
    }

    @Test
    fun topBarSigilIsStaticWhenSystemAnimationsAreDisabled() {
        assertTrue(BusyMarkMotionPolicy.shouldAnimateSigil(true))
        assertFalse(BusyMarkMotionPolicy.shouldAnimateSigil(false))
    }
}

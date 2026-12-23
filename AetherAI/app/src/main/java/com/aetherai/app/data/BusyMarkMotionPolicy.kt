package com.aetherai.app.data

object BusyMarkMotionPolicy {
    fun shouldAnimate(isActive: Boolean, systemAnimationsEnabled: Boolean): Boolean =
        isActive && systemAnimationsEnabled

    fun shouldAnimateSigil(systemAnimationsEnabled: Boolean): Boolean = systemAnimationsEnabled
}

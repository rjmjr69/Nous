package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NousDeepControlGuardTest {

    @Test
    fun deepControlDefaultsToLockedAndRequiresPerActionConfirmation() {
        val policy = DeepControlPolicy()
        assertFalse(policy.accessibilityUiEnabled)
        assertTrue(policy.requirePerActionConfirm)
        assertFalse(policy.isArmedNow(nowMillis = 1_000L))
        assertEquals(0, policy.remainingArmMinutes(nowMillis = 1_000L))
    }

    @Test
    fun expiredTimedSessionIsNotArmed() {
        val policy = DeepControlPolicy(
            accessibilityUiEnabled = true,
            armedUntilMillis = 59_999L
        )
        assertFalse(policy.isArmedNow(nowMillis = 60_000L))
    }

    @Test
    fun sensitiveFinancialAndCredentialPackagesRemainBlockedEvenWhenAllowlisted() {
        val policy = DeepControlPolicy(
            allowedPackages = listOf("com.chase.mobile", "com.coinbase.android")
        )
        assertFalse(NousDeepControlGuard.isPackagePermitted(policy, "com.chase.mobile").first)
        assertFalse(NousDeepControlGuard.isPackagePermitted(policy, "com.coinbase.android").first)
    }

    @Test
    fun externalUiAutomationRequiresExplicitPackageAllowlist() {
        val noAllowlist = DeepControlPolicy()
        assertFalse(NousDeepControlGuard.isPackagePermitted(noAllowlist, "com.example.notes").first)

        val allowlisted = noAllowlist.copy(allowedPackages = listOf("com.example.notes"))
        assertTrue(NousDeepControlGuard.isPackagePermitted(allowlisted, "com.example.notes").first)
        assertFalse(NousDeepControlGuard.isPackagePermitted(allowlisted, "com.example.mail").first)
    }

    @Test
    fun unknownAndBlankForegroundPackagesAreDenied() {
        val policy = DeepControlPolicy(allowedPackages = listOf("com.example.notes"))
        assertFalse(NousDeepControlGuard.isPackagePermitted(policy, "").first)
        assertFalse(NousDeepControlGuard.isPackagePermitted(policy, "   ").first)
    }
}

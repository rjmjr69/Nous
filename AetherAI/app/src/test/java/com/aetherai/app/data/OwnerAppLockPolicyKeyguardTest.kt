package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OwnerAppLockPolicyKeyguardTest {
    @Test
    fun screenOffLockRequiresEnabledFeatureAndLockedPhone() {
        assertTrue(OwnerAppLockPolicy.shouldLockOnScreenOff(enabled = true, phoneIsLocked = true))
        assertFalse(OwnerAppLockPolicy.shouldLockOnScreenOff(enabled = true, phoneIsLocked = false))
        assertFalse(OwnerAppLockPolicy.shouldLockOnScreenOff(enabled = false, phoneIsLocked = true))
    }
}

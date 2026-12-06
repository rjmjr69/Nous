package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OwnerAppLockPolicyTest {
    @Test fun existingPinUsersKeepAppLockEnabledByDefault() {
        assertTrue(OwnerAppLockPolicy.defaultEnabled(ownerPinConfigured = true))
    }

    @Test fun newUsersAreNotForcedToEnableAppLock() {
        assertFalse(OwnerAppLockPolicy.defaultEnabled(ownerPinConfigured = false))
    }

    @Test fun screenOffLocksOnlyWhenFeatureIsEnabled() {
        assertTrue(OwnerAppLockPolicy.shouldLockOnScreenOff(enabled = true))
        assertFalse(OwnerAppLockPolicy.shouldLockOnScreenOff(enabled = false))
    }

    @Test fun activityStopNeverLocksEvenWhenFeatureIsEnabled() {
        assertFalse(OwnerAppLockPolicy.shouldLockOnActivityStop(enabled = true))
        assertFalse(OwnerAppLockPolicy.shouldLockOnActivityStop(enabled = false))
    }
}

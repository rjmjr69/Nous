package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeartbeatOwnerSessionPolicyTest {
    @Test fun lockedOrGuestSessionSkipsScheduledBackgroundWork() {
        assertTrue(HeartbeatOwnerSessionPolicy.shouldSkip(ownerSessionActive = false))
    }

    @Test fun activeOwnerSessionMayRunScheduledBackgroundWork() {
        assertFalse(HeartbeatOwnerSessionPolicy.shouldSkip(ownerSessionActive = true))
    }
}

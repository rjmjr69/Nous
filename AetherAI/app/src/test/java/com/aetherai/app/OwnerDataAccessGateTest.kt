package com.aetherai.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OwnerDataAccessGateTest {
    @Test fun startupDeniesOwnerDataUntilOwnerUnlocks() {
        val gate = OwnerDataAccessGate()
        assertFalse(gate.canAccessOwnerData())
        gate.ownerUnlocked = true
        assertTrue(gate.canAccessOwnerData())
    }
    @Test fun lockedOwnerCannotAccessDataAfterEnforcementStarts() {
        val gate = OwnerDataAccessGate()
        gate.enforcementEnabled = true
        assertFalse(gate.canAccessOwnerData())
    }
    @Test fun authenticatedOwnerCanAccessData() {
        val gate = OwnerDataAccessGate()
        gate.enforcementEnabled = true
        gate.ownerUnlocked = true
        assertTrue(gate.canAccessOwnerData())
    }
    @Test fun guestSessionAlwaysBlocksOwnerData() {
        val gate = OwnerDataAccessGate()
        gate.enforcementEnabled = true
        gate.ownerUnlocked = true
        gate.guestMode = true
        assertFalse(gate.canAccessOwnerData())
        gate.guestMode = false
        gate.ownerUnlocked = false
        assertFalse(gate.canAccessOwnerData())
    }
}

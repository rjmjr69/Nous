package com.aetherai.app

import org.junit.Assert.*
import org.junit.Test

class OwnerDataAccessGatePenpotTest {
    @Test fun lockedOwnerCannotAccessPenpotData() {
        val gate = OwnerDataAccessGate()
        assertFalse(gate.canAccessOwnerData())
    }

    @Test fun authenticatedOwnerCanAccessPenpotData() {
        val gate = OwnerDataAccessGate().apply { ownerUnlocked = true }
        assertTrue(gate.canAccessOwnerData())
    }

    @Test fun guestModeDeniesPenpotEvenWhenOwnerWasPreviouslyUnlocked() {
        val gate = OwnerDataAccessGate().apply {
            ownerUnlocked = true
            guestMode = true
        }
        assertFalse(gate.canAccessOwnerData())
    }
}

package com.aetherai.app.agent

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppFunctionRevocationPolicyTest {
    @Test fun coldServiceCannotReusePersistedOwnerSessionWithoutLiveUiUnlock() {
        val gate = AppFunctionOwnerUiSessionGate()
        val ownerSession = "123e4567-e89b-12d3-a456-426614174000"

        assertFalse(gate.allows(ownerSession))
        gate.markUnlocked(ownerSession)
        assertTrue(gate.allows(ownerSession))
        assertFalse(gate.allows("123e4567-e89b-12d3-a456-426614174001"))
        gate.clear()
        assertFalse(gate.allows(ownerSession))
    }

    @Test fun persistedConsentIsRequired() {
        assertFalse(appFunctionConsentAllowsInvocation(
            persistedConsent = false,
            processDisabled = false,
            durableDisableMarkerExists = false
        ))
        assertTrue(appFunctionConsentAllowsInvocation(
            persistedConsent = true,
            processDisabled = false,
            durableDisableMarkerExists = false
        ))
    }

    @Test fun processAndDurableRevocationMarkersAlwaysOverrideOldConsent() {
        assertFalse(appFunctionConsentAllowsInvocation(
            persistedConsent = true,
            processDisabled = true,
            durableDisableMarkerExists = false
        ))
        assertFalse(appFunctionConsentAllowsInvocation(
            persistedConsent = true,
            processDisabled = false,
            durableDisableMarkerExists = true
        ))
    }
}

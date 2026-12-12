package com.aetherai.app.agent

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppFunctionRevocationPolicyTest {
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

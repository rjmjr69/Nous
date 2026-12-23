package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderExecutionOutcomePolicyTest {
    @Test fun unsupportedOnDeviceCapabilityDoesNotAuthorizeCloudFallback() {
        val unsupported = ProviderException(
            providerId = "gemini_nano",
            model = "system",
            kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
            message = "On-device AI is not supported."
        )
        val quota = ProviderException(
            providerId = "gemini",
            model = "flash",
            kind = ProviderFailureKind.QUOTA_OR_RATE_LIMIT,
            message = "Rate limit."
        )

        assertFalse(unsupported.isFallbackEligible)
        assertTrue(quota.isFallbackEligible)
        assertTrue(shouldStopAfterUnsupportedOnDeviceCapability("gemini_nano"))
        assertTrue(shouldStopAfterUnsupportedOnDeviceCapability("local_device"))
        assertFalse(shouldStopAfterUnsupportedOnDeviceCapability("openrouter"))
    }

    @Test fun terminalProviderEventCountsAsCompleted() {
        assertEquals(
            ProviderExecutionHealthEvent("openrouter", ProviderExecutionOutcome.COMPLETED),
            ProviderExecutionOutcomePolicy.classify("openrouter", true)
        )
    }

    @Test fun partialStreamWithKnownProviderCountsAsIncomplete() {
        assertEquals(
            ProviderExecutionHealthEvent("openrouter", ProviderExecutionOutcome.INCOMPLETE),
            ProviderExecutionOutcomePolicy.classify("openrouter", false)
        )
    }

    @Test fun unknownProviderAttributionDoesNotChangeHealthCounters() {
        assertNull(ProviderExecutionOutcomePolicy.classify("", false))
        assertNull(ProviderExecutionOutcomePolicy.classify("   ", true))
    }
}

package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class FreeAiDeviceAuthorizationTest {
    @Test
    fun pendingAuthorizationContinuesPolling() {
        assertEquals(
            FreeAiDeviceAuthorization.PollDecision.PENDING,
            FreeAiDeviceAuthorization.parsePollDecision(400, "authorization_pending", "")
        )
    }

    @Test
    fun slowDownIncreasesPollingIntervalSignal() {
        assertEquals(
            FreeAiDeviceAuthorization.PollDecision.SLOW_DOWN,
            FreeAiDeviceAuthorization.parsePollDecision(400, "slow_down", "")
        )
    }

    @Test
    fun deniedAndExpiredAuthorizationsStop() {
        assertEquals(
            FreeAiDeviceAuthorization.PollDecision.DENIED,
            FreeAiDeviceAuthorization.parsePollDecision(400, "access_denied", "")
        )
        assertEquals(
            FreeAiDeviceAuthorization.PollDecision.EXPIRED,
            FreeAiDeviceAuthorization.parsePollDecision(400, "expired_token", "")
        )
    }

    @Test
    fun onlySuccessfulTokenResponseIsAccepted() {
        assertEquals(
            FreeAiDeviceAuthorization.PollDecision.AUTHORIZED,
            FreeAiDeviceAuthorization.parsePollDecision(200, "", "credential")
        )
        assertEquals(
            FreeAiDeviceAuthorization.PollDecision.FAILED,
            FreeAiDeviceAuthorization.parsePollDecision(200, "", "")
        )
        assertEquals(
            FreeAiDeviceAuthorization.PollDecision.FAILED,
            FreeAiDeviceAuthorization.parsePollDecision(500, "", "credential")
        )
    }
}

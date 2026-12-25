package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import java.util.concurrent.TimeUnit
import org.junit.Test

class FreeAiDeviceAuthorizationTest {
    @Test
    fun approvalUrlMustUseTrustedFreeAiHttpsHost() {
        assertTrue(FreeAiDeviceAuthorization.isTrustedVerificationUrl("https://www.freeai.com/connect?code=abc"))
        assertTrue(FreeAiDeviceAuthorization.isTrustedVerificationUrl("https://freeai.com/connect"))
        assertFalse(FreeAiDeviceAuthorization.isTrustedVerificationUrl("http://www.freeai.com/connect"))
        assertFalse(FreeAiDeviceAuthorization.isTrustedVerificationUrl("https://freeai.example/connect"))
        assertFalse(FreeAiDeviceAuthorization.isTrustedVerificationUrl("https://www.freeai.com.evil.example/connect"))
        assertFalse(FreeAiDeviceAuthorization.isTrustedVerificationUrl("https://user@www.freeai.com/connect"))
        assertTrue(FreeAiDeviceAuthorization.isTrustedVerificationUrl("https://www.freeai.com:443/connect"))
        assertFalse(FreeAiDeviceAuthorization.isTrustedVerificationUrl("https://www.freeai.com:444/connect"))
    }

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
    fun unknownOauthErrorCannotBeOverriddenByAnAccessToken() {
        assertEquals(
            FreeAiDeviceAuthorization.PollDecision.FAILED,
            FreeAiDeviceAuthorization.parsePollDecision(200, "unexpected_error", "credential")
        )
    }

    @Test
    fun pollingIntervalsAndWaitsAreBoundedByTheRemainingDeadline() {
        assertEquals(1L, FreeAiDeviceAuthorization.boundedPollIntervalSeconds(Long.MIN_VALUE))
        assertEquals(30L, FreeAiDeviceAuthorization.boundedPollIntervalSeconds(Long.MAX_VALUE))
        assertEquals(30L, FreeAiDeviceAuthorization.nextPollIntervalSeconds(Long.MAX_VALUE))
        assertEquals(30L, FreeAiDeviceAuthorization.nextPollIntervalSeconds(30L))
        assertEquals(
            2_000L,
            FreeAiDeviceAuthorization.pollDelayMillis(30L, TimeUnit.SECONDS.toNanos(2L))
        )
        assertEquals(0L, FreeAiDeviceAuthorization.pollDelayMillis(30L, 0L))
    }

    @Test
    fun deviceAuthorizationFieldsHaveExplicitLengthBounds() {
        assertTrue(FreeAiDeviceAuthorization.areDeviceAuthorizationFieldsValid("device", "https://www.freeai.com/connect", "ABCD-EFGH"))
        assertFalse(FreeAiDeviceAuthorization.areDeviceAuthorizationFieldsValid("x".repeat(2_049), "https://www.freeai.com/connect", "ABCD"))
        assertFalse(FreeAiDeviceAuthorization.areDeviceAuthorizationFieldsValid("device", "https://www.freeai.com/connect", "U".repeat(65)))
        assertFalse(FreeAiDeviceAuthorization.areDeviceAuthorizationFieldsValid("device", "x".repeat(2_049), "ABCD"))
    }

    @Test
    fun authorizationResponseBodyIsBounded() {
        val body = "12345".toResponseBody("text/plain".toMediaType())
        try {
            FreeAiDeviceAuthorization.readBoundedBody(body, maxBytes = 4)
            throw AssertionError("Oversized response should be rejected.")
        } catch (_: IOException) {
            // Expected: the helper reads at most maxBytes + 1 before rejecting.
        }
    }

    @Test
    fun tokenVerificationSeparatesInvalidCredentialsFromRetryableServiceFailures() {
        val validReply = """{"choices":[{"message":{"content":"OK"}}]}"""
        assertEquals(
            FreeAiDeviceAuthorization.TokenVerificationDecision.VERIFIED,
            FreeAiDeviceAuthorization.parseTokenVerificationDecision(200, validReply)
        )
        assertEquals(
            FreeAiDeviceAuthorization.TokenVerificationDecision.CREDENTIAL_REJECTED,
            FreeAiDeviceAuthorization.parseTokenVerificationDecision(401, "")
        )
        assertEquals(
            FreeAiDeviceAuthorization.TokenVerificationDecision.RETRYABLE,
            FreeAiDeviceAuthorization.parseTokenVerificationDecision(403, """{"error":"forbidden"}""")
        )
        assertEquals(
            FreeAiDeviceAuthorization.TokenVerificationDecision.RETRYABLE,
            FreeAiDeviceAuthorization.parseTokenVerificationDecision(503, """{"error":"temporarily unavailable"}""")
        )
        assertEquals(
            FreeAiDeviceAuthorization.TokenVerificationDecision.RETRYABLE,
            FreeAiDeviceAuthorization.parseTokenVerificationDecision(200, """{"choices":[]}""")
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

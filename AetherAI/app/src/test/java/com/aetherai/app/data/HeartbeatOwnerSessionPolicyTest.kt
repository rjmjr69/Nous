package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HeartbeatOwnerSessionPolicyTest {
    @Test fun lockedOrGuestSessionSkipsScheduledBackgroundWork() {
        assertTrue(HeartbeatOwnerSessionPolicy.shouldSkip(ownerSessionActive = false))
    }

    @Test fun activeOwnerSessionMayRunScheduledBackgroundWork() {
        assertFalse(HeartbeatOwnerSessionPolicy.shouldSkip(ownerSessionActive = true))
    }

    @Test fun heartbeatPublicationRequiresTheExactOwnerSessionThatReadPrivateContext() {
        assertTrue(
            HeartbeatOwnerSessionPolicy.isExpectedSessionActive(
                ownerSessionActive = true,
                currentSessionId = "owner-session-A",
                expectedSessionId = "owner-session-A"
            )
        )
        assertFalse(
            HeartbeatOwnerSessionPolicy.isExpectedSessionActive(
                ownerSessionActive = true,
                currentSessionId = "owner-session-B",
                expectedSessionId = "owner-session-A"
            )
        )
        assertFalse(
            HeartbeatOwnerSessionPolicy.isExpectedSessionActive(
                ownerSessionActive = false,
                currentSessionId = "owner-session-A",
                expectedSessionId = "owner-session-A"
            )
        )
        assertFalse(
            HeartbeatOwnerSessionPolicy.isExpectedSessionActive(
                ownerSessionActive = true,
                currentSessionId = "owner-session-A",
                expectedSessionId = ""
            )
        )
    }


    @Test fun eachExplicitRunNowGetsANewStableOccurrenceAcrossRetries() {
        val ruleId = "schedule-rule-1"
        val firstRun = "11111111-1111-4111-8111-111111111111"
        val secondRun = "22222222-2222-4222-8222-222222222222"

        val firstAttempt = NousHeartbeatWorker.manualOccurrenceId(firstRun, ruleId)
        val retryOfFirst = NousHeartbeatWorker.manualOccurrenceId(firstRun, ruleId)
        val secondExplicitRun = NousHeartbeatWorker.manualOccurrenceId(secondRun, ruleId)

        assertEquals(firstAttempt, retryOfFirst)
        assertFalse(firstAttempt == secondExplicitRun)
    }


    @Test fun periodicWorkMustMatchTheCurrentlyCommittedHeartbeatInterval() {
        val policy = DeepControlPolicy(scheduledHeartbeatEnabled = true, heartbeatIntervalMinutes = 15)
        assertTrue(heartbeatPolicyIntervalMatches(policy, 15L * 60_000L))
        assertFalse(heartbeatPolicyIntervalMatches(policy, 60L * 60_000L))
        assertFalse(heartbeatPolicyIntervalMatches(policy.copy(scheduledHeartbeatEnabled = false), 15L * 60_000L))
        assertFalse(heartbeatPolicyIntervalMatches(policy, 0L))
    }

}

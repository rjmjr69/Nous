package com.aetherai.app.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentActionIdempotencyPolicyTest {
    private val key = "8e03978e-40d5-43e8-bc93-6894a57f9324"
    private val fingerprint = "a".repeat(64)

    private fun record(state: AgentActionDispatchState = AgentActionDispatchState.PREPARED) =
        AgentActionIdempotencyRecord(
            idempotencyKey = key,
            requestFingerprintSha256 = fingerprint,
            taskId = "task-1",
            stepId = "step-1",
            toolName = "notes.save",
            state = state,
            createdAtMillis = 1_000L,
            updatedAtMillis = 1_000L
        )

    @Test fun unseenKeyMustBeReservedBeforeDispatch() {
        assertEquals(
            AgentActionIdempotencyDecision.RESERVE_NEW_ACTION,
            AgentActionIdempotencyPolicy.evaluate(null, key, fingerprint)
        )
    }

    @Test fun preparedActionCanDispatchOnlyOnce() {
        assertEquals(
            AgentActionIdempotencyDecision.DISPATCH_ONCE,
            AgentActionIdempotencyPolicy.evaluate(record(), key, fingerprint)
        )
    }

    @Test fun dispatchStartedActionBlocksConcurrentOrRepeatedDispatch() {
        assertEquals(
            AgentActionIdempotencyDecision.BLOCK_DUPLICATE_IN_FLIGHT,
            AgentActionIdempotencyPolicy.evaluate(record(AgentActionDispatchState.DISPATCH_STARTED), key, fingerprint)
        )
    }

    @Test fun confirmedSuccessIsNeverDispatchedAgain() {
        assertEquals(
            AgentActionIdempotencyDecision.DO_NOT_DISPATCH_ALREADY_SUCCEEDED,
            AgentActionIdempotencyPolicy.evaluate(record(AgentActionDispatchState.CONFIRMED_SUCCEEDED), key, fingerprint)
        )
    }

    @Test fun unknownOutcomeRequiresOwnerReviewAndNeverAutomaticRetry() {
        assertEquals(
            AgentActionIdempotencyDecision.REQUIRE_OWNER_REVIEW,
            AgentActionIdempotencyPolicy.evaluate(record(AgentActionDispatchState.OUTCOME_UNKNOWN), key, fingerprint)
        )
    }

    @Test fun confirmedNotAppliedRequiresANewKeyForAnotherAttempt() {
        assertEquals(
            AgentActionIdempotencyDecision.RETRY_REQUIRES_NEW_KEY,
            AgentActionIdempotencyPolicy.evaluate(record(AgentActionDispatchState.CONFIRMED_NOT_APPLIED), key, fingerprint)
        )
    }

    @Test fun newKeyIsAllowedOnlyAfterConfirmedNonApplication() {
        assertEquals(
            AgentActionIdempotencyDecision.RESERVE_NEW_ACTION,
            AgentActionIdempotencyPolicy.evaluate(
                record(AgentActionDispatchState.CONFIRMED_NOT_APPLIED),
                "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                fingerprint
            )
        )
        assertEquals(
            AgentActionIdempotencyDecision.DO_NOT_DISPATCH_ALREADY_SUCCEEDED,
            AgentActionIdempotencyPolicy.evaluate(
                record(AgentActionDispatchState.CONFIRMED_SUCCEEDED),
                "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                fingerprint
            )
        )
        assertEquals(
            AgentActionIdempotencyDecision.REQUIRE_OWNER_REVIEW,
            AgentActionIdempotencyPolicy.evaluate(
                record(AgentActionDispatchState.OUTCOME_UNKNOWN),
                "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                fingerprint
            )
        )
    }

    @Test fun sameKeyCannotBeReusedWithDifferentFingerprint() {
        assertEquals(
            AgentActionIdempotencyDecision.REJECT_KEY_REUSE,
            AgentActionIdempotencyPolicy.evaluate(record(), key, "b".repeat(64))
        )
    }

    @Test fun terminalStatesCannotTransitionAgain() {
        assertFalse(AgentActionIdempotencyPolicy.canTransition(
            AgentActionDispatchState.CONFIRMED_SUCCEEDED,
            AgentActionDispatchState.DISPATCH_STARTED
        ))
        assertFalse(AgentActionIdempotencyPolicy.canTransition(
            AgentActionDispatchState.OUTCOME_UNKNOWN,
            AgentActionDispatchState.CONFIRMED_SUCCEEDED
        ))
        assertTrue(AgentActionIdempotencyPolicy.canTransition(
            AgentActionDispatchState.DISPATCH_STARTED,
            AgentActionDispatchState.OUTCOME_UNKNOWN
        ))
    }

    @Test fun fingerprintBindsArgumentsAndFullAuthorizationEnvelope() {
        val args = "1".repeat(64)
        val envelope = "2".repeat(64)
        val first = AgentActionIdempotencyPolicy.fingerprint(args, envelope)
        assertEquals(64, first.length)
        assertEquals(first, AgentActionIdempotencyPolicy.fingerprint(args, envelope))
        assertFalse(first == AgentActionIdempotencyPolicy.fingerprint("3".repeat(64), envelope))
        assertFalse(first == AgentActionIdempotencyPolicy.fingerprint(args, "4".repeat(64)))
    }
}

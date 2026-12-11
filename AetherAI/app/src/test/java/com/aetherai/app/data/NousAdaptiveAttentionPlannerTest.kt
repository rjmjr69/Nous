package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NousAdaptiveAttentionPlannerTest {
    private val now = 1_000_000L

    private fun signal(
        id: String = "signal-a",
        kind: NousAttentionSignalKind = NousAttentionSignalKind.PROACTIVE_FOLLOW_UP,
        priority: Int = 60,
        confidence: Float = 0.9f,
        deadline: Long? = null,
        cost: Int = 1,
        authorized: Boolean = true,
        network: Boolean = false,
        consequential: Boolean = false,
        approved: Boolean = false,
        approval: Boolean = false,
        local: Boolean = true
    ) = NousAttentionSignal(
        id = id,
        kind = kind,
        priority = priority,
        confidence = confidence,
        deadlineAtMillis = deadline,
        estimatedCostUnits = cost,
        sourceAuthorized = authorized,
        requiresNetwork = network,
        consequential = consequential,
        ownerApproved = approved,
        requiresOwnerApproval = approval,
        mayPrepareLocally = local
    )

    @Test fun noAuthorizedSignalsMeansWaitForEventWithoutPolling() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(authorized = false)),
            NousAttentionContext(nowMillis = now)
        )
        assertEquals(NousAttentionDecisionKind.WAIT_FOR_AUTHORIZED_EVENT, result.kind)
        assertNull(result.nextEvaluationAtMillis)
    }

    @Test fun pausedOwnerPolicyStopsAgentAttention() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(kind = NousAttentionSignalKind.OWNER_REQUEST)),
            NousAttentionContext(nowMillis = now, mode = NousAgentOperatingMode.PAUSED)
        )
        assertEquals(NousAttentionDecisionKind.PAUSED, result.kind)
    }

    @Test fun expiredSignalsAreIgnored() {
        val expired = signal().copy(expiresAtMillis = now)
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(expired),
            NousAttentionContext(nowMillis = now)
        )
        assertEquals(NousAttentionReason.ALL_SIGNALS_EXPIRED, result.reason)
    }

    @Test fun ownerRequestWinsAndCanRunImmediately() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(
                signal(id = "routine", priority = 99),
                signal(id = "owner", kind = NousAttentionSignalKind.OWNER_REQUEST, priority = 1)
            ),
            NousAttentionContext(nowMillis = now)
        )
        assertEquals(NousAttentionDecisionKind.EXECUTE_NOW, result.kind)
        assertEquals("owner", result.selectedSignalId)
    }

    @Test fun explicitOwnerRequestPreemptsHigherScoredDeadlineSignal() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(
                signal(
                    id = "deadline",
                    priority = 100,
                    deadline = now + 1_000L,
                    confidence = 1f
                ),
                signal(
                    id = "owner",
                    kind = NousAttentionSignalKind.OWNER_REQUEST,
                    priority = 0,
                    confidence = 0.1f
                )
            ),
            NousAttentionContext(nowMillis = now)
        )
        assertEquals(NousAttentionDecisionKind.EXECUTE_NOW, result.kind)
        assertEquals("owner", result.selectedSignalId)
        assertEquals(NousAttentionReason.OWNER_REQUEST, result.reason)
    }

    @Test fun approvalGateStillPrecedesUrgentExecutionForOwnerRequests() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(
                kind = NousAttentionSignalKind.OWNER_REQUEST,
                consequential = true,
                approved = false
            )),
            NousAttentionContext(nowMillis = now)
        )
        assertEquals(NousAttentionDecisionKind.REQUEST_OWNER_APPROVAL, result.kind)
        assertEquals(NousAttentionReason.NEEDS_OWNER_APPROVAL, result.reason)
    }

    @Test fun consequentialActionAlwaysRequestsOwnerApproval() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(consequential = true)),
            NousAttentionContext(nowMillis = now)
        )
        assertEquals(NousAttentionDecisionKind.REQUEST_OWNER_APPROVAL, result.kind)
    }

    @Test fun explicitApprovalCanSatisfyApprovalGate() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(kind = NousAttentionSignalKind.OWNER_REQUEST, consequential = true, approved = true)),
            NousAttentionContext(nowMillis = now)
        )
        assertEquals(NousAttentionDecisionKind.EXECUTE_NOW, result.kind)
    }

    @Test fun highConfidenceLocalFollowUpCanBePreparedProactively() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(priority = 70, confidence = 0.91f)),
            NousAttentionContext(nowMillis = now)
        )
        assertEquals(NousAttentionDecisionKind.PREPARE_LOCALLY, result.kind)
        assertEquals(NousAttentionReason.HIGH_CONFIDENCE_FOLLOW_UP, result.reason)
    }

    @Test fun lowBatteryDefersNetworkWork() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(network = true, deadline = now + 3_600_000L)),
            NousAttentionContext(nowMillis = now, batteryPercent = 12)
        )
        assertEquals(NousAttentionReason.NETWORK_DEFERRED, result.reason)
        assertEquals(now + 3_600_000L, result.nextEvaluationAtMillis)
    }

    @Test fun criticalBatteryWaitsForEventWhenNoUrgentTaskExists() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(priority = 20, confidence = 0.4f)),
            NousAttentionContext(nowMillis = now, batteryPercent = 5)
        )
        assertEquals(NousAttentionDecisionKind.WAIT_FOR_AUTHORIZED_EVENT, result.kind)
        assertNull(result.nextEvaluationAtMillis)
    }

    @Test fun quietHoursDeferNonUrgentWorkButNotOwnerRequests() {
        val routine = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(deadline = now + 3_600_000L)),
            NousAttentionContext(nowMillis = now, ownerQuietHours = true)
        )
        assertEquals(NousAttentionReason.QUIET_HOURS, routine.reason)

        val urgent = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(kind = NousAttentionSignalKind.OWNER_REQUEST)),
            NousAttentionContext(nowMillis = now, ownerQuietHours = true)
        )
        assertEquals(NousAttentionDecisionKind.EXECUTE_NOW, urgent.kind)
    }

    @Test fun thermalPressureDefersNonUrgentWork() {
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(deadline = now + 3_600_000L)),
            NousAttentionContext(nowMillis = now, thermalState = NousThermalState.SEVERE)
        )
        assertEquals(NousAttentionReason.THERMAL_PRESSURE, result.reason)
    }

    @Test fun budgetCanAllowLocalPreparationButNotNetworkOrSideEffects() {
        val local = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(cost = 5, priority = 30)),
            NousAttentionContext(nowMillis = now, availableCostUnits = 2, localPreparationCostUnits = 5)
        )
        assertEquals(NousAttentionDecisionKind.PREPARE_LOCALLY, local.kind)

        val network = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(cost = 5, priority = 30, network = true)),
            NousAttentionContext(nowMillis = now, availableCostUnits = 2)
        )
        assertEquals(NousAttentionDecisionKind.DEFER_UNTIL, network.kind)
    }

    @Test fun knownDeadlineIsUsedButNoArtificialPollIntervalIsCreated() {
        val deadline = now + 2 * 60 * 60 * 1000L
        val result = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(priority = 20, confidence = 0.3f, deadline = deadline)),
            NousAttentionContext(nowMillis = now)
        )
        assertEquals(NousAttentionDecisionKind.DEFER_UNTIL, result.kind)
        assertEquals(deadline, result.nextEvaluationAtMillis)

        val noDeadline = NousAdaptiveAttentionPlanner.decide(
            listOf(signal(priority = 20, confidence = 0.3f)),
            NousAttentionContext(nowMillis = now)
        )
        assertEquals(NousAttentionDecisionKind.WAIT_FOR_AUTHORIZED_EVENT, noDeadline.kind)
        assertEquals(NousAttentionReason.LOW_PRIORITY_OR_CONFIDENCE, noDeadline.reason)
        assertNull(noDeadline.nextEvaluationAtMillis)
    }
}

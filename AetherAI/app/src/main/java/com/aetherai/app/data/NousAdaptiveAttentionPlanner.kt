package com.aetherai.app.data

/**
 * Resource-aware attention policy for the NOUS agent.
 *
 * This is a deterministic, low-cost planner. It does not invoke an LLM, read sensors,
 * schedule alarms, or execute actions. Callers supply only signals already obtained
 * through owner-authorized sources, then translate the decision into a durable task
 * or an Android system event subscription.
 */
enum class NousAgentOperatingMode {
    ADAPTIVE,
    BATTERY_SAVER,
    ACTIVE_SESSION,
    PAUSED
}

enum class NousThermalState {
    NORMAL,
    MODERATE,
    SEVERE,
    CRITICAL
}

enum class NousAttentionSignalKind {
    OWNER_REQUEST,
    AUTHORIZED_SYSTEM_EVENT,
    TASK_CONTINUATION,
    OWNER_SCHEDULE,
    CONTEXT_CHANGE,
    PROACTIVE_FOLLOW_UP
}

data class NousAttentionSignal(
    val id: String,
    val kind: NousAttentionSignalKind,
    val priority: Int,
    val confidence: Float,
    val expiresAtMillis: Long? = null,
    val deadlineAtMillis: Long? = null,
    val estimatedCostUnits: Int = 1,
    val requiresOwnerApproval: Boolean = false,
    val ownerApproved: Boolean = false,
    val mayPrepareLocally: Boolean = true,
    val requiresNetwork: Boolean = false,
    val consequential: Boolean = false,
    val sourceAuthorized: Boolean = false
)

data class NousAttentionContext(
    val nowMillis: Long,
    val mode: NousAgentOperatingMode = NousAgentOperatingMode.ADAPTIVE,
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val thermalState: NousThermalState = NousThermalState.NORMAL,
    val screenInteractive: Boolean = false,
    val ownerQuietHours: Boolean = false,
    val availableCostUnits: Int = 8,
    val localPreparationCostUnits: Int = 2,
    val activeSessionCostUnits: Int = 16
)

enum class NousAttentionDecisionKind {
    EXECUTE_NOW,
    PREPARE_LOCALLY,
    REQUEST_OWNER_APPROVAL,
    DEFER_UNTIL,
    WAIT_FOR_AUTHORIZED_EVENT,
    PAUSED
}

enum class NousAttentionReason {
    OWNER_REQUEST,
    DEADLINE_NEAR,
    HIGH_CONFIDENCE_FOLLOW_UP,
    NEEDS_OWNER_APPROVAL,
    QUIET_HOURS,
    BATTERY_SAVER,
    LOW_BATTERY,
    THERMAL_PRESSURE,
    COST_BUDGET_EXCEEDED,
    LOW_PRIORITY_OR_CONFIDENCE,
    NETWORK_DEFERRED,
    NO_AUTHORIZED_SIGNAL,
    ALL_SIGNALS_EXPIRED,
    OWNER_PAUSED
}

data class NousAttentionDecision(
    val kind: NousAttentionDecisionKind,
    val selectedSignalId: String? = null,
    val reason: NousAttentionReason,
    /** Null means event-driven waiting: do not create a timer or periodic poll. */
    val nextEvaluationAtMillis: Long? = null,
    val estimatedCostUnits: Int = 0
)

object NousAdaptiveAttentionPlanner {
    private const val URGENT_PRIORITY = 90
    private const val PROACTIVE_PRIORITY = 55
    private const val HIGH_CONFIDENCE = 0.78f
    private const val LOW_BATTERY_PERCENT = 20
    private const val CRITICAL_BATTERY_PERCENT = 10
    private const val DEADLINE_SOON_MILLIS = 15 * 60 * 1000L

    fun decide(
        signals: List<NousAttentionSignal>,
        context: NousAttentionContext
    ): NousAttentionDecision {
        if (context.mode == NousAgentOperatingMode.PAUSED) {
            return NousAttentionDecision(
                NousAttentionDecisionKind.PAUSED,
                reason = NousAttentionReason.OWNER_PAUSED
            )
        }

        val authorized = signals.filter { it.sourceAuthorized }
        if (authorized.isEmpty()) {
            return waitForEvent(NousAttentionReason.NO_AUTHORIZED_SIGNAL)
        }

        val live = authorized
            .filter { it.id.isNotBlank() && (it.expiresAtMillis == null || it.expiresAtMillis > context.nowMillis) }
            .map { it.copy(
                priority = it.priority.coerceIn(0, 100),
                confidence = it.confidence.takeIf(Float::isFinite)?.coerceIn(0f, 1f) ?: 0f,
                estimatedCostUnits = it.estimatedCostUnits.coerceAtLeast(0)
            ) }
        if (live.isEmpty()) {
            return waitForEvent(NousAttentionReason.ALL_SIGNALS_EXPIRED)
        }

        val ranked = live.sortedWith(
            compareByDescending<NousAttentionSignal> { it.kind == NousAttentionSignalKind.OWNER_REQUEST }
                .thenByDescending { effectivePriority(it, context) }
                .thenBy { it.deadlineAtMillis ?: Long.MAX_VALUE }
                .thenByDescending { it.confidence }
                .thenBy { it.id }
        )

        val candidate = ranked.first()
        val urgent = candidate.kind == NousAttentionSignalKind.OWNER_REQUEST ||
            candidate.priority >= URGENT_PRIORITY ||
            candidate.deadlineAtMillis?.let { it - context.nowMillis <= DEADLINE_SOON_MILLIS } == true

        if (candidate.requiresOwnerApproval && !candidate.ownerApproved) {
            return NousAttentionDecision(
                NousAttentionDecisionKind.REQUEST_OWNER_APPROVAL,
                candidate.id,
                NousAttentionReason.NEEDS_OWNER_APPROVAL,
                candidate.deadlineAtMillis
            )
        }

        if (candidate.consequential && !candidate.ownerApproved) {
            return NousAttentionDecision(
                NousAttentionDecisionKind.REQUEST_OWNER_APPROVAL,
                candidate.id,
                NousAttentionReason.NEEDS_OWNER_APPROVAL,
                candidate.deadlineAtMillis
            )
        }

        val severeThermal = context.thermalState == NousThermalState.SEVERE ||
            context.thermalState == NousThermalState.CRITICAL
        val lowBattery = context.batteryPercent <= LOW_BATTERY_PERCENT && !context.isCharging
        val criticalBattery = context.batteryPercent <= CRITICAL_BATTERY_PERCENT && !context.isCharging
        val budget = when {
            context.mode == NousAgentOperatingMode.ACTIVE_SESSION -> context.activeSessionCostUnits
            context.mode == NousAgentOperatingMode.BATTERY_SAVER || lowBattery || severeThermal ->
                if (context.isCharging) context.availableCostUnits else 0
            else -> context.availableCostUnits
        }

        if (context.ownerQuietHours && !urgent) {
            return defer(candidate, context, NousAttentionReason.QUIET_HOURS)
        }

        if (severeThermal && !urgent) {
            return defer(candidate, context, NousAttentionReason.THERMAL_PRESSURE)
        }

        if (criticalBattery && !urgent) {
            return waitForEvent(NousAttentionReason.LOW_BATTERY)
        }

        if (candidate.requiresNetwork && !context.isCharging &&
            (context.mode == NousAgentOperatingMode.BATTERY_SAVER || lowBattery)
        ) {
            return defer(candidate, context, NousAttentionReason.NETWORK_DEFERRED)
        }

        if (candidate.estimatedCostUnits > budget) {
            if (candidate.mayPrepareLocally && !candidate.requiresNetwork &&
                !candidate.consequential && candidate.estimatedCostUnits <= context.localPreparationCostUnits
            ) {
                return NousAttentionDecision(
                    NousAttentionDecisionKind.PREPARE_LOCALLY,
                    candidate.id,
                    if (severeThermal) NousAttentionReason.THERMAL_PRESSURE
                    else NousAttentionReason.COST_BUDGET_EXCEEDED,
                    candidate.deadlineAtMillis,
                    candidate.estimatedCostUnits
                )
            }
            return defer(candidate, context, NousAttentionReason.COST_BUDGET_EXCEEDED)
        }

        if (urgent) {
            return NousAttentionDecision(
                NousAttentionDecisionKind.EXECUTE_NOW,
                candidate.id,
                if (candidate.kind == NousAttentionSignalKind.OWNER_REQUEST)
                    NousAttentionReason.OWNER_REQUEST else NousAttentionReason.DEADLINE_NEAR,
                estimatedCostUnits = candidate.estimatedCostUnits
            )
        }

        if (candidate.mayPrepareLocally &&
            candidate.priority >= PROACTIVE_PRIORITY &&
            candidate.confidence >= HIGH_CONFIDENCE &&
            !candidate.requiresNetwork &&
            !candidate.consequential
        ) {
            return NousAttentionDecision(
                NousAttentionDecisionKind.PREPARE_LOCALLY,
                candidate.id,
                NousAttentionReason.HIGH_CONFIDENCE_FOLLOW_UP,
                candidate.deadlineAtMillis,
                candidate.estimatedCostUnits
            )
        }

        return if (candidate.deadlineAtMillis != null) {
            defer(candidate, context, if (lowBattery) NousAttentionReason.LOW_BATTERY else NousAttentionReason.LOW_PRIORITY_OR_CONFIDENCE)
        } else {
            waitForEvent(NousAttentionReason.LOW_PRIORITY_OR_CONFIDENCE)
        }
    }

    private fun effectivePriority(signal: NousAttentionSignal, context: NousAttentionContext): Int {
        val deadlineBoost = signal.deadlineAtMillis?.let { deadline ->
            when {
                deadline <= context.nowMillis -> 100
                deadline - context.nowMillis <= DEADLINE_SOON_MILLIS -> 35
                deadline - context.nowMillis <= 60 * 60 * 1000L -> 15
                else -> 0
            }
        } ?: 0
        val ownerBoost = if (signal.kind == NousAttentionSignalKind.OWNER_REQUEST) 100 else 0
        return (signal.priority + deadlineBoost + ownerBoost).coerceIn(0, 300)
    }

    private fun defer(
        signal: NousAttentionSignal,
        context: NousAttentionContext,
        reason: NousAttentionReason
    ): NousAttentionDecision {
        val deadline = signal.deadlineAtMillis
        // Only schedule against a known meaningful deadline. Otherwise wait for a
        // system/user event instead of inventing a periodic polling interval.
        val next = deadline?.takeIf { it > context.nowMillis }
        return NousAttentionDecision(
            NousAttentionDecisionKind.DEFER_UNTIL,
            signal.id,
            reason,
            next,
            signal.estimatedCostUnits
        )
    }

    private fun waitForEvent(reason: NousAttentionReason) =
        NousAttentionDecision(
            NousAttentionDecisionKind.WAIT_FOR_AUTHORIZED_EVENT,
            reason = reason
        )
}

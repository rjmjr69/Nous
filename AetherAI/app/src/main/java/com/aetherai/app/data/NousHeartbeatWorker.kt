package com.aetherai.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Operation
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class NousHeartbeatWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val policy = NousDeepControlGuard.loadPolicy(applicationContext)
        if (!policy.scheduledHeartbeatEnabled) {
            return Result.success()
        }
        if (HeartbeatOwnerSessionPolicy.shouldSkip(
                OwnerAccessController.isOwnerSessionActive(applicationContext)
            )
        ) {
            NousDeepControlGuard.recordAudit(
                applicationContext,
                "HEARTBEAT_CRON",
                "Scheduled check skipped because the owner session is inactive; private rules and notification previews were not read",
                "SKIPPED"
            )
            return Result.success()
        }
        val rules = NousTriggerEngine.loadRules(applicationContext)
            .filter { it.enabled && it.triggerType.equals("schedule", ignoreCase = true) }

        if (rules.isEmpty()) {
            NousDeepControlGuard.recordAudit(
                applicationContext,
                "HEARTBEAT_CRON",
                "Scheduled check ran (no enabled schedule rules)",
                "SKIPPED"
            )
            return Result.success()
        }

        // Recheck immediately before reading private notification previews.
        if (HeartbeatOwnerSessionPolicy.shouldSkip(
                OwnerAccessController.isOwnerSessionActive(applicationContext)
            )
        ) {
            NousDeepControlGuard.recordAudit(
                applicationContext,
                "HEARTBEAT_CRON",
                "Scheduled check skipped because the owner session expired before notification access",
                "SKIPPED"
            )
            return Result.success()
        }

        val recentAlerts = TextNotificationListenerService.recentAlerts(5)
        val alertDigest = if (recentAlerts.isEmpty()) {
            "No unread captured notifications."
        } else {
            recentAlerts.joinToString(" | ") { "${it.sender}: ${it.message.take(60)}" }
        }
        val intervalMillis = policy.heartbeatIntervalMinutes.coerceIn(15, 720).toLong() * 60_000L
        val nowMillis = System.currentTimeMillis()

        for (rule in rules) {
            // Do not persist private notification context after the owner session expires.
            if (HeartbeatOwnerSessionPolicy.shouldSkip(
                    OwnerAccessController.isOwnerSessionActive(applicationContext)
                )
            ) {
                NousDeepControlGuard.recordAudit(
                    applicationContext,
                    "HEARTBEAT_CRON",
                    "Scheduled check stopped because the owner session expired",
                    "SKIPPED"
                )
                return Result.success()
            }
            val reservation = HeartbeatOccurrenceStore.reserve(
                context = applicationContext,
                ruleId = rule.id,
                intervalMillis = intervalMillis,
                nowMillis = nowMillis
            )
            if (!reservation.persistenceSucceeded) {
                NousDeepControlGuard.recordAudit(
                    applicationContext,
                    "HEARTBEAT_CRON",
                    "Scheduled occurrence identity could not be durably reserved",
                    "SAVE_FAILED"
                )
                return Result.retry()
            }
            val occurrenceId = reservation.occurrenceId ?: continue
            val draft = buildString {
                append(rule.promptOrReplyTemplate.ifBlank { "Scheduled NOUS check-in" })
                append("\nContext: ")
                append(alertDigest)
            }
            val persisted = NousTriggerEngine.enqueuePendingAction(
                context = applicationContext,
                action = PendingTriggerAction(
                    id = occurrenceId,
                    ruleName = "Scheduled: " + rule.name,
                    summary = "Cron heartbeat triggered (" + policy.heartbeatIntervalMinutes + "m interval)",
                    draftReply = draft
                )
            )
            if (!persisted) {
                val queueFull = NousTriggerEngine.loadPendingActions(applicationContext).size >=
                    NousTriggerEngine.MAX_PENDING_ACTIONS
                NousDeepControlGuard.recordAudit(
                    applicationContext,
                    "HEARTBEAT_CRON",
                    if (queueFull) {
                        "Approval queue is full; existing owner approvals were preserved and this occurrence will retry"
                    } else {
                        "Approval draft could not be durably persisted"
                    },
                    if (queueFull) "QUEUE_FULL" else "SAVE_FAILED"
                )
                return Result.retry()
            }
            if (!HeartbeatOccurrenceStore.markCompleted(applicationContext, rule.id, occurrenceId)) {
                NousDeepControlGuard.recordAudit(
                    applicationContext,
                    "HEARTBEAT_CRON",
                    "Approval draft was queued but its occurrence acknowledgement could not be committed",
                    "SAVE_FAILED"
                )
                return Result.retry()
            }
            NousDeepControlGuard.recordAudit(
                applicationContext,
                "HEARTBEAT_CRON",
                "Queued approval draft for a scheduled rule",
                "QUEUED_FOR_APPROVAL"
            )
        }
        return Result.success()
    }

    companion object {
        internal const val UNIQUE_WORK_NAME = "nous_scheduled_heartbeat_v1"

        fun syncSchedule(context: Context, policy: DeepControlPolicy): Operation {
            val wm = WorkManager.getInstance(context)
            if (!policy.scheduledHeartbeatEnabled) {
                return wm.cancelUniqueWork(UNIQUE_WORK_NAME)
            }
            val interval = policy.heartbeatIntervalMinutes.coerceIn(15, 720).toLong()
            val req = PeriodicWorkRequestBuilder<NousHeartbeatWorker>(interval, TimeUnit.MINUTES)
                .build()
            return wm.enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                req
            )
        }

        fun runImmediateCheck(context: Context) {
            val req = OneTimeWorkRequestBuilder<NousHeartbeatWorker>().build()
            WorkManager.getInstance(context).enqueue(req)
        }
    }
}


internal object HeartbeatOwnerSessionPolicy {
    fun shouldSkip(ownerSessionActive: Boolean): Boolean = !ownerSessionActive
}

internal data class HeartbeatOccurrenceReservation(
    val occurrenceId: String?,
    val persistenceSucceeded: Boolean
)

/**
 * Keeps one stable scheduled occurrence per rule until its queue write is confirmed.
 * A retry after an interval boundary reuses the incomplete occurrence instead of creating
 * a second approval draft. Completion is committed only after the queue is durable.
 */
internal object HeartbeatOccurrenceStore {
    private const val PREFS_NAME = "nous_heartbeat_occurrences_v1"
    private const val KEY_OCCURRENCES_JSON = "occurrences_json"
    private val lock = Any()

    private data class State(
        val intervalMillis: Long,
        val bucket: Long,
        val completed: Boolean
    )

    @Volatile private var confirmedStates: Map<String, State>? = null
    @Volatile private var storageUnreadable = false
    @Volatile internal var commitForTests: ((SharedPreferences.Editor) -> Boolean)? = null

    private fun commit(editor: SharedPreferences.Editor): Boolean =
        commitForTests?.invoke(editor) ?: editor.commit()

    internal fun resetForTests() {
        synchronized(lock) {
            confirmedStates = null
            storageUnreadable = false
            commitForTests = null
        }
    }

    /** Refresh the durable occurrence ledger after a successful external restore transaction. */
    fun reloadConfirmedStateFromStorage(context: Context) {
        synchronized(lock) {
            confirmedStates = null
            storageUnreadable = false
            load(context)
        }
    }

    private fun load(context: Context): Map<String, State> {
        confirmedStates?.let { return it }
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_OCCURRENCES_JSON, "{}").orEmpty()
        val parsed = try {
            val obj = JSONObject(raw)
            val states = mutableMapOf<String, State>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val ruleId = keys.next()
                require(ruleId.isNotBlank()) { "Heartbeat occurrence rule ID is blank." }
                val value = obj.optJSONObject(ruleId)
                    ?: throw IllegalStateException("Heartbeat occurrence entry is malformed.")
                val interval = value.optLong("intervalMillis", 0L)
                val bucket = value.optLong("bucket", -1L)
                require(interval > 0L && bucket >= 0L) { "Heartbeat occurrence metadata is invalid." }
                states[ruleId] = State(
                    intervalMillis = interval,
                    bucket = bucket,
                    completed = value.optBoolean("completed", false)
                )
            }
            states.toMap()
        } catch (_: Exception) {
            // Do not replace a corrupt ledger with an empty one: that could create duplicate approvals.
            storageUnreadable = true
            return emptyMap()
        }
        confirmedStates = parsed
        return parsed
    }

    private fun serialize(states: Map<String, State>): String = JSONObject().apply {
        states.forEach { (ruleId, state) ->
            put(ruleId, JSONObject()
                .put("intervalMillis", state.intervalMillis)
                .put("bucket", state.bucket)
                .put("completed", state.completed))
        }
    }.toString()

    private fun occurrenceId(ruleId: String, state: State): String =
        "sched_${ruleId}_${state.intervalMillis}_${state.bucket}"

    fun reserve(
        context: Context,
        ruleId: String,
        intervalMillis: Long,
        nowMillis: Long
    ): HeartbeatOccurrenceReservation = synchronized(lock) {
        if (intervalMillis <= 0L) return@synchronized HeartbeatOccurrenceReservation(null, false)
        val states = load(context)
        if (storageUnreadable) return@synchronized HeartbeatOccurrenceReservation(null, false)
        val currentBucket = nowMillis / intervalMillis
        val existing = states[ruleId]
        if (existing != null && !existing.completed) {
            return@synchronized HeartbeatOccurrenceReservation(occurrenceId(ruleId, existing), true)
        }
        if (existing != null && existing.completed &&
            existing.intervalMillis == intervalMillis && currentBucket <= existing.bucket
        ) {
            return@synchronized HeartbeatOccurrenceReservation(null, true)
        }

        val next = State(intervalMillis, currentBucket, completed = false)
        val updated = states + (ruleId to next)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val committed = commit(prefs.edit().putString(KEY_OCCURRENCES_JSON, serialize(updated)))
        if (!committed) {
            HeartbeatOccurrenceReservation(null, false)
        } else {
            confirmedStates = updated
            HeartbeatOccurrenceReservation(occurrenceId(ruleId, next), true)
        }
    }

    fun markCompleted(context: Context, ruleId: String, expectedOccurrenceId: String): Boolean =
        synchronized(lock) {
            val states = load(context)
            if (storageUnreadable) return@synchronized false
            val current = states[ruleId] ?: return@synchronized false
            if (occurrenceId(ruleId, current) != expectedOccurrenceId) return@synchronized false
            if (current.completed) return@synchronized true
            val updated = states + (ruleId to current.copy(completed = true))
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val committed = commit(prefs.edit().putString(KEY_OCCURRENCES_JSON, serialize(updated)))
            if (committed) confirmedStates = updated
            committed
        }
}

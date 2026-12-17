package com.aetherai.app.data

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.SecureKeyVault
import org.json.JSONObject
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Operation
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

class NousHeartbeatWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val manualRunId = inputData.getString(KEY_MANUAL_RUN_ID)
            ?.takeIf { it.matches(Regex("[0-9a-fA-F-]{36}")) }
        val manualOwnerSessionId = inputData.getString(KEY_MANUAL_OWNER_SESSION_ID).orEmpty()
        val manualRuleFingerprint = inputData.getString(KEY_MANUAL_RULE_FINGERPRINT)
        val manualPolicyGeneration = inputData.getLong(KEY_MANUAL_POLICY_GENERATION, -1L)
            .takeIf { it >= 0L }
        // Load policy, trigger rules and occurrence state from one restore-consistent view.
        // If a restore journal is active, defer instead of treating its locked policy as disabled.
        var ownerSessionActiveBeforePrivateRuleRead = false
        var ownerSessionIdAtPrivateRuleRead = ""
        val startupState = SecureKeyVault.withSystemRestoreLock {
            if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(applicationContext)) {
                null
            } else {
                val currentPolicy = NousDeepControlGuard.reloadConfirmedPolicyFromStorage(applicationContext)
                // Check the owner session inside the restore-consistent boundary and before
                // refreshing or reading private trigger rules and pending approvals.
                ownerSessionActiveBeforePrivateRuleRead =
                    OwnerAccessController.isOwnerSessionActive(applicationContext)
                val currentOwnerSessionId = OwnerAccessController.currentOwnerSessionId(applicationContext)
                val manualSessionMatches = manualRunId == null ||
                    (manualOwnerSessionId.isNotBlank() && manualOwnerSessionId == currentOwnerSessionId)
                ownerSessionActiveBeforePrivateRuleRead =
                    ownerSessionActiveBeforePrivateRuleRead && manualSessionMatches
                ownerSessionIdAtPrivateRuleRead = if (ownerSessionActiveBeforePrivateRuleRead) {
                    currentOwnerSessionId
                } else {
                    ""
                }
                val currentRules = if (ownerSessionActiveBeforePrivateRuleRead) {
                    NousTriggerEngine.reloadConfirmedSnapshotsFromStorage(applicationContext)
                    HeartbeatOccurrenceStore.reloadConfirmedStateFromStorage(applicationContext)
                    NousTriggerEngine.loadRules(applicationContext)
                } else {
                    emptyList()
                }
                Triple(
                    currentPolicy,
                    currentRules,
                    NousDeepControlGuard.reconciliationGeneration(applicationContext)
                )
            }
        } ?: return Result.retry()
        val policy = startupState.first
        if (!policy.scheduledHeartbeatEnabled && manualRunId == null) {
            return Result.success()
        }
        if (!ownerSessionActiveBeforePrivateRuleRead ||
            !HeartbeatOwnerSessionPolicy.isExpectedSessionActive(
                ownerSessionActive = OwnerAccessController.isOwnerSessionActive(applicationContext),
                currentSessionId = OwnerAccessController.currentOwnerSessionId(applicationContext),
                expectedSessionId = ownerSessionIdAtPrivateRuleRead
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
        val rules = startupState.second
            .filter { it.enabled && it.triggerType.equals("schedule", ignoreCase = true) }
        if (manualRunId != null && (
                manualRuleFingerprint == null ||
                    manualPolicyGeneration == null ||
                    manualPolicyGeneration != startupState.third ||
                    manualRuleFingerprint != NousTriggerEngine.scheduledRuleScopeFingerprint(rules)
            )
        ) {
            NousDeepControlGuard.recordAudit(
                applicationContext,
                "HEARTBEAT_CRON",
                "Owner-requested Run Now was cancelled because its approved rule or policy scope changed; no notification context was read",
                "SCOPE_CHANGED"
            )
            return Result.success()
        }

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
        if (!HeartbeatOwnerSessionPolicy.isExpectedSessionActive(
                ownerSessionActive = OwnerAccessController.isOwnerSessionActive(applicationContext),
                currentSessionId = OwnerAccessController.currentOwnerSessionId(applicationContext),
                expectedSessionId = ownerSessionIdAtPrivateRuleRead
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
            if (!HeartbeatOwnerSessionPolicy.isExpectedSessionActive(
                    ownerSessionActive = OwnerAccessController.isOwnerSessionActive(applicationContext),
                    currentSessionId = OwnerAccessController.currentOwnerSessionId(applicationContext),
                    expectedSessionId = ownerSessionIdAtPrivateRuleRead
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
            if (rule.id.isBlank()) {
                NousDeepControlGuard.recordAudit(
                    applicationContext,
                    "HEARTBEAT_CRON",
                    "A schedule rule with a blank ID was skipped; no occurrence was reserved",
                    "INVALID_RULE_ID"
                )
                continue
            }
            // Pass the canonical source ID to every helper. Each ledger helper applies
            // the same one-time bounded encoding; passing a pre-encoded ID here would hash it
            // a second time and split reservation from acknowledgement for long rule IDs.
            val occurrenceRuleId = rule.id
            val occurrenceId = if (manualRunId != null) {
                // A one-time Run Now request owns a stable unique ID across WorkManager retries,
                // independent of the periodic interval's already-completed occurrence.
                manualOccurrenceId(manualRunId, occurrenceRuleId)
            } else {
                val reservation = HeartbeatOccurrenceStore.reserve(
                    context = applicationContext,
                    ruleId = occurrenceRuleId,
                    intervalMillis = intervalMillis,
                    nowMillis = nowMillis,
                    allowCompletedBucketAdvance = runAttemptCount == 0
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
                reservation.occurrenceId ?: continue
            }
            val draft = buildString {
                append(rule.promptOrReplyTemplate.ifBlank { "Scheduled NOUS check-in" })
                append("\nContext: ")
                append(alertDigest)
            }
            val commitResult = HeartbeatOccurrenceCommitCoordinator.commit(
                context = applicationContext,
                expectedRule = rule,
                occurrenceRuleId = occurrenceRuleId,
                occurrenceId = occurrenceId,
                expectedOwnerSessionId = ownerSessionIdAtPrivateRuleRead,
                expectedIntervalMillis = intervalMillis,
                action = PendingTriggerAction(
                    id = occurrenceId,
                    ruleName = if (manualRunId != null) "Manual: " + rule.name else "Scheduled: " + rule.name,
                    summary = if (manualRunId != null) {
                        "Owner-requested Run Now check"
                    } else {
                        "Cron heartbeat triggered (" + policy.heartbeatIntervalMinutes + "m interval)"
                    },
                    draftReply = draft
                ),
                manualRun = manualRunId != null,
                expectedManualRuleFingerprint = manualRuleFingerprint,
                expectedManualPolicyGeneration = manualPolicyGeneration
            )
            when (commitResult.status) {
                HeartbeatOccurrenceCommitStatus.RESTORE_PENDING,
                HeartbeatOccurrenceCommitStatus.RULE_CHANGED,
                HeartbeatOccurrenceCommitStatus.RESERVATION_STALE -> return Result.retry()

                HeartbeatOccurrenceCommitStatus.OWNER_SESSION_EXPIRED -> {
                    NousDeepControlGuard.recordAudit(
                        applicationContext,
                        "HEARTBEAT_CRON",
                        "Scheduled check stopped because the owner session expired before durable approval publication",
                        "SKIPPED"
                    )
                    return Result.success()
                }

                HeartbeatOccurrenceCommitStatus.POLICY_DISABLED,
                HeartbeatOccurrenceCommitStatus.POLICY_CHANGED -> return Result.success()

                HeartbeatOccurrenceCommitStatus.QUEUE_FAILED -> {
                    NousDeepControlGuard.recordAudit(
                        applicationContext,
                        "HEARTBEAT_CRON",
                        if (commitResult.queueFull) {
                            "Approval queue is full; existing owner approvals were preserved and this occurrence will retry"
                        } else {
                            "Approval draft could not be durably persisted"
                        },
                        if (commitResult.queueFull) "QUEUE_FULL" else "SAVE_FAILED"
                    )
                    return Result.retry()
                }

                HeartbeatOccurrenceCommitStatus.ACKNOWLEDGEMENT_FAILED -> {
                    NousDeepControlGuard.recordAudit(
                        applicationContext,
                        "HEARTBEAT_CRON",
                        "Approval draft was queued or already handled but its occurrence acknowledgement could not be committed",
                        "SAVE_FAILED"
                    )
                    return Result.retry()
                }

                HeartbeatOccurrenceCommitStatus.COMMITTED -> {
                    NousDeepControlGuard.recordAudit(
                        applicationContext,
                        "HEARTBEAT_CRON",
                        if (commitResult.actionStillPending) {
                            if (manualRunId != null) "Queued owner-requested Run Now approval draft"
                            else "Queued approval draft for a scheduled rule"
                        } else {
                            "Occurrence was already handled; no duplicate approval was recreated"
                        },
                        if (commitResult.actionStillPending) "QUEUED_FOR_APPROVAL" else "ALREADY_HANDLED"
                    )
                }
            }
        }
        return Result.success()
    }

    companion object {
        internal const val UNIQUE_WORK_NAME = "nous_scheduled_heartbeat_v1"
        private const val KEY_MANUAL_RUN_ID = "manual_run_id"
        private const val KEY_MANUAL_OWNER_SESSION_ID = "manual_owner_session_id"
        private const val KEY_MANUAL_RULE_FINGERPRINT = "manual_rule_fingerprint"
        private const val KEY_MANUAL_POLICY_GENERATION = "manual_policy_generation"

        internal fun manualOccurrenceId(manualRunId: String, ruleId: String): String {
            require(manualRunId.matches(Regex("[0-9a-fA-F-]{36}")))
            val boundedRuleId = HeartbeatOccurrenceStore.boundedRuleIdentity(ruleId, 160)
                ?: throw IllegalArgumentException("A non-empty schedule rule ID is required.")
            return "manual_${manualRunId}_${boundedRuleId}"
        }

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

        internal fun runImmediateCheck(context: Context): HeartbeatRunNowSubmissionResult {
            if (!OwnerAccessController.isOwnerSessionActive(context)) {
                return HeartbeatRunNowSubmissionResult.OWNER_SESSION_REQUIRED
            }
            // Bind this one-time request to the exact schedule rules and policy generation the
            // owner approved. A delayed retry must not inherit successor rules or policy changes.
            val requestedOwnerSessionId = OwnerAccessController.currentOwnerSessionId(context)
            val approvedScope = SecureKeyVault.withSystemRestoreLock {
                if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(context)) {
                    null
                } else if (!HeartbeatOwnerSessionPolicy.isExpectedSessionActive(
                        ownerSessionActive = OwnerAccessController.isOwnerSessionActive(context),
                        currentSessionId = OwnerAccessController.currentOwnerSessionId(context),
                        expectedSessionId = requestedOwnerSessionId
                    )
                ) {
                    HeartbeatRunNowScopeResult.OWNER_SESSION_REQUIRED
                } else {
                    NousTriggerEngine.reloadConfirmedSnapshotsFromStorage(context)
                    val rules = NousTriggerEngine.loadRules(context)
                        .filter { it.enabled && it.triggerType.equals("schedule", ignoreCase = true) }
                    if (rules.isEmpty()) {
                        return@withSystemRestoreLock HeartbeatRunNowScopeResult.NO_ENABLED_RULES
                    }
                    HeartbeatRunNowScopeResult.READY(
                        NousTriggerEngine.scheduledRuleScopeFingerprint(rules),
                        NousDeepControlGuard.reconciliationGeneration(context)
                    )
                }
            } ?: return HeartbeatRunNowSubmissionResult.RESTORE_PENDING
            if (approvedScope == HeartbeatRunNowScopeResult.NO_ENABLED_RULES) {
                return HeartbeatRunNowSubmissionResult.NO_ENABLED_RULES
            }
            if (approvedScope == HeartbeatRunNowScopeResult.OWNER_SESSION_REQUIRED) {
                return HeartbeatRunNowSubmissionResult.OWNER_SESSION_REQUIRED
            }
            val ready = approvedScope as HeartbeatRunNowScopeResult.READY
            return runCatching {
                val req = OneTimeWorkRequestBuilder<NousHeartbeatWorker>()
                    .setInputData(
                        workDataOf(
                            KEY_MANUAL_RUN_ID to java.util.UUID.randomUUID().toString(),
                            KEY_MANUAL_OWNER_SESSION_ID to requestedOwnerSessionId,
                            KEY_MANUAL_RULE_FINGERPRINT to ready.fingerprint,
                            KEY_MANUAL_POLICY_GENERATION to ready.generation
                        )
                    )
                    .build()
                WorkManager.getInstance(context).enqueue(req)
            }.fold(
                onSuccess = { HeartbeatRunNowSubmissionResult.QUEUED },
                onFailure = { HeartbeatRunNowSubmissionResult.ENQUEUE_FAILED }
            )
        }
    }
}


internal object HeartbeatOwnerSessionPolicy {
    fun shouldSkip(ownerSessionActive: Boolean): Boolean = !ownerSessionActive

    fun isExpectedSessionActive(
        ownerSessionActive: Boolean,
        currentSessionId: String,
        expectedSessionId: String
    ): Boolean = ownerSessionActive && expectedSessionId.isNotBlank() &&
        currentSessionId == expectedSessionId
}

internal enum class HeartbeatRunNowSubmissionResult {
    QUEUED,
    RESTORE_PENDING,
    NO_ENABLED_RULES,
    OWNER_SESSION_REQUIRED,
    ENQUEUE_FAILED
}

private sealed class HeartbeatRunNowScopeResult {
    data class READY(val fingerprint: String, val generation: Long) : HeartbeatRunNowScopeResult()
    data object NO_ENABLED_RULES : HeartbeatRunNowScopeResult()
    data object OWNER_SESSION_REQUIRED : HeartbeatRunNowScopeResult()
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

    private fun restoreConfirmedPreferenceCache(context: Context) {
        val confirmed = confirmedStates ?: return
        // SharedPreferences mutates its process cache before a failed disk commit. Restore the
        // last confirmed ledger before any retry clears and reloads the in-memory snapshot.
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_OCCURRENCES_JSON, serialize(confirmed)).commit()
        }
    }

    internal fun boundedRuleIdentity(ruleId: String, maxLength: Int): String? {
        // Preserve exact stored IDs. Trimming caused distinct restored IDs such as "job" and
        // " job " to share one occurrence/tombstone identity.
        if (ruleId.isBlank() || maxLength < 1) return null
        val canonical = ruleId == ruleId.trim()
        val legacyHashNamespace = "sha256_"
        val encodedNamespace = "rawid_sha256_"
        if (canonical && ruleId.length <= maxLength &&
            !ruleId.startsWith(legacyHashNamespace) &&
            !ruleId.startsWith(encodedNamespace)
        ) return ruleId
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(ruleId.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { byte ->
            (byte.toInt() and 0xff).toString(16).padStart(2, '0')
        }
        // Keep the existing long-ID key format compatible. Reserve both generated prefixes:
        // literal IDs using either prefix are encoded, so they cannot alias a generated key.
        return if (canonical && ruleId.length > maxLength && !ruleId.startsWith(legacyHashNamespace) &&
            !ruleId.startsWith(encodedNamespace)
        ) {
            "sha256_$hex"
        } else {
            "rawid_sha256_$hex"
        }
    }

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

    internal fun incompleteOccurrenceIds(context: Context): Set<String>? = synchronized(lock) {
        val states = load(context)
        if (storageUnreadable) return@synchronized null
        states.filterValues { !it.completed }.map { (ruleId, state) ->
            occurrenceId(ruleId, state)
        }.toSet()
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
        nowMillis: Long,
        allowCompletedBucketAdvance: Boolean = true
    ): HeartbeatOccurrenceReservation = SecureKeyVault.withSystemRestoreLock {
        if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(context)) {
            return@withSystemRestoreLock HeartbeatOccurrenceReservation(null, false)
        }
        synchronized(lock) {
        if (intervalMillis <= 0L) return@synchronized HeartbeatOccurrenceReservation(null, false)
        // Restore can replace the occurrence preference file independently of this worker's
        // process cache. Refresh under the restore-first lock order before reserving.
        confirmedStates = null
        storageUnreadable = false
        val boundedRuleId = boundedRuleIdentity(ruleId, 200)
            ?: return@synchronized HeartbeatOccurrenceReservation(null, false)
        val states = load(context)
        if (storageUnreadable) return@synchronized HeartbeatOccurrenceReservation(null, false)
        val currentBucket = nowMillis / intervalMillis
        val existing = states[boundedRuleId]
        if (existing != null && !existing.completed) {
            return@synchronized HeartbeatOccurrenceReservation(occurrenceId(boundedRuleId, existing), true)
        }
        if (existing != null && existing.completed &&
            (!allowCompletedBucketAdvance ||
                (existing.intervalMillis == intervalMillis && currentBucket <= existing.bucket))
        ) {
            return@synchronized HeartbeatOccurrenceReservation(null, true)
        }

        val next = State(intervalMillis, currentBucket, completed = false)
        val updated = states + (boundedRuleId to next)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val committed = commit(prefs.edit().putString(KEY_OCCURRENCES_JSON, serialize(updated)))
        if (!committed) {
            restoreConfirmedPreferenceCache(context)
            HeartbeatOccurrenceReservation(null, false)
        } else {
            confirmedStates = updated
            HeartbeatOccurrenceReservation(occurrenceId(boundedRuleId, next), true)
        }
        }
    }

    fun isCurrentOccurrence(context: Context, ruleId: String, expectedOccurrenceId: String): Boolean =
        synchronized(lock) {
            val boundedRuleId = boundedRuleIdentity(ruleId, 200) ?: return@synchronized false
            val states = load(context)
            if (storageUnreadable) return@synchronized false
            val current = states[boundedRuleId] ?: return@synchronized false
            occurrenceId(boundedRuleId, current) == expectedOccurrenceId
        }

    fun markCompleted(context: Context, ruleId: String, expectedOccurrenceId: String): Boolean =
        synchronized(lock) {
            val boundedRuleId = boundedRuleIdentity(ruleId, 200) ?: return@synchronized false
            val states = load(context)
            if (storageUnreadable) return@synchronized false
            val current = states[boundedRuleId] ?: return@synchronized false
            if (occurrenceId(boundedRuleId, current) != expectedOccurrenceId) return@synchronized false
            if (current.completed) return@synchronized true
            val updated = states + (boundedRuleId to current.copy(completed = true))
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val committed = commit(prefs.edit().putString(KEY_OCCURRENCES_JSON, serialize(updated)))
            if (committed) {
                confirmedStates = updated
            } else {
                restoreConfirmedPreferenceCache(context)
            }
            committed
        }
}


internal enum class HeartbeatOccurrenceCommitStatus {
    COMMITTED,
    RESTORE_PENDING,
    OWNER_SESSION_EXPIRED,
    POLICY_DISABLED,
    POLICY_CHANGED,
    RULE_CHANGED,
    RESERVATION_STALE,
    QUEUE_FAILED,
    ACKNOWLEDGEMENT_FAILED
}

internal data class HeartbeatOccurrenceCommitResult(
    val status: HeartbeatOccurrenceCommitStatus,
    val actionStillPending: Boolean = false,
    val queueFull: Boolean = false
)

/**
 * Serializes the two durable writes that form a heartbeat delivery with restore rollback.
 * The restore snapshot contains both preference files; this shared lock prevents a rollback
 * from landing between the trigger queue/tombstone commit and the occurrence acknowledgement.
 */
internal object HeartbeatOccurrenceCommitCoordinator {
    fun commit(
        context: Context,
        expectedRule: NousTriggerRule,
        occurrenceRuleId: String,
        occurrenceId: String,
        expectedOwnerSessionId: String,
        expectedIntervalMillis: Long,
        action: PendingTriggerAction,
        manualRun: Boolean,
        expectedManualRuleFingerprint: String?,
        expectedManualPolicyGeneration: Long?
    ): HeartbeatOccurrenceCommitResult = SecureKeyVault.withSystemRestoreLock {
        if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(context)) {
            return@withSystemRestoreLock HeartbeatOccurrenceCommitResult(
                HeartbeatOccurrenceCommitStatus.RESTORE_PENDING
            )
        }
        if (!HeartbeatOwnerSessionPolicy.isExpectedSessionActive(
                ownerSessionActive = OwnerAccessController.isOwnerSessionActive(context),
                currentSessionId = OwnerAccessController.currentOwnerSessionId(context),
                expectedSessionId = expectedOwnerSessionId
            )
        ) {
            return@withSystemRestoreLock HeartbeatOccurrenceCommitResult(
                HeartbeatOccurrenceCommitStatus.OWNER_SESSION_EXPIRED
            )
        }

        // Serialize the final rule validation and queue publication with rule edits.
        // A pause/delete cannot slip between the last validation and durable approval enqueue.
        NousTriggerEngine.withRulesLock {
            // Recovery may have replaced either preference file while this worker was preparing a draft.
            NousTriggerEngine.reloadConfirmedSnapshotsFromStorage(context)
            HeartbeatOccurrenceStore.reloadConfirmedStateFromStorage(context)
            val currentPolicy = NousDeepControlGuard.reloadConfirmedPolicyFromStorage(context)
            val currentRules = NousTriggerEngine.loadRules(context)
            val currentRule = currentRules.firstOrNull { it.id == expectedRule.id }
            if (manualRun && (
                    expectedManualRuleFingerprint == null ||
                        expectedManualPolicyGeneration == null ||
                        NousDeepControlGuard.reconciliationGeneration(context) != expectedManualPolicyGeneration ||
                        NousTriggerEngine.scheduledRuleScopeFingerprint(currentRules) != expectedManualRuleFingerprint
                )
            ) {
                return@withRulesLock HeartbeatOccurrenceCommitResult(
                    HeartbeatOccurrenceCommitStatus.RULE_CHANGED
                )
            }
            if (currentRule != expectedRule || !currentRule.enabled ||
                !currentRule.triggerType.equals("schedule", ignoreCase = true)
            ) {
                return@withRulesLock HeartbeatOccurrenceCommitResult(
                    HeartbeatOccurrenceCommitStatus.RULE_CHANGED
                )
            }
            if (!manualRun && !currentPolicy.scheduledHeartbeatEnabled) {
                return@withRulesLock HeartbeatOccurrenceCommitResult(
                    HeartbeatOccurrenceCommitStatus.POLICY_DISABLED
                )
            }
            if (!manualRun && !heartbeatPolicyIntervalMatches(currentPolicy, expectedIntervalMillis)) {
                return@withRulesLock HeartbeatOccurrenceCommitResult(
                    HeartbeatOccurrenceCommitStatus.POLICY_CHANGED
                )
            }
            if (!manualRun && !HeartbeatOccurrenceStore.isCurrentOccurrence(
                    context,
                    occurrenceRuleId,
                    occurrenceId
                )
            ) {
                return@withRulesLock HeartbeatOccurrenceCommitResult(
                    HeartbeatOccurrenceCommitStatus.RESERVATION_STALE
                )
            }
            
            val persisted = NousTriggerEngine.enqueuePendingActionForOccurrence(
                context = context,
                action = action,
                occurrenceId = occurrenceId,
                expectedOwnerSessionId = expectedOwnerSessionId
            )
            if (!persisted) {
                val queueFull = NousTriggerEngine.loadPendingActions(context).size >=
                    NousTriggerEngine.MAX_PENDING_ACTIONS
                return@withRulesLock HeartbeatOccurrenceCommitResult(
                    HeartbeatOccurrenceCommitStatus.QUEUE_FAILED,
                    queueFull = queueFull
                )
            }
            val actionStillPending = NousTriggerEngine.loadPendingActions(context)
                .any { it.id == occurrenceId }
            if (!manualRun && !HeartbeatOccurrenceStore.markCompleted(
                    context,
                    occurrenceRuleId,
                    occurrenceId
                )
            ) {
                return@withRulesLock HeartbeatOccurrenceCommitResult(
                    HeartbeatOccurrenceCommitStatus.ACKNOWLEDGEMENT_FAILED,
                    actionStillPending = actionStillPending
                )
            }
            HeartbeatOccurrenceCommitResult(
                HeartbeatOccurrenceCommitStatus.COMMITTED,
                actionStillPending = actionStillPending
            )
        }
    }
}



internal fun heartbeatPolicyIntervalMatches(policy: DeepControlPolicy, expectedIntervalMillis: Long): Boolean {
    val currentIntervalMillis = policy.heartbeatIntervalMinutes.coerceIn(15, 720).toLong() * 60_000L
    return policy.scheduledHeartbeatEnabled && expectedIntervalMillis > 0L &&
        currentIntervalMillis == expectedIntervalMillis
}

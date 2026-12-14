package com.aetherai.app.agent

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.aetherai.app.data.DeepControlPolicy
import com.aetherai.app.data.NousBackgroundLifecycleCoordinator
import com.aetherai.app.data.NousDeepControlGuard
import com.aetherai.app.data.NousHeartbeatWorker
import org.json.JSONArray
import org.json.JSONObject
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Debug-only probe service running in the app's main process. A host-side emulator script
 * starts it through adb, force-stops the complete package, then starts a new app process to
 * verify durable replay prevention. It is never included in release manifests/APKs.
 */
class AgentCrashProbeService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var journalScope: CoroutineScope? = null
    private var journal: DataStoreAgentActionIdempotencyJournal? = null
    private var activeRunId: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val runId = intent?.getStringExtra(KEY_RUN_ID).orEmpty()
        val action = intent?.getStringExtra(KEY_ACTION).orEmpty()
        serviceScope.launch {
            val result = runCatching {
                require(runId.matches(Regex("[0-9a-fA-F-]{36}")))
                when (action) {
                    ACTION_FIRST_DISPATCH -> executeProbe(runId, replay = false)
                    ACTION_REPLAY_AFTER_RESTART -> executeProbe(runId, replay = true)
                    ACTION_SCHEDULER_PREPARE -> prepareSchedulerRecovery(runId)
                    ACTION_SCHEDULER_VERIFY -> verifySchedulerRecovery(runId)
                    ACTION_CLEANUP -> cleanup(runId)
                    else -> error("Unknown process-death probe action.")
                }
            }.getOrElse { error ->
                mapOf("status" to "ERROR", "error" to error.javaClass.simpleName)
            }
            val resultAction = action.takeIf {
                it == ACTION_FIRST_DISPATCH || it == ACTION_REPLAY_AFTER_RESTART ||
                    it == ACTION_SCHEDULER_PREPARE || it == ACTION_SCHEDULER_VERIFY || it == ACTION_CLEANUP
            } ?: "invalid"
            writeResult(runId, resultAction, result)
            stopSelf(startId)
        }
        return START_NOT_STICKY
    }

    private suspend fun executeProbe(runId: String, replay: Boolean): Map<String, String> {
        val actionJournal = journalFor(runId)
        val approvals = AgentApprovalGrantManager({ it == OWNER })
        val registry = AgentToolRegistry(
            guestSessionManager = GuestSessionManager(),
            approvalGrantManager = approvals,
            idempotencyJournal = actionJournal,
            isOwnerSessionActive = { it == OWNER }
        )
        registry.register(
            AgentToolSpec(
                name = TOOL_NAME,
                description = "Debug-only process-death recovery probe.",
                argumentTypes = mapOf("path" to AgentArgumentType.STRING, "content" to AgentArgumentType.STRING),
                requiredArguments = setOf("path", "content"),
                risk = AgentActionRisk.LOCAL_WRITE,
                availability = AgentToolAvailability.AVAILABLE,
                targetArgument = "path",
                cost = CapabilityCost.FREE
            ),
            AgentToolHandler {
                val count = incrementSideEffectCount(runId)
                AgentToolResult(
                    AgentToolResultStatus.SUCCEEDED,
                    "Debug probe handler returned.",
                    output = mapOf("counter" to count)
                )
            }
        )
        val arguments = mapOf(
            "path" to "process-death-probe/$runId",
            "content" to "instrumentation-test-payload"
        )
        val request = registry.createApprovalRequest(
            TOOL_NAME, arguments, TASK_ID, STEP_ID, OWNER, "Exercise process-death recovery."
        ) ?: error("Probe approval request could not be created.")
        val grant = approvals.issueAfterOwnerConfirmation(request, OWNER)
        val result = registry.execute(
            name = TOOL_NAME,
            arguments = arguments,
            ownerSessionId = OWNER,
            taskId = TASK_ID,
            stepId = STEP_ID,
            approvalGrant = grant,
            intent = "Exercise process-death recovery."
        )
        val latest = actionJournal.findLatestForStep(TASK_ID, STEP_ID)
        val review = registry.listActionsRequiringOwnerReview()
        return mapOf(
            "status" to result.status.name,
            "state" to latest?.state?.name.orEmpty(),
            "handler_count" to readSideEffectCount(runId).toString(),
            "review_count" to review.size.toString(),
            "replay" to replay.toString()
        )
    }

    /**
     * Persist a heartbeat policy without touching WorkManager. The host then force-stops the
     * entire package; NousApplication must reconcile this durable pending marker on next start.
     */
    private fun prepareSchedulerRecovery(runId: String): Map<String, String> {
        val preferences = getSharedPreferences(PROBE_PREFERENCES, MODE_PRIVATE)
        val app = application as? com.aetherai.app.NousApplication
            ?: error("NOUS startup reconciliation state is unavailable.")
        val startupDeadline = System.currentTimeMillis() + SCHEDULER_RECOVERY_TIMEOUT_MILLIS
        while (System.currentTimeMillis() < startupDeadline &&
            (!app.startupReconciliationCompleted || NousDeepControlGuard.isReconciliationPending(applicationContext))
        ) {
            Thread.sleep(250)
        }
        check(app.startupReconciliationCompleted &&
            !NousDeepControlGuard.isReconciliationPending(applicationContext)
        ) {
            "The app's initial scheduler reconciliation must finish before preparing the process-death policy."
        }

        val originalPolicy = NousDeepControlGuard.reloadConfirmedPolicyFromStorage(applicationContext)
        val baselineWork = WorkManager.getInstance(applicationContext)
            .getWorkInfosForUniqueWork(NousHeartbeatWorker.UNIQUE_WORK_NAME)
            .get(10, TimeUnit.SECONDS)
        val baselineIsScheduled = baselineWork.any {
            it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING
        }
        check(baselineIsScheduled == originalPolicy.scheduledHeartbeatEnabled) {
            "The startup scheduler does not match the confirmed owner policy; refusing to start the probe."
        }

        val snapshot = JSONObject().apply {
            put("accessibilityUiEnabled", originalPolicy.accessibilityUiEnabled)
            put("requirePerActionConfirm", originalPolicy.requirePerActionConfirm)
            put("allowedPackages", JSONArray(originalPolicy.allowedPackages))
            put("blockedPackages", JSONArray(originalPolicy.blockedPackages))
            put("scheduledHeartbeatEnabled", originalPolicy.scheduledHeartbeatEnabled)
            put("heartbeatIntervalMinutes", originalPolicy.heartbeatIntervalMinutes)
            put("assistantLockScreenAllowed", originalPolicy.assistantLockScreenAllowed)
            put("mediaControlEnabled", originalPolicy.mediaControlEnabled)
            put("armedUntilMillis", originalPolicy.armedUntilMillis)
        }.toString()
        check(preferences.edit().putString(POLICY_SNAPSHOT_PREFIX + runId, snapshot).commit()) {
            "Original scheduler policy snapshot could not be persisted."
        }

        val testPolicy = originalPolicy.copy(
            scheduledHeartbeatEnabled = true,
            heartbeatIntervalMinutes = 15
        )
        val generation = try {
            NousDeepControlGuard.persistPolicyForReconciliation(applicationContext, testPolicy)
                ?: error("Scheduler policy and pending marker could not be committed.")
        } catch (error: Exception) {
            val restored = runCatching { restoreOriginalPolicySnapshot(runId) }.getOrDefault(false)
            if (!restored) {
                throw IllegalStateException(
                    "Test policy persistence failed and the original scheduler snapshot was retained for cleanup.",
                    error
                )
            }
            throw error
        }

        try {
            // Persist PENDING first, then cancel the old schedule. If cancellation or the
            // generation check fails, restore the original policy before returning an error.
            WorkManager.getInstance(applicationContext)
                .cancelUniqueWork(NousHeartbeatWorker.UNIQUE_WORK_NAME)
                .result.get(10, TimeUnit.SECONDS)
            check(NousDeepControlGuard.reconciliationGeneration(applicationContext) == generation &&
                NousDeepControlGuard.isReconciliationPending(applicationContext)
            ) {
                "Scheduler probe pending generation changed before the host force-stop."
            }
        } catch (error: Exception) {
            val restored = runCatching { restoreOriginalPolicySnapshot(runId) }.getOrDefault(false)
            if (!restored) {
                throw IllegalStateException(
                    "Scheduler probe preparation failed and the original policy snapshot was retained for cleanup.",
                    error
                )
            }
            throw error
        }
        return mapOf(
            "status" to "PENDING",
            "pending" to "true",
            "generation" to generation.toString()
        )
    }

    /**
     * Restores the owner policy through the same ordered reconciliation queue as normal
     * settings changes. The snapshot is removed only after the matching generation is applied.
     */
    private fun restoreOriginalPolicySnapshot(runId: String): Boolean {
        val preferences = getSharedPreferences(PROBE_PREFERENCES, MODE_PRIVATE)
        val key = POLICY_SNAPSHOT_PREFIX + runId
        val snapshot = preferences.getString(key, null) ?: return false
        val originalPolicy = parsePolicySnapshot(snapshot)
        val generation = NousDeepControlGuard.persistPolicyForReconciliation(
            applicationContext,
            originalPolicy
        ) ?: return false

        val completed = CountDownLatch(1)
        var reconciled = false
        NousBackgroundLifecycleCoordinator.reconcileAsync(
            applicationContext,
            originalPolicy,
            generation
        ) { success ->
            reconciled = success
            completed.countDown()
        }
        if (!completed.await(SCHEDULER_RESTORE_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)) return false
        if (!reconciled ||
            NousDeepControlGuard.isReconciliationPending(applicationContext) ||
            NousDeepControlGuard.reconciliationGeneration(applicationContext) != generation
        ) return false
        return preferences.edit().remove(key).commit()
    }

    /**
     * Runs in the relaunched process. Verification is always followed by restoration of the
     * original owner policy, including when a verification assertion fails. The snapshot stays
     * durable until restoration and scheduler acknowledgement both succeed.
     */
    private fun verifySchedulerRecovery(runId: String): Map<String, String> {
        var verificationResult: Map<String, String>? = null
        var verificationFailure: Throwable? = null
        try {
            val deadline = System.currentTimeMillis() + SCHEDULER_RECOVERY_TIMEOUT_MILLIS
            var workState: WorkInfo.State? = null
            while (System.currentTimeMillis() < deadline) {
                val pending = NousDeepControlGuard.isReconciliationPending(applicationContext)
                val work = WorkManager.getInstance(applicationContext)
                    .getWorkInfosForUniqueWork(NousHeartbeatWorker.UNIQUE_WORK_NAME)
                    .get(10, TimeUnit.SECONDS)
                workState = work.firstOrNull {
                    it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING
                }?.state
                if (!pending && workState != null) break
                Thread.sleep(250)
            }
            check(!NousDeepControlGuard.isReconciliationPending(applicationContext)) {
                "Application startup did not clear the durable scheduler reconciliation marker."
            }
            check(workState != null) {
                "Application startup did not recreate the unique periodic heartbeat work."
            }
            val recoveredPolicy = NousDeepControlGuard.reloadConfirmedPolicyFromStorage(applicationContext)
            check(recoveredPolicy.scheduledHeartbeatEnabled && recoveredPolicy.heartbeatIntervalMinutes == 15) {
                "Application startup did not load the persisted enabled 15-minute heartbeat policy."
            }
            verificationResult = mapOf(
                "status" to "SUCCEEDED",
                "pending" to "false",
                "policy_enabled" to recoveredPolicy.scheduledHeartbeatEnabled.toString(),
                "interval_minutes" to recoveredPolicy.heartbeatIntervalMinutes.toString(),
                "work_state" to workState?.name.orEmpty()
            )
        } catch (error: Exception) {
            verificationFailure = error
        }

        check(restoreOriginalPolicySnapshot(runId)) {
            "The original scheduler policy could not be restored; its durable snapshot was retained for cleanup."
        }
        verificationFailure?.let {
            throw IllegalStateException("Scheduler process-death verification failed; original policy was restored.", it)
        }
        return checkNotNull(verificationResult)
    }

    private fun parsePolicySnapshot(raw: String): DeepControlPolicy {
        val json = JSONObject(raw)
        fun stringList(key: String): List<String> {
            val array = json.optJSONArray(key) ?: JSONArray()
            return (0 until array.length()).map { array.optString(it) }.filter { it.isNotBlank() }
        }
        return DeepControlPolicy(
            accessibilityUiEnabled = json.optBoolean("accessibilityUiEnabled", false),
            requirePerActionConfirm = json.optBoolean("requirePerActionConfirm", true),
            allowedPackages = stringList("allowedPackages"),
            blockedPackages = stringList("blockedPackages"),
            scheduledHeartbeatEnabled = json.optBoolean("scheduledHeartbeatEnabled", false),
            heartbeatIntervalMinutes = json.optInt("heartbeatIntervalMinutes", 60).coerceIn(15, 720),
            assistantLockScreenAllowed = json.optBoolean("assistantLockScreenAllowed", false),
            mediaControlEnabled = json.optBoolean("mediaControlEnabled", false),
            armedUntilMillis = json.optLong("armedUntilMillis", 0L)
        )
    }

    private fun journalFor(runId: String): DataStoreAgentActionIdempotencyJournal {
        if (activeRunId == runId && journal != null) return journal!!
        require(activeRunId == null || activeRunId == runId) { "A different process-death probe is already active." }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        journalScope = scope
        activeRunId = runId
        val storage = FileStorage(
            serializer = AgentActionJournalSerializer(SecureAgentActionJournalCipher(applicationContext)),
            produceFile = { journalFile(runId) }
        )
        val store: DataStore<AgentActionJournalSnapshot> =
            DataStore.Builder(storage, scope.coroutineContext).build()
        return DataStoreAgentActionIdempotencyJournal(store).also { journal = it }
    }

    private fun incrementSideEffectCount(runId: String): Int {
        val file = counterFile(runId)
        val next = (file.takeIf { it.isFile }?.readText()?.toIntOrNull() ?: 0) + 1
        file.writeText(next.toString())
        return next
    }

    private fun readSideEffectCount(runId: String): Int =
        counterFile(runId).takeIf { it.isFile }?.readText()?.toIntOrNull() ?: 0

    private suspend fun cleanup(runId: String): Map<String, String> {
        val preferences = getSharedPreferences(PROBE_PREFERENCES, MODE_PRIVATE)
        if (preferences.contains(POLICY_SNAPSHOT_PREFIX + runId)) {
            check(restoreOriginalPolicySnapshot(runId)) {
                "The scheduler probe's original policy could not be restored; its snapshot was retained."
            }
        }
        if (activeRunId == runId) {
            journalScope?.coroutineContext?.get(Job)?.cancelAndJoin()
            journalScope = null
            journal = null
            activeRunId = null
        }
        journalFile(runId).delete()
        counterFile(runId).delete()
        return mapOf("status" to "CLEANED", "scheduler_restored" to "true")
    }

    private fun writeResult(runId: String, action: String, values: Map<String, String>) {
        if (!runId.matches(Regex("[0-9a-fA-F-]{36}")) || !action.matches(Regex("[a-z_]{1,24}"))) return
        resultFile(runId, action).writeText(values.entries.joinToString("\n") { "${it.key}=${it.value}" } + "\n")
    }

    private fun journalFile(runId: String) =
        File(noBackupFilesDir, "agent_process_death_probe_$runId.json")

    private fun counterFile(runId: String) =
        File(noBackupFilesDir, "agent_process_death_probe_$runId.count")

    private fun resultFile(runId: String, action: String) =
        File(noBackupFilesDir, "agent_process_death_probe_${runId}_$action.result")

    override fun onDestroy() {
        journalScope?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_FIRST_DISPATCH = "first"
        const val ACTION_REPLAY_AFTER_RESTART = "replay"
        const val ACTION_CLEANUP = "cleanup"
        const val ACTION_SCHEDULER_PREPARE = "schedule_prepare"
        const val ACTION_SCHEDULER_VERIFY = "schedule_verify"
        const val KEY_ACTION = "probe_action"
        private const val PROBE_PREFERENCES = "agent_process_death_probe"
        private const val POLICY_SNAPSHOT_PREFIX = "scheduler_policy_snapshot_"
        private const val SCHEDULER_RECOVERY_TIMEOUT_MILLIS = 45_000L
        private const val SCHEDULER_RESTORE_TIMEOUT_MILLIS = 60_000L
        const val KEY_RUN_ID = "run_id"
        private const val OWNER = "instrumentation-owner"
        private const val TASK_ID = "task-process-death-probe"
        private const val STEP_ID = "step-side-effect"
        private const val TOOL_NAME = "probe.side_effect"
    }
}

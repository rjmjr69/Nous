package com.aetherai.app.agent

import android.app.Service
import android.content.Intent
import android.os.IBinder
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
        if (!noBackupFilesDir.isDirectory && !noBackupFilesDir.mkdirs()) {
            android.util.Log.e("AgentCrashProbeService", "Unable to create debug probe no-backup directory.")
            stopSelf(startId)
            return START_NOT_STICKY
        }
        serviceScope.launch {
            val result = runCatching {
                require(runId.matches(Regex("[0-9a-fA-F-]{36}")))
                when (action) {
                    ACTION_FIRST_DISPATCH -> executeProbe(runId, replay = false)
                    ACTION_REPLAY_AFTER_RESTART -> executeProbe(runId, replay = true)
                    ACTION_CLEANUP -> cleanup(runId)
                    else -> error("Unknown process-death probe action.")
                }
            }.getOrElse { error ->
                mapOf("status" to "ERROR", "error" to error.javaClass.simpleName)
            }
            val resultAction = action.takeIf {
                it == ACTION_FIRST_DISPATCH || it == ACTION_REPLAY_AFTER_RESTART || it == ACTION_CLEANUP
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
        require(activeRunId == runId)
        journalScope?.coroutineContext?.get(Job)?.cancelAndJoin()
        journalScope = null
        journal = null
        activeRunId = null
        journalFile(runId).delete()
        counterFile(runId).delete()
        return mapOf("status" to "CLEANED")
    }

    private fun writeResult(runId: String, action: String, values: Map<String, String>) {
        if (!runId.matches(Regex("[0-9a-fA-F-]{36}")) || !action.matches(Regex("[a-z]{1,16}"))) return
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
        const val KEY_ACTION = "probe_action"
        const val KEY_RUN_ID = "run_id"
        private const val OWNER = "instrumentation-owner"
        private const val TASK_ID = "task-process-death-probe"
        private const val STEP_ID = "step-side-effect"
        private const val TOOL_NAME = "probe.side_effect"
    }
}

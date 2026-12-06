from pathlib import Path
import sys

root = Path(sys.argv[1])
runtime_path = root / "app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt"
screen_path = root / "app/src/main/java/com/aetherai/app/agent/AgentTasksScreen.kt"
activity_path = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
gradle_path = root / "app/build.gradle.kts"
job_store_path = root / "app/src/main/java/com/aetherai/app/agent/AgentJobStore.kt"
job_tests_path = root / "app/src/test/java/com/aetherai/app/agent/AgentJobStoreTest.kt"
runtime, screen, activity, gradle, job_store, job_tests = runtime_path.read_text(), screen_path.read_text(), activity_path.read_text(), gradle_path.read_text(), job_store_path.read_text(), job_tests_path.read_text()

if "versionCode = 270" in gradle and 'versionName = "1.10.224"' in gradle:
    gradle = gradle.replace("versionCode = 270", "versionCode = 272", 1)
    gradle = gradle.replace('versionName = "1.10.224"', 'versionName = "1.10.226"', 1)
elif "versionCode = 272" not in gradle or 'versionName = "1.10.226"' not in gradle:
    raise SystemExit("Unexpected Build272 version stamp; refusing to patch.")

old_ctor = """    private val checkpointStore: AgentTaskCheckpointStore,
    private val recoveryGuard: AgentTaskRecoveryGuard
) {"""
new_ctor = """    private val checkpointStore: AgentTaskCheckpointStore,
    private val recoveryGuard: AgentTaskRecoveryGuard,
    private val appContext: Context,
    private val jobStore: AgentJobStore,
    private val jobRecoveryGuard: AgentJobRecoveryGuard
) {"""
if old_ctor in runtime:
    runtime = runtime.replace(old_ctor, new_ctor, 1)
elif new_ctor not in runtime:
    raise SystemExit("Unexpected NousAgentToolRuntime constructor.")

runtime_methods = """
    /** Owner-only task inbox. WorkManager wakes the inbox; it never executes a model or tool. */
    fun listOwnerJobs(): List<AgentJobRecord> {
        if (!hasOwnerTaskAccess()) return emptyList()
        jobRecoveryGuard.recoverOnce(jobStore)
        val pending = jobStore.list().filter {
            it.status in setOf(AgentJobStatus.QUEUED, AgentJobStatus.SCHEDULED, AgentJobStatus.WAITING_FOR_OWNER)
        }
        pending.forEach { job ->
            jobStore.transition(
                job.jobId, AgentJobStatus.READY_FOR_OWNER,
                "Ready for explicit foreground owner review; no model or tool was executed."
            )
        }
        return jobStore.list()
    }

    /** Creates an encrypted inbox record and schedules only a bounded wake-up for owner review. */
    fun queueTaskForOwnerReview(goal: String): AgentJobRecord? {
        if (!hasOwnerTaskAccess() || goal.isBlank() || goal.length > 4_000) return null
        val job = jobStore.enqueue(goal)
        return try {
            AgentJobScheduler.enqueue(appContext, job.jobId)
            listOwnerJobs().firstOrNull { it.jobId == job.jobId }
        } catch (_: Exception) {
            jobStore.transition(job.jobId, AgentJobStatus.FAILED, "The owner-review wake-up could not be scheduled.")
            null
        }
    }

    /** Cancellation affects only the queued review record; no model/tool execution is stopped or replayed. */
    fun cancelOwnerJob(jobId: String): Boolean {
        if (!hasOwnerTaskAccess() || jobId.isBlank() || jobId.length > 128) return false
        val job = jobStore.get(jobId) ?: return false
        if (job.status in setOf(
                AgentJobStatus.COMPLETED, AgentJobStatus.PARTIALLY_COMPLETED,
                AgentJobStatus.FAILED, AgentJobStatus.CANCELLED
            )
        ) return false
        val changed = jobStore.transition(jobId, AgentJobStatus.CANCELLED, "Cancelled by the owner from the task inbox.")
        if (changed) AgentJobScheduler.cancel(appContext, jobId)
        return changed
    }

    /** Removes only terminal inbox records. */
    fun removeOwnerJob(jobId: String): Boolean {
        if (!hasOwnerTaskAccess() || jobId.isBlank() || jobId.length > 128) return false
        return jobStore.deleteTerminal(jobId)
    }

"""
anchor = "    private fun hasOwnerTaskAccess(): Boolean ="
if "fun listOwnerJobs(): List<AgentJobRecord>" not in runtime:
    if anchor not in runtime: raise SystemExit("Could not find runtime owner access anchor.")
    runtime = runtime.replace(anchor, runtime_methods + anchor, 1)

old_create = """                checkpointStore, processRecoveryGuard
            )"""
new_create = """                checkpointStore, processRecoveryGuard, appContext, AgentJobStore.create(appContext), processJobRecoveryGuard
            )"""
if old_create in runtime:
    runtime = runtime.replace(old_create, new_create, 1)
elif new_create not in runtime:
    raise SystemExit("Could not find runtime factory construction anchor.")

old_job_guard = "        private val processRecoveryGuard = AgentTaskRecoveryGuard()\n"
new_job_guard = old_job_guard + "        private val processJobRecoveryGuard = AgentJobRecoveryGuard()\n"
if old_job_guard in runtime:
    runtime = runtime.replace(old_job_guard, new_job_guard, 1)
elif "private val processJobRecoveryGuard = AgentJobRecoveryGuard()" not in runtime:
    raise SystemExit("Could not find process recovery guard companion anchor.")

screen_imports = {
    "import androidx.compose.foundation.layout.fillMaxWidth\n": "import androidx.compose.foundation.layout.fillMaxWidth\nimport androidx.compose.foundation.layout.heightIn\n",
    "import androidx.compose.material3.Card\n": "import androidx.compose.material3.Button\nimport androidx.compose.material3.Card\n",
    "import androidx.compose.material3.OutlinedButton\n": "import androidx.compose.material3.OutlinedButton\nimport androidx.compose.material3.OutlinedTextField\n",
    "import androidx.compose.runtime.Composable\n": "import androidx.compose.runtime.Composable\nimport androidx.compose.runtime.getValue\nimport androidx.compose.runtime.mutableStateOf\nimport androidx.compose.runtime.remember\nimport androidx.compose.runtime.rememberCoroutineScope\nimport androidx.compose.runtime.setValue\n",
    "import java.text.DateFormat\n": "import kotlinx.coroutines.launch\nimport java.text.DateFormat\n"
}
for old, new in screen_imports.items():
    if old in screen: screen = screen.replace(old, new, 1)
    elif new not in screen: raise SystemExit("Missing expected AgentTasksScreen import: " + old.strip())

old_signature = """    errorMessage: String? = null,
    onDismiss: (String) -> Unit
) {"""
new_signature = """    errorMessage: String? = null,
    jobs: List<AgentJobRecord> = emptyList(),
    onDismiss: (String) -> Unit,
    onQueue: suspend (String) -> Boolean = { false },
    onCancelJob: suspend (String) -> Boolean = { false },
    onDeleteJob: suspend (String) -> Boolean = { false },
    onUseGoal: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var newGoal by remember { mutableStateOf("") }
    var queueBusy by remember { mutableStateOf(false) }
    var inboxFeedback by remember { mutableStateOf<String?>(null) }"""
if old_signature in screen:
    screen = screen.replace(old_signature, new_signature, 1)
elif "onQueue: suspend (String) -> Boolean" not in screen:
    raise SystemExit("Unexpected AgentTasksScreen signature.")

form_anchor = """        when {
            loading -> Text("Loading task history…", style = MaterialTheme.typography.bodyMedium)"""
form = """        Text("Task inbox", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text(
            "Queue a request for later owner review. Background work only wakes this inbox; NOUS does not run a model or tools automatically. Review in chat only fills the composer; it never sends automatically.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = newGoal,
            onValueChange = { newGoal = it.take(4_000) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Task to review") },
            minLines = 2,
            maxLines = 4
        )
        Button(
            onClick = {
                val requestedGoal = newGoal.trim()
                scope.launch {
                    queueBusy = true
                    inboxFeedback = null
                    val saved = try { onQueue(requestedGoal) } catch (_: Exception) { false }
                    queueBusy = false
                    if (saved) {
                        newGoal = ""
                        inboxFeedback = "Added to your task inbox. Open it when you're ready to review."
                    } else {
                        inboxFeedback = "The task could not be queued. Your request was not executed."
                    }
                }
            },
            enabled = !queueBusy && newGoal.isNotBlank() && newGoal.trim().length <= 4_000
        ) { Text(if (queueBusy) "Adding…" else "Add to task inbox") }
        inboxFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
        if (jobs.isNotEmpty()) {
            Text("Queued requests (${jobs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(jobs, key = { it.jobId }) { job ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(job.goal, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                            Text(job.status.displayLabel(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(job.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                if (job.status in setOf(AgentJobStatus.READY_FOR_OWNER, AgentJobStatus.WAITING_FOR_OWNER, AgentJobStatus.NEEDS_REVIEW)) {
                                    OutlinedButton(onClick = { onUseGoal(job.goal) }) { Text("Review in chat") }
                                }
                                if (job.status in setOf(
                                        AgentJobStatus.QUEUED, AgentJobStatus.SCHEDULED, AgentJobStatus.WAITING_FOR_OWNER,
                                        AgentJobStatus.READY_FOR_OWNER, AgentJobStatus.PAUSED, AgentJobStatus.NEEDS_REVIEW
                                    )
                                ) {
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            val cancelled = try { onCancelJob(job.jobId) } catch (_: Exception) { false }
                                            inboxFeedback = if (cancelled) "Task request cancelled." else "The task request could not be cancelled."
                                        }
                                    }) { Text("Cancel") }
                                } else if (job.status in setOf(
                                        AgentJobStatus.COMPLETED, AgentJobStatus.PARTIALLY_COMPLETED,
                                        AgentJobStatus.FAILED, AgentJobStatus.CANCELLED
                                    )
                                ) {
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            val removed = try { onDeleteJob(job.jobId) } catch (_: Exception) { false }
                                            inboxFeedback = if (removed) "Task request removed from history." else "The task request could not be removed."
                                        }
                                    }) { Text("Remove") }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Text("Your task inbox is empty.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("Recent agent activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        when {
            loading -> Text("Loading task history…", style = MaterialTheme.typography.bodyMedium)"""
if form_anchor in screen:
    screen = screen.replace(form_anchor, form, 1)
elif "Queued requests (" not in screen:
    raise SystemExit("Could not find Tasks screen history list anchor.")

state_anchor = '    var recoveredAgentTasks by remember { mutableStateOf<List<AgentTaskCheckpoint>>(emptyList()) }\n'
state_add = state_anchor + '    var recoveredAgentJobs by remember { mutableStateOf<List<com.aetherai.app.agent.AgentJobRecord>>(emptyList()) }\n'
if state_anchor in activity: activity = activity.replace(state_anchor, state_add, 1)
elif "recoveredAgentJobs" not in activity: raise SystemExit("Could not find MainActivity task state anchor.")

load_anchor = """                recoveredAgentTasks = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    agentToolRuntime?.listTaskHistory().orEmpty()
                }"""
load_add = load_anchor + """
                recoveredAgentJobs = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    agentToolRuntime?.listOwnerJobs().orEmpty()
                }"""
if load_anchor in activity: activity = activity.replace(load_anchor, load_add, 1)
elif "agentToolRuntime?.listOwnerJobs()" not in activity: raise SystemExit("Could not find task history loading anchor.")

activity = activity.replace(
    "                recoveredAgentTasks = emptyList()\n                recoveredAgentTasksError =",
    "                recoveredAgentTasks = emptyList()\n                recoveredAgentJobs = emptyList()\n                recoveredAgentTasksError =",
    1
)
activity = activity.replace(
    "            recoveredAgentTasks = emptyList()\n            recoveredAgentTasksError = null",
    "            recoveredAgentTasks = emptyList()\n            recoveredAgentJobs = emptyList()\n            recoveredAgentTasksError = null",
    1
)

screen_call_anchor = """                    loading = recoveredAgentTasksLoading,
                    errorMessage = recoveredAgentTasksError,
                    onDismiss = { taskId ->"""
screen_call = """                    loading = recoveredAgentTasksLoading,
                    errorMessage = recoveredAgentTasksError,
                    jobs = recoveredAgentJobs,
                    onQueue = { goal ->
                        val queued = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.queueTaskForOwnerReview(goal)
                        }
                        recoveredAgentJobs = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.listOwnerJobs().orEmpty()
                        }
                        queued != null
                    },
                    onCancelJob = { jobId ->
                        val cancelled = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.cancelOwnerJob(jobId) == true
                        }
                        recoveredAgentJobs = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.listOwnerJobs().orEmpty()
                        }
                        cancelled
                    },
                    onDeleteJob = { jobId ->
                        val removed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.removeOwnerJob(jobId) == true
                        }
                        recoveredAgentJobs = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.listOwnerJobs().orEmpty()
                        }
                        removed
                    },
                    onUseGoal = { goal ->
                        draft = goal
                        selectedTab = "Chat"
                    },
                    onDismiss = { taskId ->"""
if screen_call_anchor in activity:
    activity = activity.replace(screen_call_anchor, screen_call, 1)
elif "onQueue = { goal ->" not in activity:
    raise SystemExit("Could not find AgentTasksScreen call anchor.")

label_anchor = "private fun AgentTaskCheckpointStatus.displayLabel(): String ="
job_label = """private fun AgentJobStatus.displayLabel(): String = when (this) {
    AgentJobStatus.READY_FOR_OWNER -> "Ready for owner review"
    AgentJobStatus.WAITING_FOR_OWNER -> "Waiting for owner session"
    AgentJobStatus.NEEDS_REVIEW -> "Interrupted — review required"
    else -> name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
}

"""
if "private fun AgentJobStatus.displayLabel()" not in screen:
    if label_anchor not in screen: raise SystemExit("Could not find task status label anchor.")
    screen = screen.replace(label_anchor, job_label + label_anchor, 1)

job_test_source = """
    @Test fun queuedInboxItemCanBecomeReadyWithoutStartingExecution() {
        val job = store().enqueue("Review this request later")
        assertTrue(store().transition(job.jobId, AgentJobStatus.READY_FOR_OWNER, "owner review"))
        val ready = store().get(job.jobId)!!
        assertEquals(AgentJobStatus.READY_FOR_OWNER, ready.status)
        assertEquals(0, ready.attempts)
    }

    @Test fun waitingInboxItemCanBecomeReadyWhenOwnerReturns() {
        val job = store().enqueue("Review after owner returns")
        assertTrue(store().transition(job.jobId, AgentJobStatus.WAITING_FOR_OWNER, "owner inactive"))
        assertTrue(store().transition(job.jobId, AgentJobStatus.READY_FOR_OWNER, "owner returned"))
        val ready = store().get(job.jobId)!!
        assertEquals(AgentJobStatus.READY_FOR_OWNER, ready.status)
        assertEquals(0, ready.attempts)
    }
"""
job_test_anchor = "    @Test fun processDeathRequiresReviewAndNeverReplays()"
if "processRecoveryGuardRunsOnceAndRequiresReview" not in job_tests:
    if job_test_anchor not in job_tests:
        raise SystemExit("Could not find AgentJobStore recovery test insertion anchor.")
    job_tests = job_tests.replace(job_test_anchor, "    @Test fun processRecoveryGuardRunsOnceAndRequiresReview() {\n        val job = store().enqueue(\"Recover this request\")\n        assertTrue(store().transition(job.jobId, AgentJobStatus.READY_FOR_OWNER, \"ready\"))\n        val guard = AgentJobRecoveryGuard()\n        assertEquals(AgentJobStatus.NEEDS_REVIEW, guard.recoverOnce(store()).single().status)\n        assertTrue(store().transition(job.jobId, AgentJobStatus.QUEUED, \"owner requested fresh review\"))\n        assertEquals(AgentJobStatus.QUEUED, guard.recoverOnce(store()).single().status)\n    }\n\n" + job_test_anchor, 1)

if "queuedInboxItemCanBecomeReadyWithoutStartingExecution" not in job_tests:
    if job_test_anchor not in job_tests:
        raise SystemExit("Could not find AgentJobStore test insertion anchor.")
    job_tests = job_tests.replace(job_test_anchor, job_test_source + "\n" + job_test_anchor, 1)

job_guard_anchor = "object AgentJobScheduler {"
if "class AgentJobRecoveryGuard" not in job_store:
    if job_guard_anchor not in job_store:
        raise SystemExit("Could not find AgentJobScheduler insertion anchor.")
    job_store = job_store.replace(job_guard_anchor, "class AgentJobRecoveryGuard {\n    private var recovered = false\n\n    @Synchronized\n    fun recoverOnce(store: AgentJobStore): List<AgentJobRecord> {\n        if (!recovered) {\n            store.recoverAfterProcessDeath()\n            recovered = true\n        }\n        return store.list()\n    }\n}\n\n" + job_guard_anchor, 1)

runtime_path.write_text(runtime)
screen_path.write_text(screen)
activity_path.write_text(activity)
gradle_path.write_text(gradle)
job_store_path.write_text(job_store)
job_tests_path.write_text(job_tests)
print("Build272 owner-controlled encrypted task inbox integration applied.")

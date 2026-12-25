package com.aetherai.app.agent

import android.content.Context
import com.aetherai.app.OwnerDataAccessGate
import com.aetherai.app.data.A2aAgentCardDiscoveryClient
import com.aetherai.app.data.A2aAgentCardPolicy
import com.aetherai.app.data.A2aAgentPairingStore
import com.aetherai.app.data.A2aDelegationCoordinator
import com.aetherai.app.data.A2aDelegationReceipt
import com.aetherai.app.data.A2aRemoteTaskJournal
import com.aetherai.app.data.A2aRemoteTaskJournalEntry
import com.aetherai.app.data.A2aRemoteTaskRecoveryGuard
import com.aetherai.app.data.A2aTaskClient
import com.aetherai.app.data.ModelPreset
import com.aetherai.app.data.AndroidCapabilityAccessSnapshotProvider
import com.aetherai.app.data.AndroidCapabilityReadiness
import com.aetherai.app.data.AndroidCapabilityReadinessResolver
import com.aetherai.app.data.NousCapabilityId
import com.aetherai.app.data.DeviceCapabilities
import com.aetherai.app.data.OwnerAccessController
import com.aetherai.app.data.ProviderSpec
import com.aetherai.app.data.ProviderToolDefinition
import com.aetherai.app.data.WebSearchHelper
import com.aetherai.app.data.ProviderToolCall
import com.aetherai.app.data.OpenRouterToolCalling
import com.aetherai.app.data.OpenRouterToolTranscript
import org.json.JSONObject

/**
 * App-owned composition root for the first read-only agent tools.
 * Model output cannot register handlers, change availability or issue approval grants.
 */
class NousAgentToolRuntime private constructor(
    private val guestSessionManager: GuestSessionManager,
    private val ownerSessionIdProvider: () -> String,
    val approvalGrantManager: AgentApprovalGrantManager,
    val registry: AgentToolRegistry,
    val planValidator: AgentTaskPlanValidator,
    val taskExecutor: AgentTaskExecutor,
    private val checkpointStore: AgentTaskCheckpointStore,
    private val recoveryGuard: AgentTaskRecoveryGuard,
    private val appContext: Context,
    private val jobStore: AgentJobStore,
    private val jobRecoveryGuard: AgentJobRecoveryGuard,
    val approvalInboxController: AgentApprovalInboxController,
    private val localNoteStore: OwnerLocalNoteStore
) {
    @Volatile private var a2aPairingStore: A2aAgentPairingStore? = null
    @Volatile private var a2aJournal: A2aRemoteTaskJournal? = null
    @Volatile private var a2aCoordinator: A2aDelegationCoordinator? = null
    private val a2aDiscoveryClient by lazy { A2aAgentCardDiscoveryClient() }

    /** Installs owner-session-bound A2A services after the Activity creates its live owner gate. */
    @Synchronized
    fun configureA2aDelegation(ownerDataGate: OwnerDataAccessGate) {
        val pairing = A2aAgentPairingStore(appContext, ownerDataGate)
        val journal = A2aRemoteTaskJournal.create(appContext, ownerDataGate)
        a2aPairingStore = pairing
        a2aJournal = journal
        a2aCoordinator = A2aDelegationCoordinator(
            ownerDataGate, pairing, journal, A2aTaskClient(ownerDataGate, pairing)
        )
    }

    suspend fun discoverA2aAgent(cardUrl: String): A2aAgentCardPolicy.AgentCardProfile {
        requireA2aOwner()
        return a2aDiscoveryClient.discover(cardUrl)
    }

    fun isA2aAgentPaired(profile: A2aAgentCardPolicy.AgentCardProfile): Boolean {
        requireA2aOwner()
        return requireNotNull(a2aPairingStore) { "A2A services are not configured." }.isApproved(profile)
    }

    fun pairA2aAgent(profile: A2aAgentCardPolicy.AgentCardProfile, ownerConfirmed: Boolean): Boolean {
        requireA2aOwner()
        return requireNotNull(a2aPairingStore) { "A2A services are not configured." }
            .approve(profile, ownerConfirmed)
    }

    fun revokeA2aAgent(profile: A2aAgentCardPolicy.AgentCardProfile): Boolean {
        requireA2aOwner()
        return requireNotNull(a2aPairingStore) { "A2A services are not configured." }.revoke(profile)
    }

    fun listA2aRemoteTasks(): List<A2aRemoteTaskJournalEntry> {
        requireA2aOwner()
        recoverA2aRemoteTasksOnce()
        return requireNotNull(a2aJournal) { "A2A services are not configured." }.list()
    }

    /**
     * Removes only a local unknown-outcome record after an explicit owner acknowledgement.
     * This does not send a cancellation request or assert that remote work stopped.
     */
    suspend fun dismissA2aUnknownOutcomeAfterOwnerReview(localId: String): Boolean {
        requireA2aOwner()
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            requireNotNull(a2aJournal) { "A2A services are not configured." }.dismissUnknownOutcomeAfterOwnerReview(localId)
        }
    }

    /** Removes one complete ambiguous identity group after explicit owner review; remote work is untouched. */
    suspend fun dismissA2aAmbiguousTaskGroupAfterOwnerReview(localId: String, expectedGroupLocalIds: Set<String>): Boolean {
        requireA2aOwner()
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            requireNotNull(a2aJournal) { "A2A services are not configured." }
                .dismissAmbiguousTaskGroupAfterOwnerReview(localId, expectedGroupLocalIds)
        }
    }

    /** Process-scoped recovery: classify interrupted work once after owner access, never replay. */
    private fun recoverA2aRemoteTasksOnce() {
        a2aRecoveryGuard.recoverOnce(
            requireNotNull(a2aJournal) { "A2A services are not configured." }
        )
    }

    suspend fun submitA2aTask(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        explicitTaskText: String,
        dataEgressApproved: Boolean
    ): A2aDelegationReceipt {
        requireA2aOwner()
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { recoverA2aRemoteTasksOnce() }
        return requireNotNull(a2aCoordinator) { "A2A services are not configured." }
            .submit(profile, explicitTaskText, dataEgressApproved)
    }

    suspend fun refreshA2aTask(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        remoteTaskId: String,
        dataEgressApproved: Boolean
    ): A2aDelegationReceipt {
        requireA2aOwner()
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { recoverA2aRemoteTasksOnce() }
        return requireNotNull(a2aCoordinator) { "A2A services are not configured." }
            .refresh(profile, remoteTaskId, dataEgressApproved)
    }

    suspend fun cancelA2aTask(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        remoteTaskId: String,
        dataEgressApproved: Boolean
    ): A2aDelegationReceipt {
        requireA2aOwner()
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { recoverA2aRemoteTasksOnce() }
        return requireNotNull(a2aCoordinator) { "A2A services are not configured." }
            .cancel(profile, remoteTaskId, dataEgressApproved)
    }

    private fun requireA2aOwner() {
        check(currentOwnerSessionId().isNotBlank() && hasOwnerTaskAccess() &&
            guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision == GuestDecision.NO_ACTIVE_SESSION) {
            "Unlock the NOUS owner session before connecting to or delegating work to an external agent."
        }
    }
    fun currentOwnerSessionId(): String = ownerSessionIdProvider()

    /**
     * Reads live Android prerequisites for each registered NOUS capability at task time.
     * This is descriptive only: it does not request permissions, open Settings, or grant authority.
     */
    fun androidCapabilityReadinessSnapshot(): List<AndroidCapabilityReadiness> {
        val access = AndroidCapabilityAccessSnapshotProvider.snapshot(appContext)
        return NousCapabilityId.values().map { capabilityId ->
            AndroidCapabilityReadinessResolver.resolve(capabilityId, access)
        }
    }

    /**
     * Produces one host-owned, read-only capability view for planning and diagnostics.
     * Snapshot creation performs no network discovery and grants no execution authority.
     * MCP definitions must be supplied by a separate completed, owner-reviewed discovery flow.
     */
    fun capabilityCatalogSnapshot(
        appFunctionsEnabled: Boolean = false,
        mcpEntries: () -> Collection<McpCapabilityCatalogEntry> = { emptyList() },
        configuredProviderModelIds: Map<String, Set<String>> = emptyMap(),
        providerStateForModel: ((ProviderSpec, ModelPreset) -> CapabilityState)? = null
    ): CapabilityCatalogSnapshot {
        val owner = currentOwnerSessionId()
        val ownerUnlocked = owner.isNotBlank() && hasOwnerTaskAccess()
        val guestMode = guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision !=
            GuestDecision.NO_ACTIVE_SESSION
        val appFunctionTools = {
            val tools = registry.listTools()
            val executableNames = tools.asSequence()
                .filter { registry.isExecutableForOwner(it.name, owner) }
                .map { it.name }
                .toSet()
            NousAppFunctionExposurePolicy.eligibleTools(
                tools = tools,
                explicitlyAllowlistedNames = AppFunctionCapabilityCatalogSource.DEFAULT_ALLOWLIST,
                executableToolNames = executableNames,
                sdkInt = android.os.Build.VERSION.SDK_INT,
                ownerUnlocked = ownerUnlocked,
                guestMode = guestMode,
                featureEnabled = appFunctionsEnabled
            )
        }
        val appFunctions = AppFunctionCapabilityCatalogSource(
            eligibleTools = appFunctionTools,
            isExposureAuthorized = {
                appFunctionsEnabled && ownerUnlocked && !guestMode &&
                    currentOwnerSessionId() == owner && hasOwnerTaskAccess()
            }
        )
        return UnifiedCapabilityCatalog(
            listOf(
                AgentToolRegistryCapabilitySource(registry),
                ProviderCatalogCapabilitySource(
                    stateForModel = providerStateForModel,
                    configuredModelIds = configuredProviderModelIds
                ),
                appFunctions,
                McpCapabilityCatalogSource(mcpEntries)
            )
        ).snapshot()
    }

    /**
     * Executes one exact catalog-selected built-in capability through the existing trusted task
     * executor. The bridge re-resolves current metadata; this runtime supplies the owner gate and
     * the app-owned approval inbox. The caller must independently verify the tool result.
     */
    suspend fun executeCapability(
        requirement: CapabilityRequirement,
        capabilityId: String,
        arguments: Map<String, Any?>,
        taskId: String,
        stepId: String,
        intent: String,
        resultVerifier: AgentToolResultVerifier,
        trustedIntent: AgentTrustedTaskIntent? = null,
        onEvent: suspend (AgentExecutionEvent) -> Unit = {},
        dispatchAuthorization: () -> Boolean = { true },
        recordCheckpoints: Boolean = true
    ): CapabilityExecutionOutcome {
        val owner = currentOwnerSessionId().takeIf { hasOwnerTaskAccess() }.orEmpty()
        val bridge = UnifiedCapabilityExecutionBridge(
            catalogProvider = {
                val snapshot = capabilityCatalogSnapshot()
                // A provider proposal can request a registered name, but it cannot select or
                // substitute a different catalog descriptor. The host narrows resolution to
                // this exact registry-owned ID before the bridge performs its fresh validation.
                snapshot.copy(capabilities = snapshot.capabilities.filter { it.id == capabilityId })
            },
            registry = registry,
            taskExecutor = taskExecutor
        )
        return bridge.executeSelected(
            requirement = requirement,
            capabilityId = capabilityId,
            arguments = arguments,
            ownerSessionId = owner,
            taskId = taskId,
            stepId = stepId,
            intent = intent,
            approvalRequester = AgentApprovalRequester { request ->
                if (owner.isBlank() || currentOwnerSessionId() != owner || !hasOwnerTaskAccess()) {
                    null
                } else {
                    approvalInboxController.requestApproval(request, owner)
                }
            },
            resultVerifier = resultVerifier,
            trustedIntent = trustedIntent,
            onEvent = onEvent,
            dispatchAuthorization = dispatchAuthorization,
            recordCheckpoints = recordCheckpoints
        )
    }

    val pendingApprovals: kotlinx.coroutines.flow.StateFlow<List<AgentApprovalRequest>>
        get() = approvalInboxController.pendingRequests

    fun approvePendingAction(request: AgentApprovalRequest, provenanceAcknowledged: Boolean = false): Boolean {
        val owner = currentOwnerSessionId()
        if (!hasOwnerTaskAccess() || owner.isBlank()) return false
        return approvalInboxController.approve(request, owner, provenanceAcknowledged)
    }

    fun denyPendingAction(request: AgentApprovalRequest): Boolean {
        val owner = currentOwnerSessionId()
        if (!hasOwnerTaskAccess() || owner.isBlank()) return false
        return approvalInboxController.deny(request, owner)
    }

    fun cancelPendingApprovals() = approvalInboxController.cancelAll()

    fun listOwnerPrivateNotes(): List<OwnerLocalNote> =
        if (hasOwnerTaskAccess()) localNoteStore.list() else emptyList()

    /** One app-authored local write. The executor pauses until this exact request is approved. */
    suspend fun createOwnerApprovedLocalNote(title: String, body: String, trustedUserIntent: String? = null): AgentToolResult {
        val owner = currentOwnerSessionId()
        if (!hasOwnerTaskAccess() || owner.isBlank()) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "An unlocked owner session is required.")
        }
        if (!OwnerLocalNoteStore.isValidContent(title, body)) {
            return AgentToolResult(
                AgentToolResultStatus.INVALID_ARGUMENTS,
                "A title and note body are required within the displayed length limits; NUL characters are not accepted."
            )
        }
        val taskId = java.util.UUID.randomUUID().toString()
        // Preserve the original explicit user request in the authorization envelope. The model-
        // proposed title/body remain action arguments and are shown separately in the approval UI.
        val intent = AgentLocalNoteIntentPolicy.trustedTaskIntent(trustedUserIntent, title)
        val trustedIntent = AgentTrustedTaskIntent.create(taskId, intent, owner)
            ?: return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Could not bind this note request to the active owner session.")
        val arguments = mapOf("title" to title.trim(), "body" to body.trim(), "destination" to OwnerLocalNoteStore.DESTINATION_LABEL)
        val noteSpec = registry.find("nous.notes.create")
            ?: return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The private-note capability is not registered.")
        val requirement = CapabilityRequirement(
            id = "chat.nous.notes.create",
            goal = intent,
            tags = noteSpec.capabilityTags.ifEmpty { setOf("notes") },
            paidUseAuthorized = false,
            requireLocalExecution = true,
            allowedSources = setOf(CapabilitySource.BUILT_IN_TOOL),
            maximumRisk = CapabilityRisk.LOCAL_WRITE,
            maximumDataEgress = CapabilityDataEgress.LOCAL_ONLY
        )
        val outcome = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            executeCapability(
                requirement = requirement,
                capabilityId = "nous.notes.create",
                arguments = arguments,
                taskId = taskId,
                stepId = "create-note",
                intent = intent,
                resultVerifier = AgentToolResultVerifier { step, result ->
                    if (step.toolName != "nous.notes.create" || result.status != AgentToolResultStatus.SUCCEEDED) {
                        false
                    } else {
                        val noteId = result.output["noteId"] as? String
                        val expectedHash = result.output["contentSha256"] as? String
                        val stored = noteId?.let(localNoteStore::findById)
                        stored != null && expectedHash != null && stored.title == arguments["title"] &&
                            stored.body == arguments["body"] && stored.contentSha256 == expectedHash
                    }
                },
                trustedIntent = trustedIntent
            )
        }
        val execution = outcome.execution
            ?: return AgentToolResult(
                if (outcome.resolution.kind == CapabilityResolutionKind.BLOCKED) AgentToolResultStatus.UNAVAILABLE else AgentToolResultStatus.FAILED,
                outcome.refusalReason ?: "The private-note capability could not be executed."
            )
        if (currentOwnerSessionId() != owner) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Owner session changed before note verification completed.")
        }
        val step = execution.stepResults.firstOrNull()
        return if (execution.status == AgentTaskStatus.COMPLETED && step?.verified == true) {
            AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Private note saved and verified in encrypted NOUS storage.", step.output)
        } else {
            AgentToolResult(
                if (execution.status == AgentTaskStatus.BLOCKED) AgentToolResultStatus.UNAVAILABLE else AgentToolResultStatus.FAILED,
                execution.failureReason ?: step?.message ?: "The note was not saved."
            )
        }
    }


    /** Recovery is owner-only, guest-isolated, process-scoped and review-only. */
    fun recoverInterruptedTasks(): List<AgentTaskCheckpoint> {
        if (!hasOwnerTaskAccess()) return emptyList()
        return recoveryGuard.recoverOnce(checkpointStore)
    }

    /** Dismissal deletes only the recovery note; it never retries or resumes a task. */
    fun dismissInterruptedTask(taskId: String): Boolean {
        if (!hasOwnerTaskAccess() || taskId.isBlank() || taskId.length > 128) return false
        if (checkpointStore.listInterruptedForReview().none { it.taskId == taskId }) return false
        return checkpointStore.delete(taskId)
    }

    /** Owner-only, guest-isolated projection of uncertain consequential actions. */
    suspend fun listOwnerActionOutcomesRequiringReview(): List<AgentActionOutcomeReviewItem> {
        if (!hasOwnerTaskAccess()) return emptyList()
        return registry.listActionsRequiringOwnerReview()
    }

    /** Owner-only history snapshot. Process recovery converts any stale active work to review-only first. */
    fun listTaskHistory(): List<AgentTaskCheckpoint> {
        if (!hasOwnerTaskAccess()) return emptyList()
        recoveryGuard.recoverOnce(checkpointStore)
        return checkpointStore.listAll().sortedByDescending { it.updatedAtMillis }
    }

    /** Removes only terminal or interrupted history entries; active work cannot be hidden or discarded. */
    fun removeTaskHistoryEntry(taskId: String): Boolean {
        if (!hasOwnerTaskAccess() || taskId.isBlank() || taskId.length > 128) return false
        val item = checkpointStore.listAll().firstOrNull { it.taskId == taskId } ?: return false
        val removable = item.status in setOf(
            AgentTaskCheckpointStatus.COMPLETED, AgentTaskCheckpointStatus.PARTIALLY_COMPLETED,
            AgentTaskCheckpointStatus.FAILED, AgentTaskCheckpointStatus.CANCELLED,
            AgentTaskCheckpointStatus.INTERRUPTED_NEEDS_REVIEW
        )
        if (!removable) return false
        return checkpointStore.delete(taskId)
    }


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
        val wakeScheduled = runCatching {
            AgentJobScheduler.enqueue(appContext, job.jobId)
        }.isSuccess
        if (!wakeScheduled) {
            // The encrypted inbox commit is authoritative. A WorkManager scheduling failure
            // must not erase or mark the already-saved owner request as failed.
            jobStore.transition(
                job.jobId, AgentJobStatus.WAITING_FOR_OWNER,
                "The background wake-up was unavailable; the saved request remains in the owner inbox."
            )
        }
        return runCatching {
            listOwnerJobs().firstOrNull { it.jobId == job.jobId }
        }.getOrNull() ?: runCatching { jobStore.get(job.jobId) }.getOrNull() ?: job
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
        if (changed) {
            // Cancellation is committed in the encrypted store first. WorkManager cleanup
            // is best-effort and must not prevent the UI from refreshing the committed state.
            runCatching { AgentJobScheduler.cancel(appContext, jobId) }
        }
        return changed
    }

    /** Removes only terminal inbox records. */
    fun removeOwnerJob(jobId: String): Boolean {
        if (!hasOwnerTaskAccess() || jobId.isBlank() || jobId.length > 128) return false
        return jobStore.deleteTerminal(jobId)
    }

    private fun hasOwnerTaskAccess(): Boolean =
        currentOwnerSessionId().isNotBlank() &&
            guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision == GuestDecision.NO_ACTIVE_SESSION


    /** Executes a single untrusted provider proposal through the app-owned plan validator/executor. */
    suspend fun executeReadOnlyCall(
        call: ProviderToolCall,
        expectedOwnerSessionId: String,
        trustedUserIntent: String,
        dispatchAuthorization: () -> Boolean = { true },
        recordOwnerCheckpoint: Boolean = true
    ): AgentToolResult {
        if (trustedUserIntent.isBlank() || trustedUserIntent.length > 4_000)
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The original user intent is unavailable; tool execution was blocked.")
        if (expectedOwnerSessionId.isBlank() || currentOwnerSessionId() != expectedOwnerSessionId)
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Owner session changed before tool execution.")
        if (guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision != GuestDecision.NO_ACTIVE_SESSION)
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Agent tools are unavailable during guest sessions.")
        // Complete process-start recovery before a new task can be created in this process.
        // Tink/Android Keystore and synchronous preference commits must stay off the UI thread.
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            recoveryGuard.recoverOnce(checkpointStore)
        }
        val spec = registry.find(call.name) ?: return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Tool is not registered.")
        if (spec.risk != AgentActionRisk.READ_ONLY || !registry.isExecutableForOwner(call.name, expectedOwnerSessionId))
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Only registered read-only tools are available in chat.")
        if (call.argumentsJson.length > OpenRouterToolCalling.MAX_ARGUMENTS_CHARS)
            return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Tool arguments exceed the size limit.")
        val json = runCatching { JSONObject(call.argumentsJson) }.getOrNull()
            ?: return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Tool arguments must be a JSON object.")
        val args = linkedMapOf<String, Any?>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            when (val value = json.opt(key)) {
                is String, is Boolean, is Number -> args[key] = value
                else -> return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Nested argument values are not accepted.")
            }
        }
        val errors = registry.validateArgumentsFor(call.name, args)
        if (errors.isNotEmpty()) return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, errors.joinToString(" "))
        val taskId = java.util.UUID.randomUUID().toString()
        val intentLock = AgentTrustedTaskIntent.create(taskId, trustedUserIntent, expectedOwnerSessionId)
            ?: return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Could not bind the original user intent to this task.")
        val requirement = CapabilityRequirement(
            id = "chat.${call.name}",
            goal = spec.description,
            tags = spec.capabilityTags.ifEmpty { setOf("tool") },
            paidUseAuthorized = false,
            requireLocalExecution = true,
            allowedSources = setOf(CapabilitySource.BUILT_IN_TOOL),
            maximumRisk = CapabilityRisk.READ_ONLY,
            maximumDataEgress = CapabilityDataEgress.OWNER_DATA_ALLOWED
        )
        val outcome = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            executeCapability(
                requirement = requirement,
                capabilityId = call.name,
                arguments = args,
                taskId = taskId,
                stepId = "tool-1",
                intent = trustedUserIntent,
                resultVerifier = AgentToolResultVerifier { step, result ->
                    if (result.status != AgentToolResultStatus.SUCCEEDED) false else when (step.toolName) {
                        "nous.web_search" -> (result.output["sourceUrl"] as? String)?.startsWith("https://", true) == true &&
                            !(result.output["summary"] as? String).isNullOrBlank()
                        "nous.fetch_source_preview" -> (result.output["finalUrl"] as? String)?.startsWith("https://", true) == true &&
                            !(result.output["excerpt"] as? String).isNullOrBlank() &&
                            (result.output["contentSha256"] as? String)?.matches(Regex("[a-fA-F0-9]{64}")) == true
                        "nous.android.maps.open", "nous.android.dialer.open", "nous.android.clock.open" ->
                            AndroidIntentCapabilityPolicy.isVerifiedLaunch(step.toolName, result)
                        else -> false
                    }
                },
                trustedIntent = intentLock,
                dispatchAuthorization = dispatchAuthorization,
                recordCheckpoints = recordOwnerCheckpoint
            )
        }
        val execution = outcome.execution
            ?: return AgentToolResult(
                AgentToolResultStatus.UNAVAILABLE,
                outcome.refusalReason ?: "The unified capability bridge refused this tool request."
            )
        if (currentOwnerSessionId() != expectedOwnerSessionId)
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "Owner session changed while the tool was running.")
        val step = execution.stepResults.firstOrNull()
        if (execution.status != AgentTaskStatus.COMPLETED || step == null || !step.verified)
            return AgentToolResult(AgentToolResultStatus.FAILED, execution.failureReason ?: step?.message ?: "Tool result could not be verified.")
        val encoded = runCatching { JSONObject(step.output).toString() }.getOrDefault("{}")
        if (encoded.length > OpenRouterToolTranscript.MAX_RESULT_CHARS)
            return AgentToolResult(AgentToolResultStatus.FAILED, "Tool result exceeded the safe output limit.")
        return AgentToolResult(AgentToolResultStatus.SUCCEEDED, step.message, step.output)
    }

    /** Tools are not even advertised in guest mode or without a live owner session. */

    /** Dispatches model proposals through read-only execution or the one explicitly approved local write. */
    suspend fun executeChatToolCall(
        call: ProviderToolCall,
        expectedOwnerSessionId: String,
        trustedUserIntent: String
    ): AgentToolResult {
        if (call.name != "nous.notes.create") {
            return executeReadOnlyCall(call, expectedOwnerSessionId, trustedUserIntent)
        }
        if (!AgentLocalNoteIntentPolicy.isExplicitNoteRequest(trustedUserIntent)) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The current user request does not explicitly ask NOUS to create or remember a note.")
        }
        if (expectedOwnerSessionId.isBlank() || currentOwnerSessionId() != expectedOwnerSessionId ||
            guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision != GuestDecision.NO_ACTIVE_SESSION) {
            return AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "An active owner session is required for note creation.")
        }
        if (call.argumentsJson.length > OpenRouterToolCalling.MAX_ARGUMENTS_CHARS) {
            return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Note arguments exceed the size limit.")
        }
        val json = runCatching { JSONObject(call.argumentsJson) }.getOrNull()
            ?: return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Note arguments must be a JSON object.")
        val arguments = linkedMapOf<String, Any?>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            when (val value = json.opt(key)) {
                is String, is Boolean, is Number -> arguments[key] = value
                else -> return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Nested note arguments are not accepted.")
            }
        }
        val errors = registry.validateArgumentsFor(call.name, arguments)
        if (errors.isNotEmpty()) {
            return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, errors.joinToString(" "))
        }
        if (arguments["destination"] != OwnerLocalNoteStore.DESTINATION_LABEL) {
            return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Only the fixed NOUS encrypted private-notes destination is allowed.")
        }
        val title = arguments["title"] as? String
            ?: return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "A note title is required.")
        val body = arguments["body"] as? String
            ?: return AgentToolResult(AgentToolResultStatus.INVALID_ARGUMENTS, "Note content is required.")
        return createOwnerApprovedLocalNote(title, body, trustedUserIntent)
    }

    fun availableToolDefinitions(trustedUserIntent: String? = null): List<ProviderToolDefinition> {
        if (currentOwnerSessionId().isBlank()) return emptyList()
        if (guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision != GuestDecision.NO_ACTIVE_SESSION) {
            return emptyList()
        }
        return AgentToolSchemaBuilder.executableChatDefinitions(
            registry,
            currentOwnerSessionId(),
            includeOwnerApprovedNote = AgentLocalNoteIntentPolicy.isExplicitNoteRequest(trustedUserIntent.orEmpty())
        )
    }

    companion object {
        private val processRecoveryGuard = AgentTaskRecoveryGuard()
        private val processJobRecoveryGuard = AgentJobRecoveryGuard()
        // Shared by every runtime instance in this process; reset naturally on process restart.
        private val a2aRecoveryGuard = A2aRemoteTaskRecoveryGuard()

        fun create(context: Context, guestSessionManager: GuestSessionManager): NousAgentToolRuntime {
            val appContext = context.applicationContext
            val ownerSessionId = { OwnerAccessController.currentOwnerSessionId(appContext) }
            val approvals = AgentApprovalGrantManager(isOwnerSessionActive = { candidate -> ownerSessionId() == candidate })
            val actionJournal = AgentActionIdempotencyJournalProvider.get(appContext)
            val registry = AgentToolRegistry(
                guestSessionManager = guestSessionManager,
                approvalGrantManager = approvals,
                idempotencyJournal = actionJournal,
                isOwnerSessionActive = { candidate -> candidate.isNotBlank() && ownerSessionId() == candidate }
            )


            val noteStore = OwnerLocalNoteStore.create(appContext)
            registry.register(
                AgentToolSpec(
                    name = "nous.notes.create",
                    description = "Create one encrypted private note after owner approval. destination must be exactly NOUS encrypted private notes.",
                    argumentTypes = mapOf("title" to AgentArgumentType.STRING, "body" to AgentArgumentType.STRING, "destination" to AgentArgumentType.STRING),
                    requiredArguments = setOf("title", "body", "destination"),
                    risk = AgentActionRisk.LOCAL_WRITE,
                    availability = AgentToolAvailability.AVAILABLE,
                    capabilityTags = setOf("notes", "local_storage", "owner_approval"),
                    targetArgument = "title",
                    destinationArgument = "destination",
                    cost = CapabilityCost.FREE,
                    argumentMaxLengths = mapOf("title" to OwnerLocalNoteStore.MAX_TITLE_CHARS, "body" to OwnerLocalNoteStore.MAX_BODY_CHARS, "destination" to 80),
                    approvalPreviewArguments = listOf("title", "body")
                ),
                AgentToolHandler { arguments ->
                    val activeOwner = ownerSessionId()
                    if (activeOwner.isBlank() || guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision != GuestDecision.NO_ACTIVE_SESSION ||
                        arguments["destination"] != OwnerLocalNoteStore.DESTINATION_LABEL) {
                        AgentToolResult(AgentToolResultStatus.UNAVAILABLE, "The owner session is not active.")
                    } else {
                        val note = noteStore.create(
                            arguments["title"] as? String ?: "",
                            arguments["body"] as? String ?: ""
                        )
                        if (note == null) {
                            AgentToolResult(AgentToolResultStatus.FAILED, "The encrypted note could not be saved or verified.")
                        } else {
                            AgentToolResult(
                                AgentToolResultStatus.SUCCEEDED,
                                "Encrypted private note saved.",
                                mapOf("noteId" to note.id, "title" to note.title, "contentSha256" to note.contentSha256),
                                outputProvenance = mapOf(
                                    "noteId" to AgentDataProvenanceDescriptor("owner-private-notes", AgentDataOrigin.APP_PRIVATE, AgentDataSensitivity.PERSONAL),
                                    "title" to AgentDataProvenanceDescriptor("owner-private-notes", AgentDataOrigin.APP_PRIVATE, AgentDataSensitivity.PERSONAL)
                                )
                            )
                        }
                    }
                }
            )

            registry.register(
                AgentToolSpec(
                    name = "nous.web_search",
                    description = "Search public web sources for a user-requested topic and return bounded excerpts and citations.",
                    argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                    requiredArguments = setOf("query"),
                    risk = AgentActionRisk.READ_ONLY,
                    availability = AgentToolAvailability.AVAILABLE,
                    capabilityTags = setOf("web", "research", "read_only"),
                    cost = CapabilityCost.FREE,
                    estimatedCostMicros = 0L
                ),
                AgentToolHandler { arguments ->
                    val query = (arguments["query"] as? String).orEmpty().trim()
                    val result = WebSearchHelper.lookupInstantContext(query)
                    if (result == null) {
                        AgentToolResult(AgentToolResultStatus.FAILED, "No public search result was available for that query.")
                    } else {
                        AgentToolResult(
                            AgentToolResultStatus.SUCCEEDED,
                            "Retrieved public search context. Retrieval is not independent fact verification.",
                            mapOf(
                                "query" to result.query.take(500),
                                "title" to result.sourceTitle.take(300),
                                "sourceUrl" to result.sourceUrl.take(2_000),
                                "summary" to result.summary.take(6_000),
                                "citations" to result.citations.take(8).map { citation ->
                                    mapOf(
                                        "index" to citation.index,
                                        "title" to citation.title.take(300),
                                        "url" to citation.url.take(2_000),
                                        "domain" to citation.domain.take(300),
                                        "snippet" to citation.snippet.take(500)
                                    )
                                }
                            ),
                            outputProvenance = mapOf(
                                "title" to AgentDataProvenanceDescriptor("web-search", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC),
                                "sourceUrl" to AgentDataProvenanceDescriptor("web-search", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC),
                                "summary" to AgentDataProvenanceDescriptor("web-search", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC)
                            )
                        )
                    }
                }
            )

            registry.register(
                AgentToolSpec(
                    name = "nous.fetch_source_preview",
                    description = "Fetch a bounded text-only preview from a public URL with private-network and redirect protections.",
                    argumentTypes = mapOf("url" to AgentArgumentType.STRING),
                    requiredArguments = setOf("url"),
                    risk = AgentActionRisk.READ_ONLY,
                    availability = AgentToolAvailability.AVAILABLE,
                    capabilityTags = setOf("web", "research", "source_preview", "read_only"),
                    cost = CapabilityCost.FREE,
                    estimatedCostMicros = 0L
                ),
                AgentToolHandler { arguments ->
                    val url = (arguments["url"] as? String).orEmpty().trim()
                    val capture = ResearchSourceIntelligence.retrieve(url)
                    if (capture == null) {
                        AgentToolResult(
                            AgentToolResultStatus.FAILED,
                            "The URL could not be safely retrieved. It may be blocked, unsupported or unavailable."
                        )
                    } else {
                        AgentToolResult(
                            AgentToolResultStatus.SUCCEEDED,
                            "Retrieved a bounded source preview. This records provenance and does not verify factual accuracy.",
                            mapOf(
                                "requestedUrl" to capture.requestedUrl,
                                "finalUrl" to capture.finalUrl,
                                "title" to capture.title,
                                "excerpt" to capture.excerpt,
                                "retrievedAtMillis" to capture.retrievedAtMillis,
                                "contentSha256" to capture.contentSha256
                            ),
                            outputProvenance = mapOf(
                                "requestedUrl" to AgentDataProvenanceDescriptor("source-preview", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC),
                                "finalUrl" to AgentDataProvenanceDescriptor("source-preview", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC),
                                "title" to AgentDataProvenanceDescriptor("source-preview", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC),
                                "excerpt" to AgentDataProvenanceDescriptor("source-preview", AgentDataOrigin.EXTERNAL_CONTENT, AgentDataSensitivity.PUBLIC)
                            )
                        )
                    }
                }
            )

            AndroidIntentCapabilityAdapter.register(
                registry = registry,
                openMapsSearch = { query -> DeviceCapabilities.openMapsSearch(appContext, query) },
                openDialer = { number -> DeviceCapabilities.openDialer(appContext, number) },
                openClock = { DeviceCapabilities.openClockApp(appContext) }
            )

            val approvalInbox = AgentApprovalInboxController(
                grantManager = approvals,
                isOwnerSessionActive = { candidate -> candidate.isNotBlank() && ownerSessionId() == candidate },
                isGuestSessionActive = {
                    guestSessionManager.authorize(GuestOperation.EXECUTE_AGENT_TOOL).decision != GuestDecision.NO_ACTIVE_SESSION
                },
                isPaidBudgetVerified = { false }
            )
            val validator = AgentTaskPlanValidator(registry, ownerSessionIdProvider = ownerSessionId)
            val checkpointStore = AgentTaskCheckpointStore.create(appContext)
            val checkpointRecorder = AgentTaskCheckpointRecorder(checkpointStore)
            val executor = AgentTaskExecutor(registry, validator, checkpointRecorder = checkpointRecorder)
            return NousAgentToolRuntime(
                guestSessionManager, ownerSessionId, approvals, registry, validator, executor,
                checkpointStore, processRecoveryGuard, appContext, AgentJobStore.create(appContext), processJobRecoveryGuard,
                approvalInbox, noteStore
            )
        }
    }
}

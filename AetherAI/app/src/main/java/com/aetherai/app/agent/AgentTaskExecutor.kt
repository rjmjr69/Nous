package com.aetherai.app.agent

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

fun interface AgentApprovalRequester {
    suspend fun requestApproval(request: AgentApprovalRequest): AgentApprovalGrant?
}

fun interface AgentToolResultVerifier {
    suspend fun verify(step: AgentTaskStep, result: AgentToolResult): Boolean
}

fun interface AgentTaskPlanner {
    /** Implementations may use Gemini, OpenRouter or another provider; the returned plan is always untrusted. */
    suspend fun createPlan(goal: String, maxSteps: Int): AgentTaskPlan
}

enum class AgentExecutionEventType {
    TASK_STARTED, PLAN_VALIDATED, STEP_STARTED, APPROVAL_REQUIRED, STEP_VERIFIED,
    TASK_COMPLETED, TASK_BLOCKED, TASK_FAILED, TASK_PARTIAL, TASK_CANCELLED
}

data class AgentExecutionEvent(
    val taskId: String,
    val stepId: String?,
    val type: AgentExecutionEventType,
    val message: String,
    val timestampMillis: Long
)

data class AgentStepExecutionResult(
    val stepId: String,
    val toolName: String,
    val resultStatus: AgentToolResultStatus,
    val verified: Boolean,
    val message: String,
    val output: Map<String, Any?> = emptyMap()
)

data class AgentTaskExecutionResult(
    val taskId: String,
    val status: AgentTaskStatus,
    val stepResults: List<AgentStepExecutionResult>,
    val events: List<AgentExecutionEvent>,
    val failureReason: String? = null
)

/** Executes only app-validated plans through the trusted registry. */
class AgentTaskExecutor(
    private val registry: AgentToolRegistry,
    private val validator: AgentTaskPlanValidator,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val elapsedClock: () -> Long = { System.nanoTime() / 1_000_000L },
    private val maxTaskDurationMillis: Long = 300_000L,
    private val stepTimeoutMillis: Long = 30_000L,
    private val checkpointRecorder: AgentTaskCheckpointRecorder? = null,
    private val approvalTimeoutMillis: Long = 120_000L
) {
    private val observationLedger = AgentObservationLedger()

    init {
        require(maxTaskDurationMillis in 1_000L..900_000L) { "Task time budget must be between 1 second and 15 minutes." }
        require(stepTimeoutMillis in 100L..120_000L) { "Step timeout must be between 100 milliseconds and 2 minutes." }
        require(approvalTimeoutMillis in 100L..300_000L) { "Approval timeout must be between 100 milliseconds and 5 minutes." }
    }
    suspend fun execute(
        plan: AgentTaskPlan,
        ownerSessionId: String,
        approvalRequester: AgentApprovalRequester,
        resultVerifier: AgentToolResultVerifier,
        trustedIntent: AgentTrustedTaskIntent? = null,
        onEvent: suspend (AgentExecutionEvent) -> Unit = {},
        dispatchAuthorization: () -> Boolean = { true },
        recordCheckpoints: Boolean = true
    ): AgentTaskExecutionResult {
        val state = AgentTaskStateMachine(plan.taskId, clock)
        val events = mutableListOf<AgentExecutionEvent>()
        val results = mutableListOf<AgentStepExecutionResult>()
        val startedAt = elapsedClock()
        var activeStepForOutcome: AgentTaskStep? = null

        suspend fun emit(type: AgentExecutionEventType, stepId: String? = null, message: String) {
            val event = AgentExecutionEvent(plan.taskId, stepId, type, message.take(500), clock())
            events += event
            try {
                onEvent(event)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Progress observers must not be able to fail an otherwise valid tool operation.
            }
        }
        fun finish(status: AgentTaskStatus, reason: String? = null) =
            AgentTaskExecutionResult(plan.taskId, status, results.toList(), events.toList(), reason)
        fun move(status: AgentTaskStatus, detail: String = "") {
            state.transition(status, detail)
            if (recordCheckpoints) checkpointRecorder?.record(plan.taskId, trustedIntent?.originalIntent ?: plan.goal, status, results.filter { it.verified }.map { it.stepId })
        }
        suspend fun block(stepId: String?, reason: String): AgentTaskExecutionResult {
            val target = if (results.any { it.verified }) AgentTaskStatus.PARTIALLY_COMPLETED else AgentTaskStatus.BLOCKED
            move(target, reason)
            emit(if (target == AgentTaskStatus.PARTIALLY_COMPLETED) AgentExecutionEventType.TASK_PARTIAL else AgentExecutionEventType.TASK_BLOCKED, stepId, reason)
            return finish(target, reason)
        }
        suspend fun fail(stepId: String?, reason: String): AgentTaskExecutionResult {
            val target = if (results.any { it.verified }) AgentTaskStatus.PARTIALLY_COMPLETED else AgentTaskStatus.FAILED
            move(target, reason)
            emit(if (target == AgentTaskStatus.PARTIALLY_COMPLETED) AgentExecutionEventType.TASK_PARTIAL else AgentExecutionEventType.TASK_FAILED, stepId, reason)
            return finish(target, reason)
        }

        try {
            if (trustedIntent != null && !trustedIntent.matches(plan.taskId, plan.goal, ownerSessionId)) {
                state.transition(AgentTaskStatus.PLANNING, "Validating host-locked task intent.")
                state.transition(AgentTaskStatus.VALIDATING, "Checking planner output against the original request.")
                state.transition(AgentTaskStatus.BLOCKED, "Planner output did not match the host-locked user intent.")
                emit(AgentExecutionEventType.TASK_BLOCKED, message = "Plan intent changed or owner session no longer matches; execution was blocked.")
                return finish(AgentTaskStatus.BLOCKED, "Plan intent changed or owner session no longer matches.")
            }
            emit(AgentExecutionEventType.TASK_STARTED, message = "Task planning started.")
            move(AgentTaskStatus.PLANNING, "Plan supplied to app validator.")
            move(AgentTaskStatus.VALIDATING, "Validating tools, arguments and dependencies.")
            val validation = validator.validate(plan)
            if (!validation.valid) return block(null, validation.errors.joinToString(" "))
            emit(AgentExecutionEventType.PLAN_VALIDATED, message = "Plan passed app-owned validation.")
            // The original request is the first host-recorded parent for any derived summary.
            // It is metadata-only and never becomes an instruction or authorization source.
            observationLedger.capture(
                taskId = plan.taskId,
                observationId = "user:request",
                source = AgentObservationSource.USER_REQUEST,
                content = trustedIntent?.originalIntent ?: plan.goal,
                sourcePackage = "nous",
                surface = "task-goal",
                visibility = AgentObservationVisibility.VISIBLE,
                sensitivity = AgentDataSensitivity.PERSONAL,
                capturedAtMillis = clock()
            )
            move(AgentTaskStatus.READY, "Plan validated.")
            move(AgentTaskStatus.RUNNING, "Executing validated steps.")

            for (step in plan.steps) {
                activeStepForOutcome = step
                val remainingTaskMillis = maxTaskDurationMillis - (elapsedClock() - startedAt)
                if (remainingTaskMillis <= 0L) return fail(step.id, "Task exceeded its time budget.")
                emit(AgentExecutionEventType.STEP_STARTED, step.id, "Starting ${step.toolName}.")
                val spec = registry.find(step.toolName) ?: return block(step.id, "Tool '${step.toolName}' is no longer registered.")
                var grant: AgentApprovalGrant? = null
                if (spec.requiresApproval) {
                    move(AgentTaskStatus.AWAITING_APPROVAL, "Waiting for owner approval for ${step.toolName}.")
                    val request = registry.createApprovalRequest(
                        step.toolName, step.arguments, plan.taskId, step.id, ownerSessionId, trustedIntent?.originalIntent ?: plan.goal
                    ) ?: return block(step.id, "Could not create a valid approval request for ${step.toolName}.")
                    emit(AgentExecutionEventType.APPROVAL_REQUIRED, step.id, "Owner approval is required for ${step.toolName}.")
                    grant = try {
                        withTimeout(minOf(approvalTimeoutMillis, remainingTaskMillis)) {
                            approvalRequester.requestApproval(request)
                        }
                    } catch (timeout: TimeoutCancellationException) {
                        currentCoroutineContext().ensureActive()
                        return block(step.id, "Owner approval timed out or the task time budget expired; no action was executed.")
                    } ?: return block(step.id, "Owner approval was not granted.")
                    move(AgentTaskStatus.RUNNING, "Owner approved this exact tool call.")
                }
                val remainingAfterApprovalMillis = maxTaskDurationMillis - (elapsedClock() - startedAt)
                if (remainingAfterApprovalMillis <= 0L) {
                    return block(step.id, "Task time budget expired while waiting for owner approval; no action was executed.")
                }
                // Revalidate revocable caller consent at the last app-owned point before dispatch.
                // This is independent of owner-session and per-tool authorization.
                if (!dispatchAuthorization()) {
                    return block(step.id, "The caller's current authorization was revoked before tool dispatch.")
                }
                val result = try {
                    withTimeout(minOf(stepTimeoutMillis, remainingAfterApprovalMillis)) {
                        registry.execute(step.toolName, step.arguments, ownerSessionId, plan.taskId, step.id, grant, trustedIntent?.originalIntent ?: plan.goal)
                    }
                } catch (timeout: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    registry.markActionOutcomeUnknown(plan.taskId, step.id, step.toolName)
                    activeStepForOutcome = null
                    return fail(step.id, "Tool '${step.toolName}' exceeded its execution time limit.")
                }
                if (result.status != AgentToolResultStatus.SUCCEEDED) {
                    registry.markActionOutcomeUnknown(plan.taskId, step.id, step.toolName)
                    activeStepForOutcome = null
                    val reason = result.message.ifBlank { "Tool '${step.toolName}' did not succeed." }
                    if (result.status == AgentToolResultStatus.NEEDS_APPROVAL || result.status == AgentToolResultStatus.UNAVAILABLE) return block(step.id, reason)
                    return fail(step.id, reason)
                }
                val remainingBeforeVerification = maxTaskDurationMillis - (elapsedClock() - startedAt)
                if (remainingBeforeVerification <= 0L) {
                    registry.markActionOutcomeUnknown(plan.taskId, step.id, step.toolName)
                    activeStepForOutcome = null
                    return fail(step.id, "Task time budget expired before result verification; the result was not accepted.")
                }
                val verified = try {
                    withTimeout(minOf(stepTimeoutMillis, remainingBeforeVerification)) {
                        resultVerifier.verify(step, result)
                    }
                } catch (timeout: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    registry.markActionOutcomeUnknown(plan.taskId, step.id, step.toolName)
                    activeStepForOutcome = null
                    return fail(step.id, "Result verification for '${step.toolName}' exceeded its time limit.")
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    false
                }
                if (maxTaskDurationMillis - (elapsedClock() - startedAt) <= 0L) {
                    registry.markActionOutcomeUnknown(plan.taskId, step.id, step.toolName)
                    activeStepForOutcome = null
                    return fail(step.id, "Task time budget expired during result verification; the result was not accepted.")
                }
                results += AgentStepExecutionResult(step.id, step.toolName, result.status, verified, result.message, result.output)
                if (!verified) {
                    registry.markActionOutcomeUnknown(plan.taskId, step.id, step.toolName)
                    activeStepForOutcome = null
                    return fail(step.id, "The result of '${step.toolName}' could not be independently verified.")
                }
                if (!registry.confirmVerifiedAction(plan.taskId, step.id, step.toolName)) {
                    registry.markActionOutcomeUnknown(plan.taskId, step.id, step.toolName)
                    activeStepForOutcome = null
                    return fail(step.id, "The action journal could not confirm the independently verified result.")
                }
                activeStepForOutcome = null
                if (recordCheckpoints) checkpointRecorder?.record(
                    plan.taskId,
                    trustedIntent?.originalIntent ?: plan.goal,
                    state.status(),
                    results.filter { it.verified }.map { it.stepId }
                )
                val observationProvenance = result.outputProvenance.mapNotNull { (field, descriptor) ->
                    val rawValue = result.output[field]
                    val content = when (rawValue) {
                        is String -> rawValue
                        is Boolean, is Number -> rawValue.toString()
                        else -> return@mapNotNull field to AgentDataProvenanceDescriptor(
                            "unclassified:nonprimitive-output", AgentDataOrigin.UNKNOWN, AgentDataSensitivity.UNKNOWN
                        )
                    }
                    val observationId = "tool:${AgentProvenanceLedger.hashValue("${step.id}:$field").take(48)}"
                    val observation = if (descriptor.origin == AgentDataOrigin.MODEL_GENERATED) {
                        // A model summary inherits every prior observation in this task. If the
                        // lineage is too large or incomplete, classify the summary UNKNOWN.
                        val parents = observationLedger.observationIdsForTask(plan.taskId)
                        if (parents.isEmpty() || parents.size > 32) null
                        else observationLedger.deriveModelSummary(
                            taskId = plan.taskId,
                            observationId = observationId,
                            summary = content,
                            parentObservationIds = parents,
                            capturedAtMillis = clock()
                        )
                    } else {
                        val source = when (descriptor.origin) {
                            AgentDataOrigin.USER_DIRECT -> AgentObservationSource.USER_REQUEST
                            AgentDataOrigin.APP_PRIVATE -> AgentObservationSource.HOST_STATE
                            AgentDataOrigin.CONNECTED_SERVICE -> AgentObservationSource.MESSAGE_CONTENT
                            AgentDataOrigin.EXTERNAL_CONTENT -> when (descriptor.sourceId) {
                                "web-search", "source-preview" -> AgentObservationSource.WEB_CONTENT
                                else -> AgentObservationSource.TOOL_OUTPUT
                            }
                            AgentDataOrigin.TOOL_OUTPUT -> AgentObservationSource.TOOL_OUTPUT
                            AgentDataOrigin.MODEL_GENERATED -> AgentObservationSource.MODEL_SUMMARY
                            AgentDataOrigin.UNKNOWN -> AgentObservationSource.UNKNOWN
                        }
                        observationLedger.capture(
                            taskId = plan.taskId,
                            observationId = observationId,
                            source = source,
                            content = content,
                            sourcePackage = descriptor.sourceId,
                            surface = "tool:${step.toolName}",
                            visibility = if (descriptor.sensitivity == AgentDataSensitivity.SECRET) {
                                AgentObservationVisibility.HIDDEN
                            } else AgentObservationVisibility.VISIBLE,
                            sensitivity = descriptor.sensitivity,
                            capturedAtMillis = clock()
                        )
                    }
                    if (observation == null) {
                        field to AgentDataProvenanceDescriptor(
                            "unclassified:summary-lineage", AgentDataOrigin.UNKNOWN, AgentDataSensitivity.UNKNOWN
                        )
                    } else {
                        field to observation.toProvenanceDescriptor()
                    }
                }.toMap()
                // Keep both the original source descriptor and the host observation reference.
                // The provenance ledger preserves all descriptors for identical value hashes.
                registry.recordVerifiedOutputProvenance(plan.taskId, result.output, result.outputProvenance)
                registry.recordVerifiedOutputProvenance(plan.taskId, result.output, observationProvenance)
                emit(AgentExecutionEventType.STEP_VERIFIED, step.id, "${step.toolName} completed and was verified.")
            }

            move(AgentTaskStatus.VERIFYING, "All steps completed; verifying task completion.")
            move(AgentTaskStatus.COMPLETED, "All step outcomes were independently verified.")
            emit(AgentExecutionEventType.TASK_COMPLETED, message = "Task completed and verified.")
            return finish(AgentTaskStatus.COMPLETED)
        } catch (cancelled: CancellationException) {
            activeStepForOutcome?.let { registry.markActionOutcomeUnknown(plan.taskId, it.id, it.toolName) }
            try {
                if (state.status() !in setOf(AgentTaskStatus.COMPLETED, AgentTaskStatus.FAILED, AgentTaskStatus.CANCELLED, AgentTaskStatus.BLOCKED, AgentTaskStatus.PARTIALLY_COMPLETED)) {
                    move(AgentTaskStatus.CANCELLED, "Task cancelled.")
                    emit(AgentExecutionEventType.TASK_CANCELLED, message = "Task cancelled.")
                }
            } catch (_: IllegalArgumentException) { }
            throw cancelled
        } catch (error: Exception) {
            activeStepForOutcome?.let { registry.markActionOutcomeUnknown(plan.taskId, it.id, it.toolName) }
            val reason = error.message ?: "Unexpected task execution error."
            val target = if (results.any { it.verified }) AgentTaskStatus.PARTIALLY_COMPLETED else AgentTaskStatus.FAILED
            try { move(target, reason) } catch (_: IllegalArgumentException) { }
            emit(if (target == AgentTaskStatus.PARTIALLY_COMPLETED) AgentExecutionEventType.TASK_PARTIAL else AgentExecutionEventType.TASK_FAILED, message = reason)
            return finish(target, reason)
        } finally {
            registry.clearTaskProvenance(plan.taskId)
            observationLedger.clear(plan.taskId)
        }
    }
}

class AgentTaskOrchestrator(
    private val planner: AgentTaskPlanner,
    private val executor: AgentTaskExecutor,
    private val maxSteps: Int = 12
) {
    suspend fun execute(
        goal: String,
        ownerSessionId: String,
        approvalRequester: AgentApprovalRequester,
        resultVerifier: AgentToolResultVerifier,
        onEvent: suspend (AgentExecutionEvent) -> Unit = {}
    ): AgentTaskExecutionResult {
        require(goal.isNotBlank() && goal.length <= 4_000) { "Task goal must contain 1–4,000 characters." }
        val hostTaskId = java.util.UUID.randomUUID().toString()
        val plan = planner.createPlan(goal, maxSteps).copy(taskId = hostTaskId)
        val intentLock = AgentTrustedTaskIntent.create(hostTaskId, goal, ownerSessionId)
            ?: return AgentTaskExecutionResult(hostTaskId, AgentTaskStatus.BLOCKED, emptyList(), emptyList(), "Could not bind the original user intent to this task.")
        return executor.execute(plan, ownerSessionId, approvalRequester, resultVerifier, trustedIntent = intentLock, onEvent = onEvent)
    }
}

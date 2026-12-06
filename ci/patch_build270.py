from pathlib import Path
import sys

root = Path(sys.argv[1])
executor = root / "app/src/main/java/com/aetherai/app/agent/AgentTaskExecutor.kt"
tests = root / "app/src/test/java/com/aetherai/app/agent/AgentTaskExecutorTest.kt"
state_machine = root / "app/src/main/java/com/aetherai/app/agent/AgentTaskStateMachine.kt"
state_tests = root / "app/src/test/java/com/aetherai/app/agent/AgentTaskStateMachineTest.kt"
gradle = root / "app/build.gradle.kts"
source = executor.read_text()
test_source = tests.read_text()
state_source = state_machine.read_text()
state_test_source = state_tests.read_text()
gradle_source = gradle.read_text()

old_import = "import kotlinx.coroutines.TimeoutCancellationException\nimport kotlinx.coroutines.withTimeout\n"
new_import = "import kotlinx.coroutines.TimeoutCancellationException\nimport kotlinx.coroutines.currentCoroutineContext\nimport kotlinx.coroutines.ensureActive\nimport kotlinx.coroutines.withTimeout\n"
if old_import in source:
    source = source.replace(old_import, new_import, 1)
elif "import kotlinx.coroutines.ensureActive" not in source:
    raise SystemExit("Unexpected coroutine imports; refusing to patch.")

old_ctor = """    private val stepTimeoutMillis: Long = 30_000L,
    private val checkpointRecorder: AgentTaskCheckpointRecorder? = null
) {"""
new_ctor = """    private val stepTimeoutMillis: Long = 30_000L,
    private val checkpointRecorder: AgentTaskCheckpointRecorder? = null,
    private val approvalTimeoutMillis: Long = 120_000L
) {"""
if old_ctor in source:
    source = source.replace(old_ctor, new_ctor, 1)
elif new_ctor not in source:
    raise SystemExit("Unexpected AgentTaskExecutor constructor; refusing to patch.")

old_guard = """        require(stepTimeoutMillis in 100L..120_000L) { "Step timeout must be between 100 milliseconds and 2 minutes." }
    }"""
new_guard = """        require(stepTimeoutMillis in 100L..120_000L) { "Step timeout must be between 100 milliseconds and 2 minutes." }
        require(approvalTimeoutMillis in 100L..300_000L) { "Approval timeout must be between 100 milliseconds and 5 minutes." }
    }"""
if old_guard in source:
    source = source.replace(old_guard, new_guard, 1)
elif new_guard not in source:
    raise SystemExit("Unexpected AgentTaskExecutor timeout validation; refusing to patch.")

old_approval = """                    grant = approvalRequester.requestApproval(request)
                        ?: return block(step.id, "Owner approval was not granted.")
                    move(AgentTaskStatus.RUNNING, "Owner approved this exact tool call.")
                }
                val result = try {
                    withTimeout(minOf(stepTimeoutMillis, remainingTaskMillis)) {"""
new_approval = """                    grant = try {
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
                val result = try {
                    withTimeout(minOf(stepTimeoutMillis, remainingAfterApprovalMillis)) {"""
if old_approval in source:
    source = source.replace(old_approval, new_approval, 1)
elif new_approval not in source:
    raise SystemExit("Unexpected approval/tool execution boundary; refusing to patch.")

old_tool_timeout = """                } catch (timeout: TimeoutCancellationException) {
                    return fail(step.id, "Tool '${step.toolName}' exceeded its execution time limit.")
                }"""
new_tool_timeout = """                } catch (timeout: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    return fail(step.id, "Tool '${step.toolName}' exceeded its execution time limit.")
                }"""
if old_tool_timeout in source:
    source = source.replace(old_tool_timeout, new_tool_timeout, 1)
elif new_tool_timeout not in source:
    raise SystemExit("Unexpected tool timeout handler; refusing to patch.")

old_approval_transition = "AgentTaskStatus.AWAITING_APPROVAL to setOf(AgentTaskStatus.READY, AgentTaskStatus.RUNNING, AgentTaskStatus.BLOCKED, AgentTaskStatus.CANCELLED, AgentTaskStatus.NEEDS_USER_INPUT)"
new_approval_transition = "AgentTaskStatus.AWAITING_APPROVAL to setOf(AgentTaskStatus.READY, AgentTaskStatus.RUNNING, AgentTaskStatus.BLOCKED, AgentTaskStatus.PARTIALLY_COMPLETED, AgentTaskStatus.CANCELLED, AgentTaskStatus.NEEDS_USER_INPUT)"
if old_approval_transition in state_source:
    state_source = state_source.replace(old_approval_transition, new_approval_transition, 1)
elif new_approval_transition not in state_source:
    raise SystemExit("Unexpected AWAITING_APPROVAL transition set; refusing to patch.")

state_test = """
    @Test fun approvalWaitCanFinishWithPartialProgress() {
        val machine = AgentTaskStateMachine("task-approval-partial")
        machine.transition(AgentTaskStatus.PLANNING)
        machine.transition(AgentTaskStatus.VALIDATING)
        machine.transition(AgentTaskStatus.READY)
        machine.transition(AgentTaskStatus.RUNNING)
        machine.transition(AgentTaskStatus.AWAITING_APPROVAL)
        machine.transition(AgentTaskStatus.PARTIALLY_COMPLETED)
        assertEquals(AgentTaskStatus.PARTIALLY_COMPLETED, machine.status())
    }
"""
state_anchor = "    @Test fun terminalTaskCannotRestart()"
if state_test.strip() not in state_test_source:
    if state_anchor not in state_test_source:
        raise SystemExit("Could not find state-machine test insertion anchor.")
    state_test_source = state_test_source.replace(state_anchor, state_test + "\n" + state_anchor, 1)

new_test = '''
    @Test fun approvalWaitIsBoundedAndNeverExecutesAfterTimeout() = runBlocking {
        var sent = false
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("gmail.send", "Send mail.", mapOf("to" to AgentArgumentType.STRING), setOf("to"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE), AgentToolHandler { sent = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") })
        val plan = AgentTaskPlan("task-approval-timeout", "Send", listOf(AgentTaskStep("send", "gmail.send", "Send", mapOf("to" to "a@example.com"))))
        val result = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry), approvalTimeoutMillis = 100L)
            .execute(plan, "owner", AgentApprovalRequester { delay(5_000); null }, AgentToolResultVerifier { _, _ -> true })
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertFalse("External handler must not run after approval timeout", sent)
        assertTrue(result.failureReason.orEmpty().contains("approval timed out"))
        assertTrue(result.events.any { it.type == AgentExecutionEventType.APPROVAL_REQUIRED })
    }

    @Test fun parentCancellationDuringApprovalIsPropagated() = runBlocking {
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("gmail.send", "Send mail.", mapOf("to" to AgentArgumentType.STRING), setOf("to"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE), AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") })
        val plan = AgentTaskPlan("task-approval-cancel", "Send", listOf(AgentTaskStep("send", "gmail.send", "Send", mapOf("to" to "a@example.com"))))
        val events = mutableListOf<AgentExecutionEvent>()
        val job = launch {
            AgentTaskExecutor(registry, AgentTaskPlanValidator(registry), approvalTimeoutMillis = 5_000L)
                .execute(plan, "owner", AgentApprovalRequester { delay(5_000); null }, AgentToolResultVerifier { _, _ -> true }) { events += it }
        }
        delay(50)
        job.cancelAndJoin()
        assertTrue(events.any { it.type == AgentExecutionEventType.TASK_CANCELLED })
    }
'''
anchor = "    @Test fun cancellationIsReportedAndPropagated() = runBlocking {"
if new_test.strip() not in test_source:
    if anchor not in test_source:
        raise SystemExit("Could not find test insertion anchor.")
    test_source = test_source.replace(anchor, new_test + "\n" + anchor, 1)

old_code = "        versionCode = 269"
new_code = "        versionCode = 270"
old_name = '        versionName = "1.10.223"'
new_name = '        versionName = "1.10.224"'
if old_code in gradle_source:
    gradle_source = gradle_source.replace(old_code, new_code, 1)
elif new_code not in gradle_source:
    raise SystemExit("Unexpected versionCode; refusing to stamp Build270.")
if old_name in gradle_source:
    gradle_source = gradle_source.replace(old_name, new_name, 1)
elif new_name not in gradle_source:
    raise SystemExit("Unexpected versionName; refusing to stamp Build270.")

budget_test = '''
    @Test fun taskBudgetIncludesOwnerApprovalWait() = runBlocking {
        var elapsed = 0L
        var sent = false
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("gmail.send", "Send mail.", mapOf("to" to AgentArgumentType.STRING), setOf("to"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE), AgentToolHandler { sent = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") })
        val plan = AgentTaskPlan("task-approval-budget", "Send", listOf(AgentTaskStep("send", "gmail.send", "Send", mapOf("to" to "a@example.com"))))
        val result = AgentTaskExecutor(
            registry, AgentTaskPlanValidator(registry), elapsedClock = { elapsed },
            maxTaskDurationMillis = 1_000L, approvalTimeoutMillis = 5_000L
        ).execute(
            plan, "owner",
            AgentApprovalRequester { request ->
                approval.issueAfterOwnerConfirmation(request, "owner").also { elapsed = 1_500L }
            },
            AgentToolResultVerifier { _, _ -> true }
        )
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertFalse("External handler must not run after the task budget expires during approval", sent)
        assertTrue(result.failureReason.orEmpty().contains("time budget expired"))
    }
'''
budget_anchor = "    @Test fun cancellationIsReportedAndPropagated() = runBlocking {"
if budget_test.strip() not in test_source:
    if budget_anchor not in test_source:
        raise SystemExit("Could not find task-budget test insertion anchor.")
    test_source = test_source.replace(budget_anchor, budget_test + "\\n" + budget_anchor, 1)

executor.write_text(source)
tests.write_text(test_source)
state_machine.write_text(state_source)
state_tests.write_text(state_test_source)
gradle.write_text(gradle_source)
print("Build270 approval timeout, cancellation-boundary, tests and version stamp applied.")

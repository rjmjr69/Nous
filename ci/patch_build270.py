from pathlib import Path
import sys

root = Path(sys.argv[1])
executor = root / "app/src/main/java/com/aetherai/app/agent/AgentTaskExecutor.kt"
tests = root / "app/src/test/java/com/aetherai/app/agent/AgentTaskExecutorTest.kt"
gradle = root / "app/build.gradle.kts"
source = executor.read_text()
test_source = tests.read_text()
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

executor.write_text(source)
tests.write_text(test_source)
gradle.write_text(gradle_source)
print("Build270 approval timeout, cancellation-boundary, tests and version stamp applied.")

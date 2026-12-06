package com.aetherai.app.agent

import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AgentTaskExecutorTest {
    private fun setup(): Triple<AgentToolRegistry, AgentApprovalGrantManager, AgentTaskPlanValidator> {
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("local.read", "Read an item.", mapOf("id" to AgentArgumentType.STRING), setOf("id"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "read ${it["id"]}") })
        registry.register(AgentToolSpec("gmail.send", "Send a message.", mapOf("to" to AgentArgumentType.STRING), setOf("to"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE), AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") })
        return Triple(registry, approval, AgentTaskPlanValidator(registry))
    }

    @Test fun executesOrderedStepsAndVerifiesEveryResult() = runBlocking {
        val (registry, _, validator) = setup()
        val executor = AgentTaskExecutor(registry, validator)
        val plan = AgentTaskPlan("task-1", "Read two items", listOf(
            AgentTaskStep("one", "local.read", "Read first", mapOf("id" to "1")),
            AgentTaskStep("two", "local.read", "Read second", mapOf("id" to "2"), listOf("one"))
        ))
        val events = mutableListOf<AgentExecutionEvent>()
        val result = executor.execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, toolResult -> toolResult.status == AgentToolResultStatus.SUCCEEDED }) { events += it }
        assertEquals(AgentTaskStatus.COMPLETED, result.status)
        assertEquals(2, result.stepResults.size)
        assertEquals(2, result.stepResults.count { it.verified })
        assertTrue(events.any { it.type == AgentExecutionEventType.TASK_COMPLETED })
    }

    @Test fun exactApprovalGrantIsRequestedAndConsumedForExternalAction() = runBlocking {
        val (registry, approval, validator) = setup()
        val executor = AgentTaskExecutor(registry, validator)
        val plan = AgentTaskPlan("task-2", "Send a message", listOf(AgentTaskStep("send", "gmail.send", "Send message", mapOf("to" to "a@example.com"))))
        val result = executor.execute(plan, "owner", AgentApprovalRequester { request -> approval.issueAfterOwnerConfirmation(request, "owner") }, AgentToolResultVerifier { _, toolResult -> toolResult.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.COMPLETED, result.status)
        assertTrue(result.events.any { it.type == AgentExecutionEventType.APPROVAL_REQUIRED })
    }

    @Test fun deniedApprovalBlocksBeforeExternalHandler() = runBlocking {
        var sent = false
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("gmail.send", "Send mail.", mapOf("to" to AgentArgumentType.STRING), setOf("to"), AgentActionRisk.EXTERNAL_WRITE, AgentToolAvailability.AVAILABLE, targetArgument = "to", destinationArgument = "to", cost = CapabilityCost.FREE), AgentToolHandler { sent = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") })
        val validator = AgentTaskPlanValidator(registry)
        val plan = AgentTaskPlan("task-3", "Send", listOf(AgentTaskStep("send", "gmail.send", "Send", mapOf("to" to "a@example.com"))))
        val result = AgentTaskExecutor(registry, validator).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, _ -> true })
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertFalse(sent)
    }

    @Test fun approvalDeniedAfterEarlierStepReportsPartialCompletion() = runBlocking {
        val (registry, _, validator) = setup()
        val plan = AgentTaskPlan("task-partial-approval", "Read then send", listOf(
            AgentTaskStep("read", "local.read", "Read first", mapOf("id" to "1")),
            AgentTaskStep("send", "gmail.send", "Send message", mapOf("to" to "a@example.com"), listOf("read"))
        ))
        val result = AgentTaskExecutor(registry, validator).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, r -> r.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.PARTIALLY_COMPLETED, result.status)
        assertEquals(1, result.stepResults.count { it.verified })
    }

    @Test fun taskWideBudgetLimitsEachStepToRemainingTime() = runBlocking {
        var elapsed = 0L
        val (registry, _, validator) = setup()
        registry.register(AgentToolSpec("local.advance", "Advance fake clock.", availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { elapsed = 1_500L; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "advanced") })
        val plan = AgentTaskPlan("task-budget", "Two steps", listOf(
            AgentTaskStep("one", "local.advance", "Advance", emptyMap()),
            AgentTaskStep("two", "local.read", "Read", mapOf("id" to "2"), listOf("one"))
        ))
        val result = AgentTaskExecutor(registry, validator, elapsedClock = { elapsed }, maxTaskDurationMillis = 1_000L).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, r -> r.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.PARTIALLY_COMPLETED, result.status)
        assertEquals(1, result.stepResults.count { it.verified })
    }

    @Test fun unverifiedToolResultCannotCompleteTask() = runBlocking {
        val (registry, _, validator) = setup()
        val plan = AgentTaskPlan("task-4", "Read", listOf(AgentTaskStep("one", "local.read", "Read", mapOf("id" to "1"))))
        val result = AgentTaskExecutor(registry, validator).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, _ -> false })
        assertEquals(AgentTaskStatus.FAILED, result.status)
        assertFalse(result.stepResults.any { it.verified })
    }

    @Test fun laterFailureReportsPartialCompletion() = runBlocking {
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("local.read", "Read.", mapOf("id" to AgentArgumentType.STRING), setOf("id"), availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { if (it["id"] == "2") AgentToolResult(AgentToolResultStatus.FAILED, "second failed") else AgentToolResult(AgentToolResultStatus.SUCCEEDED, "first ok") })
        val plan = AgentTaskPlan("task-5", "Two reads", listOf(AgentTaskStep("one", "local.read", "First", mapOf("id" to "1")), AgentTaskStep("two", "local.read", "Second", mapOf("id" to "2"), listOf("one"))))
        val result = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, r -> r.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.PARTIALLY_COMPLETED, result.status)
        assertEquals(1, result.stepResults.count { it.verified })
    }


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

    @Test fun cancellationIsReportedAndPropagated() = runBlocking {
        val approval = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }
        registry.register(AgentToolSpec("local.wait", "Wait.", availability = AgentToolAvailability.AVAILABLE, cost = CapabilityCost.FREE), AgentToolHandler { delay(5_000); AgentToolResult(AgentToolResultStatus.SUCCEEDED, "done") })
        val plan = AgentTaskPlan("task-6", "Wait", listOf(AgentTaskStep("wait", "local.wait", "Wait", emptyMap())))
        val events = mutableListOf<AgentExecutionEvent>()
        val job = launch { AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(plan, "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, _ -> true }) { events += it } }
        delay(50)
        job.cancelAndJoin()
        assertTrue(events.any { it.type == AgentExecutionEventType.TASK_CANCELLED })
    }

    @Test fun cancellationDuringResultVerificationIsReportedAndPropagated() = runBlocking {
        val (registry, _, validator) = setup()
        val plan = AgentTaskPlan(
            "task-verifier-cancel",
            "Read",
            listOf(AgentTaskStep("one", "local.read", "Read", mapOf("id" to "1")))
        )
        val events = mutableListOf<AgentExecutionEvent>()
        val job = launch {
            AgentTaskExecutor(registry, validator).execute(
                plan,
                "owner",
                AgentApprovalRequester { null },
                AgentToolResultVerifier { _, _ ->
                    delay(5_000)
                    true
                }
            ) { events += it }
        }
        delay(50)
        job.cancelAndJoin()
        assertTrue(events.any { it.type == AgentExecutionEventType.TASK_CANCELLED })
        assertFalse(events.any { it.type == AgentExecutionEventType.TASK_FAILED })
    }

    @Test fun orchestratorValidatesUntrustedPlannerOutput() = runBlocking {
        val (registry, _, validator) = setup()
        val plan = AgentTaskPlan("task-7", "Read", listOf(AgentTaskStep("one", "local.read", "Read", mapOf("id" to "1"))))
        val orchestrator = AgentTaskOrchestrator(AgentTaskPlanner { goal, max -> check(goal == "Read"); check(max == 12); plan }, AgentTaskExecutor(registry, validator))
        val result = orchestrator.execute("Read", "owner", AgentApprovalRequester { null }, AgentToolResultVerifier { _, r -> r.status == AgentToolResultStatus.SUCCEEDED })
        assertEquals(AgentTaskStatus.COMPLETED, result.status)
    }
}

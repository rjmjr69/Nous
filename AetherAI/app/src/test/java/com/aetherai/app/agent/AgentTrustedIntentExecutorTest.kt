package com.aetherai.app.agent

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AgentTrustedIntentExecutorTest {
    @Test fun plannerGoalDriftIsBlockedBeforeAnyToolRuns() = runBlocking {
        val approvals = AgentApprovalGrantManager({ it == "owner" })
        val registry = AgentToolRegistry(GuestSessionManager(), approvals) { it == "owner" }
        var executions = 0
        registry.register(
            AgentToolSpec("local.read", "Read a local test item.", mapOf("id" to AgentArgumentType.STRING),
                setOf("id"), availability = AgentToolAvailability.AVAILABLE),
            AgentToolHandler {
                executions += 1
                AgentToolResult(AgentToolResultStatus.SUCCEEDED, "read")
            }
        )
        val plan = AgentTaskPlan("task-locked", "Read a different item", listOf(
            AgentTaskStep("read", "local.read", "Read item", mapOf("id" to "one"))
        ))
        val lock = AgentTrustedTaskIntent.create("task-locked", "Read the requested item", "owner")!!
        val result = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry)).execute(
            plan, "owner", AgentApprovalRequester { null },
            AgentToolResultVerifier { _, _ -> true }, trustedIntent = lock
        )
        assertEquals(AgentTaskStatus.BLOCKED, result.status)
        assertEquals(0, executions)

        // A rejected drift attempt consumes its one-shot intent; the positive control gets a fresh grant.
        val matchingPlan = plan.copy(taskId = "task-matching", goal = "Read the requested item")
        val matchingLock = AgentTrustedTaskIntent.create("task-matching", "Read the requested item", "owner")!!
        val matchingResult = AgentTaskExecutor(registry, AgentTaskPlanValidator(registry, ownerSessionIdProvider = { "owner" })).execute(
            matchingPlan, "owner", AgentApprovalRequester { null },
            AgentToolResultVerifier { _, _ -> true }, trustedIntent = matchingLock
        )
        assertEquals(AgentTaskStatus.COMPLETED, matchingResult.status)
        assertEquals(1, executions)
    }
}

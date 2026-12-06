package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentTaskPlanValidatorTest {
    private fun registry(availability: AgentToolAvailability = AgentToolAvailability.AVAILABLE): AgentToolRegistry {
        val approval = AgentApprovalGrantManager({ it == "owner" })
        return AgentToolRegistry(GuestSessionManager(), approval) { it == "owner" }.apply {
            register(AgentToolSpec("local.read", "Read a local test item.", mapOf("id" to AgentArgumentType.STRING), setOf("id"), availability = availability, cost = CapabilityCost.FREE), AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "read") })
        }
    }

    @Test fun acceptsValidOrderedPlan() {
        val registry = registry()
        val plan = AgentTaskPlan("task-1", "Read two items", listOf(
            AgentTaskStep("one", "local.read", "Read first", mapOf("id" to "1")),
            AgentTaskStep("two", "local.read", "Read second", mapOf("id" to "2"), listOf("one"))
        ))
        assertTrue(AgentTaskPlanValidator(registry).validate(plan).valid)
    }

    @Test fun rejectsUnknownToolAndInvalidArguments() {
        val registry = registry()
        val plan = AgentTaskPlan("task-2", "Bad tool", listOf(AgentTaskStep("one", "unknown.tool", "No tool", mapOf("id" to "1"))))
        assertFalse(AgentTaskPlanValidator(registry).validate(plan).valid)
        val badArgs = plan.copy(steps = listOf(AgentTaskStep("one", "local.read", "Bad arg", mapOf("id" to 42))))
        assertFalse(AgentTaskPlanValidator(registry).validate(badArgs).valid)
    }

    @Test fun rejectsForwardDependenciesAndDuplicateIds() {
        val registry = registry()
        val forward = AgentTaskPlan("task-3", "Forward", listOf(
            AgentTaskStep("one", "local.read", "First", mapOf("id" to "1"), listOf("two")),
            AgentTaskStep("two", "local.read", "Second", mapOf("id" to "2"))
        ))
        assertFalse(AgentTaskPlanValidator(registry).validate(forward).valid)
        val duplicate = forward.copy(steps = listOf(
            AgentTaskStep("same", "local.read", "First", mapOf("id" to "1")),
            AgentTaskStep("same", "local.read", "Second", mapOf("id" to "2"))
        ))
        assertFalse(AgentTaskPlanValidator(registry).validate(duplicate).valid)
    }

    @Test fun rejectsUnavailableToolsAndOversizedPlans() {
        val unavailable = registry(AgentToolAvailability.NEEDS_CONNECTION)
        val plan = AgentTaskPlan("task-4", "Unavailable", listOf(AgentTaskStep("one", "local.read", "Read", mapOf("id" to "1"))))
        assertFalse(AgentTaskPlanValidator(unavailable).validate(plan).valid)
        val available = registry()
        val many = (1..13).map { AgentTaskStep("s$it", "local.read", "Read", mapOf("id" to it.toString())) }
        assertFalse(AgentTaskPlanValidator(available).validate(plan.copy(steps = many)).valid)
    }
}

package com.aetherai.app.agent

import org.junit.Assert.*
import org.junit.Test

class AgentTaskStateMachineTest {
    @Test fun followsValidPlanExecutionVerificationLifecycle() {
        val machine = AgentTaskStateMachine("task-1") { 100L }
        listOf(AgentTaskStatus.PLANNING, AgentTaskStatus.VALIDATING, AgentTaskStatus.READY, AgentTaskStatus.RUNNING, AgentTaskStatus.VERIFYING, AgentTaskStatus.COMPLETED).forEach { machine.transition(it) }
        assertEquals(AgentTaskStatus.COMPLETED, machine.status())
        assertEquals(6, machine.events().size)
    }

    @Test fun approvalCanPauseAndResumeTask() {
        val machine = AgentTaskStateMachine("task-2")
        machine.transition(AgentTaskStatus.PLANNING)
        machine.transition(AgentTaskStatus.VALIDATING)
        machine.transition(AgentTaskStatus.AWAITING_APPROVAL)
        machine.transition(AgentTaskStatus.READY)
        assertEquals(AgentTaskStatus.READY, machine.status())
    }

    @Test fun runningTaskCanPauseForApprovalAndResume() {
        val machine = AgentTaskStateMachine("task-approval")
        machine.transition(AgentTaskStatus.PLANNING)
        machine.transition(AgentTaskStatus.VALIDATING)
        machine.transition(AgentTaskStatus.READY)
        machine.transition(AgentTaskStatus.RUNNING)
        machine.transition(AgentTaskStatus.AWAITING_APPROVAL)
        machine.transition(AgentTaskStatus.RUNNING)
        assertEquals(AgentTaskStatus.RUNNING, machine.status())
    }

    @Test fun userInputCanReturnTaskToPlanning() {
        val machine = AgentTaskStateMachine("task-input")
        machine.transition(AgentTaskStatus.PLANNING)
        machine.transition(AgentTaskStatus.NEEDS_USER_INPUT)
        machine.transition(AgentTaskStatus.PLANNING)
        assertEquals(AgentTaskStatus.PLANNING, machine.status())
    }

    @Test fun invalidTransitionIsRejected() {
        val machine = AgentTaskStateMachine("task-3")
        assertThrows(IllegalArgumentException::class.java) { machine.transition(AgentTaskStatus.COMPLETED) }
        assertEquals(AgentTaskStatus.DRAFT, machine.status())
        assertTrue(machine.events().isEmpty())
    }

    @Test fun verificationCanBeCancelledSafely() {
        val machine = AgentTaskStateMachine("task-verify-cancel")
        machine.transition(AgentTaskStatus.PLANNING)
        machine.transition(AgentTaskStatus.VALIDATING)
        machine.transition(AgentTaskStatus.READY)
        machine.transition(AgentTaskStatus.RUNNING)
        machine.transition(AgentTaskStatus.VERIFYING)
        machine.transition(AgentTaskStatus.CANCELLED)
        assertEquals(AgentTaskStatus.CANCELLED, machine.status())
    }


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

    @Test fun terminalTaskCannotRestart() {
        val machine = AgentTaskStateMachine("task-4")
        machine.transition(AgentTaskStatus.CANCELLED)
        assertThrows(IllegalArgumentException::class.java) { machine.transition(AgentTaskStatus.PLANNING) }
    }
}

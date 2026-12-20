package com.aetherai.app.agent

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.SimpleTool
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.testing.tools.*
import ai.koog.agents.testing.withTesting
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.serialization.typeToken
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Isolated Koog 1.4.0 compatibility spike.
 *
 * Tests typed graph construction and a deterministic tool call through an explicit NOUS
 * owner-approval gate. No model, network, credential or production provider is used.
 */
class KoogWorkflowSpikeTest {

    @Test
    fun typedGraphStrategyBuildsWithoutModelOrNetwork() {
        val graph = strategy<String, String>("nous_jarvis_koog_spike") {
            nodeStart then nodeFinish
        }

        assertNotNull(graph)
    }

    @Test
    fun realToolExecutionCannotCrossTheNousOwnerApprovalGate() = runTest {
        val denied = runGatedAction(approved = false)
        assertEquals(1, denied.toolAttempts)
        assertEquals(0, denied.sideEffects)

        val approved = runGatedAction(approved = true)
        assertEquals(1, approved.toolAttempts)
        assertEquals(1, approved.sideEffects)
    }

    private suspend fun runGatedAction(approved: Boolean): ActionRun {
        var toolAttempts = 0
        var sideEffects = 0
        val actionTool = OwnerApprovalGatedTool(
            isOwnerApproved = { approved },
            onAttempt = { toolAttempts += 1 },
            onExecute = { sideEffects += 1 }
        )
        val registry = ToolRegistry {
            tool(actionTool)
        }
        val mockExecutor = getMockExecutor(registry) {
            mockLLMToolCall(actionTool, OwnerApprovalGatedTool.Args("send_message")) onRequestEquals "Run the action"
            mockLLMAnswer("Finished").asDefaultResponse
        }
        val agent = AIAgent(
            promptExecutor = mockExecutor,
            toolRegistry = registry,
            llmModel = OpenAIModels.Chat.GPT4o
        ) {
            withTesting()
        }

        agent.run("Run the action")
        return ActionRun(toolAttempts, sideEffects)
    }

    private data class ActionRun(val toolAttempts: Int, val sideEffects: Int)

    private class OwnerApprovalGatedTool(
        private val isOwnerApproved: () -> Boolean,
        private val onAttempt: () -> Unit,
        private val onExecute: () -> Unit
    ) : SimpleTool<OwnerApprovalGatedTool.Args>(
        argsType = typeToken<Args>(),
        name = "nous_owner_approval_gated_action",
        description = "Executes a NOUS action only after explicit owner approval."
    ) {
        @Serializable
        data class Args(val action: String)

        override suspend fun execute(args: Args): String {
            onAttempt()
            if (!isOwnerApproved()) return "BLOCKED:OWNER_APPROVAL_REQUIRED"
            onExecute()
            return "EXECUTED:${args.action}"
        }
    }
}

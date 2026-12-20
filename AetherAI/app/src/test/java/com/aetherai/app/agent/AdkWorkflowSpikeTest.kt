package com.aetherai.app.agent

import com.google.adk.kt.apps.App
import com.google.adk.kt.runners.InMemoryRunner
import com.google.adk.kt.types.Content
import com.google.adk.kt.types.Role
import com.google.adk.kt.workflow.Start
import com.google.adk.kt.workflow.node
import com.google.adk.kt.workflow.workflow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Isolated ADK 2.2.0 compatibility spike.
 *
 * This workflow intentionally uses no LLM, network, external tool, credential or side effect.
 * It tests whether the published Android core artifact can execute a deterministic Kotlin
 * workflow inside NOUS's current Android/Kotlin dependency graph.
 */
class AdkWorkflowSpikeTest {

    @Test
    fun deterministicWorkflowExecutesWithoutModelOrNetwork() = runBlocking {
        val normalize = node<Content, String>("normalize") { _, message ->
            message.parts.mapNotNull { it.text }.joinToString(" ").trim().uppercase()
        }
        val label = node<String, String>("label") { _, text ->
            "JARVIS:$text"
        }
        var ownerApproved = false
        var actionExecutions = 0
        val ownerApprovalGate = node<String, String>("owner_approval_gate") { _, text ->
            if (!ownerApproved) {
                "BLOCKED:OWNER_APPROVAL_REQUIRED"
            } else {
                actionExecutions += 1
                "EXECUTED:$text"
            }
        }
        val workflow = workflow("nous_jarvis_spike") {
            chain(Start, normalize, label, ownerApprovalGate)
        }

        val deniedRunner = InMemoryRunner(
            app = App(appName = "nous_jarvis_spike_denied", rootNode = workflow)
        )
        val deniedEvents = deniedRunner.runAsync(
            userId = "spike-owner",
            sessionId = "denied-session",
            newMessage = Content.fromText(Role.USER, "hello jarvis"),
        ).toList()
        assertEquals("BLOCKED:OWNER_APPROVAL_REQUIRED", deniedEvents.last { it.output != null }.output)
        assertEquals(0, actionExecutions)

        ownerApproved = true
        val approvedRunner = InMemoryRunner(
            app = App(appName = "nous_jarvis_spike_approved", rootNode = workflow)
        )
        val approvedEvents = approvedRunner.runAsync(
            userId = "spike-owner",
            sessionId = "approved-session",
            newMessage = Content.fromText(Role.USER, "hello jarvis"),
        ).toList()
        assertEquals("EXECUTED:JARVIS:HELLO JARVIS", approvedEvents.last { it.output != null }.output)
        assertEquals(1, actionExecutions)
    }
}

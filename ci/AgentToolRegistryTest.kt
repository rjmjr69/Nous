package com.aetherai.app.agent

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentToolRegistryTest {
    @Test
    fun consequentialActionRequiresApprovalBeforeHandlerRuns() = runBlocking {
        var executed = false
        val registry = AgentToolRegistry()
        registry.register(
            AgentToolSpec(
                name = "gmail.send",
                description = "Send an email message.",
                argumentTypes = mapOf("to" to AgentArgumentType.STRING, "body" to AgentArgumentType.STRING),
                requiredArguments = setOf("to", "body"),
                risk = AgentActionRisk.EXTERNAL_WRITE,
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Sent.") }
        )
        val gated = registry.execute("gmail.send", mapOf("to" to "person@example.com", "body" to "Hello"))
        assertEquals(AgentToolResultStatus.NEEDS_APPROVAL, gated.status)
        assertFalse(executed)
        val approved = registry.execute("gmail.send", mapOf("to" to "person@example.com", "body" to "Hello"), userApproved = true)
        assertEquals(AgentToolResultStatus.SUCCEEDED, approved.status)
        assertTrue(executed)
    }

    @Test
    fun validatesRequiredAndTypedArgumentsBeforeCallingHandler() = runBlocking {
        var executed = false
        val registry = AgentToolRegistry()
        registry.register(
            AgentToolSpec(
                name = "files.search",
                description = "Search connected files.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING, "limit" to AgentArgumentType.NUMBER),
                requiredArguments = setOf("query"),
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Found.") }
        )
        val result = registry.execute("files.search", mapOf("query" to 42))
        assertEquals(AgentToolResultStatus.INVALID_ARGUMENTS, result.status)
        assertFalse(executed)
    }

    @Test
    fun unavailableCapabilityExplainsWhatIsMissingInsteadOfPretendingToRun() = runBlocking {
        val registry = AgentToolRegistry()
        registry.register(
            AgentToolSpec(
                name = "gmail.search",
                description = "Search Gmail messages.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                availability = AgentToolAvailability.NEEDS_CONNECTION
            )
        )
        val result = registry.execute("gmail.search", mapOf("query" to "forms"))
        assertEquals(AgentToolResultStatus.UNAVAILABLE, result.status)
        assertTrue(result.message.contains("account connection"))
    }
}

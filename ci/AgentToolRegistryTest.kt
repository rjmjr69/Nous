package com.aetherai.app.agent

import kotlinx.coroutines.CancellationException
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
        val args = mapOf("to" to "person@example.com", "body" to "Hello")
        val gated = registry.execute("gmail.send", args)
        assertEquals(AgentToolResultStatus.NEEDS_APPROVAL, gated.status)
        assertFalse(executed)
        val approved = registry.execute("gmail.send", args, userApproved = true)
        assertEquals(AgentToolResultStatus.SUCCEEDED, approved.status)
        assertTrue(executed)
    }

    @Test
    fun localWritesAlsoRequireApproval() = runBlocking {
        var executed = false
        val registry = AgentToolRegistry()
        registry.register(
            AgentToolSpec(
                name = "workspace.save",
                description = "Save a workspace file.",
                argumentTypes = mapOf("path" to AgentArgumentType.STRING),
                requiredArguments = setOf("path"),
                risk = AgentActionRisk.LOCAL_WRITE,
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { executed = true; AgentToolResult(AgentToolResultStatus.SUCCEEDED, "Saved.") }
        )
        val result = registry.execute("workspace.save", mapOf("path" to "notes.txt"))
        assertEquals(AgentToolResultStatus.NEEDS_APPROVAL, result.status)
        assertFalse(executed)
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
    fun rejectsNonFiniteNumbers() = runBlocking {
        val registry = AgentToolRegistry()
        registry.register(
            AgentToolSpec(
                name = "math.evaluate",
                description = "Evaluate a bounded numeric input.",
                argumentTypes = mapOf("value" to AgentArgumentType.NUMBER),
                requiredArguments = setOf("value"),
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        assertEquals(
            AgentToolResultStatus.INVALID_ARGUMENTS,
            registry.execute("math.evaluate", mapOf("value" to Double.NaN)).status
        )
        assertEquals(
            AgentToolResultStatus.INVALID_ARGUMENTS,
            registry.execute("math.evaluate", mapOf("value" to Double.POSITIVE_INFINITY)).status
        )
    }

    @Test
    fun rejectsOversizedStrings() = runBlocking {
        val registry = AgentToolRegistry()
        registry.register(
            AgentToolSpec(
                name = "files.search",
                description = "Search connected files.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        assertEquals(
            AgentToolResultStatus.INVALID_ARGUMENTS,
            registry.execute("files.search", mapOf("query" to "x".repeat(16_385))).status
        )
    }

    @Test
    fun cancellationPropagatesInsteadOfBecomingToolFailure() = runBlocking {
        val registry = AgentToolRegistry()
        registry.register(
            AgentToolSpec(
                name = "test.cancel",
                description = "Cancellation test.",
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { throw CancellationException("cancelled") }
        )
        var propagated = false
        try {
            registry.execute("test.cancel", emptyMap())
        } catch (_: CancellationException) {
            propagated = true
        }
        assertTrue(propagated)
    }

    @Test
    fun internalExceptionMessageIsNotReturnedToModel() = runBlocking {
        val registry = AgentToolRegistry()
        registry.register(
            AgentToolSpec(
                name = "test.failure",
                description = "Failure sanitization test.",
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { throw IllegalStateException("private token path /secret") }
        )
        val result = registry.execute("test.failure", emptyMap())
        assertEquals(AgentToolResultStatus.FAILED, result.status)
        assertEquals("Tool execution failed.", result.message)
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

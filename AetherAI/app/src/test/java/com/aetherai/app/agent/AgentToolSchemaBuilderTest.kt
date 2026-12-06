package com.aetherai.app.agent

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentToolSchemaBuilderTest {
    @Test
    fun emitsStrictObjectSchemaFromAppOwnedSpec() {
        val spec = AgentToolSpec(
            name = "nous.web_search",
            description = "Search public sources.",
            argumentTypes = mapOf(
                "query" to AgentArgumentType.STRING,
                "limit" to AgentArgumentType.NUMBER,
                "includeArchived" to AgentArgumentType.BOOLEAN
            ),
            requiredArguments = setOf("query", "limit"),
            risk = AgentActionRisk.READ_ONLY,
            availability = AgentToolAvailability.AVAILABLE
        )

        val definition = AgentToolSchemaBuilder.fromSpec(spec)
        val schema = JSONObject(definition.parametersJson)
        val properties = schema.getJSONObject("properties")

        assertEquals("nous.web_search", definition.name)
        assertEquals("object", schema.getString("type"))
        assertFalse(schema.getBoolean("additionalProperties"))
        assertEquals("string", properties.getJSONObject("query").getString("type"))
        assertEquals("number", properties.getJSONObject("limit").getString("type"))
        assertEquals("boolean", properties.getJSONObject("includeArchived").getString("type"))
        assertEquals("limit", schema.getJSONArray("required").getString(0))
        assertEquals("query", schema.getJSONArray("required").getString(1))
    }

    @Test
    fun doesNotAdvertiseToolsWithoutTrustedHandlers() {
        val grants = AgentApprovalGrantManager({ false })
        val registry = AgentToolRegistry(GuestSessionManager(), grants) { it == "owner-1" }
        registry.register(
            AgentToolSpec(
                name = "nous.unavailable",
                description = "Not wired.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                availability = AgentToolAvailability.AVAILABLE
            )
        )

        assertTrue(AgentToolSchemaBuilder.executableDefinitions(registry, "owner-1").isEmpty())

        registry.register(
            AgentToolSpec(
                name = "nous.read",
                description = "Wired read-only handler.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                risk = AgentActionRisk.READ_ONLY,
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        assertEquals(
            listOf("nous.read"),
            AgentToolSchemaBuilder.executableDefinitions(registry, "owner-1").map { it.name }
        )
    }


    @Test
    fun chatAdvertisementIncludesOnlyExecutableReadOnlyTools() {
        val grants = AgentApprovalGrantManager({ false })
        val registry = AgentToolRegistry(GuestSessionManager(), grants) { true }
        registry.register(
            AgentToolSpec(
                name = "nous.read",
                description = "Read-only test capability.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                risk = AgentActionRisk.READ_ONLY,
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        registry.register(
            AgentToolSpec(
                name = "gmail.send",
                description = "Approval-gated external write.",
                argumentTypes = mapOf("to" to AgentArgumentType.STRING),
                requiredArguments = setOf("to"),
                risk = AgentActionRisk.EXTERNAL_WRITE,
                availability = AgentToolAvailability.AVAILABLE,
                targetArgument = "to",
                destinationArgument = "to"
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") }
        )

        assertEquals(
            listOf("nous.read"),
            AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry, "owner-1").map { it.name }
        )
    }

    @Test
    fun rejectsExtraArgumentsAtRegistryBoundary() {
        val grants = AgentApprovalGrantManager({ false })
        val registry = AgentToolRegistry(GuestSessionManager(), grants) { false }
        registry.register(
            AgentToolSpec(
                name = "nous.read",
                description = "Read-only test tool.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )

        assertTrue(registry.validateArgumentsFor("nous.read", mapOf("query" to "ok")).isEmpty())
        assertTrue(registry.validateArgumentsFor("nous.read", mapOf("query" to "ok", "extra" to "no")).isNotEmpty())
    }
}

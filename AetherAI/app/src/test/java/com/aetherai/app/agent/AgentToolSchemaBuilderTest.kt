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

        assertTrue(AgentToolSchemaBuilder.executableDefinitions(registry).isEmpty())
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
    fun chatOnlyAdvertisesTheExactOwnerApprovedLocalNoteAfterExplicitIntentGate() {
        val grants = AgentApprovalGrantManager({ false })
        val registry = AgentToolRegistry(GuestSessionManager(), grants) { it == "owner-1" }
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
                name = "nous.notes.create",
                description = "Create an encrypted private note after approval.",
                argumentTypes = mapOf(
                    "title" to AgentArgumentType.STRING,
                    "body" to AgentArgumentType.STRING,
                    "destination" to AgentArgumentType.STRING
                ),
                requiredArguments = setOf("title", "body", "destination"),
                risk = AgentActionRisk.LOCAL_WRITE,
                availability = AgentToolAvailability.AVAILABLE,
                targetArgument = "title",
                destinationArgument = "destination",
                cost = CapabilityCost.FREE,
                approvalPreviewArguments = listOf("title", "body")
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "saved") }
        )
        registry.register(
            AgentToolSpec(
                name = "filesystem.write",
                description = "Arbitrary local write.",
                argumentTypes = mapOf("path" to AgentArgumentType.STRING),
                requiredArguments = setOf("path"),
                risk = AgentActionRisk.LOCAL_WRITE,
                availability = AgentToolAvailability.AVAILABLE,
                targetArgument = "path"
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "written") }
        )
        val withoutIntent = AgentToolSchemaBuilder.executableChatDefinitions(registry, "owner-1")
        assertEquals(listOf("nous.read"), withoutIntent.map { it.name })
        val withIntent = AgentToolSchemaBuilder.executableChatDefinitions(
            registry, "owner-1", includeOwnerApprovedNote = true
        )
        assertEquals(listOf("nous.read", "nous.notes.create"), withIntent.map { it.name })
        assertFalse(withIntent.any { it.name == "filesystem.write" })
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

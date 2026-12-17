package com.aetherai.app.agent

import com.aetherai.app.data.McpToolDefinitionSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class McpCapabilityCatalogSourceTest {
    private fun entry(
        serverId: String,
        endpoint: String,
        toolName: String,
        ownerApproved: Boolean = true,
        connectionReady: Boolean = true,
        protocolVersion: String = "2025-11-25"
    ) = McpCapabilityCatalogEntry(
        definition = McpToolDefinitionSnapshot(
            serverId = serverId,
            endpointUrl = endpoint,
            toolName = toolName,
            description = "Read-only host-reviewed tool definition for $toolName.",
            inputSchemaJson = """{"type":"object","properties":{}}""",
            outputSchemaJson = """{"type":"object"}""",
            annotationsJson = """{"readOnlyHint":true}"""
        ),
        protocolVersion = protocolVersion,
        connectionReady = connectionReady,
        ownerApproved = ownerApproved,
        cost = CapabilityCost.FREE,
        lastVerifiedAtMillis = 10_000L
    )

    @Test
    fun context7DocsWorkflowRequiresApprovalOfResolverAndQueryDefinitions() {
        val query = entry("builtin_context7_mcp", McpContext.CONTEXT7, "query-docs")
        val resolver = entry(
            "builtin_context7_mcp",
            McpContext.CONTEXT7,
            "resolve-library-id",
            ownerApproved = false
        )
        val docs = McpCapabilityCatalogSource { listOf(query, resolver) }
            .snapshot().single()

        assertEquals(CapabilityState.NEEDS_OWNER_DECISION, docs.state)
        assertEquals(CapabilityTrust.REVIEW_REQUIRED, docs.trust)
        assertTrue(docs.endpointFingerprint!!.contains("dependency-sha256:"))
    }

    @Test
    fun context7DocsWorkflowIsReadyOnlyWhenBothDefinitionsAreApprovedAndConnected() {
        val query = entry("builtin_context7_mcp", McpContext.CONTEXT7, "query-docs")
        val resolver = entry("builtin_context7_mcp", McpContext.CONTEXT7, "resolve-library-id")
        val docs = McpCapabilityCatalogSource { listOf(query, resolver) }
            .snapshot().single()

        assertEquals(CapabilityState.READY, docs.state)
        assertEquals(CapabilityTrust.OWNER_APPROVED, docs.trust)
        assertTrue(docs.endpointFingerprint!!.contains("dependency-sha256:"))
    }

    @Test
    fun penpotInspectionRequiresReviewedFixedScriptBridge() {
        val inspection = entry("builtin_penpot_mcp", McpContext.PENPOT, "nous_penpot_file_overview")
        val bridge = entry(
            "builtin_penpot_mcp",
            McpContext.PENPOT,
            "execute_code",
            ownerApproved = false
        )
        val projected = McpCapabilityCatalogSource { listOf(inspection, bridge) }
            .snapshot()
        val descriptor = projected.single()

        assertEquals(CapabilityState.NEEDS_OWNER_DECISION, descriptor.state)
        assertEquals(CapabilityTrust.REVIEW_REQUIRED, descriptor.trust)
        assertTrue(descriptor.endpointFingerprint!!.contains("dependency-sha256:"))
        assertFalse(projected.any { it.title.contains("execute_code") })
    }

    @Test
    fun penpotInspectionFingerprintIncludesApprovedBridgeDefinition() {
        val inspection = entry("builtin_penpot_mcp", McpContext.PENPOT, "nous_penpot_file_overview")
        val bridge = entry("builtin_penpot_mcp", McpContext.PENPOT, "execute_code")
        val descriptor = McpCapabilityCatalogSource { listOf(inspection, bridge) }
            .snapshot().single()

        assertEquals(CapabilityState.READY, descriptor.state)
        assertEquals(CapabilityTrust.OWNER_APPROVED, descriptor.trust)
        assertTrue(descriptor.endpointFingerprint!!.contains("dependency-sha256:"))
    }

    @Test
    fun duplicateDefinitionsFailClosedInsteadOfKeepingFirst() {
        val duplicate = entry("builtin_context7_mcp", McpContext.CONTEXT7, "query-docs")
        try {
            McpCapabilityCatalogSource { listOf(duplicate, duplicate) }.snapshot()
            throw AssertionError("Expected duplicate MCP definition to be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected: duplicate live definitions are ambiguous and must fail closed.
        }
    }

    @Test
    fun penpotInspectionWithoutBridgeRemainsUnimplemented() {
        val inspection = entry("builtin_penpot_mcp", McpContext.PENPOT, "nous_penpot_file_overview")
        val descriptor = McpCapabilityCatalogSource { listOf(inspection) }.snapshot().single()
        assertEquals(CapabilityState.NEEDS_IMPLEMENTATION, descriptor.state)
        assertEquals(CapabilityTrust.OWNER_APPROVED, descriptor.trust)
    }

    private object McpContext {
        const val CONTEXT7 = "https://mcp.context7.com/mcp"
        const val PENPOT = "https://design.penpot.app/mcp/stream"
    }
    @Test
    fun penpotInspectionApprovalIsBoundToLiveBridgeDefinitionFingerprint() {
        val inspection = entry("builtin_penpot_mcp", McpContext.PENPOT, "nous_penpot_file_overview")
        val approvedBridge = entry("builtin_penpot_mcp", McpContext.PENPOT, "execute_code")
        val approved = McpCapabilityCatalogSource { listOf(inspection, approvedBridge) }
            .snapshot().single()

        val changedBridgeDefinition = approvedBridge.definition.copy(
            inputSchemaJson = """{"type":"object","properties":{"code":{"type":"string"},"sessionId":{"type":"string"},"newField":{"type":"string"}}}}"""
        )
        val changedBridge = approvedBridge.copy(
            definition = changedBridgeDefinition,
            ownerApproved = false
        )
        val changed = McpCapabilityCatalogSource { listOf(inspection, changedBridge) }
            .snapshot().single()

        assertEquals(CapabilityState.READY, approved.state)
        assertEquals(CapabilityState.NEEDS_OWNER_DECISION, changed.state)
        assertFalse(approved.endpointFingerprint == changed.endpointFingerprint)
    }

}

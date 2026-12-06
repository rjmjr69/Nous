package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class McpSdkConnectorClientPolicyTest {
    @Test
    fun secureEndpointRequiresHttpsAndNoUrlCredentials() {
        assertTrue(McpSdkConnectorPolicy.isSecureEndpoint("https://mcp.context7.com/mcp"))
        assertFalse(McpSdkConnectorPolicy.isSecureEndpoint("http://mcp.context7.com/mcp"))
        assertFalse(McpSdkConnectorPolicy.isSecureEndpoint("https://user@mcp.context7.com/mcp"))
        assertFalse(McpSdkConnectorPolicy.isSecureEndpoint("https://mcp.context7.com/mcp?token=secret"))
        assertFalse(McpSdkConnectorPolicy.isSecureEndpoint("https://mcp.context7.com/mcp#fragment"))
    }

    @Test
    fun productionEndpointValidationRejectsHttpAndPinsBuiltInContext7() {
        assertFalse(McpSdkConnectorPolicy.isAllowedEndpoint("http://mcp.example.com/mcp", "custom"))
        assertTrue(McpSdkConnectorPolicy.isAllowedEndpoint("https://mcp.example.com/mcp", "custom"))
        assertTrue(McpSdkConnectorPolicy.isAllowedEndpoint(McpSdkConnectorPolicy.CONTEXT7_ENDPOINT, "builtin_context7_mcp"))
        assertFalse(McpSdkConnectorPolicy.isAllowedEndpoint("https://evil.example/mcp", "builtin_context7_mcp"))
    }

    @Test
    fun context7EndpointIsPinnedToOfficialHostAndPath() {
        assertTrue(McpSdkConnectorPolicy.isContext7Endpoint("https://mcp.context7.com/mcp"))
        assertFalse(McpSdkConnectorPolicy.isContext7Endpoint("https://mcp.context7.com.evil.example/mcp"))
        assertFalse(McpSdkConnectorPolicy.isContext7Endpoint("https://mcp.context7.com/mcp?token=secret"))
    }

    @Test
    fun penpotEndpointAndReadOnlyToolsAreExactAllowlistedValues() {
        assertTrue(McpSdkConnectorPolicy.isPenpotEndpoint("https://design.penpot.app/mcp/stream"))
        assertFalse(McpSdkConnectorPolicy.isPenpotEndpoint("https://design.penpot.app.evil.example/mcp/stream"))
        assertFalse(McpSdkConnectorPolicy.isPenpotEndpoint("https://design.penpot.app/mcp/stream?userToken=secret"))
        assertTrue(McpSdkConnectorPolicy.isPenpotReadOnlyTool("high_level_overview"))
        assertTrue(McpSdkConnectorPolicy.isPenpotReadOnlyTool("penpot_api_info"))
        assertTrue(McpSdkConnectorPolicy.isPenpotReadOnlyTool("export_shape"))
        assertFalse(McpSdkConnectorPolicy.isPenpotReadOnlyTool("execute_code"))
        assertFalse(McpSdkConnectorPolicy.isPenpotReadOnlyTool("import_image"))
        assertFalse(McpSdkConnectorPolicy.isPenpotReadOnlyTool("submit_feedback"))
        assertFalse(McpSdkConnectorPolicy.isPenpotReadOnlyTool("unknown"))
    }

    @Test
    fun rawCodeExecutionIsAlwaysBlocked() {
        assertTrue(McpSdkConnectorPolicy.isAlwaysBlockedTool("execute_code"))
        assertTrue(McpSdkConnectorPolicy.isAlwaysBlockedTool("EXECUTE_CODE"))
        assertFalse(McpSdkConnectorPolicy.isAlwaysBlockedTool("high_level_overview"))
    }

    @Test
    fun context7ProfileRequiresLibraryNameFirst() {
        assertEquals("Ktor", McpSdkConnectorPolicy.firstContext7LibraryName("Ktor client SSE setup"))
        assertNull(McpSdkConnectorPolicy.firstContext7LibraryName("   "))
    }

    @Test
    fun context7LibraryIdParserAcceptsOnlyExpectedMarker() {
        assertEquals(
            "/ktorio/ktor",
            McpSdkConnectorPolicy.parseContext7LibraryId("Title: Ktor\nContext7-compatible library ID: /ktorio/ktor\nDescription: docs")
        )
        assertNull(McpSdkConnectorPolicy.parseContext7LibraryId("No library ID here"))
    }
}

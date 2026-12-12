package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class McpToolTrustFingerprintTest {
    private fun definition(
        description: String = "Search public documentation.",
        input: String = """{"type":"object","properties":{"query":{"type":"string"}},"required":["query"]}""",
        output: String = """{"type":"object"}""",
        annotations: String = """{"readOnlyHint":true}""",
        endpoint: String = "https://mcp.example.com/mcp",
        name: String = "search_docs"
    ) = McpToolDefinitionSnapshot(
        serverId = "docs-server",
        endpointUrl = endpoint,
        toolName = name,
        description = description,
        inputSchemaJson = input,
        outputSchemaJson = output,
        annotationsJson = annotations
    )

    @Test fun identicalReviewedDefinitionsHaveStableFingerprint() {
        assertEquals(
            McpToolTrustFingerprint.compute(definition()),
            McpToolTrustFingerprint.compute(definition())
        )
    }

    @Test fun anyDescriptionSchemaAnnotationOrEndpointChangeInvalidatesPin() {
        val original = McpToolTrustFingerprint.compute(definition())
        assertNotEquals(original, McpToolTrustFingerprint.compute(definition(description = "Search and modify documents.")))
        assertNotEquals(original, McpToolTrustFingerprint.compute(definition(input = """{"type":"object","additionalProperties":true}""")))
        assertNotEquals(original, McpToolTrustFingerprint.compute(definition(output = """{"type":"array"}""")))
        assertNotEquals(original, McpToolTrustFingerprint.compute(definition(annotations = """{"destructiveHint":true}""")))
        assertNotEquals(original, McpToolTrustFingerprint.compute(definition(endpoint = "https://other.example.com/mcp")))
    }

    @Test fun rejectsInsecureOrCredentialBearingEndpoints() {
        assertThrows(IllegalArgumentException::class.java) {
            McpToolTrustFingerprint.compute(definition(endpoint = "http://mcp.example.com/mcp"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            McpToolTrustFingerprint.compute(definition(endpoint = "https://user:pass@mcp.example.com/mcp"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            McpToolTrustFingerprint.compute(definition(endpoint = "https://mcp.example.com/mcp?token=secret"))
        }
    }

    @Test fun rejectsMalformedSchemaAndUnboundedToolNames() {
        assertThrows(org.json.JSONException::class.java) {
            McpToolTrustFingerprint.compute(definition(input = "not-json"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            McpToolTrustFingerprint.compute(definition(name = "../escape"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            McpToolTrustFingerprint.compute(definition(description = "x".repeat(2_001)))
        }
    }
}

package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class PenpotWorkspaceMetadataParserTest {
    private val sessionId = "o37vgcqsvt"

    @Test fun parsesReadyWorkspaceMetadata() {
        val parsed = PenpotWorkspaceMetadataParser.parse(
            """{"result":{"fileId":"file-123","fileName":"NOUS design","workspaceState":"ready"},"log":""}""",
            sessionId
        )
        assertEquals(sessionId, parsed.sessionId)
        assertEquals("file-123", parsed.fileId)
        assertEquals("NOUS design", parsed.fileName)
        assertEquals("ready", parsed.workspaceState)
    }

    @Test fun acceptsDashboardWithoutActiveFile() {
        val parsed = PenpotWorkspaceMetadataParser.parse(
            """{"result":{"fileId":null,"fileName":null,"workspaceState":"none"},"log":""}""",
            sessionId
        )
        assertNull(parsed.fileId)
        assertNull(parsed.fileName)
        assertEquals("none", parsed.workspaceState)
    }

    @Test fun rejectsUnknownStateAndInvalidMetadataTypes() {
        assertTrue(runCatching {
            PenpotWorkspaceMetadataParser.parse(
                """{"result":{"fileId":null,"fileName":null,"workspaceState":"sleeping"},"log":""}""",
                sessionId
            )
        }.isFailure)
        assertTrue(runCatching {
            PenpotWorkspaceMetadataParser.parse(
                """{"result":{"fileId":123,"fileName":"Design","workspaceState":"ready"},"log":""}""",
                sessionId
            )
        }.isFailure)
    }

    @Test fun rejectsInvalidSessionIdAndOversizedOutput() {
        assertTrue(runCatching {
            PenpotWorkspaceMetadataParser.parse(
                """{"result":{"fileId":null,"fileName":null,"workspaceState":"ready"}}""",
                "tab_123456"
            )
        }.isFailure)
        assertTrue(runCatching {
            PenpotWorkspaceMetadataParser.parse("x".repeat(PenpotWorkspaceMetadataParser.MAX_RESULT_CHARS + 1), sessionId)
        }.isFailure)
    }

    @Test fun rejectsMissingResultEnvelope() {
        assertTrue(runCatching {
            PenpotWorkspaceMetadataParser.parse("""{"log":""}""", sessionId)
        }.isFailure)
    }
}

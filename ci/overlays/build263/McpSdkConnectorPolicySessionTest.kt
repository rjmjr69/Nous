package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class McpSdkConnectorPolicySessionTest {
    @Test fun designExportRequiresExplicitOwnerSession() {
        assertTrue(McpSdkConnectorPolicy.requiresExplicitSessionSelection("export_shape"))
        assertFalse(McpSdkConnectorPolicy.requiresExplicitSessionSelection("high_level_overview"))
        assertFalse(McpSdkConnectorPolicy.requiresExplicitSessionSelection("penpot_api_info"))
    }

    @Test fun rawExecuteCodeRemainsBlockedFromModelToolRouting() {
        assertTrue(McpSdkConnectorPolicy.isAlwaysBlockedTool("execute_code"))
        assertTrue(McpSdkConnectorPolicy.isAlwaysBlockedTool("EXECUTE_CODE"))
    }

    @Test fun sessionIdsAreNotPersistedOrAcceptedFromInvalidFormats() {
        assertTrue(PenpotSessionRegistry.isValidSessionId("o37vgcqsvt"))
        assertFalse(PenpotSessionRegistry.isValidSessionId("tab_123456"))
    }
}

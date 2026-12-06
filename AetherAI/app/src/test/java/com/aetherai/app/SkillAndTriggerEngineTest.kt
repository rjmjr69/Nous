package com.aetherai.app

import com.aetherai.app.data.NousSkillPackEngine
import com.aetherai.app.data.NousTriggerEngine
import com.aetherai.app.data.PendingTriggerAction
import org.junit.Assert.*
import org.junit.Test

class SkillAndTriggerEngineTest {

    @Test
    fun presetPacksIncludeResearchBriefAndAuditCommands() {
        val presets = NousSkillPackEngine.presetPacks()
        val commands = presets.map { it.slashCommand }.toSet()
        assertTrue(commands.contains("/research"))
        assertTrue(commands.contains("/brief"))
        assertTrue(commands.contains("/audit"))
    }

    @Test
    fun detectsQueuedMcpConnectorWriteAction() {
        val pending = PendingTriggerAction(
            id = "mcp_1",
            ruleName = "Connector Write: Home Assistant",
            summary = "POST /api/services/light/turn_on",
            draftReply = "MCP_CALL:ha_1|living room light"
        )
        assertTrue(NousTriggerEngine.isConnectorWriteAction(pending))
    }
}

#!/usr/bin/env python3
from pathlib import Path
import sys
root = Path(sys.argv[1]).resolve()
engine = root / "app/src/main/java/com/aetherai/app/data/NousSkillPackEngine.kt"
test = root / "app/src/test/java/com/aetherai/app/NousSkillPackEngineTest.kt"
s = engine.read_text()
if "builtin_penpot_overview" not in s:
    anchor = '        NousSkillPack(\n            id = "builtin_stream_clip",'
    packs = [
        '        NousSkillPack(id = "builtin_penpot_overview", name = "Penpot File & Page Overview", slashCommand = "/penpot-overview", description = "Reads file and page metadata from the owner-selected Penpot tab.", systemInstruction = "Use only the attached read-only file/page overview. Never mutate the design.", connectorId = "builtin_penpot_file_overview", isBuiltIn = true),',
        '        NousSkillPack(id = "builtin_penpot_layers", name = "Penpot Layer Inspector", slashCommand = "/penpot-layers", description = "Inspects a bounded flat layer inventory for the current page.", systemInstruction = "Explain layer hierarchy and geometry from the read-only inventory. Never mutate the design.", connectorId = "builtin_penpot_layer_inventory", isBuiltIn = true),',
        '        NousSkillPack(id = "builtin_penpot_tokens", name = "Penpot Token Inspector", slashCommand = "/penpot-tokens", description = "Inspects bounded design tokens, themes and sets.", systemInstruction = "Explain the read-only token inventory. Never modify tokens, themes or sets.", connectorId = "builtin_penpot_token_inventory", isBuiltIn = true),',
        '        NousSkillPack(id = "builtin_penpot_library", name = "Penpot Library Inspector", slashCommand = "/penpot-library", description = "Inspects library colors, typography and components.", systemInstruction = "Summarize read-only library items. Never instantiate or mutate library items.", connectorId = "builtin_penpot_library_inventory", isBuiltIn = true),'
    ]
    if anchor not in s:
        raise SystemExit("Missing built-in skill pack anchor.")
    s = s.replace(anchor, "\n".join(packs) + "\n" + anchor, 1)
    anchor = '''        NousRemoteConnector(
            id = "builtin_context7_mcp",
            name = "Context7 Hosted Docs MCP",
            endpointUrl = "https://mcp.context7.com/mcp",
            method = "MCP_JSONRPC",
            toolName = "resolve-library-id",
            readOnly = true,
            enabled = true
        )
    )'''
    connectors = '''        NousRemoteConnector(
            id = "builtin_context7_mcp",
            name = "Context7 Hosted Docs MCP",
            endpointUrl = "https://mcp.context7.com/mcp",
            method = "MCP_JSONRPC",
            toolName = "resolve-library-id",
            readOnly = true,
            enabled = true
        ),
        NousRemoteConnector("builtin_penpot_file_overview", "Penpot File Overview", McpSdkConnectorPolicy.PENPOT_ENDPOINT, "MCP_JSONRPC", "nous_penpot_file_overview", readOnly = true, enabled = true),
        NousRemoteConnector("builtin_penpot_layer_inventory", "Penpot Layer Inventory", McpSdkConnectorPolicy.PENPOT_ENDPOINT, "MCP_JSONRPC", "nous_penpot_layer_inventory", readOnly = true, enabled = true),
        NousRemoteConnector("builtin_penpot_token_inventory", "Penpot Token Inventory", McpSdkConnectorPolicy.PENPOT_ENDPOINT, "MCP_JSONRPC", "nous_penpot_token_inventory", readOnly = true, enabled = true),
        NousRemoteConnector("builtin_penpot_library_inventory", "Penpot Library Inventory", McpSdkConnectorPolicy.PENPOT_ENDPOINT, "MCP_JSONRPC", "nous_penpot_library_inventory", readOnly = true, enabled = true)
    )'''
    if anchor not in s:
        raise SystemExit("Missing built-in connector anchor.")
    s = s.replace(anchor, connectors, 1)
    s = s.replace(
        'if (override != null) def.copy(enabled = override.enabled, endpointUrl = override.endpointUrl.ifBlank { def.endpointUrl }) else def',
        'if (override != null) def.copy(enabled = override.enabled, endpointUrl = if (def.id.startsWith("builtin_penpot_")) def.endpointUrl else override.endpointUrl.ifBlank { def.endpointUrl }) else def',
        1
    )
    engine.write_text(s)

t = test.read_text()
if "import com.aetherai.app.data.McpSdkConnectorPolicy" not in t:
    import_anchor = "import com.aetherai.app.data.NousUiPlaybook\\n"
    if import_anchor not in t:
        raise SystemExit("Missing Penpot policy test import anchor.")
    t = t.replace(import_anchor, import_anchor + "import com.aetherai.app.data.McpSdkConnectorPolicy\\n", 1)
if "penpotReadCommandsResolveToPinnedReadOnlyConnectors" not in t:
    anchor = '    @Test\n    fun enabledPackAppliesAutomatically() {'
    block = '''    @Test
    fun penpotReadCommandsResolveToPinnedReadOnlyConnectors() {
        val cases = listOf(
            Triple("/penpot-overview", "builtin_penpot_overview", "builtin_penpot_file_overview"),
            Triple("/penpot-layers", "builtin_penpot_layers", "builtin_penpot_layer_inventory"),
            Triple("/penpot-tokens", "builtin_penpot_tokens", "builtin_penpot_token_inventory"),
            Triple("/penpot-library", "builtin_penpot_library", "builtin_penpot_library_inventory")
        )
        cases.forEach { (command, packId, connectorId) ->
            val (matched, cleaned) = NousSkillPackEngine.matchPackForPrompt("$command inspect", NousSkillPackEngine.builtInPacks)
            assertEquals(packId, matched?.id)
            assertEquals(connectorId, matched?.connectorId)
            assertEquals("inspect", cleaned)
        }
        val connectors = NousSkillPackEngine.builtInConnectors.associateBy { it.id }
        cases.forEach { (_, _, connectorId) ->
            val connector = connectors[connectorId]
            assertNotNull(connector)
            assertEquals(McpSdkConnectorPolicy.PENPOT_ENDPOINT, connector?.endpointUrl)
            assertEquals("MCP_JSONRPC", connector?.method)
            assertTrue(connector?.readOnly == true)
            assertTrue(connector?.enabled == true)
        }
    }

'''
    if anchor not in t:
        raise SystemExit("Missing skill-pack test anchor.")
    test.write_text(t.replace(anchor, block + anchor, 1))
print("Build264 Penpot slash commands applied.")

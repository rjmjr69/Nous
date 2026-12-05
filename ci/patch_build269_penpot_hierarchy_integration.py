#!/usr/bin/env python3
"""Build269: integrate the bounded hierarchy operation into the typed Penpot path."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
app = root / "app/src/main/java/com/aetherai/app/data"
tests = root / "app/src/test/java/com/aetherai/app/data"
engine = app / "NousSkillPackEngine.kt"
engine_test = root / "app/src/test/java/com/aetherai/app/NousSkillPackEngineTest.kt"
policy = app / "PenpotReadOnlyInspectionPolicy.kt"
policy_test = tests / "PenpotReadOnlyInspectionPolicyTest.kt"
for path in (engine, engine_test, root / "app/build.gradle.kts"):
    if not path.is_file():
        raise SystemExit("Build269 integration source missing: " + str(path))
for source, target in (
    (repo / "ci/overlays/build269/PenpotReadOnlyInspectionPolicy.kt", policy),
    (repo / "ci/overlays/build269/PenpotReadOnlyInspectionPolicyTest.kt", policy_test),
):
    if not source.is_file():
        raise SystemExit("Build269 integration overlay missing: " + str(source))
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(source, target)

s = engine.read_text()
if "/penpot-hierarchy" not in s:
    anchor = '        NousSkillPack(id = "builtin_penpot_layers",'
    start = s.find(anchor)
    if start < 0:
        raise SystemExit("Build269 could not find the Penpot layers skill anchor.")
    line_end = s.find("\n", start)
    pack = '        NousSkillPack(id = "builtin_penpot_hierarchy", name = "Penpot Hierarchy Inspector", slashCommand = "/penpot-hierarchy", description = "Reads a bounded hierarchy of the active Penpot page.", systemInstruction = "Analyze only the supplied bounded read-only hierarchy. Never infer hidden text or modify the design.", connectorId = "builtin_penpot_hierarchy_tree", isBuiltIn = true),'
    s = s[:line_end + 1] + pack + "\n" + s[line_end + 1:]

if 'NousRemoteConnector("builtin_penpot_hierarchy_tree"' not in s:
    anchor = '        NousRemoteConnector("builtin_penpot_layer_inventory", "Penpot Layer Inventory", McpSdkConnectorPolicy.PENPOT_ENDPOINT, "MCP_JSONRPC", "nous_penpot_layer_inventory", readOnly = true, enabled = true),'
    connector = anchor + '\n        NousRemoteConnector("builtin_penpot_hierarchy_tree", "Penpot Hierarchy Tree", McpSdkConnectorPolicy.PENPOT_ENDPOINT, "MCP_JSONRPC", "nous_penpot_hierarchy_tree", readOnly = true, enabled = true),'
    if anchor not in s:
        raise SystemExit("Build269 could not find the Penpot connector insertion anchor.")
    s = s.replace(anchor, connector, 1)
engine.write_text(s)

t = engine_test.read_text()
if "penpotHierarchyCommandResolvesToBoundedReadOnlyConnector" not in t:
    import_anchor = "import com.aetherai.app.data.McpSdkConnectorPolicy"
    if import_anchor not in t:
        raise SystemExit("Build269 could not find the existing Penpot test import.")
    anchor = '    @Test\n    fun enabledPackAppliesAutomatically() {'
    block = '''    @Test
    fun penpotHierarchyCommandResolvesToBoundedReadOnlyConnector() {
        val (matched, cleaned) = NousSkillPackEngine.matchPackForPrompt(
            "/penpot-hierarchy inspect active page",
            NousSkillPackEngine.builtInPacks
        )
        assertEquals("builtin_penpot_hierarchy", matched?.id)
        assertEquals("builtin_penpot_hierarchy_tree", matched?.connectorId)
        assertEquals("inspect active page", cleaned)
        val connector = NousSkillPackEngine.builtInConnectors
            .firstOrNull { it.id == "builtin_penpot_hierarchy_tree" }
        assertNotNull(connector)
        assertEquals(McpSdkConnectorPolicy.PENPOT_ENDPOINT, connector?.endpointUrl)
        assertEquals("nous_penpot_hierarchy_tree", connector?.toolName)
        assertTrue(connector?.readOnly == true)
        assertTrue(connector?.enabled == true)
    }

'''
    if anchor not in t:
        raise SystemExit("Build269 could not find the skill-engine test insertion anchor.")
    t = t.replace(anchor, block + anchor, 1)
engine_test.write_text(t)
print("Build269 bounded hierarchy operation, slash command and built-in read-only connector integrated.")

#!/usr/bin/env python3
"""Validate Build269 hierarchy producer, parser and typed owner-gated integration."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
app = root / "app/src/main/java/com/aetherai/app/data"
tests = root / "app/src/test/java/com/aetherai/app/data"
gradle = root / "app/build.gradle.kts"
policy = (app / "PenpotReadOnlyInspectionPolicy.kt").read_text()
parser = (app / "PenpotHierarchyTreePolicy.kt").read_text()
policy_tests = (tests / "PenpotReadOnlyInspectionPolicyTest.kt").read_text()
parser_tests = (tests / "PenpotHierarchyTreePolicyTest.kt").read_text()
client = (app / "McpSdkConnectorClient.kt").read_text()
engine = (app / "NousSkillPackEngine.kt").read_text()
engine_tests = (root / "app/src/test/java/com/aetherai/app/NousSkillPackEngineTest.kt").read_text()
g = gradle.read_text()

checks = {
    "version 1.10.223 / code 269": 'versionName = "1.10.223"' in g and "versionCode = 269" in g,
    "closed hierarchy operation": 'HIERARCHY_TREE("nous_penpot_hierarchy_tree", "hierarchy_inventory")' in policy,
    "fixed script dispatch": "Operation.HIERARCHY_TREE -> HIERARCHY_TREE_SCRIPT" in policy,
    "parser delegates to strict hierarchy parser": "PenpotHierarchyTreePolicy.parseResponse(responseText)" in policy,
    "active page only": "penpot.currentPage" in policy and "page.root.children" in policy,
    "global node and depth budgets": "const MAX_NODES = 60" in policy and "const MAX_DEPTH = 4" in policy,
    "serialized character and byte budget": "const MAX_CHARS = 48 * 1024" in policy and "new TextEncoder().encode(value).length" in policy,
    "metadata read uses documented helper without recursion": "penpotUtils.shapeStructure(shape, 0)" in policy,
    "no page switching, text extraction or write calls": all(x not in policy for x in ("penpot.openPage", "textContent", "shape.text", "createRectangle", "setPluginData")),
    "strict node schema and duplicate IDs": 'setOf("id", "name", "type", "layout", "component", "children")' in parser and "ids.add(id)" in parser,
    "bounded parser tests": "parsesBoundedNestedTree" in parser_tests and "rejectsExcessiveDepthAndBreadth" in parser_tests,
    "producer and typed-parser tests": "hierarchyOperationUsesBoundedReadOnlyProducer" in policy_tests and "hierarchyOperationParsesOnlyTheStrictTreeSchema" in policy_tests,
    "operation is routed through typed client": "PenpotReadOnlyInspectionPolicy.Operation.fromToolName(name) != null" in client and "executePenpotReadOnlyInspection" in client,
    "owner gate and selected session checked before and after": client.count("gate.canAccessOwnerData()") >= 2 and client.count("PenpotSessionRegistry.selection()") >= 2,
    "raw model execute_code remains blocked": 'name.equals("execute_code", ignoreCase = true)' in client,
    "owner-triggered hierarchy slash command": 'slashCommand = "/penpot-hierarchy"' in engine,
    "pinned built-in read-only connector": '"builtin_penpot_hierarchy_tree"' in engine and '"nous_penpot_hierarchy_tree"' in engine and "readOnly = true" in engine,
    "slash command routing regression test": "penpotHierarchyCommandResolvesToBoundedReadOnlyConnector" in engine_tests,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build269 integration validation failed: " + ", ".join(failed))
print("Build269 bounded hierarchy integration validation passed.")

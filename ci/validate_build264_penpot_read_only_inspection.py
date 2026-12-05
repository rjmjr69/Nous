#!/usr/bin/env python3
"""Validate Build264 typed Penpot inspection policy and owner-session boundaries."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
client_path = root / "app/src/main/java/com/aetherai/app/data/McpSdkConnectorClient.kt"
policy_path = root / "app/src/main/java/com/aetherai/app/data/PenpotReadOnlyInspectionPolicy.kt"
test_path = root / "app/src/test/java/com/aetherai/app/data/PenpotReadOnlyInspectionPolicyTest.kt"
engine_path = root / "app/src/main/java/com/aetherai/app/data/NousSkillPackEngine.kt"
engine_test_path = root / "app/src/test/java/com/aetherai/app/NousSkillPackEngineTest.kt"
for path in (gradle, client_path, policy_path, test_path, engine_path, engine_test_path):
    if not path.is_file():
        raise SystemExit("Build264 required file missing: " + str(path))

g, client, policy, tests, engine, engine_tests = (
    gradle.read_text(), client_path.read_text(), policy_path.read_text(), test_path.read_text(), engine_path.read_text(), engine_test_path.read_text()
)
checks = {
    "versionCode 264": "versionCode = 264" in g,
    "versionName 1.10.218": 'versionName = "1.10.218"' in g,
    "typed operations are a closed enum": "enum class Operation" in policy and "fromToolName" in policy,
    "four typed read operations": all(x in policy for x in (
        "nous_penpot_file_overview", "nous_penpot_layer_inventory",
        "nous_penpot_token_inventory", "nous_penpot_library_inventory"
    )),
    "unknown tool names have no script": "null -> null" in policy and "fun scriptFor" in policy,
    "fixed host-authored templates": all(x in policy for x in (
        "FILE_OVERVIEW_SCRIPT", "LAYER_INVENTORY_SCRIPT", "TOKEN_INVENTORY_SCRIPT", "LIBRARY_INVENTORY_SCRIPT"
    )),
    "raw code not accepted as an operation": 'scriptFor("execute_code")' in tests and "assertNull" in tests,
    "flat bounded layer inventory": "page.findShapes()" in policy and "MAX_SHAPES = 40" in policy,
    "root shape excluded": "s.id !== rootId" in policy,
    "no text content exported": "textContent" not in policy and "shape.text" not in policy,
    "applied token names bounded": "Object.keys(sourceTokens).slice(0, 4)" in policy and "tokens.length() <= 4" in policy,
    "token catalog uses documented local and connected libraries": "penpot.library.local" in policy and "penpot.library.connected" in policy,
    "library output excludes image and gradient payloads": "c.gradient" not in policy and "c.image" not in policy,
    "response capped at 64 KiB": "MAX_RESPONSE_CHARS = 64 * 1024" in policy,
    "token truncation flag uses same cap": ("tokens.length >= 30" in policy or "totalTokenCount > tokens.length" in policy),
    "token set enumeration is bounded": "allSetNames.slice(0, 100)" in policy or ".slice(0, 4).map(t => ({" in policy,
    "page/token/library limits present": all(x in policy for x in (
        "MAX_PAGES = 100", "MAX_SHAPES = 40", "MAX_TOKENS = 30", "MAX_LIBRARY_ITEMS = 25", "MAX_LIBRARIES = 8"
    )),
    "operation result type validated": 'result.optString("kind") == operation.resultKind' in policy,
    "numeric geometry validated finite": "isFinite()" in policy and 'requireFiniteNumber(shape, "x")' in policy,
    "MCP tool dispatch remains execute_code internal": 'client.callTool(\n            "execute_code"' in client,
    "exact selected session ID passed": '"sessionId" to selectedSessionId' in client,
    "owner gate checked before and after request": client.count("gate.canAccessOwnerData()") >= 2,
    "selected tab checked before and after request": client.count("PenpotSessionRegistry.selection()") >= 2,
    "late result discarded after owner lock": "the result was discarded" in client,
    "no arbitrary code interpolation": 'mapOf("code" to script, "sessionId" to selectedSessionId)' in client,
    "execute_code still always blocked as direct model tool": 'name.equals("execute_code", ignoreCase = true)' in client,
    "typed operations require explicit selection": "PenpotReadOnlyInspectionPolicy.Operation.fromToolName(name) != null" in client,
    "parser regression tests included": "parsesBoundedFileOverview" in tests and "parsesLayerInventoryWithoutTextContent" in tests,
    "malformed and oversized payload tests included": "rejectsWrongKindMissingFieldsAndOversizedPayloads" in tests and "rejectsInvalidLayerNumbersAndOversizedTokenValues" in tests,
    "four owner-invoked Penpot slash commands": all(x in engine for x in ("/penpot-overview", "/penpot-layers", "/penpot-tokens", "/penpot-library")),
    "four built-in Penpot connectors pinned read-only": all(x in engine for x in (
        "builtin_penpot_file_overview", "builtin_penpot_layer_inventory",
        "builtin_penpot_token_inventory", "builtin_penpot_library_inventory",
        "McpSdkConnectorPolicy.PENPOT_ENDPOINT", "readOnly = true"
    )),
    "built-in Penpot endpoint cannot be overridden": 'def.id.startsWith("builtin_penpot_")' in engine,
    "slash command routing regression tests included": "penpotReadCommandsResolveToPinnedReadOnlyConnectors" in engine_tests,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build264 validation failed: " + ", ".join(failed))
print("Build264 validation passed.")

#!/usr/bin/env python3
"""Build263 session routing, metadata and owner-selection security checks."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
main = root / "app/src/main/java/com/aetherai/app"
data = main / "data"
tests = root / "app/src/test/java/com/aetherai/app/data"
owner_gate_test = root / "app/src/test/java/com/aetherai/app/OwnerDataAccessGatePenpotTest.kt"
activity = main / "MainActivity.kt"
engine = data / "NousSkillPackEngine.kt"
files = [
    data / "PenpotSessionRegistry.kt",
    data / "PenpotWorkspaceMetadataParser.kt",
    data / "McpSdkConnectorClient.kt",
    tests / "PenpotSessionRegistryTest.kt",
    tests / "PenpotWorkspaceMetadataParserTest.kt",
    tests / "McpSdkConnectorPolicySessionTest.kt",
]
for path in [gradle, activity, engine, owner_gate_test, *files]:
    if not path.is_file():
        raise SystemExit("Build263 required file missing: " + str(path))

g, a, engine_text = gradle.read_text(), activity.read_text(), engine.read_text()
registry, parser, client = files[0].read_text(), files[1].read_text(), files[2].read_text()
checks = {
    "versionCode 263": "versionCode = 263" in g,
    "versionName 1.10.217": 'versionName = "1.10.217"' in g,
    "Penpot-generated 10-character Base32 IDs": "MAX_SESSION_ID_LENGTH = 10" in registry and "it in '2'..'7'" in registry,
    "bounded nullable file metadata": "MAX_FILE_ID_LENGTH = 128" in registry and "MAX_FILE_NAME_LENGTH = 256" in registry,
    "workspace states none/loading/ready": '"none" -> WorkspaceState.NONE' in registry and '"loading" -> WorkspaceState.LOADING' in registry and '"ready" -> WorkspaceState.READY' in registry,
    "no automatic selection for a single session": "Never silently chooses a tab" in registry and "OwnerSelectionRequired(readyCount)" in registry,
    "dashboard/loading sessions cannot be selected": "session.workspaceState == WorkspaceState.READY" in registry,
    "file changes invalidate previous owner selection": "val fileChanged = previous != null && previous.fileId != metadata.fileId" in registry and "status != Status.ACTIVE || fileChanged" in registry,
    "bounded fixed-probe parser": "MAX_RESULT_CHARS" in parser and "workspaceState" in parser,
    "fixed host-authored probe only": "PENPOT_WORKSPACE_METADATA_PROBE" in client and "penpotMgmt.workspace" in client,
    "explicit sessionId sent to routed tool": '"sessionId" to sessionId' in client,
    "raw execute_code remains blocked from model": 'isAlwaysBlockedTool(name: String): Boolean = name.equals("execute_code"' in client,
    "export_shape requires explicit selected session": "requiresExplicitSessionSelection(toolName)" in client and "selectedSessionId == selected" in client,
    "Penpot always uses encrypted OAuth token": "McpSdkConnectorPolicy.isPenpotHost(connector.endpointUrl)" in engine_text and "PenpotOAuthEncryptedStore(context)" in engine_text,
    "Penpot generic GET path is bypassed": "The hosted Penpot connector is pinned to its official MCP endpoint." in engine_text,
    "owner-selected session ID passed to MCP client": "selectedSessionId = selectedSessionId" in engine_text,
    "owner-pasted session ID UI": "copy the session ID" in a and "Penpot MCP session ID" in a,
    "owner must tap Select": "NOUS has not selected it automatically" in a and 'else "Select"' in a,
    "session controls owner-gated": "enabled = canAccessPenpot" in a and "Unlock owner mode to view or manage verified Penpot tabs." in a,
    "session verification requires shared owner gate": "verifyPenpotSession(" in a and "ownerDataGate," in a and "ownerDataGate.canAccessOwnerData()" in client,
    "Penpot MCP query requires owner gate": "ownerDataGate?.canAccessOwnerData() == true" in client,
    "owner gate runs before MCP transport": client.find("if (McpSdkConnectorPolicy.isPenpotEndpoint(endpointUrl))") < client.find("return withClient(endpointUrl, bearerToken)"),
    "skill-pack resolution receives shared owner gate": "resolveForPrompt(context, latestUserQuery, ownerDataGate)" in a and "ownerDataGate: OwnerDataAccessGate? = null" in engine_text,
    "Penpot token load occurs after owner gate": engine_text.find("ownerDataGate?.canAccessOwnerData() == true") < engine_text.find("PenpotOAuthEncryptedStore(context)"),
    "selected-session MCP call receives owner gate": "ownerDataGate = ownerDataGate" in engine_text,
    "guest and locked gate regression tests included": "guestModeDeniesPenpotEvenWhenOwnerWasPreviouslyUnlocked" in owner_gate_test.read_text(),
    "session registry cleared when owner access closes": "PenpotSessionRegistry.clear()" in a,
    "global owner-lock effect clears Penpot sessions": "LaunchedEffect(ownerDataGate.canAccessOwnerData())" in a and "if (!ownerDataGate.canAccessOwnerData()) PenpotSessionRegistry.clear()" in a,
    "local session UI state cleared on owner lock": "penpotSessions = emptyList()" in a and "selectedPenpotSessionId = null" in a,
    "owner rechecked before secure token read": "Unlock NOUS owner mode before reading the saved Penpot token." in a,
    "owner rechecked before session registration": "Owner access closed before the Penpot tab could be added." in a,
    "owner rechecked before fixed execute_code probe": "Owner access closed before Penpot session verification completed." in client,
    "owner rechecked before routed design tool": "Owner access closed before the Penpot operation could start." in client,
    "no session persistence": "PenpotSessionRegistry.snapshot()" in a and "SharedPreferences" not in registry,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build263 validation failed: " + ", ".join(failed))
print("Build263 validation passed.")

#!/usr/bin/env python3
"""Build264: typed, bounded, read-only Penpot inspection."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
gradle = root / "app/build.gradle.kts"
client = root / "app/src/main/java/com/aetherai/app/data/McpSdkConnectorClient.kt"
target = root / "app/src/main/java/com/aetherai/app/data/PenpotReadOnlyInspectionPolicy.kt"
test = root / "app/src/test/java/com/aetherai/app/data/PenpotReadOnlyInspectionPolicyTest.kt"
for path in (gradle, client):
    if not path.is_file():
        raise SystemExit("Build264 required source missing: " + str(path))
overlay = repo / "ci/overlays/build264/PenpotReadOnlyInspectionPolicy.kt"
if not overlay.is_file():
    raise SystemExit("Build264 inspection policy overlay missing.")
shutil.copyfile(overlay, target)
test_overlay = repo / "ci/overlays/build264/PenpotReadOnlyInspectionPolicyTest.kt"
if not test_overlay.is_file():
    raise SystemExit("Build264 inspection test overlay missing.")
test.parent.mkdir(parents=True, exist_ok=True)
shutil.copyfile(test_overlay, test)

g = gradle.read_text()
if 'versionCode = 264' in g and 'versionName = "1.10.218"' in g:
    print("Build264 version already stamped.")
elif 'versionCode = 263' in g and 'versionName = "1.10.217"' in g:
    gradle.write_text(g.replace('versionCode = 263', 'versionCode = 264', 1).replace('versionName = "1.10.217"', 'versionName = "1.10.218"', 1))
else:
    raise SystemExit("Build264 requires the verified Build263 version baseline.")

s = client.read_text()
if "executePenpotReadOnlyInspection" in s:
    print("Build264 MCP client integration already applied.")
else:
    allow_old = 'fun isPenpotReadOnlyTool(name: String): Boolean = name in penpotReadOnlyTools'
    allow_new = '''fun isPenpotReadOnlyTool(name: String): Boolean =
        name in penpotReadOnlyTools || PenpotReadOnlyInspectionPolicy.Operation.fromToolName(name) != null'''
    if allow_old not in s:
        raise SystemExit("Build264 could not find Penpot read-only allowlist.")
    s = s.replace(allow_old, allow_new, 1)

    select_old = '''    fun requiresExplicitSessionSelection(name: String): Boolean =
        name.equals("export_shape", ignoreCase = true)'''
    select_new = '''    fun requiresExplicitSessionSelection(name: String): Boolean =
        name.equals("export_shape", ignoreCase = true) ||
            PenpotReadOnlyInspectionPolicy.Operation.fromToolName(name) != null'''
    if select_old not in s:
        raise SystemExit("Build264 could not find session-selection policy.")
    s = s.replace(select_old, select_new, 1)

    old_throw = '''                    throw IllegalStateException(
                        "This Penpot tool requires typed arguments. Use the overview profile until a host-authored argument mapping is available."
                    )'''
    new_throw = '''                    val operation = PenpotReadOnlyInspectionPolicy.Operation.fromToolName(toolName)
                        ?: throw IllegalStateException(
                            "This Penpot tool requires typed arguments. No host-authored read mapping is available."
                        )
                    val selected = selectedSessionId?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("Select a verified Penpot design tab before inspecting it.")
                    require(ownerDataGate?.canAccessOwnerData() == true) {
                        "Unlock NOUS owner mode before reading Penpot design data."
                    }
                    executePenpotReadOnlyInspection(client, operation, selected, ownerDataGate)'''
    if old_throw not in s:
        raise SystemExit("Build264 could not find typed-arguments guard anchor.")
    s = s.replace(old_throw, new_throw, 1)

    method_anchor = '''    private suspend fun <T> withClient(
        endpointUrl: String,'''
    method = '''    private suspend fun executePenpotReadOnlyInspection(
        client: Client,
        operation: PenpotReadOnlyInspectionPolicy.Operation,
        selectedSessionId: String,
        ownerDataGate: OwnerDataAccessGate?
    ): String {
        val gate = ownerDataGate
            ?: throw IllegalStateException("Owner access gate is unavailable.")
        require(gate.canAccessOwnerData()) {
            "Owner access closed before the Penpot inspection could start."
        }
        val currentSelection =
            (PenpotSessionRegistry.selection() as? PenpotSessionRegistry.Selection.Selected)?.sessionId
        require(currentSelection == selectedSessionId) {
            "The selected Penpot tab changed. Select the intended design tab again."
        }
        require(client.listTools().tools.any { it.name == "execute_code" }) {
            "Penpot did not advertise the required internal inspection capability."
        }
        val script = PenpotReadOnlyInspectionPolicy.scriptFor(operation.toolName)
            ?: throw IllegalStateException("Penpot inspection operation is not supported.")
        val response = client.callTool(
            "execute_code",
            mapOf("code" to script, "sessionId" to selectedSessionId)
        )
        require(gate.canAccessOwnerData()) {
            "Owner access closed while Penpot inspection was running; the result was discarded."
        }
        val afterSelection =
            (PenpotSessionRegistry.selection() as? PenpotSessionRegistry.Selection.Selected)?.sessionId
        require(afterSelection == selectedSessionId) {
            "The selected Penpot tab changed while inspection was running; the result was discarded."
        }
        return PenpotReadOnlyInspectionPolicy.parseResponse(extractText(response), operation)
    }

'''
    if method_anchor not in s:
        raise SystemExit("Build264 could not find MCP client method insertion point.")
    s = s.replace(method_anchor, method + method_anchor, 1)
    s = s.replace('version = "1.10.217"', 'version = "1.10.218"', 1)
    client.write_text(s)

if not test.is_file():
    print("Build264 test source will be added by the next overlay step.")
print("Build264 typed Penpot inspection patch applied.")

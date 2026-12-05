#!/usr/bin/env python3
"""Build266: classify Penpot MCP readiness and version-compatibility failures."""
from pathlib import Path
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo = Path(__file__).resolve().parents[1]
gradle = root / "app/build.gradle.kts"
client = root / "app/src/main/java/com/aetherai/app/data/McpSdkConnectorClient.kt"
policy = root / "app/src/main/java/com/aetherai/app/data/PenpotConnectionHealthPolicy.kt"
test = root / "app/src/test/java/com/aetherai/app/data/PenpotConnectionHealthPolicyTest.kt"
policy_overlay = repo / "ci/overlays/build266/PenpotConnectionHealthPolicy.kt"
test_overlay = repo / "ci/overlays/build266/PenpotConnectionHealthPolicyTest.kt"

for path in (gradle, client, policy_overlay, test_overlay):
    if not path.is_file():
        raise SystemExit("Build266 required file missing: " + str(path))

shutil.copyfile(policy_overlay, policy)
shutil.copyfile(test_overlay, test)

g = gradle.read_text()
if "versionCode = 266" not in g:
    if "versionCode = 265" not in g or 'versionName = "1.10.219"' not in g:
        raise SystemExit("Build266 requires the verified Build265 baseline.")
    g = g.replace("versionCode = 265", "versionCode = 266", 1)
    g = g.replace('versionName = "1.10.219"', 'versionName = "1.10.220"', 1)
    gradle.write_text(g)

s = client.read_text()
old_client_version = 'Implementation(name = "NOUS", version = "1.10.218")'
new_client_version = 'Implementation(name = "NOUS", version = "1.10.220")'
if old_client_version in s:
    s = s.replace(old_client_version, new_client_version, 1)
elif new_client_version not in s:
    raise SystemExit("Build266 could not find the expected Build265 MCP client version.")

old = '''            val penpotOverview = if (isPenpot) {
                extractText(client.callTool("high_level_overview", emptyMap()))
            } else ""'''
new = '''            val penpotOverview = if (isPenpot) {
                try {
                    extractPenpotToolText(client.callTool("high_level_overview", emptyMap()), selectedSessionId)
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (diagnosed: PenpotConnectionHealthPolicy.DiagnosedFailure) {
                    throw diagnosed
                } catch (error: Exception) {
                    throw PenpotConnectionHealthPolicy.asSafeException(error, selectedSessionId)
                }
            } else ""'''
if old in s:
    s = s.replace(old, new, 1)
elif "PenpotConnectionHealthPolicy.asSafeException(error, selectedSessionId)" not in s:
    raise SystemExit("Build266 could not find Penpot overview handshake call.")

old = '''            // This server-side overview is static guidance and does not route to a design tab.
            extractText(client.callTool("high_level_overview", emptyMap()))'''
new = '''            // This server-side overview is static guidance and does not route to a design tab.
            try {
                extractPenpotToolText(client.callTool("high_level_overview", emptyMap()), sessionId)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (diagnosed: PenpotConnectionHealthPolicy.DiagnosedFailure) {
                throw diagnosed
            } catch (error: Exception) {
                throw PenpotConnectionHealthPolicy.asSafeException(error, sessionId)
            }'''
if old in s:
    s = s.replace(old, new, 1)
elif "PenpotConnectionHealthPolicy.asSafeException(error, sessionId)" not in s:
    raise SystemExit("Build266 could not find session-verification overview call.")

old = '''            val result = client.callTool(
                "execute_code",
                mapOf(
                    "code" to PENPOT_WORKSPACE_METADATA_PROBE,
                    "sessionId" to sessionId
                )
            )'''
new = '''            val result = try {
                client.callTool(
                    "execute_code",
                    mapOf(
                        "code" to PENPOT_WORKSPACE_METADATA_PROBE,
                        "sessionId" to sessionId
                    )
                )
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                throw PenpotConnectionHealthPolicy.asSafeException(error, sessionId)
            }'''
if old in s:
    s = s.replace(old, new, 1)
elif s.count("PenpotConnectionHealthPolicy.asSafeException(error, sessionId)") < 2:
    raise SystemExit("Build266 could not find session metadata probe call.")

old = '''            val text = runCatching { extractText(result) }.getOrElse {
                throw IllegalStateException(
                    "NOUS could not verify that Penpot session. Confirm the tab is connected and the copied ID is current."
                )
            }'''
new = '''            val text = extractPenpotToolText(result, sessionId)'''
if old in s:
    s = s.replace(old, new, 1)
elif "extractPenpotToolText(result, sessionId)" not in s:
    raise SystemExit("Build266 could not find session verification result extraction.")

# The design-tab read is where the server reports "No Penpot sessions are connected".
# Wrap this exact host-authored execute_code request as well as the overview/session probe.
old = '''        val response = client.callTool(
            "execute_code",
            mapOf("code" to script, "sessionId" to selectedSessionId)
        )'''
new = '''        val response = try {
            client.callTool(
                "execute_code",
                mapOf("code" to script, "sessionId" to selectedSessionId)
            )
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (diagnosed: PenpotConnectionHealthPolicy.DiagnosedFailure) {
            throw diagnosed
        } catch (error: Exception) {
            throw PenpotConnectionHealthPolicy.asSafeException(error, selectedSessionId)
        }'''
if old in s:
    s = s.replace(old, new, 1)
elif "PenpotConnectionHealthPolicy.asSafeException(error, selectedSessionId)" not in s:
    raise SystemExit("Build266 could not find typed Penpot design-read call.")

# Interpret MCP CallToolResult.isError before trying to parse the returned text as JSON.
old = '        return PenpotReadOnlyInspectionPolicy.parseResponse(extractText(response), operation)'
new = '        return PenpotReadOnlyInspectionPolicy.parseResponse(extractPenpotToolText(response, selectedSessionId), operation)'
if old in s:
    s = s.replace(old, new, 1)
elif "parseResponse(extractPenpotToolText(response, selectedSessionId), operation)" not in s:
    raise SystemExit("Build266 could not find Penpot response parser boundary.")

# MCP tool failures are normally CallToolResult(isError=true), not thrown transport exceptions.
helper_anchor = '''    private suspend fun <T> withClient(
        endpointUrl: String,'''
helper = '''    private fun extractPenpotToolText(
        result: io.modelcontextprotocol.kotlin.sdk.types.CallToolResult,
        selectedSessionId: String?
    ): String {
        val text = extractText(result)
        if (result.isError == true) {
            throw PenpotConnectionHealthPolicy.asSafeException(
                IllegalStateException(text),
                selectedSessionId
            )
        }
        return text
    }

'''
if "private fun extractPenpotToolText(" not in s:
    if helper_anchor not in s:
        raise SystemExit("Build266 could not find MCP client helper insertion point.")
    s = s.replace(helper_anchor, helper + helper_anchor, 1)

client.write_text(s)
print("Build266 Penpot connection health patch applied.")

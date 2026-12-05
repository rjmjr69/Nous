#!/usr/bin/env python3
"""Build257 validation: official SDK transport, safe profiles, no raw Penpot code execution."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = root / "app/build.gradle.kts"
engine = root / "app/src/main/java/com/aetherai/app/data/NousSkillPackEngine.kt"
client = root / "app/src/main/java/com/aetherai/app/data/McpSdkConnectorClient.kt"
tests = root / "app/src/test/java/com/aetherai/app/data/McpSdkConnectorClientPolicyTest.kt"

for path in (gradle, engine, client, tests):
    if not path.is_file():
        raise SystemExit("Build257 required file missing: " + str(path))

g = gradle.read_text()
e = engine.read_text()
c = client.read_text()
t = tests.read_text()

checks = {
    "versionCode 257": "versionCode = 257" in g,
    "versionName 1.10.211": 'versionName = "1.10.211"' in g,
    "official Kotlin MCP SDK dependency": 'io.modelcontextprotocol:kotlin-sdk-client:0.16.0' in g,
    "Ktor OkHttp engine dependency": 'io.ktor:ktor-client-okhttp:3.5.2' in g,
    "no phantom Ktor SSE artifact": 'ktor-client-sse' not in g,
    "existing skill engine delegates to SDK": "McpSdkConnectorClient().queryReadOnly" in e,
    "MCP writes fail closed": "MCP write execution is disabled" in e,
    "MCP writes are not queued": "No action was queued." in e,
    "connector output marked untrusted": "UNTRUSTED EXTERNAL CONNECTOR DATA" in e,
    "SDK Streamable HTTP transport": "StreamableHttpClientTransport" in c,
    "Penpot overview preflight": 'callTool("high_level_overview"' in c,
    "Context7 resolve then docs": '"resolve-library-id"' in c and '"query-docs"' in c and c.index('"resolve-library-id"') < c.index('"query-docs"'),
    "Penpot raw code execution blocked": 'isAlwaysBlockedTool' in c and '"execute_code"' in c and "Raw Penpot code execution is permanently blocked" in c,
    "Context7 endpoint pinned before connect": 'if (connectorId == "builtin_context7_mcp")' in c and "isContext7Endpoint(endpointUrl)" in c,
    "nullable MCP error flag handled": "result.isError == true" in c,
    "exact Penpot endpoint policy": 'design.penpot.app' in c and '/mcp/stream' in c,
    "policy tests present": "context7LibraryIdParserAcceptsOnlyExpectedMarker" in t,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Build257 validation failed: " + ", ".join(failed))

print("Build257 generic MCP SDK connector validation passed.")

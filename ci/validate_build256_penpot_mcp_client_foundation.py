#!/usr/bin/env python3
"""Validate Build256 read-only Penpot MCP client foundation and security boundary."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
gradle = (root / "app/build.gradle.kts").read_text()
source_path = root / "app/src/main/java/com/aetherai/app/data/PenpotMcpClient.kt"
test_path = root / "app/src/test/java/com/aetherai/app/data/PenpotMcpClientPolicyTest.kt"
if not source_path.is_file() or not test_path.is_file():
    raise SystemExit("Build256 Penpot MCP client or policy tests are missing.")
source = source_path.read_text()
tests = test_path.read_text()

if 'versionCode = 256' not in gradle or 'versionName = "1.10.210"' not in gradle:
    raise SystemExit("Build256 version identity mismatch.")
for dep in (
    'io.modelcontextprotocol:kotlin-sdk-client:0.16.0',
    'io.ktor:ktor-client-okhttp:3.5.2',
    'io.ktor:ktor-client-sse:3.5.2',
):
    if dep not in gradle:
        raise SystemExit("Build256 required dependency missing: " + dep)
for marker in (
    'https://design.penpot.app/mcp/stream',
    'StreamableHttpClientTransport',
    'client.callTool("high_level_overview", emptyMap())',
    'client.listTools()',
    'headers.append(HttpHeaders.Authorization, "Bearer $accessToken")',
    'filterModelVisibleReadOnlyTools',
):
    if marker not in source:
        raise SystemExit("Build256 required implementation marker missing: " + marker)
if 'client.callTool("execute_code"' in source or 'fun callTool(' in source:
    raise SystemExit("Build256 must not expose arbitrary tool execution.")
if 'accessToken' in source and ('Log.' in source or 'println(' in source):
    raise SystemExit("Build256 token handling must not log credentials.")
for marker in (
    'officialEndpointOnlyIsTrusted',
    'rawCodeExecutionAndUnknownToolsAreNeverModelVisible',
    'onlyExplicitReadOnlyToolsPassAllowlist',
):
    if tests.count(marker) != 1:
        raise SystemExit("Build256 policy regression test missing or duplicated: " + marker)
print("Build256 read-only MCP transport, endpoint policy, bearer-header handling and allowlist validated.")

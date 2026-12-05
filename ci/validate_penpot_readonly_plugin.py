#!/usr/bin/env python3
"""Fail-closed checks for the standalone Penpot read-only plugin bundle."""
from pathlib import Path
import json
import sys

root = Path.cwd()
dist = root / "penpot-readonly-plugin" / "dist"
manifest_path = dist / "manifest.json"
plugin_path = dist / "plugin.js"
index_path = dist / "index.html"
for path in (manifest_path, plugin_path, index_path):
    if not path.is_file():
        raise SystemExit("Required Penpot bundle file missing: " + str(path))

manifest = json.loads(manifest_path.read_text())
plugin = plugin_path.read_text()
index = index_path.read_text()
all_js = "\\n".join(path.read_text() for path in dist.rglob("*.js"))
build_script = (root / "ci" / "build_penpot_readonly_plugin.py").read_text()
permissions = set(manifest.get("permissions", []))
allowed = {"user:read", "content:read", "library:read"}
checks = {
    "manifest declares workspace scope": manifest.get("scope") == "workspace",
    "manifest grants only read permissions": permissions == allowed,
    "manifest has no global or management permissions": not any(
        value in permissions for value in (
            "content:write", "library:write", "comment:write", "allow:global",
            "manage:projects", "manage:teams", "manage:delete", "allow:localstorage"
        )
    ),
    "manifest identifies NOUS bridge": manifest.get("name") == "NOUS Penpot Read-Only Bridge",
    "bundle pins hosted Penpot WebSocket": "wss://design.penpot.app/mcp/ws" in all_js,
    "bundle includes exactly four approved code hashes": all(value in plugin for value in (
        "d2e15765deb34bc68af3360e1f1cd007961c1a4c15987a7d99f72f753c6cb6cd",
        "7e0375134613608697b01329da4a240fc197b7c3dc27125ee797183ac9b71fa8",
        "197a6a6c604f2831599c5dd05bf8e12f0a65c6525946bd156ef7777c48d1ce35",
        "80d50228343f796631a23791582eb7586f1b67e828bd438359f0f2c02429cb8d3c"
    )),
    "bundle rejects unrecognized code": "unrecognized code template" in plugin,
    "token field is password-only": 'id="mcp-token" type="password"' in index,
    "token memory-only notice is visible": "kept in memory only" in index,
    "connection diagnostics panel is visible": 'id="connection-diagnostics-output"' in index and "Copy safe diagnostics" in index,
    "bridge build identity is displayed": "NOUS_BRIDGE_BUILD_ID" in all_js and "NOUS-ReadOnly-Bridge-2026.12.05-" in build_script,
    "diagnostics expose plugin initialization readiness": "Plugin initialize handshake complete" in all_js and "WebSocket ready state" in all_js,
    "diagnostics include close code and version mismatch flag": "Last close code" in all_js and "Version mismatch warning received" in all_js,
    "diagnostics explicitly exclude credentials and design content": "MCP key included: no" in all_js and "Design content included: no" in all_js,
    "diagnostics do not include raw bearer token": "lastConnectionToken" not in build_script[build_script.find("function buildConnectionDiagnostics"):build_script.find("function refreshConnectionDiagnostics")],
    "disconnect clears token": "lastConnectionToken = undefined;" in build_script and "mcpTokenInput.value = \"\";" in build_script,
    "bundle has no global integrated plugin management": "manage:projects" not in json.dumps(manifest),
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Penpot read-only plugin validation failed: " + ", ".join(failed))
print("Penpot standalone read-only plugin validation passed.")

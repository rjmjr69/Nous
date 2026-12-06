#!/usr/bin/env python3
"""Fail-closed checks for the standalone Penpot read-only plugin bundle."""
from pathlib import Path
import json
import sys

from penpot_readonly_hashes import load_read_only_template_hashes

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
    "bundle includes exactly the five pinned Build280 read-only code hashes": (
        len(load_read_only_template_hashes(root)) == 5
        and all(value in plugin for value in load_read_only_template_hashes(root))
    ),
    "bundle rejects unrecognized code": "unrecognized code template" in plugin,
    "token field is password-only": 'id="mcp-token" type="password"' in index,
    "token memory-only notice is visible": "kept in memory only" in index,
    "disconnect clears token": "lastConnectionToken = undefined;" in build_script and "mcpTokenInput.value = \"\";" in build_script,
    "bundle has no global integrated plugin management": "manage:projects" not in json.dumps(manifest),
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS " if ok else "FAIL ") + name)
if failed:
    raise SystemExit("Penpot read-only plugin validation failed: " + ", ".join(failed))
print("Penpot standalone read-only plugin validation passed.")

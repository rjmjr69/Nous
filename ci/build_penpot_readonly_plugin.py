#!/usr/bin/env python3
"""Build the standalone, least-privilege Penpot MCP plugin from a pinned upstream source."""
from pathlib import Path
import json
import os
import shutil
import subprocess
import tempfile

UPSTREAM = "https://github.com/penpot/penpot.git"
UPSTREAM_COMMIT = "c69e584129e46293f79561cc5190d004e8cfdd36"
WS_URI = "wss://design.penpot.app/mcp/ws"

READ_ONLY_HASHES = {
    "d2e15765deb34bc68af3360e1f1cd007961c1a4c15987a7d99f72f753c6cb6cd",
    "7e0375134613608697b01329da4a240fc197b7c3dc27125ee797183ac9b71fa8",
    "197a6a6c604f2831599c5dd05bf8e12f0a65c6525946bd156ef7777c48d1ce35",
    "80d50228343f796631a23791582eb7586f1b67e828bd438359f0f2c02429cb8d3c",
}

def run(args, cwd=None, env=None):
    print("+", " ".join(map(str, args)))
    subprocess.run(args, cwd=cwd, env=env, check=True)

def replace_once(path: Path, old: str, new: str):
    text = path.read_text()
    if new in text:
        return
    if old not in text:
        raise SystemExit(f"Missing patch anchor in {path}: {old[:100]!r}")
    path.write_text(text.replace(old, new, 1))

def main():
    repo = Path.cwd()
    output = repo / "penpot-readonly-plugin" / "dist"
    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="nous-penpot-") as temp:
        checkout = Path(temp) / "penpot"
        run(["git", "clone", "--filter=blob:none", "--no-checkout", UPSTREAM, str(checkout)])
        run(["git", "fetch", "--depth", "1", "origin", UPSTREAM_COMMIT], cwd=checkout)
        run(["git", "checkout", "--detach", UPSTREAM_COMMIT], cwd=checkout)

        mcp_root = checkout / "mcp"
        plugin = mcp_root / "packages" / "plugin"
        manifest_path = plugin / "public" / "manifest.json"
        manifest = json.loads(manifest_path.read_text())
        manifest["name"] = "NOUS Penpot Read-Only Bridge"
        manifest["description"] = "Read-only Penpot bridge for NOUS. Uses a user-supplied MCP key held in memory only."
        manifest["scope"] = "workspace"
        manifest["permissions"] = ["user:read", "content:read", "library:read"]
        manifest["icon"] = "icon.svg"
        icon_path = plugin / "public" / "icon.svg"
        icon_path.write_text(
            '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 128 128">'
            '<rect x="4" y="4" width="120" height="120" rx="24" fill="#172033"/>'
            '<path d="M34 96V32h13l34 42V32h13v64H81L47 54v42z" fill="#f4f7fb"/>'
            '</svg>'
        )
        manifest_path.write_text(json.dumps(manifest, indent=2) + "\n")

        # Make the Penpot-injected integration object optional for a normal file-scoped plugin.
        plugin_ts = plugin / "src" / "plugin.ts"
        replace_once(
            plugin_ts,
            "const isIntegratedRemoteMcp = !!mcp;",
            "const mcpIntegration = typeof mcp === \"undefined\" ? undefined : mcp;\nconst isIntegratedRemoteMcp = !!mcpIntegration;"
        )
        text = plugin_ts.read_text().replace("mcp?.", "mcpIntegration?.").replace("if (mcp) {", "if (mcpIntegration) {").replace("mcp.", "mcpIntegration.")
        plugin_ts.write_text(text)

        # A standalone read-only plugin does not persist rollback state.
        text = plugin_ts.read_text()
        text = text.replace(
            'import { LocalStorageRollbackStore, RollbackLog, type RollbackStore } from "./RollbackLog";',
            'import { RollbackLog } from "./RollbackLog";'
        )
        start = text.find("function createRollbackStore(): RollbackStore | undefined {")
        end = text.find("\n}\n", start)
        if start < 0 or end < 0:
            raise SystemExit("Could not locate rollback store factory.")
        text = text[:start] + "function createRollbackStore(): undefined {\n    return undefined;\n}" + text[end + 2:]
        plugin_ts.write_text(text)

        # Add a password field; the key is never persisted by the plugin.
        index_html = plugin / "index.html"
        replace_once(
            index_html,
            '            <button type="button" id="connect-btn"',
            '''            <label class="token-label" for="mcp-token">Penpot MCP key</label>
            <input id="mcp-token" type="password" autocomplete="off" spellcheck="false"
                placeholder="Paste your Penpot MCP key" aria-label="Penpot MCP key" />
            <p class="token-help">Sent over WSS and kept in memory only. Disconnect clears it.</p>

            <button type="button" id="connect-btn"'''
        )

        main_ts = plugin / "src" / "main.ts"
        replace_once(
            main_ts,
            'const connectBtn = document.getElementById("connect-btn") as HTMLButtonElement;',
            'const connectBtn = document.getElementById("connect-btn") as HTMLButtonElement;\nconst mcpTokenInput = document.getElementById("mcp-token") as HTMLInputElement;'
        )
        replace_once(
            main_ts,
            'function disconnectFromMcpServer(): void {\n    shouldReconnect = false;',
            'function disconnectFromMcpServer(): void {\n    shouldReconnect = false;\n    lastConnectionToken = undefined;\n    if (mcpTokenInput) mcpTokenInput.value = "";'
        )
        replace_once(
            main_ts,
            '''connectBtn?.addEventListener("click", () => {
    connectToMcpServer();
});''',
            '''connectBtn?.addEventListener("click", () => {
    const token = mcpTokenInput?.value.trim();
    if (!token) {
        updateConnectionStatus("error", "Enter your Penpot MCP key.");
        return;
    }
    connectToMcpServer(PENPOT_MCP_WEBSOCKET_URL, token);
    if (mcpTokenInput) mcpTokenInput.value = "";
});'''
        )
        replace_once(
            main_ts,
            '''                shouldReconnect = false;
                cancelReconnect();
                return;''',
            '''                shouldReconnect = false;
                cancelReconnect();
                lastConnectionToken = undefined;
                if (mcpTokenInput) mcpTokenInput.value = "";
                return;'''
        )

        # Cap the plugin response before it reaches the hosted server.
        main_ts.write_text(main_ts.read_text().replace(
            "const MAX_TASK_RESPONSE_SIZE_REMOTE_MCP = 15_000_000;",
            "const MAX_TASK_RESPONSE_SIZE_REMOTE_MCP = 48 * 1024;"
        ))

        # Fixed-template hash allowlist: the hosted server may only execute the four NOUS reads.
        handler = plugin / "src" / "task-handlers" / "ExecuteCodeTaskHandler.ts"
        handler_text = handler.read_text()
        if "ALLOWED_NOUS_READ_ONLY_CODE_HASHES" not in handler_text:
            import_anchor = 'import { ExecuteCodeTaskConsole } from "../ExecuteCodeTaskConsole.ts";'
            hash_lines = ",\n    ".join(json.dumps(value) for value in sorted(READ_ONLY_HASHES))
            allowlist = (
                import_anchor
                + "\n\nconst ALLOWED_NOUS_READ_ONLY_CODE_HASHES = new Set<string>([\n    "
                + hash_lines
                + "\n]);"
            )
            if import_anchor not in handler_text:
                raise SystemExit("Missing ExecuteCodeTaskHandler import anchor.")
            handler_text = handler_text.replace(import_anchor, allowlist, 1)
            handler_text = handler_text.replace(
                "        this.context.console.resetLog();",
                '''        const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(task.params.code));
        const codeHash = Array.from(new Uint8Array(digest), (byte) => byte.toString(16).padStart(2, "0")).join("");
        if (!ALLOWED_NOUS_READ_ONLY_CODE_HASHES.has(codeHash)) {
            task.sendError("Read-only bridge rejected an unrecognized code template.");
            return;
        }

        this.context.console.resetLog();''',
                1
            )
            handler_text = handler_text.replace(
                "const workspaceReady = () => !management || management.workspace.status === \"ready\";",
                "const workspaceReady = () => !!penpot.currentFile && (!management || management.workspace.status === \"ready\");",
                1
            )
            handler.write_text(handler_text)

        # The upstream Node VM tests do not expose browser Web Crypto by default.
        # Inject a deterministic allowed digest into the test VM; production still uses Web Crypto.
        handler_test = plugin / "src" / "ExecuteCodeTaskHandler.test.ts"
        replace_once(
            handler_test,
            """    const context: Record<string, unknown> = {
        console,
        exports: taskExports,""",
            """    const context: Record<string, unknown> = {
        console,
        TextEncoder,
        crypto: { subtle: { digest: async () => Uint8Array.from([
            0xd2, 0xe1, 0x57, 0x65, 0xde, 0xb3, 0x4b, 0xc6,
            0x8a, 0xf3, 0x36, 0x0e, 0x1f, 0x1c, 0xd0, 0x07,
            0x96, 0x1c, 0x1a, 0x4c, 0x15, 0x98, 0x7a, 0x7d,
            0x99, 0xf7, 0x2f, 0x75, 0x3c, 0x6c, 0xb6, 0xcd
        ]) } },
        exports: taskExports,"""
        )
        test_text = handler_test.read_text()
        if "context.crypto =" not in test_text:
            replace_once(
                handler_test,
                '    Object.defineProperty(context, "penpot",',
                """    context.crypto = { subtle: { digest: async () => Uint8Array.from([
        0xd2, 0xe1, 0x57, 0x65, 0xde, 0xb3, 0x4b, 0xc6,
        0x8a, 0xf3, 0x36, 0x0e, 0x1f, 0x1c, 0xd0, 0x07,
        0x96, 0x1c, 0x1a, 0x4c, 0x15, 0x98, 0x7a, 0x7d,
        0x99, 0xf7, 0x2f, 0x75, 0x3c, 0x6c, 0xb6, 0xcd
    ]) } };
    context.TextEncoder = TextEncoder;
    Object.defineProperty(context, "penpot","""
            )
        if "context.crypto =" not in handler_test.read_text():
            raise SystemExit("Failed to install deterministic crypto in plugin test VM.")
        replace_once(
            handler_test,
            '    const penpot: Record<string, unknown> = {\n        flags: {',
            '    const penpot: Record<string, unknown> = {\n        currentFile: { id: "file-1", name: "Test file" },\n        flags: {'
        )

        # Point the standalone plugin at Penpot SaaS' hosted MCP WebSocket endpoint.
        vite = plugin / "vite.config.ts"
        vite.write_text(vite.read_text().replace(
            'process.env.WS_URI || "http://localhost:4402"',
            f'process.env.WS_URI || "{WS_URI}"'
        ))

        # Show a versioned, secret-safe connection diagnostics panel for owner troubleshooting.
        bridge_build_id = "NOUS-ReadOnly-Bridge-2026.12.05-" + UPSTREAM_COMMIT[:12]
        replace_once(
            index_html,
            '            <details class="collapsible-section" id="execution-status">',
            '''            <details class="collapsible-section" id="connection-diagnostics">
                <summary class="collapsible-header">
                    <span class="body-s">Connection diagnostics</span>
                </summary>
                <div class="collapsible-body">
                    <span class="body-s tool-label">Safe diagnostic summary (does not include the MCP key or design content)</span>
                    <textarea id="connection-diagnostics-output" class="code-textarea" readonly rows="8"></textarea>
                    <button type="button" id="copy-connection-diagnostics" data-appearance="secondary">
                        Copy safe diagnostics
                    </button>
                    <span id="connection-diagnostics-feedback" class="body-s" role="status"></span>
                </div>
            </details>

            <p id="bridge-build-label" class="body-s">NOUS Read-Only Bridge</p>

            <details class="collapsible-section" id="execution-status">'''
        )

        replace_once(
            main_ts,
            'const sessionIdDisplay = sessionIdEl ? new SessionIdDisplay(sessionIdEl, navigator.clipboard) : null;',
            '''const sessionIdDisplay = sessionIdEl ? new SessionIdDisplay(sessionIdEl, navigator.clipboard) : null;
const NOUS_BRIDGE_BUILD_ID = "__BRIDGE_BUILD_ID__";
const NOUS_PENPOT_UPSTREAM_COMMIT = "__UPSTREAM_COMMIT__";
const bridgeBuildLabel = document.getElementById("bridge-build-label") as HTMLElement;
const diagnosticsOutput = document.getElementById("connection-diagnostics-output") as HTMLTextAreaElement;
const copyDiagnosticsBtn = document.getElementById("copy-connection-diagnostics") as HTMLButtonElement;
const diagnosticsFeedback = document.getElementById("connection-diagnostics-feedback") as HTMLElement;
if (bridgeBuildLabel) bridgeBuildLabel.textContent = "Bridge build: " + NOUS_BRIDGE_BUILD_ID;'''.replace("__BRIDGE_BUILD_ID__", bridge_build_id).replace("__UPSTREAM_COMMIT__", UPSTREAM_COMMIT)
        )

        replace_once(
            main_ts,
            'let isIntegratedRemoteMcp = false;',
            '''let isIntegratedRemoteMcp = false;
let lastCloseCode: number | null = null;
let lastCloseCategory = "not_closed";
let versionMismatchDetected = false;'''
        )

        replace_once(
            main_ts,
            'function updateConnectionStatus(code: string, label: string): void {',
            '''function buildConnectionDiagnostics(): string {
    const socketState = ws
        ? (["CONNECTING", "OPEN", "CLOSING", "CLOSED"][ws.readyState] ?? "UNKNOWN")
        : "NONE";
    return [
        "NOUS Penpot Read-Only Bridge",
        "Bridge build: " + NOUS_BRIDGE_BUILD_ID,
        "Pinned Penpot upstream: " + NOUS_PENPOT_UPSTREAM_COMMIT,
        "WebSocket endpoint: " + PENPOT_MCP_WEBSOCKET_URL,
        "UI connection state: " + (statusPill?.dataset.status ?? "unknown"),
        "WebSocket ready state: " + socketState,
        "Plugin initialize handshake complete: " + (connectionReady ? "yes" : "no"),
        "Design session ID present: " + (connectionSessionId ? "yes" : "no"),
        "Last close code: " + (lastCloseCode === null ? "none" : String(lastCloseCode)),
        "Last close category: " + lastCloseCategory,
        "Version mismatch warning received: " + (versionMismatchDetected ? "yes" : "no"),
        "Reconnect attempts: " + String(reconnectAttempts),
        "Penpot tab visibility: " + document.visibilityState,
        "Integrated remote mode: " + (isIntegratedRemoteMcp ? "yes" : "no"),
        "MCP key included: no",
        "Design content included: no",
    ].join("\\n");
}

function refreshConnectionDiagnostics(): void {
    if (diagnosticsOutput) diagnosticsOutput.value = buildConnectionDiagnostics();
}

function updateConnectionStatus(code: string, label: string): void {'''
        )

        replace_once(
            main_ts,
            '''    parent.postMessage(
        {
            type: "update-connection-status",''',
            '''    refreshConnectionDiagnostics();
    parent.postMessage(
        {
            type: "update-connection-status",'''
        )

        replace_once(
            main_ts,
            '''        ws.onclose = (event: CloseEvent) => {
            if (ws !== socket) return;
            stopHeartbeat();''',
            '''        ws.onclose = (event: CloseEvent) => {
            if (ws !== socket) return;
            lastCloseCode = event.code;
            lastCloseCategory = event.code === 1008
                ? "policy_violation_or_protocol_mismatch"
                : event.code === 1011
                    ? "server_error_or_initialization_failure"
                    : event.code === 1006
                        ? "abnormal_disconnect"
                        : "closed";
            stopHeartbeat();'''
        )

        replace_once(
            main_ts,
            '''            connectionSessionId = null;
            connectionReady = false;
            if (!shouldReconnectAfterClose(event.code)) {''',
            '''            connectionSessionId = null;
            connectionReady = false;
            refreshConnectionDiagnostics();
            if (!shouldReconnectAfterClose(event.code)) {'''
        )

        replace_once(
            main_ts,
            '''    if (event.data.type === "version-mismatch") {
        if (versionWarningEl && versionWarningTextEl) {''',
            '''    if (event.data.type === "version-mismatch") {
        versionMismatchDetected = true;
        refreshConnectionDiagnostics();
        if (versionWarningEl && versionWarningTextEl) {'''
        )

        replace_once(
            main_ts,
            '''disconnectBtn?.addEventListener("click", () => {
    disconnectFromMcpServer();
});''',
            '''disconnectBtn?.addEventListener("click", () => {
    disconnectFromMcpServer();
});

copyDiagnosticsBtn?.addEventListener("click", () => {
    refreshConnectionDiagnostics();
    navigator.clipboard.writeText(buildConnectionDiagnostics()).then(() => {
        if (diagnosticsFeedback) diagnosticsFeedback.textContent = "Copied safe diagnostics. No MCP key or design content is included.";
    }).catch(() => {
        if (diagnosticsFeedback) diagnosticsFeedback.textContent = "Clipboard unavailable. Select and copy the diagnostic text above.";
    });
});'''
        )

        # Build with the upstream pinned workspace and lockfile.
        run(["corepack", "enable"])
        run(["corepack", "prepare", "pnpm@12.23.0", "--activate"])
        env = os.environ.copy()
        env["WS_URI"] = WS_URI
        run(["pnpm", "install", "--filter", "mcp-plugin...", "--frozen-lockfile"], cwd=mcp_root, env=env)
        run(["pnpm", "--filter", "mcp-plugin", "test"], cwd=mcp_root, env=env)
        run(["pnpm", "--filter", "mcp-plugin", "build"], cwd=mcp_root, env=env)

        built = plugin / "dist"
        if not (built / "manifest.json").is_file() or not (built / "plugin.js").is_file():
            raise SystemExit("Penpot read-only plugin build did not produce manifest.json and plugin.js.")
        if output.exists():
            shutil.rmtree(output)
        shutil.copytree(built, output)
        (output / ".nojekyll").write_text("")

    print("Standalone Penpot read-only plugin built at", output)

if __name__ == "__main__":
    main()

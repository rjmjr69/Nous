# NOUS Penpot integration status — December 10, 2026

## Mainline implementation
The Penpot remote MCP and read-only bridge code is present on main Build305. The old Penpot branches #256–269 and plugin/bridge branches are historical development streams; do not revive or merge them blindly.

Implemented on main:
- Official remote MCP Streamable HTTP client pinned to design.penpot.app/mcp/stream.
- OAuth metadata discovery, PKCE, state/issuer validation and callback replay prevention.
- Public-client token exchange without a client secret.
- Encrypted token storage using SecureKeyVault-backed encryption.
- Owner-mode checks around authorization, session verification and design access.
- Explicit Penpot tab session verification and user selection.
- Closed host-side read-only allowlist and bounded response parsing.
- Five app-authored operations: overview, layers, hierarchy, tokens and library.
- Model-supplied raw execute_code is blocked; fixed host-authored scripts only.
- Optional standalone read-only plugin fallback with a narrow manifest permission set.

## Remaining
- Owner's first live OAuth connection.
- Live Penpot tab connection, session ID verification and explicit selection.
- Real inspection of a design file with each of the five commands.
- Confirmation that attempted writes and raw model code are rejected.
- Penpot-side revoke and NOUS local-token removal acceptance.
- Optional plugin hosting/CORS readiness if the fallback is needed.

## Current risk / guidance
The old setup guide incorrectly described the bridge as non-OAuth-only and led with a pasted MCP key. The preferred flow is built-in OAuth remote MCP. The optional plugin-key flow is fallback only and must be treated as secret-bearing clipboard material. The app-side read-only allowlist is the safety boundary; the OAuth mcp scope alone is not proof of read-only access.

## Official references
- https://help.penpot.app/mcp/
- https://github.com/penpot/penpot-mcp
- https://doc.plugins.penpot.app/interfaces/Penpot
- https://help.penpot.app/plugins/getting-started/

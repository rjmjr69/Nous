# NOUS Penpot Read-Only Integration — Setup Guide

Updated: December 10, 2026

## Current implementation status

The Penpot integration is already present in main (Build305). It includes:
- Official Penpot remote MCP Streamable HTTP endpoint pinned to `https://design.penpot.app/mcp/stream`.
- OAuth authorization-code + PKCE using Penpot's published issuer/resource metadata.
- Strict callback state and issuer validation; one-time pending authorization consumption.
- Bearer token encrypted with SecureKeyVault-backed storage; ciphertext only in SharedPreferences.
- Owner-mode gate for authorization, session verification and design data access.
- Explicit per-tab session verification and owner selection; no automatic selection, even when only one tab is available.
- App-authored bounded read-only operations: file/page overview, layer inventory, hierarchy tree, token inventory and library inventory.
- Raw model-supplied `execute_code` blocked. Only fixed host-authored inspection scripts are used internally.
- Separate optional standalone NOUS read-only plugin fallback. It is not required for the built-in OAuth/SDK route.

**What is not yet verified:** a real owner account connection, live design-tab selection and a successful read-only inspection from the owner's Penpot workspace. Automated tests do not replace this acceptance.

## Preferred setup: built-in OAuth remote MCP

1. Install a current NOUS Full or Lite debug build that contains the Penpot controls.
2. Unlock NOUS owner mode.
3. Open NOUS Settings and scroll to the Plugins / Skill Packs area containing the Penpot controls.
4. Tap **Connect Penpot (OAuth)**. If an authorization already exists, the button may say **Reconnect Penpot**.
5. NOUS discovers Penpot's OAuth metadata, validates the issuer/resource/endpoints and required capabilities, creates a PKCE authorization request, and opens a browser Custom Tab.
6. Review the NOUS client identity and requested MCP access in Penpot. Approve only if you intend to authorize NOUS.
7. Return to NOUS. The app validates the callback state and issuer, exchanges the authorization code without a client secret, and stores the bearer token encrypted. Do not copy the token into chat, email, GitHub or documentation.
8. In Penpot, open the design file you want NOUS to inspect. In that design tab, choose **MCP → Connect**. Each design tab has its own MCP session.
9. Copy that tab's session ID from Penpot's MCP menu.
10. Back in NOUS, paste the session ID into **Penpot MCP session ID**, then tap **Verify & add Penpot tab**.
11. After NOUS verifies the exact tab and file metadata, tap **Select** for that tab. NOUS deliberately does not auto-select a tab, even if only one tab is connected.
12. Try a read-only command:
   - `/penpot-overview` — file and page metadata.
   - `/penpot-layers` — bounded flat layer inventory.
   - `/penpot-hierarchy` — bounded nested page hierarchy.
   - `/penpot-tokens` — bounded design-token inventory.
   - `/penpot-library` — bounded library colors, typography and components.

The selected session is a routing identifier, not a credential. NOUS validates it against the live Penpot connection and does not persist or log the session ID.

## Read-only enforcement

Penpot's official MCP server supports both read and write operations, and its documentation warns that connected agents can create, rename, move, delete and restyle design objects. NOUS therefore does not rely on prompt wording or the OAuth scope alone for read-only safety.

The NOUS host:
- Pins the remote endpoint to the exact Penpot HTTPS origin and MCP path.
- Requires owner mode before token access, tab verification or design inspection.
- Uses a closed allowlist of read-only tool names and app-authored operations.
- Blocks model-invoked raw `execute_code`.
- Uses fixed host-authored scripts for the five bounded inspection operations.
- Enforces response-size, item-count, depth and field limits before returning data to the assistant.
- Requires explicit owner selection of the verified design tab.

The OAuth token is a bearer credential and is stored encrypted. Never include it in diagnostics or prompts.

## Optional fallback: standalone NOUS Read-Only Bridge plugin

Use this only if the built-in OAuth/SDK path is unavailable or you specifically need the plugin workflow.

1. In NOUS owner mode, tap **Copy read-only plugin install URL**.
2. Install the pinned **NOUS Penpot Read-Only Bridge** manifest in Penpot.
3. Authorize Penpot in NOUS first, then use **Copy MCP key for read-only plugin** only when you are ready to paste it into the plugin's password field.
4. The key is sensitive, copied to the Android clipboard for a short handoff, and NOUS attempts to clear its exact clipboard entry after 60 seconds. Paste it only into the NOUS read-only plugin. Do not paste it into ChatGPT or another MCP client.
5. Keep the Penpot plugin UI and selected design tab open while connected.

The standalone plugin requests only `user:read`, `content:read` and `library:read`. It holds the key in JavaScript memory and clears it on disconnect. Its WebSocket connection uses TLS, but query-string credentials can be exposed to infrastructure logs; prefer the built-in OAuth remote MCP route where possible.

The plugin readiness check verifies only that the pinned manifest and assets are reachable and have the expected permissions. An AVAILABLE result does not prove that a Penpot tab is connected or that design data was read.

## Disconnect and revoke

- In NOUS, use **Remove local Penpot token** to delete the locally stored encrypted token.
- Removing the local token does not revoke the authorization at Penpot. Revoke the app's access separately in Penpot account settings if you no longer want NOUS authorized.
- Remove or deselect verified Penpot tabs in NOUS when finished.
- If using the optional plugin fallback, disconnect the plugin and clear its in-memory key.

## Troubleshooting

- **OAuth discovery/issuer failure:** do not bypass validation or paste a token manually. Record the sanitized error and retry later.
- **Authorization callback rejected:** restart the sign-in from NOUS; pending PKCE state is one-time and expires.
- **Tab verification fails:** make sure the intended Penpot design tab is open and choose MCP → Connect in that tab; copy the session ID from that same tab.
- **No data returned:** confirm owner mode is still unlocked and that the intended session is explicitly selected.
- **Plugin manifest unavailable:** the optional fallback's pinned asset host may not have CORS/Pages configured. This does not mean the built-in OAuth/SDK route is unavailable.
- **Tool rejected:** only the five app-authored read-only operations are supported. Raw code execution and design writes are intentionally blocked.

## Official references

- Penpot remote/local MCP setup and per-tab connection: https://help.penpot.app/mcp/
- Penpot official MCP server architecture and tool surface: https://github.com/penpot/penpot-mcp
- Penpot Plugin API: https://doc.plugins.penpot.app/interfaces/Penpot
- Penpot plugin permission types: https://help.penpot.app/plugins/getting-started/

## Acceptance checklist

- [ ] Owner mode unlocked.
- [ ] OAuth consent completed and callback accepted.
- [ ] Penpot token stored encrypted; no token displayed or logged.
- [ ] Intended design tab connected in Penpot.
- [ ] Session ID verified by NOUS.
- [ ] Owner explicitly selected the verified tab.
- [ ] All five read-only inspection commands return bounded data.
- [ ] Attempted write tool and raw model-supplied execute_code are rejected.
- [ ] Token removal and Penpot-side revocation understood.

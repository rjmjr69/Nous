# Remote MCP tool trust — implementation log

**Branch:** `feature/mcp-tool-trust-registry-20261212`  
**Parent feature branch:** `feature/android-agent-bridge-20261212`  
**Parent code SHA:** `67d3a75f6e1688d582faff643e06fbfba6739b96`  
**Status:** Phase B trust-pin foundation added; CI and Android integration pending.

## Existing code inventory
- Official Kotlin MCP SDK client 0.16.0 and Streamable HTTP client are already used by `McpSdkConnectorClient`.
- Context7 and Penpot have host-authored profiles; generic servers are discovery-only.
- OAuth metadata discovery and PKCE S256/resource-bound authorization primitives already exist.
- Penpot OAuth token exchange and encrypted storage are vendor-specific and should be generalized only after review.

## New code
- `McpToolApprovalStore.kt`: bounded encrypted owner-approved tool-definition registry.
- SHA-256 fingerprint includes endpoint, tool name, description, input schema, output schema and annotations.
- A changed definition invalidates the prior pin.
- Corrupt ciphertext fails closed; owner access is required for approve/check/revoke.
- The approval record is NOT a generic execution grant. A host-authored connector profile and execution-time checks remain mandatory.
- `McpToolTrustFingerprintTest.kt`: covers stable fingerprints, definition drift, unsafe endpoints, malformed schemas and bounds.

## Exact commits
- `1a8b02d0c2d6aed729fec388f39e0902cf6386a1` add encrypted MCP tool approval registry
- `3dd687d4db699340df8a73a418d91aef5c67739f` add trust fingerprint regression tests
- `a40315b3a9d9ab6179af5f21d97a8bfeaf3ceca3` expire stale approval pins and reject duplicate records
- `ab7bf2532510cfe64019b644bba0ed7470204733` refresh MCP, OAuth, ADK and SmartThings research documentation

## Required verification
- Android CI, unit tests, lint, Full/Lite build and OSV/SBOM.
- Add store-level tests with encrypted preference fixtures and owner lock/guest transitions.
- Add DNS/IP/redirect validation before arbitrary endpoint connections.
- Do not enable arbitrary MCP tool calls or treat server hints as authorization.

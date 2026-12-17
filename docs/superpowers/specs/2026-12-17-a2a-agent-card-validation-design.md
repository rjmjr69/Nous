# A2A Agent Card validation design

**Date:** 2026-12-17  
**Status:** Owner-approved first implementation slice  
**Parent roadmap:** `docs/ROADMAP.md`  
**Research:** `docs/AGENT_INTEROPERABILITY_RESEARCH_2026-12-17.md`

## Intent

Allow NOUS to inspect a user-selected A2A 1.0 agent endpoint and understand what it claims to offer without granting it execution authority. This is the first safe building block for connecting independent agents and later delegating bounded tasks.

## Approaches considered

1. **Embed a full agent framework/SDK now.** Rejected for the first slice: it adds another orchestration layer, dependencies and transport behavior before NOUS has an approved remote-agent trust model.
2. **Treat any discovered card as an executable provider/tool.** Rejected: remote metadata is untrusted and would bypass the existing AgentToolRegistry/AgentTaskExecutor gates.
3. **Small, pure Kotlin card validator, then a bounded transport client.** Selected: reuses the existing Kotlin/JSON/URI/OkHttp/Ktor stack, introduces no runtime dependency and keeps discovery separate from execution.

## Goals

- Parse the A2A 1.0 public Agent Card from a user-selected HTTPS URL.
- Validate required identity fields, protocol interfaces, skill metadata, capability flags and security requirements.
- Select only a supported JSONRPC interface with protocolVersion 1.0.
- Require the selected interface URL to have the same HTTPS origin as the Agent Card URL.
- Bound the raw card size, interface count, skill count and all user-visible strings.
- Record a SHA-256 fingerprint of the exact card bytes.
- Report whether authentication is advertised and whether a signature field exists.
- Treat signature-present cards as unverified until JWS/JCS verification is implemented.
- Mark cost as unknown unless a separate trusted pricing/owner contract proves it.
- Keep the parser pure and unit-testable; no network, Android Context, credentials or tool invocation.

## Non-goals

- No automatic public directory crawling.
- No private-LAN HTTP endpoint in this first parser. Local Ollama/LM Studio pairing gets a separate explicit local-endpoint policy.
- No OAuth flow, credential storage, A2A message transport, push notification or task execution in this slice.
- No automatic registration of card skills as tools.
- No claim that the agent is free, safe, verified or available merely because its card parses.

## Data contract

Add `A2aAgentCardPolicy` in `AetherAI/app/src/main/java/com/aetherai/app/data/A2aAgentCardPolicy.kt`.

- `parsePublicAgentCard(json: String, cardUrl: String): AgentCardProfile`
- `AgentCardProfile`: name, description, version, optional provider organization, selected interface, bounded skills, streaming/push-notification flags, authentication-required flag, advertised security scheme IDs, signature-present-but-unverified flag and card SHA-256.
- `AgentCardInterface`: URL, binding and protocol version.
- `AgentCardSkill`: ID, name, description and bounded tags.
- The profile is discovery metadata only; it has no executable callback, credential, handler or approval grant.

## Validation rules

- Maximum raw JSON: 64 KiB.
- Agent name: 1–128 chars; version: 1–64; description: at most 1,024.
- Interfaces: 1–8; accept only HTTPS, no URL user-info, query or fragment; same origin as card URL; select JSONRPC/1.0.
- Skills: 0–64; unique IDs; ID/name at most 96 chars; description at most 512; tags at most 16, each at most 48.
- Security schemes: at most 16. A non-empty security requirement means authentication is required; parsing never obtains credentials.
- Capability booleans default false. Invalid typed values reject the card rather than coercing.
- If no supported JSONRPC 1.0 interface exists, reject as unsupported.
- Any cross-origin interface, HTTP endpoint, credential-bearing URL, query/fragment endpoint, malformed array or oversize card rejects.
- Signature presence is surfaced but never treated as verified.

## Security and execution boundary

The card's name, description, skill descriptions, tags, examples, provider URL and documentation URL are untrusted text. They must not be inserted as trusted system instructions. Later transport must use the pinned same-origin endpoint, bounded body/timeouts, safe redirect policy, endpoint DNS validation, owner approval, encrypted credentials, cancellation, idempotency and independent result verification. The remote agent must never register arbitrary code or handlers.

## Acceptance

- Valid A2A 1.0 JSONRPC card parses into a metadata-only profile.
- Cross-origin/HTTP/credential/query/fragment/unsupported-version endpoints reject.
- Duplicate/oversized/malformed skills and cards reject.
- Authentication requirements and signature presence are reported accurately without trust elevation.
- Existing Full/Lite test, lint, R8, size, SBOM/OSV, process-death and continuity gates pass on the exact head.

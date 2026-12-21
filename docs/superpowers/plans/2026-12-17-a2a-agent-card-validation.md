# A2A Agent Card validation implementation plan

**Branch:** `feature/unified-capability-execution-bridge-20261217`  
**Design:** `docs/superpowers/specs/2026-12-17-a2a-agent-card-validation-design.md`

## Task 1 — Parser regression tests

- Add `A2aAgentCardPolicyTest.kt` under `AetherAI/app/src/test/java/com/aetherai/app/data/`.
- Cover valid A2A 1.0 JSONRPC card; bounded skill parsing; auth requirements; signature present but unverified; oversized card; invalid card URL; HTTP endpoint; cross-origin endpoint; URL user-info/query/fragment; unsupported protocol binding/version; duplicate skill IDs; malformed/oversized skills.
- Assertions must prove the returned profile has no executable handler, credential, trust grant or verified-cost flag.

## Task 2 — Pure card parser

- Add `AetherAI/app/src/main/java/com/aetherai/app/data/A2aAgentCardPolicy.kt`.
- Use existing `org.json` and `java.net.URI`; do not add dependencies.
- Implement the exact limits and same-origin HTTPS rules from the design.
- Hash exact UTF-8 card bytes with SHA-256.
- Run Full and Lite unit tests; then lint and assembly.

## Task 3 — Bounded card retrieval (implemented; exact-head verification pending)

- Implemented A2aAgentCardHttpClient using the existing OkHttp dependency and NousEndpointDnsPolicy.
- It accepts public HTTPS card URLs only; disables redirects, cookies, proxy and retries; applies 5s connect / 8s read / 15s call timeouts; caps JSON response at 64 KiB; and rejects non-JSON, non-success and redirect responses.
- Added MockWebServer TLS/redirect/content-type/size/request-header tests and private/mixed DNS tests. First CI found test-library API mismatches; repaired to MockWebServer 5 APIs. Exact-head CI is pending.

## Task 3 details (implemented)

- Add an injectable HTTP transport and a bounded OkHttp implementation.
- Fetch only the standard `/.well-known/agent-card.json` path or a user-supplied exact card URL.
- Disable redirects in the first version; cap response at 64 KiB; use a short connect/read/call timeout.
- Revalidate HTTPS origin and DNS on every connection. Do not attach credentials to card discovery.
- Unit-test redirect rejection, status handling, content-type/size limits, timeout and DNS pinning.

## Task 4 — Owner pairing and trust profile

- Persist a connection profile only after the owner reviews the card summary and explicitly connects.
- Store card fingerprint, endpoint origin, selected interface, provider identity, allowed data categories, auth requirements, last-seen time and expiry.
- Keep credentials in the existing encrypted credential store; never in the profile JSON or catalog metadata.
- A changed card fingerprint or endpoint identity requires renewed review.

## Task 5 — A2A task transport

- Implement only SendMessage, GetTask and CancelTask initially.
- No push notifications, webhooks, arbitrary extension support or multi-agent chains in the first release.
- Map remote task IDs/state to existing AgentTaskExecutor checkpoints; propagate owner-session expiry and cancellation.
- Bound message, response and artifact sizes; reject unexpected content types.
- Do not treat remote task completion as verified task completion.

## Task 6 — Catalog and user experience

- Expose connected agents as metadata-only candidates with trust/auth/cost state.
- Add a minimal "Connect agent" entry with QR/URL and a concise review/approval surface.
- Never show an agent as READY until transport, auth, cost policy and host execution adapter all pass.
- Use the existing conversation UI for task progress and verified outcomes.

## Verification and release gates

- Exact-head Full/Lite tests, lint, R8, APK assembly/size budgets, SBOM/OSV, docs hygiene, continuity and process-death/no-replay.
- Test TLS failure, DNS rebinding, cross-origin endpoint, malicious card strings, expired OAuth, owner-session change, timeout, cancellation, duplicate task submission and oversized artifact.
- Device acceptance on Galaxy S23 Ultra and at least one local server on a separate PC before claiming local agent interoperability is delivered.


## Task 3 — bounded HTTPS retrieval progress

- Implemented an OkHttp-based fetcher with no cookies or credentials, no system proxy, redirects disabled, 5s connect / 8s read / 15s call timeouts, JSON-only content type and a hard 64 KiB decoded-body cap.
- Remote A2A DNS lookups reuse `NousEndpointDnsPolicy` with provider ID `a2a`; every returned address must be public and the validated address list is returned unchanged to OkHttp for the connection attempt. Local/private endpoints are deliberately excluded from this remote card-fetch path and require a separate owner-paired policy.
- Added HTTPS MockWebServer tests for successful retrieval, no auth/cookies, redirects, content type, size limits, invalid URL rejection, DNS private/mixed answer rejection and secure-client defaults.
- Added a regression block for the deprecated 192.88.99.0/24 6to4 relay-anycast range.
- Current implementation remains discovery-only: it does not register remote tools, authenticate to the agent, send tasks or mark cost/trust as verified.

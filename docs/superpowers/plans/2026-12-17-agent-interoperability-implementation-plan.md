# Agent interoperability implementation plan — 2026-12-17

**Status:** Owner-approved research; staged implementation.  
**Research:** `docs/research/2026-12-17-agent-interoperability-research.md`  
**Principle:** NOUS remains the only authority for owner permissions, approvals, cost policy and device-side execution.

## Task 1 — Preserve the verified Build380 test checkpoint
- [x] Retrieve GitHub Actions artifact 17143677746 from run 50108339412.
- [x] Verify ZIP integrity and extract Full/Lite debug APKs.
- [x] Independently calculate APK SHA-256 and match CI metadata.
- [ ] Verify APK signing identity with apksigner, 16 KB alignment and install/upgrade behavior on Galaxy S23 Ultra.
- [ ] Archive exact APK, source, diagnostics and supply-chain artifacts in approved Dropbox folders.

Build380 APK evidence:
- Full Debug: 51,916,086 bytes; SHA-256 `39df8840a71168a99a05c71196f1d98d2f2c044f9d0691f9966ed4ce8e20c2bf`; package `com.aetherai.app`.
- Lite Debug: 31,137,659 bytes; SHA-256 `6b98bc03867e0160a9493dae648086142f452d7226b2866d44c2af8e4c45d74c`; package `com.aetherai.app.lite`.
- Both: versionName `1.10.326`, versionCode `380`, debug/test only.
- Artifact ZIP: 70,352,808 bytes; SHA-256 `e7e5b6da7febbf2440f7702413f565743886b103a0862e1811a5055b560e0940`.
- Source SHA: `4d4937f321f6f28086b5ff888f9475e3174c48a8`.
- Release APKs were built with ephemeral CI signing and were not uploaded; do not distribute those.

## Task 2 — Complete existing native Android capability bridge
- [x] UnifiedCapabilityExecutionBridge and six regression tests.
- [x] Maps, ACTION_DIAL and Clock alarm-list tools.
- [x] Live permission readiness snapshot provider and parser tests.
- [x] Exact-head PR #221 Full/Lite CI, process-death, docs and continuity passed at `f24cf28858eb17c13c0a29b79c7d36681c0d3e82` (run IDs 50121082407, 50121082676, 50121082431, 50121082622).
- [ ] Complete physical-device intent handoff and contextual permission UX.
- [ ] Reconcile PR #221's stacked history with PR #210 in the approved merge order; do not declare main integrated.

## Task 3 — Fix permission-safe SMS/Bluetooth PR #223
- [x] Remove direct SmsManager send path and unnecessary RECEIVE_SMS/SEND_SMS declarations.
- [x] Require Assistant role plus READ_SMS for inbox access; use Notification Access fallback.
- [x] Add owner-confirmed editable notification reply / ACTION_SENDTO draft flow.
- [x] Add Bluetooth permission gate.
- [ ] Exact-head CI currently exposed Kotlin compiler error "This annotation is not repeatable" at DeviceCapabilities.kt around readBluetoothStatus (run 50124494049, old head 0c8423b).
- [x] Refactor Bluetooth state access into the single annotated readSystemStatus method at commit 1ebf1542c2abb270acdab5492829331cd6be7fd2.
- [ ] Confirm latest-head Full/Lite, process-death, docs and continuity after this fix. Do not weaken permission policy tests.

## Task 4 — Sharesheet
- [ ] Add tests first for exact payload preview, EXTERNAL_WRITE risk, user chooser, URI grants and owner-session recheck.
- [ ] Implement one narrow Sharesheet adapter; no automatic posting or direct third-party account access.
- [ ] Verify handoff only, not recipient-side delivery or publication.

## Task 5 — A2A discovery and card validation
- [ ] Add immutable A2A Agent Card model and bounded parser.
- [ ] Validate HTTPS, supported interface binding/version, endpoint origin, security schemes, skill IDs, response size and trust fingerprint.
- [ ] Add tests for invalid schemes, credentials in URL, private IP/loopback/metadata targets, redirects, DNS rebinding policy, malformed cards, oversized fields, duplicate skills and untrusted auth metadata.
- [ ] Owner-added URL/QR first. No broad crawling or unverified public marketplace.

## Task 6 — A2A bounded task client
- [ ] Reuse existing Ktor transport and task executor; no duplicate executor.
- [x] Implement bounded A2A 1.0 JSON-RPC send/status/cancel transport plus encrypted owner-paired Agent Card fingerprint/origin storage, with per-call data-egress approval and TLS/DNS/size/deadline guards.
- [ ] Add durable remote task journal/idempotency, streaming, artifact retrieval and cancellation recovery.
- [ ] Bound deadlines, bytes, task depth, concurrency and cost.
- [ ] Enforce data-egress approval before sharing conversation/files/location.
- [ ] Test process death, cancellation, owner lock, remote timeout, unknown result and no-replay.

## Task 7 — Local agent/model host discovery
- [ ] Define supported local endpoint profiles: Ollama/OpenAI-compatible, MCP Streamable HTTP and A2A HTTP.
- [ ] Add foreground Android NSD picker flow and selected-service grant; avoid continuous mDNS scans.
- [ ] Pair with TLS identity/fingerprint; never trust private LAN IP by itself.
- [ ] Add model list, capability probe, latency/availability and local-only data route.
- [ ] Support owner-entered host URL as fallback if discovery is unavailable.
- [ ] Measure network, battery, latency and endpoint reachability.

## Task 8 — Termux/ACP advanced connector
- [ ] Prototype only behind an explicit opt-in advanced integration.
- [ ] Require Termux RUN_COMMAND permission and allow-external-apps.
- [ ] Use a fixed allowlist of reviewed scripts and immutable hashes; never model-generated shell.
- [ ] Show command, arguments, working directory, data passed and returned output.
- [ ] Bound stdout/stderr and avoid collecting terminal history by default.
- [ ] Keep coding-agent subscription/provider authentication separate from NOUS Free Only.

## Task 9 — ADK Kotlin evaluation
- [ ] Build a disposable POC against ADK Kotlin 2.0.0 (Apache-2.0).
- [ ] Compare LiteRT-LM/ML Kit backend integration with current LocalDeviceProvider.
- [ ] Measure APK delta, memory, cold start, token speed, cancellation, tool calling and testability.
- [ ] Keep ADK behind existing NOUS provider/adapter boundary; do not delegate permission or execution authority.
- [ ] Adopt only if it reduces long-term complexity or materially improves local agent support.

## Task 10 — Public/free agent catalog
- [ ] Design curated, opt-in catalog with provider, skill, protocol, identity, privacy, pricing, auth, quota and review date.
- [ ] Do not promise a global public directory or stable free hosted agent tier.
- [ ] Unknown cost, terms, auth, data retention or endpoint trust means unavailable in Free Only.
- [ ] Allow local/private agent profiles without account or API key.

## Exit gates
- Exact-head Full/Lite tests, lint, R8, SBOM/OSV and process-death/no-replay.
- Independent human review and merge order against PR #210.
- Physical S23 Ultra testing for app handoffs, permission revocation, local inference, LAN discovery and thermal/battery use.
- Verified APK signing/upgrade path, 16 KB compatibility, checksums and Dropbox archive.

# Build395 exact-head validation complete — 2026-12-23

**PR #280:** `fix/build395-review-findings`
**Latest PR head:** `d0bdf294a97889f8c098d245c48c663edfcd8f9f`
**Latest code/test checkpoint:** `702b9feb2df4570cacf06535841ebd267fc9e2c6` (later commits through `d0bdf294` are documentation/state synchronization).
**Base:** main `40a2357c6f42c8086fbd89515502a6fa19c1250c`; **514 ahead / 0 behind**.

## Exact-head evidence

- Android Full/Lite tests, lint, R8, APK size, SBOM/OSV: run `51434404956`, job `158935342411` — **passed**.
- Process-death/no-replay: run `51434404921`, job `158935341977` — **passed**.
- Docs hygiene: run `51434404952`, job `158935342345` — **passed**.
- Agent continuity: run `51434404940`, job `158935342005` — **passed**.
- Release workflow validation: run `51434405033`, job `158935343647` — **passed**.
- Full/Lite debug APK artifact: `17707760296` (31 MB); diagnostics `17707545663`; source archive `17706652171`; supply-chain evidence `17705279171`.

The APK artifact is CI debug/test output, not owner-signed production output and not physical-device acceptance. Build380/381 remain protected.

## Remaining gates

- Fresh independent review of exact head `d0bdf294`.
- PR #210 remains the integration parent. Do not merge #280 directly to main. Once #210 passes its own exact-head gates and review, selectively reconcile #280 into the approved integration path; do not wholesale merge the divergent histories.

**Next action:** continue #283 GUI and #306 parser work in parallel while PR #210 validation completes; then perform file-level selective Build395 integration into #210. Keep Build380 untouched.

---

# Build395 — FreeAI provider and development-agent pilot

**Version:** 1.10.341  
**Version code:** 395  
**Base:** Build394 integration candidate.

## In-app FreeAI provider

- Adds FreeAI as an optional OpenAI-compatible Chat Completions provider at `https://www.freeai.com/api/v1/chat/completions`.
- Adds the documented free Auto model routes: `auto/chat:free`, `auto/coding:free`, and `auto/reasoning:free`.
- Free Only policy recognizes only those exact IDs as free. Unrecognized or newly discovered IDs remain blocked until independently verified.
- Adds FreeAI's documented device authorization: empty POST to the device endpoint, browser approval with matching user code, private polling with pending/slow-down/denial/expiry handling, short chat-completion verification, and persistence through NOUS's Android Keystore-backed encrypted credential vault.
- Validates the returned verification URL as HTTPS and restricts it to `freeai.com` or `www.freeai.com`. Device and access tokens are never displayed in UI status text.
- Adds a Settings action to connect/reconnect FreeAI; the ordinary API-key text field is hidden for this provider.
- The generic OpenAI-compatible provider implementation supplies chat and streaming. FreeAI function/tool calling is intentionally not exposed in NOUS yet; it requires a separate schema, transcript, and authorization integration test.
- Does not replace Gemini, OpenRouter, Pollinations, local models, or existing routing preferences.

## External model assistance policy

- FreeAI may be used only for manually supplied, sanitized advisory packets. No GitHub connection, repository credentials, repository clone, branch creation, PR creation, or write-enabled external agent is permitted.
- The in-app FreeAI device authorization is only a model-provider connection and does not grant repository access.
- NOCA was evaluated and explicitly rejected as an integration/runtime. General action-safety principles are documented in `docs/NOUS_ACTION_SAFETY_PRINCIPLES.md` for incremental implementation inside the existing Android-native NOUS architecture.
- External providers may receive prompts and outputs and may retain or use them under their own terms. Never send secrets, signing material, private user data, or confidential source without a separate owner-approved data-sharing decision.

## Tests and validation

- Adds device-flow decision tests for pending, slow-down, denial, expiry, successful token, failed token, and trusted verification URL validation.
- FreeAI provider and device authorization must pass Full/Lite unit tests, Kotlin compilation, lint, R8, APK assembly, process-death recovery, docs hygiene, and supply-chain validation at the exact PR head.
- No live FreeAI account has been connected in this development session; no live model response is claimed.
- No physical-device acceptance is claimed. Build380 remains untouched.
- No signing configuration, keystores, passwords, GitHub Actions secrets, or release credentials were changed.

## Deleted-conversation integrity and explicit restore

- Conversation IDs are writable only after being allocated by the active store or already present in the authenticated index. A stale queued save cannot implicitly recreate an arbitrary missing UUID.
- Deleted IDs are tombstoned for the lifetime of the store; stale saves, reads, list/search and rename paths cannot make the deleted transcript visible again.
- Explicit backup restore now reserves a valid imported UUID only when it is not already indexed, allocated, or tombstoned. If the imported UUID was deleted in this process, restore assigns a fresh local UUID instead of reviving the deleted identity.
- Regression coverage includes stale save after deletion, fresh conversation creation, explicit backup restore of a tombstoned conversation, duplicate imports, malformed records and failed writes.
- Exact-head Full/Lite tests, lint, R8/APK assembly, process-death/no-replay, docs hygiene, continuity and release-workflow validation remain required before this PR can pass acceptance. PR #280 remains gated behind PR #210; no standalone merge to main is authorized.

### Validation follow-up — duplicate fixture now uses the allocation API

The existing backup-restore test fixture now reserves its duplicate UUID through `ConversationStore.newId(preferredId)` before calling `save()`. The prior run correctly rejected an unallocated fixture ID; this is a test-only correction, not a weakening of deletion tombstones. Fresh exact-head validation is required.

### UUID canonicalization hardening

Backup-imported conversation UUIDs are now trimmed and lowercased with Locale.ROOT before duplicate lookup and reservation. Collision checks include indexed, allocated and tombstoned IDs case-insensitively, and the preferred-ID path checks owner-data access before reading the index. Regression coverage added for uppercase/whitespace input and collision avoidance. Exact-head validation pending.


## 2026-12-23 — FreeAI authorization and conversation identity hardening

- FreeAI device authorization now rejects unknown OAuth errors even if a response also contains an access token.
- Polling interval growth is capped; waits respect the remaining authorization deadline; device-flow and token-test response bodies are limited to 64 KiB.
- Device code, user code and verification URL sizes are bounded; trusted verification URLs require HTTPS on the official host and default port/443.
- Conversation IDs are normalized consistently across store operations and encryption purposes. Legacy uppercase index/file records are resolved as the same UUID, case-variant index duplicates collapse to the newest record, and orphaned files cannot be reopened after their index entry is removed.
- Added regression coverage for OAuth error precedence, polling limits, response/field size limits, HTTPS port validation, and legacy uppercase UUID operations.
- Full native-engine lifecycle tests and exact-head Full/Lite validation remain pending. This is a PR #280 branch candidate, not a release or Build380 update.


## 2026-12-23 review follow-up — rollback and updater safety

- Prevents a delayed starter-model cancellation callback from creating a rejection marker after startup recovery or acceptance has already consumed the candidate marker. Adds regressions for late rollback after recovery and after acceptance.
- Makes Build395 release previews explicit test variants in their asset names. The updater selects test APKs only for `.test` package IDs; production Full/Lite installs cannot be offered a test preview as an in-place upgrade.
- Verifies the downloaded APK's package identity matches the installed app before invoking Android's package installer; deletes and rejects unreadable/mismatched APKs.
- Updates the CI source-acceptance contract to enforce updater variant/package checks, late rollback protection, and deleted-conversation tombstone coverage.
- ConversationStore's deleted-ID tombstone/stale-save protection was independently checked in the current source and existing regression suite.

Source/test checkpoint: `6fa9bbee2d3c4110a06a6c65bb073ca67c688049`. Exact-head validation runs: docs `51425324685` and continuity `51425324705` passed; release `51425324723`, Android Full/Lite `51425324682`, process-death `51425324733` were in progress. This is not a merge or physical-device acceptance claim.

## 2026-12-23 Build395 validation milestone

PR #280 exact head `f83cee1aa13b1cd71317337ec2f036efa30bb9b3` passed Full/Lite Android CI (1,017 Full tests, 1,008 Lite tests, zero failures) and process-death/no-replay. Lint, R8, APK assembly/size, SBOM (316 components), and OSV scan step passed. Build artifacts: APK bundle `17710944650` (SHA-256 `5c3b9cecfd58fdfe761d433e574c3a7efe5add4a9403a8b249c7f99407994e7e`), diagnostics `17709984755`, supply chain `17710274201`. Both APKs are DEBUG_TEST_ONLY and Android Debug signed, not release-signed or device-accepted.

Selective integration comparison shows parent #210 already contains most Build395 production fixes. Preserve the newer parent versions of updater, GeminiNanoProvider, provider routing and MainActivity. Port only missing diagnostic redaction hardening and relevant tests/docs after fresh independent review; do not merge the divergent Build395 branch wholesale.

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

# Build395 review follow-up — 2026-12-23

**PR #280** · `fix/build395-review-findings` · code/test checkpoint `6fa9bbee2d3c4110a06a6c65bb073ca67c688049`
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c` · **ahead/behind:** 505 / 0
**Status:** targeted review fixes committed; exact-head validation is running. PR #280 remains blocked from standalone merge because PR #210 is the required Build380/Jarvis integration parent.

## Review findings and changes

1. **Late model rollback race — fixed.** `rejectModelActivationAndRestorePrevious()` now requires the candidate's pending/rejected marker to still exist. It no longer synthesizes a new rejection marker after startup recovery or acceptance has consumed the marker. Added regressions for late cancellation after recovery and late cancellation after acceptance with backup cleanup interrupted.
2. **Preview updater package mismatch — fixed.** Release preview assets are explicitly named `NOUS-Full-Test-...` / `NOUS-Lite-Test-...`. The updater matches test assets only to installed `.test` packages, and production packages cannot select those preview assets. Before opening Android's installer, the downloaded APK package identity must exactly match the installed application ID; an unreadable or mismatched APK is deleted and rejected.
3. **Conversation resurrection finding — verified already fixed in current source.** `ConversationStore` tombstones deleted IDs for the store lifetime, rejects stale saves for tombstoned IDs, and has a regression that saves, deletes, then attempts a stale save and confirms file/index/load/search remain absent. No duplicate change was made.
4. **CI acceptance contract — corrected.** The source-contract test expected the old updater test method name after the test was renamed for test-variant isolation. Updated it to assert the new updater tests, package-identity check, test-only release asset names, rollback guard and deleted-ID tombstone coverage.

## Commits

- `102e09811f18677b2f8d9c0f3534190ed56f1345` — prevent late rollback from rejecting restored model
- `0dc0a4e78d8b20c221c4da3f6a0447d0c8d02c7d` — late rollback/accepted-model regression tests
- `bdfbf26ea02b049ee7882e0cc7acf4b94f01327b` — updater test-variant and package-identity enforcement
- `98100ac953e9dc8779cb9e574e227b71b88a2efc` — updater regression tests
- `0cb91f897a5f9cc785753e530175280d84b0cf3c` — test-preview release asset naming
- `6fa9bbee2d3c4110a06a6c65bb073ca67c688049` — update CI acceptance contract for the new safeguards

## Exact-head checks on `6fa9bbee2d3c4110a06a6c65bb073ca67c688049`

- Docs hygiene `51425324685`, job `158904082116`: passed.
- Agent continuity `51425324705`, job `158904081921`: passed.
- Release workflow validation `51425324723`, job `158904082186`: running.
- Android Full/Lite `51425324682`, job `158904082496`: running.
- Process-death/no-replay `51425324733`, job `158904132773`: running.

The preceding Android run `51425081604` on `0cb91f8` failed before Gradle compilation because the Python acceptance contract still expected the old test method name. The exact assertion was updated in `6fa9bbee`; that failure is superseded and is not evidence of a Kotlin test or APK failure. Do not carry earlier green checks forward to a different head.

No merge, owner-signed APK, or physical-device acceptance is claimed. Preserve Build380/381 and keep PR #280 separate until PR #210 completes its exact-head validation/review and the approved selective integration route is ready.

---

## 2026-12-23 — imported conversation UUIDs canonicalized

PR #280 now normalizes imported UUIDs (trim + Locale.ROOT lowercase), checks index/allocation/tombstone collisions case-insensitively, and respects the owner-data gate before index reads. A regression covers uppercase/whitespace input and duplicate canonical IDs. Source/test checkpoint: `a7b0f8c894b628b045e935e6482cdff1f28dd64c`. Prior CI on `1e464fade4223ec260fa0616d83a7ca1c3b3b59b` is superseded; fresh exact-head validation is required.

---

## 2026-12-23 — Build395 duplicate-fixture allocation correction

The first post-restore-fix CI run failed one Full test because the existing duplicate fixture attempted to save a random UUID without calling `newId()`. The new store guard correctly rejected the unallocated ID; the test's restore count was therefore wrong. The fixture now explicitly reserves the duplicate UUID before saving it (test-only commit `094c6aafc198fdcc7a535a5265fc72620e17eba1`). The new tombstoned backup-restore regression passed in that run. Docs hygiene, continuity and release identity passed; process-death remains in progress. Fresh exact-head validation is required.

---

## 2026-12-23 — Build395 restore compatibility repaired

The deletion tombstone change initially exposed an explicit backup-restore path that passed a valid imported UUID to `save()` without reserving it. The restore path now uses `ConversationStore.newId(preferredId)` to reserve valid imported IDs only when safe; duplicate IDs remain duplicates and IDs tombstoned by a deletion are remapped to a fresh UUID. Regression coverage now includes stale-save rejection and restoring a deleted transcript without reviving its original ID. Code/test checkpoint: `5375af16859c99f9e963e2f8e85f7899911459db`. Changelog/remediation/handoff have been updated. Exact-head validation is pending after final ledger sync. PR #280 remains behind PR #210's integration gate; do not merge standalone to main.

---

## 2026-12-23 — deleted transcript resurrection blocked on PR #280

On `fix/build395-review-findings`, code/test checkpoint `855f0eb4f0259912e4a8bbcd56e0cc8a21c6143a`, ConversationStore now treats deletion as authoritative for the store lifetime. `newId()` registers new IDs; `save()` cannot implicitly create an arbitrary missing ID; deleted IDs are tombstoned; synchronized load/list/search prevent a stale deleted transcript from resurfacing. Regression coverage exercises save → delete → stale save and confirms file/index/load/search remain absent, while a newly allocated ID still saves and loads. Exact-head validation is pending; prior runs on intermediate commits do not validate this checkpoint. PR #280 remains behind PR #210's integration/approval gate and must not merge directly to main.

---

## 2026-12-21 — PR #279 crash-safe promotion ported into PR #280

The latest consolidated Build395 source head is ca057d3c27f8f024878682abc2f0feb7ce094ca2 (documentation checkpoint after code checkpoint de377a56a65ec33f7933ebdab66440040acf0e4d). The branch comparison showed PR #279 had a newer model-promotion transaction that PR #280 had not inherited. Its essential state machine has now been ported and adapted:
- Write a pending marker with previous/no-previous state before either rename.
- Retain the prior accepted model until runtime smoke inference succeeds.
- Recover marker-only and backup-file states after process death.
- Never restore a rejected candidate as a known-good model.
- Remove the rejection marker before consuming the backup, so interrupted rollback remains recoverable.
- Require the exact candidate's final activation-rejected marker for the one-time smoke resolver; normal routing still excludes it.
- Added regression tests for interruption before rename, no-previous recovery, retained backup, rejected candidate replacement, and exact candidate resolution.

PR #280 already contains the OpenRouter free-router alias quota guard. PR #279 will remain open until the exact-head candidate validates and is merged. Previous CI is stale for this source head.

---

## 2026-12-21 — Final review-repair source checkpoint

Latest code checkpoint: '0751b1896113d83baccb52974de49814cecf6d1c'.
- Added lifecycle-safe code export: only a temporary cache-file path is saved across Activity recreation, not a potentially large code payload; cancellation or completion removes the temporary file.
- Earlier corrections in this candidate cover exact pending-model smoke inference and rollback, cancellation-safe model promotion, Gemini Nano runtime-context preservation, no automatic cloud failover for unsupported on-device capability, local-model Free Only compatibility, Full/Lite/test Penpot callbacks, FreeAI authorization ownership and intermediate provenance, updater version suffixes, JSON Authorization redaction, tool-trace continuation, and exact inventory matching.
- NOCA remains explicitly excluded. General action-safety lessons are documented for native NOUS implementation only.

Exact-head CI must run on the final documentation/ledger head. No merge, release-signed APK, or Galaxy S23 acceptance is claimed until independently verified.

---

## 2026-12-21 — Build395 review repair checkpoint

Source head: '46fdd6321f3ef8eece45f3cd51cca11ea3b56fe4'. Additional code repairs now include:
- Preserve leading runtime weather/location/document/web/skill/continuation context in a bounded, explicitly untrusted context block for Gemini Nano, while keeping ML Kit conversation contents USER-first.
- Stop automatic cloud failover when Gemini Nano or local-device inference cannot support a capability; retain configured fallback for quota/provider availability errors. Settings now disclose that backups receive conversation/context.
- Treat all local-device model IDs as Free Only eligible because they execute locally; this preserves legacy saved selections such as 'gemma-3-1b-it'.
- Resolve Penpot OAuth callbacks against the installed BuildConfig.APPLICATION_ID for Full, Lite, and debug-test variants.
- Cancel FreeAI device authorization when its settings surface is disposed and verify the coroutine remains active before persisting a returned credential.
- Preserve actual provider/model/request metadata on intermediate SSE text chunks, so interrupted FreeAI streams retain available provenance.
- Normalize updater comparison for '-test' and '-lite-test' packages without changing their isolated package identities.
- Redact quoted JSON Authorization values; avoid duplicate tool traces on continuation; anchor local capability-inventory matching to complete questions.
- Harden pending-model rollback and cancellation recovery; the exact-candidate activation smoke test is still the only path allowed to infer against a pending candidate.

**Validation:** Previous exact-head check results are stale. Re-run Full/Lite, process-death, docs hygiene, continuity, release-workflow and supply-chain checks on the final head. Review findings remain open until a fresh independent review confirms the fixes. No merge or device acceptance is claimed.

---

# Current policy override — NOUS action safety and external-agent boundary

**Updated 2026-12-21.** Read this before following older handoff entries. NOUS will not integrate NVIDIA NOCA or adopt another computer-agent framework as a runtime. The only retained lessons are documented in `docs/NOUS_ACTION_SAFETY_PRINCIPLES.md`: deterministic authorization, fresh observation-bound actions, durable reconciliation, exact-action approvals, and evidence-gated completion. Implement these within the existing Android-native architecture.

The consolidated Build395 candidate is PR #280, branch `fix/build395-review-findings`. The candidate passed all five checks at prior head `4f26e72c8742244ad2340ca09e0593d1df1e20cd`; that evidence does not validate later commits. A critical smoke-test path issue was fixed at code commit `fb9d76ac6c1b133e5a784766988839705d80a895`: the acceptance smoke test now has a candidate-only resolver for the exact pending artifact, and owner-access loss attempts rollback before exit. The new head and subsequent documentation commit still require exact-head CI and review. Do not merge until all review blockers are resolved.

Preserve Build380 and the existing owner/Free Only/network-consent/signing boundaries. Do not claim Galaxy S23 acceptance or production signing from CI artifacts.

---

## 2026-12-21 — OpenRouter free-router alias quota guard

A final branch-inventory comparison found PR #260's one-commit quota fix was not yet present in the consolidated candidate. Ported it into PR #280: `OpenRouterFreeQuotaManager.isFreeModelId` now treats both `:free` variants and the exact `openrouter/free` alias as free models; request preflight and quota accounting use the same predicate. Added tests proving the alias shares daily exhaustion and the persisted 20-requests-per-minute window with named free variants. Documented the finding in `docs/OPENROUTER_FREE_ROUTER_QUOTA_FIX.md`. PR #260 is now a predecessor to close only after PR #280 merges and exact-main verification passes.

---

## 2026-12-21 — FreeAI downstream privacy disclosure

The FreeAI connection UI now explicitly warns that FreeAI routes prompts to third-party model providers, that providers may receive prompts/outputs and some may retain or use inputs for training, and that users should not send passwords, private keys, sensitive personal information or confidential material without checking the selected provider's terms. This closes the privacy-UX gap identified in the official FreeAI API documentation. The warning is separate from the Free Only billing restriction; free pricing does not imply private processing.

---

## 2026-12-21 — Final Build395 review-remediation checkpoint

- Fixed the exact-head Kotlin compile failure in `ProviderSettingsSection`: `localFallbackEnabled` is now included in `ProviderSettingsBindings`, delegated in the composable, and passed from the owning state.
- Hardened model replacement so a previously rejected candidate is not treated as the known-good rollback file. The stale rejected bytes and marker are removed before replacement; a new starter candidate is marked pending after the previous accepted file is safely backed up and before the new bytes become the target.
- Added a regression test for replacing a rejected candidate without preserving it as the previous model.
- The preceding exact-head run failed compilation at `MainActivity.kt:1553` because the binding was missing. That run is superseded; final-head Full/Lite, process-death, docs hygiene, continuity and release-workflow checks must be verified after this checkpoint.
- PR #280 is the consolidated main-target candidate; PR #279, #276, #245 and #244 are predecessor branches and must not be merged separately. Preserve Build380 and do not claim device acceptance or production signing.

---

## 2026-12-21 — Build395 review remediation stack (PR #280)

**Status:** Source fixes committed; PR #280 is the consolidated main-target candidate, ready for review.  
**Superseded predecessor:** https://github.com/rjmjr69/Nous/pull/279  
**Consolidated main-target PR:** https://github.com/rjmjr69/Nous/pull/280  
**Branch:** `fix/build395-review-findings`  
**Code checkpoint:** `e59c099fd66fbb3dd18b8fe172aac5256210a5c3`  
**Docs checkpoint before ledger commit:** `bc7df83ee06d1f56ae20bf8041a1b23d796db720`

- Addressed verified CodeRabbit findings from the Build394/395 review: quoted JSON Cookie/Set-Cookie redaction, conversation copy truncation, New Chat during active reply, tool trace loss, Lite test package updater detection, release preview package/signing mismatch, Penpot callback variant mismatch, and Freebuff repository-write policy contradiction.
- Also repaired local model recovery ordering, active-model deletion fallback state, starter initialization lease, HTTP cancellation disconnect timing, immediate unload status and a weak conversation persistence test.
- FreeAI Auto JSON/SSE responses now retain the actual served model, provider when supplied, request ID and token usage; the connection UI already surfaces the external-provider privacy warning.
- Starter Qwen3 no-think download is pinned to immutable Hugging Face revision `677c3daa175e7950962460ef052355a7f92e3049`; live redirect/size/SHA metadata matched and the final CDN host is allowlisted. Device runtime smoke acceptance remains pending.
- Penpot metadata branch `penpot-cimd-v3` now advertises four app-variant callbacks (commit `653b0e3fba8057fafa6232756687eace157d9b8b`).
- Added `docs/BUILD395_REVIEW_REMEDIATION.md` with scope, validation state and rollback/acceptance boundaries.
- No external Freebuff repository access was granted; no external coding agent execution is claimed.
- Build380 and `main` remain untouched.

**Parent PR #279 exact-head evidence (SHA `031135d1b861a0047c302d3a08722579df66afeb`):**
- Process-death/no-replay: passed, run `50814393498`.
- Agent continuity: passed, run `50814393564`.
- Docs hygiene: passed, run `50814393464`.
- Full/Lite tests, lint, R8, APK assembly, SBOM/OSV: passed, run `50814393510` (969 tests per variant; zero failures/errors).
- CodeRabbit review on the predecessor was incomplete/skipped; Copilot review requested, no completed independent response yet.

**Next action:** Inspect the rerun Full/Lite and process-death checks on the latest PR #280 head; confirm continuity and docs checks pass; resolve any new code/test failures; obtain independent review; merge only after all gates pass. PR #279 remains superseded.

---

## 2026-12-21 — Owner-authorized Build395 model acceptance repair (PR #279)

**Status:** Implemented on an isolated branch; exact-head CI and independent review pending.  
**PR:** https://github.com/rjmjr69/Nous/pull/279  
**Branch:** `fix/build395-model-acceptance-retry`  
**Code repair checkpoint:** `680a2928f5fe2ffa6d99635a32b51435574d0c37`  
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c` (PR #279 is now the consolidated main-target candidate, including the previous PR #276 ancestry).

- Owner explicitly authorized repairs and branch consolidation on 2026-12-21.
- Fixed the first-run setup lifecycle: choosing Download or launching the import picker no longer sets the persistent handled flag; successful activation or explicit owner dismissal/provider choice does.
- Pending/failed model candidates are marked and excluded from model inventory, configured-path resolution and automatic discovery.
- The starter download retains the previous model backup until runtime smoke inference passes. Failure, activation cancellation and owner-access loss close the engine before rollback; previous accepted model is restored when present. With no prior model, the candidate remains excluded.
- Startup recovery restores the previous model when a pending/rejected marker and backup are present.
- Added regression tests for failed-candidate exclusion, retry acceptance, immediate rollback and process-recovery rollback.
- Preserved Qwen3 URL/size/SHA pin, HTTPS/network/metered consent, owner gate, Free Only behavior, credentials, permissions, signing, secrets, Build380 and main.

**Documentation:** `docs/BUILD395_MODEL_ACCEPTANCE_RETRY.md` records scope, tests, verification gates and rollback.

**Validation:** No exact-head CI, artifact, independent review or Galaxy S23 acceptance is claimed yet. Any earlier Build395 CI is invalid for this changed head.

**Next exact action:** Freeze PR #279 after this documentation checkpoint; inspect the exact-head Full/Lite, process-death, docs hygiene and continuity runs; fix failures; request independent review on the final SHA. Once PR #279 is green/reviewed, merge it into `integration/build394-validation`, rerun PR #276 validation on its new exact head, then consolidate the stack toward main without merging duplicate historical PRs independently. Preserve Build380; never install over it.

---

## Latest exact-head validation and independent review — 2026-12-20

**PR #245:** https://github.com/rjmjr69/Nous/pull/245  
**Branch:** `fix/build391-model-download-safety`  
**Exact head:** `44c2adfc12e6483dceb665c9ee8c9a65878d472a`  
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c`  
**State:** Draft / unmerged. Build380 remains protected.

### Exact-head CI on `44c2adfc12e6483dceb665c9ee8c9a65878d472a`
- Android Full/Lite build, unit tests, lint, R8, APK assembly/size, SBOM and OSV: [run 50667761173](https://github.com/rjmjr69/Nous/actions/runs/50667761173) — SUCCESS.
- Process-death/no-replay: [run 50667761300](https://github.com/rjmjr69/Nous/actions/runs/50667761300) — SUCCESS.
- Docs hygiene: [run 50667761159](https://github.com/rjmjr69/Nous/actions/runs/50667761159) — SUCCESS.
- Agent continuity: [run 50667761206](https://github.com/rjmjr69/Nous/actions/runs/50667761206) — SUCCESS.
- Artifacts: APK archive [17382933368](https://github.com/rjmjr69/Nous/actions/runs/50667761173/artifacts/17382933368), diagnostics [17383193168](https://github.com/rjmjr69/Nous/actions/runs/50667761173/artifacts/17383193168), source [17382609174](https://github.com/rjmjr69/Nous/actions/runs/50667761173/artifacts/17382609174), supply-chain [17382569229](https://github.com/rjmjr69/Nous/actions/runs/50667761173/artifacts/17382569229). Artifact listing shows all available and not expired.
- Android job log reports BUILD SUCCESSFUL, Full/Lite debug APKs assembled, CycloneDX SBOM created and OSV scan executed. Current run artifacts have not yet had their APK hashes/signing metadata independently inspected; do not reuse prior artifact hashes as if they belonged to this run.

### CodeRabbit full review on exact head `44c2adfc12e6483dceb665c9ee8c9a65878d472a`
- CodeRabbit completed a fresh review; overall merge risk **Moderate (3/5)** and security architecture risk **High**, with partial architecture coverage.
- Four major findings to resolve before merge:
  1. MainActivity's `free_only`, `speed` and `reasoning` routing modes set `automaticFallback=true`, potentially overriding the owner's saved fallback-off choice and sending chat/context to an eligible cloud successor after Nano fails. Free Only is a cost policy, not data-egress consent.
  2. Penpot's fixed `com.aetherai.app://oauth/callback` does not match the `.test` debug and `.lite` package callback filters. Align client metadata, request URI, validator and manifest, or disable the affected OAuth flow.
  3. Gemini Nano's request policy drops leading MODEL-role context; MainActivity prepends document/web/device/skill/resume context as non-user messages. Preserve bounded context in the actual request while retaining a valid leading USER turn and tool-transcript exclusions.
  4. Deleting the active local model can clear its path but leave local fallback enabled, allowing an unaccepted retained starter artifact to be treated as ready. Clear fallback when no accepted model remains and track artifact acceptance separately.
- Additional correctness/reliability findings: blocking downloader cancellation may wait for the 45-second timeout; model-file recovery races missing-path cleanup; New Chat can interrupt then fail to switch; tool execution traces can be lost on cancellation/early exits; transcript-size fallback retains empty provenance keys; a cancellation test does not prove persistence completed; unload status can be stale; OpenRouter OAuth callback delivery may not reach the initiating side-by-side package; verified starter bytes enter the ordinary model vault before runtime acceptance; Copy Chat may claim context was sent when Nano dropped it.
- Conditional CI security finding: if a persistent development signing key is configured, the ordinary PR build workflow must not expose that key to PR-controlled Gradle execution. Current artifacts use ephemeral debug signing; no persistent key exposure is claimed for this run.
- These are advisory review findings. Verify each fix against exact source, add regression tests, and rerun exact-head CI. Do not merge based only on green tests.

### Outstanding acceptance
- Issue #263 remains open for hands-free AICore-unavailable recovery and existing-model upgrade recovery.
- Galaxy S23 acceptance of the exact candidate remains required for first-run download, local smoke inference, ordinary Q&A, multi-turn response, and AICore failure recovery.
- Do not install over Build380, uninstall Build380, merge PR #245, or claim release readiness.

---

## Live verified checkpoint — 2026-12-20 (Build391 / PR #245)

**Branch:** `fix/build391-model-download-safety`  
**Source head validated:** `302e27e1f31669f29a208098f4f8ed4fa05a8757`  
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c`  
**Status:** Draft, unmerged. Build380 remains protected.

### Exact-head validation
- Android Full/Lite CI [50664890572](https://github.com/rjmjr69/Nous/actions/runs/50664890572): SUCCESS. Full: 953 tests; Lite: 953 tests; zero failures, errors or skips in either flavor. Android lint, R8 release minification, APK assembly, APK-size gates and CycloneDX SBOM generation passed.
- Process-death/no-replay [50664890533](https://github.com/rjmjr69/Nous/actions/runs/50664890533): SUCCESS.
- Docs hygiene [50664890615](https://github.com/rjmjr69/Nous/actions/runs/50664890615): SUCCESS.
- Agent continuity [50664890543](https://github.com/rjmjr69/Nous/actions/runs/50664890543): SUCCESS.
- SBOM: 316 components. OSV scan: `results: []`.

### Artifact inspection
- APK archive [artifact 17381982979](https://github.com/rjmjr69/Nous/actions/runs/50664890572/artifacts/17381982979); diagnostics [artifact 17382241909](https://github.com/rjmjr69/Nous/actions/runs/50664890572/artifacts/17382241909); supply-chain evidence [artifact 17382840087](https://github.com/rjmjr69/Nous/actions/runs/50664890572/artifacts/17382840087).
- Full debug APK: 31,586,346 bytes; SHA-256 `e768bcdfa5b0756ac4ac7cf7c59257d9bfa670ff8ca72f4ce6a69f47bfa873cc`.
- Lite debug APK: 11,004,546 bytes; SHA-256 `1beb273b7f582d14551f7a9f679a2854fb13ba4dff89215bf5115b0674852faf`.
- Both artifacts are `DEBUG_TEST_ONLY`, not release-signed. Actual signer certificate SHA-256: `85b4fa8ae1a72ae4cece039415d9bd70ffe88e8b982a9e6d30a4272dc372d239`. This differs from the protected Build380 signer recorded as `9e394e5918c9445a42e797c55dd066ae3923b278b709fc255a17660e7c634f33`.
- Gradle debug configuration applies the `.test` suffix and Lite additionally applies `.lite`; this is intended to isolate test installations. The APK manifest package IDs have not been independently decoded in this artifact inspection. The ephemeral debug signer is not guaranteed repeatable across CI runners.
- Do not install over Build380, uninstall Build380, or treat this artifact as a release.

### Verified Build391 behavior in source
- The first-run Full setup prompt exposes a direct **Download Starter Model · 347 MB** action, with the existing explicit Wi-Fi/mobile-data confirmation.
- Qwen3 0.6B INT4 is the pinned in-app starter. After exact byte-count/SHA verification, Full initializes LiteRT-LM and runs a local-only smoke inference. Only a non-empty result enables the existing local fallback; failed initialization leaves the file inactive.
- Other model choices are browser-download/import paths, not NOUS-managed verified downloads. The current Hugging Face Qwen2.5 1.5B Q8 file page confirms a 1.6 GB LiteRT-LM artifact and SHA-256 `c4a9b7289365ab80fe599b844b77ad253eb3c53fb0e5d963d699146a6f01255e` (Apache-2.0). The Gemma 3 1B INT4 `.litertlm` page lists approximately 700 MB and requires Gemma license acceptance. These are not claimed as Galaxy S23 runtime-tested.
- Existing `QuotaAwareRouter` and `ProviderRouteOptimizer` are reused. No new provider/router framework or development-time agent has been added to the Android app.

### Remaining gates
- Owner Galaxy S23 acceptance of this new exact-head candidate: first-run flow, Qwen3 download/cancel, local smoke inference, ordinary Q&A, multi-turn response and recovery when AICore is unavailable. The previously tested Build391 candidate produced the reported AICore initialization error; this newer candidate has not yet been accepted on-device.
- Independent review remains pending. CodeRabbit's current PR comment says Draft PRs are skipped by default; this branch's config now enables draft auto-review, but no new CodeRabbit review result is claimed until it appears.
- GitHub Copilot was not successfully assigned to issue #263; no Copilot execution or returned work is claimed.
- Keep PR #245 Draft/unmerged until independent review and owner device acceptance are complete. Preserve Build380.

### Next executable action
Poll the new exact-head CI triggered by this documentation synchronization, confirm the CodeRabbit review result if one arrives, then prepare the isolated Galaxy S23 acceptance evidence. Do not merge or release.

---

# Build391 hands-free local-model repair — 2026-12-20

PR #245 remains the active Draft recovery candidate, based on main `40a2357c6f42c8086fbd89515502a6fa19c1250c`. The owner-reported Build391 failure on Galaxy S23 is being repaired on `fix/build391-model-download-safety`; implementation checkpoint `bbc0505588b9d3c164409f34159d8e261dd0a3ac`; a later test-only correction `2330a0c3118ad8b1d8f8d28ff20ee1e34fff7e29` updates stale expectations for removed model IDs. The visible guide now lists only the verified Qwen3 starter and generic import path. Fresh validation is pending.

- The existing router already supports eligible provider fallback and no-replay after streaming begins; reuse it.
- Qwen3 0.6B INT4 is the only verified in-app model download. After exact size/SHA verification, Full initializes the LiteRT-LM engine and runs a short local-only smoke inference. Only a non-empty response enables the existing local fallback route.
- The smoke prompt is in-memory only, not persisted in chat history, and not sent to cloud. Failed/cancelled activation awaits engine unload and leaves the file inactive.
- Removed unsupported local model IDs from the selectable provider model picker and removed non-downloadable model rows from the visible guide. The guide presents only the verified Qwen3 direct download and a generic import path for compatible files already owned by the user.
- Free Only, owner authorization, saved provider preferences, existing route policy and streaming no-replay remain in force.
- Full/Lite CI, APK assembly/artifact inspection and process-death/no-replay are pending at this checkpoint; docs hygiene and continuity have passed on the exact PR head. No new APK or device acceptance is claimed.
- Preserve Build380 and prior Build391 artifacts. No merge, production release or signing-key change is authorized.

---

# Official product direction — Android-first JARVIS

## Build391 integration candidate — 2026-12-20

PR #245 (`fix/build391-model-download-safety`) is the active recovery candidate, code head `f376e4396afd1cbd7c12a0b88b87f2a352b431a1`, based on main `40a2357c6f42c8086fbd89515502a6fa19c1250c`. Exact-head Full/Lite, lint, R8, APK assembly, size, SBOM/OSV, process-death, docs hygiene and continuity gates passed. Full/Lite each report 927 tests with zero failures/errors/skips. Build391 debug packages use `com.aetherai.app.test` and `com.aetherai.app.lite.test`, allowing side-by-side testing without replacing Build380. Artifacts are DEBUG_TEST_ONLY, not release signed or production attested.

**Not ready to merge:** a same-conversation request-attempt race remains; model-path/session operations still need one shared exclusive lease, safe engine/session closure, bounded redirect allowlist, crash recovery and cache invalidation. First-run prompt needs a direct download action and persistent progress/cancel state. Independent review and Galaxy S23 acceptance are pending.

PR #246 is a separate external-agent session experiment with 886 Full + 886 Lite tests and process-death/no-replay passing; keep Draft until it reuses existing NOUS credential and task stores. ADK #247 and Koog #248 remain isolated experiments after packaging/size-gate failures. Build380 remains the protected owner-tested baseline. No merge, release or framework migration is authorized until the listed gates pass.



The governing mission is [NOUS Android JARVIS Mission Directive](NOUS_ANDROID_JARVIS_MISSION_DIRECTIVE.md). It supersedes earlier broad JARVIS wording and defines NOUS as a practical Android-native personal intelligence and task-execution system that is free-first, local/resource-aware, owner-controlled and honest about platform limits.

Use Android and deterministic local capabilities first, optional local models and open-source components next, then eligible free AI resources. Paid services require explicit owner approval. Minimize battery, RAM, thermals, storage, bandwidth and APK size; respect Android permission/background restrictions; preserve reliable Q&A and verify consequential actions. Free development-time model review is advisory only and governed by [FREE_AI_DEVELOPMENT_ASSISTANCE.md](FREE_AI_DEVELOPMENT_ASSISTANCE.md).

The cinematic JARVIS concept is inspiration, not a requirement for cloud-heavy or fictional capabilities. Android-first implementation governs scope.

---

# Live integration update — 2026-12-17 handset compatibility and APK tiers

See [HANDSET_COMPATIBILITY_AND_APK_TIERS_2026-12-17.md](HANDSET_COMPATIBILITY_AND_APK_TIERS_2026-12-17.md) for the full device matrix, market context and packaging decision.

- **Packaging:** Lite is the default universal baseline; Full is an optional enhanced edition. No large model is bundled in either APK. Full may provide separately downloaded, owner-approved local models; both flavors must retain a useful model-independent path.
- **Galaxy S23:** Google's published ML Kit direct Gemini Nano custom-generation/agent matrix does not list the S23. Galaxy AI marketing features and the Snapdragon 8 Gen 2 Hexagon NPU are not proof of AICore/Gemini Nano API access. Treat S23 as strong Android hardware that may support smaller local models through another runtime, but verify by runtime probe and benchmark.
- **Market sizing:** there is no trustworthy universal public count of active handsets that support third-party local foundation models. Google's list names dozens of models across Nano 2/3/4 generations but includes tablets/Chromebooks and conditional rollouts. Avoid extrapolating model count to installed-base share.
- **Validation:** add S23, one official Nano 4 phone, Pixel 9/Nano 3, a recent upper-midrange phone and a 4–6 GB budget phone to the physical-device matrix. Measure latency, RAM, storage, battery, thermals, offline behavior and crash recovery.
- **Current integration queue:** #204 Full/Lite CI is still running (job 154660559528) on exact head 0e1f7061452a9126ec6a9d4eb2a335448048f88a; #210/#211/#221/#222/#223 historical exact-head checks passed but branches conflict with current main and must be reconciled and revalidated. Do not merge on historical evidence alone.

---

# NOUS Roadmap v2 — Build System That Cannot Drift

**Status:** canonical roadmap; it supersedes the archived `NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md` checkpoint stack and coordinates with `README.md`
**Last synchronized against main:** `7d06a77497857bd26da3e9e8b5d0810e89c4528c` (2026-12-16)
**Owner:** repository owner
**Rule of this document:** a rule that has no enforcement mechanism is deleted, not written down.

## Live integration order — 2026-12-16 (verified current checkpoint)

**Verified release baseline:** Build378 / 1.10.324 / versionCode 378 / app source b3f969c62f8faea92257b52856cb43a7dbda673f. Full/Lite APK hashes and sizes are recorded in agent-state.json. No Build379 mainline artifact or physical ARM64 acceptance is verified.

**Current main before this roadmap commit:** ace2447c657174fc4161f5a4b795c34554a43a63. Main docs hygiene 49685054763 and recovery snapshot 49685054826 passed on parent d0e58d96ee2be1083b27fd0335f76904f5f92b32. The continuity gate must be verified on the resulting documentation commit; never infer success from a previous SHA.

1. **PR #204 — combined security/restore candidate.** Exact head 440d28c0885295b76febd6d562bcd5cfdceb038f; 54 ahead / 24 behind main. Docs hygiene 49699092307 and continuity 49699092247 passed; Android Full/Lite 49699092316 is running; process-death/no-replay 49699092336 passed. A test expectation defect was fixed: the restore policy uses Kotlin require() and therefore throws IllegalArgumentException, not IllegalStateException. PR #195 and #200 are superseded and must not be merged separately. Reconcile current-main commits and rerun all exact-head gates before merge.
2. **PR #205 — Gradle bootstrap and recovery infrastructure.** Exact head 8ff45d450813f8ed5fdfab4d5f593e10eb2a9275; 55 ahead / 20 behind main. Exact-head Linux bootstrap 49698971323, Windows bootstrap 49698971199, docs hygiene 49698971238 and continuity 49698971270 passed. POSIX installer lock now records the real PID; Windows response-body reads enforce a single deadline through per-read timeouts; verified-cache backup cleanup is outside the rollback block. Android run 49698971281 is on attempt 2 after attempt 1 could not resolve the external CycloneDX Gradle plugin marker; process-death run 49698971277 is queued. Earlier process-death attempt on older head failed due emulator Android system-service startup/foreground probe instability, not a proven NOUS assertion. Three current review threads were resolved after fixes; fresh independent review and exact-head Android/process-death evidence remain required. PR #201 is superseded.
3. **PR #199 — parser/research integrity.** Head 6a01e1395d7212dcb689efd45cfadd7b53f606e3; 121 ahead / 102 behind. No exact-head CI evidence. Preserve HTML/CDATA, malformed-input safe-prefix and bounded archive extraction changes, but port/reconcile the smallest scope against current main; do not merge the historical branch wholesale.
4. **PR #203 — GUI progressive disclosure and provider provenance.** Head 373a990a3425af20c983a007b5bbfe6810eeb308; 72 ahead / 102 behind; GitHub reports mergeable=false / dirty; all 9 review threads are resolved, but the latest provider-label sink fix has no exact-head CI. Port only minimal chat-first UI and truthful upstream-provider attribution changes onto current MainActivity. Preserve uncluttered navigation; require accessibility and physical ARM64 visual acceptance.
5. **Superseded workstreams.** PR #195/#200 remain Draft/superseded by #204; PR #201 remains Draft/superseded by #205. Keep them closed out only after their replacement candidate has passed, merged and been validated on main.

**Merge gate:** exact-head Full/Lite tests, lint, R8/APK evidence, process-death/no-replay, docs hygiene, continuity, fresh independent review and current-main reconciliation are mandatory. Resolved inline comments are not approvals. Branch-protection read returned GitHub API 403; confirm approval requirements through authorized repository settings. Do not claim branch protection was verified or changed.

**Parallel-work rule:** keep #204/#205 CI moving while independently reviewing #199/#203, research compatibility warnings, and maintain the handoff/ledger. Never wait idle for one workflow and never create a branch that is left unvalidated.

## 1. Why the previous process failed

Five root causes. Each one is a design error in the process, not a lapse in effort.

| # | Root cause | Evidence | What it produced |
|---|---|---|---|
| R1 | Rules were obligations in prose, not gates in machines | Branch protection has no required checks; PRs #139/#141/#142 each merged 6–8 s after opening | "Verified" claims that nothing verified |
| R2 | `main` was declared documentation-only, so code lived on branches | Old roadmap: "Main owns documentation and coordination only"; 264 branches besides main, 22 with zero commits ahead | 253–265 branch inventories, rebase/port cycle, no releasable trunk |
| R3 | Status was hand-written per build | 99 of last 300 commits are `docs:`; README wrong in 4 measurable ways within hours | Documentation churn that consumed the time it was meant to protect |
| R4 | No immutable artifacts | No tags, no releases; artifacts expire in 30–90 days; `versionCode` fixed at 335 while labels reached Build377 | Build numbers that resolve to nothing; evidence that evaporates |
| R5 | One file held the whole app | `MainActivity.kt` 11,441 lines; every open security PR edits it | Guaranteed conflicts, untestable logic, three competing vault fixes |

The old roadmap also carried good ideas — Free Only, owner authorization, evidence over assertion, device acceptance separate from CI. Those survive below. What does not survive is the checkpoint-preparation habit, the branch-per-build model, and documentation as the source of truth.

---

## 2. Operating model

Four decisions replace the old process. Everything in Section 3 follows from them.

**M1 — Trunk-based, always releasable.** `main` is the only long-lived branch and it must always build, test and ship. Work happens on short-lived branches (target: under 3 days, one PR, one concern). No branch is named after a build number. No branch is a documentation channel. If a change cannot merge within a few days, it is split, not parked.

**M2 — Releases are the source of truth.** Every shipped state is a signed tag `vX.Y.Z` with `versionCode` bumped, plus a release carrying the APK, its SHA-256, the SBOM and the source archive. Anything not in a release is not claimed. Prose never describes a build that has no tag.

**M3 — Status is generated, not written.** CI publishes: latest green commit on `main`, current `versionCode`, open PR queue, check status, branch count. Nobody hand-writes current state. Hand-written status files are deleted.

**M4 — Decisions are recorded once, in one place.** Durable trade-offs go to `docs/decisions/NNNN-slug.md`. Change notes go in release bodies. The repo keeps a small number of documents and keeps them true.

Corollary: **the documentation rule ("every change updates six documents") is repealed.** It is replaced by: every merge updates code and tests; every release updates the release body and, if a trade-off was decided, one decision record.

---

## 3. Rules and what enforces them

### 3.1 Repository and CI

| Rule | Enforced by | Current state |
|---|---|---|
| `main` requires the `build` and `process-death` checks, up to date, no bypass for routine merges | Branch protection / ruleset | Missing — add |
| Reviews are dismissed on new pushes; conversations must resolve | Branch protection | Missing — add |
| CI runs the repo's own entry point (`./gradlew`), not ambient `gradle` | `build.yml` uses `./gradlew`; commit `gradle-wrapper.jar` or document the bootstrap | Missing — fix |
| No workflow may push to `main` | Remove `publish` job's `git push` in `penpot-readonly-plugin.yml`; review any workflow with `contents: write` | Violated |
| Default workflow token is read-only and cannot approve PRs | Org/repo Actions settings | Violated (`write`, approve allowed) |
| Actions must be SHA-pinned and restricted to an allowlist | `sha_pinning_required: true`, `allowed_actions` reduced | Unenforced |
| Every push to `main` produces a green build or is reverted | Branch protection + a revert-by-default habit | Not enforced |
| No check may assert on literal source text | Ban patterns like `ci/verify_committed_source.py`'s composable-name and AGP-version greps; assertions test behaviour | Violated |

### 3.2 Security

| Rule | Enforced by | Current state |
|---|---|---|
| Fail closed on unreadable credential, journal or backup state | A test per store: init failure, decrypt failure, truncation, wrong AAD — each must throw, never return empty | Violated (`loadProviderKeys`) |
| Every security invariant names its test | `docs/decisions/` invariant list links test path; PR template requires it | Missing |
| Signing material and third-party tokens are environment-scoped, never repo-scoped | Actions environments with required reviewers; delete unused secrets | Violated (7 repo secrets, 3 orphaned Dropbox) |
| A secret with no consumer is deleted within one week | Monthly secret inventory check; CI job lists secret names and fails on allowlist mismatch | Missing |
| Credential-bearing HTTP has one policy object | Single client factory; no second HTTP stack without the same redirect/credential policy | Two stacks (OkHttp + Ktor) |
| Update installs require a published digest | `AppUpdateManager` rejects no-digest unless owner explicitly overrides | Not required |
| Untrusted content is data, never instruction | Tool calls authorized by app policy, not model text; injection trajectory tests for web/screen content | Partially designed, untested |
| High-consequence modules have tests before feature work resumes | `PhoneCommandExecutor`, `NousAccessibilityControlService`, install path | Zero tests today |

### 3.3 Code shape

| Rule | Enforced by | Current state |
|---|---|---|
| No source file over 2,000 lines; no new file over 800 | `ci/check_source_limits.py` in CI with a shrinking allowlist for existing offenders | Violated, unenforced |
| UI composables do not hold credentials or authorization state | Review checklist + the gate lives in a non-UI module with its own tests | Violated (`MainActivity`) |
| Owner/authorization state has exactly one owner object | One controller; UI reads it, never mirrors booleans | Three copies |
| Risky logic is unit-testable without an Activity | New code in plain Kotlin objects; Robolectric only at the Compose boundary | Not the norm |
| Dependencies change through a version catalog, one upgrade per PR | Catalog + Dependabot grouping; size budget gate stays | No catalog, no Dependabot |
| R8 keep rules are justified per line | Keep-rule diff requires a `-printusage` reference in the PR | Broad keeps |

### 3.4 Documentation

| Rule | Enforced by | Current state |
|---|---|---|
| No dated status documents; no per-build handoffs | Delete the families listed in Section 8; a `docs` CI check rejects `*_STATUS_*`, `*_HANDOFF_*BUILD*`, `*_BRANCH_INVENTORY_*`, `RESUME_READ_ORDER*` | ~100 files in `docs/` |
| At most one roadmap, one README, one project map, one security checklist | Same check: fail on a second file matching those roles | Duplicated |
| Release body is the only changelog | Release workflow template | No releases |
| Decision records are append-only | `docs/decisions/` numbering check | None exist |

---

## 4. Phases

Each phase has a hard entry condition and measurable exit criteria. Do not start the next phase early; the failure mode being fixed is exactly "start everything in parallel".

### Phase 0 — Stop the bleeding (week 1)

Goal: `main` becomes trustworthy and nothing unverified ships.

Work:
1. Merge one vault fix (#146), close #149/#150, carry their extra assertions forward as issues. Add the four fail-closed tests.
2. Add required checks, stale-review dismissal, conversation resolution.
3. Read-only default token, approve-reviews off, SHA pinning required, allowed-actions reduced.
4. Delete the three Dropbox secrets; move signing secrets to a `release` environment.
5. Remove the workflow push to `main`; switch CI to `./gradlew`.
6. Tag the current known-good commit and publish the release with APK hashes and SBOM.

Exit criteria:
- A red or missing check blocks merge without an explicit bypass.
- `loadProviderKeys` has no path returning empty on failure, proven by tests.
- No workflow holds `contents: write` on `main`.
- One release exists with a verifiable asset.

### Phase 1 — Trust floor (weeks 2–3)

Goal: the security claims become executable.

Work:
1. Characterization tests for `PhoneCommandExecutor` (confirm-vs-act paths) and `NousAccessibilityControlService` (allowlist denials, audit records).
2. Consolidate owner/authorization state into one controller; delete mirrored booleans.
3. Require update digests on the non-interactive install path.
4. Single HTTP policy object; wrap or remove the second stack.
5. Prompt-injection trajectory tests: web page text and screen text that attempts tool use must not authorize anything.
6. `docs/decisions/0001-security-invariants.md` listing each invariant and its test path.

Exit criteria:
- Every invariant in the decision record maps to a passing test.
- No high-consequence module has zero test references.
- No duplicated authorization state.

### Phase 2 — Architecture extraction (weeks 3–6)

Goal: the app stops being one file.

Order matters; the vault and authorization work must land first or conflicts compound.

1. Extract session/credential state out of `MainActivity` into the existing controller (no behaviour change).
2. Extract TTS/audio host.
3. Split per-destination composables; introduce a screen-level state holder per destination.
4. Introduce `ci/check_source_limits.py` with an allowlist that only shrinks; no new violations.
5. Narrow R8 keeps using existing `-printusage` output; re-measure APK budgets.

Exit criteria:
- No file over 2,000 lines.
- `MainActivity` under 1,500 lines and contains no storage or crypto calls.
- Source-limit check fails the build on a new 900-line file.
- Lite APK within budget after keep-rule narrowing or a documented decision to keep the budget.

### Phase 3 — Distribution decision gate (week 6, blocking)

Goal: decide what this product is allowed to do, before building more of it.

Two viable answers, pick one and record it as a decision:

- **Sideload-first.** Keep SMS, call, install-packages and accessibility. Then the requirements are: signed-update story with digests, public threat model, explicit "installing an APK grant is a root-equivalent trust decision" warning, no store listing claims.
- **Play-first.** Drop `READ_SMS`, `SEND_SMS`, `RECEIVE_SMS`, `REQUEST_INSTALL_PACKAGES`, and reduce accessibility to declared accessibility use. Then the assistant loses phone automation and the roadmap must say what replaces it.

Exit criteria: `docs/decisions/000X-distribution.md` exists; `AndroidManifest.xml` matches it; README states distribution honestly.

Do not resume feature expansion before this gate.

### Phase 4 — Capability work (post-gate)

The product direction from the previous roadmap is preserved, re-sequenced against the gate:

1. **Provider intelligence** — Free Only enforcement, catalog-grounded eligibility, quota-source distinctions. Already largely built; needs the test and decision record trail.
2. **Agent execution** — durable tasks, idempotency, checkpoints, owner approval. Keep the app-owned tool registry and exact-action approval; add injection trajectory coverage.
3. **Interface** — minimal conversation-first, Work Center behind disclosure. Now extracted, so it can change without touching security code.
4. **Local inference** — Lite/Full split, size budgets, energy and startup measurement.
5. **Release engineering** — provenance attestation, dependency verification, reproducible artifacts. Moves earlier if Phase 0 review shows a supply-chain gap that matters more than features.

---

## 5. Product direction (retained)

NOUS is a local-first, free-first personal assistant that reasons, researches and carries out owner-authorized work, with a transparent Work Center and owner-controlled security. Free Only is the default; paid services need explicit owner approval. No "hack-proof" claims; defense in depth with evidence.

What changes is the claim discipline: a capability is "in the product" when a release contains it and a test proves its boundary. Not when a status file says so.

---

## 6. Additions worth making now

These were not in the previous roadmap and matter given what the app is.

1. **Prompt injection is the primary agent risk.** The app reads web pages, documents and screen text, then acts. App-owned tools plus approval is the right shape, but the boundary must be tested with adversarial content, and tool authorization must never be derivable from model output. Add a decision record and trajectory tests in Phase 1.
2. **Licence.** A public repo with no `LICENSE` is all-rights-reserved; "all free" is not legally true. Choose a licence in Phase 0, or make the repo private. This also determines whether contributions are possible.
3. **Vulnerability disclosure.** Add `SECURITY.md` with a private reporting route. An app with SMS and accessibility access will receive reports; without a route they go public.
4. **Diagnosability without leakage.** The codebase logs almost nothing (`android.util.Log` appears once), which makes device acceptance and field bugs hard to triage. Add a redacted structured logger with an explicit "never log credentials, message bodies or screen text" rule and a test for the redactor.
5. **Backup format versioning.** The v4 envelope accepts a KDF iteration range. Record the compatibility policy and a forward path (v5) before a second format exists, so restores never become guesswork.
6. **Secret inventory and rotation dates.** The audit found live credentials with no consumer. Add rotation dates to the secret policy; an unrotated signing key with no recorded owner is an incident waiting for a trigger.
7. **Metrics over narrative.** Leading indicators catch drift before it becomes another audit: PR age, check bypass count, branch count, files over limit, docs files added, secrets without consumer, tests per high-risk module.

---

## 7. Metrics and thresholds

Collected by CI into one generated status page. Breach is a review trigger, not a crisis.

| Metric | Healthy | Act when |
|---|---|---|
| PRs merged with a red/missing required check | 0 | Any — revert or fix forward same day |
| PR open age (p75) | under 3 days | over 7 days — split or close |
| Remote branches | under 15 | over 30 — prune zero-ahead and stale |
| Files over 2,000 lines | decreasing | any increase — block |
| High-risk modules with zero test references | 0 | any — block feature work |
| Secrets without a consumer | 0 | any — delete within a week |
| Docs files added per month | 0–2 | over 5 — something is being narrated instead of tested |
| Time from tag to release asset | under 1 day | over 3 days — release path is broken |
| Checks cancelled/failing on `main` | 0 | any on `main` — stop merging |

---

## 8. Documentation system

**Keep** (four roles, one file each):
- `README.md` — what it is, how to build and test, where decisions live, distribution status. Under 150 lines.
- `docs/ROADMAP.md` — this document.
- `docs/PROJECT_MAP.md` — module boundaries and ownership. Regenerated when structure changes.
- `docs/SECURITY.md` and `docs/decisions/` — invariants, threat model, one file per trade-off.

**Delete or archive to a single `docs/archive/` folder, then stop referencing:**
- `NOUS_BUILD*_STATUS*.md`, `NOUS_STATUS_*`, `NOUS_BUILD239/240/241_STATUS.md`
- `NOUS_MASTER_HANDOFF*.md` and every `*_HANDOFF_*BUILD*` / `*_HANDOFF_2026-*` variant
- `NOUS_BRANCH_INVENTORY_*` (all dated copies) and `NOUS_GITHUB_CLEANUP*`
- `NOUS_RESUME_READ_ORDER_*`, `NOUS_SESSION_LOG_*`, `NOUS_ARTIFACT_VERIFICATION_*`
- `NOUS_README_HISTORICAL_CHECKPOINTS_*` and the checkpoint stack at the top of the old roadmap
- `NOUS_DOCUMENTATION_COMPLETENESS_DIRECTIVE_*` (superseded by Section 3.4)

**Convert** design/research docs worth keeping into decision records or delete them; a research note that changed no decision is not a durable artifact.

**Rule:** if deleting a document would lose information someone needs, that information belonged in a test, a decision record or a release body.

---

## 9. One-time migration checklist

Ordered; each step is independently verifiable.

1. Land Phase 0 items 1–5 as five small PRs, each with green required checks (the first merges will need a temporary owner bypass — record them).
2. Create the release tag and publish the first release.
3. Move surviving documents into the four roles; archive the rest in one commit; add the `docs` filename check.
4. Add `LICENSE`, `SECURITY.md`, `CODEOWNERS`, PR template, issue templates.
5. Add Dependabot, CodeQL, dependency-review, SBOM scan.
6. Prune branches: zero commits ahead of `main`, no open PR, older than 14 days. Do it from the CLI; keep `archive/build178-*` and any branch with unmerged unique commits until ported or explicitly abandoned.
7. Close the PRs superseded by Phase 0 work, with a one-line reason (they are preserved by branch, not by prose).
8. Publish the generated status page and remove status updates from PR bodies.

---

## 10. Open risks

| Risk | Why it matters | Where handled |
|---|---|---|
| Accessibility + SMS + install permissions | Root-equivalent surface; store-incompatible | Phase 3 gate |
| Untrusted web/screen content driving tools | Injection, exfiltration | Phase 1 trajectory tests |
| Signing key in repo-scoped secret | Any workflow can read it | Phase 0 item 4 |
| Vault silent-empty on main today | Credential loss, overwrite of recoverable state | Phase 0 item 1 |
| God file blocking every security fix | Conflicts, no tests | Phase 2 |
| Distribution undecided | Roadmap and permissions contradict | Phase 3 |
| No licence | "Free" unenforceable, contributions unclear | Phase 0/section 6 |

---

## Appendix A — PR template

```
## What and why
(one paragraph, link the issue)

## Scope
- Files in scope:
- Explicitly out of scope:

## Security invariants touched
- Invariant:
- Test that proves it:

## Verification
- [ ] Full + Lite unit tests
- [ ] Lint
- [ ] R8 minify
- [ ] Lite APK within 29,360,128 bytes
- [ ] Process-death (if durable state touched)
- [ ] Device check (if UI or permissions touched) — device, Android version, result

## Rollback
(revert commit / feature flag / no data migration)
```

## Appendix B — Release checklist

- [ ] `versionCode` and `versionName` bumped in one commit
- [ ] Required checks green on the tagged commit
- [ ] Tag `vX.Y.Z` signed, pushed
- [ ] Release assets: Full APK, Lite APK, `SHA256SUMS`, SBOM, source archive
- [ ] Release body: user-visible changes, security changes, known issues, upgrade notes
- [ ] Decision records referenced from the release body, if any were added
- [ ] Device acceptance recorded (device, OS, result)

## Appendix C — Decision record template

```
# NNNN — Title
Status: proposed | accepted | superseded by NNNN
Date:
Context: (what forced a decision)
Decision: (what we will do)
Alternatives rejected: (and why)
Consequences: (what becomes harder, what becomes possible)
Enforced by: (test path, CI check, or setting)
```

## Appendix D — CI jobs the repo should have

1. `build` — tests, lint, R8, APKs, size budgets, SBOM (exists).
2. `process-death` — durable state recovery (exists, currently red; repair or drop its claims).
3. `supply-chain` — SBOM scan, dependency verification, secret-name allowlist.
4. `source-limits` — file size and banned patterns.
5. `docs-hygiene` — banned filename families, single-role documents, link check.
6. `release` — tag-triggered, produces signed artifacts with checksums and attestation.


## 2026-12-23 — Build395 delete failure-path repair

PR #280 now returns explicit delete success/failure, checks actual transcript-file removal, restores the index on a file-delete failure, and only clears the active UI after confirmed deletion. Fault-injection tests cover index-write and file-delete failures. Current head `a7b20b494289bd322a70f28fff9bafbf85e7c66f` has fresh Full/Lite, process-death, docs, continuity and release gates queued. Native Full engine lifecycle tests remain a required acceptance item.


## 2026-12-23 — Build395 branch completion checkpoint (PR #280)

Current candidate: `fix/build395-review-findings`; source/test checkpoint `ab9c0d44f049a04ed6b4f201b4f599296c8b9487`; continuity checkpoint `8a01728848fe0f589e6e8a472843b47552aa436a`. PR head after docs/state synchronization: `8a01728848fe0f589e6e8a472843b47552aa436a`.

Completed in this pass:
- FreeAI device authorization now fails closed on unknown OAuth errors, caps polling interval/deadline and response sizes, validates device-field lengths, and rejects alternate HTTPS ports.
- ConversationStore normalizes UUIDs at public boundaries, deduplicates case-variant legacy index records, resolves legacy uppercase transcript files safely, and prevents unindexed orphan files from being reopened or reused.
- Regression tests cover the new OAuth and legacy UUID cases.
- Build395 remediation ledger, active handoff, changelog and agent-state were updated.

Still open on this branch:
- Deterministic fake-based Full `LocalEngineHolder` lifecycle tests (active cancellation, close ordering, replacement wait, failure poisoning, and post-publication cancellation handoff).
- Fresh exact-head Full/Lite Android CI, process-death/no-replay, docs hygiene, continuity, release identity and SBOM/OSV. Earlier green runs predate these changes and are not evidence for this head.
- Independent review and PR #210 integration approval remain separate gates. No merge, release signing, Build380/381 change, or device acceptance is claimed.

Do not move to another branch until this PR's remaining lifecycle-test task and exact-head validation are completed or explicitly reported blocked with evidence.

# NOUS Universal Assistant Roadmap — December 11, 2026

## Current baseline
Main is Build305 / 1.10.292 / code305. PR #54 is merged. No Build306–330 feature PR is merged. Keep all candidate PRs draft/open; no merge, signing or distribution without explicit owner approval.

## Priority 1 — prove agent execution recovery
- Build305 supplies encrypted metadata-only action identity and journal persistence.
- Build306 dispatch enforcement passed as standalone PR #55 and is represented in cumulative clean-mainline #69.
- Build318 #69, Build319 #70 and Build320 #72 have passed code-bearing exact-head validation.
- Build321 #74 remains the critical proof gate. Current host push #65 failed before app test during APK installation (emulator StorageManagerService/PackageManagerInternal NPE); host PR #67 was cancelled; corrected host push #72, host PR #73 and current-head Android PR #2393 are in progress with install-session readiness probe; prior Android PR #2361 passed on preceding head. Host #61 is invalid because the first handler result file was absent and tee masked the child script failure.
- Require a real force-stop/restart, different PID, persisted DISPATCH_STARTED owner-review state, replay blocked before handler entry and durable side-effect count exactly one.
- Keep unknown outcomes owner-review-only; no automatic retry/resume. A remote service without server-side idempotency can still have ambiguous outcomes.

## Priority 2 — protect journal integrity
- Build328 #81 passed push #2332 and PR #2333.
- Empty existing bytes, ciphertext/decryption failure, malformed payload, unsupported schema and oversized data are classified as DataStore CorruptionException.
- Retain default rethrow behavior and preserve corrupted bytes. Never replace an action journal with an empty snapshot if that could erase unresolved dispatch evidence.

## Priority 3 — complete responsive and accessible GUI
- Build322 #75 and Build323 #76 passed code-bearing validation.
- Build324 #77 passed semantic accessibility tests.
- Build327 #80 passed responsive configuration tests across widths, compact-height windows and font scales.
- Build329 #82 passed corrected push #2355 / PR #2356; documentation-only refresh PR #2370 passed. On windows under 480dp, pending approvals or unresolved consequential outcomes move the existing Owner Control section directly under the Work Center heading; normal order remains when no attention is pending.
- Physical TalkBack, 48dp target, large font, landscape, keyboard-open, split-screen, resize and owner/guest acceptance remain open.

## Priority 4 — finish Penpot OAuth-first read-only acceptance
- Main already contains remote MCP OAuth/PKCE, encrypted token storage, owner gating, explicit tab verification/selection, five bounded read-only operations and raw model execute_code blocking.
- Build330 #83 aligns the copied plugin manifest URL with the readiness checker, removes incorrect GitHub Pages prerequisite language and clarifies OAuth-first native setup versus optional standalone plugin/manual-key fallback.
- PR #2359 passed on current head; push #2358 and PR #2359 passed on Build330; stacked-base refresh #2378 passed.
- Owner-device checks: OAuth consent/callback/browser return, explicit tab connect/selection, overview/layers/hierarchy/tokens/library reads, attempted-write rejection, Penpot revoke and NOUS local-token removal.
- No OAuth scope expansion, broad write permission, automatic tab selection or persistent credential logging.

## Priority 5 — provider intelligence and credential safety
- Build325 #78 passed #2278/#2279/#2291. Fastest uses soft `preferred_max_latency.p90=3.0`, emits no sort/order, preserves adaptive routing, Free Only allowlist, allowlisted fallback and hard zero-price caps.
- No live latency, cache-hit or provider-affinity improvement is claimed without live metadata.
- Build326 #79 passed #2264. Pollinations `sk_` credentials are redacted; provider-controlled error bodies and headers are sanitized and bounded; public `pk_` app IDs remain visible.
- Real Quest-only image generation remains owner-device acceptance. Never request or expose `sk_` and never spend paid balance.

## Priority 6 — backup/restore integrity
- Build331 PR #84 hardens the authenticated V4 manifest by requiring product=NOUS and backupType=FULL_SYSTEM_BACKUP, consistent with the authenticated envelope.
- V2/V3 import compatibility is unchanged. Tests construct valid AES-GCM fixtures with mismatched internal manifest metadata, ensuring the new checks are reached after successful decryption.
- Push #2375 and PR #2376 both passed; Build330 base refresh #2378 passed. Preserve user-owned backup content; never export device-bound Keystore keys or owner-lock state.
- Android Auto Backup excludes `noBackupFilesDir`; keep restore journals device-local and use the explicit passphrase-protected V4 user export for portability.

## Priority 7 — provenance and strict privacy
- Keep Build319 #70 external/derived provenance acknowledgement in the cumulative chain.
- Keep Build320 #72 strict privacy flags applied to actual OpenRouter requests.
- Do not claim account-level zero retention unless account Safety Retention settings are verified; request flags alone are not proof of account-wide ZDR.

## Current branch topology
- Agent/security: #69 → #70 → #72 → #74.
- GUI: #75/#76 siblings from #69; #77 → #80 → #82.
- Provider: #78/#79 siblings from #72.
- Journal integrity: #81 stacked on #74.
- Penpot: #83 based on main.
- Docs: #56 based on main, documentation-only.
- Older #55–68 are historical/intermediate; compare unique diffs before cleanup or integration.

## Medium-term priorities
- Backup/restore encrypted round-trip with exact destination verification and guest/secret exclusions.
- Local-first Android capability inventory and free provider fallbacks with bounded quota/cost.
- Provider/session continuity and cache-aware routing validated with live metadata.
- Penpot read-only inspection and safe owner-approved design handoff.
- GUI responsiveness, accessibility, text scaling and owner/guest isolation.
- Build artifact retention, diagnostics and durable handoff synchronization.

## Invariants
Free-first; no automatic paid spend; owner-controlled actions; exact-action approval; no model self-authorization; no autonomous external writes; no secret exposure; no release signing without approval; Full/Lite parity; no merge into main without explicit authorization.

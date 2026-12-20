## Build391 owner-reported failure repair — 2026-12-20

**Repair branch:** `fix/build391-model-download-safety` / PR #245. This is not merged to main and is not a release.

- Reused the existing `QuotaAwareRouter`, `ProviderRouteOptimizer`, `ProviderException.isFallbackEligible`, and streaming no-replay behavior. No new router or provider framework was introduced.
- After the pinned Qwen3 starter download passes byte-count and SHA-256 verification, Full initializes the existing `LocalEngineHolder` and runs one short local-only smoke prompt through `LocalDeviceProvider`. Only after a non-empty inference response does it persist the model path and enable the existing local-device fallback route.
- The smoke prompt is held only in memory, uses the local provider with an empty API-key argument, is not saved into the owner's conversation history, and is not sent to a cloud endpoint.
- If engine initialization or the smoke inference fails, the file remains installed but inactive; the UI reports that inference is not ready and does not claim the download is usable.
- Removed non-actionable Gemma/Qwen model IDs from the selectable local provider model picker. It now exposes Auto-Detect Installed Model; the model guide explicitly labels all other catalog entries as import-only guidance, not direct downloads.
- Corrected the Qwen3 starter catalog identity, exact filename, and 347 MB size to match the pinned artifact.
- Added a regression test that prevents unsupported local model IDs from reappearing as selectable choices.
- Source implementation checkpoint: `bbc0505588b9d3c164409f34159d8e261dd0a3ac`; test expectation correction: `2330a0c3118ad8b1d8f8d28ff20ee1e34fff7e29`.
- First corrected-head CI compiled both variants but Full unit tests found two stale assertions that still treated the removed `gemma-4-e2b-it` local preset as selectable/free. Updated both tests to require `auto-local` and reject the removed Gemma ID.
- The visible guide now removes the non-downloadable model rows entirely; it presents only Qwen3 0.6B INT4 and a generic Import path.
- **Validation status:** the prior Full test failure does not validate the updated expectations or the catalog UI removal. Fresh exact-head Full/Lite CI, process-death/no-replay, docs hygiene and continuity are pending. No APK is claimed. Physical Galaxy S23 inference still must be confirmed after CI.
- Build380 and all prior Build391 artifacts remain untouched. No merge or production signing changes.

## Build391 follow-up — repeatable test signing support

- CI now accepts a separate owner-controlled PKCS#12 development keystore through GitHub Actions secrets, writes it only to the ephemeral runner, and validates the configured alias before Gradle packaging.
- APK metadata now records the actual signer certificate details. If the owner-controlled key is not configured, the workflow explicitly labels the artifacts as ephemeral Android-debug-signed and not repeatable updates.
- This key is separate from Build380 and production signing. The debug application IDs remain side-by-side test IDs; no installed Build380 app is replaced.
- See docs/DEVELOPMENT_SIGNING_SETUP.md for the four secret names and safe setup procedure. Validation is pending on the new exact head.

## Build391 follow-up — reply-attempt isolation and chat-first composer

- Bound asynchronous stream, progress, tool-trace, result, cancellation, exception and finalizer updates to both the originating conversation and a unique request-attempt ID. A superseded attempt can no longer clear a newer reply's busy/job state or overwrite its message.
- Chat switching and interruption retain cancel-and-join-before-save ordering; attempt identity is cleared only by the matching request.
- Resumed paused replies retain earlier source, proposal and tool-execution provenance with an explicit continuation boundary and bounded truncation.
- Tightened local capability inventory matching so domain-specific questions such as woodworking tools remain on the normal chat route; Retry on a local inventory still refreshes the local registry without provider egress.
- Ported the focused composer improvement: voice is the empty-state primary action, Send appears for text or attachments, and voice/tools/attachments are in an accessible action menu. Added pure policy regression tests.
- Validation is pending on the new exact head. No APK or merge claim is made until all exact-head gates complete.

## Build391 follow-up — local inventory retry boundary

- Kept Retry on the deterministic NOUS capability inventory local. Regenerating that message now refreshes the live registry snapshot instead of routing the original inventory question through the configured AI provider.
- Added a policy regression test for the inventory message identity guard. This closes a previously identified provider-egress edge case in the GUI branch without importing the GUI branch wholesale.
- Validation is pending on the new exact head; no APK or merge claim is made for this change until fresh CI completes.

# Build391 — Build381 recovery with verified starter-model download

**Version:** 1.10.337  
**Version code:** 391  
**Base:** Build381 recovery candidate PR #238, source `33230aed408427a42796a25dbb22d4704dc19b78`

## Scope

- Preserve the Build381 keyless Q&A and first-run recovery implementation.
- Port the Qwen3 0.6B INT4 optional starter-model downloader from PR #237 without importing the GUI branch's unrelated changes.
- Add explicit Download Starter action to the local-model guide alongside import-existing-model and benefits actions.
- Require explicit owner action. Wi-Fi/unmetered is default; mobile data requires a separate explicit choice.
- Pin the model at 347,251,840 bytes and SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139`.
- Check free storage, clean partial/corrupt downloads, support cancellation, serialize transfers, and install into NOUS private model storage.
- Keep the existing v3 first-run prompt key and Build381 recovery behavior; do not import PR #230 GUI changes.

## Validation status

This changelog records a candidate, not a release. Exact-head Full/Lite compilation and tests, lint, APK assembly, process-death/no-replay, docs hygiene, continuity, artifact provenance, APK metadata/signature/hash verification and owner-device acceptance are required. The candidate must demonstrate ordinary Q&A plus first-run setup, Download Starter, Import Existing Model, and metered-data consent on the owner's Samsung device before replacing Build380.

## Source provenance

- Build381 base: `33230aed408427a42796a25dbb22d4704dc19b78`
- Downloader source reference: PR #237 head `bab7a5dbf4a4142ca48c5697fc5eddb03e769025`
- Port branch: `integration/build391-starter-download-20261219`


## Download safety hardening — 2026-12-19

**Work branch:** `fix/build391-model-download-safety`  
**Base:** PR #244 source `e7ec884ca8463d950c4010b65c27d4e0ef31abdd`  
**Implementation commits:** `994ac1e050230527d1adbaf0c0a0e1d429f5ffbe`, `948b2e1a587ecaf26a327b61f96a0b02d1be0fc6`.

- Removed pre-download deletion of an existing starter model. The old file is now staged only after the replacement has passed exact-length and SHA-256 checks; failed promotion attempts restore the previous file.
- Added network identity and capability checks before transfer and again before promotion. The transfer is rejected if the active network changes, loses internet validation, or becomes metered without explicit owner consent.
- Added unconditional partial-file cleanup in the `finally` path, in addition to cancellation/error cleanup.
- **Not yet validated:** exact-head Full/Lite compile/tests, lint, process-death, docs hygiene, continuity, runtime cancellation behavior and device testing. This branch is a repair candidate, not a release.
- **Still open:** the transfer uses `HttpURLConnection` and checks network identity at promotion time; this does not bind the socket to a specific Android `Network` or prove that no brief network transition occurred and returned. Provider activation must also remain separate from download completion and require a successful runtime initialization plus owner choice. These remain review gates.

- Follow-up UI correction: a successful download no longer changes the selected provider, enables local fallback, or persists `local_device` as the provider. It refreshes the model list and asks the owner to use the existing explicit **Use** action. This prevents download completion from being mistaken for successful runtime initialization.

- Network-binding correction: the HTTP connection is now opened through the exact Android `Network` whose capabilities and metered status were approved before transfer. This prevents the default network changing underneath an unbound `URL.openConnection()` transfer. The post-transfer network checks remain as defense in depth.

- Latest validation at `fe8f8252fa44628cb4f1d22917b1100030a84897`: Full/Lite Android build, unit tests, lint, APK assembly, emulator process-death/no-replay, docs hygiene and agent continuity all passed. APK artifacts were produced. The subsequent Android Network socket-binding commit and doc updates require a fresh exact-head run before this result can be attributed to the new head.


## Side-by-side Build391 test installation — 2026-12-20

- Debug Full/Lite APKs now use the isolated application-ID suffix `.test` and launcher label **NOUS Test**. Expected package IDs are `com.aetherai.app.test` and `com.aetherai.app.lite.test`; the release application IDs remain `com.aetherai.app` and `com.aetherai.app.lite`.
- The package-specific OAuth callback intent filter now uses `${applicationId}`, so each variant registers its own package callback scheme. The existing `aetherai://oauth/callback` route remains unchanged for compatibility.
- Added a debug-build regression test that asserts the isolated package identity.
- Purpose: permit owner-side testing of the Build391 debug APK alongside the protected Build380 app without uninstalling, replacing, or sharing its private app data.
- These are separate app installations with separate settings, credentials and model storage. Build391 testing therefore needs its own owner-approved setup or model download; it does not inherit Build380's stored provider credentials.
- This does **not** recover the Build380 signing key, make Build391 a production update, or authorize a release. Debug APKs remain DEBUG_TEST_ONLY.


## Runtime compatibility guard — 2026-12-20

- Removed the global `maxNumTokens = 2048` override from the Full LiteRT-LM engine configuration. Each imported model now uses its own metadata/default KV-cache limit.
- This is required for the optional Qwen3 0.6B INT4 no-think starter, whose published conversion recipe sets `kv_cache_max_len=1280` (https://huggingface.co/litert-community/Qwen3-0.6B-int4). Google's LiteRT-LM Kotlin EngineConfig documents that a null `maxNumTokens` uses the model or engine default (https://github.com/google-ai-edge/LiteRT-LM/blob/main/kotlin/java/com/google/ai/edge/litertlm/Config.kt).
- Added a CI source-contract regression test to prevent reintroducing the global 2048 override.
- Runtime initialization and multi-turn inference on a physical ARM64 device remain required; this source fix does not claim handset acceptance.


## Build391 model lifecycle and conversation recovery hardening — 2026-12-20

- Ported the proven PR #238 LiteRT-LM lifecycle serialization into Build391: one owner dispatcher, serialized stream collection, cancellation-aware conversation close, and `unloadAndWait` before replacing or deleting a model file.
- Preserved each model artifact's declared KV-cache metadata; no global `maxNumTokens` override was introduced. The generic starter model explicitly skips NPU backends even on Qualcomm hardware and falls back through GPU/CPU.
- Added a shared process-wide model access lease because Full currently owns one native Engine. Inference and model-file mutation cannot overlap; a separate file-operation gate serializes download, import and delete while allowing inference to continue during network transfer/staging.
- Model imports now copy into unique same-directory staging files, validate minimum size, then promote under the shared lease. Existing model files are retained until the replacement is ready; promotion uses a recoverable `.previous` backup.
- Added startup recovery for interrupted two-rename promotion and cleanup of stale `.previous`, `.download` and `.import` files. Routine Activity recreation does not unload a healthy cached Engine unless a missing target must be restored.
- Model deletion now validates canonical containment inside the app-private models directory, waits for the native Engine to close, deletes recovery backup before target, and treats temporary-file cleanup as best-effort.
- Starter-model download redirects now use a maximum-five-hop manual loop, exact HTTPS Hugging Face host/443 allowlist, user-info/fragment rejection, and the same approved Android Network for every hop.
- Chat switching and explicit interruption now cancel-and-join the active reply before snapshot/save. Persistence runs in a non-cancellable section; a failed save keeps the current conversation open.
- Added JVM tests for model access lease ordering/cancellation, file-operation serialization, staged promotion/backup recovery, path containment, NPU exclusion for the starter model, redirect policy, and reply-finally-before-save ordering. Added CI source-contract checks for the shared gates.
- This is a stacked implementation branch based on the green Build391 CI baseline. It still requires porting to PR #245 and exact-head Full/Lite, lint/R8, SBOM/OSV, process-death and docs/continuity validation before device testing or merge.

## First-run and persistent download UX — 2026-12-20

- The first-run local-AI setup prompt now offers a direct **Download Starter Model · 347 MB** action. It opens the existing explicit download confirmation, retaining Wi-Fi/unmetered default and a separate mobile-data choice.
- The first-run prompt now prioritizes download and import, with the device-requirements guide as a secondary action.
- Starter download job, progress, status and cancellation state are hoisted to the Activity composition scope. Closing the model guide no longer drops the active Job reference; a separate progress/cancel dialog remains visible while the download continues, and reopening the guide restores progress and cancel access.
- A verified download still does not select the local provider or enable fallback. The owner must explicitly choose **Use** to activate the model.
- Latest source head `2c04b2223437bbe372884f4e05a79118bf61d1ca` is undergoing fresh Full/Lite and process-death validation; no APK is claimed from these changes.

## Larger local-model download links — 2026-12-20

- Added direct browser download links in the Offline Model Sizes & Device Guide for two real `.litertlm` artifacts: Gemma 3 1B INT4 (~584 MB, Gemma terms/Hugging Face acceptance may apply) and Qwen2.5 1.5B Q8 (~1.6 GB, Apache-2.0, 4096-token KV cache).
- The Qwen2.5 1.5B artifact is the larger option intended for 8 GB+ phones. The device-aware recommendation now selects it at 8 GB rather than recommending the 2.48 GB Gemma 4 E2B package; Gemma 4 E2B is now marked 12 GB+ and is not presented as a downloadable model.
- Links open the upstream Hugging Face file in the browser. The owner returns to NOUS and uses Import; import preflight remains responsible for local storage and file checks. These links do not claim runtime compatibility or automatic activation. Galaxy S23 inference and memory/performance testing remain outstanding.
- Qwen2.5 source: https://huggingface.co/litert-community/Qwen2.5-1.5B-Instruct/resolve/main/Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm
- Gemma 3 source: https://huggingface.co/litert-community/Gemma3-1B-IT/resolve/main/gemma3-1b-it-int4.litertlm?download=true
- Added unit coverage for the download catalog and 8 GB RAM recommendation. Build380 remains protected; this change requires fresh exact-head Full/Lite, process-death, docs and continuity validation.

## Preserve compact default model — owner confirmation — 2026-12-20

- Owner confirmed the smaller model should remain the default while larger downloads are optional choices.
- `recommendedTierForDevice` now keeps Qwen3 0.6B INT4 as the default recommendation on devices with at least 5.5 GB total RAM. The 347 MB starter download and its automatic post-download initialization/smoke test remain unchanged.
- Qwen2.5 1.5B Q8 and Gemma 3 1B INT4 remain visible as optional browser downloads in the model guide. The larger Qwen entry is labelled as an optional larger choice, not a default upgrade.
- Corrected the Gemma entry label to INT4 to match the only linked artifact; no 8-bit file is advertised.
- Added/updated regression assertions that 8 GB and 12 GB devices still default to Qwen3 0.6B while the optional Qwen2.5 1.5B entry remains catalogued.
- This source update requires a fresh exact-head validation run. No change to Build380 or production default provider routing.

## Correct optional Gemma download size — 2026-12-20

- Verified the linked Hugging Face file is the `gemma3-1b-it-int4.litertlm` artifact, listed at 700 MB (not 584 MB; 584 MB is the separate `.task` artifact).
- Corrected the model guide label and approximate byte estimate to ~700 MB. The Qwen3 0.6B starter remains the default; larger downloads remain optional.
- Confirmed the app's Full dependency is LiteRT-LM 0.20.1, above the Qwen2.5 1.5B artifact's documented minimum 0.18.0. This is dependency compatibility evidence, not device inference acceptance.
- Source: https://huggingface.co/litert-community/Gemma3-1B-IT/tree/main


## Exact-head CI and APK artifact checkpoint — 2026-12-20

- Candidate PR #245 branch head: `8c8300fc358ba6ea3732e935adc4d3ba515249b1`; base main remains `40a2357c6f42c8086fbd89515502a6fa19c1250c`.
- Exact-head Android Full/Lite workflow run `50662236957` passed unit tests, Android lint, release R8 minification, Full/Lite debug APK assembly, APK size budgets and CycloneDX SBOM generation. Process-death/no-replay run `50662236939`, docs hygiene `50662236961`, and agent continuity `50662236947` also passed on the same head.
- APK artifact archive: [run 50662236957 / artifact 17380783982](https://github.com/rjmjr69/Nous/actions/runs/50662236957/artifacts/17380783982), 30,927,152 bytes; archive SHA-256 `798bc6741a4d29a3186eca3ace061ee938c96e7945ff7edc85982c151b77f609`.
- Full debug APK `NOUS-v1.10.337-full-debug.apk`: 31,586,346 bytes; SHA-256 `d9553d28fa85cdb9a3fb1418b90c8b59ee64d4aac2c892595d21c1d6a9b8e9ef`; package `com.aetherai.app.test`.
- Lite debug APK `NOUS-v1.10.337-lite-debug.apk`: 11,004,546 bytes; SHA-256 `165c5b1b9b1f7ba44b4bc2df74f6e69817e905801d2415fb647b17d1a0eb1044`; package `com.aetherai.app.lite.test`.
- Version metadata: versionCode 391, versionName 1.10.337. Both APKs passed their configured size budgets (Full 55 MiB; Lite 28 MiB). SBOM contained 316 packages; OSV scanner exited 0.
- Signing mode was `EPHEMERAL_ANDROID_DEBUG` because no owner-controlled test keystore was configured. The certificate digest is not recorded in this checkpoint; repeatable signing and comparison with Build380 remain unresolved. Do not assume update compatibility or install over Build380.
- Qwen3 0.6B INT4 (347 MB) remains the default starter; Qwen2.5 1.5B Q8 and Gemma 3 1B INT4 (~700 MB) remain optional. This checkpoint validates compilation/tests and artifact production, not real-device model inference.
- Remaining gates: independent source/security review; owner Galaxy S23 download, activation, local inference and multi-turn acceptance; inspect the APK signer certificate from the artifact; establish repeatable owner-controlled test signing. PR #245 remains Draft/unmerged. Build380 remains protected.


## Continuity-ledger validation correction — 2026-12-20

- Documentation synchronization commit `d833a07589633502a91a5e12b039b4261cf94ada` recorded the previous exact-head artifact correctly but set `active_integration_candidate.status` to a descriptive string outside the validator's allowed evidence-state enum.
- Docs hygiene passed on that head (`50664712271`). Agent continuity rejected the status label (`50664712299`). Android CI stopped at its source-verification gate before Gradle/tests/APK assembly (`50664712459`); do not describe this as an Android source/test failure. Process-death run `50664712342` was still running at last poll.
- Corrected the status to `INTEGRATION_CANDIDATE_CHECKS_RUNNING` and marked the fresh exact-head gates pending/running. The prior successful APK archive and hashes remain evidence for code head `8c8300fc...` only, not for the docs-only head.
- Fresh Full/Lite, process-death, docs hygiene and continuity checks are required after this correction. Build380 remains protected; no install-over or merge is authorized.


## Exact-head Build391 validation and artifact inspection — 2026-12-20

- Validated PR #245 source head `302e27e1f31669f29a208098f4f8ed4fa05a8757` on main base `40a2357c6f42c8086fbd89515502a6fa19c1250c`.
- Android CI run `50664890572`: Full 953 tests and Lite 953 tests, zero failures/errors/skips; lint, R8, APK assembly, size gates and CycloneDX SBOM passed.
- Process-death/no-replay run `50664890533`, docs hygiene `50664890615`, and agent continuity `50664890543`: all SUCCESS on the same exact source head.
- CycloneDX SBOM: 316 components. OSV scan output: `results: []`.
- APK artifact `17381982979`; diagnostics `17382241909`; supply-chain artifact `17382840087`.
- Full debug APK: 31,586,346 bytes; SHA-256 `e768bcdfa5b0756ac4ac7cf7c59257d9bfa670ff8ca72f4ce6a69f47bfa873cc`.
- Lite debug APK: 11,004,546 bytes; SHA-256 `1beb273b7f582d14551f7a9f679a2854fb13ba4dff89215bf5115b0674852faf`.
- Both are `DEBUG_TEST_ONLY`. V2 signer certificate SHA-256: `85b4fa8ae1a72ae4cece039415d9bd70ffe88e8b982a9e6d30a4272dc372d239`, different from Build380's recorded signer `9e394e5918c9445a42e797c55dd066ae3923b278b709fc255a17660e7c634f33`. No owner-controlled repeatable development keystore was configured.
- Gradle config sets debug package suffix `.test`, and Lite adds `.lite`; actual APK manifest package IDs were not independently decoded in this inspection. Do not install over Build380.
- Source now offers a direct first-run Download Starter action and enables the local fallback only after verified Qwen3 download plus a successful local smoke inference. This is not physical-device acceptance.
- PR #245 remains Draft/unmerged. Independent review and Galaxy S23 runtime acceptance remain open.

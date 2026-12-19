# Build381 — GUI redesign first implementation pass
**Date:** 2026-12-17  
**Base:** main at `6f70a8c2a7ccaeb24b012d4a715aa7434e0065fa`  
**Branch:** `feature/gui-redesign-20261217`  
**Status:** Implementation committed; exact-head Full/Lite CI, process-death, docs hygiene and continuity passed. Owner device/visual acceptance remains pending.

## Owner-reported delivery failure

The owner confirmed Build380 showed no meaningful GUI difference beyond the assistant identity mark. Build380's small welcome/header and animation changes did not satisfy the approved Adaptive Flow redesign. This build is a separate, clean GUI-only branch from current main; it does not merge the divergent Build380 PR.

## Visible source changes in this pass

- Reworked the Chat top bar into a flatter, lighter hierarchy: NOUS eyebrow, current conversation title, one compact options control, and a subtle gradient separator. Removed the large framed/gradient logo block and decorative glints from this header.
- Rebuilt the empty-state welcome composition with a larger focal identity treatment, clearer headline hierarchy, and a more useful one-line explanation. The composer remains the primary action; no suggestion-card grid was added.
- Consolidated attachment and tools entry into one contextual plus menu in the composer. Photo, document and tools actions remain available; the composer no longer dedicates separate persistent controls to both attachment and tools.
- Collapsed provider route/attempt telemetry behind a deliberate “Route details” disclosure. Fallback status remains visible; detailed route/provider/token/cost/attempt information is retained when expanded.
- Preserved existing callbacks for new chat, history, Explore, phone tools, full-screen, copy/export, settings, guest access and lock.
- Bumped app version to `1.10.327`, versionCode `381`.

## Validation still required

- Exact-head Full/Lite compile, 889 unit tests per flavor (zero failures/errors/skips), lint, R8, APK assembly, size gates and CycloneDX SBOM passed in run `50192955902`.
- Process-death/no-replay passed in run `50192955832`; docs hygiene passed in `50192955829`; continuity passed in `50192955833`.
- Verify composer menu paths, message route disclosure, long answers, TalkBack, font scale, dark/light and reduced-motion.
- Capture actual before/after app screenshots at identical viewport sizes; no screenshots are claimed by this source commit.
- Artifact commit, source tree, version 1.10.327 / versionCode 381, APK sizes and SHA-256 values verified from run 4435 (`50192955902`).
  - Full: 50,037,894 bytes; SHA-256 `c3bf383a8579fa7da3d279edeb682bea78c6b91b00ca0c9bc3d7cfcecde786ae`.
  - Lite: 29,001,872 bytes; SHA-256 `0689677a1d6cc7bdccfccac43611869a53c62cd6391d9a4678d2f10a92f29c2e`.
  - Artifact class is DEBUG_TEST_ONLY; not production-signed.
- Owner visual acceptance is separate from CI success. Do not merge or claim the redesign complete before acceptance.

## Parallel work packages

Master GUI delivery: https://github.com/rjmjr69/Nous/issues/225

- Conversation surface: https://github.com/rjmjr69/Nous/issues/226
- Composer/voice/input: https://github.com/rjmjr69/Nous/issues/227
- Navigation/adaptive flow: https://github.com/rjmjr69/Nous/issues/228
- Motion/accessibility/visual QA: https://github.com/rjmjr69/Nous/issues/229

This pass starts the composer and conversation-surface implementation. Navigation, state-aware motion, adaptive layouts and full accessibility QA remain separate work packages.

## 2026-12-17 follow-up: tool inventory and copyable provenance

- Added a local intent path for questions such as "What tools does NOUS possess?" It answers from the live AgentToolRegistry and NousCapabilityRegistry; it does not call DuckDuckGo, a web provider or a model.
- The inventory distinguishes registered agent handlers from declared Android access surfaces, and labels current owner/guest executability, risk, cost, required approval, permissions and connections. Declared permission surfaces are explicitly not represented as proof of implementation or access.
- Copy Conversation now includes the conversation plus retained provider/model, request ID, route order, actual attempt/fallback metadata, token/cost metadata, model-proposed tool names/call IDs, app-recorded tool outcomes and the source/context block actually supplied to the model.
- Source context, tool outcomes and tool proposal names are persisted through the existing conversation serialization path. Tool arguments are deliberately excluded from the proposal trace to avoid copying potentially sensitive user content.
- Added tests for local capability-intent classification and provenance serialization round-trip.
- Fixed the first Build381 compile failure: imported Compose AnimatedVisibility, which had been used without its animation import.
- Current source head and exact-head validation are recorded in the live PR/CI; no APK is claimed until the latest exact-head Full/Lite CI and process-death gates pass.

## 2026-12-17 screen-level continuation

- Replaced the generic non-chat header across workspace destinations with the same compact NOUS hierarchy used by Chat: workspace eyebrow, active destination title, one contextual options control and a restrained accent separator.
- Tools & Utilities now opens with a live runtime panel showing registered agent handlers, owner/guest execution state, per-action approval status, declared Android access surfaces and the number of local shortcuts.
- Tool categories are collapsible, with a compact row treatment and finite disclosure motion to reduce the long, crowded Tools screen while keeping every shortcut reachable.
- Chat and workspace options expose "Copy conversation + source trace" so the new provenance export is discoverable.
- Primary top-bar and composer controls were raised to 48dp targets, including clear, microphone, stop, send and options controls.
- The local tool inventory explicitly distinguishes inference providers from autonomous agents; it reports that A2A is not connected to the default runtime and FunctionGemma remains a separate Full-only POC.
- Agent-initiated web search and source-preview tool outcomes now preserve bounded public source titles/URLs in the copy trace. Private output is excluded by provenance sensitivity.
- Added a coordinator regression test proving that public search citations survive into the copied execution trace.


## 2026-12-17 provider-route failure correction

- The tool-loop coordinator no longer reports an ordinary-chat empty-route failure as a missing tool transcript.
- Empty route outcomes now distinguish ordinary provider unavailability, missing tool-capable routes, and an interrupted/pinned tool transcript.
- The ordinary-chat message directs the owner to check provider account/API-key connectivity, Free Only model eligibility, image capability, or import a supported local model. Paid providers are never enabled as an automatic workaround.
- Added a regression test proving an ordinary question with no eligible route does not invoke a provider or tool handler and returns an actionable provider-configuration error.
- Exact-head Android, process-death, continuity and docs workflows were triggered for the follow-up commits; their outcomes must be checked before merge.


## 2026-12-17 forensic repair follow-up

- Ordinary-chat empty-route failures now return a provider-eligibility explanation instead of the unrelated tool-transcript error. The message identifies account/API-key, Free Only model, image-capability and local-model setup checks; no paid route is silently enabled.
- Coordinator exposes an incremental tool-trace callback so settled tool outcomes are retained even if a later provider stream stops, throws or is cancelled. Failed/declined/invalid private-note outcomes and duplicate-note skips are recorded as status-only entries; note arguments and private result payloads remain excluded.
- Source trace truncation now marks shortened titles/excerpts, allows the producer's 1,800-character public excerpt bound, and omits over-limit URLs rather than copying a broken partial URL.
- Copy Conversation's source manifest now identifies runtime, device, document, web, skill-pack and resume context classes actually supplied to the model. Private device and document contents are represented by safe labels rather than raw values.
- Credential redaction now handles complete Authorization/Cookie header values, quoted JSON credential keys and escaped quoted values. Tests use actual line breaks to verify header boundaries.
- Existing Build381 code already provides an accessible “Attachments and tools” label, a bounded inventory-question matcher, and actual newline separators for tool trace entries; those review observations were verified as already corrected in the current branch.
- All of these changes remain branch-only until exact-head Full/Lite CI, process-death/no-replay, docs hygiene, continuity, review and owner device acceptance pass.


## 2026-12-18 exact-head CI and artifact verification

- Pull-request checks passed on source head `c104c18cb61da0aa19af3cbe14ef4fe93af072aa`. Android workflow built merge commit `b71e24a15476869b8ec46557fbc39160b36b1fad`, with the PR head as its second parent and current main as its first parent.
- Both Full and Lite suites ran 889 tests with zero failures, errors or skips. `OpenRouterChatToolLoopCoordinatorTest` passed 18/18 per flavor; `DiagnosticExportRedactorTest` passed 8/8 per flavor.
- Process-death/no-replay, docs hygiene and agent continuity passed on the same exact PR head.
- Retrieved the actual APK archive and diagnostics. Full APK: 50,037,894 bytes, SHA-256 `c3bf383a8579fa7da3d279edeb682bea78c6b91b00ca0c9bc3d7cfcecde786ae`. Lite APK: 29,001,872 bytes, SHA-256 `0689677a1d6cc7bdccfccac43611869a53c62cd6391d9a4678d2f10a92f29c2e`. Both are debug/test-only, not production signed.
- Verified the source archive contains the route-empty diagnostic, incremental tool-trace callback, safe context manifest, explicit truncation and URL omission logic, and redaction changes. This establishes the changes are in the built source tree, not only in notes.
- Still not complete: actual device install/live question-answering, owner GUI acceptance, screenshot/accessibility QA, main merge and exact resulting-main APK. The provider-route message is diagnostic behavior; it does not manufacture missing provider credentials or silently authorize paid providers.


## 2026-12-18 Free Only route recovery

- Added credential-aware free-tier model alternatives for providers already configured by the owner. If the saved selected model is paid or has unknown pricing while Free Only is active, NOUS can try a catalogued free model from that same credentialed provider instead of producing an empty route list.
- OpenRouter alternatives are limited to verified free models with known free provider tags. Other provider alternatives come only from explicit catalog presets marked free by the central billing policy.
- No credentials are fabricated, no provider is enabled without an existing key/linked account, and no paid route is enabled as a fallback.
- Route eligibility (credentials, image support and free/paid policy) is now applied before selection even when automatic fallback is disabled; in that mode only the first eligible route is retained.
- Added regression tests for free-model recovery from a paid/unknown selection and for the no-credential guard.
- This is a routing recovery improvement, not a substitute for a missing provider key. If no configured provider or imported local model exists, NOUS must still ask the owner to configure one.
- Exact-head Full/Lite CI must be rerun after these code changes; no new APK is claimed for this follow-up yet.

- When automatic fallback is disabled, the route candidate set is now restricted to the selected provider (while still allowing that provider's catalogued free model alternative under Free Only). A regression test proves that a configured secondary provider is not silently used.


## 2026-12-18 Free Only billing regression correction

- Exact-head Android CI run 4461 exposed one failing Full-flavor test: the test expected Groq's preset list to qualify as free even though the central billing policy intentionally classifies Groq as UNKNOWN until account-level free entitlement can be verified.
- Corrected the regression test to assert fail-closed behavior: an API key proves authentication, not free billing eligibility. NOUS must not route a possibly paid provider/model under Free Only based only on a static preset label.
- This is a test expectation correction, not a relaxation of billing policy. Exact-head Full/Lite CI is being rerun; no APK is claimed from the failed run.
- Separate functional repair remains open: Build381 still lacks Build380's Gemini Nano startup/recovery integration and must receive that provider path plus the first-use setup offer before it can be considered restored.

## 2026-12-18 — current-main Build381 recovery candidate

The earlier Build381 source history was selectively reconstructed on current main (`40a2357c6f42c8086fbd89515502a6fa19c1250c`) as a focused one-commit candidate rather than carrying forward the 270-commit Build387 branch history.

- Candidate identity remains `1.10.327` / versionCode `381`.
- Restores the Build381 GUI/provenance/routing code together with the Android-managed Gemini Nano provider, keyless-first startup selection and provider policy tests.
- Restores unsupported-capability fallback for both unary requests and streaming failures before the first response chunk. It remains gated by Automatic Fallback and uses only routes already eligible under Free Only, credentials and paid-provider consent rules.
- Adds a true Full first-launch setup offer. The versioned `keyless_local_setup_prompt_seen_v3` flag is committed only after the owner dismisses or chooses a setup action; provider failure alone cannot suppress the prompt.
- Reflows the offline model guide actions into one vertical full-width group to avoid narrow-screen button collisions.
- Current candidate commit: `7eca37c2f5a188b99e54fd1c15a7334d57dba0ba` on branch `build381/recovery-candidate-20261218`.
- This candidate has not yet passed exact-head Android Full/Lite, lint, R8, APK assembly/size, process-death, docs hygiene or continuity checks. Earlier Build381 checks do not validate this reconstruction.
- No APK is claimed from this candidate until those checks pass and both APKs' version, package identity, sizes, SHA-256 and provenance are verified. Owner Galaxy device acceptance remains separate.

The latest Build387 Qwen3 starter downloader is intentionally not included in this Build381 scope. The setup dialog retains import/guide actions; the next test should first establish Q&A and first-run recovery before expanding the download path.


## 2026-12-18 — startup selection and owner-session guard

- A genuinely unset/unknown provider preference now selects an already configured provider before falling back to keyless Gemini Nano. An explicit saved provider that lacks its own credential still fails closed to Gemini Nano; NOUS does not silently switch away from the owner's deliberate selection.
- Added regression coverage for unset preference + configured Gemini, explicit unconfigured provider isolation, and no-credential Nano default.
- First-run local setup offer is deferred until owner data access is active and guest mode is off.
- These are part of candidate code head `16062dd423e967d0f77db86947772937a092d2d7`; exact-head checks remain pending/running. No build or device result is inferred from the source change.


## 2026-12-18 — debug APK size-recovery experiment

- Applied the isolated PR #239 Gradle experiment directly to the Build381 recovery branch in commit `2b438a52a2dd5e356349f6fb2c55d770be114d9b`: enable R8 minification and resource shrinking for Full/Lite debug variants using the existing optimized ProGuard configuration.
- Debug variants remain debuggable by the Android build-type default. The experiment must verify mapping-file retention, reflective/runtime behavior, Full/Lite unit tests, lint, APK size gates, process-death/no-replay, docs hygiene and continuity on the exact updated PR #238 head.
- This is not yet a proven size fix. No APK or size reduction is claimed until exact-head Android CI measures the resulting APKs. Do not raise the size budget or remove provider functionality as a workaround.
- PR #239 remains an isolated experiment record; its Android workflow is not triggered because it targets the non-main PR #238 branch. The change was therefore placed on PR #238 to invoke the normal main-targeted validation path.


## Exact-head Build381 recovery validation — 2026-12-18

- PR #238 head: `7f7777daac9d3a2ec97877dfda1f9cfcfba7559b`; Android merge-ref source commit: `511c0ee458ac320b5cca0e6724e8be53a8fb6de6`.
- Android Full/Lite CI run `50402592669` (#4556), process-death/no-replay `50402592666` (#1751), docs hygiene `50402592748` (#1788), and continuity `50402592677` (#1792) all passed on the exact PR candidate.
- Full debug APK: 31,520,794 bytes; SHA-256 `4d55c7784e79f99ee21d2e767584dff05c87b2c4226ebc6499d860604229328e`.
- Lite debug APK: 10,938,998 bytes; SHA-256 `1ffb52512622a87b22b6da8ad9fa5dab7dd4461faa29dbe4c0c851c454e1599d`.
- APK artifact ID `17273739654`; artifact ZIP SHA-256 `f26dfef359eac5f42886473863a8117b3fde1c50d09f69563bf57a418e696d8f`. Diagnostics artifact `17274411891`; supply-chain evidence artifact `17273719845`; source archive artifact `17274856110`.
- Both variants report versionName `1.10.327`, versionCode `381`; Full package `com.aetherai.app`, Lite package `com.aetherai.app.lite`. Build evidence identifies these as DEBUG_TEST_ONLY artifacts, not production-signed release APKs. SBOM contains 316 components; OSV scan returned no findings.
- Independently extracted the APK v2 signing certificates. Build381 Full and Lite use fingerprint `798502d52b036d512d5cdaeffefb238c4870adcd5c4296c3417812cd6866ef0d` (Android Debug certificate).
- The protected Build380 Full/Lite APKs from run `50108339412`, artifact `17143677746`, use fingerprint `9e394e5918c9445a42e797c55dd066ae3923b278b709fc255a17660e7c634f33` (NOUS CI Validation certificate).
- **BLOCKER: Build381 is not signature-compatible with the installed Build380 package and cannot update it in place.** Do not describe it as an install-over-Build380 candidate, distribute it as a replacement, or ask the owner to uninstall Build380. The earlier CI workflow generated Build380's CI validation keystore ephemerally; no matching private keystore has been located in the repository or Dropbox search. The public certificate in an APK cannot be used to recreate its private key.
- Build381 source and CI are validated, but owner-device acceptance and safe upgrade path are not. Keep PR #238 Draft. Preserve Build380 unchanged. Resolve signing strategy with an owner-controlled keystore/recovery decision before any install/upgrade attempt.


## 2026-12-19 — Build381 starter-model downloader integration candidate

- Ported the optional Qwen3 0.6B INT4 starter model download into the Build381 recovery candidate without importing the GUI redesign branch or Kilo runtime feature.
- Preserves explicit owner action, Wi-Fi/unmetered default, separate mobile-data choice, 347,251,840-byte exact length, pinned SHA-256, internal app storage, free-space reserve, serialized transfers, cancellation and partial-file cleanup.
- Hardened redirect handling: automatic redirects are disabled; up to five redirects are manually followed only over HTTPS to the exact allowlisted Hugging Face/CDN hosts on the default HTTPS port. Added regression tests for accepted and rejected redirect hosts/protocols/ports.
- Hoisted download job/progress/status state to the screen scope so closing and reopening the model guide does not lose progress or strand the cancel action.
- Made the Download Starter action available in both Full and Lite. Lite can store the verified model but does not automatically select the unavailable local runtime; Full may select the local route after verified download.
- Existing Build381 first-run v3 prompt policy is retained; no duplicate onboarding preference migration was needed.
- This is an integration source candidate only. Exact-head Full/Lite tests, lint, R8/size, process-death, docs hygiene, continuity, artifact metadata/signature/SHA-256 and owner device acceptance remain pending. Build380 remains protected due the signing-certificate mismatch.


## 2026-12-19 — Hugging Face redirect allowlist refresh

- Updated the starter downloader's exact HTTPS redirect allowlist to match the current official Hugging Face Hub model-download documentation: huggingface.co, cas-server.xethub.hf.co, cas-server.xethub-eu.hf.co, transfer.xethub.hf.co, transfer.xethub-eu.hf.co, us.aws.cdn.hf.co, us.gcp.cdn.hf.co, cdn-lfs-us-1.hf.co and cdn-lfs-eu-1.hf.co.
- Removed the legacy cdn-lfs.huggingface.co and cas-bridge.xethub.hf.co entries from the active allowlist. Redirects remain HTTPS-only, port 443/default only, maximum five hops, exact-host matching; no broad wildcard is used.
- Added regression assertions for all current documented hosts and rejected protocols, ports, unknown hosts and legacy hosts. If Hugging Face adds a new host, the downloader fails closed until the reviewed allowlist and tests are updated.
- Source: https://huggingface.co/docs/hub/models-downloading (current official Hub download host list; checked 2026-12-19).
- Exact-head CI must be rerun after this change; no new APK or successful device download is claimed yet.

## 2026-12-19 — Qwen3 runtime lifecycle and catalog correction

- Independently checked the starter artifact against the official Hugging Face litert-community/Qwen3-0.6B-int4 model card. The selected no-think file is a .litertlm artifact intended for LiteRT-LM; the repository lists it at approximately 347 MB and documents Android/Kotlin use with CPU or GPU backends.
- Corrected the Qwen3 catalog entry to the exact pinned starter filename and byte count (347,251,840), replacing stale generic Qwen/Qwen2.5 sizing metadata (586 MiB) that could mislead model preflight and guide information.
- Updated Full's LocalEngineHolder to use one dedicated single-thread executor for engine initialization, conversation creation/streaming, cancellation and close. Added the LiteRT-LM cache directory, explicit native generation cancellation before conversation close, and serialized unload behind in-flight inference.
- Added a regression test that asserts the starter download filename, pinned byte count and model-catalog entry remain aligned.
- Official Android LiteRT-LM guidance requires background initialization and single-thread ownership of Engine/Conversation lifecycle. The Qwen3 model card documents the no-think file's CPU/GPU use. NPU-specific support is not claimed for this generic artifact.
- Official ML Kit direct Gemini Nano custom generation / AgentRunner support list currently names newer Samsung Galaxy S25/S26 devices, not Galaxy S23. NOUS continues to check AICore feature status at request time; device marketing or Android version alone is not treated as proof of availability.
- External Firecrawl specialist research was assigned but did not complete its first broad pass within its credit cap; a narrowed primary-source verification is still running. Its partial output is not treated as approval or completed review.
- Exact-head validation was triggered after the runtime/catalog changes: Android 50421148819, Docs 50421148748, Continuity 50421148726. These runs are pending/queued; no new APK or device acceptance is claimed.
- Sources: https://huggingface.co/litert-community/Qwen3-0.6B-int4 ; https://developer.android.com/agents/skills/device-ai/litert/litert-lm/skill ; https://developers.google.com/ml-kit/genai

## 2026-12-19 — completed external model audit and NPU guard

- Firecrawl's constrained primary-source specialist audit completed. It verified that Hugging Face publishes the exact no-think filename, .litertlm format, 347 MB listing and the exact SHA-256 pin used by NOUS: 2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139.
- The model card documents LiteRT-LM CPU and GPU (OpenCL) backends. It does not claim NPU support for this generic artifact. The Full runtime now skips NPU attempts for the pinned Qwen3 starter, including when the owner has selected NPU; it safely tries GPU then CPU instead. Other model/backend policies remain unchanged.
- Added regression coverage for the generic Qwen3 model's NPU exclusion on Qualcomm devices and when NPU is explicitly selected.
- External audit verified Android LiteRT-LM guidance: minSdk 24 for the documented 0.20.0 AAR, background initialization, one single-thread executor owning Engine/Conversation, cancellation before close, and exactly-once ordered close. NOUS pins 0.20.1 and has implemented the single-thread lifecycle guard.
- The official ML Kit direct Gemini Nano custom-generation and AgentRunner support list does not explicitly include Galaxy S23; current Samsung entries are newer S25/S26 generations. NOUS checks AICore FeatureStatus at runtime, and its separate local Qwen3 path does not depend on Gemini Nano.
- Latest application code head: fbf6fd78113f7a98dc58859570c8502814f72eb4. Exact-head CI must be rerun after this NPU compatibility change; no new APK is claimed.
- Sources: https://huggingface.co/litert-community/Qwen3-0.6B-int4 ; https://developer.android.com/agents/skills/device-ai/litert/litert-lm/skill ; https://developers.google.com/ml-kit/genai

## 2026-12-19 — SHA-256 provenance clarification

- The constrained Firecrawl follow-up distinguished the Hugging Face Xet hash from the Git LFS OID. The Xet hash is a different identifier; it must not be substituted for the file SHA-256.
- The Hugging Face file metadata's LFS OID exactly matches the Build381 SHA-256 pin. The official Git LFS specification defines the oid as the SHA-256 hash of the file contents; Hugging Face's storage documentation likewise defines the LFS SHA256 field as the hash of the actual large file. Therefore the published LFS OID is valid content-hash evidence for this artifact. The app still independently hashes the downloaded bytes at runtime before accepting the model.
- Sources: https://github.com/git-lfs/git-lfs/blob/main/docs/spec.md ; https://huggingface.co/docs/hub/storage-backends ; https://huggingface.co/litert-community/Qwen3-0.6B-int4/tree/main

## 2026-12-19 — GPU native-library manifest support

- Added optional uses-native-library declarations for libvndksupport.so and libOpenCL.so in the application manifest, following the official LiteRT-LM Android guidance for the generic Qwen3 CPU/GPU model. The libraries remain optional so devices without the GPU runtime can still install and use the CPU fallback.
- Latest application-code head including this manifest change: 043f39ee0684a56e70b42bce2fb1acb202523941.
- Exact-head Docs hygiene and Agent Continuity passed on this head; Android Full/Lite tests and process-death/no-replay were still running at the last check.
- Source: https://developer.android.com/agents/skills/device-ai/litert/litert-lm/skill

## 2026-12-19 — Qwen3 KV-cache metadata alignment

- Removed the hard-coded LiteRT-LM `maxNumTokens=2048` override from the Full runtime. The Qwen3 no-think artifact was exported with a 1,280-token KV cache; LiteRT-LM defines maxNumTokens as the total input+output KV-cache size and uses model metadata when the field is null.
- The runtime now honors each model artifact's own metadata instead of forcing a context size that may exceed its compiled cache. This also avoids imposing Qwen3's context cap on future imported models.
- Added a source-contract test for model-declared cache metadata and the optional GPU native-library declarations (`libvndksupport.so`, `libOpenCL.so`).
- Sources: https://github.com/google-ai-edge/LiteRT-LM/blob/main/kotlin/java/com/google/ai/edge/litertlm/Config.kt and https://huggingface.co/litert-community/Qwen3-0.6B-int4


## 2026-12-19 — LiteRT-LM lifecycle race hardening

- External Firecrawl source audit identified three lifecycle defects: unload between session acquisition and first stream collection; unload not actively cancelling a live generation; and initialization cancellation being treated as backend failure/orphaning an initialized engine.
- Updated `LocalEngineHolder` to validate that a session is still current immediately before conversation creation on the owner dispatcher; invalidate sessions before shutdown; actively call `cancelProcess()` during unload; defer engine close until after the active Conversation's `use` block has closed; and await prior engine close before initializing a replacement.
- Initialization now explicitly rethrows `CancellationException`, checks coroutine activity after blocking initialization, and closes only an engine whose initialization completed successfully but whose caller was cancelled. Failed-initialize engines remain unclosed per LiteRT-LM guidance.
- Added source-contract regression checks for unload/start protection, active-generation cancellation, conversation-before-engine close ordering, and initialization cancellation semantics.
- Implementation commits: `1a5bcd90a7f575f4081c1f87519a5c43aae48ccd`, `4ab45c65299e527731d29d76be5cb9571f332c71`, `7b323bde249151771563a0018daf812d7fb85fe8`.
- Independent re-audit of the fix and exact-head CI are pending. These are source changes, not proof of runtime/device validation.
- Guidance: https://developer.android.com/agents/skills/device-ai/litert/litert-lm/skill

- Follow-up independent review found a narrow cancellation window between the post-initialize activity check and returning the new session from `withContext`. The provider now tracks a newly published session and, if result handoff is cancelled, clears it and requests close in a `NonCancellable` block on the owner dispatcher. Added a regression source-contract assertion. Follow-up external audit and exact-head CI are pending.


## 2026-12-19 — LiteRT-LM concurrent handoff and CPU backend correction

- Fixed the final cancellation handoff race identified by independent Firecrawl audit: sessions track owner-dispatcher handoffs; cancellation cleanup closes a newly published session only if no concurrent caller has observed it.
- Prevented stale cancellation cleanup from overwriting the shutdown marker for a different session.
- Passed the configured CPU core count into `Backend.CPU(threadCount = cpuCores)` so runtime configuration matches the displayed backend label.
- Added source-contract assertions for handoff ownership and CPU thread configuration.
- Commits: `77a812e7ad71c9a383014f1e1b4fd801fe3b6087`, `efc885398221313eae490f89961c23a3b02a4deb`.
- Validation: the previous exact-head Android run failed on a stale assertion before Gradle. New exact-head CI is required; no APK or runtime success is claimed.


## 2026-12-19 — Single-flight LiteRT-LM conversation lifecycle

- Serialized the entire Full-flavor `streamReply` lifecycle with a per-session mutex. Concurrent collectors cannot overwrite the active Conversation or permit Engine close while another stream is using it.
- A queued collector rechecks session validity after acquiring the mutex; if unload occurred while it waited, it exits before native Conversation creation.
- Added source-contract regression assertions for the mutex.
- Commit: `805a80ad9d68c24f39f498f26861ac7a9fa8cce6`; acceptance-contract commit: `fcf5570cb5f9e379581abb72af1d28b5a36177ae`.
- Validation: independent static audit found the race; its final task stopped at the credit limit. Exact-head Android/Gradle and process-death validation remain pending.


## 2026-12-19 — Full/Lite local-engine lifecycle API parity

- The shared `LocalDeviceProvider` now awaits `LocalEngineHolder.unloadAndWait()` before deleting or replacing a model file. The Full flavor waits for native Conversation/Engine shutdown; the Lite flavor intentionally contains no native inference runtime and now exposes the same suspend API as a documented no-op.
- This fixes the Lite Kotlin compile failure caused by the flavor-specific holder missing the shared lifecycle method. It does not enable local inference in Lite.
- Source fix commit: 7680cc9e754d8b7c66a8becb54e5926c8281ad6e.
- Exact-head Full/Lite CI, process-death/no-replay, docs hygiene and continuity must be rerun; no APK or runtime behavior is claimed until those checks complete.

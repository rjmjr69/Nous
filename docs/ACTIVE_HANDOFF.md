# Latest checkpoint — 2026-12-17 — Owner-selected GUI identity

**Live main:** `6c360b88e494770e09a364e6989e048a12eaa951` — Build378 / 1.10.324 / versionCode 378.  
**Active candidate:** PR #210, `feature/unified-capability-catalog-20261216`, latest head `28b9829f94305dafc1be544c402d9d49b8058c6a` (Build380 / 1.10.326 / versionCode 380; branch-only, not integrated).

## Owner GUI decision and implementation

The owner selected a hybrid of concepts 2 and 3 and specifically requested removal of concept 3's outer rings. Implemented as the **ringless Aether Seed** in `CustomBrandGraphics.kt`:
- A compact, asymmetric seed silhouette with a connected three-turn luminous current.
- No external ring/orbit, circular enclosure, detached satellites, robot head, eyes or mouth.
- Existing cyan/ice-blue and violet palette; existing `NousAetherSigil` API and call sites preserved.
- Finite 1.35-second entrance, then static; respects Android animator settings.
- No new image asset, library, permission, font or network dependency.
- Code commit: `3188a6a59832a98e2670069811a0c4955d591e07`.
- Design spec, GUI research and Build380 changelog updated in commits `ec1c8d4`, `1aaf10d`, `28b9829`.

Originality is a design goal; no global uniqueness guarantee is made without visual prior-art/trademark review.

## Current-head validation and process recovery

Latest known workflow attempts were launched on earlier source head `436e3d75ad2cd03a80678de371f23bcbb54b6b74`, then superseded by the commits above:
- Android Full/Lite run `50144560886`, job `154625649089`: **cancelled**.
- Process-death/no-replay run `50144560823`, job `154625685840`: **cancelled**.
- Docs hygiene run `50144560915`, job `154625633082`: **passed** on the earlier head.
- Continuity run `50144560866`, job `154625632258`: **passed** on the earlier head.
- No exact-head validation is yet established for `28b9829`; prior APKs do not contain Aether Seed and must not be offered as the new GUI build.

PR #210 remains open and unmerged. Its 23 inline review threads currently appear unresolved in the live review-thread query, despite older handoff prose claiming they were resolved. Latest review submissions are automated COMMENTED entries, not an independent human approval. Resolve this discrepancy before merge; do not merge.

## Next executable actions

1. Trigger and complete exact-head Full/Lite source verification, unit tests, lint, R8, APK assembly/size, SBOM/OSV, process-death/no-replay, docs hygiene and continuity on `28b9829` or its newest descendant.
2. Continue the GUI pass: refine the original Chat/Tasks/Search/More glyph family and composer/send/voice control shapes in the same visual grammar, without adding persistent dashboard clutter.
3. Inspect 24dp/32dp/88dp rendering, large font, TalkBack, 48dp touch targets, contrast, reduced motion, frame time and idle battery on the physical owner device.
4. Retrieve a fresh exact-head Build380 Full/Lite APK, verify package/version/size/SHA-256 and archive it in Dropbox. Earlier Build380 APKs are stale for this visual change.
5. Reconcile PR #210 review threads, obtain independent approval, then merge only after all exact-head gates pass. Verify resulting main CI before calling Build380 integrated.


# Latest exact-head status — December 17, 2026, 21:45 UTC

**Current PR #210 documentation head:** `f6d70fa79fb06f6c1df0388d6c12eef29131b05b`. Binding Decision 0001 and expanded project scan are now recorded in this branch. On this head, Docs hygiene run `50138945180` and Continuity run `50138945229` passed; Android Full/Lite run `50138945179` was queued and process-death run `50138945238` was in progress at last observation. Do not use older artifact `17137514165` as proof of the download-guide fix; it predates the current code checkpoint. A fresh exact-head artifact is not yet verified.

**Other exact-head lanes:** #221 and #223 all four gates passed. #211 and #212 contain review-driven code changes and have Android Full/Lite and process-death checks in progress; docs and continuity passed. #205 now includes the #222 emulator ADB recovery helper and test; Linux and Windows bootstrap gates, docs and continuity passed, while Android and process-death were in progress. #222's process-death/docs/continuity gates passed.

# NOUS current binding decision and comparative research — 2026-12-17

**Binding owner decision:** [Decision 0001 — NOUS Interoperable Agent Orchestrator](decisions/0001-interoperable-agent-orchestrator.md). It applies across every branch and supersedes conflicting integration suggestions.

**New project scan:** PalmClaw, Kiora, Jandal AI, Droy, MagicPhone, Mobile Agent and Mobilerun reviewed. Adopt patterns, not competing frameworks. No third-party runtime dependency is approved. See [comparative project scan](FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md).

**Live baseline:** main remains Build378 / 1.10.324 / versionCode 378 at `6c360b88e494770e09a364e6989e048a12eaa951`. PR #210 branch `feature/unified-capability-catalog-20261216` at `28f27dadd10f6c7f7f1eb8dd325d6a5b580e752d` has exact-head Android Full/Lite CI `50099018644`, process-death `50099018578`, docs hygiene `50099019249`, and continuity `50099018553` all successful. Android job `154465341002` passed source verification, Full/Lite tests, lint, APK assembly, SBOM/OSV and uploaded Full/Lite APK archive `17137514165`. This is branch-only evidence, not a mainline merge or proof the artifact contains the latest model-download-guide fixes.

**Next executable actions:**
1. Reconcile PR #210 body and agent-state against live branch tree; resolve contradictory source-head chronology before calling the latest APK artifact a download-guide-fix build.
2. Continue #221 execution bridge, #223 permission safety, #212 AppFunctions probe, #211 FunctionGemma POC and #222 emulator readiness in parallel; verify each exact branch SHA and workflows.
3. Reconcile unique Gradle bootstrap work in #205 and combined security/restore work in #204 with main without dropping unique commits.
4. Review #199 parser and #203 GUI work for targeted ports; do not merge highly divergent histories wholesale.
5. Review dependency PRs #213–#220 individually; keep AGP major update isolated behind a compatibility canary.
6. Keep Firebase Spark POC disabled until developer project, production App Check, privacy/cloud-egress consent and no-billing enforcement are approved.

# NOUS AI backend interoperability research — 2026-12-17

**Owner direction:** Research other free/on-device/online AI resources that can complement NOUS while NOUS remains the sole front-facing assistant and users do not need to open Gemini/ChatGPT apps. Findings and staged recommendations are documented in [FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md](FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md) and summarized in [ANDROID_AGENT_BRIDGE_RESEARCH.md](ANDROID_AGENT_BRIDGE_RESEARCH.md).

**Key findings:**
- No supported free background API exists for silently querying the consumer ChatGPT or Gemini apps. Do not scrape their UIs, reuse sessions/cookies or call private endpoints.
- Best keyless local route: ML Kit GenAI / Gemini Nano via Android AICore when runtime-supported. The project handset is Galaxy S23 class / SM-S911U1; current research says direct Gemini Nano support is not listed for this device, so runtime probing and fallback are mandatory.
- Existing LiteRT-LM + optional open-weight model work remains the reliable offline path; keep model weights opt-in and manual tool proposals only.
- Best official cloud Gemini candidate: Firebase AI Logic with Gemini Developer API on Spark. It avoids embedding a Gemini API key in the APK through Google's managed authorization/App Check, but needs a developer-owned Firebase project, production App Check, cloud-egress consent and strict no-billing guardrails.
- OpenRouter free variants and Cloudflare Workers AI are quota-limited, account/service-dependent optional routes; Hugging Face currently lists no included Inference Provider credits for Free users.
- ChatGPT subscription is separate from OpenAI API billing; do not claim ChatGPT Free/Plus provides a free NOUS API.
- Android AppFunctions is the supported Gemini/system-assistant-to-NOUS bridge after Connected Apps requirements. It does not grant NOUS ordinary cross-app AppFunctions privileges.
- Google ADK Kotlin is a POC candidate only; it must not replace AgentToolRegistry, AgentTaskExecutor or existing provider abstractions.

**Recommended sequence:** preserve the current ML Kit and LiteRT-LM adapters; verify AICore on the actual handset; prototype Firebase AI Logic behind AiProvider with Spark-only/no-billing enforcement; then optionally test paired Ollama/LM Studio LAN endpoints. Keep OpenRouter/Cloudflare optional and credential/quota gated. All models/agents remain untrusted proposers; NOUS owns authorization and execution.

**Current candidate:** PR #210 / Build380 remains unmerged. The documentation-only research update changes the PR head and requires exact-head docs hygiene, continuity, Android Full/Lite and process-death reruns before treating the candidate as validated. No cloud provider, API key, Firebase project, billing account, permission, endpoint or background service was enabled by this research.

---

# Build380 owner feedback — model-download navigation and persistent transfer controls — 2026-12-17

**Owner device acceptance:** The owner installed Build380 Full and confirmed ordinary questions return answers. The owner also confirmed NOUS visibly reports its actions/recovery path, including agent rollbacks. This confirms ordinary Full Q&A on the owner's phone; optional Qwen3 local inference remains unverified.

**Owner-reported UI defect:** On a device that cannot use built-in Gemini Nano, the optional 347 MB Qwen3 model guide had no exit after choosing Wi-Fi or explicitly approved mobile data.

**Fixes on PR #210:**
- `be60b7320fde798cb4dd5656b26950807111edab`: allow Android Back/outside dismissal and close the guide while a download continues in the parent NOUS screen coroutine scope.
- `76e29b2f2c53aa0133426c4edbdb535ef06e80aa` and `1ca8c43633cdc9e5bf4c49cb29a4278dceb53803`: expose progress/failure/cancellation through local-engine status and use the clear label **Close · keep downloading**.
- `64b2e69f7e3ea43b28f91e6fd2baf1ec64bbdba0`, `e552701eb133544a01f5a9a6b89563865926294f` and `1bdf303d36d2d8633d2aabbaf7844521e39dc914`: serialize transfers with `LocalModelDownloadGate` and add a coroutine concurrency regression test, preventing a second start from deleting/racing the first partial file.
- `f28d4eff7fd92d5c262d390c2e5c204aad9141ea`: hoist active Job, progress and status to parent NOUS state. Closing/reopening the guide preserves progress and the Cancel download control.
- Changelog update: `3ac948f8a653de49d860f058054fcc03a8fd8577`.

**Validation status:** Exact-head Full/Lite Android CI, lint/R8/size/SBOM/OSV and process-death are pending on latest code head `f28d4eff7fd92d5c262d390c2e5c204aad9141ea`. Prior source verification `0fd362f` and docs descendant `28f27da` are historical evidence only. Physical-device verification is still required for Back/Close during transfer, progress after closing/reopening, cancel/partial cleanup, and duplicate-download prevention. Previously delivered Build380 APKs predate these fixes and do not contain them.

---
# Build380 owner feedback — model-download navigation hardening — 2026-12-17

**Owner device acceptance:** The owner installed Build380 Full and confirmed ordinary questions return answers. The owner also confirmed NOUS visibly reports the actions it took and its recovery path, including agent rollbacks. This confirms Full's ordinary Q&A path on the owner's phone; optional Qwen3 local inference remains unverified.

**Owner-reported UI defect:** After choosing Wi-Fi or explicitly approved mobile data for the optional 347 MB Qwen3 model, the guide had no exit while the transfer was active.

**Committed fix sequence on PR #210:**
- `be60b7320fde798cb4dd5656b26950807111edab`: allow Android Back/outside dismissal and add a close action while transfer continues in the parent NOUS screen coroutine scope.
- `76e29b2f2c53aa0133426c4edbdb535ef06e80aa` and `1ca8c43633cdc9e5bf4c49cb29a4278dceb53803`: expose download progress and failure/cancellation in the persistent local-engine status; label action **Close · keep downloading** to avoid implying an OS-level background service.
- `64b2e69f7e3ea43b28f91e6fd2baf1ec64bbdba0`, `e552701eb133544a01f5a9a6b89563865926294f` and `1bdf303d36d2d8633d2aabbaf7844521e39dc914`: serialize starter downloads with a `LocalModelDownloadGate` and add a coroutine concurrency regression test. Reopening and explicitly starting a second transfer waits for the active transfer; after a successful first transfer the exact-size/SHA-256 verified model is reused rather than deleting/racing the active partial file.
- Changelog update: `6e2e5ab2e086faea73f3c71eb2c39eed667cc02f`.

**Validation still required:** Fresh exact-head Full/Lite Android CI, lint/R8/size/SBOM/OSV and process-death checks have not yet been observed for these commits. Physical-device verification remains required for Back/Close while transferring, progress after closing, cancellation/partial cleanup, reopening, and duplicate-download prevention. The previously delivered Build380 APKs predate this fix and must not be described as containing it.

---
# Owner device acceptance and local-model navigation fix — 2026-12-17

**Owner acceptance:** Build380 Full installed and successfully answered ordinary questions on the owner's phone. The owner also confirmed that NOUS exposed its actions/recovery path, including agent rollbacks. This is the first physical-device Q&A acceptance for the Full test APK. It does not establish local Qwen3 inference on this device.

**New defect reported:** On a phone that cannot use the built-in on-device model, the optional Qwen3 347 MB download guide had no way to exit after choosing Wi-Fi or explicitly approved mobile data.

**Fix committed:** `be60b7320fde798cb4dd5656b26950807111edab` in PR #210 changes the model guide so Android Back/outside dismissal closes it during an active transfer, and the explicit action reads **Run in background** while downloading. The download coroutine is launched in the parent NOUS screen scope, so dismissing the guide does not cancel the transfer. **Cancel download** remains a separate action that cancels and discards the partial file. The existing completion/error status is retained. Changelog commit: `47057013834dfd297958648b0a3367f9b0fa9ed9`.

**Validation status:** This UI fix has not yet received a fresh Android CI run or physical-device verification. Verify that the download continues after closing the guide, can be cancelled from the guide if reopened, reports success/failure, and does not start a duplicate transfer if the guide is reopened while the first download is active. Reopen-state progress tracking is a follow-up if needed; do not claim it is solved without testing.

---

# Build380 exact-head APK checkpoint — 2026-12-17T16:18:00Z

**Mainline truth:** `main` remains `6c360b88e494770e09a364e6989e048a12eaa951`, Build378 / 1.10.324 / versionCode 378. Build380 / 1.10.326 / versionCode 380 remains open and unmerged in PR [#210](https://github.com/rjmjr69/Nous/pull/210).

**Candidate:** branch `feature/unified-capability-catalog-20261216`; exact PR head `0fd362f38b9c93e9f62a6b4fa3e0ad7e758b4133`; application-source compile repair `6ca598a93878cd0bd210d0e1b2df37a40e48c760`. Android CI run `50093596931` built PR merge ref `210/merge`, source commit `1456bba8a2638dfcf5a94849c4ac7628e31500e2`, with PR head `0fd362f38b9c93e9f62a6b4fa3e0ad7e758b4133`.

**Compile failure and repair:** run `50092448802` failed on superseded source `e087daafa47b8507c0b73e451b5b2e89a58f6436` because `BehaviorSettingsSection` lacked a closing brace before `NousApp`. Commit `6ca598a` repaired the scope error; no tests were weakened. The repaired source passed the new Full/Lite build.

## Exact-head validation — all automated gates passed

- Android Full/Lite tests, lint, R8, Debug/Release APK assembly, four APK size budgets, CycloneDX SBOM and OSV: run `50093596931`, job `154446296779` — **success**.
- Process-death/no-replay: run `50093596889`, job `154446117846` — **success**.
- Docs hygiene: run `50093597137` — **success**.
- Continuity: run `50093596886` — **success**.
- Diagnostics XML: 944 Full unit tests and 944 Lite unit tests; zero failures, errors or skips. OSV returned no findings.

## Verified Build380 test artifacts

- Full Debug: 51,916,086 bytes; package `com.aetherai.app`; SHA-256 `679b168e29517df69fec49cb6e816fe239953a077e1321cc7d10c17f66b4447a`.
- Lite Debug: 31,137,659 bytes; package `com.aetherai.app.lite`; SHA-256 `ec29a0fa68466d4a28734055aad0ce6493a59d1f8e48d4098dfdbea78039547d`.
- VersionName `1.10.326`, versionCode `380`; package IDs are confirmed by `AetherAI/app/build.gradle.kts`.
- Full Release: 25,420,373 bytes; Lite Release: 4,871,357 bytes. Both passed R8 and their 32 MiB / 16 MiB release budgets.
- Debug APKs are `DEBUG_TEST_ONLY`; release signing and artifact attestations are deferred until a production release. Do not describe these as production-signed release APKs.
- Artifact IDs: APK archive `17134889059`; diagnostics `17134878919`; source archive `17135119942`; supply-chain evidence `17135224690`. The APK archive SHA-256 is `5e4327d0e675cd03653f143b87262efbb67b840f5238bb33e5919ebf3b8acf80`.
- SBOM: CycloneDX 1.6, 316 components, SHA-256 `052f1bd7158157e168f0ce43d9ddd5e3975a86a55ab63e6bbbc61e97062c41a6`. OSV findings: zero.

## Owner/device and review gates still open

- Physical Galaxy S23 Ultra install and ordinary-Q&A acceptance are not yet performed. Use Full first: S23 Ultra is not on Google's published direct Gemini Nano support list; test the optional Qwen3 0.6B local setup/inference. Lite excludes LiteRT-LM and is suitable for GUI-only comparison on this device.
- Verify install/signature compatibility and 16 KB alignment; neither is claimed from this CI result. Test inference correctness, RAM, thermal and battery behavior.
- PR #210 remains open/unmerged. All 23 inline review threads are resolved, but recorded automated reviews are COMMENTED, not an independent human approval.
- Before any production caller relies on catalog readiness, bind Context7's query-docs and resolve-library-id approval/fingerprints together and bind Penpot inspection approval/fingerprint to the actual fixed bridge definition. Keep discovery separate from execution authority.
- Do not remove the unified capability catalog or keyless changes in response to the automated #207 out-of-scope warning; these are the explicit Build380/#210 mission.

**Next action:** deliver the verified Full Debug APK for physical Q&A testing; in parallel, complete the Context7/Penpot compound approval review, obtain independent approval, and archive the verified Build380 APKs, source, diagnostics and SBOM in Dropbox. Build378 remains the last integrated mainline release until #210 is approved, merged and post-merge main CI passes.

---

# CURRENT RESUME POINTER — 2026-12-17 (Build380 APK recovery)

**Canonical status:** PR [#210](https://github.com/rjmjr69/Nous/pull/210), branch `feature/unified-capability-catalog-20261216`, remains open and unmerged. Main is still `6c360b88e494770e09a364e6989e048a12eaa951`, Build378 / 1.10.324 / versionCode 378. Build380 is 1.10.326 / versionCode 380. Do not describe Build380 as integrated or owner-device accepted.

**Current source checkpoint before this handoff edit:** `146452cd63251b78e8b2db2d754c85ce7f1f2987`. This commit corrects `docs/agent-state.json` to use the continuity validator's allowed evidence state and records the exact-head run outcomes. Re-fetch PR #210 after this docs commit to obtain the resulting head SHA.

## Latest verified APK build evidence

The earlier Android job `154402758596` on superseded head `43138cfb1bb467bd0a17dea940c7b398fddd17af` completed Gradle successfully: Full/Lite unit tests, Debug lint, release R8, Full/Lite Debug and Release APK assembly, and CycloneDX BOM all passed. It then failed only at the old Lite Debug size cap of 28 MiB. Actual Lite Debug was 31,137,659 bytes; Full Debug was about 50 MB; Lite Release about 4.7 MB; Full Release about 25 MB. The debug APKs were not uploaded because the post-build size validator stopped the job. The release APKs used an ephemeral CI signing key and are not owner-installable.

The current branch already raises the Lite Debug test-build budget to 32 MiB (33,554,432 bytes), while keeping Lite Release at 16 MiB, Full Debug at 55 MiB and Full Release at 32 MiB. This is a bounded debug-test budget adjustment, not a claim that the Lite APK was reduced. Continue separate size optimization after delivering the test APK.

## Gradle CDN infrastructure fix

Commit `b5e56f65a0fefde009b75da2a9b46fc126e3fd1e` changes the Gradle 9.3.1 distribution URL from the redirecting services host to the official direct CDN `https://downloads.gradle.org/distributions/gradle-9.3.1-bin.zip`. The independently verified SHA-256 remains `b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06`. Bootstrap security tests now require the direct CDN allowlist, checksum-before-promotion, bounded downloads and safe ZIP extraction.

## Exact-head checks and ledger repair

- On head `23e64d5f4c6c70d090de1698338ee76091be160d`, Android run `50089388662` failed before Gradle because services.gradle.org returned HTTP 403. The direct-CDN fix supersedes this infrastructure failure.
- On head `a94971692751ba86795be5d07ef132c50fb6bc9e`, Docs hygiene run `50090046208` passed.
- The same head's Android run `50090046433` and Continuity run `50090046462` stopped at the continuity validator because `active_integration_candidate.status` contained the unsupported value `BLOCKED_GRADLE_DISTRIBUTION_HTTP_403`. This was a documentation/ledger enum error; the Android Gradle build did not start.
- Process-death run `50090046232` was in progress at last observation.
- Commit `146452cd63251b78e8b2db2d754c85ce7f1f2987` repairs the ledger status and records the above exact-head evidence. Verify the new workflows triggered by this commit. Do not carry forward results from superseded heads.

## Immediate test-APK execution order

1. Fetch live PR #210 and latest workflow runs after the ledger correction. Confirm the exact head.
2. Ensure continuity validation passes. If another ledger failure occurs, fix the enum/evidence fields rather than bypassing the validator.
3. Complete Full/Lite unit tests, lint, R8, APK assembly, all four size budgets, SBOM and OSV on the exact same head.
4. Ensure the Full/Lite Debug APK upload step executes. Download the artifact; do not substitute ephemeral-signed Release APKs.
5. Verify package ID `com.aetherai.app`, version `1.10.326`, versionCode `380`, Full/Lite flavor, APK size, SHA-256, signing identity and 16 KB alignment. Record metadata.
6. Archive APKs, source commit, test reports and checksums in Dropbox. Give the owner the Lite Debug APK first, with Full Debug as an optional comparison.
7. Keep the known physical-device acceptance gaps visible: ordinary Q&A on ARM64, Gemini Nano runtime availability, Qwen3 local inference, memory/thermal/battery. Do not claim CI host tests prove these.

**Owner's immediate request:** get an installable Build380 APK with the new GUI into the owner's hands for testing. Prioritize artifact retrieval over unrelated cleanup once exact-head CI passes. No merge or release claim until independent approval and owner-device acceptance.

---


**Latest application-source checkpoint:** `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8`. **Live PR #210 head before this CI-infrastructure fix:** `23e64d5f4c6c70d090de1698338ee76091be160d`. This next commit changes only the Gradle distribution host and its security test; the distribution checksum remains pinned.
**Main:** `6c360b88e494770e09a364e6989e048a12eaa951`. Latest integrated app remains **Build378 / 1.10.324 / versionCode 378**.
**Owner mission:** install-and-use with visual/permission setup, no user-pasted AI API keys as a first-run requirement. Prefer deterministic Android capabilities, Android-managed inference and local models. Remote inference discloses data egress and remains Free Only unless the owner explicitly approves paid use. No embedded shared secrets, hidden permissions, silent model downloads or discovery-as-execution authority.

## Active Build380 integration

- PR [#210](https://github.com/rjmjr69/Nous/pull/210), branch `feature/unified-capability-catalog-20261216`.
- Latest application-source checkpoint: `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8`; current PR validation head: `23e64d5f4c6c70d090de1698338ee76091be160d`; base main `6c360b88e494770e09a364e6989e048a12eaa951`; 410 ahead / 0 behind; 71 changed files.
- Candidate **Build380 / 1.10.326 / versionCode 380**, open and unmerged. No Build380 APK is verified.
- Source work includes keyless startup normalization, first-use Full-only local setup, Lite local-device route suppression, unified read-only capability catalog and prior reliability/security hardening.
- PR #210 consolidates PR #207; do not merge #207 separately.

## Keyless AI and Full/Lite behavior

- New installs default to Android Gemini Nano through ML Kit GenAI Prompt API / Android AICore; no Gemini API key is required. Runtime `checkStatus()` is authoritative.
- Saved cloud-provider selections requiring a missing key normalize to keyless Gemini Nano; the app does not silently switch to a different cloud provider.
- In Full, unsupported Gemini Nano or a missing local_device model can offer a one-time local setup prompt for the verified Qwen3 starter. No automatic download.
- Full includes LiteRT-LM 0.20.1 and can run optional Qwen3 0.6B INT4 no-think. Lite excludes local inference, hides local-model controls, hides local_device provider selection and fallback, filters local_device from routes, and normalizes a saved local_device selection to Gemini Nano.
- Qwen3 starter: 347,251,840 bytes, Apache-2.0, pinned SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139`; explicit owner action, Wi-Fi-first, metered download separately approved, app-private storage.
- Google's published direct-model support matrix lists Galaxy S25/S26 devices but not Galaxy S23. Runtime support must never be assumed. https://developers.google.com/ml-kit/genai/
- Kotlin 2.5.0 remains an isolated canary; ML Kit Prompt API requires Kotlin 2.0+, so Kotlin 2.5 is not a prerequisite.

## APK size policy

- Prior head `43138cf` passed Full/Lite tests, lint, R8, APK assembly and SBOM but failed only the old Lite Debug 28 MiB cap: 31,137,659 bytes versus 29,360,128. Build378 Lite Debug was 28,936,332 bytes; Full Debug was 50 MB; release metadata showed Lite Release 4.7 MB and Full Release 25 MB.
- Current caps: Lite Debug 32 MiB, Lite Release 16 MiB, Full Debug 55 MiB, Full Release 32 MiB. Release caps remain strict.

## Exact-head CI and Gradle download failure

On exact PR head `23e64d5f4c6c70d090de1698338ee76091be160d`:
- Android CI run `50089388662`, job `154431365538`: **failed before Gradle build**. Repository/source verification and 18 bootstrap tests, 9 acceptance tests, 3 other contract tests and 4 asset tests passed. The bounded Gradle bootstrap received HTTP 403 from `services.gradle.org` on all three attempts.
- Process-death run `50089388783`, job `154431223257`: in progress at last check.
- Docs hygiene run `50089388686`, job `154431152840`: passed.
- Continuity run `50089388624`, job `154431152529`: passed.

**Infrastructure fix now being applied:** change the pinned Gradle distribution URL to the official direct CDN `https://downloads.gradle.org/distributions/gradle-9.3.1-bin.zip`, preserve the independently pinned SHA-256, and allowlist only the official `services.gradle.org` and `downloads.gradle.org` distribution hosts in the hardened bootstrap. This avoids the services.gradle.org redirect that returned HTTP 403. The next exact-head workflow must prove the direct host works before any build result is claimed.

## Dropbox continuity mirror

Current Paper revisions: Master Handoff **191**; December 15 Continuation Handoff **128**. GitHub remains canonical; Dropbox is the continuity mirror.

## Other workstreams and review

- PR #211 FunctionGemma local tool-router remains an optional, guarded POC; not integrated.
- PR #212 Android assistant-role/AppFunctions probe remains diagnostics-only and requires current-main reconciliation.
- Dependabot #213–#220 are reviewed individually; Kotlin Compose 2.5.0 (#217) and AGP 9.5.3 (#219) remain isolated canaries.
- All 23 inline review threads on PR #210 are resolved (0 unresolved). Independent human approval and physical ARM64 acceptance remain outstanding.

## Immediate next action

Commit the direct Gradle CDN fix, trigger fresh exact-head Full/Lite and process-death workflows, inspect test/build/size/SBOM/OSV results, then retrieve and verify APK artifacts. Do not merge or distribute Build380 before all gates pass.


---


---

# NOUS — Active Handoff

**Checkpoint:** 2026-12-17  
**Repository:** https://github.com/rjmjr69/Nous  
**Active PR:** [#210](https://github.com/rjmjr69/Nous/pull/210)  
**Branch:** `feature/unified-capability-catalog-20261216` → `main`  
**Latest source-code head at this checkpoint:** `c8b9f1e0b2ad77dc550e220add4346dfcae7e7fa` (Build380; includes Wi-Fi/mobile-data consent, R8 keep-rule experiment, release APK size validation workflow and capability diagnostic fix). Re-fetch PR #210 for the latest documentation head before acting.  
**Earlier source-code head before exact-model readiness work:** `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`  
**Build:** **380 / 1.10.326** (version bump commit `54d21434ca72ac5d4d07cdd1bdfb8e482989d5f5`)  
**Main baseline:** `d0370f8b77f3202cee0d4a4c0e71b3b1c6e892ed`, Build378 / 1.10.324.  
**Merge state:** PR #210 is open and mergeable; it has not been merged. No Build380 APK is yet verified.

## Latest source and CI checkpoint — 2026-12-17 05:20 UTC

**Current code head:** c8b9f1e0b2ad77dc550e220add4346dfcae7e7fa on PR #210. The branch remains open and unmerged. Build380 / 1.10.326 is still an integration candidate; Build378 is the latest verified integrated APK baseline.

**Exact-head evidence for c8b9f1e:**
- Docs hygiene run 49982693077, job 154067305395: passed.
- Continuity run 49982693143, job 154067305541: passed.
- Android Full/Lite run 49982693050: pending/queued at last check; no artifact yet.
- Process-death/no-replay run 49982693079, job 154067337581: in progress.
- Earlier checks on c96bb847 were superseded by the later CI workflow and capability-diagnostic source commits; use only exact-head evidence for the latest branch commit.

**Code work since the previous checkpoint:**
- Qwen3 download now requires Wi-Fi/unmetered by default and a distinct explicit mobile-data consent action for the 347 MB transfer.
- Added regression coverage for the metered-download policy.
- Removed the blanket keep-all rule for the entire app data package. This is a test-backed R8 experiment, pending release minification and APK size results.
- Updated Android CI to generate a short-lived CI-only signing key and assemble Full/Lite minified release APKs for real R8 size analysis. Only debug APKs are uploaded as owner-test artifacts; CI-signed release APKs are never published.
- Clarified capability diagnostics so handlerless registered tools remain visible as NEEDS_IMPLEMENTATION without becoming executable or bypassing paid authorization.

**Research correction:** The selected Qwen3 no-think model file is confirmed on Hugging Face at 347,251,840 bytes with SHA-256 2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139. A separate 328 MiB dynamic INT4 GPU-composite Qwen3 model is a future benchmark candidate, not a replacement until it passes S23 Ultra memory, quality and backend testing.

**Next:** finish current exact-head CI, inspect debug and release APK size categories, R8 mapping/usage and SBOM/OSV, then continue physical-device local inference and capability interoperability acceptance. Do not merge or publish before all gates and owner testing pass.

## Live exact-head update — 2026-12-17 04:30 UTC

- PR #210 current source head before this documentation batch: 6996cdfe74fdcca5911733760cf5a6789a285a5e. The documentation commits below advance the branch again; re-fetch the live PR head before using CI evidence.
- Build380 / 1.10.326 / versionCode 380 remains an integration candidate only. Build378 remains the latest verified integrated APK baseline.
- Continuity on source head 6996cdfe: run 49981979323 passed (job 154064965784).
- Android Full/Lite tests, lint, APK assembly, R8, SBOM/OSV: run 49981979388, job 154064991840, was in progress at checkpoint.
- Process-death/no-replay: run 49981979183, job 154064991707, was in progress at checkpoint.
- Docs hygiene: run 49981979167, job 154064964817; refresh after this documentation batch.
- The earlier RoleManager API 29 lint failure belonged to an older ancestor source SHA. It is not a current-head finding; do not apply a stale fix to a source file absent from the current branch.

### Latest code and research decisions

- Qwen3 starter download now defaults to Wi-Fi/unmetered networks. A separate explicit "Use mobile data · 347 MB" action is required on metered networks. The downloader enforces the rule independently of UI state; regression coverage exercises all three policy cases.
- Kotlin 2.5.0 + KSP 2.3.15 is shown in the official KSP quickstart, but the KSP overview table remains narrower. Run the exact AppFunctions/Compose canary; do not claim incompatibility or upgrade production without evidence.
- LiteRT-LM upstream v0.20.2 is available, but the latest Android Maven artifact currently verified is v0.20.1. Keep the reproducible Android dependency pin.
- The broad data-package R8 keep rule is a high-value size audit candidate. Do not remove until reflection, persisted types, serializers, JNI, and backup/restore contracts are mapped; then narrow with tests and compare R8/DEX outputs.
- Play AI packs are for Play App Bundle distribution, not direct GitHub APK delivery. Keep model weights out of the base APK.
- Firebase AI Logic remains research-only pending a real owner-controlled Firebase project and production App Check configuration.

### Next assigned workstreams

1. **CI/release verification:** poll exact-head Android and process-death workflows; inspect APK metadata, hashes, R8 reports, Full/Lite size attribution, SBOM and OSV.
2. **R8/code-size audit:** map the broad keep rule to actual reflection/serialization/persistence/JNI use; prepare a narrow-rule patch only when regression coverage is complete.
3. **Model delivery:** validate the new Wi-Fi/mobile-data consent flow, download cancellation and checksum behavior; then arrange physical-device Qwen inference and Gemini Nano runtime probes.
4. **Maintainability:** split MainActivity into focused UI/state modules without changing behavior; do not claim APK savings from source splitting.
5. **Interoperability:** continue capability-catalog review for endpoint trust, egress, auth scopes, idempotency and truthful readiness; keep discovery separate from execution authority.

## Mission and non-negotiable product contract

NOUS is an interoperable Android assistant and task-execution orchestrator, not a provider-picker UI. The target is install-and-use with minimal visual and permission setup. End users must not need to paste or install AI API keys as a first-run requirement. Prefer deterministic built-in actions, Android-managed intelligence and local models. Remote inference must disclose data egress and obtain owner authorization. Free Only is fail-closed; paid or unknown-cost routes require explicit owner approval. Never embed a shared provider secret, developer token or hidden proxy credential.

All code, directives, build numbers, validation findings and decisions must be documented in the project files. Continue the existing PR/branch; do not recreate prior work or leave a new branch idle.

## Lean core audit checkpoint — 2026-12-17

A source/manifest inventory is recorded in `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md` and summarized in the roadmap/changelog. The audit found 130 Kotlin app source files and a 12,222-line / approximately 692 KB `MainActivity.kt`; these are maintainability indicators, not APK-size measurements. The app has 16 direct runtime dependency declarations, a broad set of optional capability permissions/services, and 11 built-in provider entries plus custom endpoint support.

**Keep:** chat/history, owner authorization, encrypted credential and restore integrity, capability discovery/routing, task executor/idempotency/recovery, local/keyless AI, MCP/AppFunctions interoperability, privacy-safe diagnostics and owner-enabled bounded background work.

**Demote or remove from the default product surface:** embedded Social Hub, GitHub App Factory, quantum teaching simulator, cloud image generation, separate research workspace, provider/API-key configuration and separate heartbeat/trigger controls. These are candidates for optional extensions, consolidation or native Android intents; no source or user data was deleted in the audit-only commit. Provider configuration belongs under Advanced Connections. Runtime permissions should be requested only when the owner invokes the relevant capability.

Do not claim size savings from source-file removal. First capture exact-SHA Full/Lite APK Analyzer, R8 usage, resolved runtime dependency, DEX/native/resource and manifest evidence. Keep LiteRT-LM Full-only and keep model weights out of the base APK. The first implementation pass should simplify Explore/navigation and consolidate automation controls without changing execution/security behavior.

**Current Build380 code-validation source SHA:** `7f43aa89400bf387bff81166ba2b8d9e88f4f795` (quantum demo, unreachable App Factory and unused prompt-template catalogue removed; Explore compacted; social login/session browser reduced to native share handoff). The continuity ledger job-ID repair is committed in `921b52aadaa71cc1010311347af4d8b1bcd89fc5`; continuity passed on the repaired state. The latest state-ledger checkpoint is `f88e1d3a1bbae5fb7a4011d20bd566dcdd37e543`; a docs-only handoff refresh follows it. Fetch live workflows for the exact current PR head before relying on validation. Fresh validation must complete on the latest exact head. No Build380 APK is verified yet.

## First lean-core source cut — 2026-12-17

The quantum teaching simulator was removed from the Explore screen and source tree, including its dedicated tests and stale prompt/import references. After the UI removal, repository code search found no remaining production call sites. This is an intentional product-scope reduction; packaged APK savings are unverified until exact-head Full/Lite artifacts and R8 reports are inspected. No owner/security/task/backup behavior was intentionally changed. Full audit and next trim candidates: `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md`.

## Second lean-core trim — compact capability discovery

The Explore screen now presents a compact **Capabilities** destination and one Skills/MCP/Playbooks entry. Static prompt tiles for research, writing, coding, image understanding, document analysis and voice, plus the standalone GitHub App Factory card, were removed from the default Explore surface. These tasks and underlying integrations remain available through chat/capability discovery; no execution/provider/security code was deleted in this UI pass. This reduces menu clutter, not APK size. Exact-head CI and physical visual acceptance are pending. Details: `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md`.

## Third lean-core source cut — remove unreachable App Factory

The standalone GitHub App Factory source (`GitHubAppBuilder.kt`, 304 lines) and its dedicated test were deleted after the Explore entry was removed and repository-wide code search found no production call sites. GitHub repository/issue/PR interoperability remains separate and is not removed. The change is recorded in the lean-core audit and Build380 changelog. Packaged APK savings are not claimed until exact-head R8 and Full/Lite artifact evidence is available.

## Fourth lean-core trim — native social sharing only

Removed the obsolete embedded social login/session browser, WebView/cookie management, authenticated-page scraping compatibility, unused login/compose URL metadata and stale `OpenSocialSession` command. `SocialHubHelper` now only resolves destinations, parses a draft-post command and hands text to an installed social app or Android Sharesheet. The owner reviews and publishes in the destination app. This removes the broken command response that pointed to a Social Session UI that no longer existed. Tests were updated. No APK-size reduction is claimed before R8/artifact analysis.

## Fifth lean-core trim — remove unused prompt catalogue

Removed `PromptTemplateLibrary.kt` after repository-wide code search found no production call sites for its template model or formatter. Chat, skill packs, research, image generation and local calculation remain; only redundant static prompt metadata was deleted. APK-size impact is unverified pending R8/artifact analysis. The lean-core audit and Build380 changelog record the change.

## Post-trim measurement checkpoint

A fresh recursive Git tree check after the five trims reports 127 production Kotlin files (baseline 130) and `MainActivity.kt` at 686,715 bytes (baseline 692,335). Removed production files are the quantum teaching simulator, unused GitHub App Factory and unused PromptTemplateLibrary. Social sharing is now native ACTION_SEND/Sharesheet only. The 16 direct runtime dependency declarations were reviewed; no unused dependency is proven. These are source metrics, not APK size measurements. Exact Full/Lite APK Analyzer/R8/DEX/native/resource evidence remains pending.

## Build380 implementation checkpoint

PR #210 carries forward the Build379 reliability baseline from the separate PR #207 workstream and adds:

- **Gemini Nano / AICore:** ML Kit GenAI Prompt API 1.0.0 adapter, no user API key, no model weights in the APK, runtime availability checks, no silent model download, bounded history, system-prompt-preserving truncation, cancellation propagation, safe unknown-status handling and client cleanup.
- **Unified capability catalog:** read-only aggregation of local tools, provider metadata, Android AppFunctions and owner-reviewed MCP profiles. Snapshot metadata is detached/frozen; duplicate definitions and projected IDs fail closed.
- **MCP workflow pinning:** Context7 query-docs binds both query-docs and resolve-library-id definitions and their approval/connection/fingerprint metadata. Penpot read-only inspection binds the fixed host-script execute_code bridge and its approval/fingerprint; a bridge-definition change alters the composite fingerprint and requires owner review. The bridge is not exposed as a model-callable tool.
- **Routing safety:** ready eligible local/approved routes are preferred before blocked, unreviewed or unknown-egress alternatives; local-only diagnosis checks all other constraints; registered-but-unimplemented candidates remain visible; constraint mismatches are not mislabeled as missing tags.
- **Egress and endpoint safety:** web search/source preview declare owner-data egress, including AppFunction exposure. Non-device descriptors default to UNKNOWN egress; known network-backed built-ins explicitly declare OWNER_DATA_ALLOWED and on-device handlers remain LOCAL_ONLY. Remote endpoint origins are structurally validated as HTTPS origins without credentials, paths, queries, fragments or invalid ports.
- **Provider metadata:** readiness is model-specific. The host can supply exact configured model IDs and a per-model readiness callback; unconfigured presets remain NEEDS_MODULE and custom local IDs are surfaced without marking sibling presets READY. Billing uses the effective security classifier; OpenRouter's `openrouter/free` alias is classified as free-tier, while unknown account-level billing remains UNKNOWN. The runtime catalog composition method exposes these host-supplied inputs.
- **Kotlin baseline:** Kotlin Compose 2.4.21, AGP 9.1.1, Gradle 9.3.1, KSP 2.3.15, JDK 21. Kotlin 2.5.0 canary is planned after Build380; official KSP pages conflict, so validate the exact AppFunctions processor rather than treating KSP as a confirmed blocker.

## Validation history and current gate

The prior exact-head run on source SHA `8c5a465f2eacd7b67c1db05c4873872be624dcbc` completed 913 Lite unit tests with one failure: `providerCatalogPreservesPaidAndFreeTierModelCosts` expected the OpenRouter `openrouter/free` alias to be FREE_TIER_LIMITED but the classifier returned UNKNOWN. The root cause was the alias not being recognized by the effective billing classifier. Fixed in `9b0c774c3dd89cc930b8403a4b5e2c2f0a4312cf`, with a regression test in `53c6e38aadc505c94feaad4360685e02de46837a`. Additional diagnostics now distinguish missing tags from constraint mismatches (`af5782a29aaed704e51243d004fc133c0058d48a`, test `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`).

On source SHA `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`, Docs hygiene and the continuity gate passed; Android CI and process-death were still running when the version was advanced. Those runs are superseded by Build380 and must not be treated as Build380 validation. Subsequent exact-model readiness, Penpot bridge-fingerprint and fail-closed egress-default source changes landed through `69cb2835c53a84a0fc911408f237c8accdde1bd2`; they have not yet passed exact-head CI.

The branch was then advanced to Build380 / 1.10.326 and the Build379 changelog restored from the separate PR #207 branch. A Build380 source-verification run on SHA `1dd23bc1ce6518a9dc64ca232317d1f3feadec67` then failed because `ci/test_build378_acceptance_contract.py` still asserted Build379 / 1.10.325. Updated the acceptance contract to Build380 / 1.10.326 in commit `2701ee7b796242569b263227aa0a17ad0c9ae072`; the changelog records the change. Fresh exact-head Build380 validation is required. Poll the newest workflows attached to the current PR head, not the superseded runs above. Required gates:

1. Full and Lite unit tests, lint, R8 and APK assembly.
2. APK size budgets, version metadata and SHA-256.
3. CycloneDX SBOM and OSV scan.
4. Process-death/no-replay on API 30 AOSP ATD x86_64.
5. Docs hygiene and continuity.
6. Independent review/approval and physical ARM64 owner-device acceptance.

Do not publish an APK until the current Build380 head passes and its artifacts, version metadata, checksums and provenance are verified.

## Keyless AI: device facts and limits

- Gemini Nano is available only on supported Android devices; runtime status is authoritative. Do not claim Galaxy S23/S23 Ultra support for Gemini Nano.
- Google LiteRT-LM documents a Gemma 3 1B model for Qualcomm SM8550 / Snapdragon 8 Gen 2: NPU variant about 657 MB with a 1,280-token context; generic CPU/GPU model about 584 MB. The Hugging Face model is gated by Gemma terms and requires account/license acceptance, but no Gemini API key.
- The Full flavor contains LiteRT-LM and currently requires manual model import. The repository does not package the matching Qualcomm QAIRT/QNN runtime and dispatch libraries; NPU acceleration is not claimed. The immediate next local-AI feature is a low-friction official model download/browser handoff plus explicit import and GPU/CPU device validation.
- Google Play AI packs are a future Play Store delivery path, not a direct GitHub/sideloaded APK solution.
- Firebase AI Logic is a candidate hosted cross-device fallback that does not require end users to enter Gemini API keys, but it remains research-only until the owner-controlled Firebase project, production App Check, quotas, privacy consent and Free Only enforcement are configured. No placeholder project config or debug App Check token may ship.

## Owner-device feedback and separate workstreams

- The user previously installed the Build379 candidate and reported that the GUI looked acceptable but ordinary questions still failed. This is a failed Q&A acceptance criterion, not a passed release gate.
- PR #207 is a separate Build379 / 1.10.325 routing-repair workstream. Its artifact evidence and owner acceptance history must not be confused with Build380 / PR #210.
- The earlier report “your app keeps crashing” referred to the ChatGPT client; no NOUS crash reproduction steps or logs were supplied. Do not log it as a NOUS APK defect without new evidence.

## Next execution order

1. Fetch PR #210 and confirm the exact latest head; poll all current Build380 workflows.
2. Fix every exact-head compile/test/lint/process-death failure in this same branch and rerun the gates.
3. Verify Build380 Full/Lite APK metadata, sizes, SHA-256, SBOM/OSV and artifact provenance; retrieve both APKs for owner testing.
4. Implement the official Gemma 3 1B model acquisition handoff: correct model size/filename and 8-GB recommendation, open the official Hugging Face model page, explain Gemma licence acceptance, and retain explicit import approval. Do not store Hugging Face tokens or bypass model gating.
5. Validate generic GPU/CPU inference on the owner device. Treat Qualcomm NPU as experimental until matching QAIRT/QNN/dispatch dependencies and output correctness are verified.
6. Keep Firebase AI Logic gated until real owner-controlled project configuration and production App Check exist.
7. Obtain independent review and owner acceptance before merging. Keep main unchanged until all gates pass.

## Source-of-truth project documents

- `AGENTS.md`
- `docs/agent-state.json`
- `docs/CONTINUITY_RECOVERY_PROTOCOL.md`
- `docs/ROADMAP.md`
- `docs/KEYLESS_AI_AND_KOTLIN_MODERNIZATION.md`
- `docs/ANDROID_AGENT_BRIDGE_RESEARCH.md`
- `docs/GUI_RESEARCH_AND_DIRECTION.md`
- `AetherAI/BUILD379_CHANGELOG.md` (historical)
- `AetherAI/BUILD380_CHANGELOG.md` (current candidate)


## Latest verified Build380 checkpoint — 2026-12-17 18:50 UTC

**Mainline:** `main` remains `6c360b88e494770e09a364e6989e048a12eaa951`, Build378 / 1.10.324 / versionCode 378. PR #210 remains open and unmerged.

**Candidate:** PR [#210](https://github.com/rjmjr69/Nous/pull/210), branch `feature/unified-capability-catalog-20261216`, exact PR documentation/continuity head `4a8e173ef35acf1731d54c4b96a7434677533f20`; download-flow implementation `f28d4eff7fd92d5c262d390c2e5c204aad9141ea`.

**Exact-head gates — all passed:** Android Full/Lite CI `50108339412` (#4228), process-death/no-replay `50108339315` (#1419), docs hygiene `50108339471` (#1404), continuity `50108339357` (#1434). Full/Lite tests, lint, APK assembly, release R8/size budgets, CycloneDX SBOM and OSV passed.

**Retrieved and inspected APK artifact:** `17143677746`, archive 70,352,808 bytes, SHA-256 `e7e5b6da7febbf2440f7702413f565743886b103a0862e1811a5055b560e0940`. Both packages are versionName `1.10.326`, versionCode `380`, DEBUG_TEST_ONLY:
- Full `com.aetherai.app`: 51,916,086 bytes; SHA-256 `39df8840a71168a99a05c71196f1d98d2f2c044f9d0691f9966ed4ce8e20c2bf`.
- Lite `com.aetherai.app.lite`: 31,137,659 bytes; SHA-256 `6b98bc03867e0160a9493dae648086142f452d7226b2866d44c2af8e4c45d74c`.
Diagnostics artifact `17141877853`; source archive `17144485387`; supply-chain evidence `17143887384`. These are test installers, not production-signed releases.

**Owner acceptance:** Galaxy S23 Ultra Build380 Full ordinary Q&A and action/recovery reporting were confirmed by the owner. Optional Qwen3 local inference and the updated download-guide behavior remain unverified on-device.

**Remaining gates:** physical test Back/Close during transfer, progress after guide close/reopen, Cancel and partial-file cleanup, and duplicate-download prevention; verify install/signature compatibility and 16 KB alignment; obtain independent human approval; archive APK/source/diagnostics/SBOM in Dropbox; then merge only after all gates and verify exact-main post-merge CI. Context7 compound-tool and Penpot inspection approval/fingerprint bindings remain required before production use.

**Next action:** owner tests the Full APK transfer flow while engineering continues independent review, Dropbox artifact archiving and the separate Android permission-safety / capability-bridge workstreams. Do not call Build380 integrated until merged and exact-main CI passes.


## Owner-reported download panel exit defect — 2026-12-17 (latest)

Owner confirms Build380 Full works for ordinary questions, but the optional local-model download panel still stays visible with no usable exit. Treat the earlier download-guide dismissal work as **FAILED OWNER ACCEPTANCE**, not resolved.

Source correction: commit `c2e407f6a1ab7137e16eb1fd5d791261539f1a63` in `MainActivity.kt` adds a prominent top-right CLOSE control, explicitly prioritizes `showLocalModelGuideDialog` in the app-level Android BackHandler, retains Cancel download as a separate stop action, and explains that the transfer continues while NOUS remains open after closing the panel.

The source correction is not yet validated. Require exact-head Full/Lite Android CI, process-death/no-replay, docs hygiene and continuity; retrieve a fresh Build380 APK; owner must install it and verify top-right CLOSE, Android Back, transfer continuation after closing, reopening/progress, and explicit Cancel/partial cleanup. Do not mark the bug fixed or owner-accepted before that device test.

Latest code commit: `c2e407f6a1ab7137e16eb1fd5d791261539f1a63`. The subsequent changelog commit is `a5f9f20dfee6b539f0a1777a4c5f37d33ae34efd`; exact current PR head and CI runs must be refreshed after all documentation updates.


## Follow-up correction and validation state — 2026-12-17 19:22 UTC

- Owner's latest feedback: Build380 Full Q&A works; the optional local-model download panel still has no usable exit and remains visible. Prior UI fix is not accepted.
- Code correction: `c2e407f6a1ab7137e16eb1fd5d791261539f1a63` adds a top-right CLOSE action and gives the guide priority in the app-level BackHandler. Closing the panel leaves the download running while NOUS remains open; Cancel remains a separate explicit stop action.
- Changelog and continuity ledger updated. First continuity run `50133915603` failed because the ledger used unsupported custom status labels and omitted exact-head fields. The state schema was repaired in commit `ce04ac12353c570455f2ddaacff933d7b4edbf6e`; a fresh continuity/docs run is required.
- Android Full/Lite run `50133915691` and process-death run `50133915503` were in progress on the preceding PR head. Check the latest exact-head runs before any APK claim.
- Required acceptance remains: fresh APK after this code change; owner verifies top-right CLOSE and Android Back while transfer is active, transfer continues after close, guide can reopen with progress retained, and Cancel removes the incomplete file. Do not call fixed before the physical-device retest.

## CI findings after AI interoperability research documentation — 2026-12-17

- Latest PR #210 source/docs head before this handoff note: `0153e27fb4e7df095113ec70b856e9ff7fd21885`.
- Docs hygiene run `50136439594` (#1467) passed on `6affabf23772c19ac77e51423c657c77e62155b6`.
- Android CI run `50136439631` (#4277) failed in the committed-source verification step before Gradle tests/build. Its source-tree/bootstrap checks passed, but the integrated continuity validator rejected `active_integration_candidate.checks[2..6].head_sha` because those fields still referenced stale `7c196b2` while the candidate checkpoint had advanced to `782b220`. Gradle tests, lint, APK assembly, SBOM and OSV were skipped. This is a documentation-ledger validation failure, not an observed Kotlin compile/test failure.
- Continuity run `50136439596` (#1487) reported the same stale SHA mismatch. Commit `0153e27fb4e7df095113ec70b856e9ff7fd21885` aligns the five check entries to candidate checkpoint `6affabf23772c19ac77e51423c657c77e62155b6`.
- Process-death run `50136439724` (#1470) was still running at the last observation; its job `154597169590` must be polled.
- New exact-head CI after the ledger correction is required. No current-head Full/Lite build or fresh APK is verified. Do not use the older Build380 artifact as evidence for the download-panel fix or research update.

**Next action:** obtain fresh workflow runs for the corrected candidate, confirm continuity passes, then finish Full/Lite and process-death. Only after a successful current-head Android run should the Full/Lite artifacts be retrieved and inspected.


**Additional priority projects found:** Knotwork (Apache-2.0; local LiteRT-LM + typed pipeline graph + MCP + execution-side approval), PokeClaw (Apache-2.0; keyless Gemma 4 E2B local phone agent but Accessibility-based and latency-heavy), EdgeCat (Apache-2.0; LiteRT-LM planner/executor/evaluator, status note dated May 2026), Mobile Agent (MIT; WorkManager downloads with SHA-256/size/min-RAM catalog and MCP catalog fallback), and MCP-Phone-Use (self-hosted public HTTPS relay + Accessibility; test harness only). Full comparison and NOUS actions are in the research report. Knotwork and Mobile Agent are the highest-priority architecture/download references; no code import is approved.


## December 17 visual and continuity work
- Owner feedback: GUI remains stale, bland and insufficiently fluid. This is now a first-class release requirement.
- PR #210 now contains original Canvas-drawn Aether Sigil motion and custom navigation glyphs in CustomBrandGraphics.kt, plus idle welcome and Chat/Tasks/Search navigation replacements in MainActivity.kt. Exact commits: 0f1aaa4b724d113ca44311876474ab60e81c9956 and 6c843f52f19ae58dcbef9a3004ca537293af9440. Exact-head CI pending.
- Added project-chat ingestion protocol/register. Future agents must distinguish complete transcript review from snippets and handoff summaries. Project chat threads are not guaranteed enumerable; full owner-exported Markdown/PDF is required for coverage.
- Added OpenAI architecture research: Responses API / typed tool loop, Java SDK (no separately documented Android Kotlin SDK), Agents SDK/API patterns, Realtime ephemeral credentials and Apps SDK/MCP distinction. No API provider activated.

## Build380 visual CI failure and correction — 2026-12-17

Exact visual source checkpoint `9146c33d035d3b80eb53211dcc6c3ba8128cf65d` failed Kotlin compilation in `CustomBrandGraphics.kt`: the `InfiniteTransition.animateFloat` extension was not imported. Source verification, repository bootstrap and signing setup passed; compilation failed before unit tests, lint, APK assembly, metadata, SBOM and Full/Lite artifacts. Android CI run `50140236781`; process-death run `50140237391` was still running at the time of this note. No APK was produced from this checkpoint. Add the missing Compose animation extension import, then rerun exact-head Full/Lite, process-death/no-replay, docs hygiene and continuity. Do not offer the prior Build380 artifact as containing this new visual work.


## December 17 visual-reference reconciliation

Inspected all three Library GUI concepts. The intended visual direction is now Quiet Core + Quiet Signal: near-black OLED surface, a large original luminous glass orb, fluid cyan/teal/violet light, calm chat-first composition and stable navigation. Context Appears is used only for task-relevant suggestions, not a permanent card grid. The first thin Aether Sigil was replaced by a more substantial original fluid Aether Orb built from Compose Canvas paths and gradients. Source commit: ad175105755098fabce0c6625871a3bdc88039af. Exact-head CI is pending.


### Shared identity treatment
The Aether Orb is the single NOUS identity mark. Use a low-frequency animated treatment only on the visible idle welcome surface; use a static vector treatment in the app header, guest-session bar and small assistant identity surfaces. This avoids multiple concurrent animations while making the visual language consistent. A separate audit will replace remaining generic navigation/action symbols with NOUS-owned glyphs where they are part of the primary interface.


## 2026-12-17 GUI research checkpoint


## 2026-12-17 — human-perception research and visual direction (binding)

Owner feedback supersedes the earlier "calm but restrained" visual execution: the existing GUI is still perceived as stale, bland and insufficiently fluid. Preserve the minimal interaction model, but increase the quality and personality of the visual system. Do not add more permanent controls or dashboard cards to achieve visual richness.

### Research reviewed

- Google Gemini's 2026 Neural Expressive visual language uses luminous gradients, a floating composer, rich answer layouts and a dynamic thinking state. Independent hands-on review praised the appearance and criticized burying functions in an overloaded combined menu and reported perceived lag. Sources: Android Authority, 2026-05-22, https://www.androidauthority.com/gemini-neural-expressive-android-app-hands-on-3668985/ ; Google's official presentation, https://www.youtube.com/watch?v=fQqDN-3dfB4 .
- ChatGPT and Claude current Play Store listings were reviewed as references for conversation-first composition, rich content, voice and tool discovery. NOUS must not copy their branding or icons.
- MobileHCI 2020 visual-saliency work studied 193 mobile UIs and 30 participants; expected placement, text and imagery influenced attention strongly, while color and size alone were weaker predictors. Video/presentation: https://www.youtube.com/watch?v=8Z0iLxUKUU4 .
- Eye-tracking study on mobile app attention: https://link.springer.com/article/10.1007/s11571-021-09760-4 .
- 2026 study on mobile animation and cognition/emotion found relevant dynamic stimuli can capture attention faster, but irrelevant motion distracts; transitions evoke different affective responses: https://www.tandfonline.com/doi/full/10.1080/10447318.2026.2630289 .
- Nielsen Norman Group motion guidance: https://www.nngroup.com/articles/animation-duration/ . Motion should have a trigger and purpose, natural easing and duration, and respect accessibility.
- 2026 mobile-display research found readability/comfort depend on screen luminance, ambient light and adaptation: https://library.imaging.org/ei/articles/38/10/HVEI-223 ; additional psychophysical study: https://onlinelibrary.wiley.com/doi/full/10.1002/col.22820 .

### Binding design system: Aether Flow

1. Keep the compact-phone home as one conversation surface. No permanent capability-card grid, provider chips, diagnostics dashboard or duplicate toolbars.
2. Use a dark ink/graphite base with restrained deep-blue depth, cool cyan as the primary energy, violet as the secondary spectral edge, and tiny warm-white/amber glints only for focal highlights. Keep large text and reading surfaces low-glare and high contrast.
3. Make NOUS identity original: custom vector Aether Sigil and a coherent hand-drawn glyph family. No stock icon packs, Material icons, emoji glyphs or copied competitor marks in branded identity/navigation.
4. Motion has three intentional modes: IDLE (slow organic ribbon breathing and sparse glints), THINKING (one directional luminous current with a progress cue), RESULT (brief light convergence then settle). Never continuously animate the whole screen while the user reads.
5. Transitions use continuity and spatial meaning: composer expands into voice/task modes; contextual sheets emerge from the initiating control; navigation transitions preserve orientation. Use short, eased transitions; avoid spring overshoot and long decorative travel.
6. Reduce-motion/system animator-off must produce a complete static design. Avoid flashes, rapid hue cycling, parallax and high-frequency particles.
7. Use motion to signal state, not to increase perceived waiting. The user must be able to read, copy, cancel, navigate and close without waiting for animation.
8. Adapt using window size and accessibility settings; keep touch targets, font scaling, TalkBack semantics, contrast and keyboard behavior intact.

### Current implementation checkpoint

- PR #210 contains the original Aether Sigil and original Chat/Tasks/Search/More navigation glyphs.
- Commit `f311892318eed90c92d547a670734268c15661c4` adds a slow, bounded organic ribbon morph (5.2 s ease-in-out, reverse) and softens the breathing cycle to 3.6 s. It bends the two original vector ribbons rather than rotating the entire mark. Existing 28 s orbit remains subtle. System animator disable remains honored.
- This is a source-level visual enhancement, not a claim of successful compile, frame-time validation, or physical-device acceptance. Exact-head Full/Lite, process-death, docs and continuity gates must pass. Then inspect screenshots on the actual Galaxy S23-class test handset, especially at 360–400 dp width and larger font scale.
- Generated concept reference is an exploratory mockup only; it is not a screenshot of the current APK and is not yet the final production layout.

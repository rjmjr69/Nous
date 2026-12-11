> **Current NOUS checkpoint — December 10, 2026, 7:15 PM EST:** Main remains Build305 / 1.10.292 / code305; merged PRs #46, #47, #49, #50, #52 and #54. Build319 PR #70 passed exact-head PR CI #2171. Build320 PR #72 code-bearing head `46c679d91c72721f31a9bae97a6daf6532476ec5` passed exact-head PR CI #2173; later commits were docs-only and latest PR run #2175 was cancelled. Build321 PR #74 / branch `security/build321-android-process-death-recovery-test`, version 1.10.308 / code321, now uses a host-controlled emulator shell harness (not Android instrumentation) with a debug-only DUMP-protected service in a separate app process. The host starts it via adb, reads metadata-only results with run-as, force-stops the app package externally, starts a fresh process and verifies the encrypted DataStore journal blocks replay while preserving DISPATCH_STARTED for owner review and a side-effect count of one. Latest exact-head regular PR CI #2210 and emulator PR workflow #27 are in progress on commit `67e1c6e5d05be040b23a7777f97b2ea8d2c46727`; push CI #2209 and emulator push workflow #26 are also in progress. Earlier in-process instrumentation runs were cancelled. No green result or APK claimed. Duplicate PR #73 closed without merge. No feature merge, signing, distribution or physical-device acceptance.

> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 #55–Build313 #63 passed exact-head PR CI (#1959, #1962, #1979, #2008, #2015, #2013, #2036, #2046). Build310 restart coverage recreates DataStore/registry objects against the same file, not a physical Android OS process kill. Build314 #64 passed exact-head PR CI #2072 (Full/Lite, Lint, APKs, source archive, diagnostics/artifacts); Full SHA-256 c645fce2549f4dd82bf425cb735768820b95676b7cdb6e8c1d0caa7a11fafb76; Lite SHA-256 736b5f10cdb6ffb0c5c86cb3c0beae4c90327db847ef4c09fdb5de2da7be4489. Build315 #65 passed exact-head PR CI #2068; Full SHA-256 c516e637dab35d32970f373790fd1d0f7ecfff7edb6b5644009f7fba248b2c47; Lite SHA-256 6dbb1f7469d2bb686260dc3a456a46ac1aba371742b43cfc97f51c680b3e158c. Build316 #66 clean-mainline dispatch port passed exact-head PR CI #2075; Full SHA-256 fb20ea919cea0c3ace310086ae5f3b1d6cc31ad43def16e2c88d520dea0e1602; Lite SHA-256 95ce66b0de4e513b23b1925f67876536b89b188ec330044f4ed243dd47f4ab59. Build317 #68 v2 is stacked on Build316 and its exact-head PR CI #2106 is running. Earlier Build317 PR #67 (#2103) uses a stale base and will be superseded after #68 validates. Build314 remains 126 ahead / 35 behind main; Build311 89 ahead / 35 behind; no wholesale merge. All PRs remain draft/open; no merge, signing, distribution or device acceptance is authorized.

> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305. Merged PRs: #46, #47, #49, #50, #52 and #54. Build306 #55 through Build313 #63 have exact-head PR validation passes: #1959, #1962, #1979, #2008, #2015, #2013, #2036 and #2046 respectively. Build310 restart validation is a new DataStore/registry instance against the same file, not a real Android OS process kill. Build314 #64 code-bearing head passed exact-head PR CI #2072: Full/Lite tests, Android Lint, Full/Lite APK assembly, source archive, diagnostics and artifacts passed. Full APK 48 MB SHA-256 c645fce2549f4dd82bf425cb735768820b95676b7cdb6e8c1d0caa7a11fafb76; Lite APK 26 MB SHA-256 736b5f10cdb6ffb0c5c86cb3c0beae4c90327db847ef4c09fdb5de2da7be4489. Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48639283428. Build315 #65's code-bearing head passed exact-head PR CI #2068: Full/Lite tests, Lint, Full/Lite APKs, metadata, source archive and artifacts passed; Full APK 48 MB SHA-256 c516e637dab35d32970f373790fd1d0f7ecfff7edb6b5644009f7fba248b2c47; Lite APK 26 MB SHA-256 6dbb1f7469d2bb686260dc3a456a46ac1aba371742b43cfc97f51c680b3e158c. Build316 #66 is a clean-mainline port of Build306 dispatch enforcement; exact-head PR CI #2075 is running. Build314 is 126 ahead / 35 behind main; Build311 is 89 ahead / 35 behind. Do not wholesale merge stale stacks. PR #56 is documentation-only and remains draft. No merge, signing, distribution or device acceptance is authorized.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code 305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 #55 passed #1958/#1959; Build307 #57 passed #1961/#1962; Build308 #58 passed #1978/#1979; Build309 #59 passed #1993/#1994; Build310 #60 passed #2014/#2015; Build311 #61 passed #2011; Build312 #62 passed #2019 (Full/Lite 637 each); Build313 #63 passed #2030 (Full/Lite 638 each). Build314 #64 corrects strict privacy request wiring and restores current mainline OpenRouter adaptive Smart/Fastest routing after finding Build311 was 35 commits behind and 89 ahead of main; fresh PR CI #2045 is running. Build312/313/314 are siblings on Build311; Build310/311 are siblings on Build309. Reconcile deliberately. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is claimed.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code 305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 PR #55 passed #1958/#1959; Build307 PR #57 passed #1961/#1962; Build308 PR #58 passed #1978/#1979; Build309 PR #59 passed #1993/#1994; Build310 PR #60 passed #2014/#2015; Build311 PR #61 passed #2011. Build312 PR #62 passed #2019: Full/Lite 637 tests each, zero failures/errors/skips, lint/APKs/artifacts passed. Build313 PR #63's first #2023 run exposed a Compose test harness issue (Build.FINGERPRINT null under plain JUnit); fixed with RobolectricTestRunner/SDK35; follow-up #2030 running. Build314 PR #64 wires owner-enabled ZDR/data-collection filters into actual OpenRouter request payloads while preserving allowlists/price caps/sort; PR #2035 running. Build312/313/314 are siblings on Build311; Build310/311 are siblings on Build309. Reconcile deliberately before integration. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is claimed.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code 305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 PR #55 passed #1958/#1959; Build307 PR #57 passed #1961/#1962; Build308 PR #58 passed #1978/#1979; Build309 PR #59 passed #1993/#1994; Build310 PR #60 passed #2014/#2015; Build311 PR #61 passed #2011. Build312 PR #62 adds a task-lifetime observation-lineage overflow latch after observation 257; PR CI #2019 is running. Build313 PR #63 fixes Tasks-screen compact-display scrolling with bounded nested lists and Compose UI tests; PR CI #2023 is running. Build310/311 are siblings on Build309; Build312/313 are siblings on Build311. Reconcile deliberately before integration. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is claimed.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / version 1.10.292 / code 305. Merged: #46, #47, #49, #50, #52, #54. Build306 PR #55 passed exact-head push #1958 / PR #1959. Build307 PR #57 passed #1961 / #1962. Build308 PR #58 push #1978 passed; PR #1979 is running. Build309 PR #59 push #1982 and PR #1983 are running. Docs PR #56 previously passed #1960; this refresh requires revalidation. All feature PRs remain draft/open; no merge, release signing or distribution is authorized. Physical-device owner/guest, lock, accessibility and Pollinations image acceptance remain outstanding.
>
> **Current live documents:** [Build status](NOUS_CURRENT_STATUS_2026-12-10.md) · [Build milestones](NOUS_BUILD_MILESTONES_2026-12-10.md) · [Build309 provenance research](NOUS_BUILD309_PROVENANCE_RESEARCH_2026-12-10.md).

> **NOUS mainline checkpoint — December 7, 2026:** Merged PRs #46 (Build303 integration), #47 (OpenRouter Fastest routing), #49 (actual provider attribution), #50 (credential-safe Pollinations HTTP), #52 (Build304 owner privacy/verified-step checkpoint) and #54 (Build305 encrypted idempotency journal). Main is version 1.10.292 / code 305. Draft PR #55 adds Build306 registry-level dispatch enforcement at version 1.10.293 / code 306. Initial CI #1951/#1952 found a Kotlin async scope compile issue; corrected in 4b9ef813a857f82d60941af5f926b86060719c03. Fresh exact-head push #1953 and PR #1954 are running. Docs PR #48 prior exact-head CI #1950 passed; this final status refresh requires new CI. No at-most-once remote guarantee, automatic retries, release signing, distribution or physical-device acceptance is claimed.

> **Combined validation checkpoint — December 6, 2026, 9:48 PM EST:** PR #52 combined Build304 head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0` includes Work Center owner-session privacy plus verified-step agent checkpoint hardening. Push #1861 and PR #1862 are in progress; earlier #1779/#1780 validated the Work Center-only head. Standalone PR #53 passed #1828/#1829; its code is ported into #52 and #53 will close as included after #52 passes.
> PR #50 safe image-error diagnostics latest head `4853a56ac5d9a6fc51a4b0340864291767dfbe87` is under PR CI #1874; prior #1813 passed redirect and prompt-path tests only. PR #47 routing precedence correction head `08dad6762df5a1cca85be49ff0385a28a809c04b` is under PR CI #1885; prior #1725 passed before the correction. PR #46 #1776 and PR #49 #1731 passed. Main remains Build285; no merge or release signing.

---

> **Combined validation checkpoint — December 6, 2026, 9:44 PM EST:** PR #52 combined Build304 head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0` includes Work Center owner-session privacy plus verified-step agent checkpoint hardening. Push #1861 and PR #1862 are in progress; previous #1779/#1780 validated the Work Center-only head and are not final combined validation. Standalone PR #53 passed #1828/#1829; its code is ported into #52 and #53 will close as included after #52 passes.
> PR #50 added safe image-error diagnostics; latest head `4853a56ac5d9a6fc51a4b0340864291767dfbe87` is under PR CI #1874. Earlier #1813 passed redirect and prompt-path tests but does not validate the new diagnostic test. PR #46 #1776, PR #47 #1725 and PR #49 #1731 passed. Main remains Build285; no merge or release signing.

---

> **Combined Build304 validation — December 6, 2026, 9:42 PM EST:** PR #52 now includes both Work Center owner-session privacy and PR #53's verified-step checkpoint fix. Combined head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0`, 8 ahead / 0 behind PR #46, Build 1.10.291 / code304. Exact-head push run #1861 is in progress. Earlier #1779/#1780 validated the Work Center-only head, not this combined head. Standalone PR #53 passed #1828/#1829; it remains open until the combined Build304 run passes, then it can be closed as included in #52.
> PR #46 current head passed #1776; PR #50 current head passed #1813; PR #47 #1725 and PR #49 #1731 passed. Main remains Build285; no feature merge or release signing.

---

> **Final CI checkpoint — December 6, 2026, 9:36 PM EST:** PR #53 final head `534e2cdb1995fbe2f345d11779b980c1e0b7bc1a` passed both push #1828 and PR #1829. The verified-step checkpoint regression now passes; Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive, diagnostics and artifacts succeeded. It is Build303 (1.10.290 / code303), stacked on PR #46—not Build304.
> PR #52 Build304 passed both #1779/#1780; PR #50 passed PR #1813; PR #46 passed #1776. Main remains Build285; no feature merge or release signing. All active PRs remain draft.

---

> **Agent checkpoint implementation — December 6, 2026, 9:24 PM EST:** PR #53 now includes the implementation after its test-first regression exposed the gap. Exact head `534e2cdb1995fbe2f345d11779b980c1e0b7bc1a` records verified step IDs immediately after independent verification and before the next step dispatch. Test-only run #1821 failed as expected (604 Full tests, one failure); final-head push #1828 and PR #1829 are in progress. Do not mark fixed until both pass. Recovery remains review-only; durable idempotency remains required before external writes or autonomous retries.
> PR #52 Build304 passed #1779/#1780; PR #46 passed #1776. PR #50 current head has HTTP redirect and image path-encoding tests; PR run #1813 passed. Main remains Build285; no merge or release signing.

---

> **Agent execution checkpoint — December 6, 2026, 9:22 PM EST:** PR #53 is a new test-first security workstream, branch `security/agent-verified-step-progress-checkpoint`, stacked on PR #46 v3. It adds a regression test requiring the encrypted checkpoint to record each verified step before the next step starts. Exact-head push run #1821 is in progress; implementation has not yet been added, so the gap is not fixed. See `docs/NOUS_AGENT_PROGRESS_CHECKPOINT_REVIEW_2026-12-06.md` and the updated Agent Execution Design. Recovery remains owner-review-only with no automatic resume. Durable idempotency for non-idempotent actions remains a prerequisite before external writes or autonomous retries.
> PR #52 Build304 passed both exact-head runs #1779/#1780; PR #46 current head passed #1776. PR #50 current head includes HTTP redirect and image path-encoding tests; exact-head run #1813 is in progress. Main remains Build285; no merge or release signing.

---

> **PR #46 current head:** `cd281ce1923e9dec46abe01514592a742b4f985b`. This follow-up adds the pull-request workflow filter needed to validate stacked Build304 work; exact-head PR run #1776 passed on the exact current head. Earlier source head `451c5864c60984330c3cf6781daaeeef58032ddc` passed push/PR runs #1726/#1727, but those runs do not validate the updated head.
> **Build304 / PR #52:** cleanly stacked on the latest PR #46 head; version 1.10.291 / versionCode 304. It adds a synchronous Work Center owner-session snapshot gate and tests for guest, locked-owner and unlocked-owner behavior. PR run #1780 and push run #1779 both passed on the exact head. PR #51 is closed/superseded; its run #1774 was cancelled during branch replacement.
> **Independent hardening:** PR #47 Fastest routing run #1725, PR #49 selected-provider attribution run #1731 and PR #50 credential-safe HTTP client run #1732 passed their exact-head PR workflows. PR #48 docs workflow #1773 passed its prior head; this follow-up is documentation-only and does not claim a new Android build.
> **Superseded:** PR #44 v2 is stale; PR #45 GUI-only work is included in #46; PR #29 is unsafe and replaced by #50. Keep all active PRs draft/open until review. No release signing, paid-provider authorization or merge approval has occurred.
> **Owner/device gates:** Work Center/GUI acceptance, real OpenRouter provider metadata, actual Pollinations image bytes/MIME/model on phone, backup/restore and guest-to-owner transitions still require physical-device testing. CI is not device acceptance.
> **Invariants:** Free Only default; no automatic paid providers/fallbacks/purchases; exact-action owner approval; owner/guest isolation; no model self-authorization; no unapproved permissions/background execution; truthful provider/model/cost attribution; accurate ZDR caveats; endpoint health remains informational; response-only zoom.

---

> **PR #46 current head:** `cd281ce1923e9dec46abe01514592a742b4f985b`. This follow-up adds the pull-request workflow filter needed to validate stacked Build304 work; exact-head PR run #1776 passed on the exact current head. Earlier source head `451c5864c60984330c3cf6781daaeeef58032ddc` passed push/PR runs #1726/#1727, but those runs do not validate the updated head.
> **Build304 / PR #52:** cleanly stacked on the latest PR #46 head; version 1.10.291 / versionCode 304. It adds a synchronous Work Center owner-session snapshot gate and tests for guest, locked-owner and unlocked-owner behavior. PR run #1780 and push run #1779 both passed on the exact head. PR #51 is closed/superseded; its run #1774 was cancelled during branch replacement.
> **Independent hardening:** PR #47 Fastest routing run #1725, PR #49 selected-provider attribution run #1731 and PR #50 credential-safe HTTP client run #1732 passed their exact-head PR workflows. PR #48 docs workflow #1773 passed its prior head; this follow-up is documentation-only and does not claim a new Android build.
> **Superseded:** PR #44 v2 is stale; PR #45 GUI-only work is included in #46; PR #29 is unsafe and replaced by #50. Keep all active PRs draft/open until review. No release signing, paid-provider authorization or merge approval has occurred.
> **Owner/device gates:** Work Center/GUI acceptance, real OpenRouter provider metadata, actual Pollinations image bytes/MIME/model on phone, backup/restore and guest-to-owner transitions still require physical-device testing. CI is not device acceptance.
> **Invariants:** Free Only default; no automatic paid providers/fallbacks/purchases; exact-action owner approval; owner/guest isolation; no model self-authorization; no unapproved permissions/background execution; truthful provider/model/cost attribution; accurate ZDR caveats; endpoint health remains informational; response-only zoom.

---

> **Current NOUS checkpoint — December 6, 2026:** Main remains Build285 / versionCode 285; Build303 and Build302 feature heads passed both exact-head push/PR CI (602 and 598 Full/Lite tests per variant respectively), and Build301 passed both (596 each). PR #46 v3 is 28 ahead / 0 behind current main; both push #47728421558 and PR #47728426389 passed tests, Lint, debug APKs, metadata, source archive and diagnostics. It includes the Build296–303 selected port plus Work Center and welcome accessibility improvements.
> **Independent hardening:** PR #47 Fastest-to-latency routing, PR #49 OpenRouter selected-provider metadata, and PR #50 credential-safe no-redirect clients all passed their exact-head PR workflows and uploaded debug/source/diagnostic artifacts. PR #48 synchronizes 19 project documents. All remain draft/open; no merge or release approval is implied.
> **Superseded branches:** PR #44 v2 is 24 ahead / 31 behind and replaced by #46. PR #45 GUI-only work is included in #46. PR #29 is unsafe because a later followRedirects(true) overrides its false setting; PR #50 replaces it.
> **Other gates:** Mainline agent cancellation, owner approvals, encrypted checkpoints and review-only recovery are present; WorkManager is not autonomous execution. Pollinations physical-phone image generation remains unverified. Three current Dropbox Paper docs have been created, populated and re-read; legacy Markdown recovery copies remain unmodified because Paper reports they are unavailable for editing.
> **Invariants:** Free Only default, no automatic paid provider/fallback, exact-action owner approval, owner/guest isolation, no model self-authorization, no unapproved permissions/background execution, truthful provider/model/cost attribution, accurate ZDR caveat, endpoint health informational, response-only zoom.

---

## Historical milestone records (retained for traceability; current status is in the checkpoint above)

## Build294 integration merge — PR #20

- PR #20 passed both exact-head runs #1456 and #1457 and was squash-merged into `feature/build293-openrouter-privacy-response-zoom` as commit `5810701d0489b672f3732744f770b34e733ee64d`.
- The merged Build293 branch now contains the Build294 encrypted owner-note and chat-approved local-write integration.
- Updated branch CI runs #1471 (push) and #1472 (PR) are in progress; do not merge PR #18 into Build292 until these complete successfully.
- PR #7 latest source/security head `fc42e1fb4e84e4c5c0275c8c50cd8c2cde65aedd` is under run #1469 after a second compile issue in the owner approval callback was corrected.


## Build294 integration checkpoint

- PR #20 is the deliberate conflict-resolved integration of Build289/291 owner-approved private notes with Build293 OpenRouter strict privacy and response-only zoom.
- Exact-head push run #1456 passed committed-source verification, Full/Lite unit tests, Android Lint, debug APK assembly, APK metadata, source archive, diagnostics and artifact uploads. PR run #1457 remains pending.
- Build294's chat path preserves the original explicit user request in the trusted approval intent. The Tasks-screen local-note action uses a separate owner-initiated intent. Owner approval remains mandatory; guest sessions cannot create notes.
- PR #7 has added owner-lock restore exclusion, durable owner credential rotation, guest-hidden approval queue, connector redirect protection and Penpot selection rechecks. Its latest exact-head run #1467 is in progress; merge remains blocked on successful CI and remaining review reconciliation.
- PR #9 is merged. No feature PR has been merged to main in this checkpoint.


## Build293 exact-head validation — run #1438

- PR #18 (`feature/build293-openrouter-privacy-response-zoom`) passed all workflow jobs on head `1e60cc443d8810b7e5da5b40a57e787ec602ca0f`.
- Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, committed source archive, diagnostics/reports and artifact uploads all succeeded.
- Build293 combines Build292 OpenRouter strict-privacy routing with assistant-response-only pinch zoom (0.8x–2.4x, double-tap reset per response). This is CI validation only; phone gesture acceptance and a real OpenRouter request remain open.
- PR #18 remains draft/unmerged pending review and device acceptance. Build289/291 encrypted note work remains a sibling branch and is not in this APK.

# NOUS — Project Status

> **Canonical checkpoint — December 6, 2026:** PR #9 docs synchronization is merged to `main` (squash commit `c66d236`). Build293 passed its original exact-head CI #1438. Build294's exact-head Full/Lite tests, Android Lint, Full/Lite APK assembly and artifact uploads passed in runs #1456 and #1457; PR #20 is now squash-merged into the Build293 feature branch as `5810701`. The updated Build293 branch is running CI #1471 (push) and #1472 (PR). Source-migration PR #7's latest security-fix head is running CI #1469. See [Build294 status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), [continuation handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), and [Build295 Signal Loom Work Center proposal](docs/NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_SPEC.md).


**Updated:** December 6, 2026  
**Project direction:** Universal, owner-controlled assistant for Android  
**Repository:** https://github.com/rjmjr69/Nous

> **Current truth:** `main` is the documentation and coordination branch. Android source builds run from isolated source/feature branches. No feature branch is merged automatically.

## Current workstreams

| Workstream | Branch | Status |
|---|---|---|
| Committed Android source migration | `migration/build280-source-tree-ci` | Baseline CI #1178 passed; main synchronized; post-sync CI #1190/#1191 pending |
| Adaptive routing and accessibility | `feature/build277-adaptive-accessibility-router-security` | CI #1176 passed; device rendering acceptance pending |
| Route/tool security hardening | `security/build278-route-and-tool-registry-hardening` | Test-import defect corrected; CI #1193 running |
| Owner approval review UI plan | `feature/build277-owner-approval-review-ui` | Design/implementation plan only; source-based Build282 implementation not started |
| Pollinations image reliability | `feature/build281-pollinations-quest-only-image-fallback` | Quest-only key guard, live model catalog and fallback implemented; CI #1194 queued |
| Living interface prototype | `design/build279-living-interface-prototype` | Figma prototype expanded; Compose implementation and owner review pending |
| Penpot read-only plugin | `feature/penpot-readonly-plugin` | Plugin tests passed (#14); workspace installation/owner connection test pending |
| Penpot bridge diagnostics | `feature/penpot-bridge-diagnostics` | CI #19 passed; deployment remains optional |
| Dropbox build archive automation | `feature/dropbox-build-archive` | CI #1022 passed; connector-based archive path is verified separately |
| Build178 rollback snapshot | `archive/build178-snapshot-2026-12-06` | Preserved |

### Source migration — Build280

The Build280 migration branch contains the recovered `AetherAI/` Gradle project as normal, reviewable files. Its direct-source workflow builds Full and Lite, runs unit tests and Android Lint, and no longer selects a root ZIP or replays historical patchers.

- [Build280 migration branch](https://github.com/rjmjr69/Nous/tree/migration/build280-source-tree-ci)
- [Build280 CI runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Amigration%2Fbuild280-source-tree-ci)
- [Build280 migration record](docs/NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Draft integration PR #7](https://github.com/rjmjr69/Nous/pull/7)

Run #1178 passed the direct-source Full/Lite tests, Lint and APK assembly. Main was synchronized into the migration branch while preserving its direct-source workflow. The latest post-sync run is pending. PR #7 is a draft and is not merged; owner review is required. Older PR #6 uses the superseded `chore/github-ci-foundation` head and must not be merged.

Main's legacy workflow is manual-only. The Build178 ZIP was removed from main and preserved on the archive branch.

### Build277 and Build278 — routing, accessibility and security

Build277's latest source tests passed in run #1176. Its production owner-session gate remains fail-closed; pure policy tests replace Robolectric/Espresso UI-rule tests where the Android input-manager bridge is unavailable.

Build278 continues separately on the legacy patcher line. Its latest failure exposed a patcher-generated literal newline in Kotlin test imports. The patcher was corrected to emit actual newlines and validate its required imports; run #1193 is testing that correction.

- [Build277 branch](https://github.com/rjmjr69/Nous/tree/feature/build277-adaptive-accessibility-router-security)
- [Build278 branch](https://github.com/rjmjr69/Nous/tree/security/build278-route-and-tool-registry-hardening)

### Build281 — Pollinations image reliability

The Build281 feature branch adds server-attested Pollinations key-policy checks before image generation. It requires a valid secret key with `questPollenOnly=true`, permitted image-model access and a usable key budget. Keys that can spend paid balance are blocked before the image request.

The app reads the live official image catalog, selects only healthy models marked `paid_only=false`, uses a controlled fallback, records the actual model from `x-model-used`, and preserves JPEG/PNG/WebP MIME types. Captions include the actual model and estimated Quest Pollen cost.

Quest-only is not zero-cost per request: it consumes Quest Pollen, never paid balance. If Quest balance is insufficient, generation stops.

- [Build281 branch](https://github.com/rjmjr69/Nous/tree/feature/build281-pollinations-quest-only-image-fallback)
- [Build281 implementation and research record](https://github.com/rjmjr69/Nous/blob/feature/build281-pollinations-quest-only-image-fallback/docs/NOUS_BUILD281_POLLINATIONS_QUEST_ONLY_IMAGE_ROUTING_2026-12-06.md)

### GUI progress

The Build279 Figma file includes a dedicated dark Signal Loom token collection and two editable screens:
- Dark compact phone chat / idle state — node `16:422`
- Dark expanded Work Center — node `16:464`

[Open the NOUS Figma prototype](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP)

These are design prototypes, not production Android UI. Existing Light-mode frames remain intact. Next GUI gate: define the active-conversation phone state and translate approved tokens/components into Compose.

### Penpot integration

The read-only plugin and bridge diagnostics have passing CI runs. The plugin uses an owner-supplied, least-privilege MCP key held in memory; it does not require a team-level OAuth application or an offline permission. GitHub Pages is not enabled, so the documented raw-GitHub manifest installation route remains the deployment path. Actual installation and connection in the owner's Penpot workspace remain acceptance gates.

## Main branch build policy

- Main contains no Android source tree and no root-level `NOUS-*.zip`.
- Main's workflow is manual-only and verifies that the coordination branch stays free of legacy build inputs.
- Do not run an Android APK build from main.
- Build APKs from the migration/feature source branches.
- The Build280 direct-source workflow produces Full/Lite APKs, diagnostics and a committed-source ZIP with SHA-256 metadata.

## Non-negotiable product and security rules

- Free Only is the default.
- Paid providers must never be selected automatically; explicit owner authorization is required.
- Pollinations image generation requires a server-verified Quest-only key; paid balance is never an automatic fallback.
- Model output is an untrusted proposal, never execution authority.
- Sensitive tool actions require app-owned permission and approval checks.
- Device access and signing secrets remain owner-controlled.
- CI debug APKs are not production-signed or device-accepted.
- Never merge or overwrite a feature branch without explicit owner review.

## Project documents

- [Project map](docs/NOUS_PROJECT_MAP.md)
- [Universal Assistant roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Master handoff](docs/NOUS_MASTER_HANDOFF.md)
- [Start here](docs/NOUS_START_HERE.md)
- [Build history](docs/NOUS_BUILD_HISTORY.md)
- [Build280 migration](docs/NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Research standards](docs/NOUS_RESEARCH_STANDARDS.md)
- [Branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md)
- [Current status report](docs/NOUS_STATUS_2026-12-06_BUILD281.md)

## Immediate next gates

1. Complete post-sync Build280 CI and verify the new source archive, APK and diagnostics artifacts.
2. Get Build278's corrected patcher/import tests green.
3. Get Build281's Quest-only policy and image tests green, then perform owner-controlled device acceptance.
4. Continue Build279's active-conversation GUI and Compose implementation plan.
5. Verify Penpot plugin installation/connection and Dropbox artifact archiving.
6. Complete phone install/launch, real-provider and backup/restore acceptance before release preparation.
7. Keep production signing deferred until the owner approves keystore reuse/recovery, GitHub secrets and secure backup.


## Current verified status — December 6, 2026 (supersedes older status notes)

- **Integrated Android candidate:** Build285, version 1.10.251 / versionCode 285, branch feature/build285-integrated-navigation-model-manager, commit cb3e5e91cf02b35d91bea0a067af2f13474baa7f.
- **Build285 CI:** run #1248 passed Full 525 + Lite 525 tests (1,050 total), Lint and Full/Lite debug APK assembly. This is CI evidence, not device acceptance or a signed release.
- **Source migration:** PR #7 remains draft/open/unmerged. Current head 6ac6bcd5aff428684a83d7c9c2db93f93b719474; latest-head run #1271 passed. Fresh review, full diff review and owner approval remain required.
- **Penpot:** clean branch feature/penpot-readonly-bridge-clean, draft PR #8; workflow #35 passed. Browser CORS and phone installation remain unverified.
- **Dropbox:** connected account works; Build269 archive is verified. Build284/285 latest artifacts still need connector upload and fresh destination verification.
- **Release:** debug artifacts only. Physical-device acceptance and production signing remain outstanding; signing stays owner-controlled.

See [canonical current status](docs/NOUS_STATUS_2026-12-06_BUILD285.md), [project map](docs/NOUS_PROJECT_MAP.md), [roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md), and [master handoff](docs/NOUS_MASTER_HANDOFF.md).


## Active development branches — December 6, 2026

- **Build286:** draft PR #10, owner approval review surface plus selective security reconciliation from PR #7. Latest CI run #1313 is in progress.
- **Build287:** draft PR #11, assistant-response-only pinch zoom, independent scale per response. Latest CI run #1315 is pending.
- Build285 remains the last integrated candidate with a fully verified successful CI run. Do not treat Build286/287 as passed until their latest-head CI completes.
- See the canonical status and master handoff for the branch ancestry warning and integration controls.


OpenRouter deep research (December 6, 2026): see [NOUS_OPENROUTER_RESEARCH_2026-12-06.md](docs/NOUS_OPENROUTER_RESEARCH_2026-12-06.md) for live key metadata, free-tier quotas, dynamic alias/provider routing, paid spend guards, model capability metadata and release test requirements.


## Next development increment — Build288

Proposed next increment after Build286/Build287 validation: connect AgentTaskExecutor to an in-memory owner approval inbox and AgentApprovalGrantManager, then execute one app-authored LOCAL_WRITE action that creates a note in the encrypted private workspace. No external connector, network action, paid API or background execution is enabled. Full execution sequence and security acceptance tests: docs/NOUS_BUILD289_FIRST_OWNER_APPROVED_LOCAL_ACTION_SPEC.md.


## Build288 development — December 6

- Branch: feature/build288-owner-approval-inbox; draft PR #12 based on Build286.
- Adds a bounded, process-local AgentApprovalInboxController exposing pending exact-action requests through StateFlow.
- Explicit Approve creates a single-use grant through AgentApprovalGrantManager; Deny, timeout, task cancellation, owner logout, guest activation, process cancellation and owner/guest state callback errors fail closed.
- Pending approvals are not persisted; process death cannot resume an action. Queue maximum is eight; wait maximum is two minutes.
- This is the approval-inbox foundation only. It does not yet connect a real action, external connector or paid API. The next increment wires one app-authored LOCAL_WRITE encrypted-note action and Compose UI.
- Latest CI run #1337 is pending against commit 5c395de96819db911c0b6f0310347a1a5e7fa1da.


## Latest Build287/Build288 checkpoint — December 6

- Build287: the stale global zoom reference and test imports are corrected. Run #1338 found one incorrect test expectation for NaN current scale combined with valid zoom; the test now verifies the both-invalid fallback. Run #1347 is in progress.
- Build288: the owner approval inbox now re-evaluates AgentApprovalReviewPolicy at grant issuance, requires a fresh positive paid-budget verification callback for paid actions, and fails closed if owner/guest state checks throw. Run #1349 is in progress.
- Build288 remains an inbox foundation only. Build289 will wire the encrypted private-note action and Compose approval UI.


## Paid-action approval hardening — December 6

AgentApprovalReviewPolicy now treats explicit paid authorization as a paid action even when estimated cost is zero/unknown. Paid actions with unknown cost are blocked; paid actions with a known positive cost require both explicit owner authorization and a fresh positive budget-verification result. This policy is re-evaluated inside AgentApprovalInboxController at grant issuance, not only in the Compose card.

Exact-head CI after this change:
- Build286 run #1345 in progress.
- Build287 run #1347 in progress.
- Build288 run #1349 queued.


## Build287 gesture refinement

Response zoom now consumes only two-finger pinch gestures. One-finger scrolling and text selection remain available inside assistant responses. Double-tap resets the response to 100%; the zoom state remains independent per assistant message. Latest exact-head validation run #1351 is pending.


## Build288 validation — run #1349

Build288 owner approval inbox foundation passed against source commit bec1923414743e01403042a5a0663f003ef293aa:
- Full: 570 tests passed, zero failures/errors/skips.
- Lite: 570 tests passed, zero failures/errors/skips.
- Full/Lite Android Lint passed with 181 non-blocking warnings per variant.
- Full/Lite debug APKs, source archive and diagnostics were produced.
- Full APK SHA-256: 5b66b7b547f2a27fad4445d3f66a90b9e1248e939f7a311607f004037469f7e0.
- Lite APK SHA-256: 69fc9abddb67caac9a0b332f834429b67b1c65b00965a574100f911062ae6b26.
- This is the approval-inbox foundation only; no actual local or external action is wired. Build289 owns the first encrypted local-note action and Compose connection.


## Build287 CI correction

Run #1351 failed at Kotlin compilation because the detectTransformGestures import was removed while the separate image-preview zoom still uses it. The import has been restored; assistant response zoom continues to use the dedicated two-finger-only gesture handler. Latest exact-head run #1352 is queued.

## December 6 — parallel development checkpoint

### Validated feature branches
- Build286 / 1.10.255 — PR #10. Run #1345 passed; Full/Lite tests, lint and debug APK artifacts completed. This line contains the selective security reconciliation and owner approval review.
- Build287 — PR #11. Run #1352 passed after restoring the image-preview transform import. Assistant-response pinch zoom is per-message; only two-finger pinch is consumed, preserving one-finger scroll and selection.
- Build288 — PR #12. Run #1353 passed after removing duplicate approval cards. The process-local inbox remains bounded to eight requests/two minutes, revalidates the exact request at grant issuance, and fails closed on owner/guest errors. This is an inbox foundation, not an action executor.

### Active build branches
- Build289 / 1.10.267 — PR #13, branch `feature/build289-owner-approved-local-note`. Run #1364 is validating the first end-to-end owner-approved local action: one fixed LOCAL_WRITE tool creates a private note in app-private encrypted storage. The exact title, body and fixed destination are shown before approval; body is capped at 700 characters so the full content fits the approval preview. The Tasks Work Center displays saved notes after verified write. No network, external connector, paid API, shell, arbitrary path or background execution.
- Build290 / 1.10.271 — PR #14, branch `feature/openrouter-provider-intelligence`. Run #1356 is validating OpenRouter routing changes: free-only uses `provider.only` without forced `provider.order`, preserving adaptive provider selection inside the verified free allowlist; Smart leaves OpenRouter's adaptive router alone; Fastest explicitly requests latency sorting. `X-OpenRouter-Metadata: enabled` is parsed to attribute the selected provider/model when top-level metadata omits it.

### Penpot bridge security follow-up
- PR #8 remains the original read-only bridge draft with outstanding review findings.
- PR #15 stacks a hardening branch on PR #8: unconditional 48 KiB task-response cap, per-connection response binding to prevent stale task replies crossing reconnects, library deduplication before the eight-library cap, real SHA-256 tamper tests, read-only build job separated from privileged publication, and source-freshness gating before Pages deployment. Latest workflow run #43 is pending; prior runs #36–#41 exposed and corrected build-script issues.

### Source migration and coordination
- PR #7 remains draft. Run #1332 passed, and current source includes the exhaustive Penpot hierarchy branch, release-signing checks at signed package execution rather than Gradle configuration, preference restore allowlists, conversation read-error checks, and durable restore terminal markers. Code review state still needs a fresh review/owner disposition; do not merge solely on the green run.
- PR #9 remains documentation-only and keeps all feature branches isolated. PR #10–#15 remain draft and require review/explicit owner approval before merge.
- Dropbox's inspected build-artifact folders still lag GitHub: Build280 was the newest archived artifact set in the folders inspected; newer build outputs are available as GitHub Actions artifacts and have not yet been mirrored there.

### Safety and release
- All Android CI runs above produce debug artifacts only. No production signing, keystore rotation, release publication or merge was performed.
- Paid providers remain owner-authorized only; Build289's local note action is free/local and has no external side effects.

### Research references
- OpenRouter provider selection: https://openrouter.ai/docs/guides/routing/provider-selection
- OpenRouter adaptive-routing design update: https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- OpenRouter Chat Completions routing metadata header and response schema: https://openrouter.ai/docs/api/api-reference/chat/send-chat-completion-request

## Build289/Build290 validation results

- Build289 / 1.10.267 — PR #13, branch feature/build289-owner-approved-local-note. Run #1364 PASSED: Full 574/574 and Lite 574/574, zero failures/errors/skips; Android Lint and Full/Lite debug APK assembly passed. The first owner-approved encrypted local note is wired into Tasks/Work Center with exact title/body preview, fixed destination and saved-note listing. Lite APK SHA-256 290985700f3d99acfecdeae1b8f1adcea2ddf2662e5b0ea0b8aeaf5f1d2281c7; Full APK SHA-256 d639309ebf3fe372fdd94e40fc904459da2fbc7bbf6a3cd7c43b2aad1ae0256d.
- Build290 / 1.10.271 — PR #14, branch feature/openrouter-provider-intelligence. Run #1356 PASSED: Full 573/573 and Lite 573/573, zero failures/errors/skips; Android Lint and Full/Lite debug APK assembly passed. Free Only now preserves OpenRouter adaptive selection within the verified allowlist; Smart uses the default router; Fastest requests latency sorting; selected endpoint metadata populates provider attribution. Lite APK SHA-256 27e89e24fdd52bb6fb29db4b9b488e3630ae9008b0b48f8feed399ad05e6f601; Full APK SHA-256 a1e9e18476ab1c4eb40558631909f2a33b17e5b9ebe0e83705d8e076e3818835.


## Build291 — chat-requested private note (December 6)

- Draft PR #16, branch `feature/build291-chat-approved-local-note`, version 1.10.275 / code 291, stacked on Build289.
- Chat advertises the local-note tool only for an explicit note request; negative or unrelated messages do not receive the tool schema. The runtime independently checks the same intent gate.
- The model can propose title/body, but the full content and fixed NOUS encrypted private-notes destination must be approved by the owner. Build289's encrypted store and exact-action single-use grant remain the only write path.
- Owner denial/timeout/session change stops the current tool loop without retry. At most one note is created per user request. All other write-capable tools remain excluded.
- Full/Lite CI is pending on the latest exact head. Physical-device acceptance remains required.
- Specification: [NOUS_BUILD291_CHAT_NOTE_TOOL_SPEC.md](NOUS_BUILD291_CHAT_NOTE_TOOL_SPEC.md).


## December 6 — latest parallel development checkpoint

- **Build289 / PR #13:** encrypted private-note action passed exact-head run #1364. Full/Lite: 574 tests each, zero failures/errors/skips; Lint and debug APK assembly passed. This is a draft feature branch, not merged or device-accepted.
- **Build290 / PR #14:** OpenRouter adaptive provider routing and actual provider/model attribution passed run #1356. Full/Lite: 573 tests each; Lint and debug APK assembly passed. Free Only retains verified zero-price endpoint allowlisting, no fallback and BYOK owner attestation.
- **Build291 / PR #16:** explicit-intent chat integration for one owner-approved encrypted note passed exact-head run #1372. Full/Lite CI, Lint, debug APKs and artifacts succeeded. Other write tools remain excluded; denial/timeout stops the tool loop.
- **Penpot / PR #15:** security-hardening workflow run #43 passed pinned upstream build, plugin tests, bundle validation and guarded publication job. Pages deployment was skipped because Pages is not enabled.
- **Build292 / PR #17:** in progress on `feature/build292-openrouter-privacy-routing`. Adds an explicit owner-controlled OpenRouter privacy option requesting `zdr: true` and `data_collection: "deny"`, while preserving Free Only allowlists, zero-price caps, no-fallback and Fastest sorting. It is opt-in and fails closed if no eligible endpoint exists. Latest CI run #1380 is pending.

### Current gates
1. Complete Build292 Full/Lite CI and inspect exact-head diagnostics.
2. Perform owner-controlled phone acceptance for Build287 response zoom and Build289/291 private-note approval; verify real OpenRouter provider/model attribution.
3. Validate the current PR #15 head after its workflow-generated bundle commit; keep Pages deployment unclaimed until repository Pages is enabled.
4. Keep PRs #7–#17 separate; no merge, production signing or paid-provider authorization without owner approval.


## Additional review work — December 6

- PR #7 source migration: fixed the backup export boundary so the AES-GCM 16-byte authentication tag is included in the ciphertext/Base64 size cap; removed disabled automatic vault-mirroring callers that still eagerly serialized conversation history despite an empty passphrase; launch backup discovery now recognizes v4 and reads candidates through a bounded streaming reader. New boundary/discovery tests were added. Exact-head Full/Lite CI run #1392 is in progress.
- Build292: strict OpenRouter privacy request policy passed run #1380 on source head 50aa023de37afdc31b5d9ca0c865d86c234327981b; a changelog-only follow-up is being validated in run #1393.


### Exact-head revalidation — December 6
- Build290 follow-up current PR head 049655341118ef23446b46e6a07ac6c44d8a3129 passed run #1382 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).
- Build291 follow-up current PR head 4f60dedc2f48438818e63bc7cb0a84f90f46c60d passed run #1381 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).


## PR #7 source-migration review follow-up — current scope

- Added an explicit Android Network Security Configuration: cleartext is denied by default and permitted only for localhost/loopback hosts; external HTTP remains blocked.
- Updated Android Studio minimum guidance to Panda 3 (2025.3.3 Patch 1) or newer for the API 37 / AGP 9.1.1 baseline.
- Source verifier now rejects root-level NOUS ZIP inputs and legacy ZIP/patcher workflow references.
- Restore rollback now journals each imported conversation ID before its file write and deletes only those IDs. A concurrent owner chat created during restore is not inferred as an import and is preserved.
- The same transaction-aware import callback is used for both encrypted system backups and legacy workspace bundles. Added regression coverage for concurrent chats and interrupted restore recovery.
- Exact-head Full/Lite CI run #1408 is in progress; the Windows Gradle bootstrap and remaining review findings are still open.


### Build292 exact-head validation complete
- Current PR #17 head 2bb33a7bad1e7e66903874e67beb02eacac2dbba passed run #1393. Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics succeeded. Real OpenRouter endpoint acceptance and handset UI acceptance remain open.


### Build292 diagnostics refinement — December 6
- Live Context and Copy Diagnostics now include the OpenRouter strict-privacy setting state (ZDR and data-collection denial requested) alongside actual provider/model, routing mode, eligible routes, Free Only and fallback state. This makes the owner-controlled privacy constraint visible in the same diagnostic artifact used to inspect route attribution.
- Exact-head validation of the diagnostics UI and changelog is pending in run #1410; previous Build292 source and docs head passed run #1393.


### Build292 diagnostics validation complete
- Exact PR #17 head 433f3144f2d28b8e38f8496a74e92c6cd5f48d1a passed run #1410. Strict-privacy state is visible in Live Context and Copy Diagnostics beside actual provider/model, route mode, eligible route order, Free Only and fallback state. Full/Lite tests, Lint, APK assembly, source archive and diagnostics passed.


## Build280 wrapper and restore review update
- Windows and Unix Gradle bootstrap scripts now read the pinned Gradle distribution URL and verify the official SHA-256 before extraction; the Gradle 9.3.1 binary checksum is pinned. See [Build280 review reconciliation](NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md).
- Run #1411 passed the backup/restore, v4 discovery, loopback network and source-verifier changes on source head a7329afd0fd1059e71beff62f1ed60a508b2cb03. Wrapper/checksum follow-up source head ecf323bb8b48301c12b2ac738371cbb6ca2a1339 is pending exact-head run #1418.


## Additional PR #7 review fixes — December 6
- Attachment previews now default to empty, preventing accidental persistence of full Base64 image payloads when a producer omits the thumbnail.
- Penpot token inventory enumerates only the remaining prefix that fits the 30-token output cap.
- OpenRouter reasoning-detail accumulation tracks encoded size incrementally, preserves exact final-size validation and stops immediately when the reasoning stream becomes incomplete.
- Removed the unused conflicting connector approval helper; the active approved-connector execution path remains unchanged.
- Added regression tests for attachment preview privacy, bounded Penpot token enumeration and OpenRouter reasoning delta aggregation/oversize rejection. Latest exact-head CI run #1420 is pending.


## Branch integration guidance
The verified Build286–Build292 dependency graph and safe integration sequence are in [NOUS_PROJECT_MAP.md](docs/NOUS_PROJECT_MAP.md) and [NOUS_BRANCH_INVENTORY_2026-12-06.md](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md). Build289/290 and Build291/292 are sibling branches; they must be reconciled before a combined release rather than merged as one linear stack.


> **CANONICAL STATUS OVERRIDE — December 6, 2026 (Build292)**
>
> This section supersedes older build numbers and pending-run statements elsewhere in this document. The latest documented engineering milestone is Build292 (version 1.10.279), not Build281. Feature PRs remain separate drafts; a higher build number does not imply that sibling branches have been combined into one APK.
>
> **Verified exact-head CI:** Build289 PR #13 run #1364 (574 Full + 574 Lite tests); Build290 PR #14 run #1382; Build291 PR #16 run #1381; Build292 PR #17 run #1410. Build290–292 validation includes Full/Lite tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics. Build292 run #1410 also covers strict-privacy state in Live Context and Copy Diagnostics.
>
> **Other verified work:** Penpot hardening PR #15 run #43 passed plugin build/tests, bundle validation and guarded publication; Pages deployment was skipped because Pages is not enabled. PR #7 source-migration follow-ups passed run #1411; later attachment-preview, Penpot token-cap, OpenRouter reasoning accumulator and connector-helper fixes are reported in exact-head runs #1428/#1429, whose final status must be checked before claiming completion.
>
> **Open owner/device gates:** Build287 response zoom and Build289/291 private-note flows need phone acceptance; OpenRouter provider/model attribution and strict-privacy routing need a real request; PR #7 still needs remaining CodeRabbit reconciliation and exact-head confirmation; PR #15 current head needs confirmation after its generated bundle commit. No merge, release signing or paid-provider authorization has occurred.
>
> **Integration topology:** Build289 and Build290 are siblings off Build288; Build291 continues Build289; Build292 continues Build290. Build287 continues Build286. A combined release baseline must explicitly reconcile these branches and pass a fresh full CI run. Do not equate independent PR success with a combined application.
>
> **Current owner safeguards:** Free Only remains default; paid routes require explicit owner authorization and budget preflight; strict OpenRouter privacy is opt-in and is not a legal compliance guarantee; no automatic paid fallback; model output never grants execution authority; consequential local writes require exact owner approval; no production signing or merge without explicit owner approval.


## Build293 active development — PR #18

**Branch:** feature/build293-openrouter-privacy-response-zoom  
**Base:** feature/build292-openrouter-privacy-routing  
**Version:** 1.10.280 / versionCode 293  
**CI:** Run #1438 is currently in progress; no passing result is claimed.

Build293 carries Build292's OpenRouter strict-privacy routing into a candidate that also includes Build287's assistant-response-only pinch zoom. The implementation uses independent saveable state per assistant response, clamps zoom to 80%–240%, and double-tap resets the selected response. User-message size, composer, app chrome, one-finger scrolling, text selection and image-preview gestures are intended to remain unaffected. Regression tests cover zoom bounds and invalid inputs.

Build289/291 encrypted private-note functionality is not included in Build293 and remains on its own branch. This PR is draft only; no merge, release signing or paid-provider authorization has occurred. Physical-device acceptance remains required.

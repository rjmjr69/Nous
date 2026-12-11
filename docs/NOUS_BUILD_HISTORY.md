

## December 11, 2026 — Build331 authenticated backup manifest candidate

Build331 PR #84 is stacked on Build330 PR #83 and raises version to 1.10.318 / code331. V4 import now checks that the encrypted payload manifest's product and backup type match NOUS and FULL_SYSTEM_BACKUP, in addition to schema version and the existing AES-GCM authenticated envelope. Legacy V2/V3 imports remain unchanged. Independent AES-GCM fixtures cover valid and mismatched manifest metadata. Push #2375 and PR #2376 are both in progress; Build330 base refresh #2378 is in progress. No green CI or APK claimed.

## December 11, 2026 — Build305–Build330 reconciliation

Main remains Build305 / 1.10.292 / code305 at `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`; PR #54 merged. Build305 push #1921 and later exact-head PR #1938 passed. No Build306–330 feature candidate is merged.

- Build306 #55 push #1958 / PR #1959 passed; standalone candidate superseded by cumulative #69.
- Build318 #69 PR #2116 passed; Build319 #70 PR #2171 passed; Build320 #72 code-bearing PR #2173 passed.
- Build321 #74 host #67 and Android PR #2361 in progress; no process-death pass. Host #61 was invalid because the first handler result was missing and a tee pipeline masked failure.
- Build322 #75 #2226/#2227 passed; Build323 #76 #2234/#2235 passed; Build324 #77 #2254 passed.
- Build325 #78 #2278/#2279/#2291 passed; Build326 #79 #2264 passed.
- Build327 #80 #2328/#2329 passed; Build328 #81 #2332/#2333 passed; Build329 #82 corrected head #2355/#2356 passed.
- Build330 #83 exact-head PR #2359 passed; push #2358 remains in progress on earlier code commit.

Topology: #69 → #70 → #72 → #74; GUI #75/#76 siblings from #69, #77 → #80 → #82; provider #78/#79 siblings from #72; #81 stacked on #74; #83 based on main; #56 documentation-only. All later feature PRs remain draft/open. No signing, distribution or physical-device acceptance claimed.
> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code 305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 #55 passed #1958/#1959; Build307 #57 passed #1961/#1962; Build308 #58 passed #1978/#1979; Build309 #59 passed #1993/#1994; Build310 #60 passed #2014/#2015; Build311 #61 passed #2011; Build312 #62 passed #2019 (Full/Lite 637 each); Build313 #63 passed #2030 (Full/Lite 638 each). Build314 #64 corrects strict privacy request wiring and restores current mainline OpenRouter adaptive Smart/Fastest routing after finding Build311 was 35 commits behind and 89 ahead of main; fresh PR CI #2045 is running. Build312/313/314 are siblings on Build311; Build310/311 are siblings on Build309. Reconcile deliberately. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is claimed.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code 305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 PR #55 passed #1958/#1959; Build307 PR #57 passed #1961/#1962; Build308 PR #58 passed #1978/#1979; Build309 PR #59 passed #1993/#1994; Build310 PR #60 passed #2014/#2015; Build311 PR #61 passed #2011. Build312 PR #62 passed #2019: Full/Lite 637 tests each, zero failures/errors/skips, lint/APKs/artifacts passed. Build313 PR #63's first #2023 run exposed a Compose test harness issue (Build.FINGERPRINT null under plain JUnit); fixed with RobolectricTestRunner/SDK35; follow-up #2030 running. Build314 PR #64 wires owner-enabled ZDR/data-collection filters into actual OpenRouter request payloads while preserving allowlists/price caps/sort; PR #2035 running. Build312/313/314 are siblings on Build311; Build310/311 are siblings on Build309. Reconcile deliberately before integration. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is claimed.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code 305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 PR #55 passed #1958/#1959; Build307 PR #57 passed #1961/#1962; Build308 PR #58 passed #1978/#1979; Build309 PR #59 passed #1993/#1994; Build310 PR #60 passed #2014/#2015; Build311 PR #61 passed #2011. Build312 PR #62 adds a task-lifetime observation-lineage overflow latch after observation 257; PR CI #2019 is running. Build313 PR #63 fixes Tasks-screen compact-display scrolling with bounded nested lists and Compose UI tests; PR CI #2023 is running. Build310/311 are siblings on Build309; Build312/313 are siblings on Build311. Reconcile deliberately before integration. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is claimed.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / version 1.10.292 / code 305. Merged: #46, #47, #49, #50, #52, #54. Build306 PR #55 passed exact-head push #1958 / PR #1959. Build307 PR #57 passed #1961 / #1962. Build308 PR #58 push #1978 passed; PR #1979 is running. Build309 PR #59 push #1982 and PR #1983 are running. Docs PR #56 previously passed #1960; this refresh requires revalidation. All feature PRs remain draft/open; no merge, release signing or distribution is authorized. Physical-device owner/guest, lock, accessibility and Pollinations image acceptance remain outstanding.
>
> **Current live documents:** [Build status](NOUS_CURRENT_STATUS_2026-12-10.md) · [Build milestones](NOUS_BUILD_MILESTONES_2026-12-10.md) · [Build309 provenance research](NOUS_BUILD309_PROVENANCE_RESEARCH_2026-12-10.md).

> **NOUS mainline checkpoint — December 7, 2026:** Merged to main: #46 Build303 integration, #47 OpenRouter Fastest routing, #49 actual provider attribution, #50 credential-safe Pollinations HTTP, #52 Build304 owner privacy/verified-step checkpoint and #54 Build305 encrypted idempotency journal. Main version 1.10.292 / code 305. Draft #55 Build306 registry dispatch enforcement at version 1.10.293 / code 306; CI #1951/#1952 compile issue fixed in 4b9ef813a857f82d60941af5f926b86060719c03; fresh push #1953 and PR #1954 are running. PR #48's earlier CI #1950 passed; latest doc refresh needs revalidation.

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

## Build293 exact-head validation — run #1438

- PR #18 (`feature/build293-openrouter-privacy-response-zoom`) passed all workflow jobs on head `1e60cc443d8810b7e5da5b40a57e787ec602ca0f`.
- Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, committed source archive, diagnostics/reports and artifact uploads all succeeded.
- Build293 combines Build292 OpenRouter strict-privacy routing with assistant-response-only pinch zoom (0.8x–2.4x, double-tap reset per response). This is CI validation only; phone gesture acceptance and a real OpenRouter request remain open.
- PR #18 remains draft/unmerged pending review and device acceptance. Build289/291 encrypted note work remains a sibling branch and is not in this APK.

# NOUS — Current Development Status

> **Canonical checkpoint — December 6, 2026:** Build293 (1.10.280 / versionCode 293) now passes exact-head GitHub Actions run #1438: source verification, Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics and artifact uploads. Phone acceptance and live OpenRouter request verification remain outstanding. PR #18 is still draft and unmerged. Feature branches remain stacked/sibling dependencies, not one combined APK. See [Build293 status](docs/NOUS_STATUS_2026-12-06_BUILD293.md) and [continuation handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD293.md).

**Updated:** December 4, 2026, 18:45 EST  
**Active integration branch:** [Build241 — Secure OpenRouter Unified](https://github.com/rjmjr69/Nous/tree/feature/build241-secure-openrouter-unified)  
**Latest CI:** [Run #838](https://github.com/rjmjr69/Nous/actions/runs/47449222005) — pending; final validator corrections are included.

## Verified parallel build matrix

| Build | Focus | CI | Tests | APK evidence |
|---:|---|---|---:|---|
| 236 | Exact-scope permissions + authenticated backup v4 + transactional restore | #804 passed | 313 / 61 suites | 46,143,474 B |
| 237 | OpenRouter universal endpoint routing + BYOK attestation | #808 passed | 306 / 64 suites | 46,127,090 B |
| 238 | Optional local runtime; Full/Lite variants | #816 passed | 307 Full + 307 Lite | 46,127,466 B Full; 22,051,034 B Lite |
| 239 | OpenRouter account quota intelligence | #827 passed | 316 / 66 suites | 46,143,474 B |
| 240 | Attempted Build239-to-Build236 security port | #829–832 failed at integration gates | No APK/test acceptance | Superseded; not a candidate |
| 241 | Build236 security/backup base + Build237/239 OpenRouter | #838 pending | Pending | Pending |

Successful tests have zero failures, errors and skips. All listed APKs are debug builds; CI success does not establish physical-device acceptance or production signing.

### Verified APK SHA-256
- Build236: `60e1b4dcfeba566a03ec8ca0cc045a25a5a38cb5ff073d646819f652d9738a37`
- Build237: `2690d4f5161db95695753cd0ac1d43bb35ae75a26bbe1c4d943207fd081dafad`
- Build238 Full: `4edd9c49862b404709463cfd6b6b4a388b5f90708a519cbe4cdaa31ced7fc098`
- Build238 Lite: `08c0dfa04afdc0f0fae795a3eb4c5ad591f77f7048ea687f4405bb373dcf0771`
- Build239: `8d28a750d5bcfb60ae85e75ccfb29537884c669aec4adfd782915bfc8dc22950`

## Parallel workstream boundaries
- Build236: secure workspace/backup/restore and exact-scope permissions.
- Build237 + Build239: OpenRouter provider routing and quota protection.
- Build238: optional local runtime and Full/Lite packaging.
- Build241: isolated combined candidate.
- Build240: retained failed experiment only. Its Build239 base lacked Build231 encrypted ResearchWorkspace restore APIs; Build241 uses the correct Build236 base.
- No automatic merging or overwriting of feature branches.

## Next actions
1. Complete Build241 CI run #838.
2. Correct only evidence-backed failures and rerun on Build241.
3. Inspect test XML, APK metadata/hash, source ZIP, CodeQL and Android Lint.
4. After Build241 passes, prepare Build242 to port Build238's optional local-runtime Full/Lite distribution onto the secure OpenRouter line.
5. Keep device acceptance, release signing and merge approval as separate owner gates.

---

## Build236 integration plan prepared — awaiting owner direction

A detailed no-code proposal is saved at docs/superpowers/plans/2026-12-04-build236-integrated-security-backup-capability.md. It recommends a new isolated branch based on Build231, then porting Build233 authenticated backup v4 and transactional restore hardening, Build235 capability planning, and Build230 exact-scope owner grants. It preserves existing branches and keeps capability grants, exact-action approvals and paid-use authorization separate. No Build236 branch or source code has been created.

# NOUS Build History and Parallel Branch Matrix

**Last verified:** December 4, 2026  
**Repository:** https://github.com/rjmjr69/Nous

This file records CI evidence and branch isolation. A green CI run means the source patch, Android build/tests, CodeQL, Lint and artifacts passed as stated; it does not prove real-device behavior, release signing or branch integration.

## Recent authoritative candidates

| Build | Branch | CI run | Result | Scope / note |
|---|---|---:|---|---|
| 226 | feature/build226-openrouter-endpoint-routing | #739 | Full CI pass | OpenRouter endpoint routing; Dropbox APK/source/diagnostics verified |
| 227 | feature/build227-action-provenance-envelope | #613 | Full CI pass | Action provenance envelope |
| 228 | feature/build228-encrypted-research-workspace | #623 | Full CI pass | Keystore-encrypted Research Workspace; device migration/Keystore invalidation pending |
| 230 | feature/build230-permission-necessity | #660 | Full CI pass | Exact-scope capability requirements, host grant callback default-deny; no grant UI/durable grant manager yet |
| 231 | feature/build231-encrypted-workspace-backup-portability | #716 | Full CI pass | Build229 + Build228 baseline, portable workspace v3; 58 suites / 290 tests |
| 233 | feature/build233-portable-research-workspace-backup | #747 | Full CI pass | Build228 baseline, authenticated System Backup v4 and portable workspace codec; 56 suites / 289 tests |
| 234 | feature/build234-capability-explorer | #741 | Full CI pass | Build206 catalog integration and owner-only Capability Explorer UI |
| 235 | feature/build235-capability-aware-task-intake | #753 | Full CI pass | Build227 provenance + Build229 trusted intent + capability planning; 59 suites / 288 tests |

## Earlier verified core branches

| Build | Branch | Latest verified CI | Result |
|---|---|---:|---|
| 209 | feature/build209-openrouter-tool-calling | #429 | Success |
| 210 | feature/build210-backup-restore-reliability | #442 | Success; owner phone test found credential restore defect |
| 211 | feature/build211-restore-keys-pin-autounlock | #448 | Success; owner phone acceptance remains partial |
| 212 | feature/build212-credential-restore-roundtrip | #451 | Success; phone restore acceptance pending |
| 213 | feature/build213-trusted-tool-runtime | #457 | Success |
| 214 | feature/build214-openrouter-chat-tool-loop | #467 | Success |
| 215 | feature/build215-tool-loop-coordinator | #568 | Success |
| 216 | feature/build216-free-only-security-hardening | #578 | Success |
| 217 | feature/build217-notification-owner-session-hardening | #575 | Success; original fork |
| 217 integrated | feature/build217-integrated-from-build216 | #579 | Success; retains Build216 IPv6/Free Only hardening |
| 218 | feature/build218-strict-openrouter-tool-batches | #581 | Success |
| 219 | feature/build219-combined-openrouter-notification-hardening | #584 | Success |
| 220 | feature/build220-restore-navigation-ux | #585 | Success |
| 221 | feature/build221-durable-task-checkpoints | #586 | Success |
| 222 | feature/build222-agent-task-runtime-recovery | #591 | Success |
| 223 | feature/build223-agent-task-orchestration | #594 | Success |
| 224 | feature/build224-durable-agent-jobs | #597 | Success |
| 225 | feature/build225-agent-job-store-integrity | #601 | Success |

## Retained parallel experiments / supersession

- Build230 workspace export/import (run #664) passed CI, but the codec is superseded by Build231/Build233. Retain for history; do not merge.
- Build234 capability-aware task intake (run #671) passed CI, but Build235 is the newer candidate: it includes provenance/intent and defaults unpriced tools to UNKNOWN. Do not merge both.
- Build231 capability-aware task intake has no recorded CI run; superseded by Build234/Build235.
- Build230 encrypted workspace export/import has no recorded CI run or verified artifact; experimental only.
- Build230 adaptive expressive GUI is a design/mockup branch, not production code.
- feature/quality-engineering-roadmap has no recorded CI run; documentation track.
- feature/guest-agent-foundation run #422 passed; historical foundation, later task-runtime work supersedes parts of it.

## Artifact archive

All paths below were verified in Dropbox. These are ZIPs of CI artifacts; each contains a debug APK, source archive or diagnostics as named.

- Build226: /NOUS/Builds/APK/Build226-debug-APK-run739.zip; /NOUS/Builds/Source/Build226-patched-source-run739.zip; /NOUS/Builds/Diagnostics/Build226-diagnostics-run739.zip
- Build230 permission: /NOUS/Builds/APK/Build230-Permission-NOUS-1.10.184-run660.zip; /NOUS/Builds/Source-Archives/Build230-Permission-source-run660.zip; /NOUS/Builds/Diagnostics/Build230-Permission-diagnostics-run660.zip
- Build231: /NOUS/Builds/APK/Build231-debug-APK-run716.zip; /NOUS/Builds/Source/Build231-patched-source-run716.zip; /NOUS/Builds/Diagnostics/Build231-diagnostics-run716.zip
- Build233: /NOUS/Builds/APK/Build233-debug-APK-run747.zip; /NOUS/Builds/Source/Build233-patched-source-run747.zip; /NOUS/Builds/Diagnostics/Build233-diagnostics-run747.zip
- Build234: /NOUS/Builds/APK/Build234-debug-APK-run741.zip; /NOUS/Builds/Source/Build234-patched-source-run741.zip; /NOUS/Builds/Diagnostics/Build234-diagnostics-run741.zip
- Build235: /NOUS/Builds/APK/Build235-debug-APK-run753.zip; /NOUS/Builds/Source/Build235-patched-source-run753.zip; /NOUS/Builds/Diagnostics/Build235-diagnostics-run753.zip

## Important integration boundaries

Build231 and Build233 are not successive builds on the same baseline:
- Build231 includes Build229 trusted-intent/action-provenance work and portable workspace v3.
- Build233 is based on Build228 and adds the authenticated v4 backup envelope and portable workspace codec, but lacks Build229's trusted-intent additions.
- Build235 includes Build227/Build229 plus capability planning, but not Build233's v4 backup or Build230's exact-scope capability grant callback.

Proposed Build236 integration (not started): retain Build231's Build228/Build229 security baseline, port Build233's v4 backup with transactional rollback fixes, add Build235 capability planning and Build230 exact-scope grants. Keep capability grant, exact action approval and paid-use authorization as separate host-enforced checks. This requires an isolated branch and owner-approved integration direction; do not merge existing forks.

## Release and device acceptance

All APKs listed here are CI-generated debug APKs. None is release-signed. Device testing remains outstanding for cross-device Research Workspace export/import, wrong-passphrase/corrupt backup rejection, replacement confirmation, Keystore invalidation, credential restore, task recovery and GUI behavior. Do not call a debug artifact released.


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


## 6 December 2026 — Build294 feature stack and Build285 source-tree port

- Build294 feature stack is consolidated through Build286: PR #20 → #18 → #17 → #14 → #12 merged in dependency order. PR #10 is the remaining parent integration into Build285; exact-head CI #1510 is pending.
- PR #8 Penpot read-only bridge merged to main after PR #15 hardening. Run #43 validated the plugin source and guarded publication; Pages is not enabled.
- PR #7 committed-source migration remains draft. PR #22 ports Build285 compact navigation, OpenRouter capability metadata and Pollinations Quest-only image generation onto that hardened source tree.
- No Android feature line is merged to main yet. Final merge requires PR #7/#22 integration, a clean Full/Lite CI run, and phone acceptance.
- OpenRouter privacy filters are request-level only; account-level Safety Retention must be configured separately by the owner for a zero-retention posture.



## December 6, 2026 — Build295 mainline Work Center and Build299 GUI continuation

- PR #32 merged the stateless Signal Loom Work Center component to `main`. Exact-head run #1618 passed Full and Lite unit tests (590/590 each, 101 suites each), Full/Lite Android Lint, debug APK assembly, metadata, source archive and diagnostics uploads. Physical-device acceptance remains open.
- PR #36 merged a trusted-intent matching positive-control test; it does not change production authorization behavior.
- Mainline app Gradle metadata still reports Build285 (1.10.251 / code 285). Replacement PR #38 targets Build295 metadata (1.10.282 / code 295); exact-head validation is pending. PR #35 is superseded and must not be merged.
- Build297 Pollinations redirect hardening PR #29 passed exact-head push run #1648.
- Build296 selective source-tree integration PR #31: PR run #1651 passed; push run #1650 was in progress at the 5:45 PM EST checkpoint.
- Build298 Work Center navigation PR #34: push run #1656 in progress; GitHub reported `mergeable=false` at checkpoint.
- Build299 Work Center activity polish PR #37: push run #1657 and PR run #1658 in progress on head `39f1e8faa4ed1a0f2bef4239ef1cf9a99f320a0a`.
- Exact current heads, destinations, and remaining gates are maintained in [live status](NOUS_STATUS_2026-12-06_BUILD299.md) and [branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06.md).

## December 6, 2026 — Build300 privacy disclosure and live handoff refresh (approximately 5:55 PM EST)

- Created/verified Build300 PR #39: `feature/build300-openrouter-privacy-disclosure` → Build299; version 1.10.287 / code 300; exact head `e05e319abed12d742508938c01d3a5891750720a`.
- Build300 adds accurate strict/standard OpenRouter privacy copy, test coverage, KDoc clarification, changelog and push CI trigger. It does not change request routing, cost, permissions, network calls, external writes or background behavior.
- Exact-head Build300 PR run #47713044919 and push run #47713039431 were in progress.
- Build299 PR #37 PR run #47713019584 was in progress.
- Build298 PR #34 push run #47712991348 was in progress; latest PR query reported mergeable=true.
- Build296 selective integration PR #31 exact-head PR #47711370504 and push #47711364709 both passed.
- Build295 metadata PR #40 is the latest replacement (v3) based on current main; exact-head PR run #47712827374 was in progress. PRs #38 and #35 are superseded.
- Re-read GitHub README, Start Here, master handoff, project map, universal roadmap, session log, resume order, Build history, provider research and Work Center design/spec. Re-read Dropbox Project Control Center and Dropbox recovery handoff/status. The Dropbox Control Center still contained Build277-era priorities and must be refreshed.
- Updated GitHub entry-point documents and created Build300 status/master handoff. Physical-device acceptance, actual image generation, actual provider attribution, owner account ZDR-only configuration and release signing remain unverified/owner-gated.

## December 6, 2026 — Build298/299 exact-head CI completed; Build301 in progress

- Build298 PR #34 exact-head push run #47712991348 (run #1675) passed source verification, Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive and diagnostics. Diagnostics: Full 590/590 across 100 suites; Lite 590/590 across 100 suites; zero failures/errors. Full APK SHA-256 `2f729e0bffcd7c76e3756188654aba2fb87b68ab0082921188810cbd784eac55`; Lite `8164514501e09f16453c6cbd2198bb42228d2e8685ef1602e2d10adee7ca7d39`. Debug only.
- Build299 PR #37 exact-head PR run #47713019584 (run #1680) passed source verification, Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive and diagnostics. Diagnostics: Full 592/592 across 100 suites; Lite 592/592 across 100 suites; zero failures/errors. Full APK SHA-256 `6c5b367137944061e82068e12f094a9efa49872632f6e1787804eed1fd3cf06a`; Lite `2ce02c00279ad14fd25547f3e1f58f67dcd8ece1c73539ffc020e57ee9473e6c`. Debug only.
- Build300 PR #39 passed exact-head PR #47713044919 and push #47713039431; Full/Lite 594/594 each across 100 suites, zero failures/errors/skips, Lint, APK assembly, source archive, metadata and diagnostics. Full SHA-256 `5b5574598731cd9fd49a990804472f2ce72f41ecec6c239f49bb577e050a9e15`; Lite `f23f5e5393b879f3801a8cdecde60a86e7c56f9313eac327df5504687e90d0a8`.
- Build295 metadata PR #40 exact-head PR #47712827374 passed all workflow steps.
- Build301 PR #41 exact head `ab37d27251fac0909c582eaa6cc35709aa4fe341`; push #47713572635 and PR #47713578141 were still in progress at the 6:05 PM EST checkpoint.
- PR #7 source migration remains 202 ahead / 34 behind main, 325 changed files, diverged and mergeable=false. Do not merge or force-push as-is.
- See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md) for the authoritative current PR matrix and owner gates.


## Build301 PR-event validation milestone — December 6, 2026, approximately 6:15 PM EST

Build301 exact-head pull-request run #47713578141 (run #1688) **passed**:
- Full unit tests: 596/596 across 101 suites; zero failures/errors.
- Lite unit tests: 596/596 across 101 suites; zero failures/errors.
- Full/Lite Android Lint passed.
- Full/Lite debug APK assembly passed.
- APK metadata, source archive, diagnostics, test/lint reports and artifact uploads passed.
- Source verification reports versionName 1.10.288 / versionCode 301 and 138 source files.
- Full debug APK SHA-256: `514b781d0e18cd3515cab4a024e2c238b57558be308328ecd47cb41de9d450aa`.
- Lite debug APK SHA-256: `0db085b72f9855c68f1dfba76fb79ed43c100ef3e8d52de592ac0e6e745af4db`.
- Debug builds only; not release-signed.

Build301 push run #47713572635 was still in progress at this checkpoint. Do not mark the complete Build301 workflow matrix green until that push run also succeeds.


## Build301 complete exact-head CI milestone — December 6, 2026, approximately 6:20 PM EST

Both Build301 workflow events now passed on exact head `ab37d27251fac0909c582eaa6cc35709aa4fe341`:
- PR run #47713578141 (run #1688): success.
- Push run #47713572635 (run #1687): success.
- Each run passed source verification, Full/Lite unit tests, Full/Lite Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics/test/lint reports and artifact uploads.
- Each run: Full 596/596 tests across 101 suites; Lite 596/596 across 101 suites; zero failures/errors.
- PR run #1688 Full APK SHA-256 `514b781d0e18cd3515cab4a024e2c238b57558be308328ecd47cb41de9d450aa`; Lite `0db085b72f9855c68f1dfba76fb79ed43c100ef3e8d52de592ac0e6e745af4db`.
- Push run #1687 Full APK SHA-256 `a7e11a651850e92cf9c6fb94445800dfa8c0000a4a3f525338511825b4fb92eb`; Lite `3ae5143066ba5774915269bb4c0e0261b057ea6eabeacd5397db4ec0d57c8507`.
- Both sets are debug APKs, not release-signed. Artifacts are present on GitHub Actions and have not been uploaded to Dropbox in this session.

Official OpenRouter API reference for listing model endpoints explicitly documents Bearer authentication for `GET /api/v1/models/:author/:slug/endpoints`. Therefore the Build301 fix preserves the Authorization header but disables redirect following, rather than removing required authentication. Reference: https://openrouter.ai/docs/api/api-reference/endpoints/list-endpoints.


## December 6, 2026 — Build302 OpenRouter endpoint health intelligence

- Created Build302 PR #42: feature/build302-openrouter-endpoint-health-intelligence → Build301; version 1.10.289 / code 302; current head 4b3f30a7156a48d32413677baee5394ad4064262.
- Added optional OpenRouter provider status, uptime (5m/30m/1d), latency p50/p75/p90/p99 and throughput p50/p75/p90/p99 to endpoint catalog parsing and cache persistence/restore.
- Added defensive metric parsing and tests confirming health metadata does not alter verified-free endpoint eligibility.
- Health is informational only; no route ranking, selection, fallback, price policy, permissions, paid calls, external writes or background behavior changed.
- Exact-head push run #47714720766 pending and PR run #47714725780 queued after correction of Build302 push/PR workflow branch filters.
- Official OpenRouter endpoint-list docs show the health fields and bearer authentication: https://openrouter.ai/docs/api/api-reference/endpoints/list-endpoints.
- Build301 PR #41 fully passed push #47713572635 and PR #47713578141, each 596 Full + 596 Lite tests across 101 suites, Lint, debug APK assembly, source archive and diagnostics. Debug only; artifacts remain on GitHub Actions and are not Dropbox-backed or phone-tested.
- Updated README, Start Here, master handoff, project map, Universal Assistant Roadmap, completion roadmap, provider research, Build302 status/master handoff/branch inventory/resume order, and Dropbox Project Control Center.


## December 6, 2026 — Build303 Model Manager endpoint health UI

- Created Build303 PR #43: feature/build303-openrouter-endpoint-health-ui → Build302; version 1.10.290 / code 303; exact head aa651b8cc60536d56ac2e042e5f936d1f4757d2d.
- Model Manager now displays a provider health snapshot below the OpenRouter catalog summary: raw status code, 30-minute uptime, p50 latency and p50 throughput; up to four endpoint rows; explicit unavailable/stale messaging.
- Added pure presentation helper and tests proving raw status codes are not interpreted and missing metrics are not labeled healthy.
- Health remains informational; no routing order, Free Only, price, tool eligibility, fallback, permissions, network calls, background tasks, paid API use or external writes changed.
- Build303 push #47715066618 and PR #47715079160 in progress.
- Build302 endpoint health data PR #42 push #47714720766 and PR #47714725780 in progress.
- Build301 PR #41 fully passed both exact-head CI events: 596 Full + 596 Lite tests across 101 suites each, Lint, debug APK assembly, source verification, metadata, source archive and diagnostics.
- Updated README, Start Here, master handoff, project map, Universal Assistant Roadmap, completion roadmap, provider research and new Build303 status/master handoff/branch inventory/resume order. Dropbox Project Control Center refreshed through Build302; Build303 update pending next Paper revision.


## Build302 PR-event validation milestone — December 6, 2026, approximately 6:35 PM EST

Build302 exact-head PR run #47714725780 (run #1692) **passed**:
- Full unit tests: 598/598 across 101 suites; zero failures/errors.
- Lite unit tests: 598/598 across 101 suites; zero failures/errors.
- Full/Lite Android Lint passed.
- Full/Lite debug APK assembly passed.
- Source verification, APK metadata, committed source archive, diagnostics, test/lint reports and artifact uploads passed.
- Version metadata: 1.10.289 / code 302.
- Full APK SHA-256: `2a6648620b0f28b3ff1d77d2ead5a378e3b70cbadc7523f47b14a6f3530d3cdf`.
- Lite APK SHA-256: `5239dd9aeb38e2c96329c551620a616fdc0c5bb843c85ebab2793781583b481b`.
- Debug only; not release-signed.

Build302 push run #47714720766 remains in progress.

## Build303 head / CI refresh — December 6, 2026, approximately 6:35 PM EST

After adding Robolectric persistence coverage for health metadata round-trip and legacy cached endpoint records without a health object, Build303 PR #43 advanced to exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`.
- push run #47715399345 (run #1696) in progress;
- PR run #47715405341 (run #1697) in progress.
The prior Build303 runs on the older head were superseded by this exact-head validation. The new persistence tests are part of the current PR diff.


## Build302 complete exact-head CI milestone — December 6, 2026, approximately 6:40 PM EST

Both Build302 workflow events passed on exact head `4b3f30a7156a48d32413677baee5394ad4064262`:
- PR run #47714725780 / #1692: success.
- Push run #47714720766 / #1691: success.
- Each passed source verification, Full/Lite tests, Full/Lite Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics/test/lint reports and artifact uploads.
- Each run: Full 598/598 across 101 suites; Lite 598/598 across 101 suites; zero failures/errors.
- PR run #1692 Full APK SHA-256 `2a6648620b0f28b3ff1d77d2ead5a378e3b70cbadc7523f47b14a6f3530d3cdf`; Lite `5239dd9aeb38e2c96329c551620a616fdc0c5bb843c85ebab2793781583b481b`.
- Push run #1691 Full APK SHA-256 `74802b92a66a21cc55e183f0fbf845e8dc8727af969b74919c619b91f8a5566b`; Lite `ee6648c7b8b400dd2ae21892846cd770d8e860266682fea58cd49957aeddd121`.
- Debug APKs only; not release-signed. GitHub Actions artifacts have not been copied to Dropbox or physically installed.

Build303 current head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1` is validating with added Robolectric cache persistence and legacy-cache tests. Push #47715399345 and PR #47715405341 are in progress.


## Mainline integration candidate — PR #44 (December 6, 2026)

A clean branch based on current main was created: `integration/build303-mainline-port-v2`, PR #44. Base `38fcb8d01fdf27aa9b75ff1f44deccf7bbba0678`; head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`; 24 commits ahead / 0 behind at creation; 24 changed files, 889 additions, 43 deletions; app version 1.10.290 / code 303. GitHub reports mergeable=true. PR run #47716339061 / #1698 is in progress; no push-event run returned at latest query.

This branch selectively ports Build296 Welcome Workspace, Build298 dedicated Work Center navigation, Build299 Work Center activity polish, Build300 privacy disclosure, Build301 authenticated endpoint redirect rejection, Build302 endpoint health/cache support and Build303 Model Manager health UI. It does not merge the divergent historical feature stack wholesale. The current main already had the Work Center component from PR #32 but not MainActivity navigation integration.

See [mainline integration status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [integration handoff](NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md). Exact-head validation of PR #44 is mandatory; green feature-stack runs do not validate this clean integration result. Keep PR draft/open pending owner review and physical-device acceptance.


## Build303 complete exact-head CI milestone — December 6, 2026, approximately 6:50 PM EST

Both Build303 workflow events passed on exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`:
- PR run #47715405341 / #1697: success.
- Push run #47715399345 / #1696: success.
- Each passed source verification, Full/Lite unit tests, Full/Lite Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics/test/lint reports and artifact uploads.
- Each run: Full 602/602 across 103 suites; Lite 602/602 across 103 suites; zero failures/errors.
- Push run #1696 Full APK SHA-256 `bfa0a44471afe19235ead7a95d2bd07a674fe8e74aafd407e95911470b437576`; Lite `2390ecc8e84f80f2b0ffd7b011fb1fc644bc00ddf621dfb1c5cc5b7f62587c5e`.
- PR run #1697 Full APK SHA-256 `dfd1d0204f8adaf2f637653b231525a526b7304fa28adbd77d1089995007fb01`; Lite `36854d91010c313d0a66bb91c34331fb67d5e2df750ac2b76a26b57f9614b1aa`.
- Debug APKs only; not release-signed.

## Mainline integration PR #44 validation

Clean main-based PR #44 is now the integration candidate. Exact head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`, 24 commits ahead / 0 behind at creation, 24 changed files. PR run #47716339061 / #1698 remains in progress. Feature-stack CI does not validate this integration result.


## December 10, 2026 — Build319 through Build321

- Build319 PR #70: owner provenance acknowledgement, multi-source descriptor preservation, bounded provenance/observation lineage with task-lifetime overflow latches, summary lineage inheritance, and crash/cancellation/reopen tests. Exact-head PR CI #2171 passed. Draft/unmerged.
- Build320 PR #72: owner-enabled OpenRouter strict privacy is applied to actual serialized requests using `provider.zdr=true` and `data_collection=deny`, while preserving Free Only allowlists, zero-price caps and Fastest sort. Code-bearing head `46c679d91c72721f31a9bae97a6daf6532476ec5` passed exact-head PR CI #2173. Two subsequent commits were documentation-only; latest PR run #2175 was cancelled. Draft/unmerged.
- Build321 PR #74: actual Android app process-death recovery test using a debug-only isolated service, SecureKeyVault-encrypted DataStore journal and AndroidX instrumentation. Exact-head regular PR CI #2185 and emulator process-death workflow #3 are in progress; push #2184 and emulator workflow #2 are also in progress. No green result or APK claimed.
- Duplicate Build319 PR #73 was closed without merge; canonical Build319 remains PR #70.
- Main remains Build305 / 1.10.292 / code305. No merge, signing, distribution or device acceptance.


## Build321 — host-controlled Android process-death verification

PR #74 / `security/build321-android-process-death-recovery-test`, version 1.10.308 / code321, is based on Build320 PR #72. The first instrumentation approach was discarded because Android instrumentation runs in the target app process and would be killed by force-stop. The final harness is host-controlled: GitHub Actions starts a debug-only DUMP-protected service through adb shell, reads metadata-only results via run-as, force-stops the app package externally, verifies the isolated process exits, starts a fresh process and confirms the encrypted DataStore journal blocks replay while preserving DISPATCH_STARTED in owner review and a side-effect counter of one. Latest exact-head regular PR CI #2210 and emulator PR workflow #27 are in progress; push #2209 and emulator workflow #26 are also in progress. Earlier instrumentation attempts were cancelled. Main remains Build305; no merge, signing, distribution or device acceptance.

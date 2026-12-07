> **NOUS mainline checkpoint — December 7, 2026:** Build303 integration #46, OpenRouter routing #47, provider attribution #49, Pollinations HTTP security #50, Build304 owner privacy #52 and Build305 encrypted action journal #54 are merged. Main version 1.10.292 / code 305. Build306 PR #55 targets main at version 1.10.293 / code 306. Initial CI #1951/#1952 found a scope-less async test compile issue, fixed in commit 4b9ef813a857f82d60941af5f926b86060719c03; fresh push #1953 and PR #1954 are running. PR #48 prior CI #1950 passed; this documentation refresh requires fresh CI. No automatic retry or at-most-once remote guarantee is claimed.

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

# NOUS Mainline Integration Status — December 6, 2026

**Current integration PR:** https://github.com/rjmjr69/Nous/pull/44  
**Branch:** integration/build303-mainline-port-v2  
**Base:** main at 38fcb8d01fdf27aa9b75ff1f44deccf7bbba0678  
**Head:** 81fad346e25406e98d1397c1bc9ef406b5ec5ee1  
**App version:** 1.10.290 / versionCode 303  
**PR state:** draft/open, mergeable=true  
**Diff:** 24 files, 889 additions, 43 deletions  
**Git ancestry at creation:** 24 commits ahead, 0 behind  
**CI:** PR run #47716339061 / #1698 in progress. No push-event run returned at the latest query.

## Why this branch exists

The feature stack Build296–303 is internally validated, but its historical ancestry is substantially divergent from current main. Build301 compared 305 ahead / 236 behind; Build296 selective integration compared 293 ahead / 135 behind. A green feature-stack PR is not automatically a safe mainline merge.

The current main already has the committed Android source tree and the Build295 Signal Loom Work Center component (PR #32). However, MainActivity on main did not yet wire the Work Center as a dedicated navigation destination or include the current Welcome Workspace. PR #44 selectively ports the required changes onto a fresh main-based branch.

## What PR #44 ports

- Build296 Welcome Workspace.
- Build298 Work Center as an adaptive overflow destination, plus host-state refresh and navigation policy.
- Build299 readable activity labels, attention states, recognizable icons and real update timestamps.
- Build300 strict-privacy disclosure: request-level ZDR and data-collection denial, unverified account-level ZDR-only/Safety Retention, external tools and provider-documented exceptions.
- Build301 endpoint-catalog redirect rejection. Main already had redirect rejection on the model catalog; the test-facing visibility is adjusted without changing that policy.
- Build302 endpoint health parsing, persistence, legacy cache compatibility and metric validation.
- Build303 Model Manager health snapshot with literal status-code display and unavailable/stale state.
- Navigation, Work Center, redirect, endpoint health, persistence and presentation regression tests.
- Build296–303 changelogs, version metadata 1.10.290/code303 and CI branch filters.

## Exclusions / safety

- No wholesale MainActivity replacement; only selected feature sections were ported.
- No automatic provider ranking or route-order changes from health metrics.
- No change to Free Only, zero-price verification, paid-provider authorization, fallback policy, tool capability or privacy request behavior.
- No new permissions, provider endpoints, external writes or background execution.
- No release signing or publication.
- Historical PRs #7, #11, #13, #16, #31, #34, #37, #39, #41, #42 and #43 remain intact.

## Validation status

PR #44 exact head #81fad... has PR run #47716339061 in progress. It must pass:
- source verification;
- Full and Lite unit tests;
- Full and Lite Android Lint;
- Full and Lite debug APK assembly;
- APK metadata/version verification;
- source archive, diagnostics, test/lint reports and artifact upload.

Passing feature-branch CI does not validate the selective mainline result. Physical-device acceptance remains separate.

## Next actions

1. Monitor PR run #47716339061; investigate any integration-only failure against current main.
2. Verify Build302/303 stacked PR exact-head runs separately.
3. Review PR #44 diff for omissions and ensure no mainline source behavior was overwritten.
4. If CI passes, keep PR draft/open for owner review; do not merge without explicit owner approval.
5. Test the Work Center and Model Manager on a physical phone: 320/360/393 dp, large text, TalkBack, guest isolation, owner approvals, response-only zoom and provider-health missing/stale states.
6. Continue provider intelligence, agent/security, Pollinations, backup/restore and Penpot work independently.

## Resume

Start with this file, then read NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md and the Build303 status/handoff. Confirm exact PR head and final workflow result before acting.


## Feature-stack validation completed — December 6, 2026, approximately 6:50 PM EST

Build303 PR #43 passed both exact-head events on c7c9f1d28e2f352bf66a0fefd69092410e9936f1: push #47715399345 / #1696 and PR #47715405341 / #1697. Each passed 602 Full and 602 Lite tests across 103 suites, zero failures/errors, Full/Lite Lint, debug APK assembly, source verification, metadata, source archive, diagnostics and artifact uploads.

Build302 PR #42 passed both exact-head events on 4b3f30a7156a48d32413677baee5394ad4064262: push #47714720766 / #1691 and PR #47714725780 / #1692. Each passed 598 Full and 598 Lite tests across 101 suites, zero failures/errors, Lint and APK assembly.

Build301 PR #41 passed both exact-head events on ab37d27251fac0909c582eaa6cc35709aa4fe341: push #47713572635 / #1687 and PR #47713578141 / #1688. Each passed 596 Full and 596 Lite tests across 101 suites, zero failures/errors, Lint and APK assembly.

These feature-stack results are source-level validation only. Clean mainline integration PR #44 still requires its own exact-head CI; PR run #47716339061 / #1698 is in progress.

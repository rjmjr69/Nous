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

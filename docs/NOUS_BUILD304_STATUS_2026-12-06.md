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

> **Agent execution checkpoint — December 6, 2026, 9:22 PM EST:** PR #53 is a new test-first security workstream, branch `security/agent-verified-step-progress-checkpoint`, stacked on PR #46 v3. It adds a regression test requiring the encrypted checkpoint to record each verified step before the next step starts. Exact-head push run #1821 is in progress; implementation has not yet been added, so the gap is not fixed. See `docs/NOUS_AGENT_PROGRESS_CHECKPOINT_REVIEW_2026-12-06.md` and the updated Agent Execution Design. Recovery remains owner-review-only with no automatic resume. Durable idempotency for non-idempotent actions remains a prerequisite before external writes or autonomous retries.
> PR #52 Build304 passed both exact-head runs #1779/#1780; PR #46 current head passed #1776. PR #50 current head includes HTTP redirect and image path-encoding tests; exact-head run #1813 is in progress. Main remains Build285; no merge or release signing.

---

# Build304 — live status and continuation handoff

**Date:** December 6, 2026, 9:04 PM EST  
**Repository:** https://github.com/rjmjr69/Nous  
**PR:** https://github.com/rjmjr69/Nous/pull/52  
**Branch:** security/build304-workcenter-owner-session-redaction-v2  
**Base:** integration/build303-mainline-port-v3 at cd281ce1923e9dec46abe01514592a742b4f985b  
**Version:** 1.10.291 / versionCode 304  
**Current head:** 2312f506de0438b5de5442f3a1aca5e9f4a91e35

## Security finding

The Work Center host clears cached task/job/note state in a LaunchedEffect after owner lock or guest activation. The navigation gate prevents normal guest navigation, but an asynchronous cleanup effect is not a sufficient privacy boundary for a screen that renders owner task titles, summaries, approvals, notes and recent activity.

## Implemented

- Added pure SignalLoomWorkCenterPolicy.forOwnerSession(snapshot, ownerUnlocked, guestMode).
- The policy returns an empty default snapshot unless ownerUnlocked is true and guestMode is false.
- Applied the policy synchronously around the snapshot passed into SignalLoomWorkCenter.
- The guard hides active task counts, pending approvals, private-note counts, recent activity titles/details, provider/model attribution and routing mode.
- An unlocked non-guest owner retains the complete snapshot.
- Added tests for guest mode, locked owner mode and normal owner visibility.
- Updated Android version metadata to 1.10.291 / versionCode 304.
- Added AetherAI/BUILD304_CHANGELOG.md.
- Added the integration-base workflow trigger so the stacked PR can be validated.

## Exact CI status

- PR #46 current head cd281ce1923e9dec46abe01514592a742b4f985b: PR workflow #1776 is in progress. Its previous source head 451c5864c60984330c3cf6781daaeeef58032ddc passed #1726/#1727, but those runs do not validate the workflow-trigger follow-up.
- PR #52 current head 2312f506de0438b5de5442f3a1aca5e9f4a91e35: push run #1779 and PR run #1780 are in progress.
- Earlier PR #51 was closed as superseded after its branch diverged from the updated PR #46 base. Its run #1774 was cancelled. Do not merge #51.
- PR #47 run #1725, PR #49 run #1731, PR #50 run #1732 passed their exact-head PR workflows.
- PR #48 documentation branch run #1773 passed its prior head; the current follow-up changes are documentation-only.

## Required next verification

1. Wait for both PR #52 runs and PR #46 run #1776; inspect Full/Lite tests, lint, APK assembly, metadata, source archive and diagnostics.
2. Review the final PR #52 diff against the latest PR #46 base; do not accept a branch that is behind or has conflicts.
3. On a physical phone, keep Work Center open, lock the owner session, activate guest mode, and confirm all owner-scoped values disappear immediately.
4. Re-enter the owner session and confirm owner data appears only after the owner is authenticated.
5. Repeat with pending approvals, private notes and recent activity populated; inspect TalkBack announcements and compact layout.
6. Do not treat CI as device acceptance.

## Scope and safeguards

No new permissions, provider requests, paid API use, external writes or background execution. Existing guest navigation restrictions and state clearing remain defense in depth. This PR is stacked on PR #46 and does not change main until the owner reviews and approves the integration. No release signing or merge authorization is implied.

> **NOUS mainline checkpoint — December 7, 2026:** Merged to main: #46 Build303 integration, #47 OpenRouter Fastest routing, #49 actual serving-provider attribution, #50 credential-safe Pollinations HTTP, #52 Build304 owner-session privacy and verified-step checkpoints. Build305 PR #54 now targets main at version 1.10.292 / code 305; encrypted DataStore idempotency journal is implemented, registry dispatch integration remains pending. Exact-head PR CI #1938 is running. Keep automatic retries, external-write expansion, release signing and distribution disabled until the corresponding safety gates pass.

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

## Live pull-request register — December 6, 2026, 9:24 PM EST

| PR | Branch → base | Head / compare | Exact-head CI | Status |
|---|---|---|---|---|
| [#46](https://github.com/rjmjr69/Nous/pull/46) | integration/build303-mainline-port-v3 → main | cd281ce; 29 ahead / 0 behind; 25 files | PR #1776 passed | Draft; integration candidate |
| [#47](https://github.com/rjmjr69/Nous/pull/47) | fix/openrouter-fastest-routing-policy → main | ec54ea0 | PR #1725 passed | Draft |
| [#48](https://github.com/rjmjr69/Nous/pull/48) | docs/2026-12-06-live-sync-build303-pr44-research → main | 24 files; 0 behind; documentation-only | Prior head #1773 passed; later commits docs-only | Draft; squash merge recommended |
| [#49](https://github.com/rjmjr69/Nous/pull/49) | feature/openrouter-selected-provider-attribution → main | 1911e50 | PR #1731 passed | Draft |
| [#50](https://github.com/rjmjr69/Nous/pull/50) | security/credential-safe-http-client-policy → main | 4853a56; 14 ahead / 0 behind; 8 files | PR #1874 pending; prior #1813 passed | Draft; HTTP redirect, prompt path and safe error diagnostics |
| [#52](https://github.com/rjmjr69/Nous/pull/52) | security/build304-workcenter-owner-session-redaction-v2 → PR #46 branch | 6f99fbe; 8 ahead / 0 behind; 8 files | Combined head push #1861 and PR #1862 in progress; prior #1779/#1780 were Work Center-only | Draft; combined Build304 candidate |
| [#53](https://github.com/rjmjr69/Nous/pull/53) | security/agent-verified-step-progress-checkpoint → PR #46 branch | 534e2cd; 3 ahead / 0 behind; 3 files | Push #1828 and PR #1829 passed; test-only #1821 failed as expected | Draft; standalone fix ported into #52; close after combined CI |

**Closed/superseded:** PR #51 is closed; do not merge. PR #44 v2, PR #45 and PR #29 are closed/superseded; #44/#45 are replaced by #46 and #29 by #50. PR #51 is closed/superseded by #52. All active PRs remain draft/open; no merge or release signing is authorized.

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

# NOUS Branch Inventory — December 6, 2026 — Build303

Live status: NOUS_STATUS_2026-12-06_BUILD303.md

## Current GUI / provider stack

| PR | Branch | Base | Scope | Exact-head CI |
|---|---|---|---|---|
| #43 | feature/build303-openrouter-endpoint-health-ui | Build302 | Model Manager endpoint health display; version 1.10.290 / code 303 | Push #47715399345 and PR #47715405341 in progress |
| #42 | feature/build302-openrouter-endpoint-health-intelligence | Build301 | Parse/persist endpoint health metadata; version 1.10.289 / code 302 | Push #47714720766 in progress; PR #47714725780 passed |
| #41 | feature/build301-openrouter-credential-redirect-hardening | Build300 | Disable redirects for authenticated OpenRouter catalog clients | Push #47713572635 and PR #47713578141 passed |
| #39 | feature/build300-openrouter-privacy-disclosure | Build299 | ZDR/Safety Retention/external-tool disclosure | PR #47713044919 and push #47713039431 passed |
| #37 | feature/build299-work-center-activity-polish | Build298 | Work Center statuses, icons, attention and timestamps | PR #47713019584 passed |
| #34 | feature/build298-work-center-navigation | Build297 | Work Center navigation/live host state | Push #47712991348 passed |
| #29 | feature/build297-pollinations-redirect-hardening | Build296 | Pollinations credential redirect hardening | Push #1648 passed; device test pending |
| #31 | feature/build296-work-center-and-welcome-mainline | integration branch | Selective Work Center + Welcome integration | PR #47711370504 and push #47711364709 passed |

## Mainline / metadata

- PR #32 merged Work Center component; run #1618 passed 590 Full/Lite tests each, Lint and debug APK.
- PR #36 merged trusted-intent positive-control test.
- PR #40 release/build295-version-alignment-v3; version 1.10.282 / code 295; PR #47712827374 passed, draft/open.

## Owner approval / private notes / zoom

- PR #16 Build291 head 4f60dedc2f48438818e63bc7cb0a84f90f46c60d; push #1381 passed; 23 ahead/0 behind; mergeable=true.
- PR #13 Build289 head 5fe8e441db6e19b20758e86083784ef9ec736c1f; push #1364 passed; 24 ahead/1 behind; mergeable=false.
- PR #11 Build287 response-only zoom head 14359c58520975159155817e57e1044da5fb5744; push #1352 passed; 20 ahead/14 behind; mergeable=false.

## Source migration

PR #7 migration/build280-source-tree-ci, head de31c677a63b65e6affede07db4719a59d842b37, old exact-head runs #1531/#1532 passed. Compare against main: 202 ahead / 34 behind, 325 files, mergeable=false. Do not merge or force-push wholesale. See NOUS_PR7_SOURCE_MIGRATION_REVIEW_DISPOSITION_2026-12-06.md.

## Superseded

- PR #38 and #35 Build295 metadata are superseded by #40.
- PR #28 initial Build296 welcome variant conflicts with response-only zoom; do not merge as-is.

Mergeability is not validation or authorization. Preserve Free Only, owner/guest isolation, response-only zoom, Quest-only image generation, privacy and credential redirect hardening.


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


## Merge sequencing and overlap review

- **PR #46 first** establishes the Build303 integration base. It has passed current-head PR CI #1776 and is 29 ahead / 0 behind main.
- **PR #52 and PR #53 are stacked on PR #46**, not on main. Their Work Center/Build304 and agent-checkpoint changes are otherwise independent. Both currently also change `.github/workflows/build.yml` for their own push filters. If one is integrated before the other, synchronize the remaining branch's workflow file so both branch filters are preserved, then rerun its exact-head PR CI. Do not merge either directly to main before PR #46.
- **PR #47 and PR #49 both modify `OpenAiCompatibleProvider.kt`**. Their goals are complementary (latency sort vs actual selected-provider metadata), but merge/rebase them sequentially and rerun CI on the second after the first is integrated. Preserve both changes; do not overwrite one with the other.
- **PR #50** is an independent Pollinations HTTP security/request-construction branch based on main. It does not overlap PR #46's current file set; exact-head PR run #1813 passed.
- **PR #48** is documentation-only and should be squash-merged if approved; it has many incremental documentation commits but 24 changed files and is 0 behind main.
- **Do not merge:** PR #44 v2 is stale, PR #45 GUI precursor is included in #46, PR #29 is unsafe/replaced by #50, and PR #51 is closed/superseded.

No active PR is authorized to merge by this sequencing note. Keep all active PRs draft until the owner explicitly approves integration.

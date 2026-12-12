# NOUS Live Status — December 6, 2026 — Build301

**Repository:** https://github.com/rjmjr69/Nous  
**Latest feature frontier:** Build301 — OpenRouter credential redirect hardening  
**Build301:** versionName 1.10.288 / versionCode 301  
**PR #41:** https://github.com/rjmjr69/Nous/pull/41  
**Branch:** `feature/build301-openrouter-credential-redirect-hardening`  
**Exact head:** `ab37d27251fac0909c582eaa6cc35709aa4fe341`  
**Base:** Build300 `feature/build300-openrouter-privacy-disclosure`, exact base `e05e319abed12d742508938c01d3a5891750720a`  
**Checkpoint:** December 6, 2026, approximately 6:05 PM EST.

## Executive status

Build301 hardens the two remaining authenticated OpenRouter catalog clients that were still using OkHttp's default redirect-following behavior:
- model catalog `/api/v1/models/user`;
- per-model provider endpoint catalog `/api/v1/models/{author}/{slug}/endpoints`.

Both now set `followRedirects(false)` and `followSslRedirects(false)`. Existing timeout budgets and endpoint URLs are unchanged. Unexpected 3xx responses remain unsuccessful and flow through existing error handling. Tests assert both flags on both actual clients.

PR #41 is draft/open and latest query reports mergeable=true. Exact-head CI:
- push run #47713572635 — in progress;
- pull-request run #47713578141 — in progress.

No Build301 pass is claimed yet.

## Verified completed milestones

### Build300 — PR #39
- Version 1.10.287 / code 300.
- Exact head `e05e319abed12d742508938c01d3a5891750720a`.
- PR run #47713044919 and push run #47713039431 both passed.
- Full tests: 594 / 594, 100 suites, zero failures/errors/skips.
- Lite tests: 594 / 594, 100 suites, zero failures/errors/skips.
- Full/Lite Android Lint passed.
- Full/Lite debug APK assembly passed.
- Source archive, APK metadata, diagnostics, test/lint reports and artifacts uploaded.
- Full APK SHA-256: `5b5574598731cd9fd49a990804472f2ce72f41ecec6c239f49bb577e050a9e15`.
- Lite APK SHA-256: `f23f5e5393b879f3801a8cdecde60a86e7c56f9313eac327df5504687e90d0a8`.
- Debug artifacts only; not release-signed.
- Physical-device acceptance remains outstanding.

### Build295 mainline version metadata — PR #40
- Latest replacement branch: `release/build295-version-alignment-v3`.
- VersionName 1.10.282 / code 295.
- Exact-head PR run #47712827374 (run #1666) passed source verification, Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive and diagnostics.
- PR #40 remains draft/open; no merge claimed.
- PRs #38 and #35 are superseded. Do not merge them.

### Build296 selective source-tree integration — PR #31
- Exact-head PR run #47711370504 and push run #47711364709 both passed.
- Branch: `feature/build296-work-center-and-welcome-mainline`.
- Draft/open; integration strategy still requires review against the GUI feature chain and phone acceptance.

### Earlier GUI chain
- Build297 PR #29 Pollinations redirect hardening passed run #1648; physical-device image generation remains unverified.
- Build298 PR #34 exact-head push run #47712991348 (run #1675) passed. Full 590/590 and Lite 590/590 across 100 suites each; Lint and debug APKs passed. Full SHA-256 `2f729e0bffcd7c76e3756188654aba2fb87b68ab0082921188810cbd784eac55`; Lite `8164514501e09f16453c6cbd2198bb42228d2e8685ef1602e2d10adee7ca7d39`. Debug only.
- Build299 PR #37 exact-head PR run #47713019584 (run #1680) passed. Full 592/592 and Lite 592/592 across 100 suites each; Lint and debug APKs passed. Full SHA-256 `6c5b367137944061e82068e12f094a9efa49872632f6e1787804eed1fd3cf06a`; Lite `2ce02c00279ad14fd25547f3e1f58f67dcd8ece1c73539ffc020e57ee9473e6c`. Debug only.
- Build300 PR #39 passed as above.

## Active PR / build matrix

| PR | Build / branch | Base | Exact-head evidence | State / next gate |
|---|---|---|---|---|
| #41 | Build301 OpenRouter credential redirect hardening — `feature/build301-openrouter-credential-redirect-hardening` | Build300 branch | push #47713572635 and PR #47713578141 in progress; head `ab37d27251fac0909c582eaa6cc35709aa4fe341` | Draft/open; validate tests, Lint, APKs and complete stacked diff |
| #40 | Build295 metadata — `release/build295-version-alignment-v3` | `main` | PR #47712827374 passed | Draft/open; review/owner merge gate |
| #39 | Build300 privacy disclosure — `feature/build300-openrouter-privacy-disclosure` | Build299 branch | PR #47713044919 and push #47713039431 passed | Draft/open; review/merge and phone acceptance |
| #37 | Build299 Work Center polish — `feature/build299-work-center-activity-polish` | Build298 branch | PR #47713019584 in progress | Draft/open; verify exact-head result |
| #34 | Build298 Work Center navigation — `feature/build298-work-center-navigation` | Build297 branch | push #47712991348 in progress | Draft/open; verify exact-head result |
| #31 | Build296 selective Work Center + Welcome integration — `feature/build296-work-center-and-welcome-mainline` | integration branch | PR #47711370504 and push #47711364709 passed | Draft/open; compare source-tree integration path |
| #29 | Build297 Pollinations redirect hardening — `feature/build297-pollinations-redirect-hardening` | Build296 branch | push #1648 passed | Draft/open; device image generation check |
| #38 | Build295 metadata v2 | `main` | superseded by #40 | Do not merge |
| #35 | Build295 metadata v1 | stale main | superseded | Do not merge |

Latest GitHub query reports #41, #40, #39, #37, #34 and #31 mergeable=true. Mergeability is not validation or permission to merge.

## Build301 security review

The source audit found:
- `OpenRouterFreeQuotaManager` already disables both redirect types for authenticated `/api/v1/key` quota/spend requests.
- `OpenAiCompatibleProvider` already disables both redirect types for chat-completion requests.
- `OpenRouterModelCatalog` did not disable redirects while attaching Authorization to the user catalog request.
- `OpenRouterEndpointCatalog` did not disable redirects while attaching Authorization to the endpoint catalog request.

Build301 closes those two remaining gaps. Regression test file:
`AetherAI/app/src/test/java/com/aetherai/app/data/OpenRouterCredentialRedirectPolicyTest.kt`.

No change to provider identity, API key scope, pricing, model eligibility, Free Only, fallback order, strict privacy, Android permissions, external writes, background execution or paid API behavior.

## Source migration / PR #7 review

Detailed review disposition: [NOUS_PR7_SOURCE_MIGRATION_REVIEW_DISPOSITION_2026-12-06.md](NOUS_PR7_SOURCE_MIGRATION_REVIEW_DISPOSITION_2026-12-06.md).

PR #7 (`migration/build280-source-tree-ci`) is not safe to merge as-is:
- exact head `de31c677a63b65e6affede07db4719a59d842b37`;
- its exact-head push #1531 and PR #1532 passed;
- GitHub compare against current main reports **202 commits ahead / 34 behind**, status diverged, mergeable=false;
- diff contains 325 changed files and an old Build280 source/version baseline.
- Historical CodeRabbit review on an older commit included many findings; do not assume the current exact head is freshly reviewed.
- Main currently contains the committed Android source tree and reports Build285 metadata. PR #7 is therefore an ancestry/source-history reconciliation problem, not an automatic source-tree restoration.
- Do not merge, force-push or retarget #7 without a carefully compared, selective reconciliation plan. PR #31 is a more recent selective Build296 integration alternative and passed both CI events.

## Provider security research

See `docs/NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md`.

OpenRouter:
- Request `zdr=true` follows account/guardrail Safety Retention choices; it does not independently enforce ZDR-only.
- `data_collection=deny` is complementary, not interchangeable.
- Account-level ZDR-only must exclude Safety Retention for relevant model groups.
- ZDR applies to inference routing, not external tools/plugins/backends; documented CSAM/legal-preservation exceptions remain.
- All authenticated OpenRouter HTTP clients must reject redirects. Build301 completes the remaining catalog-client gaps.

Pollinations:
- `pk_` is a publishable app/client identifier, not the generation bearer credential.
- User-authorized `sk_` is the generation credential.
- Quest-only server attestation remains mandatory before image generation.
- Catalog health/non-paid-only flags alone do not prove paid-balance isolation.
- A key budget is an estimate/preflight guard, not a guaranteed final-charge ceiling.

## Parallel workstreams

Continue independently:
1. OpenRouter provider intelligence: fresh model IDs, price classification, modalities, tools, endpoint allowlists, quota resets, actual route attribution, diagnostics and credential-safe transport.
2. Agent execution/security: bounded tools, durable checkpoints, cancellation, exact-intent matching, one-use approvals, owner-session rechecks and replay resistance.
3. Pollinations image generation: redirect hardening, key scope, Quest-only attestation and actual image-byte verification.
4. GUI: Work Center integration, chat-first welcome, responsive layout, truthful activity and accessible owner review.
5. Backup/restore: encrypted owner state, allowlisted preferences, secret exclusions, rollback markers and exact Dropbox archive checks.
6. Penpot/MCP: least-privilege read-only default; explicit owner approval before external writes.
7. Source-tree integration and PR #7 ancestry reconciliation without mass merge or force-push.

## Owner-only gates

Physical-device acceptance, actual image generation, real provider/model attribution, OpenRouter account-level ZDR-only settings, paid API use, new permissions, external writes, signing-key decisions and release publication remain owner-controlled. Debug APKs are not release-signed.

## Immediate next actions

1. Poll Build301 #47713572635/#47713578141; inspect final Full/Lite totals, Lint, APK metadata, hashes and artifacts.
2. Poll Build298 #47712991348 and Build299 #47713019584.
3. Review Build301 complete stacked diff and PR #39 dependency; retain the two redirect policy tests.
4. Review/merge-gate PR #40 only after owner review; it has passed exact-head CI.
5. Compare PR #31 selective integration with the full GUI chain before choosing integration.
6. Keep PR #7 unmerged while divergent; develop a selective reconciliation plan if its unique source changes remain needed.
7. Update all entry-point docs and Dropbox Control Center after each material CI/merge milestone.

## Resume rule

Start with this file, confirm live GitHub heads and exact-head workflow conclusions, then read the Build301 master handoff, provider research, project map and Universal Assistant Roadmap. Historical Build280/294/299 status blocks are snapshots only.


## Owner approval / private notes / response zoom branch stack

These are older independent branches; do not confuse them with the Build296–301 GUI stack.

| PR | Build / branch | Base | Exact-head push CI | GitHub state / compare |
|---|---|---|---|---|
| #16 | Build291 owner-approved private notes through chat tool loop — `feature/build291-chat-approved-local-note`, head `4f60dedc2f48438818e63bc7cb0a84f90f46c60d` | Build289 branch | #1381 passed | Draft/open; mergeable=true; 23 commits ahead, 0 behind its base |
| #13 | Build289 owner-approved encrypted local note action — `feature/build289-owner-approved-local-note`, head `5fe8e441db6e19b20758e86083784ef9ec736c1f` | Build288 branch | #1364 passed | Draft/open; mergeable=false; 24 ahead / 1 behind |
| #11 | Build287 response-only pinch zoom — `feature/build287-response-only-zoom`, head `14359c58520975159155817e57e1044da5fb5744` | Build286 branch | #1352 passed | Draft/open; mergeable=false; 20 ahead / 14 behind |

All three are stacked on earlier owner-approval branches and their push CI runs passed on the listed heads, but no PR-event run was returned for these exact heads. Keep the response-only zoom requirement; do not replace it with whole-chat scaling. Preserve encrypted private-note storage, exact owner approval, guest isolation and one-use action grants. Reconcile each branch against current main/selected integration base before any merge; do not force-push.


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

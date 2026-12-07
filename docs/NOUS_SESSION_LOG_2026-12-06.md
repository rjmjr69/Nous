> **LIVE STATUS — December 6, 2026:** Main remains Build285. PR #46 v3 exact-head push #47728421558 and PR #47728426389 both passed Full/Lite tests, Lint, debug APKs, metadata, source archive and diagnostics. PR #47 Fastest routing (#47728063425), PR #49 selected-provider attribution (#47728781818) and PR #50 credential-safe HTTP (#47728996265) passed their PR workflows. PR #48 updates 19 GitHub docs. PR #44 stale, #45 included in #46, #29 unsafe and superseded by #50. Three current Dropbox Paper docs were updated and re-read. All PRs remain draft/open; no merge, signing or phone acceptance claimed.

---

> **LIVE STATE — December 6, 2026:** Main remains Build285. PR #46 v3 is the preferred integration candidate (27 ahead / 0 behind, head `451c5864c60984330c3cf6781daaeeef58032ddc`); exact-head push #47728421558 and PR #47728426389 both passed all workflow steps and produced Full/Lite APK, source archive and diagnostics artifacts. PR #47 Fastest routing PR run #47728063425 passed. PR #49 selected-provider attribution head `1911e50dea06c11bcfad9dc1cf53f8b592eb6dc7`, run #47728781818 in progress. PR #50 credential-safe redirect policy head `c191c48bd65872d08e5d3d46328506b7f33bae6c`, run #47728996265 in progress. PR #48 synchronizes 19 GitHub project documents. PR #44 stale, #45 included in #46, #29 unsafe and superseded by #50. Dropbox current Paper docs revision 5. Build303/302 exact-head CI passed both events. No merges, signing or phone acceptance claimed.

---

> **LIVE STATE — December 6, 2026:** Main remains Build285. PR #46 v3 is the preferred integration candidate (27 ahead / 0 behind, head `451c5864c60984330c3cf6781daaeeef58032ddc`); exact-head push #47728421558 and PR #47728426389 in progress. PR #47 Fastest routing run #47728063425 in progress. PR #49 selected-provider attribution head `1911e50dea06c11bcfad9dc1cf53f8b592eb6dc7`, run #47728781818 pending. PR #50 centralized credential-safe redirect policy head `c191c48bd65872d08e5d3d46328506b7f33bae6c`, run #47728996265 in progress. PR #48 docs sync updated. PR #44 stale, #45 included in #46, #29 unsafe and superseded by #50. Dropbox current Paper docs are revision 4. Build303/302 exact-head CI passed both events. No merges, signing or phone acceptance claimed.

---

> **LIVE CHECKPOINT — December 6, 2026:** Main remains Build285. Preferred integration PR #46 is at head `451c5864c60984330c3cf6781daaeeef58032ddc`, 27 ahead / 0 behind, with exact-head push #47728421558 and PR #47728426389 in progress. It combines the Build296–303 selective port with Work Center and welcome accessibility. PR #44 v2 is stale/superseded (24 ahead / 31 behind). PR #45 GUI-only is included in #46. PR #47 Fastest-to-latency routing fix is in CI (#47728063425). PR #49 selected-provider attribution is latest at `722d656855693e2523de49f305c4cc514cc9daf7`; poll for exact-head CI. PR #48 synchronizes 15 GitHub docs. Three current Dropbox Paper docs were created and populated; old Markdown copies remain uneditable via Paper. Build303/302 exact-head CI passed both events. No merges, signing or device acceptance claimed.

---

> **LIVE STATE — December 6, 2026:** PR #46 is the refreshed main-based integration candidate (27 ahead / 0 behind, head `a55683db35200fbdf07bcae81233676981c201e7`); exact-head PR CI #47727968604 is in progress and push #47727942566 pending. It combines Build296–303 source changes with the Work Center accessibility improvements from PR #45. PR #44 is stale (24 ahead / 31 behind) and superseded. PR #45's CI #47727678495 is in progress; its changes are included in #46. PR #47 adds the missing OpenRouter Fastest -> latency sort; PR CI #47728063425 is in progress. Build303 (602 Full/Lite) and Build302 (598 Full/Lite) passed both exact-head events; Build301 passed both (596 each). Main remains Build285. No PR is merged or release-signed.
>
> Agent executor cancellation/approval timeout/verification bounds and owner-only recovery are already present on main. Pollinations phone image acceptance remains open. Dropbox recovery files can be fetched but cannot be edited through Paper (“Document is unavailable”); do not claim Dropbox mirrors are synchronized.

---

> **LIVE STATUS REFRESH — December 6, 2026:** Main head `cd8c5cbef80cf54dd0a249710c083f1c7d581856`; main app metadata remains Build285 / 1.10.251 / code285. Build303 exact-head push #47715399345 and PR #47715405341 passed (602 Full/Lite tests each, 103 suites each, Lint and debug APKs). Build302 push #47714720766 and PR #47714725780 passed (598 Full/Lite each, 101 suites each, Lint and APKs). Build301 both events passed (596 Full/Lite each). PR #44 exact head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1` passed PR run #47716339061, but branch is now 24 ahead / 31 behind current main; stale, draft/open, not merge-ready. Reconcile and rerun exact-head CI. No merge, release signing or phone acceptance claimed. Current active draft PR list and product invariants are recorded in the README live checkpoint.

---

# NOUS Session Log — December 6, 2026

## Session objective

Continue the NOUS project without stalling on one branch: investigate GitHub failure emails, verify the live PR/CI state, fix the active regression, produce a detailed restart-safe handoff, and keep parallel GUI/provider/agent workstreams moving.

## Starting checkpoint

The prior session had Build294 integrated on feature branches, with Penpot read-only bridge and documentation synchronization merged to main. Mainline Android source still depended on PR #7. Build285 GUI/provider/image changes and Build294 security/owner-note changes were being ported to the source tree via PRs #22 and #24.

## Email investigation

- Prior manual cleanup had moved GitHub Actions failure notices to `NOUS/GitHub Actions/Failed Runs`.
- Live Gmail inspection found 23 matching GitHub failure threads / 24 messages, zero unread, already carrying the dedicated label.
- Search of the connected Gmail account found no matching GitHub notification threads in Inbox.
- Filter listing found no persistent filter for `notifications@github.com` / subject `Run failed`.
- The Gmail connector exposes listing but not filter creation. Therefore the earlier action was manual cleanup, not durable automatic routing. New notifications can return to Inbox.
- A permanent Gmail filter must be created in Gmail UI: sender `notifications@github.com`, subject contains `Run failed`; apply label `NOUS/GitHub Actions/Failed Runs`, Skip Inbox, Mark as read, and apply to existing matches. Verify it in Settings > Filters and Blocked Addresses.
- If the Android app still displays those emails in Inbox despite the connected-account search returning none, refresh and verify that Gmail is showing `rjmjr69@gmail.com` and not another account.

## GitHub audit

Open PRs verified:
- #7: Build280 committed source and direct-source CI; open draft; head `beeec457b5a4dca64cf77314ad41a151b304fc5a`.
- #22: Build285 Signal Loom/navigation/Model Manager/Quest image port; open draft; head `5eaa889038ab8b298a43df25549ca9f58fc16c5f`.
- #24: Build294 owner approvals/private notes/privacy/zoom source-tree port; open draft; head `ca9c377475f424148aa4f2bd63674c15bdab2de4`.
- #8 Penpot bridge and #9 docs sync are merged into main.
- #14/#17/#18/#20 feature work is merged along a feature-branch chain, not into main.

## CI failure and code fix

- PR run #1511 (PR #7) failed one Full unit test: `AgentTrustedIntentExecutorTest.plannerGoalDriftIsBlockedBeforeAnyToolRuns`; 533 tests completed, one failed.
- PR run #1515 (PR #22) failed the same test; 556 tests completed, one failed.
- Source verification, Java 21 and Gradle 9.3.1 setup succeeded. APK assembly/source archive were skipped because Full unit tests failed; diagnostic reports were uploaded.
- Root cause: `AgentTaskExecutor` intentionally transitions from `PLANNING` directly to `BLOCKED` when host-locked intent does not match the planner's goal. `AgentTaskStateMachine` omitted this allowed transition, so an invalid-transition exception escaped the intended blocked result.
- Added `AgentTaskStatus.BLOCKED` to the allowed transitions from `PLANNING`.
- Fix commit: `e2b32125a5426e35853a6a6e40a03920ac0572ec`.
- Push run #1517 started for that commit and was in progress at checkpoint time. No pass is claimed.

## Documentation produced

Created/updated on branch `docs/2026-12-06-complete-project-handoff`:
- `docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md`
- `docs/NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md`
- `docs/NOUS_RESUME_READ_ORDER_2026-12-06.md`
- `docs/NOUS_STATUS_2026-12-06_BUILD294.md`
- `docs/NOUS_BRANCH_INVENTORY_2026-12-06.md`
- Added current checkpoint pointers to README, Start Here, Project Map, Universal Assistant Roadmap and Master Handoff.
- This documentation branch is based on main commit `78a8dc89f0ec793315ae369fd8fb9443f703c6b6`. Open a docs PR to main after final consistency review.

## Resume point

1. Check run #1517.
2. If green, sync PR #22 to the fixed PR #7 head and rerun exact-head CI.
3. Sync PR #24 to validated PR #22 and run exact-head CI.
4. Inspect all changed files and review comments; update PR bodies and all canonical docs.
5. Continue GUI Build295 on a separate branch with a screenshot-reviewable Work Center/Signal Loom milestone.
6. Continue agent/security, OpenRouter/provider, image generation, backup/restore and Penpot work independently where safe.
7. Mainline merge, phone acceptance and release preparation remain separate gates.

## Additional work after the first checkpoint

- Created Build295 branch `feature/build295-signal-loom-work-center` from the Build285 integration head.
- Added `SignalLoomWorkCenter.kt`: stateless Compose surface, host-supplied snapshot, responsive compact/wide layout based on local available width, active task/approval/note metrics, actual provider/model route, Free Only/strict-privacy chips, quick access and honest empty states.
- Added policy tests for 393 dp, 599 dp and 600 dp breakpoints.
- Added `AetherAI/BUILD295_CHANGELOG.md` and `docs/NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_DESIGN.md`.
- Bumped Build295 to version 1.10.282 / code 295; enabled workflow push and PR base triggers.
- Opened draft PR #25: https://github.com/rjmjr69/Nous/pull/25 (base is the Build285 integration branch). The Work Center is intentionally not yet wired into MainActivity; next integration step is a narrow route hook after validation.
- Researched current Android adaptive UI guidance. Android recommends sizing decisions based on the app/component's available window rather than physical display, using adaptive layouts and preserving hoisted state. Build295 follows local component width and stateless host-supplied data.
- Rechecked run #1517's JUnit XML. The failing assertion was the added positive control expecting a matching tool plan to complete, not the negative drift-block assertion. The extra positive control was removed from PR #7/#22/#24.
- Reverted the unnecessary state-machine PLANNING->BLOCKED addition. The existing executor mismatch path transitions through VALIDATING, which already allows BLOCKED.
- Current exact-head CI: #1531 for PR #7 pending, #1533 for PR #22 in progress, #1534 for PR #24 in progress, #1519 for Build295 in progress. No final pass claimed.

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

## December 6, 2026 — Build301 OpenRouter credential redirect hardening (approximately 6:05 PM EST)

- Created Build301 PR #41: `feature/build301-openrouter-credential-redirect-hardening` → Build300; version 1.10.288 / code 301; head `ab37d27251fac0909c582eaa6cc35709aa4fe341`.
- Source audit found authenticated OpenRouter model catalog and per-model endpoint catalog clients still followed redirects by default. Both now disable HTTP and HTTPS redirects; key metadata/quota and chat-completion clients already had the restriction.
- Added tests for the actual OkHttp client settings, Build301 changelog and push/PR workflow filters.
- Build301 push #47713572635 and PR #47713578141 in progress at checkpoint.
- Build300 exact-head PR #47713044919 and push #47713039431 passed. Diagnostics ZIP run #1683 independently parsed: Full 594/594 across 100 suites; Lite 594/594 across 100 suites; zero failures/errors/skips. Lint and APK assembly passed. Full SHA-256 `5b5574598731cd9fd49a990804472f2ce72f41ecec6c239f49bb577e050a9e15`; Lite SHA-256 `f23f5e5393b879f3801a8cdecde60a86e7c56f9313eac327df5504687e90d0a8`. Debug only.
- Build295 metadata PR #40 exact-head run #47712827374 passed; PR remains draft/open pending review.
- PR #7 comparison against main: 202 ahead / 34 behind, diverged, 325 changed files, mergeable=false. Keep unmerged and plan selective reconciliation only if required.
- Dropbox Project Control Center updated to Build300 earlier in this session; latest Build301 update is pending the next Paper revision. Historical Dropbox Markdown recovery notes remain archival records.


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

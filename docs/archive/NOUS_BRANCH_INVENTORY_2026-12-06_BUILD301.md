# NOUS Branch Inventory — December 6, 2026 — Build301

**Live status:** [NOUS_STATUS_2026-12-06_BUILD301.md](NOUS_STATUS_2026-12-06_BUILD301.md)

## Merged to main
- PR #32: Build295 Signal Loom Work Center component; run #1618 passed 590 Full + 590 Lite tests, 101 suites each, Lint, debug APK assembly and artifacts. Device acceptance pending.
- PR #36: test-only trusted-intent matching positive control.

## Active PRs

| PR | Branch | Base | Scope | Exact-head CI / state |
|---|---|---|---|---|
| #41 | `feature/build301-openrouter-credential-redirect-hardening` | Build300 | Disable redirects for authenticated OpenRouter model and endpoint catalog clients; version 301 | Push #47713572635 + PR #47713578141 in progress |
| #40 | `release/build295-version-alignment-v3` | `main` | Build295 metadata 1.10.282 / code 295 | PR #47712827374 passed; draft/open |
| #39 | `feature/build300-openrouter-privacy-disclosure` | Build299 | Accurate ZDR/Safety Retention/external-tool disclosure; version 300 | PR #47713044919 + push #47713039431 passed; draft/open |
| #37 | `feature/build299-work-center-activity-polish` | Build298 | Readable statuses, attention states, icons, timestamps | PR #47713019584 in progress |
| #34 | `feature/build298-work-center-navigation` | Build297 | Work Center navigation/live host state | Push #47712991348 in progress |
| #31 | `feature/build296-work-center-and-welcome-mainline` | integration branch | Selective Work Center + Welcome Workspace port | PR #47711370504 + push #47711364709 passed |
| #29 | `feature/build297-pollinations-redirect-hardening` | Build296 | Pollinations credential redirect hardening | Push #1648 passed; phone image generation pending |
| #7 | `migration/build280-source-tree-ci` | `main` | Build280 source-tree restoration | Runs #1531/#1532 passed; 202 ahead / 34 behind; 325-file divergence; mergeable=false; do not merge as-is |

## Superseded PRs
- #38 Build295 metadata v2 — superseded by #40.
- #35 Build295 metadata v1 — superseded by #40.
- #28 initial Build296 Welcome Workspace — do not merge as-is; whole-chat zoom conflicts with response-only zoom.

## Dependency sketch

```text
main
  ├── #32 merged: Work Center component
  ├── #36 merged: trusted-intent positive-control test
  └── #40: Build295 metadata alignment (CI passed; owner review)

Selective integration alternative:
integration/build294-onto-build285-source-tree
  └── #31: Build296 selective integration (both CI events passed)

GUI chain:
#29 Build297 Pollinations redirects
  └── #34 Build298 Work Center navigation
       └── #37 Build299 activity polish
            └── #39 Build300 privacy disclosure (CI passed)
                 └── #41 Build301 OpenRouter catalog redirect hardening (CI in progress)
```

## Rules
- Exact-head CI and owner/device acceptance are separate.
- Mergeability is not authorization to merge.
- Keep #7 unmerged while divergent; do not force-push or mass-rebase.
- Preserve Build178 archive, response-only zoom, Free Only, Quest-only and owner/guest separation.
- Paid APIs, external writes, new permissions, signing and publication remain owner-controlled.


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

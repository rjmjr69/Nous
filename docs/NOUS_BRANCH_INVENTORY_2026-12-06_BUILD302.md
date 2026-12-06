# NOUS Branch Inventory — December 6, 2026 — Build302

Live status: NOUS_STATUS_2026-12-06_BUILD302.md

## Current GUI / provider chain

| PR | Branch | Base | Build | Exact-head CI |
|---|---|---|---|---|
| #42 | feature/build302-openrouter-endpoint-health-intelligence | Build301 branch | Endpoint health telemetry, version 1.10.289 / code 302 | Push #47714720766 pending; PR #47714725780 queued |
| #41 | feature/build301-openrouter-credential-redirect-hardening | Build300 branch | Authenticated OpenRouter catalog redirect rejection | Push #47713572635 and PR #47713578141 passed |
| #39 | feature/build300-openrouter-privacy-disclosure | Build299 branch | ZDR/Safety Retention/external-tool disclosure | Push #47713039431 and PR #47713044919 passed |
| #37 | feature/build299-work-center-activity-polish | Build298 branch | Work Center statuses, icons, attention and timestamps | PR #47713019584 passed |
| #34 | feature/build298-work-center-navigation | Build297 branch | Work Center navigation/live host state | Push #47712991348 passed |
| #29 | feature/build297-pollinations-redirect-hardening | Build296 branch | Pollinations credential redirect hardening | Push #1648 passed; device test pending |
| #31 | feature/build296-work-center-and-welcome-mainline | integration branch | Selective Work Center + Welcome integration | PR #47711370504 and push #47711364709 passed |

## Mainline / metadata

| PR | Branch | Scope | CI / status |
|---|---|---|---|
| #32 | merged | Build295 Signal Loom Work Center component | Run #1618 passed 590 Full/Lite each, Lint and debug APK |
| #36 | merged | trusted-intent positive-control test | Test-only |
| #40 | release/build295-version-alignment-v3 | Build295 metadata 1.10.282 / code 295 | PR #47712827374 passed; draft/open |

## Owner approval / private notes / response zoom

| PR | Build | Head | Push CI | Ancestry |
|---|---|---|---|---|
| #16 | Build291 | 4f60dedc2f48438818e63bc7cb0a84f90f46c60d | #1381 passed | 23 ahead / 0 behind; mergeable=true |
| #13 | Build289 | 5fe8e441db6e19b20758e86083784ef9ec736c1f | #1364 passed | 24 ahead / 1 behind; mergeable=false |
| #11 | Build287 | 14359c58520975159155817e57e1044da5fb5744 | #1352 passed | 20 ahead / 14 behind; mergeable=false |

## Source migration

- PR #7 migration/build280-source-tree-ci, head de31c677a63b65e6affede07db4719a59d842b37, old exact-head runs #1531/#1532 passed.
- Compare against main: 202 ahead / 34 behind, 325 files, mergeable=false.
- Do not merge or force-push wholesale. See NOUS_PR7_SOURCE_MIGRATION_REVIEW_DISPOSITION_2026-12-06.md.

## Superseded
- PR #38 and #35 Build295 metadata are superseded by #40.
- PR #28 initial Build296 welcome variant conflicts with response-only zoom; do not merge as-is.

## Rules

Mergeability is not validation or authorization. Preserve Free Only, owner/guest isolation, response-only zoom, Quest-only image generation, privacy and credential redirect hardening. Owner gates remain paid APIs, external writes, permissions, signing, physical-device acceptance and publication.

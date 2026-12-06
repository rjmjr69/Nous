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

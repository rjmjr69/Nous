# NOUS Branch Inventory — December 6, 2026 — Build300

**Live status:** [NOUS_STATUS_2026-12-06_BUILD300.md](NOUS_STATUS_2026-12-06_BUILD300.md)

## Merged to main

| PR | Scope | Evidence / remaining gate |
|---|---|---|
| #32 | Build295 Signal Loom Work Center component | Merged; run #1618 passed 590 Full + 590 Lite tests, 101 suites each, Lint, debug APK assembly and artifacts; phone acceptance remains |
| #36 | Trusted-intent matching positive-control test | Merged; test-only, production authorization unchanged |

## Open PRs

| PR | Branch | Base | Build / scope | Exact-head evidence / gate |
|---|---|---|---|---|
| #40 | `release/build295-version-alignment-v3` | `main` | Build295 metadata 1.10.282 / code 295 | PR #47712827374 in progress; supersedes #38/#35 |
| #39 | `feature/build300-openrouter-privacy-disclosure` | `feature/build299-work-center-activity-polish` | Build300 privacy disclosure, version 1.10.287 / code 300 | PR #47713044919 + push #47713039431 in progress |
| #37 | `feature/build299-work-center-activity-polish` | `feature/build298-work-center-navigation` | Build299 Work Center activity/status polish | PR #47713019584 in progress |
| #34 | `feature/build298-work-center-navigation` | `feature/build297-pollinations-redirect-hardening` | Build298 navigation/live state | Push #47712991348 in progress; latest mergeable=true |
| #31 | `feature/build296-work-center-and-welcome-mainline` | `integration/build294-onto-build285-source-tree` | Selective Build296 Work Center/Welcome integration | PR #47711370504 and push #47711364709 success |
| #29 | `feature/build297-pollinations-redirect-hardening` | `feature/build296-welcome-workspace-dashboard` | Build297 Pollinations redirect hardening | Push #1648 success; physical-device generation test remains |
| #28 | `feature/build296-welcome-workspace-dashboard` | `feature/openrouter-provider-intelligence` | Initial Build296 Welcome Workspace | Older variant; do not merge as-is due whole-chat zoom |
| #38 | `release/build295-version-alignment-v2` | `main` | Superseded Build295 metadata | Do not merge; PR #40 is newer |
| #35 | older Build295 metadata branch | stale `main` | Superseded | Do not merge |

## Dependency sketch

```text
main
  ├── PR #32 merged: Work Center component
  ├── PR #36 merged: trusted-intent positive-control test
  └── PR #40: Build295 version metadata (pending)

Selective source-tree integration alternative:
integration/build294-onto-build285-source-tree
  └── PR #31: Build296 Work Center + Welcome Workspace (both CI events passed)

GUI feature chain:
feature/build296-welcome-workspace-dashboard
  └── PR #29: Build297 Pollinations redirect hardening
       └── PR #34: Build298 Work Center navigation
            └── PR #37: Build299 activity polish
                 └── PR #39: Build300 privacy disclosure
```

## Branch management rules

- PR mergeability is not CI validation or permission to merge.
- Do not merge superseded #35/#38 ahead of #40.
- Compare PR #31 selective integration against the full GUI chain before selecting an integration path.
- Preserve Build297 credential redirect hardening and response-only zoom.
- Keep Build178 snapshot archive unchanged.
- Never force-push or mass-delete branches without a safe, explicit plan.
- All owner gates remain: paid provider use, external writes, new permissions, release signing/publication and physical-device acceptance.

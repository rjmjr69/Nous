# NOUS Branch Inventory — December 6, 2026, 5:45 PM EST

**Live status:** [NOUS_STATUS_2026-12-06_BUILD299.md](NOUS_STATUS_2026-12-06_BUILD299.md)

## Mainline merges

| PR | Branch / scope | Destination | Evidence / remaining gate |
|---|---|---|---|
| #32 | Build295 Signal Loom Work Center component | `main` | Merged; run #1618 passed 590/590 Full and Lite tests, 101 suites each, Lint, debug APKs and artifacts; phone acceptance remains |
| #36 | Trusted-intent matching positive-control test | `main` | Merged; test-only, production authorization unchanged |

## Active / current PRs

| PR | Branch | Base | Build / role | State |
|---|---|---|---|---|
| #38 | `release/build295-version-alignment-v2` | `main` | Build295 app version metadata 1.10.282 / code 295 | Draft/open; no exact-head run returned at inspection |
| #37 | `feature/build299-work-center-activity-polish` | `feature/build298-work-center-navigation` | Build299 status labels, icons, attention states, timestamps | Draft/open; push #1657 and PR #1658 in progress |
| #34 | `feature/build298-work-center-navigation` | `feature/build297-pollinations-redirect-hardening` | Build298 Work Center navigation and host-state wiring | Draft/open; push #1656 in progress; GitHub reports mergeable=false |
| #31 | `feature/build296-work-center-and-welcome-mainline` | `integration/build294-onto-build285-source-tree` | Selective Build296 Welcome Workspace + Work Center integration | Draft/open; PR #1651 success; push #1650 in progress |
| #29 | `feature/build297-pollinations-redirect-hardening` | `feature/build296-welcome-workspace-dashboard` | Build297 fail-closed Pollinations redirects | Draft/open; exact-head run #1648 success; phone image test remains |
| #28 | `feature/build296-welcome-workspace-dashboard` | `feature/openrouter-provider-intelligence` | Initial Build296 Welcome Workspace | Draft/open; older alternative; do not merge as-is due whole-chat zoom conflict |
| #35 | `release/build295-version-alignment` | stale `main` SHA | Superseded Build295 metadata alignment | Leave open until #38 validates; do not merge |

## Branch dependency sketch

```text
main
  ├── PR #32 merged: Build295 Work Center component
  ├── PR #36 merged: trusted-intent positive-control test
  └── PR #38: Build295 version metadata alignment (pending)

Source-tree integration alternative:
integration/build294-onto-build285-source-tree
  └── PR #31: Build296 selective Work Center + Welcome Workspace port

GUI feature chain:
feature/openrouter-provider-intelligence
  └── PR #28: Build296 Welcome Workspace (older whole-chat-zoom variant)
       └── PR #29: Build297 Pollinations redirect hardening
            └── PR #34: Build298 Work Center navigation (mergeable=false)
                 └── PR #37: Build299 Work Center activity polish
```

## Archived / independent workstreams

Preserve the Build178 archive branch unchanged. Continue independent provider intelligence, agent/security, backup/restore, Penpot/MCP and GUI work where dependencies permit. See live status and project map for current heads; do not infer that every historical branch is active or integrated.


## Live branch inventory — December 11, 2026 (11:53 AM ET)

| PR | Feature | Branch | Status |
|---|---|---|---|
| #101 | Build337 Work Center responsive test matrix | test/build337-workcenter-responsive-mainline | PR CI #2536 running |
| #102 | Build321 process-death/no-replay proof, latest-main v2 | security/build321-current-main-clean-v2 | Host #100 and Android PR #2541 running |
| #98 | Build335 adaptive GUI/provider safeguards | integration/build335-current-main-clean | Merged as 0b9f6026fe0300f50852de99b8063d077eb2c98b; push #2530 + PR #2531 passed |
| #100 | Build336 encrypted journal corruption fail-closed | security/build336-journal-integrity-clean-main | Merged as 191e3bed5e4ea8b4322a5f0234522d5dea46d9f7; PR #2529 passed |

Superseded and closed: PR #74, #81, #83, #84, #89, #92, #96, #99 v1. Do not merge stale branches with old ancestry. Main is Build335 / 1.10.322 / code335.
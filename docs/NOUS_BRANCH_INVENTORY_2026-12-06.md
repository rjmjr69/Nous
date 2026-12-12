# NOUS Branch Inventory — December 12, 2026 (Build364 cleanup)

**Verified main:** `ebb813487bf3cc402b46d33a82598857d324b6bf`  
**Engineering milestone:** Build363 (documentation/integration checkpoint); Android version 1.10.321 / code 334.  
**Branch count:** 252 discovered across three GitHub branch-search pages. This is a live search count, not a permanent repository invariant.

## Current open PRs — all drafts, all 10 commits behind main

| PR | Branch | Head SHA | Ahead/behind | Exact-head CI | Remaining gate / disposition |
|---|---|---|---:|---|---|
| #124 Build352 Lifecycle 2.11.1 | `deps/build352-lifecycle-2111-isolated` | `7ba16f5d18843c5f333b8b1768a645741f00f96c` | +3 / -10 | #48876899763 pass | Physical ARM64 smoke test; rebase/port first |
| #125 Build353 Compose BOM 2026.12.00 | `deps/build353-compose-bom-2026-12-isolated` | `279c711ef4b3e67cf86feef68be2cc3af5f4797e` | +3 / -10 | #48877233999 fail | Lite 29,914,949 B, 554,821 B over 29,360,128 B cap; diagnose/hold |
| #126 Build354 Activity Compose/Core KTX | `deps/build354-activity-core-stable-refresh` | `bc786a35f018168374244a38514469d13d5c0c26` | +2 / -10 | #48876090263 pass | Physical ARM64 startup/navigation/back/launcher test; rebase/port first |
| #127 Build355 Ktor 3.6.2 | `deps/build355-ktor-362-clean-mainline` | `46a2ab4aa470ac013fa61a0fef3b696a219240a4` | +2 / -10 | #48876228217 pass | ARM64 streaming/SSE/TLS/cancellation/offline tests; rebase/port first |
| #128 Build356 Tink R8 narrowing | `security/build356-tink-r8-narrowing-clean-mainline` | `0feae9798be7fd6947f0fe6b80edaa7017aba231` | +2 / -10 | #48876251240 pass | Minified Lite AES-GCM + encrypted-grant persistence/restart test; rebase/port first |
| #129 Build357 minimal GUI | `ui/build357-minimal-gui-clean-mainline` | `8ce36495e7839c80a8118a9ecfe743ea84ff8b97` | +2 / -10 | #48876506675 pass | Owner phone/ARM64 UI acceptance; rebase/port first |

## Branch hygiene decisions
- Preserve `main`, `archive/*`, milestone source snapshots, release evidence, and branches with active/open PRs.
- Treat old Build1xx–Build3xx feature branches as historical until their diffs are compared against main and their work is confirmed merged, superseded, or still unique.
- Do not bulk-merge stacked branches. Several are siblings or carry old ancestry; merge only reviewed clean-mainline ports with exact-head CI and required physical-device evidence.
- PRs #124–#129 all diverged from current main at merge base `e51758d823dd6e4f3eed1e112264d8d67f3e3c2d`; each must be reconciled with current main before acceptance.
- PR #125 and combined PR #117 are blocked by the Lite APK size budget. No exception without a measured, approved budget change.
- GitHub connector has no branch-ref deletion action. Do not simulate deletion by force-moving refs. No branch deletion performed.
- Old PRs may be closed only after confirming their functionality is merged or replaced by a clean current-main port; closing a PR does not delete its branch.

## Mainline integration ledger
- Build363 feature integrations: PRs #132, #133, #123, #130, #121, #131, #122; documentation PR #134; README/inventory/ledger sync PR #135.
- Current main head at this checkpoint: `ebb813487bf3cc402b46d33a82598857d324b6bf` (documentation clarification after Build363 sync).

---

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
# CURRENT CHECKPOINT — December 11, 2026

> This checkpoint supersedes earlier status claims in this document. Recheck exact PR heads and workflow runs before making merge decisions.

- **Mainline:** Build332, version 1.10.319 / versionCode 332. Build332 PR #90 merged to main as `c69fdb28ff70451dd46c4e5a8ee036174e65dc05`.
- **Supply-chain evidence:** PR CI #2474 passed on head `501229e6257063fbab128109731c794d520b3266`; CycloneDX 1.6 contains 232 components. Full/Lite debug APK checksums verified; evidence scan found no obvious secrets or runner-local paths. Debug APKs remain unsigned and unattested.
- **PR #89 / Build326:** CI #2470 failed the provenance acknowledgement Compose test. Accessible row-toggle fix committed as `28ca01648903aee412166517e7240c124ee24f55`; exact-head PR CI #2475 is running. Do not merge until it passes.
- **PR #74 / Build321:** regular Android CI #2469 passed. Host push #87 is in progress; no real force-stop/restart/no-replay pass is claimed. Require distinct PIDs, same encrypted journal, replay rejection before handler and final side-effect count one.
- **Build333 clean port:** branch `integration/build333-clean-mainline-20261211` is based on current main after #90 merged. It selectively ports Penpot pin consistency and authenticated V4 backup-manifest identity. Fresh validation pending. Old PR #91 is 11 commits behind/diverged; do not merge that branch.
- **PR #92 / Build332 backup preflight:** exact-head CI #2463 passed on `28a8042660f3e8166ee92503013f80b4d5e9eebe`; branch is 134 commits behind main. Selectively port after Build333; do not merge directly.
- **Owner direction:** continue independent branches when blocked elsewhere. User has authorized merging completed, validated branches. Preserve exact-head CI and security gates. No release signing/distribution, paid-provider activation, permission expansion or owner-approval bypass.

## Main and backup
- Main: Build320, dc98a7a182404c6881b7bb6b65135041c8b17fd0.
- Backup: archive/main-pre-integration-2026-12-11, 3a0ebf814a9b633072a39132e47e5adbdfaa4eda.
- Merged: PR #69 Build318; PR #85 Builds319–320.

## Current cumulative integration PRs
| PR | Build | Feature | Current status |
|---|---:|---|---|
| #74 | 321 | Android process-death no-replay proof | Android PR #2407 passed; host push #79 and host PR #80 in progress |
| #89 | 322–326 | Compact Tasks, adaptive/accessibility Work Center, OpenRouter cache-aware routing, Pollinations secret redaction | Callback integration fix committed; exact-head CI #2414 in progress |
| #80 | 327 | Work Center configuration regression tests | #2328/#2329 passed; stacked GUI source |
| #81 | 328 | Journal corruption fail-closed | #2332/#2333 passed; stacked on #74 |
| #82 | 329 | Compact-height owner-review priority | Code head #2355/#2356 passed; docs #2370 passed |
| #83 | 330 | Penpot manifest pin consistency | #2358/#2359 and refresh #2378 passed |
| #84 | 331 | Authenticated backup manifest identity | #2375/#2376 passed |
| #87 | Docs | December 11 handoff and branch inventory | Docs-only PR; exact-head CI #2412 in progress, may be superseded by latest docs commits |

## Included source branches
- #70 and #72 → merged PR #85 (Build319/320).
- #75 and #77 (which includes #76) plus #78 and #79 → cumulative PR #89 (Build322–326).
- #80 Build327 and #82 Build329 are the GUI chain.
- #74 Build321 → #81 Build328 process-death/journal-integrity chain.
- #83 → #84 Penpot/backup chain.
- PR #86 provider-only integration CI #2409 passed; its changes are included in PR #89.
- PR #88 was closed and replaced by PR #89 to ensure a main-targeted CI run.

## Superseded PRs closed
#55, #57, #58, #66, #68: integrated in PR #69.
#56: stale docs snapshot.
#70, #72: integrated in PR #85.

## Merge order
Mainline Build320 → Build321 → Builds322–326 → Build327 → Build328 → Build329 → Builds330–331.
Keep Build321 host proof as an independent security gate before claiming crash recovery. Use merge commits to preserve stacked branch ancestry.

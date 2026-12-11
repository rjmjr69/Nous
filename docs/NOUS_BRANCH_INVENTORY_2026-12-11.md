# CURRENT CHECKPOINT — December 11, 2026

> This checkpoint supersedes older status claims in this document. Recheck exact PR heads and workflow runs before making merge decisions.

- **Mainline:** Build332, version 1.10.319 / versionCode 332. PR #90 merged as `c69fdb28ff70451dd46c4e5a8ee036174e65dc05`.
- **Build332 supply-chain evidence:** exact-head PR CI #2474 passed on head `501229e6257063fbab128109731c794d520b3266`. CycloneDX 1.6 contains 232 components; Full/Lite debug APK checksums verified; evidence scan found no obvious secrets or runner-local paths. Debug APKs remain unsigned and unattested.
- **Build333:** clean main-based PR #93 ports Penpot pin consistency and authenticated V4 manifest identity. Exact-head PR CI #2485 is running after adding stacked-CI support. Do not merge until it passes.
- **Build334:** clean stacked PR #95 ports authenticated backup payload preflight onto Build333; exact-head PR CI #2488 is running. Do not merge until it passes.
- **Build335:** clean stacked branch `integration/build335-gui-provider-clean-port` ports Builds322–326 GUI/provider features onto Build334. Fresh CI pending. It replaces stale PR #89 ancestry (55 commits behind current main).
- **PR #89:** exact-head CI #2470 and #2475 failed the provenance acknowledgement Compose test. Latest attempted fix commit `42b74f8697bd2688c37f114bd857562a66112439` has not yet produced a confirmed new CI run. Build335 includes the parent-row toggle/test-tag implementation and requires fresh validation.
- **PR #74 / Build321:** regular Android CI #2469 passed. Host run #87 failed because a transient absent PID caused the polling shell to exit under `set -e`; a robust `pidof || true` polling correction is committed as `8cdea275209f7da5772ee4afcd9f4482a9857b3d`. Host run #89 is in progress; no process-death/no-replay pass is claimed.
- **PR #92:** old backup-preflight branch exact-head CI #2463 passed, but its ancestry is 134 commits behind main. Its changes are selectively ported into PR #95; do not merge #92 directly.
- **Superseded PRs:** #91 and #94 were closed after clean replacements #93 and #95 were created. Original PRs #83/#84 remain historical validation sources, not merge candidates.
- **Owner direction:** continue independent research, coding and documentation when one workstream is blocked. The user authorizes merging completed, validated branches in dependency order. Preserve exact-head CI and security gates. No release signing/distribution, paid-provider activation, permission expansion or owner-approval bypass.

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

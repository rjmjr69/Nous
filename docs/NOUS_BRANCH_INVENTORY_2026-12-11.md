> **Build333 clean-mainline integration — December 11, 2026:** New branch `integration/build333-penpot-backup-mainline-port`, stacked on Build332 PR #90. It selectively ports the already validated Build330 Penpot manifest-pin correction and Build331 authenticated V4 backup-manifest identity checks onto the current clean mainline candidate, instead of merging the original branches that are 134 commits behind main and reported unmergeable. Version 1.10.320 / code333. Fresh clean-port CI is pending. PR #90 must merge first; Build333 is not a direct-to-main merge until its base is integrated.
>
> **Current project checkpoint — December 11, 2026:** Main is Build320 at `5ad698af7092ecaab6fe261c3fffc1a58661d20f`. New Build332 branch `security/build332-cyclonedx-sbom-provenance` is based on Build320 and adds CycloneDX Gradle SBOM generation, fail-closed unresolved dependency handling, SHA-256 Full/Lite APK + SBOM + source-archive evidence, immutable GitHub Action pins, and signed attestations deferred until production release artifacts exist. Version 1.10.319 / code332. Draft PR #90 is open; exact-head CI is pending. No production signing or release distribution is changed.
>
> **Integration queue:** PR #89 Builds322–326 remains the cumulative GUI/provider integration candidate. Its original CI #2418 failed one Compose callback test; a scroll-to-visible and enabled-state assertion correction is now committed as `fff9dbf4f14caf71097cfb9896f3c7b2a086fce8`; fresh exact-head PR CI #2419 is in progress. PR #86's provider changes passed #2409 and are already included in #89; do not merge them separately. PR #74 Build321's regular Android CI passed an earlier head, but its host-controlled process-death workflow #80 failed before obtaining the probe PID; no process-death/no-replay proof is claimed. PR #82 Build329 passed exact-head push #2355 and PR #2356; its docs-only refresh #2370 passed, but it is stacked on Build327 and needs a clean mainline port after its parent. PR #83 Build330 and PR #84 Build331 each passed their original exact-head CI, but both are 134 commits behind main and currently unmergeable; port their small source changes onto a fresh mainline branch rather than merging stale histories.
>
> **Merge policy for this continuation:** the owner has now authorized merging completed branches to main. Merge only after fresh exact-head validation, clean diff/dependency review and successful required checks; do not bypass unresolved agent process-death evidence or release-signing/device-acceptance gates. Main remains protected and no merge has yet been made in this continuation.
>
# NOUS branch inventory — December 11, 2026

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

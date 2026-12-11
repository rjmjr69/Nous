# CURRENT CHECKPOINT — December 11, 2026

> This checkpoint supersedes older status claims in this document. Recheck exact PR heads and workflow runs before making merge decisions.

- **Mainline:** Build334, version 1.10.321 / versionCode 334. Build332 PR #90, Build333 PR #93 and Build334 PR #97 are merged. Latest main merge commit: `534470ebc6f253c9699d3583b7a9c34a3493cb03`.
- **Build332 supply-chain evidence:** exact-head PR CI #2474 passed; CycloneDX 1.6 contained 232 components. Full/Lite debug APK checksums verified; evidence scan found no obvious secrets or runner-local paths. Debug APKs remain unsigned and unattested.
- **Build333 Penpot/backup identity:** exact-head PR CI #2485 passed Full/Lite tests, Lint, Full/Lite APK assembly, source archive, SBOM/evidence and artifact uploads. Merged.
- **Build334 backup preflight:** clean current-main PR #97 exact-head CI #2503 passed on head `7d6388bc852e4cd1ec86ec6d36b845428367ff5d`; Full/Lite tests, Lint, APK assembly, source archive, SBOM/evidence and artifacts passed. SBOM 232 components; checksums verified; no obvious secrets/runner paths. Merged to main.
- **Build335 GUI/provider integration:** clean current-main PR #98, branch `integration/build335-current-main-clean`, latest source head `8104d2c4ee2cb2c62a5cc6c5d5dbd3a2346ddbb9`. Exact-head PR CI #2515 is pending. It includes adaptive Work Center, bounded Tasks history, owner provenance Checkbox, OpenRouter Fastest cache-aware routing and Pollinations secret/error redaction.
- **Build335 test history:** old PR #89 was 55 commits behind and closed; #2470/#2475 failed the acknowledgement test. Earlier clean stack #96 was closed; #2496/#2499 failed the acknowledgement UI test, and #2508 failed compilation because a testTag import was missing. Current clean-main branch includes the import and an explicit click-action assertion; do not claim success until #2515 passes.
- **Build321 process-death proof:** host run #89 failed because the Google APIs emulator had GMS/Settings ANRs under hosted CPU pressure before the probe service received its start command. Switched to a lean AOSP API 35 x86_64 image and Pixel 2 profile. Host push #91 and PR #92 are running; no force-stop/restart/no-replay pass is claimed.
- **Superseded branches:** PR #91, #94, #95, #96 and #89 were closed as superseded. PR #92 remains historical validation only; its preflight is now merged through #97.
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

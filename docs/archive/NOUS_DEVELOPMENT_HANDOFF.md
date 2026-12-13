> **Authoritative mainline checkpoint — December 11, 2026:** Main is Build320 at `dc98a7a182404c6881b7bb6b65135041c8b17fd0`. Pre-integration backup: `archive/main-pre-integration-2026-12-11` → `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`. PR #69 Build318 and PR #85 Builds319–320 are merged; PR #85 exact-head CI #2403 passed Full/Lite, Lint, debug APK assembly and artifact uploads. Cumulative PR #89 / Builds322–326 is at head `eb68c5d97d916f5867dd0b39542671f1c57f7f36`; CI #2413 exposed a callback-signature mismatch, corrected with a Boolean-preserving adapter and Compose regression test; fresh CI #2414 is in progress. Provider-only PR #86 CI #2409 passed and is included in #89. Build321 PR #74 Android CI #2407 passed; host push #79 and PR #80 remain in progress. No process-death pass, signing, distribution or device acceptance is claimed.

## Source of truth
- Repository: https://github.com/rjmjr69/Nous
- Current main: Build320, merge commit dc98a7a182404c6881b7bb6b65135041c8b17fd0.
- Pre-integration backup: archive/main-pre-integration-2026-12-11 → 3a0ebf814a9b633072a39132e47e5adbdfaa4eda.
- No release signing or distribution; no physical-device acceptance claimed.

## What is in main
- Build318 / PR #69: durable agent-action dispatch enforcement; Tasks → Work Center shortcut; owner-only unresolved outcome review.
- Build319: immutable authorization-envelope-bound provenance acknowledgement; UNKNOWN origin/sensitivity and SECRET remain hard blocks.
- Build320: owner-controlled OpenRouter request fields zdr=true and data_collection=deny, merged after routing configuration without replacing Free Only allowlists and zero-price caps.
- PR #69 exact-head CI #2116 passed; PR #85 exact-head CI #2403 passed Full/Lite, Lint, APK assembly, source archive and report/artifact upload.

## Current integration queue
1. PR #74 / Build321: real Android force-stop/restart/no-replay proof. Head 035d83d8858377aec54c2f781313063b8a5446ab. Host push #79 and host PR #80 are in progress; Android PR #2407 is in progress. A prior host run failed before app install because the emulator action split a multiline shell script into separate commands. Fixed by moving setup/install/test orchestration into scripts/run-agent-process-death-ci.sh. Do not claim process-death proof until report verifies new PID and exactly one handler invocation.
2. PRs #75–77 / Builds322–324: Tasks scroll, adaptive Work Center layouts and accessibility semantics. Prior exact-head runs passed (#2226/#2227, #2234/#2235, #2254).
3. PR #86 / Builds325–326: stacked on Build320. Soft OpenRouter preferred_max_latency.p90=3.0 instead of sort/order; Pollinations sk_ redaction and sanitized image diagnostics. Current head 16d9105d3ed7315c7692ad3534dc5ee9b3bd39d6; exact-head PR CI #2409 in progress.
4. PR #80 / Build327: Work Center responsive configuration regression coverage; #2328/#2329 passed.
5. PR #81 / Build328: encrypted journal corruption fails closed; #2332/#2333 passed; depends on PR #74 base.
6. PR #82 / Build329: compact-height owner attention priority; code head #2355/#2356 passed, docs refresh #2370 passed.
7. PRs #83–84 / Builds330–331: Penpot pin consistency and authenticated backup-manifest identity; #2358/#2359, #2375/#2376 and base refresh #2378 passed. Integrate after Builds321–329.

## Branch and PR hygiene
- PRs #55, #57, #58, #66, #68 closed because their features are already in merged PR #69.
- PR #56 closed because its 63-file documentation snapshot was based on stale Build305 and contradicted current main.
- Source PRs #70/#72 are included in PR #85; close as superseded after verifying PR #85 merge.
- Source PRs #78/#79 are included in PR #86; close after PR #86 merges.
- Keep PR ancestry via merge commits for stacked integration branches; do not squash away required parent lineage.
- Preserve numerical build/version order. Merge only after exact-head CI and dependency gates.

## Security and acceptance
No new paid route, automatic paid fallback, permission, external-write capability, autonomous retry or background auto-resume is enabled. OpenRouter request-level ZDR is not an account-wide compliance guarantee. Pollinations Quest-only generation still needs device acceptance. Build321 process-death test remains an outstanding gate.


---

# NOUS Master Handoff

**Updated:** December 6, 2026  
**Repository:** https://github.com/rjmjr69/Nous  
**Main branch role:** documentation and coordination only

## Current branch map

| Branch | Purpose | Latest known state |
|---|---|---|
| `main` | Docs/coordination | Manual-only health check; no Android source or root ZIP |
| `migration/build280-source-tree-ci` | Option 3 source-tree migration | Direct Gradle CI in progress |
| `feature/build277-adaptive-accessibility-router-security` | Routing, security, adaptive navigation | Feature/test fixes in progress |
| `design/build279-living-interface-prototype` | GUI/Figma | Dark Signal Loom prototype frames added |
| `archive/build178-snapshot-2026-12-06` | Historical rollback | Preserve unchanged |

### Important integration warning

PR #6 is an earlier source-recovery experiment whose base is the Build178 archive branch, not main. It is not the current Build280 migration candidate. Do not merge it as a shortcut. The new migration branch is the review candidate; create a PR to main only after its CI passes. Never merge automatically.

## Completed in this work session

1. Confirmed main's workflow was manual-only, then replaced its old ZIP build job with a manual-only coordination health check.
2. Confirmed main has no root-level `NOUS-*.zip` and no Android source tree.
3. Preserved Build178 on `archive/build178-snapshot-2026-12-06`.
4. Created `migration/build280-source-tree-ci` from the current Build277 source line.
5. Removed the Build178 ZIP from the migration branch.
6. Replaced ZIP selection/fallback with committed `AetherAI/` source validation and direct Gradle build.
7. Pinned Gradle 9.3.1 and Java 21 in the migration workflow.
8. Added a source verifier and a migration research/decision record.
9. Inspected Build178 and Build244 patchers; neither is safe to replay on Build277 because their version guards target older baselines and the changes already exist in Build277.
10. Diagnosed and corrected test fixtures: owner-session advertisement test now models an active owner session; adaptive-navigation policy tests no longer invoke Espresso's unsupported InputManager path under Robolectric.
11. Added dark Signal Loom tokens, reusable components and editable Figma screens for phone idle chat and expanded Work Center.

## Current CI pointers

- [Build280 migration runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Amigration%2Fbuild280-source-tree-ci)
- [Build277 feature runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fbuild277-adaptive-accessibility-router-security)
- [Build280 migration record](NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)

Run #1168 on Build277 exposed:
- One incorrect test fixture: the registry was configured with `isOwnerSessionActive = false` while expecting a tool to be advertised. Corrected to true; production gating remains unchanged.
- Three navigation tests failed because Compose's Robolectric idling bridge invokes Espresso, which reflectively calls `InputManager.getInstance()`; Robolectric does not provide that method. Replaced those tests with pure policy tests. Actual Compose rendering still requires an instrumented/device test.

## Source-tree migration decisions

- The Build178 ZIP is a rollback artifact, not the current source of truth.
- Build280 builds `AetherAI/` directly.
- The legacy custom `gradlew` script lacks a standard wrapper JAR. Rather than pretending wrapper validation passed, CI installs exactly Gradle 9.3.1 through the Gradle setup action and invokes `gradle -p AetherAI`.
- The historical Build178 Compose patcher expects versionCode 178/versionName 1.10.132 and produces Build179. Build277 already contains `ColumnScope.ChatTabContent()`.
- The Build244 patcher expects Build243/versionName 1.10.197. Build277 already contains the explicit OpenRouter `limit_source` handling and regression coverage.
- Version-locked patchers are not replayed against a newer source tree. The committed verifier checks the resulting source features instead.

## GUI handoff

Figma file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP

- Node `16:422`: dark phone idle chat.
- Node `16:464`: dark expanded Work Center.
- Dark tokens live in `NOUS Signal Loom Dark Tokens`; existing Light collections/frames were preserved.
- Next: active conversation phone screen, then owner review, then Compose implementation branch.
- The idle greeting belongs only to the empty state. The active conversation state must not show it.
- Actual provider/model metadata must come from runtime; placeholder values must be visibly marked as not reported.

## Dropbox continuity

Dropbox is connected. Existing Build269, Build270 and Build271 APK/source/diagnostic backups were verified in the prior audit. Continue artifact archiving after each accepted build:
1. Download GitHub artifacts.
2. Upload APK, source and diagnostics to the corresponding `/NOUS/Builds/` subfolders.
3. List destination folders again.
4. Verify filenames, byte sizes and SHA-256.
5. Update the Dropbox Project Control Center and build history.

## Product/security invariants

- Free Only is default.
- Paid providers require explicit owner authorization.
- Never let model output authorize a tool.
- Owner-session and exact-scope permission gates remain fail-closed.
- Keep credentials out of logs and diagnostics.
- Debug APKs are not production-signed.
- Device acceptance is separate from CI.
- Do not change signing secrets or merge branches without explicit owner approval.

## Immediate next actions

1. Finish Build280 CI; fix the first actionable failure and rerun.
2. Finish Build277 CI; inspect XML reports, not just the red/green badge.
3. Once Build280 is green, create a PR to main and leave it open for owner review.
4. Update the design branch with the new Figma frame IDs and next UI implementation tasks.
5. Keep provider, agent, and GUI work moving independently.
6. Complete device acceptance and Dropbox artifact verification before release preparation.

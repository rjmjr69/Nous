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

PR #6 is the earlier Build276 source-recovery PR targeting main; it remains open and unmerged. Its head is Build276 (versionCode 276), older than the current Build277 feature source. Build280 is the newer source-tree migration candidate based on Build277. Compare PR #6 against Build280 before any integration decision; do not merge either automatically.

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

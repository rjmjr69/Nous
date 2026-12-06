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

## Chat handoff checkpoint — December 6, 2026 (00:06 ET)

### Verified current branch and CI state

| Workstream | Branch | Latest verified commit/run | State |
|---|---|---|---|
| Source-tree migration | `migration/build280-source-tree-ci` | `0a91da05fc`, run #1191 | CI success; PR #7 open, draft |
| Routing/security/accessibility | `feature/build277-adaptive-accessibility-router-security` | `24d0426eb8`, run #1176 | CI success |
| Security route/tool registry | `security/build278-route-and-tool-registry-hardening` | `ab9ced8512`, run #1193 | CI success |
| Quest-only image generation | `feature/build281-pollinations-quest-only-image-fallback` | `fc24e6a427`, run #1195 | CI success |
| GUI prototype | `design/build279-living-interface-prototype` | `16316717dc` | Figma prototype documented; implementation remains pending |
| Historical rollback | `archive/build178-snapshot-2026-12-06` | `7c2ca600cb` | Preserve unchanged |
| Coordination | `main` | `79fb742d98` | Documentation/coordination only |

Run links:
- Build280: https://github.com/rjmjr69/Nous/actions/runs/47609719127
- Build277: https://github.com/rjmjr69/Nous/actions/runs/47607205142
- Build278: https://github.com/rjmjr69/Nous/actions/runs/47609820949
- Build281: https://github.com/rjmjr69/Nous/actions/runs/47610408618
- Build280 PR #7: https://github.com/rjmjr69/Nous/pull/7

### Build280 integration boundary

PR #7 is **open and draft**. Do not merge or mark it owner-approved. It contains 321 changed files and approximately 42.5k additions because it restores the committed Android source tree. Run #1191 passed the direct-source CI workflow; run #1190 passed source-archive/checksum publication. CI success is not device acceptance. Review the complete PR diff, verify artifacts/checksums, and ask for owner approval before any merge.

Main remains documentation/coordination only, with a manual-only workflow and no root ZIP or Android source tree. Build178 remains on its archive branch. The migration workflow builds committed `AetherAI/` directly; do not reintroduce the legacy ZIP selection path.

### Build277/278/281 current outcomes

- Build277 run #1176 passed after fixing a test fixture to represent an active owner session and replacing Robolectric/Espresso UI-rule tests with pure adaptive-layout policy tests. Actual Compose rendering still requires device/instrumented testing.
- Build278 run #1193 passed. Branch: `security/build278-route-and-tool-registry-hardening`.
- Build281 run #1195 passed, versionName `1.10.235`, versionCode 281. It implements Pollinations Quest-only key policy, live catalog filtering, model selection and MIME preservation. Quest Pollen is metered, not free/zero-cost: stop if balance is insufficient and never fall back to paid balance automatically. Run #1194 also passed.

### Pollinations acceptance still required

Before declaring image generation fixed on a real device, test:
1. Valid `sk_` key with `questPollenOnly=true` and an allowed healthy model.
2. Paid-enabled key or key with administration scopes is rejected before image request.
3. Expired/invalid key is rejected.
4. Exhausted Quest balance stops without paid fallback.
5. Returned raster bytes, JPEG/PNG/WebP MIME and actual `x-model-used` are preserved.
6. Settings key check and real account flow work on the owner's Android device.

### Dropbox and email continuity

Dropbox Project Control Center has Build281 milestone notes. Existing verified artifact backups include Build269–271; do not claim Build280/281 APKs are in Dropbox until folder listings, file sizes and SHA-256 have been checked. The Gmail label `NOUS/GitHub Actions/Failed Runs` and daily sorting automation are documented in Dropbox; this is scheduled routing, not an immediate native Gmail filter.

### GUI and parallel work

Figma file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP
- Dark idle chat node `16:422`.
- Expanded Work Center node `16:464`.
- Next: active-conversation state, responsive compact/medium/expanded layouts, owner review, then Compose implementation on its own branch.
- Continue Penpot bridge work independently; do not let connector/tooling investigation block GUI implementation.

### Next actions for the receiving chat

1. Inspect Build280 run #1191 artifacts and run #1190 source archive/checksum manifest; verify whether Full and Lite APKs and diagnostics were actually published.
2. Review PR #7 file-by-file, especially workflow, source verifier, Gradle/AGP/Kotlin pins, Full/Lite flavors and source changes. Keep draft and unmerged pending owner approval.
3. Compare PR #7 with PR #6 (Build276 source) and explain why Build280 is the newer baseline; do not merge PR #6 by default.
4. Update the Dropbox Project Control Center with verified Build280/281 artifact archive status only after upload and SHA-256 verification.
5. Continue independent feature work: OpenRouter quota/model/image intelligence, agent runtime/security, GUI implementation, and Penpot bridge.
6. Perform physical-device acceptance: install Full/Lite, startup/chat, actual provider/model attribution, attachments, image generation, Free Only/paid authorization, owner approvals, backup/restore, accessibility, battery/storage/network.
7. Keep production signing and secrets owner-controlled. No automatic merge, release signing, paid provider authorization or device access changes.

### Non-negotiable invariants

Free Only default; paid API usage requires explicit owner authorization; model output is never execution authority; active owner session and exact-scope permission checks remain fail-closed; credentials are redacted; cancellation propagates; debug APKs are not release-signed; CI success is not device acceptance.

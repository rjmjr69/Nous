# NOUS Master Handoff

**Updated:** December 6, 2026  
**Repository:** https://github.com/rjmjr69/Nous  
**Main branch role:** documentation and coordination only

## Current branch map

| Branch | Purpose | Latest known state |
|---|---|---|
| `main` | Docs/coordination | Manual-only workflow; no Android source or root ZIP |
| `migration/build280-source-tree-ci` | Option 3 source-tree migration | Build280 #1178 passed; post-sync/source-archive runs #1190/#1191 pending; draft PR #7 |
| `feature/build277-adaptive-accessibility-router-security` | Routing, security, adaptive navigation | CI #1176 passed; device acceptance remains |
| `security/build278-route-and-tool-registry-hardening` | Route/tool security | Patcher import newline corrected; CI #1193 running |
| `feature/build281-pollinations-quest-only-image-fallback` | Image generation reliability | Quest-only policy/model fallback implemented; CI #1194 queued |
| `design/build279-living-interface-prototype` | GUI/Figma | Dark Signal Loom phone and Work Center prototypes |
| `feature/penpot-readonly-plugin` | Penpot plugin | CI #14 passed; workspace install test pending |
| `feature/penpot-bridge-diagnostics` | Penpot bridge | CI #19 passed |
| `feature/dropbox-build-archive` | Dropbox automation | CI #1022 passed; connector uploads verified separately |
| `archive/build178-snapshot-2026-12-06` | Historical rollback | Preserve unchanged |

### Important integration warning

PR #7 is the current Build280 committed-source integration review: [Draft PR #7](https://github.com/rjmjr69/Nous/pull/7). Main was synchronized into the migration branch, preserving the direct-source workflow; GitHub now reports the branch mergeable. The PR remains a draft and is not merged. Post-sync CI and owner review are still required.

PR #6 points to the older `chore/github-ci-foundation` head and is superseded for current source migration. It remains open and unmerged, with earlier review findings. Do not merge PR #6. Do not merge PR #7 until the owner has reviewed the complete diff and explicitly approved.

## Completed in this work session

1. Verified main is manual-only and has no root-level `NOUS-*.zip` or Android source tree.
2. Verified Build178 is preserved on `archive/build178-snapshot-2026-12-06`.
3. Created and validated the Build280 committed `AetherAI/` source-tree branch.
4. Replaced ZIP selection/fallback with source verification and direct Gradle 9.3.1/Java 21 build.
5. Build280 run #1178 passed Full/Lite unit tests, Android Lint and APK assembly.
6. Synchronized current main into the Build280 migration branch while preserving the direct-source workflow; PR #7 is now mergeable and remains draft.
7. Added a committed-source ZIP artifact and SHA-256 manifest to the Build280/Build281 direct-source workflows.
8. Uploaded Build280 run #1178 Full/Lite APK artifact and diagnostics artifact to Dropbox; source archive is being added to the next run.
9. Build277 run #1176 passed after correcting the owner-session fixture and replacing unsupported Robolectric/Espresso UI-rule tests with pure policy tests.
10. Corrected Build278's generated Kotlin import block after CI exposed a literal escaped newline; run #1193 is validating the fix.
11. Started Build281 Pollinations reliability work: server-attested Quest-only key verification, live model catalog, healthy/non-paid model filtering, fallback, actual model attribution, MIME preservation and Quest Pollen cost estimate.
12. Updated Pollinations device-flow metadata and tests to reflect the new Quest-only authorization mode.
13. Updated the Dropbox Project Control Center with current CI, source migration, image and email-routing milestones.
14. Created Gmail label `NOUS/GitHub Actions/Failed Runs`; 12 existing NOUS failure notices were archived and marked read. A daily 08:00 America/New_York automation will sort future matching notices. Native Gmail filter creation is not exposed by the connected Gmail actions.
15. Reviewed Penpot plugin and bridge branches: tests passed (#14 and #19); workspace installation and connection remain owner acceptance gates.

## Current CI pointers

- [Build280 migration runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Amigration%2Fbuild280-source-tree-ci)
- [Build277 feature runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fbuild277-adaptive-accessibility-router-security)
- [Build278 security runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Asecurity%2Fbuild278-route-and-tool-registry-hardening)
- [Build281 Pollinations runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fbuild281-pollinations-quest-only-image-fallback)
- [Penpot plugin runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fpenpot-readonly-plugin)
- [Penpot bridge diagnostics runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fpenpot-bridge-diagnostics)
- [Build280 migration record](NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Build281 Pollinations implementation](https://github.com/rjmjr69/Nous/blob/feature/build281-pollinations-quest-only-image-fallback/docs/NOUS_BUILD281_POLLINATIONS_QUEST_ONLY_IMAGE_ROUTING_2026-12-06.md)

## Source-tree migration decisions

- The Build178 ZIP is a rollback artifact, not the current source of truth.
- Build280 builds `AetherAI/` directly.
- Main is manual-only; documentation pushes do not run the known-bad Build178 build.
- The legacy custom `gradlew` script lacks a standard wrapper JAR. CI installs exactly Gradle 9.3.1 through the Gradle setup action and invokes `gradle -p AetherAI`.
- The historical Build178 Compose patcher expects versionCode 178/versionName 1.10.132 and produces Build179. Build277 already contains `ColumnScope.ChatTabContent()`.
- The Build244 patcher expects Build243/versionName 1.10.197. Build277 already contains explicit OpenRouter `limit_source` handling and regression coverage.
- Version-locked patchers are not replayed against a newer committed source tree. The committed verifier rejects root ZIPs and legacy patcher workflow logic.

## Build281 Pollinations policy

- `GET /account/key` must attest `valid=true`, `type=secret`, and `questPollenOnly=true` before image generation.
- Publishable `pk_` keys are rejected; request credentials must be user-authorized `sk_` keys.
- The live official image catalog is filtered for healthy models with `paid_only=false`.
- Current catalog snapshot: Flux.1 Schnell 0.002 Pollen/image; Z-Image Turbo fallback 0.004 Pollen/image. The app reads pricing dynamically.
- Quest-only consumes Quest Pollen but never paid balance. Insufficient Quest balance must fail closed.
- Actual model comes from `x-model-used`; supported response MIME is preserved.
- No owner secret key has been used in CI. Physical-device positive/negative tests remain required.

## GUI handoff

Figma file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP

- Node `16:422`: dark phone idle chat.
- Node `16:464`: dark expanded Work Center.
- Dark tokens live in `NOUS Signal Loom Dark Tokens`; existing Light collections/frames were preserved.
- Next: active conversation phone screen, response-only zoom behavior and Compose implementation tasks.
- The idle greeting belongs only to the empty state. The active conversation state must not show it.
- Actual provider/model metadata must come from runtime; placeholder values must be visibly marked as not reported.
- Penpot read-only plugin and diagnostics are separate optional design-tool tracks. The plugin does not require team-level OAuth or offline permission; it uses an owner-issued least-privilege MCP key.

## Dropbox continuity

Existing Build269, Build270 and Build271 APK/source/diagnostic backups were verified. Build280 run #1178 Full/Lite APK and diagnostics artifacts have now been uploaded to:
- `/NOUS/Builds/APK/NOUS-Build280-Full-Lite-APKs-run1178.zip`
- `/NOUS/Builds/Diagnostics/NOUS-Build280-diagnostics-run1178.zip`

The next direct-source run adds a source ZIP and SHA-256 manifest. After it passes:
1. Download GitHub artifacts.
2. Upload APK, source and diagnostics to the corresponding `/NOUS/Builds/` subfolders.
3. List destination folders again.
4. Verify filenames, byte sizes and SHA-256.
5. Update the Dropbox Project Control Center and build history.

## Product/security invariants

- Free Only is default.
- Paid providers require explicit owner authorization.
- Pollinations image generation requires server-verified Quest-only policy; paid balance is never an automatic fallback.
- Never let model output authorize a tool.
- Owner-session and exact-scope permission gates remain fail-closed.
- Keep credentials out of logs and diagnostics.
- Debug APKs are not production-signed.
- Device acceptance is separate from CI.
- Do not change signing secrets or merge branches without explicit owner approval.

## Immediate next actions

1. Complete Build280 post-sync CI #1190/#1191; verify source archive, APK and diagnostics artifacts.
2. Complete Build278 run #1193 after the patcher import correction.
3. Complete Build281 run #1194 and resolve any remaining test failures.
4. Continue Build279 GUI development and create a source-based Compose implementation track.
5. Verify Penpot plugin installation/connection in the owner's workspace.
6. Upload the next verified Build280/281 artifacts to Dropbox and confirm SHA-256.
7. Complete device acceptance and backup/restore tests before release preparation.
8. Keep production signing deferred until the owner approves keystore reuse/recovery, secrets and secure backup.

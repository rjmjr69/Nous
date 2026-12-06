# NOUS — Project Status

**Updated:** December 6, 2026  
**Project direction:** Universal, owner-controlled assistant for Android  
**Repository:** https://github.com/rjmjr69/Nous

> **Current truth:** `main` is now the documentation and coordination branch. Android source migration and feature development continue on isolated branches. No feature branch is merged automatically.

## Current workstreams

| Workstream | Branch | Status |
|---|---|---|
| Source-tree migration | `migration/build280-source-tree-ci` | CI validation in progress |
| Adaptive routing, accessibility and security | `feature/build277-adaptive-accessibility-router-security` | Feature/test stabilization in progress |
| Living interface prototype | `design/build279-living-interface-prototype` | Figma prototype expanded; owner review pending |
| Build178 rollback snapshot | `archive/build178-snapshot-2026-12-06` | Preserved |

### Source migration

The new Build280 migration branch starts from the current Build277 source tree and builds the committed `AetherAI/` Gradle project directly. It removes the legacy root ZIP selection, pins Gradle 9.3.1, and runs Full/Lite unit tests, Android Lint and APK assembly.

- [Build280 migration branch](https://github.com/rjmjr69/Nous/tree/migration/build280-source-tree-ci)
- [Build280 CI runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Amigration%2Fbuild280-source-tree-ci)
- [Build280 migration record](docs/NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)

The branch is not accepted until tests, lint, Full/Lite APK artifacts and device checks pass.

### Build277 feature work

Build277 continues independently. Its latest fixes correct the owner-session fixture in the tool-advertisement test and replace Robolectric/Espresso UI-rule tests with pure policy tests. The production owner-session gate remains fail-closed.

- [Build277 feature branch](https://github.com/rjmjr69/Nous/tree/feature/build277-adaptive-accessibility-router-security)
- [Build277 CI runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fbuild277-adaptive-accessibility-router-security)

### GUI progress

The Build279 Figma file now includes a dedicated dark Signal Loom token collection and two editable screens:
- Dark compact phone chat / idle state — node `16:422`
- Dark expanded Work Center — node `16:464`

[Open the NOUS Figma prototype](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP)

These are design prototypes, not production Android UI. Existing Light-mode frames remain intact.

## Main branch build policy

- Main contains no Android source tree and no root-level `NOUS-*.zip`.
- Main's workflow is manual-only and verifies that the coordination branch stays free of legacy build inputs.
- Do not run an Android APK build from main.
- Build APKs from the migration/feature source branches.

## Non-negotiable product and security rules

- Free Only is the default.
- Paid providers must never be selected automatically; explicit owner authorization is required.
- Model output is an untrusted proposal, never execution authority.
- Sensitive tool actions require app-owned permission and approval checks.
- Device access and signing secrets remain owner-controlled.
- CI debug APKs are not production-signed or device-accepted.
- Never merge or overwrite a feature branch without explicit owner review.

## Project documents

- [Project map](docs/NOUS_PROJECT_MAP.md)
- [Universal Assistant roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Master handoff](docs/NOUS_MASTER_HANDOFF.md)
- [Start here](docs/NOUS_START_HERE.md)
- [Build history](docs/NOUS_BUILD_HISTORY.md)
- [Build280 migration](docs/NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Research standards](docs/NOUS_RESEARCH_STANDARDS.md)

## Immediate next gates

1. Get Build280 direct-source CI green.
2. Get Build277 feature CI green without suppressing real security tests.
3. Review the Build280 PR diff; owner approval is required before merge.
4. Continue the active-conversation GUI state and Compose implementation plan.
5. Archive accepted Full/Lite APKs, source and diagnostics to Dropbox with SHA-256 verification.
6. Complete phone install/launch and real-provider acceptance before release preparation.

# NOUS — Start Here

**Updated:** December 6, 2026

## Where to work

- `main`: documentation and coordination only. It has no Android source tree and no root ZIP.
- `migration/build280-source-tree-ci`: current source-tree migration candidate. Build directly from `AetherAI/`.
- `feature/build277-adaptive-accessibility-router-security`: active provider routing, owner security and adaptive navigation development.
- `design/build279-living-interface-prototype`: Figma prototype and GUI specifications.
- `archive/build178-snapshot-2026-12-06`: rollback snapshot only.

## Build the Android app

Use the Build280 migration branch, not main. CI pins Java 21 and Gradle 9.3.1 and runs Full/Lite unit tests, lint and debug APK assembly from the committed source tree.

[Open Build280 CI](https://github.com/rjmjr69/Nous/actions?query=branch%3Amigration%2Fbuild280-source-tree-ci)

## Review before integration

Do not merge feature branches automatically. Review source diffs, tests, lint, artifact hashes and security boundaries. A successful CI build is not a physical-device acceptance result.

## Product invariants

- Free Only is the default.
- Paid API use requires explicit owner authorization.
- Models cannot authorize their own tool calls.
- Sensitive actions require app-owned scoped permissions and owner approval.
- Credentials must not appear in logs or diagnostics.

## Main project documents

- [Project map](NOUS_PROJECT_MAP.md)
- [Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Master handoff](NOUS_MASTER_HANDOFF.md)
- [Build history](NOUS_BUILD_HISTORY.md)
- [Security model](NOUS_ADDON_SECURITY_MODEL.md)

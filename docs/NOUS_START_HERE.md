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

## Latest checkpoint — December 6, 2026

The current active branches and latest verified CI runs are:
- Build280 source-tree migration: [run #1191 passed](https://github.com/rjmjr69/Nous/actions/runs/47609719127); [PR #7 remains draft/open](https://github.com/rjmjr69/Nous/pull/7).
- Build277 routing/security/accessibility: [run #1176 passed](https://github.com/rjmjr69/Nous/actions/runs/47607205142).
- Build278 route/tool registry hardening: [run #1193 passed](https://github.com/rjmjr69/Nous/actions/runs/47609820949).
- Build281 Pollinations Quest-only image reliability: [run #1195 passed](https://github.com/rjmjr69/Nous/actions/runs/47610408618).
- Build279 GUI: Figma prototype is available; active-conversation state and Compose implementation remain pending.

**Do not merge PR #7 automatically.** Review the 321-file diff and verify artifacts/checksums before owner approval. CI is not device acceptance.

Pollinations Quest Pollen is metered, not free/zero-cost. NOUS must reject paid-enabled/overprivileged keys and stop when Quest balance is insufficient. Physical-device tests remain required.

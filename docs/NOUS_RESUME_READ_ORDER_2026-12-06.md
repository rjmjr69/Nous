# NOUS Resume Read Order — December 6, 2026

Use this index when returning after a break. It identifies the authoritative docs and where development should resume.

## Read in this order

1. [README](../README.md) — top-level current status and quick links.
2. [Master handoff — Build294](NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md) — complete project history, exact branch/PR state, safety rules and resume instructions.
3. [Roadmap to completion](NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md) — remaining gates, parallel workstreams and definition of done.
4. [Project map](NOUS_PROJECT_MAP.md) — branch topology and subsystem ownership.
5. [Universal Assistant Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md) — product capabilities and long-term direction.
6. [Current status — Build294](NOUS_STATUS_2026-12-06_BUILD294.md) — exact validation and known failures.
7. [Build history](NOUS_BUILD_HISTORY.md) — evidence by build and CI run.
8. [Branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06.md) — active and archived branches.
9. [Build285 changelog](../AetherAI/BUILD285_CHANGELOG.md) and [Build294 changelog](../AetherAI/BUILD294_CHANGELOG.md) — code scope.
10. [Build295 Signal Loom Work Center design](NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_DESIGN.md) — current GUI workstream and acceptance criteria.
11. PR #7, #22 and #24 — active source-tree delivery chain.
12. PR #25 — Build295 GUI implementation and tests.

11. [Provider privacy and Pollinations authentication research](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md) — current OpenRouter ZDR, Free Only and Quest-only image auth requirements.

## Exact resume point

- Check push run #1517 for fix commit `e2b32125a5426e35853a6a6e40a03920ac0572ec`.
- If green, sync and validate PR #22, then PR #24.
- Do not merge a stale PR head.
- Keep GUI, provider, agent/security, backup and Penpot tasks moving independently when they do not depend on a pending merge.
- Phone acceptance, paid-provider use, permissions expansion, signing-key decisions and release publication require owner involvement.

## Do not repeat

- Do not return to root-level ZIP selection or the Build178 snapshot as a build source.
- Do not assume feature PR merges imply mainline integration.
- Do not claim a CI run passed without checking its exact head and final conclusion.
- Do not claim a debug APK is release-signed.
- Do not silently authorize paid APIs, external writes or broad Android permissions.

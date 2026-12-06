# NOUS Branch Inventory — December 6, 2026

## Mainline delivery chain

| PR | Branch | Role | Current state |
|---|---|---|---|
| #7 | `migration/build280-source-tree-ci` | Committed Android source and direct-source CI | Open; run #1531 pending |
| #22 | `integration/build285-features-onto-build280-source-tree` | Signal Loom, navigation, Model Manager and Quest-only image route | Open; run #1533 in progress |
| #24 | `integration/build294-onto-build285-source-tree` | Build294 approvals, encrypted notes, strict privacy and response zoom | Open; run #1534 in progress |

## Merged feature branches (not all merged to main)

| PR | Branch | Merged into |
|---|---|---|
| #8 | `feature/penpot-readonly-bridge-clean` | `main` |
| #15 | `feature/penpot-readonly-bridge-security-hardening` | Penpot feature branch, later #8 |
| #14 | `feature/openrouter-provider-intelligence` | `feature/build288-owner-approval-inbox` |
| #17 | `feature/build292-openrouter-privacy-routing` | OpenRouter provider-intelligence branch |
| #18 | `feature/build293-openrouter-privacy-response-zoom` | Build292 branch |
| #20 | `feature/build294-notes-openrouter-zoom-integration` | Build293 branch |
| #9 | `docs/2026-12-06-canonical-status-and-roadmap` | `main` |

| #25 | `feature/build295-signal-loom-work-center` | Adaptive Work Center GUI foundation | Open draft PR #25; run #1519 in progress; based on PR #22 |

## Important independent work

- `feature/build286-owner-approval-review-center`, `feature/build287-response-only-zoom`, `feature/build288-owner-approval-inbox`, `feature/build289-owner-approved-local-note`, `feature/build291-chat-approved-local-note`: feature lineage; integrated portions ported via #24. Avoid blindly merging siblings over the combined source.
- `feature/build282-signal-loom-compose`, `feature/build283-openrouter-capability-intelligence`, `feature/build284-model-manager-capability-cards`, `feature/build285-integrated-navigation-model-manager`: integrated portions ported via #22.
- `design/build279-living-interface-prototype`: design reference stream; review before Build295 GUI work.
- `feature/build281-pollinations-quest-only-image-fallback`: image-generation source reference; portions ported via #22.
- `feature/dropbox-build-archive`: archive automation research; no upload or release should be assumed.
- `archive/build178-snapshot-2026-12-06`: historical archive only, never the current source of truth.

## Hygiene rules

- Do not merge a branch just because its PR is mergeable; require exact-head CI and review.
- Keep feature dependencies explicit.
- After a merge, re-run CI on the new destination head.
- Close superseded sibling PRs only after verifying their functionality is represented in the integrated branch.
- Do not delete historical branches or artifacts without owner approval.

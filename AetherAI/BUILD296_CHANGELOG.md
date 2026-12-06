# Build296 — Welcome Workspace Dashboard

**Version:** 1.10.283 / versionCode 296  
**Base:** Build294 OpenRouter/provider intelligence line

## User-facing changes
- Replaces the empty chat's text-only welcome with a compact workspace landing panel.
- Adds four direct actions: Research, Plan, Create and Tools.
- Research/Plan/Create seed useful prompts into the existing composer; they do not run tasks automatically.
- Adds a visible FREE-FIRST / OWNER CONTROLLED status cue.
- Keeps the welcome panel governed by the existing empty-idle-chat policy; it disappears once a conversation starts.
- Uses existing adaptive theme colors, responsive column width, and scroll behavior.

## Safety and preserved behavior
- Existing chat composer, attachment, voice and tool handlers remain the action owners.
- Quick actions only prepare prompts; they do not send messages, execute tools, grant permissions, or authorize paid provider use.
- No guest privilege changes, external writes, background execution, or new Android permissions.
- Build294 strict-privacy/provider routing and response-only pinch zoom remain in the base.

## Validation
Fresh Full/Lite unit tests, Android Lint, debug APK assembly, metadata, source archive and diagnostics are required. Physical-device review is still required for compact phone layout, accessibility, touch targets, and welcome-state transitions.

## Project documentation
- Canonical restart: `docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD296.md`
- Full roadmap: `docs/NOUS_PROJECT_ROADMAP_2026-12-06.md`
- GUI direction: `docs/NOUS_GUI_DIRECTION_BUILD296.md`
- Branch inventory: `docs/NOUS_BRANCH_INVENTORY_2026-12-06_BUILD296.md`

## Integration status
- Main now includes Build285 (PR #22) at `611c26f89749fdfde526d30b4d1428b1b8ee6b1f`.
- Build294 remains the parent feature baseline for this PR until its source-tree port (PR #24) merges.
- Build296 exact-head validation must complete after the latest docs sync; do not treat a prior run as validation for a different head.

- Build294 has since merged to main as `2f214442ad809cf21ebbe9908b9b905ef9074943`; Build296 remains a separate feature-line candidate until the clean Build295 Work Center port is integrated and this PR is retargeted/revalidated.

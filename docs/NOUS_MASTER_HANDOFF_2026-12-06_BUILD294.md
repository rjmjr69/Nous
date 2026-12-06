# NOUS Master Handoff — December 6, 2026 (Build294)

## Current state

Build294 is the newest integrated source candidate, version 1.10.281 / code 294. It combines:
- Build292 OpenRouter strict-privacy and Free Only routing.
- Build287 assistant-response-only pinch zoom.
- Build289 encrypted local owner notes.
- Build291 explicit-intent chat note tool and owner approval.
- Work Center/Tasks display of approvals and private notes.

PR #20: https://github.com/rjmjr69/Nous/pull/20  
Branch: `feature/build294-notes-openrouter-zoom-integration`  
Exact head: `8897bcd671173524acbff82090e3ccacf6f4c7af`

Run #1456 passed exact-head push CI: source verification, Full/Lite tests, Lint, Full/Lite debug APKs, metadata, source archive, diagnostics and artifact uploads. PR run #1457 also passed. PR #20 is squash-merged into Build293 as `5810701`. Updated Build293 branch runs #1471/#1472 are in progress; do not merge PR #18 until they pass.

## Immediate merge plan

The integration is deliberately stacked. Merge only in this dependency order after exact-head checks and review:

1. PR #20 Build294 into Build293 branch.
2. PR #18 Build293 into Build292 branch.
3. PR #17 Build292 into Build290 branch.
4. PR #14 Build290 into Build288 branch.
5. PR #12 Build288 into Build286 branch.
6. PR #10 Build286 into Build285 branch.

Build287 zoom and Build289/291 note work are now integrated into Build294; do not blindly merge sibling PRs #11, #13 or #16 over the combined source. After the integration chain is consolidated, close superseded sibling PRs with a clear reference to the integrated build.

PR #7 source migration to main is independent and remains blocked on fresh exact-head CI and security review reconciliation. Main was synchronized into its branch via a two-parent merge commit and GitHub reports the PR mergeable; do not merge while CI or review gates are open.

## PR #7 security fixes already committed

- Backup restore cannot change the destination device's owner-lock preference.
- PIN registration/recovery rotation use synchronous commit and do not return a recovery code after failed persistence.
- Owner-trigger approval cards are hidden in guest sessions; callbacks recheck owner access.
- MCP, Gemini diagnostic and Anthropic API clients disable redirects.
- Penpot selection and owner access are rechecked after tool discovery before read dispatch.
- Public page retrieval avoids WebView session cookies and uses the pinned public-read policy.

Latest source-migration head: `36df907d7d1b9fc65bfd946ec47d69a367703d2b`. Run #1467 is in progress after earlier duplicate-state compile failure was fixed. Remaining CodeRabbit findings are listed in PR #7 body.

## Build295 GUI proposal

The existing Figma file contains Signal Loom Dark Phone Chat (node 16:422) and Dark Expanded Work Center (node 16:464). These are currently owner-review designs; an adjacent exploration-notes frame is explicitly marked not approved for implementation. A responsive Work Center spec has been drafted for owner review. Do not implement that visual redesign until the owner approves the direction.

## Non-negotiable safeguards

- Free Only remains the default. A $0 model label does not prove endpoint availability or privacy eligibility.
- No paid provider, BYOK, paid fallback or credit purchase without explicit owner authorization.
- No model output can authorize itself. Consequential writes require exact, single-use owner approval.
- Guest sessions cannot view owner approval queues or private notes.
- No external writes, shell, arbitrary file paths or background execution in the local-note capability.
- No production signing, keystore changes, permission expansion or release publication without separate explicit owner approval.
- Physical-device acceptance remains required before a release claim.

## Phone acceptance checklist

- Install and launch Build294 debug APK.
- Verify response-only pinch zoom, independent response scale, double-tap reset, one-finger scrolling, text selection and image preview.
- Ask NOUS explicitly to make one private note; verify the exact title/body/destination preview and owner approval.
- Deny once and verify no write occurs; approve a separate request and verify one saved note appears.
- Switch to guest mode and verify approval queue and private notes are hidden.
- Verify actual provider/model attribution and strict-privacy behavior using a free endpoint only.

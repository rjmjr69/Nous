# NOUS Live Status — December 6, 2026, 5:45 PM EST

**Repository:** https://github.com/rjmjr69/Nous  
**Current development frontier:** Build299 — Signal Loom Work Center activity polish  
**Mainline app metadata at inspection:** versionName 1.10.251 / versionCode 285  
**Important:** A feature component can be merged without its full navigation/integration stack or version metadata being merged. Do not equate a feature PR merge with a current installable release.

## Executive status

The Build295 Signal Loom Work Center component has been merged to `main` through PR #32. Its exact-head run #1618 passed Full and Lite tests (590/590 each, 101 suites), Full/Lite Android Lint, debug APK assembly, metadata, source archive and diagnostics uploads. Physical-device acceptance remains outstanding.

PR #36 has also been merged to `main`; it adds a trusted-intent matching positive-control test and does not change production authorization behavior.

The current `main` Gradle metadata still reports Build285 (1.10.251 / code 285). PR #38 is the refreshed metadata-only Build295 alignment branch, targeting `main` with versionName 1.10.282 / versionCode 295. It is open and draft; no exact-head workflow run was returned during this inspection. PR #35 is the superseded version-alignment attempt and must not be merged ahead of #38.

## Current PR and CI inventory

| PR | Build / branch | Base | Latest exact-head evidence | State / next gate |
|---|---|---|---|---|
| #38 | Build295 metadata alignment — `release/build295-version-alignment-v2` | `main` | Head `d8dba33ff8296a57375428fa0e7cfbefb5ac20a0`; no run returned yet | Draft/open; run Full/Lite tests, Lint and debug APK assembly |
| #37 | Build299 Work Center activity polish — `feature/build299-work-center-activity-polish` | `feature/build298-work-center-navigation` | Push #1657 and PR #1658 both in progress on `39f1e8faa4ed1a0f2bef4239ef1cf9a99f320a0a` | Draft/open; wait for exact-head results and review |
| #34 | Build298 Work Center navigation — `feature/build298-work-center-navigation` | `feature/build297-pollinations-redirect-hardening` | Push #1656 in progress on `a81e7519c110988106832bcc74cd29853f9fd0fa` | Draft/open; GitHub currently reports `mergeable=false`; inspect/reconcile before integration |
| #31 | Build296 Work Center + Welcome Workspace selective integration — `feature/build296-work-center-and-welcome-mainline` | `integration/build294-onto-build285-source-tree` | Push #1650 in progress; PR #1651 success on `ca4fa1b29a44edb337b0907fd6b61a841824ef2a` | Draft/open; retain as the source-tree integration alternative; verify push run and compare scope before choosing integration path |
| #29 | Build297 Pollinations redirect hardening — `feature/build297-pollinations-redirect-hardening` | `feature/build296-welcome-workspace-dashboard` | Push #1648 success on `f0294972e401f2a3fe99b4a70c305441df5db199` | Draft/open; phone verification of actual image generation and fail-closed redirect behavior remains |
| #28 | Build296 Welcome Workspace — `feature/build296-welcome-workspace-dashboard` | `feature/openrouter-provider-intelligence` | Older run #1595 was cancelled after branch changes | Draft/open; PR #31 is the selective corrected source-tree integration path; do not merge #28 as-is because its whole-chat zoom conflicts with response-only zoom |
| #35 | Superseded Build295 version alignment — `release/build295-version-alignment` | stale `main` base | Superseded by #38 | Leave open until #38 validates; do not merge |

## Mainline merges and verified evidence

- **PR #32 — Build295 Work Center component:** merged to `main`. Run #1618 passed 590/590 Full tests and 590/590 Lite tests across 101 suites, Full/Lite Lint, debug APK assembly, metadata, source archive and diagnostics. Device acceptance remains open.
- **PR #36 — trusted-intent positive control:** merged to `main`; test-only. It proves matching task ID, original intent and active owner session can complete, while the mismatched planner goal remains blocked before any tool handler runs.
- **PR #38 — version alignment:** replacement for #35. It is metadata-only and must not change runtime behavior, permissions, provider routing or signing.

## Build299 code review

Build299 changes:
- Adds recognizable icons to New chat, Tasks, Research and Models quick-access cards.
- Converts internal job states to readable labels (Queued, In progress, Waiting for your approval, Needs review, etc.).
- Visually emphasizes owner-attention states (failed, needs review, waiting for owner, ready for owner).
- Displays timestamps derived from the existing `AgentJobRecord.updatedAt` millisecond clock; the store defaults to `System.currentTimeMillis()`.
- Adds tests for known/lowercase/unknown/empty status values and attention-state policy.

The change is presentation-only. It does not execute tasks, approve actions, authorize providers, add network calls, add permissions or add background behavior. The workflow's pull-request branch filter matches the PR target branch; Build299 targets Build298, which is already listed. No workflow-trigger correction is required.

## Work Center / privacy invariants

- Owner-only approval and private-note data must remain hidden while locked or in guest mode.
- Work Center activity must come only from host-owned records; never invent activity, progress, timestamps or provider attribution.
- Missing actual provider/model attribution must remain explicitly unavailable rather than inferred.
- Free Only remains the default; paid APIs require explicit owner authorization and cannot be automatic fallbacks.
- OpenRouter request-level `zdr=true` and `data_collection=deny` are not a zero-retention guarantee. Account-level Safety Retention / ZDR configuration remains an owner-controlled external setting that NOUS cannot verify or change.
- Response-only pinch zoom must remain scoped to assistant responses, not the entire chat list or app chrome.

## Next work, in dependency order

1. Monitor #1657/#1658 (Build299), #1656 (Build298), and #1650/#1651 (Build296) against their exact heads; record final conclusions and artifacts.
2. Investigate PR #34's `mergeable=false` state and reconcile its base/head without discarding Build297 security changes or Build295 Work Center integration. Rerun Full/Lite tests, Lint and APK builds after any sync.
3. Review whether PR #31 is the cleaner source-tree integration path for Build296 than the separate #28 → #29 → #34 → #37 feature chain. Compare changed files and preserve response-only zoom, guest isolation and Free Only.
4. Validate and merge PR #38 only after exact-head Full/Lite tests, Lint and debug APK assembly pass. Keep #35 unmerged.
5. Update README, master handoff, project map, Universal Assistant roadmap, branch inventory, resume order and build history whenever a merge or CI conclusion changes.
6. Continue provider intelligence, agent/security, backup/restore, Penpot and GUI work independently where dependencies permit.
7. Physical-device acceptance remains an owner checkpoint: compact widths 320/360/393 dp, large text, TalkBack, navigation, owner/guest isolation, response-only zoom and real provider/image behavior.
8. Release signing, paid API authorization, new Android permissions, external writes and publication remain owner-controlled. Never claim a debug APK is release-signed.

## Resume rule

Start with this status file, then read the Build299 master handoff, completion roadmap, project map, Universal Assistant roadmap, branch inventory and resume order. Confirm current GitHub heads and exact workflow conclusions before acting; all run numbers above are snapshots from the 5:45 PM EST inspection.

# NOUS Status — December 6, 2026 (Build294)

**Checkpoint time:** 3:49 PM EST  
**Repository:** https://github.com/rjmjr69/Nous

## Current delivery candidate

**Build294 — 1.10.281 / versionCode 294** is the latest feature integration candidate. It combines OpenRouter strict privacy and Free Only policy, assistant-response-only zoom, encrypted owner-private notes, exact owner-approved chat note writes and Work Center/Tasks approval/note surfaces.

Build294 is not yet in mainline Android source. Its current delivery route is PR #24 on top of PR #22 and PR #7.

## Active delivery chain

| PR | Branch | State | Validation |
|---|---|---|---|
| #7 | `migration/build280-source-tree-ci` | Open draft, mergeable | PR run #1511 failed one trusted-intent state test; fix commit `e2b32125a5426e35853a6a6e40a03920ac0572ec`, push run #1517 in progress |
| #22 | `integration/build285-features-onto-build280-source-tree` | Open draft, mergeable | PR run #1515 failed same inherited state test; must sync with #7 fix |
| #24 | `integration/build294-onto-build285-source-tree` | Open draft, mergeable | No exact-head PR run returned; sync with #22 and run CI |

### Root cause and fix

Both #1511 and #1515 failed at `:app:testFullDebugUnitTest`, specifically `AgentTrustedIntentExecutorTest.plannerGoalDriftIsBlockedBeforeAnyToolRuns`. Source verification and toolchain setup passed. The executor transitions from `PLANNING` to `BLOCKED` when trusted task intent mismatches, but the state machine did not allow that transition. Added `BLOCKED` to the allowed transitions from `PLANNING` in commit `e2b32125a5426e35853a6a6e40a03920ac0572ec`. Run #1517 is the required validation gate; no pass claimed yet.

## Merged feature work (destinations matter)

- PR #8 Penpot read-only bridge: merged to `main` as `d6924af4e66dbc0a68578a05944d65303b20377d8`.
- PR #15 Penpot hardening: merged into the Penpot feature branch and included in #8.
- PR #14 OpenRouter provider intelligence: merged into Build288 approval-inbox branch.
- PR #17 strict privacy/approved-note/zoom work: merged into OpenRouter provider-intelligence branch.
- PR #18 Build293 privacy/zoom: merged into Build292 branch.
- PR #20 Build294 encrypted notes/chat tool: merged into Build293 feature branch as `5810701d0489b672f3732744f770b34e733ee64d`.
- PR #9 canonical docs sync: merged to `main` as `c66d236ac68924981f679d6ba1600b21e93ba74b`.

These feature merges do not mean Build294 is already integrated into mainline.

## Gmail failure notices

- Dedicated label: `NOUS/GitHub Actions/Failed Runs`.
- Current label count: 23 threads / 24 messages; zero unread.
- The 23 current GitHub failure notices are labeled, archived (not in Inbox) and read.
- There is no Gmail filter matching GitHub Actions failures. Previous cleanup was manual, so future notices are not automatically routed. Gmail connector available here can list filters but cannot create one.
- Current Gmail searches for GitHub notices/failure terms in Inbox returned no results. If the phone inbox still displays them, check account selection and refresh; the connected account's search state shows them under the dedicated label.
- To make this permanent, create a Gmail filter in Gmail UI using sender `notifications@github.com` and subject `Run failed`; actions: apply label `NOUS/GitHub Actions/Failed Runs`, skip inbox/archive, mark as read, optionally apply to existing matches. Verify it in Settings > Filters and Blocked Addresses.

## Next actions

1. Validate run #1517 and PR #7.
2. Sync #22 to the fixed #7 head and rerun Full/Lite tests, Lint and APK builds.
3. Sync #24 to #22 and validate the combined Build294 source.
4. Update all canonical docs with exact latest heads/runs/artifact URLs.
5. Continue GUI Build295, agent/security, provider, backup and Penpot work in parallel where safe.
6. Phone acceptance and release signing remain owner gates.

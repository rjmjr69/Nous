# NOUS Status — December 6, 2026 (Build294)

**Checkpoint time:** 3:49 PM EST  
**Repository:** https://github.com/rjmjr69/Nous

## Current delivery candidate

**Build294 — 1.10.281 / versionCode 294** is the latest feature integration candidate. It combines OpenRouter strict privacy and Free Only policy, assistant-response-only zoom, encrypted owner-private notes, exact owner-approved chat note writes and Work Center/Tasks approval/note surfaces.

Build294 is not yet in mainline Android source. Its current delivery route is PR #24 on top of PR #22 and PR #7. Build295 has also started as an independent GUI workstream in PR #25, based on PR #22.

## Active delivery chain

| PR | Branch | State | Latest push CI |
|---|---|---|---|
| #7 | `migration/build280-source-tree-ci` | Open draft, mergeable; head `de31c677a63b65e6affede07db4719a59d842b37` | Run #1531 pending |
| #22 | `integration/build285-features-onto-build280-source-tree` | Open draft, mergeable; head `87b9028aa6daee621abbd63f8e64ce79ce059ab3` | Run #1533 in progress |
| #24 | `integration/build294-onto-build285-source-tree` | Open draft, mergeable; head `587835dbc8ba1220188d9177c749496c593e3dd1` | Run #1534 in progress |
| #25 | `feature/build295-signal-loom-work-center` | Open draft; head `5071ce0d19cbb069f61bf01abf7552daec0f5997` | Run #1519 in progress |

### CI investigation and test correction

- PR run #1511 and PR run #1515 both failed one Full unit test: `AgentTrustedIntentExecutorTest.plannerGoalDriftIsBlockedBeforeAnyToolRuns`.
- Investigation of run #1517's uploaded JUnit XML showed the failing assertion was the added positive control expecting a matching plan to complete; actual result was BLOCKED. That positive control was an additional test enhancement introduced during this session, not an existing product regression.
- The original negative test already checks the security property that a planner goal drift is blocked and no tool executes. The extra positive control used a test tool/capability fixture that did not satisfy the validator's executable capability conditions.
- A proposed state-machine change allowing `PLANNING -> BLOCKED` was unnecessary: the executor's mismatch branch transitions `DRAFT -> PLANNING -> VALIDATING -> BLOCKED`, and `VALIDATING -> BLOCKED` was already permitted. That change has been reverted.
- The extra positive control has been removed from PR #7, #22 and #24 branches. Current exact-head push validations are #1531, #1533 and #1534. Build295 UI validation is #1519.
- Run #1517 therefore does not validate the code; it failed because of the extra positive-control test. Do not claim any of the current runs have passed until their exact-head conclusion is success.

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

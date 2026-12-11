# NOUS continuation handoff — December 10, 2026 (Build323)

## Current source-of-truth boundaries

- Repository: https://github.com/rjmjr69/Nous
- Main remains Build305 / 1.10.292 / versionCode 305. Feature branches and draft PRs are not releases.
- Build318 clean-mainline integration candidate is PR #69, branch `integration/build318-mainline-owner-outcome-review`, code head `c1209607d2300983ea8e61a3caefe0301086ca76`, exact-head PR CI #2116 passed.
- Build319 PR #70 passed exact-head PR CI #2171.
- Build320 PR #72 code-bearing head passed exact-head PR CI #2173; later docs-only run #2175 was cancelled.
- Build321 PR #74's latest PID-before/after force-stop code head `6f50a468b6ac6e512662668db947bbfeb12c5032` is under fresh regular and host emulator validation.
- Build322 PR #75: first 15-item scroll test failed because it tried to scroll directly to an uncomposed LazyColumn child. The test now targets the LazyColumn and uses `performScrollToIndex(14)`. Fresh push #2226 is in progress; PR #2227 was cancelled after branch updates and is not counted.
- Build323 draft PR #76, branch `ui/build323-workcenter-adaptive-breakpoints`, is based on PR #69's validated code head. It adds compact/medium/expanded Work Center layout breakpoints at 600dp/840dp, four quick-access columns for expanded windows, and a 1,440dp content max width. Version 1.10.310 / code323. Initial push #2232 exposed an alignment type mismatch and duplicate section wrapper; corrected in `1eb5bc03219c7f6c61738bad841446d53c6dffce`. Fresh push #2234 is in progress; PR CI #2235 was initially cancelled after documentation-only branch updates, then restarted by rerunning the cancelled job; it is now queued/in progress and is not a pass.

## User constraints

- Continue independent workstreams; do not stall on one branch.
- Keep the Android app free-first/local-first and lightweight. No paid provider use without explicit owner approval.
- Preserve owner-only security, guest isolation and exact-action approvals.
- Do not merge PRs, sign releases, distribute APKs or claim device acceptance without explicit owner authorization.
- The user primarily works from an Android phone; keep instructions and acceptance tasks phone-friendly.
- Update README, Project Map, Universal Assistant Roadmap, dated handoffs and Dropbox Paper documents at meaningful milestones.

## Next steps

1. Verify Build321's latest regular and emulator workflows. Inspect the host log artifact and confirm PID-before/after force-stop, encrypted journal reopen, replay rejection and exactly one side effect.
2. Verify Build322 fresh push #2226. The first test attempt failure was a lazy-item query issue; retain the 15-item assertion and check that the explicit index scroll passes in Full and Lite.
3. Complete Build323 responsive layout tests at 599/600/839/840/1,200dp. Review the actual Work Center width constraints and ensure the four-column layout remains readable at the 840dp threshold.
4. Continue GUI work independently, prioritizing compact-phone usability, accessibility semantics, actual data and responsive behavior.
5. Keep sibling PRs #63, #75 and #76 separate until their bases and diffs are deliberately reconciled. Do not bulk-merge.
6. Refresh Dropbox Paper Master Handoff, Universal Assistant Roadmap, Build/Integration History and Project Control Center after exact-head CI results are verified.
7. Keep all PRs draft/unmerged; physical phone acceptance, merge, signing and distribution remain separate owner-controlled gates.

## Latest research anchors

- Android window size classes: https://developer.android.com/develop/ui/views/layout/use-window-size-classes
- Adaptive layout design: https://developer.android.com/design/ui/mobile/guides/layout-and-content/adapt-layout
- Compose nested list sizing: https://developer.android.com/develop/ui/compose/lists
- Android process lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- DataStore atomic updates: https://developer.android.com/reference/androidx/datastore/core/DataStore

Android's window classes are based on the app's available window dimensions; compact is below 600dp, medium is 600–839dp and expanded begins at 840dp. Avoid adding Material adaptive dependencies solely to implement these local responsive decisions.

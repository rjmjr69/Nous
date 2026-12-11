# NOUS Build322 status — December 10, 2026

## Candidate

- PR: https://github.com/rjmjr69/Nous/pull/75
- Branch: `ui/build322-task-history-compact-scroll`
- Base: Build318 clean-mainline integration candidate PR #69, code head `c1209607d2300983ea8e61a3caefe0301086ca76`.
- Version: 1.10.309 / versionCode 322.

## Problem

The Tasks screen uses an outer vertically scrollable Column so all owner controls and activity remain reachable on compact phones. Recent agent activity is rendered in a nested LazyColumn with no maximum height. Compose warns against an unbounded same-axis lazy list nested inside a vertically scrolling container. The queued-request and action-outcome lists already have finite height bounds; recent activity was the remaining unbounded list.

## Implemented

- Bound the recent-activity LazyColumn to a maximum height of 420dp.
- Preserved the outer screen scroll and all owner controls.
- Added Compose/Robolectric regression tests:
  - reach Recent agent activity below the owner controls;
  - scroll the bounded history list to the fifteenth task;
  - retain the Work Center shortcut at the top.
- Added the Build318 integration branch to the workflow PR-base filter, ensuring this stacked candidate receives CI.
- Added Build322 changelog and updated README, Project Map, Universal Assistant Roadmap and Agent Execution Design.

## Research

- Android Compose guidance explicitly warns that an unbounded LazyColumn nested inside a same-direction vertically scrollable Column throws an IllegalStateException; a fixed-height nested child is supported: https://developer.android.com/develop/ui/compose/lists

## Validation

- Initial push CI #2218 completed 645 Full tests and found one failure in the test's attempt to target an uncomposed LazyColumn item. This was a test-query issue, not a Kotlin compilation or app-source failure.
- The regression now scrolls the outer container to the list and invokes the LazyColumn's `performScrollToIndex(14)` semantics action before asserting the fifteenth task is displayed.
- Fresh exact-head push CI #2226 is in progress. PR CI #2227 was initially cancelled after documentation-only branch updates, then restarted by rerunning the cancelled job; it is now in progress. Full/Lite tests, Android Lint, debug APK assembly and artifacts remain pending.
- PR63 previously validated the same general phone-scroll fix on a different Build311-based stack (#2030); Build322 is a clean-mainline port against Build318 and adds a deeper 15-item nested-scroll regression.
- No Build322 green result or APK is claimed until its own exact-head CI completes.

## Scope and safety

Presentation and reachability only. No new tool, permission, provider, network request, paid behavior, execution policy, retry or background task behavior. No merge, signing, distribution or physical-device acceptance.

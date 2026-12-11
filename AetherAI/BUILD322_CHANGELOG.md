# Build322 — Tasks screen compact-display scrolling

**Version:** 1.10.309 / versionCode 322  
**Base:** Build318 clean-mainline integration candidate, PR #69  
**Branch:** `ui/build322-task-history-compact-scroll`

## Problem

The Tasks screen uses an outer vertically scrollable column to keep owner controls, approvals, private notes, inbox and activity reachable on phone-sized displays. Its recent-activity section contains a nested `LazyColumn`; unlike the queued-request and action-outcome lists, this list had no height bound. An unbounded nested vertical lazy list can measure incorrectly inside a same-axis scroll container.

## Change

- Bound the recent-agent-activity `LazyColumn` to a maximum height of 420dp.
- Preserve the outer screen scroll, allowing the owner to reach all sections.
- Keep the Work Center shortcut at the top.
- Add Compose/Robolectric tests for reaching Recent agent activity, scrolling to the fifteenth history item, and retaining the Work Center shortcut.
- Add the Build318 integration branch as a PR base filter so the exact stacked candidate receives Full/Lite CI.

## Scope

Presentation and accessibility only. No task execution, approval, journal, provider, network, permission, paid-use, retry or background behavior changes.

## Validation

Exact-head Full/Lite tests, Android Lint, debug APK assembly and artifact upload are pending.

# NOUS Build313 status — December 10, 2026

## Candidate
- Branch: `feature/build313-tasks-screen-mobile-scroll`
- Base: Build311 candidate branch `security/build311-provenance-overflow-latch`
- Version: 1.10.300 / versionCode 313.
- Purpose: fix reachability of the full Tasks screen on compact phone displays without replacing the existing task, approval or owner-review flows.

## Finding
AgentTasksScreen used a non-scrollable outer Column. It contains multiple sections (approval review, saved notes, note creation, task inbox, queued jobs and recent task history). On compact displays, lower sections could extend beyond the viewport. The screen also contains nested LazyColumn lists, so simply applying an unbounded vertical scroll parent would risk Compose's same-axis nested-scroll constraint error.

## Implemented
- Add a parent verticalScroll using rememberScrollState.
- Bound the nested recent-activity LazyColumn to 420dp.
- Keep the queued-request LazyColumn bounded at 220dp.
- Add Compose UI tests that performScrollTo the recent activity section and check the Work Center shortcut remains available.
- Add Build313 to committed-source CI push and PR base filters.
- Version bumped to 1.10.300 / code 313.

## Research
- Android Compose Lazy lists: https://developer.android.com/develop/ui/compose/lists
- Android Compose nested scrolling: https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll-modifiers

## Validation
- Pending exact-head push and PR CI. No Build313 APK is claimed until both required workflow stages complete.
- Build310 exact-head push #2014 and PR #2015 passed.
- Build311 exact-head PR #2011 passed.
- Build312 is an independent security sibling on the same Build311 base.
- No merge, release signing, distribution or physical-device acceptance is claimed.

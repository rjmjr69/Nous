# Build313 — Tasks screen compact-display scrolling

**Version:** 1.10.300  
**Version code:** 313  
**Branch:** feature/build313-tasks-screen-mobile-scroll

## Changes
- Make the complete Tasks screen vertically scrollable so approvals, saved notes, task inbox controls, queued requests and recent activity remain reachable on compact phone displays.
- Bound the nested recent-activity LazyColumn to 420dp; the queued-request list already has a 220dp maximum. This avoids an unbounded same-axis LazyColumn inside the parent scroll container.
- Add Compose UI regression tests that scroll to Recent agent activity and verify the Work Center shortcut remains present.

## Research
Android Compose supports nested scrolling when scrollable children have bounded dimensions. Android's Lazy lists guidance specifically warns against nesting an unbounded LazyColumn inside a vertically scrolling Column; Build313 gives both nested lists explicit maximum heights.
- https://developer.android.com/develop/ui/compose/lists
- https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll-modifiers

## Validation
Pending exact-head Full/Lite tests, Android Lint and Full/Lite debug APK assembly.

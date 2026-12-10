# NOUS Build313 status — December 10, 2026

- PR #63: https://github.com/rjmjr69/Nous/pull/63
- Branch: `feature/build313-tasks-screen-mobile-scroll`
- Base: Build311 PR #61.
- Version: 1.10.300 / versionCode 313.
- Finding: AgentTasksScreen used a non-scrollable outer Column, making lower sections difficult or impossible to reach on compact phone displays.
- Change: outer verticalScroll; nested recent-activity LazyColumn bounded to 420dp; queued-request LazyColumn remains bounded to 220dp.
- Compose UI regression tests scroll to Recent agent activity and verify the Work Center shortcut remains available.
- Exact-head PR CI #2023 is running; no APK claimed yet.
- Presentation/navigation only; no new tools, permissions, provider behavior, external actions or background work.
- Research: https://developer.android.com/develop/ui/compose/lists and https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll-modifiers.

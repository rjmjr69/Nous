# NOUS Build313 status — December 10, 2026

- PR #63: https://github.com/rjmjr69/Nous/pull/63
- Branch: feature/build313-tasks-screen-mobile-scroll
- Base: Build311 PR #61.
- Version 1.10.300 / code 313.
- Change: outer verticalScroll on AgentTasksScreen; recent-activity LazyColumn bounded at 420dp; queued-request LazyColumn bounded at 220dp; Compose UI tests cover scrolling to recent activity and the Work Center shortcut.
- Initial PR CI #2023 completed 638 tests and found two new Compose test harness failures: plain JUnit left Build.FINGERPRINT null. Test XML confirmed a ComposeUiTest Android environment setup issue, not a production screen compilation failure.
- Corrected by adding RobolectricTestRunner and @Config(sdk=[35]) in commit 462214641234d31529af34e68fb37e16fe650fd1; a follow-up source comment commit triggered exact-head PR CI #2030, currently running.
- No APK is claimed until #2030 passes.
- Physical phone/TalkBack acceptance remains outstanding.

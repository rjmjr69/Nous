# NOUS Build313 status — December 10, 2026

- PR #63: https://github.com/rjmjr69/Nous/pull/63
- Branch feature/build313-tasks-screen-mobile-scroll; base Build311 PR #61.
- Version 1.10.300 / code 313.
- Outer AgentTasksScreen verticalScroll; recent-activity LazyColumn max 420dp; queued-request LazyColumn max 220dp.
- Compose UI tests verify scrolling to Recent agent activity and the Work Center shortcut.
- Initial PR CI #2023 failed two tests because plain JUnit left Build.FINGERPRINT null. Fixed with RobolectricTestRunner + @Config(sdk=[35]).
- Exact-head PR CI #2030 passed on head 8f3a14a3fa565f88dcaacf99d71121beacfd6fa4: Full 638/638, Lite 638/638, zero failures/errors/skips; Lint, APK assembly, source archive, diagnostics and APK artifacts passed.
- Lite SHA-256 9f3f8f826ec391c19484776beb5448f7485bf8c2daa69bc938656d6eaf4eeed5 (26 MB).
- Full SHA-256 93473ccbbd31b7b4de478917660ee9962ebc2fda2cb5900f0562df919bed7fea (48 MB).
- Artifact run https://github.com/rjmjr69/Nous/actions/runs/48633028376.
- Physical-phone/TalkBack acceptance remains outstanding.

# NOUS Build327 status — December 10, 2026

## Candidate

- PR: pending creation after source and documentation commits.
- Branch: `ui/build327-workcenter-config-regression`
- Base: `ui/build324-workcenter-accessibility-semantics` (Build324 candidate).
- Version: 1.10.314 / versionCode 327.
- Feature scope: Work Center adaptive-window and font-scale regression coverage.

## Why

Build323 established compact/medium/expanded layout breakpoints; Build324 added heading, button, metric and touch-target semantics. The remaining automated GUI gap is testing the actual rendered Compose surface while app-window width and font scale change, rather than testing only a pure breakpoint policy or isolated accessibility semantics.

## Implemented

- New `SignalLoomWorkCenterResponsiveConfigurationTest`.
- Uses a Compose `requiredSize` viewport and scoped `LocalDensity` override to simulate window width/height and font scale without a dependency upgrade.
- Exercises 320, 360, 393, 599, 600, 839, 840 and 1,200dp widths in one running composition, verifying resize recomposition and quick-access bounds.
- Exercises 1.0x, 1.3x, 1.5x and 2.0x font scales in compact layout.
- Exercises short landscape-like 360x400dp and 320x320dp windows.
- Verifies owner outcome review, navigation actions and recent activity remain scroll-reachable.
- Adds Build327 push workflow filter and Build324-targeted PR workflow filter.
- Bumps candidate metadata to 1.10.314 / code327.

## Research basis

Android's official Compose testing guidance provides `DeviceConfigurationOverride` to simulate window size and font scale changes within local UI tests. Android adaptive guidance says layout decisions must use app-available window width, which can change during split-screen, resize and fold/unfold transitions. Android's scalable-content guidance emphasizes testing reflow at larger text sizes rather than relying on horizontal panning.

References:
- https://developer.android.com/develop/ui/compose/testing/common-patterns
- https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- https://developer.android.com/develop/ui/compose/accessibility/scalable-content

## Validation

- Source/test change commit: 3af08b8aec17948db3ce16e19496bb4d91903077.
- Build/version and workflow changes committed separately.
- Exact-head Full/Lite tests, Android Lint and APK assembly pending.
- No physical TalkBack, foldable, external keyboard or phone acceptance is claimed.

## Next

1. Run exact-head CI and fix any Compose test/API or layout failures.
2. Add only evidence-backed source fixes if a viewport/font test exposes a defect.
3. Verify PR CI after final source head.
4. Keep the branch draft and stacked on Build324; no merge, signing or distribution.

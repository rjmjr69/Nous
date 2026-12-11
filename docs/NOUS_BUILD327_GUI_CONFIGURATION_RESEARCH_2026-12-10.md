# Build327 — Work Center adaptive configuration test research

Date: December 10, 2026

## Official Android guidance reviewed

### Compose test configuration overrides

Android's Compose testing guide documents `DeviceConfigurationOverride` as a test-only mechanism in newer Compose versions. The repository is pinned to Compose BOM 2024.12.01, where the `ForcedSize` and `FontScale` helpers used by current docs are not available. To avoid changing a broad dependency baseline just for tests, Build327 uses `Modifier.requiredSize` for the viewport and a scoped `LocalDensity` override for font scale. This exercises the Work Center's existing BoxWithConstraints and text-layout inputs using APIs already available in the pinned Compose version.

Source: https://developer.android.com/develop/ui/compose/testing/common-patterns

### App-window width, not device identity

Android's adaptive guidance classifies the width available to the app and notes that it can change during orientation changes, multitasking, folding/unfolding and window resizing. It recommends testing compact, medium and expanded breakpoints.

Source: https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes

### Font scaling and reflow

Android's Compose scalable-content guide explains font scaling and recommends testing layouts at larger user font scales. Reflow should keep text readable without horizontal panning.

Source: https://developer.android.com/develop/ui/compose/accessibility/scalable-content

## NOUS implementation mapping

- Build323 already implements compact (<600dp), medium (600–839dp) and expanded (>=840dp) Work Center layouts.
- Build324 already adds semantic heading, labeled action cards, meaningful metric announcements and touch-target tests.
- Build327 adds rendered-surface regression tests across narrow phones, breakpoints, expanded windows, large font scales and compact-height windows.
- The tests assert that quick-access controls remain inside the viewport and that owner-review and activity actions remain reachable by vertical scrolling.

## Limits

Robolectric/Compose tests do not replace physical TalkBack, keyboard navigation, split-screen on the owner's device, foldable hinge occlusion or actual OEM font rendering. These remain owner-device acceptance items.


> **Build327 CI correction:** Push CI #2298 found a missing Compose `Modifier` import after the DeviceConfigurationOverride API mismatch was corrected. Added in `ea40af9e12df42dfdc7b73574e1c6c2e3e6c21df`; prior run #2298 is not a pass and fresh exact-head validation is pending.

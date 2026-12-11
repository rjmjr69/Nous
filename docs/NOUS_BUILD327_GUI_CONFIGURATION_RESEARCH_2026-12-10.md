# Build327 — Work Center adaptive configuration test research

Date: December 10, 2026

## Official Android guidance reviewed

### Compose test configuration overrides

Android's Compose testing guide documents `DeviceConfigurationOverride` as a test-only mechanism for simulating device configurations locally. It exposes `ForcedSize` for available layout dimensions and `FontScale` for system text scale. Multiple overrides can be combined. This supports repeatable tests without adding a runtime dependency or requiring a separate physical device for each configuration.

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

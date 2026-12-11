# Build329 GUI research — compact-height owner attention

## Research question

How should the Signal Loom Work Center prioritize unresolved owner actions when the app window is short, such as landscape phones, split-screen or resizable windows?

## Official Android guidance

Android's window-size-class guidance independently classifies available width and height. Compact height is below 480dp. The guidance specifically notes landscape phones and open foldables can have medium width but compact height; the app should adapt to the window available to it, not assume the device's physical screen size. The window class can change while the app is running due to orientation, multitasking and fold/unfold.

Compose's BoxWithConstraints exposes parent maxWidth and maxHeight to a composable, allowing responsive behavior without introducing a new dependency. NOUS already uses BoxWithConstraints for Work Center width breakpoints, so Build329 uses the same mechanism for height.

## Design decision

When a compact-height window has an unresolved consequential action outcome or pending owner approval, place the existing Owner Control section immediately after the Work Center heading. This surfaces the existing owner review CTA before overview metrics and quick-access cards. The action itself is unchanged: outcome review opens the existing Tasks screen, and approval review opens the existing approval destination.

Do not promote the Owner Control section when no owner attention is pending. In that case, preserve the existing order. At medium/expanded heights, preserve the existing order even if attention is pending; the current layout has more vertical space.

This is an ordering adjustment, not a new sticky overlay or duplicated warning. The section is rendered exactly once. The same owner-session-redacted snapshot and existing callbacks are used; no additional private state is fetched or persisted.

## Validation design

- Policy boundary tests for 479dp versus 480dp.
- Compose/Robolectric test that checks the review action is above overview and quick access in a 360x400dp window.
- Compose/Robolectric negative-control test that checks normal section order when no owner attention exists.
- Existing Build327 width/font/compact-height tests continue to validate that controls remain measurable and scroll-reachable.

## References

- Android window size classes: https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- Compose layout constraints and BoxWithConstraints: https://developer.android.com/develop/ui/compose/layouts/basics
- Android adaptive app design: https://developer.android.com/develop/adaptive-apps/guides/get-started-with-adaptive-apps

## Limitations

Robolectric verifies the Compose layout contract but does not replace physical-device testing with TalkBack, keyboard-open, split-screen and actual landscape configurations. No claim is made that the current test covers every OEM window-management behavior.

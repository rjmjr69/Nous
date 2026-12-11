# NOUS Build323 status — December 10, 2026

## Candidate

- PR: https://github.com/rjmjr69/Nous/pull/76
- Branch: `ui/build323-workcenter-adaptive-breakpoints`
- Base: Build318 clean-mainline integration candidate PR #69, code head `c1209607d2300983ea8e61a3caefe0301086ca76`.
- Version: 1.10.310 / versionCode 323.

## Problem

The Work Center used only two layouts: compact below 600dp and wide at 600dp or above. Medium tablets, unfolded devices and expanded windows all received the same two-column layout. Very wide windows also allowed the content to stretch without a maximum width.

## Implemented

- Compact: below 600dp; stacked overview/route cards and one-column quick access.
- Medium: 600dp–839dp; overview/route cards side-by-side and two-column quick access.
- Expanded: 840dp and above; four quick-access actions in one row.
- Center the Work Center and cap content width at 1,440dp on large windows.
- Increase horizontal padding by layout class.
- Add policy tests for 599, 600, 839, 840 and 1,200dp breakpoints and expected quick-access columns.
- Use existing BoxWithConstraints and Compose primitives; no new dependency.

## Research

Android's official guidance defines compact width below 600dp, medium 600–839dp and expanded 840–1199dp. Layout should respond to the app's available window width, not the physical device size; responsive reflow and content max-width constraints help avoid stretched layouts.

- https://developer.android.com/develop/ui/views/layout/use-window-size-classes
- https://developer.android.com/design/ui/mobile/guides/layout-and-content/adapt-layout
- https://developer.android.com/develop/adaptive-apps/guides/support-different-display-sizes

## Validation

- Initial push CI #2232 found a Kotlin compile error: BoxScope alignment requires `Alignment`, not `Alignment.Horizontal`, and a duplicate Column wrapper caused cascading scope/brace errors.
- Corrected using `Alignment.TopCenter` and balanced the section nesting in commit `1eb5bc03219c7f6c61738bad841446d53c6dffce`.
- Fresh exact-head push CI #2234 is in progress. PR CI #2235 was initially cancelled after documentation-only branch updates, then restarted by rerunning the cancelled job; it is now queued/in progress and is not yet a pass. Full/Lite tests, Android Lint, debug APK assembly and artifacts are pending.

## Scope

Presentation only. No new navigation, tool, permission, provider, network, paid-use, owner authorization or background behavior. No merge, signing, distribution or physical-device acceptance.

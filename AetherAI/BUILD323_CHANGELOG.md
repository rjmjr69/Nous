# Build323 — adaptive Signal Loom Work Center

**Version:** 1.10.310 / versionCode 323  
**Base:** Build318 clean-mainline integration candidate, PR #69  
**Branch:** `ui/build323-workcenter-adaptive-breakpoints`

## Problem

The Work Center used a single 600dp breakpoint. Medium and expanded windows therefore shared the same two-column summary and two-by-two quick-access layout, while very wide windows stretched content without a maximum width.

## Implemented

- Compact width: below 600dp, stack summary cards and show quick-access actions in one column.
- Medium width: 600dp–839dp, show summary cards side-by-side and quick-access actions in two columns.
- Expanded width: 840dp and above, show four quick-access actions in one row.
- Cap Work Center content width at 1,440dp and center it on larger windows.
- Adjust horizontal padding by layout class.
- Extend policy tests at 599/600/839/840/1,200dp, including column counts and maximum content width.
- Use existing BoxWithConstraints and Compose primitives; no new adaptive dependency.

## Research

Android's official window size guidance defines compact below 600dp, medium 600–839dp, and expanded 840–1199dp. It emphasizes basing layout decisions on available app-window width, not physical device size, and testing at breakpoints. Android adaptive design guidance also recommends reflow and content max-width constraints rather than stretching content.

- https://developer.android.com/develop/ui/views/layout/use-window-size-classes
- https://developer.android.com/design/ui/mobile/guides/layout-and-content/adapt-layout
- https://developer.android.com/develop/adaptive-apps/guides/support-different-display-sizes

## Scope

Presentation only. No new navigation, tool, permission, provider, network, paid-use, owner authorization or background behavior.

## Validation

Exact-head Full/Lite tests, Android Lint, debug APK assembly and artifacts are pending.

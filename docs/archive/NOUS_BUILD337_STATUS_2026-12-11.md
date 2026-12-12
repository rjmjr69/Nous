# NOUS Build337 — current-main Work Center responsive regression matrix

**Date:** December 11, 2026  
**Branch:** `test/build337-workcenter-responsive-mainline`  
**Base:** current main after Build335 and Build336 merges  
**Status:** Clean test port committed; fresh exact-head CI pending.

## Purpose

Build335 integrated the adaptive Work Center and accessibility improvements. Build337 ports the previously validated Build327 responsive configuration test from its old Build324 stack onto current main so the current Work Center is checked across compact, medium and expanded widths and larger font scales.

## Coverage

- Widths: 320, 360, 393, 599, 600, 839, 840 and 1,200dp.
- Font scales: 1.0x, 1.3x, 1.5x and 2.0x.
- Compact landscape-like viewports: 360x400dp and 320x320dp.
- Verifies all four quick-access actions remain measurable and within the simulated viewport after vertical scrolling.
- Verifies owner outcome review and recent activity remain reachable at large font scales.
- Uses test-only `requiredSize` and scoped `LocalDensity` overrides; no Compose BOM upgrade or runtime dependency added.

## Historical validation

Original PR #80 Build327 passed push CI #2328 and PR CI #2329 on its old Build324-based head `00e68cfa88eff4d8f58744c9d7277df4cfe39f70` (648 Full and 648 Lite tests, Android Lint and Full/Lite debug APK assembly). These results do not validate this clean current-main port.

## Current validation

Fresh exact-head push/PR CI must pass Full/Lite tests, Android Lint and Full/Lite debug APK assembly. No current-head pass is claimed.

## Scope and safety

Test-only. No production UI behavior, navigation, permissions, provider behavior, network calls, agent execution, owner authorization, background work or paid behavior. Physical TalkBack, keyboard, split-screen and owner-device acceptance remain separate.

## Research

- https://developer.android.com/develop/ui/compose/testing/common-patterns
- https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- https://developer.android.com/develop/ui/compose/accessibility/scalable-content

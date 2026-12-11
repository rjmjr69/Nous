# NOUS Build329 status — December 11, 2026

## Candidate

- PR: pending creation after source and documentation review.
- Branch: `ui/build329-compact-height-owner-attention-priority`.
- Base: Build327 PR #80, branch `ui/build327-workcenter-config-regression`, exact validated head `00e68cfa88eff4d8f58744c9d7277df4cfe39f70`.
- Version: 1.10.316 / versionCode 329.
- Source changes: Work Center owner-control ordering, policy tests, responsive configuration tests, version metadata and CI branch filters.

## Feature

Android classifies available app-window height below 480dp as compact height. Build329 uses the existing BoxWithConstraints parent to detect this condition. When unresolved consequential outcomes or pending approvals exist, the existing Owner Control section is moved immediately below the Work Center heading. This makes urgent review reachable sooner in short landscape, split-screen and resizable windows without hiding or changing the normal content.

If the window is at least 480dp high, or there is no pending owner attention, the original section order is preserved. Existing owner-session redaction remains upstream and unchanged.

## Tests added

- Compact-height policy boundary: 320/479dp compact; 480/900dp non-compact.
- Compose/Robolectric: urgent owner review precedes overview and quick access at 360x400dp.
- Compose/Robolectric: normal quick-access-before-owner-control order is preserved when no review is pending.
- Existing Build327 configuration coverage remains in the stack: widths 320/360/393/599/600/839/840/1200dp, font scales 1.0x/1.3x/1.5x/2.0x and compact-height reachability.

## Validation

- Build327 base exact-head push #2328 and PR #2329 passed, 648 Full and 648 Lite tests, Lint and Full/Lite APK assembly.
- Build329 source changes are committed; exact-head Build329 Full/Lite, Lint and APK CI have not yet completed.
- No APK or green Build329 CI result is claimed.
- Physical TalkBack, font scaling, split-screen and landscape acceptance remain owner-device gates.

## Scope

Presentation priority only. No new actions, navigation destinations, permissions, provider behavior, network requests, owner-session policy, agent execution, automatic retry or background work. Draft-only; no merge, signing or distribution authorization.

## Research

- Android window-size classes classify compact height as below 480dp and recommend basing adaptation on app-window dimensions, which can change during orientation, folding and multi-window resizing:
  https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- Compose BoxWithConstraints exposes parent measurement constraints to select responsive layouts:
  https://developer.android.com/develop/ui/compose/layouts/basics


## December 11 validation correction

Initial exact-head PR CI #2345 completed 651 Full tests and found three assertion failures. Two new tests compared `boundsInRoot` for scrollable children that may be outside the viewport; clipping made the coordinate comparison unreliable. An inherited accessibility test expected all three Work Center metrics to be simultaneously displayed, but compact-height owner priority moves the metrics lower. The implementation retains a scrollable column; each metric remains reachable.

Corrections: centralized `shouldPrioritizeOwnerControl(heightDp, unresolvedActionOutcomes, pendingApprovals)`; added policy tests for 479/480dp and attention/no-attention cases; changed section-order tests to use Compose `getUnclippedBoundsInRoot()` rather than clipped viewport bounds; changed accessibility tests to scroll to each metric before asserting visibility. Exact-head push #2355 and PR #2356 PASSED on code-bearing commit `57fba4117502e8c36fb360af6fa2ae6a86ba2a53`: Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive, diagnostics and test/lint report uploads succeeded. Build329 is CI-validated. Physical-device TalkBack, landscape, keyboard-open and split-screen acceptance remains outstanding. PR #82 remains draft/open and unmerged.

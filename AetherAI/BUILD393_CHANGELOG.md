# Build393 — compact conversation controls

**Version:** 1.10.339  
**Version code:** 393  
**Base:** Build392 GUI candidate, stacked on Build391 recovery work.

## GUI refinement

- Reorganized the conversation overflow menu so response-mode choices (Smart, Free Only, Fastest, Reasoning) are hidden under a single expandable **Response mode** row.
- Reorganized response-text controls (smaller, larger, reset) under a separate expandable **Response text** row.
- Only one submenu group can be expanded at a time.
- The active routing mode remains visible in the collapsed row; the selected mode is marked in the expanded list.
- Reset-to-100% is disabled when response text is already at its default size.
- Dismissal and every menu action close the menu and reset both groups to collapsed, so an expanded section cannot unexpectedly persist into the next conversation-menu opening.
- This reduces the default menu height while retaining the controls added in Build392.

## Validation status

- GUI implementation commit: `383d867bff8b0aecd266be63b0c57eb9dc3b03f8`.
- Version bump commit: `bb61422b3595b03bb6a5539902cccd450e4b1ed6`.
- PR #269 is the intended draft review target; no merge is performed here.
- Android tests, Kotlin compilation, Full/Lite APK assembly and device acceptance are pending. The existing build workflow currently filters pull requests to `main`, while this GUI work remains stacked on the recovery line.
- No installable APK or physical-device acceptance is claimed.
- Build380 remains untouched.

## Acceptance checklist

- Open the conversation menu: only the two collapsed response-control rows are visible.
- Expand Response mode: all four choices are visible and the current choice is marked.
- Expand Response text: smaller/larger/reset actions are visible and the mode list collapses.
- Dismiss the menu: both groups reset to collapsed.
- Verify the menu remains usable at 200% font scale and on a 360dp-wide display.

## Integration repair note

- Integration review found the `Header` composable declaration had been dropped from the Build392 source during the earlier GUI branch split. Restored the `@Composable private fun Header(title: String, ...)` declaration in this branch without changing its existing workspace-menu behavior.
- This is a source-correctness repair only. Full/Lite Gradle tests, Kotlin compilation, lint, R8, APK assembly and physical-device acceptance are still required before merge or release.

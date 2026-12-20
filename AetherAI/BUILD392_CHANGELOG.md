# Build392 — conversation-first GUI refinement

**Version:** 1.10.338  
**Version code:** 392  
**Base:** Build391 recovery candidate PR #266, with GUI work stacked through PRs #267 and #268.

## Visible GUI changes

- Moved Smart, Free Only, Fastest and Reasoning selection out of the separate row beneath the chat header and into the compact conversation overflow menu. Existing routing state and selection behavior are preserved.
- Kept the chat header focused on NOUS identity, conversation title and one overflow affordance; the routing selector no longer occupies a persistent row above the composer.
- Unified assistant-response text zoom around one conversation-level scale. Pinch gestures change assistant response text only; user message text and app chrome remain at their normal size.
- Persisted the response-text scale in the existing `aether_settings` preferences and restore it when the chat is recreated or the app is reopened.
- Double-tap resets response text to 100%.
- Added accessible overflow-menu actions to make response text smaller/larger or reset it without requiring a pinch gesture.
- Reduced preference writes during pinch gestures: changes are accumulated while the gesture is active and persisted once when the gesture ends.
- Added policy regression tests for response zoom bounds and invalid gesture factors.

## Validation and delivery status

- Source implementation commits: `973c5fa730073a5524ec6c9a7ded62539afccec9`, `ab9e6fc092b12ea31a5221c91fe86f45a1085db2`, `eddf05f399104873ec6a5a56e3993c9a03a09875`, `071046e0bd8a5d9fd77bd330ca003c8785938124`, `7f57f6e41d74e6ce1df21ae5963cc6b82c37336d`, `1c54bc822ee25362899e9b3cdc086a2e29e445a2`, `5cd7f0d56b896be002df173f5acd0883d4e51d88`.
- PR #267 and PR #268 remain draft and unmerged.
- Docs hygiene has passed on the stacked PR heads. The repository's Android build workflow is configured only for pull requests targeting `main`; these stacked PRs target the recovery branch and therefore have not received Android Gradle tests, Kotlin compilation, Full/Lite APK assembly, or artifact validation.
- No APK is claimed. No screenshot-based visual acceptance or Galaxy S23 acceptance has been performed.
- No merge, production signing change, secret change, or Build380 replacement has occurred.

## Next validation gates

1. Reconcile the GUI candidate with the Build391 recovery branch and run exact-head Full/Lite tests, Kotlin compilation, lint, R8 and APK assembly.
2. Verify response zoom persistence, reset, 0.8x–2.4x limits, and TalkBack-accessible menu controls on emulator and physical Galaxy S23.
3. Capture before/after screenshots at identical 360dp and 393dp phone widths.
4. Preserve Build380 and keep the GUI PR draft until exact-head CI and owner acceptance pass.

## Integration repair note

- Integration review found the `Header` composable declaration had been dropped from the Build392 source during the earlier GUI branch split. Restored the `@Composable private fun Header(title: String, ...)` declaration in this branch without changing its existing workspace-menu behavior.
- This is a source-correctness repair only. Full/Lite Gradle tests, Kotlin compilation, lint, R8, APK assembly and physical-device acceptance are still required before merge or release.

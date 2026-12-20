# Build394 — runtime-aware NOUS busy mark

**Version:** 1.10.340  
**Version code:** 394  
**Base:** Build393 compact conversation controls.

## GUI refinement

- Replaces the generic spinner in the real active-thinking row with the existing NOUS brand mark.
- Uses a restrained opacity pulse only while the busy row is composed for an active request.
- Reads Android's animator-enabled setting through `ValueAnimator.areAnimatorsEnabled()`; when system animations are disabled, the mark remains static.
- Idle screens and ordinary logo instances remain unchanged and static.
- Adds a semantic status description: “NOUS is working”.
- Adds a pure motion policy and unit tests confirming idle never animates and active work animates only when system animations are enabled.
- No new dependencies, fake progress, extra polling or changes to provider/task execution.

## Validation status

- Runtime mark implementation: `5d840b7fbe13635cadde0cbd9cd75d1b61c4f7dc`.
- Motion policy: `2e821687045bf3e0a19e14ecc9ea2a891d7b6d8f`.
- Policy tests: `edd09a6ab4052e56096da73f349a746b1ea879bb`.
- Build version commit: `faee6c5727d6e8b2557628b4f3b32e69be0baa3c`.
- Android tests, Kotlin compilation, Full/Lite APK assembly and device accessibility acceptance remain pending.
- No physical-device acceptance or installable APK is claimed.
- Build380 remains untouched.

## Acceptance checks

1. With system animations enabled, the real busy mark pulses during an active request.
2. When the request stops, the busy row disappears and no animation remains.
3. With Android animations disabled, the same status mark remains static and the status remains readable.
4. Idle welcome and non-busy logo marks remain static.

## Integration repair note

- Integration review found the `Header` composable declaration had been dropped from the Build392 source during the earlier GUI branch split. Restored the `@Composable private fun Header(title: String, ...)` declaration in this branch without changing its existing workspace-menu behavior.
- This is a source-correctness repair only. Full/Lite Gradle tests, Kotlin compilation, lint, R8, APK assembly and physical-device acceptance are still required before merge or release.

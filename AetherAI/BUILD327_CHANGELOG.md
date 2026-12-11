# Build327 — Signal Loom Work Center configuration regression coverage

Version: 1.10.314 / versionCode 327

## Roadmap feature

Strengthens the Android GUI and Signal Loom workstream by validating the actual Work Center Compose surface under changing app-window widths, font scales and compact landscape height.

## Added

- Compose/Robolectric configuration tests using a scoped LocalDensity font-scale override and requiredSize window harness; this avoids upgrading the pinned Compose BOM.
- Dynamic window-resize coverage at 320, 360, 393, 599, 600, 839, 840 and 1,200dp.
- Assertions that all four quick-access actions remain measurable and inside the viewport after scrolling.
- Large-font coverage at 1.0x, 1.3x, 1.5x and 2.0x.
- Compact landscape coverage at 360x400dp and 320x320dp.
- Reachability checks for unresolved-outcome review and recent activity under larger fonts.
- No new production dependencies or runtime behavior.

## Scope and safety

Test-only UI hardening. No new navigation, data access, permissions, provider behavior, network calls, agent execution, owner authorization or background work. Existing owner-session privacy and no-auto-retry behavior are unchanged.

## Validation

Pending exact-head Full/Lite tests, Android Lint and Full/Lite debug APK assembly. Physical TalkBack and device resize acceptance remain separate.


## Validation correction
The first exact-head run found DeviceConfigurationOverride.ForcedSize/FontScale unavailable in the pinned Compose BOM. The test harness now uses existing Compose primitives only.

## Second validation correction
Push CI #2298 exposed a missing `androidx.compose.ui.Modifier` import in the test-only viewport harness. Added in commit `ea40af9e12df42dfdc7b73574e1c6c2e3e6c21df`; fresh exact-head validation pending.

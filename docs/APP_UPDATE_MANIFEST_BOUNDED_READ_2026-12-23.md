# Android 26-compatible bounded update-manifest reader — 2026-12-23

## CI finding

The latest Jarvis validation run `51206323650` completed 2,142 Full/Lite unit tests with zero test failures and the process-death/no-replay run `51206323678` passed. Android CI then failed at `lintFullDebug` because `AppUpdateManager.kt` used `InputStream.readNBytes`, which requires API 33 while NOUS supports API 26.

## Correction

- Replaced `readNBytes` with an explicit bounded `InputStream.read(byte[], offset, length)` loop.
- Reads at most `MAX_MANIFEST_BYTES + 1` bytes, preserving the existing 256 KiB oversize rejection.
- Handles zero-byte reads by attempting one single-byte read so the loop always progresses.
- Uses `ByteArrayOutputStream` and `InputStream` APIs available on the app's minimum API level.
- Added tests for exact limit-plus-one behavior and short input preservation.

## Commits

- Implementation: `58d09f785af6d395c175b1bffbf8e86d60eeb38e`.
- Tests: `8fedf00c7d01fa9a282a748444082bfe330ad8a4`.
- Test import correction: `923a91a7d6194cb3652ea96a1253340876c54e17`.

## Validation

The lint failure and prior green test/process-death runs are historical for the older source head. Exact-head Full/Lite, lint, responsive/accessibility, process-death, docs and continuity validation are pending on the corrected source. No APK is approved or installable from this checkpoint.

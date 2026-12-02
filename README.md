

## Current development status

- Latest verified CI APKs: Build205 (1.10.159) and Build206 (1.10.160); see [Build History](docs/NOUS_BUILD_HISTORY.md) for exact test counts, hashes, artifacts and device-test caveats.
- Active feature branch: `feature/build207-research-workspace` (Research & Engineering Workspace).
- The Android project source is currently assembled from the versioned source ZIP by the CI patch pipeline. Build-specific patch scripts and regression tests live under `ci/`.
- Project continuity and decision records are indexed in [docs/NOUS_START_HERE.md](docs/NOUS_START_HERE.md). The conversation archive is a consolidated knowledge digest, not a verbatim transcript export.


Build207 first CI attempt compiled and produced an APK, but its test gate exposed a Robolectric SDK ceiling mismatch (Robolectric 4.14.1 max API 35 vs app target SDK 37). The persistence test has been corrected to use an in-memory SharedPreferences fake. See [Build History](docs/NOUS_BUILD_HISTORY.md) and [Master Handoff](docs/NOUS_MASTER_HANDOFF.md). Do not treat the first Build207 APK as a verified build.

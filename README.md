

## Current development status

- Latest verified CI APK: Build207 (1.10.161); Build208 (1.10.162) is staged and awaits CI verification. see [Build History](docs/NOUS_BUILD_HISTORY.md) for exact test counts, hashes, artifacts and device-test caveats.
- Active feature branch: `feature/build207-research-workspace` (Research & Engineering Workspace).
- The Android project source is currently assembled from the versioned source ZIP by the CI patch pipeline. Build-specific patch scripts and regression tests live under `ci/`.
- Project continuity and decision records are indexed in [docs/NOUS_START_HERE.md](docs/NOUS_START_HERE.md). The conversation archive is a consolidated knowledge digest, not a verbatim transcript export.


Build207 first CI attempt compiled and produced an APK, but its test gate exposed a Robolectric SDK ceiling mismatch (Robolectric 4.14.1 max API 35 vs app target SDK 37). The persistence test has been corrected to use an in-memory SharedPreferences fake. See [Build History](docs/NOUS_BUILD_HISTORY.md) and [Master Handoff](docs/NOUS_MASTER_HANDOFF.md). Do not treat the first Build207 APK as a verified build.


## Latest verified Build207 result

NOUS 1.10.161 / Build207 passed GitHub Actions run #425: 41 suites, 172 tests, zero failures/errors/skips. Debug APK: 45,946,954 bytes; SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`. The APK artifact is attached to [run #425](https://github.com/rjmjr69/Nous/actions/runs/46984617793). Owner phone testing is still pending; it is not a release build.


## Build208 status — CI verified

NOUS 1.10.162 / Build208 passed [GitHub Actions run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735): 42 suites, 175 tests, zero failures/errors/skips. Debug APK: 45,963,338 bytes (43.83 MiB), SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. Its development signing certificate matches Build205–207. Owner phone acceptance is pending; this is not a release build.

Build208 adds an owner-triggered, bounded Research source preview with requested/final URL, retrieval time, excerpt, excerpt hash and separate review status. No background crawling or new runtime dependency was added.


Build208 (NOUS 1.10.162 / code 208) stages an owner-triggered source preview in the Research workspace. It reuses existing HTML extraction, records requested/final URL, retrieval time, bounded excerpt and excerpt SHA-256, and keeps retrieval state separate from owner review. Redirects are manually limited and every hop is checked against local/private destinations; response size is capped at 1 MiB. Existing Build207 records migrate from schema v1. The patcher passed local syntax and two-pass idempotency checks. Local Gradle could not download Gradle 9.3.1 because DNS/network access to services.gradle.org was unavailable. GitHub Actions is the authoritative next compile/test/APK gate; Build208 is not yet verified.


## Build209 development status

Build209 (NOUS 1.10.163 / code 209) is implementing the OpenRouter client tool-calling protocol: model capability detection, bounded structured tool-call parsing and router event propagation. This is protocol groundwork only; no model-requested function is executed yet. Build210 will connect app-owned tools and approvals; Build211 will add persistent jobs using existing WorkManager. GitHub Actions [run #427](https://github.com/rjmjr69/Nous/actions/runs/46992784375) is running. Build208 remains the latest verified APK until Build209 passes CI.

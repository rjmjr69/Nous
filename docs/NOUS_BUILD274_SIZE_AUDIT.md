# Build274 — Full/Lite dependency size audit

**Branch:** `chore/build274-size-audit`  
**Base:** verified Build270 commit `317db74dfc8530e327a86b84cdb518ea0959f7b7`  
**Scope:** CI-only diagnostics. No app source, dependencies, version code or permissions changed.

## Why
NOUS must stay lightweight while capabilities grow. Existing CI already measures Full/Lite APK bytes and runs `apk_size_report.py`; this branch adds a side-by-side Gradle runtime dependency graph inventory.

## What it does
- Captures `fullDebugRuntimeClasspath` and `liteDebugRuntimeClasspath` dependency graphs.
- Compares shared, Full-only, Lite-only and multiple-version module coordinates.
- Appends a compact report to the GitHub Actions summary.
- Treats graph capture as non-blocking diagnostics so a configuration-name mismatch does not stop APK builds.
- Does not install an additional SDK or runtime library.

## Limitations
The dependency graph is not an APK attribution report. R8 may remove unused classes, and APK packaging/native assets can dominate actual size. Pair this with the existing APK Analyzer report and exact Full/Lite APK sizes. A release-optimized build and AAB split analysis remain separate future work.

## Validation
See CI run for this branch. The report parser is standard-library Python only. No extra Python packages are installed.

## Initial run #1066 — CI passed
Run ID `47596313751` completed the Full/Lite APK build, unit tests, CodeQL, Android Lint and artifact packaging successfully.

### APK Analyzer measurements
- Full: 48,889,001 bytes (46.62 MiB).
- Lite: 26,075,119 bytes (24.87 MiB).
- Lite saves 22,813,882 bytes (~46.7%).
- Full includes `lib/arm64-v8a/liblitertlm_jni.so` at 21.64 MiB; Lite excludes it.
- DEX is approximately 23 MiB in both variants.

### Parser correction
The initial report parser treated requested versions as resolved versions and merged Full/Lite version differences into one conflict list. It has been corrected to:
- use the selected version to the right of Gradle's `->`;
- exclude dependency constraints marked `(c)`;
- compare modules by group/artifact;
- report Full-only/Lite-only modules separately from version differences between variants.

Manual parse of run #1066 raw dependency graphs found 163 Full modules, 162 Lite modules, 162 shared modules, one Full-only module (LiteRT-LM), no Lite-only module, and three shared modules with differing selected versions across flavors (Gson, Error Prone annotations, Kotlin reflect). No module has multiple selected versions within either flavor.

Corrected parser rerun #1073 (ID `47597597803`) is in progress. Recheck its report artifact before treating the corrected summary as CI-verified.

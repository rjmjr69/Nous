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

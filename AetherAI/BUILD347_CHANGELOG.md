# Build347 — LiteRT-LM release and Maven publication verification

**Date:** December 11, 2026  
**Status:** Dependency upgrade blocked by Maven publication lag; current dependency retained.

## Finding
- Upstream LiteRT-LM GitHub source tag v0.20.2 was released December 9, 2026.
- The Android Gradle coordinate com.google.ai.edge.litertlm:litertlm-android:0.20.2 is not yet resolvable from the configured Google Maven repository. Exact-head CI failed at dependency resolution with ModuleVersionNotFoundException.
- Upstream Kotlin Android integration docs direct consumers to Google Maven and the litertlm-android artifact; they distinguish Android AAR releases from GitHub source/CLI releases.
- The currently resolvable latest Android Maven artifact is 0.19.1. Therefore the production dependency remains 0.19.1; do not use dynamic latest.release in a reproducible build.

## Change
No dependency version change. This branch preserves 0.19.1 and documents the publication mismatch so it is not retried as a blind upgrade.

## Next check
Revisit when Google Maven publishes 0.20.2. Then test Full-only dependency resolution, Kotlin metadata, native ARM64 libraries, model compatibility, CPU/GPU/NPU execution, memory, thermals and Lite exclusion.
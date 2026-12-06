# NOUS App Size, Compression and Modular Delivery Policy
**Date:** 2026-12-06  
**Status:** Adopted engineering policy; implementation changes require measured CI evidence.

## Product requirement
NOUS must remain as small, fast, low-bandwidth and low-storage as practical. Do not add a dependency, native runtime, bundled model, asset pack, SDK or service merely because it is convenient. Every addition must justify its APK, download, RAM, startup, battery, network and maintenance cost.

## Current measured baseline
Build270 Full debug APK: 48,889,001 bytes (46.62 MiB).  
Build270 Lite debug APK: 26,075,115 bytes (24.87 MiB).  
Lite is 22,813,886 bytes / approximately 46.7% smaller than Full.  
Build271 and Build272 CI artifacts were produced at approximately 48.9 MB Full and 26.1 MB Lite; these are debug APK sizes, not optimized release download sizes. Measure release/AAB and per-device split size before making a final size claim.

## What the latest APK breakdown tells us
Build272's actual APK Analyzer report is more informative than the total sizes:
- Full debug: 48,905,385 bytes. Stored contents: DEX 23.10 MiB (49.6%), native libraries 21.65 MiB (46.5%), resources 1.77 MiB (3.8%), assets 0.05 MiB.
- Lite debug: 26,091,499 bytes. Stored contents: DEX 23.00 MiB (92.5%), resources 1.77 MiB (7.1%), assets 0.05 MiB, native libraries 0.01 MiB.
- Full's largest single entry is `lib/arm64-v8a/liblitertlm_jni.so` at 21.64 MiB. Lite excludes it. This accounts for almost all the Full/Lite size gap.
- Both variants still carry about 23 MiB of compressed DEX. Therefore, further large savings will not come from image compression alone. The next meaningful target is measured release R8 shrinking and dependency/DEX analysis.
- Current `app/build.gradle.kts` already sets release `isMinifyEnabled = true` and `isShrinkResources = true`. This is configured, but the current APK reports are debug builds. We still need a measured, optimized release-like build and AAB split-size analysis. No production signing is authorized for this audit.
- Resource/asset optimization is still worthwhile, but the main logo/foreground images total about 1 MiB uncompressed; expected gains are much smaller than the optional local inference native runtime.

## Preferred techniques, in order
1. **Reuse Android platform capabilities first.** Prefer platform APIs already on supported Android versions over adding a third-party library for a small utility. Use Android ImageDecoder for supported image formats, system biometric/credential APIs, WorkManager only for bounded scheduled work, and AndroidX already present where appropriate.
2. **Use existing app dependencies before adding new ones.** Audit Gradle dependency graph and APK contents. Avoid duplicate JSON, HTTP, image, crypto, coroutine, serialization, or UI stacks. Exclude unused transitive artifacts only when tests prove they are unnecessary.
3. **Keep providers remote and modular by protocol.** OpenRouter, Gemini, Pollinations and other inference providers should use small HTTP/API adapters and a shared transport/serialization stack. Do not bundle model weights or vendor server-side runtimes into the app. Catalog metadata should be fetched/cached, not copied into a large static asset.
4. **Make optional heavy capabilities genuinely optional.** Keep local inference engines, advanced media codecs, large diagnostics, and rarely used features out of Lite/base package when not required. Evaluate a separate Full APK and Play Feature Delivery module for eligible Play-distributed builds.
5. **Compress assets.** Prefer WebP/AVIF where supported by the actual image pipeline, vector drawables for small icons, and generated Compose/vector primitives for simple shapes. Avoid frame-by-frame raster animation and duplicate density assets. Keep large reference images and debug captures outside the install package.
6. **Measure the already-configured release R8/resource shrinking.** The current app Gradle file already enables `isMinifyEnabled = true` and `isShrinkResources = true` for release. Do not blindly toggle it. Verify the AGP/R8 versions, build an unsigned optimized release-like artifact in CI without production signing, inspect R8 usage/mapping and APK contents, and run reflection/serialization/provider smoke tests. Use narrowly scoped keep rules; do not disable shrinking globally to fix one reflection issue.
7. **Measure every change.** Preserve baseline APK/AAB bytes, DEX count, native library inventory, resource sizes, dependency tree, and install-size estimates. Compare before/after on CI. No size reduction claim without artifacts and measurements.

## Library linking vs downloading code
"Link to a library" can mean several different things:
- A Maven/Gradle dependency is resolved during build, but any runtime classes retained by R8 are packaged into the app. It does not make those classes magically available on a phone without installation.
- Android platform APIs are provided by the OS and do not need to be bundled as a third-party runtime.
- An HTTPS API/service can provide remote capability without embedding its implementation in the APK. This is preferred for AI inference and server-side processing, subject to user privacy, cost, availability and network constraints.
- Google Play App Bundles can deliver device-specific splits; Play Feature Delivery can defer genuinely optional features. This is the approved path for downloadable executable feature modules in Play-distributed builds, not arbitrary remote JAR/DEX downloads.
- Do not dynamically download and execute DEX/JAR/native libraries from arbitrary servers. Android security guidance discourages remote code loading, and Google Play policy restricts downloading executable code outside Google Play. This would also undermine reproducible builds, reviewability and owner trust.

## Full/Lite split policy
- Lite must not package local inference native binaries or optional heavy runtime dependencies unless the owner explicitly chooses that profile.
- Full may include optional local runtime integration only when enabled, with separate size and device compatibility evidence.
- Shared provider routing, chat, owner controls, encrypted task state and essential safety must not fork into incompatible implementations.
- Do not add a runtime just to advertise a capability. Add it only when a working, tested feature requires it.

## Proposed CI size gates
- Publish Full and Lite APK byte sizes and SHA-256.
- Publish dependency insight and APK Analyzer breakdown (DEX, resources, assets, native libraries).
- Fail if Lite unexpectedly includes the local inference JNI library.
- Flag new direct/transitive dependencies and require a short rationale plus measured delta.
- Track size regression against previous verified build; start with warning threshold, then ratchet down only after baseline stability.
- Add an optimized release candidate build and smoke test before release signing.
- Preserve mapping files and retrace metadata securely for release diagnostics.

## Official research
- Android app size: https://developer.android.com/topic/performance/reduce-apk-size
- R8 optimization: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- Keep-rule precision: https://developer.android.com/topic/performance/app-optimization/keep-rules-overview
- Play Feature Delivery: https://developer.android.com/guide/playcore/feature-delivery
- On-demand module UX: https://developer.android.com/guide/playcore/feature-delivery/ux-guidelines
- Android dynamic code loading security: https://developer.android.com/privacy-and-security/risks/dynamic-code-loading
- Google Play Device and Network Abuse policy: https://support.google.com/googleplay/android-developer/answer/16559646

## Owner approval boundaries
This policy does not authorize new paid APIs, downloaded executable code, release signing, Play publication, or silent feature removal. Optional module downloads must be transparent, user-initiated or explicitly enabled, and reversible where supported.

## Build274 measured Full/Lite baseline — run #1066

Build274's diagnostic artifacts contain APK Analyzer and Gradle runtime dependency reports for the Build270 baseline:
- Full debug APK: **48,889,001 bytes (46.62 MiB)**.
- Lite debug APK: **26,075,119 bytes (24.87 MiB)**.
- Lite is **22,813,882 bytes (~46.7%) smaller**.
- Full stores about **23.08 MiB of DEX** and **21.65 MiB of native libraries**. The largest native entry is `lib/arm64-v8a/liblitertlm_jni.so` at **21.64 MiB**.
- Lite stores about **22.98 MiB of DEX** and only about **0.01 MiB of native libraries**. This confirms that the optional local inference JNI library explains almost all of the Full/Lite size gap.
- Resources are about 1.77 MiB in both variants; image/asset compression alone cannot remove the 21.64 MiB native runtime.

### Corrected dependency graph interpretation
The first comparison parser incorrectly treated Gradle's requested versions as resolved versions and combined Full/Lite version differences as duplicate copies. We re-parsed the raw Gradle graphs using the selected version after `->`, excluded `(c)` constraints, and compared module identities separately:
- Full: **163 resolved modules**.
- Lite: **162 resolved modules**.
- **162 modules are shared**.
- The one Full-only module is `com.google.ai.edge.litertlm:litertlm-android:0.19.1`.
- No Lite-only modules.
- Three shared modules use different selected versions between Full and Lite: Gson, Error Prone annotations, and Kotlin reflect. This is a variant difference, not evidence of duplicate versions inside either APK.
- There are many requested-to-selected upgrades in the dependency tree. These are normal Gradle conflict-resolution results and must not be reported as duplicate packaged libraries.

The parser was corrected in `ci/dependency_size_report.py`; run #1073 is regenerating the CI artifact with the corrected report. Do not rely on the first run's "multiple versions" section.

### Next size work
1. Inspect the corrected Build274 report from run #1073.
2. Trace the three Full/Lite version differences to the dependency declarations that introduce them. Do not force a downgrade or global resolution strategy without compatibility tests.
3. Build unsigned optimized release-like Full/Lite variants with the already-enabled R8/resource shrinking, then compare APK Analyzer and AAB split download sizes. Do not use production signing for size experiments.
4. Keep local inference optional. Any future on-demand delivery must be a genuine optional feature module and use Play Feature Delivery/AAB; do not download executable DEX/JAR/native code from an arbitrary server.
5. Preserve Lite's exclusion of the 21.64 MiB LiteRT-LM JNI library.

## Build276 size discipline
Build276's adaptive workspace uses the already-present Compose Material 3 components, Android's current window Configuration and a pure Kotlin width/height policy. It adds no runtime library, asset pack, SDK, native binary or downloadable executable. The UI's route inspector is read-only and uses existing message metadata.

## R8 and release optimization research
The Build274 environment report confirms Android Gradle Plugin **9.1.1** and Gradle **9.3.1**. The app's release build already sets `isMinifyEnabled = true`, `isShrinkResources = true`, and `proguard-android-optimize.txt`. Therefore, the next step is measurement—not blindly toggling shrink settings.
- AGP 9.0+ integrates optimized resource shrinking when optimization is enabled; the current 9.1.1 toolchain is new enough. Verify the actual release task output and R8 usage/mapping before attributing size savings.
- Build unsigned release-like Full/Lite artifacts in CI without production signing, inspect R8 usage/mapping and APK Analyzer output, and run reflection/serialization/provider smoke tests.
- Android's R8 guidance: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization/
- Incremental optimization guidance: https://developer.android.com/topic/performance/app-optimization/adopt-optimizations-incrementally
- Baseline Profiles are a later startup/scroll performance optimization, not a replacement for size analysis: https://developer.android.com/topic/performance/baselineprofiles/overview


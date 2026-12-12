# Build359 — AppFunctions SDK/KSP compile and size proof

**Branch:** `integration/build359-appfunctions-sdk-compile-proof`  
**Base:** current main  
**Scope:** toolchain/dependency proof only. No service, manifest component, permission, function declaration or runtime behavior is added.

## Dependencies
- `androidx.appfunctions:appfunctions:1.0.0`
- `androidx.appfunctions:appfunctions-compiler:1.0.0` through KSP
- `androidx.appfunctions:appfunctions-testing:1.0.0` in test scope
- KSP Gradle plugin 2.3.15

## Compatibility research
Official Kotlin KSP docs list 2.3.15 as supporting Kotlin Gradle Plugin 2.3.20–2.4.x, AGP 8.13+, Gradle 8.13+, and JDK 17+. NOUS uses Kotlin plugin 2.4.21, AGP 9.1.1, Gradle 9.3.1 and Java 21 CI, so the declared toolchain is within the documented range.
Official Android AppFunctions integration requires compileSdk 37+, AGP 9.1.0+ and runtime Android 16/API 36+. NOUS already meets the compile-time requirements.

References:
- https://kotlinlang.org/docs/ksp-overview.html
- https://developer.android.com/build/migrate-to-ksp
- https://developer.android.com/ai/appfunctions/add-appfunctions
- https://developer.android.com/jetpack/androidx/releases/appfunctions

## Acceptance
- Full/Lite unit tests, lint, KSP task execution, debug APK assembly and R8 release assembly.
- Lite APK must remain <= 29,360,128 bytes; compare to main baseline 26,642,170 bytes.
- Confirm no generated service/XML or manifest entries are present in this compile-only stage.
- If dependency or size impact is unacceptable, remove this experiment without affecting Build350 policy work.

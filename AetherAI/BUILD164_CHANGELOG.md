# NOUS v1.10.118 — Build 164

## Summary of Changes
- **AGP 9.1.1 Compiler DSL Migration (`app/build.gradle.kts`):** Replaced deprecated `kotlinOptions` block with `kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17); freeCompilerArgs.add("-Xskip-metadata-version-check") } }` for clean AGP 9.1.1 / Gradle 9.3.1 compilation.
- **Double-Check Audit:** Verified all 49 `.kt` files, `AndroidManifest.xml`, and build scripts.
- **Version Bump:** Incremented `versionCode = 164` and `versionName = "1.10.118"`.

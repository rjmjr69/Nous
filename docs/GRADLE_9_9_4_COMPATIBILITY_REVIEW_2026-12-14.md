# Gradle 9.9.4 / Kotlin 2.5.0 / AGP 9.4.1 compatibility review

**Reviewed:** 2026-12-14 UTC  
**Branch:** `deps/gradle-wrapper-9-9-4-hardened-bootstrap`  
**Exact source head reviewed:** `e7767bd78d5dd6ee50a53938e2eb6fa3f03a0deb`  
**Purpose:** Decide whether the wrapper upgrade is justified and separate toolchain evidence from app-size and emulator failures.

## Official upstream findings

- Gradle 9.9.4 was released on 2026-12-10. The release notes recommend upgrading to it and list security fixes including Kotlin DSL plugin-accessor code injection (CVSS 9.3 Critical), repository content-filter regex matching (CVSS 8.9 High), SFTP host-key verification, dependency-verification, and daemon-registry issues. It also updates affected third-party dependencies. Source: https://docs.gradle.org/9.9.4/release-notes.html
- Kotlin 2.5.0 was released on 2026-12-02. Its official compatibility documentation lists Gradle 8.14 through 9.8.1 as fully supported, while explicitly allowing newer Gradle releases with possible deprecation warnings or unsupported new features. Source: https://kotlinlang.org/docs/whatsnew25.html and https://kotlinlang.org/docs/gradle-configure-project.html
- Android Gradle Plugin 9.4 requires Gradle 9.6.0 or newer. Source: https://developer.android.com/build/releases/about-agp

## Project toolchain assessment

This branch pins:
- Gradle wrapper 9.9.4 with distribution SHA-256 verification;
- Android Gradle Plugin 9.4.1;
- Kotlin Compose Gradle plugin 2.5.0;
- Java 21 in CI and Java 17 bytecode targets.

Gradle 9.9.4 satisfies AGP 9.4.1's minimum. It is newer than Kotlin 2.5.0's maximum *fully supported* Gradle version (9.8.1), but Kotlin explicitly permits using the latest Gradle with the caveat that deprecations or unsupported features may occur. This is not an automatic incompatibility. The exact-head CI build successfully ran on Gradle 9.9.4, so retain it as a candidate while investigating the observed deprecation warnings and completing the other gates. Do not claim full compatibility solely from one successful build.

## Exact-head validation evidence

At `e7767bd78d5dd6ee50a53938e2eb6fa3f03a0deb`:
- Full/Lite unit tests, Android Lint, R8 release minification, APK assembly and CycloneDX SBOM completed successfully in workflow run `49345583684`.
- The overall Android CI job failed at the separate Lite APK size gate. Lite APK: **31,235,371 bytes**; configured budget: **29,360,128 bytes**; over budget by **1,875,243 bytes**. The same mainline Build378 source checkpoint `cb82bdb343488f97c329a5cf49917a461e891f6c` produced **28,936,332 bytes** in run `49373621541`, leaving 423,796 bytes of headroom. The candidate is 2,299,039 bytes larger than that mainline measurement. Full APK measured about 50 MB and remained below its 57,671,680-byte budget.
- Process-death run `49345583817` failed during emulator readiness/install. The log contains Android PackageManager / system-service instability, not a NOUS test assertion. It remains a failed gate and must be rerun on a reconciled exact head.
- Docs hygiene `49345583659` and Agent Continuity `49345583654` passed.

## Decision and next actions

1. Keep the 28 MiB Lite budget and the owner's >=100 KB headroom requirement. Do not raise the limit to make this branch green.
2. Do not attribute the 2.30 MB Lite growth to Gradle without evidence. The branch also upgrades the Compose BOM and contains application/parser/credential changes. Produce a dependency/resource/DEX delta report against the mainline APK before selecting an optimization.
3. Preserve all core security, backup/recovery, conversation, AppFunctions/MCP and provider functionality. Continue the accepted size-reduction route: inspect compressed APK entries and Full/Lite differences; optimize oversized images losslessly; remove only verified-unused/duplicate resources; move only proven Full-only content out of Lite. Do not minify debug variants or remove libraries speculatively.
4. Re-run Full/Lite CI, size analysis, process-death/no-replay and review after the branch is reconciled with current main.
5. Record actual Gradle deprecations with `--warning-mode all` and fix project/plugin causes where practical. Do not silence the warning or claim Gradle 10 readiness.

**Status:** Gradle 9.9.4 build execution is demonstrated on this exact head; complete toolchain acceptance is **NOT VERIFIED** because the Lite size and process-death gates failed.

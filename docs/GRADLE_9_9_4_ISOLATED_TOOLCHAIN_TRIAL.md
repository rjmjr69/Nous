# Isolated Gradle 9.9.4 toolchain trial

**Created:** 2026-12-14 UTC  
**Base:** `4f96492e83de500df8b286feeeda3a4bee1e0d06` (main)  
**Scope:** Gradle wrapper 9.9.4, AGP 9.4.1 and Kotlin Compose Gradle plugin 2.5.0 only. No app dependencies, Compose BOM, resources, source code, shrinker rules, or product features are changed.

## Why isolate this trial

The broader PR #194 mixed a toolchain upgrade with many application, dependency, parser, credential and process-death changes. Its earlier measured Lite APK exceeded the fixed 28 MiB budget by 1,875,243 bytes. That result cannot establish that Gradle itself caused the growth. This branch starts directly from current main and changes only the three toolchain pins, so its Full/Lite size delta can be attributed much more confidently.

## Upstream compatibility and security evidence

- Gradle 9.9.4 was released on 2026-12-10. Its official release notes identify critical Kotlin DSL plugin-accessor code injection and high-severity repository content-filter matching vulnerabilities, alongside other dependency/security fixes. Gradle recommends upgrading to 9.9.4. Source: https://docs.gradle.org/9.9.4/release-notes.html
- AGP 9.4.1 requires Gradle 9.6.0 or newer; Gradle 9.9.4 satisfies that minimum. Source: https://developer.android.com/build/releases/about-agp
- Kotlin's published compatibility table lists KGP 2.5.0 as fully supported through Gradle 9.8.1 and AGP 9.4.1. Gradle 9.9.4 is newer than the listed fully supported maximum, so this combination is a deliberate compatibility trial, not an upstream-certified pairing. Source: https://kotlinlang.org/docs/gradle-configure-project.html
- The prior broad PR #194 build demonstrated Gradle 9.9.4 execution with KGP 2.5.0 / AGP 9.4.1 on an earlier exact head, but its overall gate failed because Lite exceeded budget and process-death validation failed. That is not a pass for this isolated branch.

## Acceptance gates

1. Exact-head Full/Lite tests, lint, release minification, APK assembly, SBOM and all committed-source checks pass.
2. Lite stays below 29,360,128 bytes (28 MiB) with at least 102,400 bytes of headroom. Do not increase the budget.
3. Exact-head process-death/no-replay passes.
4. Docs hygiene and continuity pass.
5. Review confirms only the intended toolchain files changed.
6. Record `--warning-mode all` output. Do not suppress Gradle/Kotlin deprecations or claim Gradle 10 readiness.
7. If KGP reports unsupported behavior or any gate regresses, keep the toolchain change out of main and evaluate the narrowest compatible alternative.

## Decision

This is an isolated validation candidate only. Do not merge based on upstream release notes or an earlier broad-branch build. Accept only the exact-head evidence above.

## CI contract change

The source verifier previously hard-coded the mainline toolchain and rejected the candidate before Gradle could run. This branch replaces that single-version assertion with an exact allowlist containing only the reviewed mainline tuple and this isolated trial tuple. The validator also requires a 64-character wrapper distribution SHA-256. `ci/test_toolchain_contract.py` covers both accepted profiles, rejects mixed/unreviewed tuples, and rejects missing checksums. The build workflow executes this test before Gradle. This is an explicit, bounded trial allowance—not a general relaxation of version checks.

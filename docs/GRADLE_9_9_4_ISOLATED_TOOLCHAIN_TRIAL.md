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

## First exact-head build measurement — 2026-12-14

The isolated toolchain Full/Lite workflow passed on code head `7e598ba5aacace811557a20ae9031e958481d133` (run `49397282795`). The build produced the expected versioned Build378 debug APKs:

| APK | Size | SHA-256 |
|---|---:|---|
| Full `1.10.324` | 50,037,926 bytes | `c7fe39193390bb7a19adfa78608b90729361b3a3f0ae8216ac7ae2d922778aaa` |
| Lite `1.10.324` | 28,985,516 bytes | `7e26bd7dfa3555ecf4c5e5993569b002d071d7d09d393a2787edb3ff7fa503c9` |

The Lite budget remains 29,360,128 bytes (28 MiB), leaving **374,612 bytes** of headroom. Against the last verified Build378 mainline measurement (Full 49,972,358 bytes; Lite 28,936,332 bytes), this trial is +65,568 bytes Full and +49,184 bytes Lite. It passes the current size gate with no budget increase. Artifact: `16811039141` (`nous-source-build-full-lite-apks-run-3488`).

The process-death run `49397282721` failed before the NOUS probe could start: the emulator's `com.android.phone` process repeatedly ANR'd while ActivityManager/system_server were under severe CPU pressure, and the launcher result timed out. No NOUS assertion or replay failure was reported. The mainline harness was hardened to wait longer and use `am start -W`; this updated harness has been ported into this branch and a fresh process-death run is required.

**Interpretation:** the toolchain-only change does not push Lite over budget. Do not merge until the updated exact-head process-death test passes, docs/continuity pass on the latest branch head, and review clears.


## Review hardening — 2026-12-14

- The toolchain contract now strips Kotlin DSL line and block comments before matching active plugin declarations, and anchors the match to an active declaration line. A commented-out allowed version can no longer mask an unreviewed active version.
- Added a regression test where a commented Compose 2.5.0 declaration precedes an active mixed 2.4.21 declaration; the validator must reject it.
- The process-death child script now defines its own timeout-aware adb wrapper; parent-shell functions are not assumed to propagate to child Bash processes.
- These are review-driven CI hardening changes. Exact-head Full/Lite, process-death, docs hygiene, continuity and renewed review remain required.


## Independent distribution checksum allowlist — 2026-12-14

The toolchain contract now pins official binary distribution SHA-256 values independently of the editable wrapper properties:

- Gradle 9.3.1: `b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06`
- Gradle 9.9.4: `b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b`

Source of truth: https://gradle.org/release-checksums/ . The validator rejects a syntactically valid but unrecognized checksum, so changing both the distribution URL and the editable properties checksum cannot silently authorize an unreviewed binary. Regression tests cover both accepted pins and a forged 64-character checksum.


## Toolchain contract parser hardening — 2026-12-15

A review found that the source guard's regex comment removal could interpret a block-comment opener inside a line comment and erase active plugin declarations between that line and a later block-comment closer. Replaced the regex pre-pass with a lexical scanner that handles line comments before block comments, nested block comments, escaped ordinary strings/chars, and triple-quoted strings. Added regression tests for the reported line-comment delimiter case, nested comments, and comment-like text inside strings.

This repair affects only the CI allowlist parser. Exact-head Full/Lite CI and the toolchain-contract unit tests must pass before merge.


## Latest exact-head hardening — 2026-12-15

- The validator now requires exactly one active AGP declaration, exactly one active Kotlin Compose declaration, exactly one `distributionUrl`, and exactly one `distributionSha256Sum`.
- The distribution URL must exactly match the approved HTTPS Gradle distribution path; an invalid first property cannot be masked by a later valid value.
- Kotlin string templates are rejected in the root toolchain declaration contract. Comments and raw strings are masked before the active declaration scan.
- Regression coverage now includes duplicate wrapper keys, invalid first URL values, string templates, comments, nested block comments, raw strings, and forged or missing checksums.
- The verified Build378 Dropbox archive records were reconciled in `docs/agent-state.json`. Each uploaded archive now carries its Dropbox `content_hash`, file ID and byte size; Dropbox content_hash is explicitly not represented as SHA-256. The independent Full/Lite APK SHA-256 values and GitHub archive SHA-256 remain separately recorded.
- Latest official compatibility references were rechecked: AGP 9.4 requires Gradle 9.6 or newer; KGP 2.5.0 is fully supported only through Gradle 9.8.1. Gradle 9.9.4 remains an explicit compatibility trial, not a fully supported upstream pairing. Do not promote it to the default mainline toolchain unless the exact-head build is clean, warnings are reviewed, and owner accepts the residual compatibility risk.
- Exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and review remain required after these updates.

References:
- https://kotlinlang.org/docs/gradle-configure-project.html
- https://developer.android.com/build/releases/about-agp
- https://docs.gradle.org/9.9.4/release-notes.html
- https://gradle.org/release-checksums/


## Portable Gradle bootstrap hardening — 2026-12-15

The security-only branch's bounded downloader was ported into this isolated trial. It uses Python's monotonic deadline and bounded subprocess timeouts, supports curl/wget/urllib without requiring GNU coreutils `timeout`, verifies the archive checksum before atomic promotion, and rejects unsafe ZIP paths, symlinks, excessive entry counts and expanded size. The urllib fallback runs in a child process so the parent can terminate a blocked read at the absolute deadline even when a server slowly trickles data; a local slow-trickle HTTP regression test exercises this behavior. `ci/test_gradle_bootstrap.py` is run before Gradle in the build workflow. This preserves cold-cache behavior on macOS/BSD shells as well as Ubuntu CI; exact-head contract and Full/Lite validation are required.


## KSP compatibility documentation reconciliation — 2026-12-15

The KSP upstream documentation is not perfectly aligned:
- The KSP overview compatibility table lists KGP 2.3.20–2.4.x for KSP 2.3.15: https://kotlinlang.org/docs/ksp-overview.html
- The KSP quickstart's current example explicitly pairs Kotlin/KGP 2.5.0 with KSP 2.3.15: https://kotlinlang.org/docs/ksp-quickstart.html
- The KSP 2.3.15 GitHub release README enforces a minimum KGP 2.2.10+ and does not state a maximum: https://github.com/google/ksp/releases/tag/2.3.15

Therefore the compatibility table is narrower than the current quickstart example and plugin's minimum-version check. Treat KGP 2.5.0 + KSP 2.3.15 as a documented example but not a fully enumerated compatibility-table pair. The exact Build378 Full/Lite run must demonstrate the actual AppFunctions KSP processor completes, and the warning log must be inspected. Do not claim upstream full support beyond what the compatibility table states.


## Security rationale and warning evidence — 2026-12-15

Gradle 9.9.4 is not a cosmetic version bump. Its official release notes identify a Critical CVSS 9.3 Kotlin DSL plugin-accessor code-injection issue and a High CVSS 8.9 repository content-filter `includeModule` regular-expression issue, plus updates to vulnerable Apache Commons Codec, Apache MINA SSHD and dd-plist dependencies. This justifies an expedited isolated validation rather than leaving the wrapper on the older line. See https://docs.gradle.org/9.9.4/release-notes.html.

The PR build now invokes Gradle with `--warning-mode=all` and writes a warning extract and count into the CI diagnostics artifact. Review the complete log and warning extract for unsupported KGP/AGP/KSP combinations, removed APIs and deprecations before production promotion. A green compile is necessary but not sufficient; preserve the isolated-trial label until the exact build, warning review, Lite-size gate and process-death test pass.

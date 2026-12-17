# NOUS Android toolchain compatibility and security review — 2026-12-14

## Decision

Isolate the Gradle 9.9.4 security update from the broader AGP/Kotlin/SDK upgrade. Keep the currently integrated Android Gradle Plugin 9.1.1, Kotlin Compose plugin 2.4.21 and KSP 2.3.15; change only the Gradle Wrapper to 9.9.4 and update the committed-source version guard. Validate the exact branch through Full/Lite unit tests, lint, APK assembly, size checks, process-death/no-replay and SBOM generation before merge.

This is a deliberate security-first compatibility exception: Kotlin 2.4.21's fully supported Gradle range ends at 9.7.0, but Kotlin's compatibility guidance permits newer Gradle releases with the explicit caveat that deprecation warnings may appear and some new Gradle features may not work. The new branch must therefore be checked for warnings and exact build/test compatibility; do not describe this combination as fully supported.

## Current repository baseline

- AGP: 9.1.1
- Kotlin Compose Gradle plugin: 2.4.21
- KSP: 2.3.15
- Gradle Wrapper: 9.3.1 before this branch; 9.9.4 in this branch
- compileSdk / targetSdk: 37 / 37
- Build identity remains 1.10.324 / versionCode 378 until an integrated build is produced.

## Official compatibility evidence

### Gradle 9.9.4 security value

Gradle 9.9.4 was released on 2026-12-10. Its release notes identify:
- Kotlin DSL plugin-accessor code injection, CVSS 9.3 Critical.
- Repository content-filter `includeModule` regular-expression matching, CVSS 8.9 High.
- Updates to third-party dependencies with known vulnerabilities, including Commons Codec and Apache MINA SSHD.

Gradle recommends upgrading to 9.9.4. The wrapper SHA-256 used in this branch is taken from Gradle's official release-checksum page:
`b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b`.

### Kotlin and Android Gradle Plugin compatibility

Kotlin's official compatibility table lists:
- KGP 2.4.20–2.4.21: Gradle 7.6.3–9.7.0 fully supported; AGP 8.5.2–9.3.1 fully supported.
- KGP 2.5.0: Gradle 8.14–9.8.1 fully supported; AGP 8.8.2–9.4.1 fully supported.

Kotlin also states that projects can use newer Gradle/AGP releases beyond the fully supported ranges, but may encounter deprecation warnings or unsupported new features.

Android's AGP compatibility table lists Gradle 9.3.1 as the minimum for AGP 9.1 and Gradle 9.6.0 as the minimum for AGP 9.4. Therefore Gradle 9.9.4 satisfies the AGP 9.1.1 minimum.

### KSP compatibility

The official KSP documentation for KSP 2.3.15 lists supported dependencies:
- KGP 2.3.20–2.4.x
- AGP 8.13.0 or later
- Gradle 8.13 or later

It does not list KGP 2.5.0 as supported. The broader PR #194 combination (AGP 9.4.1 + KGP 2.5.0 + KSP 2.3.15) is therefore not an officially documented supported combination, even though its build reached APK assembly. Do not merge that combination until KSP publishes compatibility for KGP 2.5.x or a compatible KSP release is adopted and validated.

## Evidence from the broader PR #194 candidate

The exact-head Android CI run `49345583684` completed source verification, Full/Lite tests, lint and APK assembly, but failed the final Lite APK budget gate:
- Lite APK: 31,235,371 bytes
- Budget: 29,360,128 bytes
- Over budget: 1,875,243 bytes

The same candidate changed AGP/Kotlin versions and compileSdk minor level. The size regression is observed; the exact causal contribution of each toolchain change is not isolated. The process-death run `49345583817` also failed during emulator readiness; inspect its logs separately before attributing it to application code.

This branch deliberately avoids the broad AGP/Kotlin/SDK changes so the Gradle security update can be measured without accepting the known Lite size regression or an undocumented KSP/KGP pairing.

## Validation gates for this isolated update

1. Wrapper checksum verification must pass using the official SHA-256 above.
2. Full/Lite unit tests, lint and APK assembly must pass on the exact branch head.
3. Lite APK must remain within the existing 28 MiB (29,360,128-byte) budget; do not raise the budget to hide a regression.
4. Process-death/no-replay must pass on the exact branch head.
5. Inspect Gradle/KGP deprecation and compatibility warnings. A passing compile alone does not erase the Kotlin compatibility caveat.
6. Generate the CycloneDX SBOM and review dependency findings.
7. Preserve the Build378 identity; do not bump versionCode until the resulting source is integrated and a new installable artifact is verified.

## Sources

- Gradle 9.9.4 release notes: https://docs.gradle.org/9.9.4/release-notes.html
- Gradle official release checksums: https://gradle.org/release-checksums/
- Gradle build-tool security guidance: https://docs.gradle.org/current/userguide/best_practices_security.html
- Kotlin Gradle compatibility table: https://kotlinlang.org/docs/gradle-configure-project.html
- Kotlin 2.5.0 release notes: https://kotlinlang.org/docs/whatsnew25.html
- Android Gradle Plugin / Gradle compatibility: https://developer.android.com/build/releases/about-agp
- KSP supported dependency versions: https://kotlinlang.org/docs/ksp-overview.html
- KSP 2.3.15 release notes: https://github.com/google/ksp/releases


## Exact-head validation result

At code head `1ec0282b7b53e2000b3ca4e611e07de99403bee9`:

- Full/Lite Android CI run `49379235084`: **passed** source verification, Full/Lite tests, lint, APK assembly, APK metadata recording and the existing size gate.
- Docs hygiene: passed.
- Agent Continuity: passed.
- CodeRabbit check: passed.
- Process-death/no-replay run `49379235192`: still in progress at the time of this update; do not call the PR fully green until it completes.
- No Gradle/KGP compatibility warning was present in the captured Full/Lite job logs. Continue watching for warnings on subsequent runs.

### Verified APK artifact

Artifact `nous-source-build-full-lite-apks-run-3437` (GitHub artifact ID `16805271500`; ZIP SHA-256 `92fb2b07b5dcdeadf43acc4d7c33541ed747aa2ec5ffda751a10c08e7db05bf8`).

| Variant | Package | Version | versionCode | APK bytes | SHA-256 |
|---|---|---|---:|---:|---|
| Full | `com.aetherai.app` | `1.10.324` | 378 | 49,988,742 | `65900bfca67a14aa24f96b8f22a8cdb3ea625dceb080da23edb1b2e90e090515` |
| Lite | `com.aetherai.app.lite` | `1.10.324-lite` | 378 | 28,936,332 | `5a309dfd2b77a0ba31f171d9038d3b5d31e1bb7b0415a79d8933f7d2c435daee` |

Lite remains 423,796 bytes below the 29,360,128-byte (28 MiB) budget. This is a Build378 rebuild of current main source with only the Gradle wrapper/guard change; it is not a new integrated feature release and does not contain the pending PR #195/#199/#200 repairs.


## Mainline reconciliation note — 2026-12-15

The isolated Gradle wrapper security candidate has been reconciled against current main. The current mainline source guard was retained and only its wrapper expectation was advanced from Gradle 9.3.1 to 9.9.4. This preserves all current-main source checks and avoids restoring stale handoff or agent-state snapshots from the older branch base.

The Kotlin 2.4.21 / Gradle 9.9.4 combination remains a compatibility-caveat trial, not a fully supported pairing. Exact-head Full/Lite CI, lint, size, process-death/no-replay, warning review and SBOM gates must pass before merge.


## 2026-12-15 official-source revalidation and candidate choice

The compatibility matrix was rechecked against the current official documentation:

- Gradle 9.9.4's release notes explicitly recommend upgrading and identify a critical Kotlin DSL plugin-accessor code-injection fix (CVSS 9.3) and a high-severity repository content-filter regular-expression issue (CVSS 8.9), plus patched third-party dependencies. Source: https://docs.gradle.org/9.9.4/release-notes.html
- Kotlin's current compatibility table still lists KGP 2.4.20–2.4.21 as fully supported through Gradle 9.7.0 and AGP 9.3.1; KGP 2.5.0 is fully supported through Gradle 9.8.1 and AGP 9.4.1. Kotlin permits newer Gradle versions but warns that deprecations may appear and some new features may not work. Sources: https://kotlinlang.org/docs/gradle-configure-project.html and https://kotlinlang.org/docs/whatsnew25.html
- Android's AGP table lists Gradle 9.3.1 as the minimum for AGP 9.1 and Gradle 9.6.0 for AGP 9.4. Source: https://developer.android.com/build/releases/about-agp
- KSP's current requirements table lists KGP 2.3.20–2.4.x, AGP 8.13.0 or later, and Gradle 8.13 or later. KSP 2.3.15 release notes enforce only minimum KGP 2.2.10 and Gradle 8.13; the published supported-version matrix does not yet list KGP 2.5.0. This is an undocumented pairing, not proof of technical incompatibility. Sources: https://kotlinlang.org/docs/ksp-overview.html and https://github.com/google/ksp/releases

### Updated decision

1. **Prefer PR #201 (wrapper-only) over #202** if its latest exact-head Full/Lite, process-death/no-replay, warning review, size and SBOM gates all pass. It preserves the documented KGP 2.4.21 / KSP 2.3.15 / AGP 9.1.1 pairing and takes the Gradle 9.9.4 security fixes with the smallest application/build-system change. The remaining caveat is Gradle 9.9.4 exceeding KGP 2.4.21's fully supported maximum of 9.7.0; treat it as a tested compatibility exception, not a fully supported matrix entry.
2. **Keep PR #202 isolated.** Although KGP 2.5.0 and AGP 9.4.1 are mutually within Kotlin's published ranges, Gradle 9.9.4 exceeds KGP 2.5.0's fully supported maximum of 9.8.1, and KSP 2.3.15's supported-version table does not yet list KGP 2.5.0. Do not choose this broader change merely because a build happens to compile.
3. Revisit #202 only after KSP publishes KGP 2.5.x support (or a compatible KSP release is selected), the exact current branch passes all gates, and the Lite APK remains under the existing 29,360,128-byte budget without relaxing it.



## Current release and compatibility refresh — 2026-12-17

### Latest stable releases

- Gradle 9.9.4 is the current stable Gradle release (2026-12-10). Its official release notes identify a critical Kotlin DSL plugin-accessor code-injection issue (CVSS 9.3), a high-severity repository content-filter regular-expression issue (CVSS 8.9), and patched third-party dependencies. The official wrapper distribution SHA-256 used by this branch is unchanged: `b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b`.
- Android Gradle Plugin 9.6.0 is the latest stable AGP release (2026-12-15). It requires Gradle 9.9.3 or newer and Build Tools 37.0.0. Its release notes use Kotlin Gradle Plugin 2.5.0 as the default built-in Kotlin plugin and list 2.2.10 as the minimum supported KGP.
- Kotlin 2.5.0 is stable (2026-12-02). Its compatibility guide lists Gradle 8.14–9.8.1 and AGP 8.8.2–9.4.1 as fully supported. This matrix has not yet been reconciled with the newer AGP 9.6.0 release notes.
- KSP 2.3.15 documentation is also inconsistent: the official quickstart explicitly uses KGP 2.5.0 + KSP 2.3.15; the KSP2 2.3.15 release/tag documentation says KSP2 versioning is decoupled and requires KGP 2.2.10+ / Gradle 8.13+; the KSP overview compatibility table still lists KGP 2.3.20–2.4.x. This is not proof of incompatibility, but it requires an exact AppFunctions KSP integration canary.

### Updated decision

Keep this PR narrowly scoped to the Gradle 9.9.4 wrapper and hardened bootstrap. Its exact historical head 788299661a5cdf1b1e197c3dbc4977ab2dbace7c passed Linux and Windows bootstrap, Android Full/Lite, process-death, docs hygiene and continuity. It is not yet current-main merge evidence: it is 56 commits ahead / 27 behind current main 6c360b88e494770e09a364e6989e048a12eaa951.

Do not combine the AGP 9.6.0 / Kotlin 2.5.0 upgrade with this security wrapper change. First reconcile and validate the wrapper-only branch against current main. After Build380 and the wrapper candidate are green, run a separate disposable canary with Gradle 9.9.4, AGP 9.6.0, KGP + Compose 2.5.0, KSP 2.3.15 and JDK 21. That canary must cover AppFunctions code generation, Full/Lite compilation and tests, lint, R8, APK size, SBOM/OSV and process-death. If it fails, keep the wrapper-only change and investigate the exact plugin/processor failure.

### Official sources

- Gradle 9.9.4 release notes: https://docs.gradle.org/9.9.4/release-notes.html
- Gradle releases and checksums: https://gradle.org/releases/
- AGP 9.6 release notes: https://developer.android.com/build/releases/gradle-plugin
- Kotlin 2.5.0 release notes: https://kotlinlang.org/docs/whatsnew25.html
- Kotlin Gradle compatibility: https://kotlinlang.org/docs/gradle-configure-project.html
- KSP quickstart: https://kotlinlang.org/docs/ksp-quickstart.html
- KSP compatibility overview: https://kotlinlang.org/docs/ksp-overview.html
- KSP 2.3.15 release: https://github.com/google/ksp/releases/tag/2.3.15

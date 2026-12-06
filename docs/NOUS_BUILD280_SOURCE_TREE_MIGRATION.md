# NOUS Build280 — committed-source migration checkpoint

**Date:** December 6, 2026  
**Branch:** `migration/build280-source-tree-ci`  
**Base:** Build277 committed Android source tree  
**Status:** Baseline CI passed; post-sync/source-archive validation pending; draft PR #7 awaiting owner review

## Objective

Replace the legacy root-ZIP build path with the reviewed, committed Android Gradle project under `AetherAI/`. Keep `main` as documentation and coordination until an owner-reviewed source migration is ready. Preserve Build178 separately for rollback.

## Verified repository state

- `main` uses a manual-only coordination workflow; routine documentation pushes do not run the legacy ZIP build.
- `main` has no root-level `NOUS-*.zip` and no Android source tree.
- Build178 is preserved on `archive/build178-snapshot-2026-12-06`.
- Build277 has a committed `AetherAI/` tree and its feature CI passed in run #1176.
- Build277's application identity is `com.aetherai.app`, version `1.10.231`, versionCode `277`.
- The source tree pins Android Gradle Plugin 9.1.1, Kotlin Compose plugin 2.4.21 and Gradle distribution 9.3.1.
- The source contains the extracted `ColumnScope.ChatTabContent()` composable.
- OpenRouter `metadata.limit_source` classification and regression coverage are present.

## Why the old patchers are not blindly replayed

### Build178 Compose patcher

`ci/patch_compose_refactor.py` is a one-time Build178-to-Build179 patch. It expects versionCode 178/versionName 1.10.132 and extracts the Chat tab into `ColumnScope.ChatTabContent()`. The current Build277 source already contains that extraction and has versionCode 277. Replaying this script against Build277 is invalid; its version guard correctly rejects the newer source.

### Build244 OpenRouter patcher

`ci/patch_build244_openrouter_limit_source.py` requires Build243 (versionCode 243/versionName 1.10.197) and changes that exact source baseline to Build244. Build277 already contains the resulting `limit_source` classification and regression tests. Replaying the Build243 patcher on Build277 would be an incorrect downgrade.

Therefore, this migration commits the already-applied source changes and adds a source verifier. It does not run version-locked historical patchers against a newer source baseline.

## Changes on this branch

1. Created from the current Build277 source line after commit `af1fac264334860656c7ce00f206a1428e455e26`.
2. Removed the Build178 ZIP from the migration branch; the archive branch remains the rollback copy.
3. Replaced ZIP selection/fallback with direct committed-source validation.
4. CI installs the exact Gradle 9.3.1 distribution through `gradle/actions/setup-gradle` and invokes `gradle -p AetherAI`. The checked-in `AetherAI/gradlew` is a custom bootstrap script, not a standard wrapper JAR.
5. Kept Java 21 for the Android SDK 37 / Robolectric test environment.
6. Added Full and Lite unit tests, Full and Lite Android Lint, and Full and Lite debug APK assembly.
7. Added diagnostics, test reports, lint reports, APK metadata and SHA-256 capture.
8. Added a source-tree verifier for application identity, Full/Lite flavors, Compose extraction, OpenRouter quota classification and pinned build tools.
9. Added a committed-source ZIP generated with `git archive`, a SHA-256 file and a build manifest to the direct-source workflow.
10. Restricted push CI to source/workflow changes on migration/feature branches; documentation-only edits do not trigger APK builds.
11. Synchronized current main into the migration branch while preserving the direct-source workflow.
12. Created [draft PR #7](https://github.com/rjmjr69/Nous/pull/7). GitHub now reports the branch mergeable; the PR remains draft and unmerged.

## CI execution findings — December 6, 2026

### Run #1174 and Build277 test corrections

Run #1174 reached production compilation and executed the unit-test suite. Failures were carried over from the older test revision: one owner-session fixture expected a tool to be advertised while its callback returned false, and three Compose UI-rule tests invoked Espresso's reflective `InputManager.getInstance()` path under Robolectric. These were corrected without disabling production owner-session checks.

### Run #1178 — baseline direct-source validation

<badge>Verified baseline</badge>

Run #1178 passed:
- Source verifier.
- Full and Lite unit tests.
- Full and Lite Android Lint.
- Full and Lite debug APK assembly.

The APK metadata step captured SHA-256 values for the generated APKs. This proved the committed source tree can build directly without selecting the Build178 root ZIP.

### Post-main-sync runs #1190 and #1191

Main was synchronized into the migration branch. The direct-source workflow was then extended to produce a source archive and SHA-256 manifest using `git archive`. Runs #1190/#1191 are the post-sync validation gates. Their artifacts must be inspected before calling the migration fully accepted.

### Related parallel validation

- Build277 CI #1176 passed.
- Build278's patcher-generated Kotlin test imports contained a literal escaped newline; the patcher was corrected and run #1193 is testing it.
- Build281's Pollinations metadata test was updated to expect the new device-code authorization mode; run #1194 is queued.

## Pull request and integration decision

- PR #7 is the current Build280 migration review, intentionally draft.
- PR #6 points to the older `chore/github-ci-foundation` head and is superseded for current source migration. Do not merge PR #6.
- No PR has been merged. Owner review and explicit approval remain mandatory.
- After approval, run manual CI on main and independently verify Full/Lite APKs, source archive, diagnostics and hashes.

## Dropbox artifact status

Build280 run #1178 Full/Lite APK and diagnostics artifacts have been uploaded to the connected Dropbox account:
- `/NOUS/Builds/APK/NOUS-Build280-Full-Lite-APKs-run1178.zip`
- `/NOUS/Builds/Diagnostics/NOUS-Build280-diagnostics-run1178.zip`

The next post-sync run adds the source archive and SHA-256 manifest. Upload and independently verify those files under `/NOUS/Builds/Source-Archives`.

## Release-engineering decisions

- No automatic merge to `main`.
- No release signing secrets in the migration workflow.
- Debug APKs are CI artifacts only until device acceptance.
- Preserve source commit, Gradle distribution, Java version, test reports, lint reports, source archive, APK hashes and build manifest with each accepted build.
- Add Gradle dependency verification after generating and reviewing checksum/signature metadata; do not bootstrap trusted hashes blindly.
- Keep Configuration Cache opt-in until build logic and plugins are validated.
- Add SBOM and signed build provenance before production release.
- Pin GitHub Actions to immutable commit SHAs as a supply-chain hardening task.
- Keep signing-key reuse/recovery, GitHub secrets and secure keystore backup owner-controlled.

## Acceptance gates

- [x] Source verifier passes.
- [x] Full unit tests pass.
- [x] Lite unit tests pass.
- [x] Full Android Lint passes with findings reviewed.
- [x] Lite Android Lint passes with findings reviewed.
- [x] Full debug APK is produced and hashed.
- [x] Lite debug APK is produced and hashed.
- [ ] Post-sync direct-source CI passes with source archive and manifest.
- [ ] Source archive and SHA-256 are uploaded to Dropbox and independently verified.
- [ ] APK install/launch smoke test on physical Android device.
- [ ] No accidental paid-provider routing; Free Only behavior preserved on device.
- [ ] OpenRouter model-level image eligibility and quota handling verified on device.
- [ ] Owner reviews PR #7 diff and explicitly approves merge.

## Research basis

- Oracle, [Java Virtual Machine Specification, §4.7.3](https://docs.oracle.com/javase/specs/jvms/se21/html/jvms-4.html#jvms-4.7.3): a method's JVM `code_length` must be less than 65,536 bytes.
- Android Open Source Project, [Dalvik Executable Format](https://source.android.com/docs/core/runtime/dex-format): DEX `code_item` uses 16-bit code units; JVM class-file limits and DEX encoding are distinct.
- Gradle, [Dependency Verification](https://docs.gradle.org/current/userguide/dependency_verification.html): use checksums/signatures for dependency integrity; metadata must be reviewed rather than blindly trusted.
- Gradle, [Configuration Cache](https://docs.gradle.org/current/userguide/configuration_cache.html): enable only after build logic is compatible.
- Google SRE Workbook, [Canarying Releases](https://sre.google/workbook/canarying-releases/): use time-bounded validation and rollback gates rather than treating one successful compile as release acceptance.
- NIST, [SP 800-218 Secure Software Development Framework](https://csrc.nist.gov/pubs/sp/800/218/final): maintain secure development practices and evidence-based verification.
- NIST, [SP 800-204D — Strategies for the Integration of Software Supply Chain Security in DevSecOps CI/CD Pipelines](https://csrc.nist.gov/pubs/sp/800/204/d/final): integrate supply-chain controls throughout CI/CD.
- SLSA, [Build Provenance](https://slsa.dev/spec/v1.2/build-provenance): record authenticated source/build/artifact provenance.
- OWASP, [Mobile Application Security Verification Standard](https://mas.owasp.org/MASVS/): apply mobile storage, cryptography, authentication, network and platform controls.
- GitHub, [Secure use reference](https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions): least-privilege workflow permissions and immutable action references.
- Android Developers, [App signing](https://developer.android.com/studio/publish/app-signing): separate upload/signing key decisions and protect release credentials.
- ACM Transactions on Software Engineering and Methodology (2025), [Research Directions in Software Supply Chain Security](https://dl.acm.org/doi/10.1145/3721146): peer-reviewed survey of supply-chain risks and research directions.
- IEEE Transactions on Software Engineering (2026), [An Empirical Study of Detected and Undetected Flaky Test Failures in Real-World CI Pipelines](https://doi.org/10.1109/TSE.2026.3729363): CI outcomes vary with environment; reproduce and isolate failures rather than suppressing them.

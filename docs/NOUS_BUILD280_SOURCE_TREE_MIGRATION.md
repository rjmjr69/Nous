# NOUS Build280 — committed-source migration checkpoint

Date: 2026-12-06  
Branch: `migration/build280-source-tree-ci`  
Base: Build277 feature source after the Build277 test-import correction  
Status: implementation branch; not merged

## Objective

Replace the legacy root-ZIP build path with the reviewed, committed Android Gradle project under `AetherAI/`. Keep `main` as documentation and coordination until an owner-reviewed source migration is ready. Preserve Build178 separately for rollback.

## Verified repository state

- `main` uses a manual-only workflow; routine pushes do not invoke the legacy ZIP build.
- `main` has no root-level `NOUS-*.zip` source archive.
- Build178 is preserved on `archive/build178-snapshot-2026-12-06`.
- Build277 has a committed `AetherAI/` tree and is already using source-tree-first selection in its own feature workflow.
- Build277's current application identity is `com.aetherai.app`, version `1.10.231`, versionCode `277`.
- The source tree pins Android Gradle Plugin 9.1.1, Kotlin Compose plugin 2.4.21 and Gradle wrapper 9.3.1.
- The source contains the extracted `ColumnScope.ChatTabContent()` composable.
- OpenRouter `metadata.limit_source` classification and regression coverage are present in the current source tree.

## Why the old patchers are not blindly replayed

### Build178 Compose patcher

`ci/patch_compose_refactor.py` was inspected. It is a one-time Build178-to-Build179 patch. It expects `versionCode = 178` and `versionName = 1.10.132`, extracts the Chat tab into `ColumnScope.ChatTabContent()`, and bumps the app to Build179. The current Build277 source already contains that extraction and has versionCode 277. Replaying this script against Build277 is invalid: its version guard intentionally rejects the newer source.

### Build244 OpenRouter patcher

`ci/patch_build244_openrouter_limit_source.py` was inspected. It requires Build243 (versionCode 243 / versionName 1.10.197) and changes that exact source baseline to Build244. Build277 already contains the resulting `limit_source` classification and the corresponding regression tests under their current names. Replaying the Build243 patcher on Build277 would be an incorrect downgrade, not a safe migration step.

Therefore, this migration commits the already-applied source changes and adds a source verifier. It does not run version-locked historical patchers against a newer source baseline.

## Changes on this branch

1. Created from the current Build277 source line after commit `af1fac264334860656c7ce00f206a1428e455e26`.
2. Removed the Build178 ZIP from this migration branch; the archive branch remains the rollback copy.
3. Replaced ZIP selection and fallback with direct committed-source validation.
4. Switched CI to the checked-in Gradle wrapper.
5. Kept Java 21 for the Android SDK 37 / Robolectric test environment.
6. Added Full and Lite unit tests, Full and Lite Android Lint, and Full and Lite debug APK assembly.
7. Added diagnostics, test reports, lint reports, APK metadata and SHA-256 capture.
8. Added a source-tree verifier for the application identity, Full/Lite flavors, Compose extraction, OpenRouter quota classification and pinned build tools.
9. Restricted push CI to source/workflow changes on this migration branch; documentation-only edits do not trigger APK builds.
10. PRs targeting `main` will run the same direct-source validation.

## CI failure diagnosis carried forward

Build277 run #1164 failed at Kotlin test compilation because `QuantumRouteOptimizerTest.kt` used `assertFalse` without importing it. The production app source compiled; this was a test-source import error. Commit `af1fac264334860656c7ce00f206a1428e455e26` adds the missing JUnit import. Run #1168 was started to verify that correction. Do not describe the APK as accepted until the migration branch's Full/Lite tests, lint and APK assembly pass.

Earlier Build277 failures also exposed behavioral assertions around owner-session gating, route eligibility and cancellation sanitization. Those are retained as required test coverage, not bypassed or disabled.

## Release-engineering decisions

- No automatic merge to `main`.
- No release signing secrets in the migration workflow.
- Debug APKs are CI artifacts only until device acceptance.
- Preserve source commit, Gradle wrapper, Java version, test reports, lint reports and APK SHA-256 with each accepted build.
- Add Gradle dependency verification after generating and reviewing the initial checksum/signature metadata; do not bootstrap trusted hashes blindly.
- Keep Configuration Cache opt-in until all build logic and plugins are validated against it.

## Acceptance gates

- [ ] Source verifier passes.
- [ ] Full unit tests pass.
- [ ] Lite unit tests pass.
- [ ] Full Android Lint passes with findings reviewed.
- [ ] Lite Android Lint passes with findings reviewed.
- [ ] Full debug APK is produced and hashed.
- [ ] Lite debug APK is produced and hashed.
- [ ] APK install/launch smoke test on physical Android device.
- [ ] No accidental paid-provider routing; Free Only behavior preserved.
- [ ] OpenRouter model-level image eligibility and quota handling verified.
- [ ] Dropbox archive and checksum independently verified.
- [ ] Owner reviews PR diff and explicitly approves merge.

## Research basis

- Oracle, *Java Virtual Machine Specification*, §4.7.3: a method's JVM `code_length` must be less than 65,536 bytes. The current source compiles past production Kotlin compilation; the old Compose extraction remains guarded by a source-level verifier.
- Android Open Source Project, *Dalvik Executable Format*: DEX `code_item` represents method instructions in 16-bit code units. JVM class-file limits and DEX encoding are distinct; validate the actual Android build rather than treating the JVM threshold as a DEX threshold.
- Gradle, *Dependency Verification*: use checksums/signatures for dependency integrity; metadata must be reviewed rather than blindly trusted.
- Gradle, *Configuration Cache*: enable only after build logic is compatible; warning mode is a migration aid, not a permanent way to suppress failures.
- Google SRE Workbook, *Canarying Releases*: use time-bounded validation and rollback gates rather than treating one successful compile as release acceptance.
- NIST SP 800-218, *Secure Software Development Framework*: maintain provenance, controlled release processes and evidence-based verification.
- Leinen et al., IEEE Transactions on Software Engineering (2026), *An Empirical Study of Detected and Undetected Flaky Test Failures in Real-World CI Pipelines*, DOI 10.1109/TSE.2026.3729363: test outcomes vary with environment; isolate and reproduce failures rather than suppressing them.


## CI execution findings — December 6, 2026

### Direct Gradle setup

The first direct-source run confirmed the committed source tree and source verifier were usable. The checked-in `AetherAI/gradlew` is a short custom bootstrap script and the repository does not contain a standard `gradle-wrapper.jar`. The Gradle Wrapper Validation action correctly rejected that incomplete wrapper layout. CI was changed to install the exact Gradle 9.3.1 distribution through `gradle/actions/setup-gradle@v4` and invoke `gradle -p .` from the checked-out `AetherAI/` directory. This is a direct checkout build and avoids treating the custom script as an official wrapper.

### Run #1174

Run #1174 reached production compilation and executed the unit-test suite. The source verification and Gradle setup succeeded. The test failures were carried over from the older test revision: one owner-session fixture expected a tool to be advertised while its callback returned false, and three Compose UI-rule tests invoked Espresso's reflective `InputManager.getInstance()` path under Robolectric. These are test-fixture/environment issues, not a reason to disable production owner-session checks.

### Corrections carried into #1178

- The read-only tool-advertisement fixture now supplies an active owner session. Production owner-session gating remains unchanged and fail-closed.
- The adaptive navigation regression suite now tests the pure `NousAdaptiveWindowLayoutPolicy` and `shouldShowBottomNavigation` functions. It covers rail, drawer, compact bottom bar, keyboard suppression, guest suppression and chat focus. Actual Compose rendering remains a device/instrumented-test acceptance item.
- Run #1178 is the latest migration validation run; do not call Build280 accepted until it completes with Full/Lite tests, Lint and both APK artifacts.

### PR #6 comparison

PR #6 targets `main` and carries Build276 source (versionCode 276; current head `2bc40baf52ac7132b49332ad98a21ad491976493`). It remains open and unmerged. Build280 is based on the newer Build277 source line. Compare the PR diff and latest Build280 result before choosing an integration path; no automatic merge is permitted.

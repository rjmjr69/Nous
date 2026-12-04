# Build238 Status — Optional Local Inference Runtime

**Date:** 2026-12-04  
**Branch:** `feature/build238-optional-local-runtime`  
**Base:** `feature/build237-openrouter-universal-provider`  
**Target:** versionName `1.10.192`, versionCode `238`  
**Current branch head:** `6c33fa67019a944b9fd3fcc7fa59192c085af664`  
**CI:** run #769 (`47338802568`) failed at Gradle configuration because the Kotlin DSL did not expose a dynamic `fullImplementation` accessor. The patcher now uses `add("fullImplementation", ...)`. Run #781 (`47340056552`) passed that stage but failed Kotlin compilation because the shared provider's original multi-line comment was only partially replaced, leaving an orphaned comment line. The patcher now replaces the complete comment block and the validator rejects that regression. Run #793 (`47341321881`) is validating the correction. The Build237 routing asset was also hardened to send a deterministic `provider.order` list alongside `provider.only`, zero price limits and disabled public fallbacks; Build238 inherits this updated asset.

## Why this branch exists

Build237's debug APK is 46,127,090 bytes. APK inspection found `lib/arm64-v8a/liblitertlm_jni.so` at 22,692,856 bytes. The dependency is `com.google.ai.edge.litertlm:litertlm-android:0.19.1`. No `.litertlm` or `.task` model weights were found bundled in the APK. This runtime is valuable for fully offline inference, but it is not required for cloud providers or the ordinary NOUS assistant.

## Design implemented in this branch

- Adds `full` and `lite` Android product flavors.
- `full` retains the existing `com.aetherai.app` application ID and the LiteRT-LM implementation.
- `lite` uses application ID suffix `.lite` and version suffix `-lite`, so it can be installed alongside the full app without overwriting its data.
- Scopes LiteRT-LM to `fullImplementation`; it is not a shared implementation dependency.
- Extracts a shared `LocalInferenceSession` contract. The full flavor supplies the actual LiteRT-LM engine; the Lite flavor supplies a fail-closed unavailable-runtime adapter with an explanatory message.
- Keeps the common local-model catalogue, file inspection, accelerator preference and provider interfaces independent of LiteRT-LM classes.
- Adds a flavor-aware test proving that only the full flavor reports local inference as available.
- CI builds and tests both variants, verifies the Lite APK does not contain `liblitertlm_jni.so`, and requires at least 15 MB of size reduction before accepting the result.

## Safety and compatibility notes

- The full APK remains the existing app/package and retains local offline inference.
- The Lite APK is a separate application ID. Android will keep its settings, credentials, chat history and owner state separate from the full installation. No automatic cross-package data sharing is attempted.
- Lite does not silently route to paid providers. Its existing Free Only and explicit paid-authorization protections remain inherited from Build237.
- The Lite variant may still show model-management UI; the provider must clearly report that local execution requires the full runtime. UI polish is a follow-up only if tests or device review show confusion.
- No production branch or existing GUI design branch was modified.

## Validation status

| Gate | Status |
|---|---|
| Build237 endpoint patch and validator | Passed |
| Build238 flavor patcher | Passed |
| Build238 architecture validator | Passed |
| Gradle configuration for both variants | Pending |
| Full flavor unit tests and APK | Pending |
| Lite flavor unit tests and APK | Pending |
| Native-library absence and 15 MB size gate | Pending |
| CodeQL and lint | Pending |
| Physical installation / side-by-side test | Not performed |

## Required device acceptance

Install both APKs side-by-side on an Android device. Confirm the full app still loads a local model and completes offline inference; confirm the Lite app starts, uses cloud providers, reports local inference as unavailable without crashing, and does not expose or share the full app's private data. Confirm uninstalling Lite does not affect Full, and vice versa.

## Next steps

1. Resolve any Gradle or Kotlin failures from run #769.
2. Confirm both flavor test tasks pass.
3. Verify the Lite APK excludes the native runtime and measure actual savings.
4. Review the full and Lite provider-routing behavior.
5. Archive exact APK/source/diagnostics and record hashes once artifacts exist.
6. Do not merge until Build236/Build237/Build238 bases and patch order are compared and the owner approves the packaging choice.


## Inherited OpenRouter BYOK safety release gate

The latest OpenRouter research identifies a separate BYOK cost path: a configured upstream key may be tried before shared OpenRouter capacity for a provider in the ordered list, and private endpoints can remain eligible even with public fallbacks disabled. Build238 must inherit the Build237 owner-confirmation gate before it can claim strict Free Only behavior. The gate will be default-off, bound to the current OpenRouter API-key hash, invalidated when that key changes, and will exclude OpenRouter from Free Only routing until the owner confirms no BYOK key can apply to the NOUS key (or that BYOK is restricted to exclude it). This is separate from paid-use authorization.


## Latest handoff review — December 4, 2026

- Run #802 (`47428572251`) successfully compiled both Full and Lite variants, completed both flavor unit-test tasks, CodeQL, and advisory Android Lint. The final artifact-metadata step failed because the workflow hard-coded APK filenames that did not match the actual AGP output filenames. This is a CI packaging-path defect, not evidence that the APKs failed to build.
- The workflow now discovers exactly one APK under each Full and Lite debug output directory, records hashes and sizes, and then checks Lite native-library exclusion and the 15 MB savings gate.
- **Important inheritance correction:** the prior Build238 branch carried an older Build237 patcher/validator and did not include the current BYOK confirmation assets and updated tests. The current Build237 patcher, validator and all eight source/test assets are now ported onto this branch before the Full/Lite split. Build238 must not be treated as Free Only safe until the inherited BYOK gate passes its own full CI.
- Latest integration commit: `50f1300cac88a1470612295e56f0c74b399d2264`. Full CI after this commit is pending; do not infer success from run #802, which predates the inheritance correction.
- Physical installation, offline Full inference, Lite cloud-only behavior, and independent app-data acceptance remain untested.


## Run #806 — Full/Lite compile, tests and packaging measurements

- Workflow: https://github.com/rjmjr69/Nous/actions/runs/47430331959
- Tested commit: `1ed93cf6af4f3859995d051274bdd227fc6576af` (before the latest Build237 15-minute BYOK expiry port).
- Full variant: **64 suites / 305 tests**, zero failures/errors/skips.
- Lite variant: **64 suites / 305 tests**, zero failures/errors/skips.
- CodeQL passed; advisory Android Lint completed; both APKs built and metadata reports generated.
- Full APK: 46,127,466 bytes; SHA-256 `7f78e1e477e4d179c5f9159d1a76d7d1e456762a8da3640670cc71d81f057596`.
- Lite APK: 22,051,034 bytes; SHA-256 `7f618aaf68bfb6d1e12affb252e9edf2cdd2b05aa30a41ceefff3dc4a726d904`.
- Lite saves **24,076,432 bytes** (about 22.96 MiB) and its APK size report lists only the small AndroidX graphics native library; the 21.64 MiB LiteRT-LM JNI library is absent.
- **Artifact publication defect:** the workflow's metadata step found the actual AGP output names (`NOUS-v1.10.192-full-debug.apk` and `NOUS-v1.10.192-lite-debug.apk`), but the upload step still expected `app-full-debug.apk` / `app-lite-debug.apk`, so no APK artifact was created. The upload globs are now corrected and `if-no-files-found` is set to error.
- Current Build237 patcher, validator and all eight source/test assets have been refreshed to include the 15-minute BYOK confirmation expiry. A new full CI run is required; run #806 does not verify that later port.


## Run #816 — full CI passed with current Build237 BYOK expiry and APK publication

- Workflow: https://github.com/rjmjr69/Nous/actions/runs/47432246321
- Tested branch head: `2457b87035ddaf6332f182e1df2cf7931c5db033`.
- Full and Lite each passed **64 suites / 307 tests / zero failures / zero errors / zero skipped**.
- CodeQL passed; advisory Android Lint completed; APK metadata, source archive, diagnostics and both flavor APKs were uploaded.
- Full APK: **46,127,466 bytes**; SHA-256 `4edd9c49862b404709463cfd6b6b4a388b5f90708a519cbe4cdaa31ced7fc098`.
- Lite APK: **22,051,034 bytes**; SHA-256 `08c0dfa04afdc0f0fae795a3eb4c5ad591f77f7048ea687f4405bb373dcf0771`.
- Lite saves **24,076,432 bytes (52.2%)** versus Full.
- APK inspection confirms Full contains `lib/arm64-v8a/liblitertlm_jni.so` (22,692,856 bytes); Lite excludes it and contains only `libandroidx.graphics.path.so` (10,096 bytes).
- Artifact IDs: Full/Lite APK ZIP `15895765539`; source `15894600334`; diagnostics/test reports `15895480080`.
- The latest Build237 15-minute BYOK confirmation and tests are inherited by Build238 and passed in both variants.
- Debug APKs only; not release-signed or physically device-tested. Side-by-side installation, offline Full inference and Lite cloud routing remain owner-device gates.

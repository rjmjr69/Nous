# Research Report — Optional Local Inference Runtime Packaging

**Date:** 2026-12-04  
**Target:** NOUS Build238  
**Research question:** Can NOUS retain its full offline model capability while offering a materially smaller APK for users who primarily use cloud providers?

## Executive finding

Yes, an additive two-flavor design is feasible in principle. Build237's APK is 46,127,090 bytes. The arm64 APK contains `liblitertlm_jni.so` at 22,692,856 bytes. The dependency is the LiteRT-LM Android runtime, version 0.19.1. The APK inspection found no local `.litertlm` or `.task` model weights bundled. This means the native runtime itself is a substantial fixed download cost before a user has selected or downloaded a local model.

The safest packaging experiment is not to remove local inference from NOUS. It is to preserve the existing full APK and add a separate Lite APK. The full package retains its existing application ID and offline inference. The Lite package receives a `.lite` application ID suffix, excludes LiteRT-LM, and uses an explicit unavailable-runtime adapter. This avoids silently changing or overwriting an existing installation.

## Direct source and artifact evidence

| Evidence | Observation |
|---|---|
| Build237 version | 1.10.191 / 237 |
| Build237 debug APK | 46,127,090 bytes |
| APK SHA-256 | `184bd05d185cb1f039d0092ae3c323482c7c5be18359bedaad78a436b623ca56` |
| Native library | `lib/arm64-v8a/liblitertlm_jni.so` |
| Native library uncompressed size | 22,692,856 bytes |
| Declared dependency | `com.google.ai.edge.litertlm:litertlm-android:0.19.1` |
| Model weights | No `.litertlm` or `.task` model asset found in the APK |

The 22.7 MB figure is the library's uncompressed size inside the APK, not a guaranteed 22.7 MB reduction in download size. The actual savings must be measured from the two built APKs. Build238 CI enforces a 15 MB minimum reduction and checks that the Lite APK contains no `liblitertlm_jni.so`.

## Architecture options considered

### 1. Keep one full APK

Advantages: simplest installation, all features always available.  
Disadvantages: every user downloads the local inference runtime, even if they never use local models.

### 2. Remove LiteRT-LM entirely

Rejected. It would remove offline local inference for everyone and conflict with NOUS's free/local-first direction.

### 3. Separate Full and Lite flavors — selected for experiment

- Full keeps the current package ID and all local inference behavior.
- Lite uses a separate package ID suffix and omits the native inference runtime.
- Common provider and model-management contracts remain in the main source set.
- Flavor-specific `LocalEngineHolder` implementations isolate LiteRT-LM imports to the full flavor.
- Lite returns a clear `MODEL_OR_SERVICE_UNAVAILABLE` failure when local inference is selected, allowing existing routing/fallback logic to behave normally. It must not silently select a paid route.

This is additive and reversible. Build238 is an isolated branch; no mainline or existing release branch is changed.

## Design safeguards

1. **No compile-time leakage:** common sources and the Lite flavor must not import LiteRT-LM classes.
2. **Dependency scoping:** LiteRT-LM belongs only to `fullImplementation`.
3. **Explicit package identity:** Lite uses `com.aetherai.app.lite`; it cannot overwrite Full or share its private app data.
4. **Fail-closed provider behavior:** Lite local inference is unavailable by design, not represented as a successful provider.
5. **No paid fallback escalation:** inherited Build237 Free Only and explicit paid authorization remain unchanged.
6. **Measured acceptance:** CI checks both APKs, absence of the native library in Lite, and at least 15 MB of savings.
7. **Full regression:** Full must still compile, test, package and retain the original offline inference implementation.

## Research and platform references

- Android Gradle Plugin product flavors and build variants: https://developer.android.com/build/build-variants
- Android application ID and package identity guidance: https://developer.android.com/build/configure-app-module
- Google AI Edge LiteRT-LM Android documentation: https://ai.google.dev/edge/litert-lm
- Android app-specific storage and backup boundaries: https://developer.android.com/training/data-storage/app-specific
- Android Keystore guidance for app-owned secrets: https://developer.android.com/privacy-and-security/keystore

The platform documentation supports flavor-specific dependencies and separate application identities. It does not guarantee that a particular app's source code can be split without refactoring; the flavor-specific engine boundary and dual-variant tests are therefore necessary evidence.

## Limitations and risks

- A Lite installation has a separate data directory. Provider credentials, conversations, workspace, and owner state are not shared with Full. Any migration between them would need a separately designed, explicit, authenticated export/import workflow.
- Users who need offline inference must install Full and separately download a compatible model.
- Lite may still expose local-model management UI. The runtime status and provider error must make the limitation obvious; device review will determine whether further UI gating is needed.
- The debug APK's size is not the final release download size. Release shrinking, signing, and distribution splits can change the result.
- A physical device test is required to confirm side-by-side installation, package identity, full offline inference, Lite provider fallback, and data separation.

## Current implementation status

Build238's source patcher and architecture validator passed in run #769. The Android Gradle configuration, both flavor builds/tests, native-library exclusion and measured APK-size gate were still pending at the time of this report. Do not treat the packaging change as complete until those gates pass.


## Inherited OpenRouter BYOK safety release gate

The latest OpenRouter research identifies a separate BYOK cost path: a configured upstream key may be tried before shared OpenRouter capacity for a provider in the ordered list, and private endpoints can remain eligible even with public fallbacks disabled. Build238 must inherit the Build237 owner-confirmation gate before it can claim strict Free Only behavior. The gate will be default-off, bound to the current OpenRouter API-key hash, invalidated when that key changes, and will exclude OpenRouter from Free Only routing until the owner confirms no BYOK key can apply to the NOUS key (or that BYOK is restricted to exclude it). This is separate from paid-use authorization.


## Additional security inheritance review — December 4, 2026

A branch comparison found that Build238 had diverged from the current Build237 branch and its CI workflow was running an older Build237 patcher/validator. As a result, Build238 did not inherit the later OpenRouter BYOK owner-confirmation gate or its associated tests, despite the status note claiming inheritance. This was a branch-integration defect, not a failure of the Full/Lite runtime split itself.

The current Build237 patcher, validator and all eight Build237 BYOK/endpoint source and regression-test assets have now been copied onto Build238. The workflow applies and validates these safeguards before applying the local-runtime flavor split. A fresh full CI run is required to verify the combined source output.

The current OpenRouter BYOK documentation explains that prioritized BYOK credentials are tried within a provider slot before shared OpenRouter capacity; `provider.order`, `provider.only` and `allow_fallbacks=false` do not disable BYOK use for a selected provider. OpenRouter's Management API supports `allowed_api_key_hashes`, allowing each BYOK credential to be restricted to particular OpenRouter API-key hashes. This is the stronger workspace-side control; the NOUS app's local attestation cannot independently inspect workspace BYOK settings. See the official BYOK documentation and the research report for the exact implications.


## Full/Lite artifact measurement — run #806

Run #806 built both flavors and passed 64 suites / 305 tests in each flavor, with CodeQL and advisory lint completed. The Full debug APK measured 46,127,466 bytes; Lite measured 22,051,034 bytes, a 24,076,432-byte reduction. The Lite size report's native-library section contains only `libandroidx.graphics.path.so` (~0.01 MiB), while the Full APK includes `liblitertlm_jni.so` (~21.64 MiB). This strongly confirms the runtime exclusion at the APK level. The artifact-upload glob was still using stale filenames and produced no APK artifact; this was corrected to flavor-directory wildcards and is a CI release gate for the next run. Physical side-by-side installation, offline Full inference and Lite cloud routing remain untested.


## Final Build238 verification — run #816

Run #816 passed full CI after refreshing the Build237 BYOK patcher and fixing APK publication. Both variants passed 64 suites / 307 tests, with zero failures, errors or skipped tests; CodeQL passed and advisory Android Lint completed. Both debug APKs were successfully published.

Direct APK inspection:
- Full: 46,127,466 bytes; SHA-256 `4edd9c49862b404709463cfd6b6b4a388b5f90708a519cbe4cdaa31ced7fc098`.
- Lite: 22,051,034 bytes; SHA-256 `08c0dfa04afdc0f0fae795a3eb4c5ad591f77f7048ea687f4405bb373dcf0771`.
- Reduction: 24,076,432 bytes, approximately 52.2%.
- `liblitertlm_jni.so` (22,692,856 bytes) is present in Full and absent from Lite. Lite retains only `libandroidx.graphics.path.so` (10,096 bytes).

This confirms the native runtime is excluded from the Lite APK at the package level. It does not establish runtime behavior on a physical device: Full offline inference, Lite's clear local-runtime-unavailable state, cloud routing, side-by-side install, separate data directories and independent uninstall remain to be tested on the target Android phone.

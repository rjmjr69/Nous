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

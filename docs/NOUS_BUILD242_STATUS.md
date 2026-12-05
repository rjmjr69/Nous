# Build242 Status — Secure Full/Lite Optional Local Runtime

**Date:** 2026-12-04 (owner-local date)  
**Branch:** `feature/build242-secure-full-lite-local-runtime`  
**Base:** verified Build241 commit `17e022b081141ae52cafdf4b8d37392f524ae9ff`  
**Target:** NOUS `1.10.196`, versionCode `242`  
**CI:** run #842 — https://github.com/rjmjr69/Nous/actions/runs/47452783302  
**Result:** passed; debug artifacts published.  
**No merge:** this is an isolated development branch; no main/release branch was modified.

## Scope

Carry Build238's optional local-runtime packaging onto the newer, verified Build241 security and OpenRouter base. Publish two installable debug variants:

- **Full:** keeps existing application ID and LiteRT-LM local inference.
- **Lite:** uses `.lite` application ID suffix, excludes LiteRT-LM native runtime, and reports local inference as unavailable rather than silently treating it as a successful provider.

Build242 preserves Build241's authenticated backup/restore, exact-scope owner authorization, OpenRouter endpoint allowlists, BYOK confirmation and account-quota protections.

## CI evidence — run #842

- Build238-derived Full/Lite patcher passed.
- Combined Build241 security/OpenRouter + Build242 Full/Lite validator passed.
- Full and Lite APK compilation passed.
- Full: **68 suites / 342 tests / 0 failures / 0 errors / 0 skipped**.
- Lite: **68 suites / 342 tests / 0 failures / 0 errors / 0 skipped**.
- CodeQL passed.
- Android Lint completed; findings remain advisory pending baseline review.
- Full and Lite APK metadata recorded and both APK artifacts uploaded.
- The workflow's Lite size gate passed: at least 15,000,000 bytes smaller than Full and no `liblitertlm_jni.so` in Lite.

## Direct artifact inspection

Artifact ZIP: `15904430767`  
Diagnostics ZIP: `15904285817`  
Source ZIP: `15904480671`

| Variant | APK size | SHA-256 |
|---|---:|---|
| Full | 46,176,618 bytes (44.04 MiB) | `66d65f1b880e4c274647f7dec733b8767f111d7c4a0067425c6fe9f42ad86831` |
| Lite | 22,100,186 bytes (21.08 MiB) | `f8c68062e3f798a64f9045afdbc443c20b93f6df4c8e21cd291d0f9332e04687` |

Lite saves **24,076,432 bytes (about 22.96 MiB; 52.1% of Full APK size)**.

Direct ZIP inspection confirmed:
- Full contains `lib/arm64-v8a/liblitertlm_jni.so` (22,692,856 bytes).
- Lite does not contain `liblitertlm_jni.so`; it retains only `libandroidx.graphics.path.so` (10,096 bytes).

These are debug APK measurements. They are not release-size guarantees.

## Research findings and implementation consequences

- Android Gradle product flavors support distinct source sets, variant dependencies and application IDs while sharing common code. Build242 uses `fullImplementation` for LiteRT-LM and `src/full` / `src/lite` runtime adapters.
- Google AI Edge documents LiteRT-LM's Android Engine lifecycle, GPU/NPU backends and background initialization guidance.
- Practitioner issue reports identify real compatibility risks: long-running model mmap/PSS growth and device/version-specific multimodal CPU-path crashes. These reports are leads with scoped reproduction, not universal claims. See the research report.
- Current upstream release notes advertise LiteRT-LM v0.20.1, while this branch intentionally retains the v0.19.1 version that Build238 originally tested. Do not upgrade the dependency solely because a newer release exists; create a separate compatibility test and review API/ABI and model regressions first.

## Remaining acceptance gates

1. Install Full and Lite side by side on the owner's Android phone.
2. Verify Full can load a supported local model and complete offline inference.
3. Verify Lite starts, clearly disables local inference and continues to use only eligible provider routes.
4. Verify Lite cannot access Full's app-private credentials, conversations or owner state.
5. Verify uninstalling either variant leaves the other intact.
6. Measure model-load latency, time-to-first-token, decode throughput, peak memory/PSS, thermal/battery behavior and crash/recovery behavior on the actual device.
7. Review advisory lint findings and confirm no release signing or publishing occurs without the separate release approval.

**Build242 is CI-verified, not device-accepted or release-signed.**

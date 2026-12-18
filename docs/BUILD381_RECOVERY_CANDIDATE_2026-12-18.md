# Build381 recovery candidate — 2026-12-18

## Objective
Produce a genuine, install-over-Build380 test candidate at versionName 1.10.327 / versionCode 381, based directly on current main rather than relabeling the Build387 source tree.

## Source composition
- Baseline: main `40a2357c6f42c8086fbd89515502a6fa19c1250c`.
- Candidate: `7eca37c2f5a188b99e54fd1c15a7334d57dba0ba` (branch `build381/recovery-candidate-20261218`).
- Build381 GUI, chat provenance, route diagnostics, keyless Gemini Nano provider/startup selection and associated tests were ported from the pre-Build382 Build381 source snapshot.
- Unsupported-capability route fallback and unary/streaming regression coverage were ported from PR #236.
- Full first-run setup prompt uses a new v3 preference key and records the seen state only after an owner action. The setup prompt is no longer marked seen in the provider exception path.
- Model guide actions are vertically stacked and full width.

## Safety boundaries
- Gemini Nano is Android/AICore-managed and keyless; it does not use a cloud credential.
- Automatic fallback remains subject to the owner's setting, Free Only eligibility, existing provider credentials, and paid-provider authorization. No credential or paid consent is inferred.
- Local model download is not automatic. The Qwen3 starter downloader from the later Build387 work is not part of this candidate.

## Required validation on the exact PR head
1. Full and Lite unit tests; Kotlin compilation; Android lint; R8; APK assembly and size budgets.
2. Process-death/no-replay, docs hygiene and agent continuity.
3. Inspect diagnostics for ordinary-chat route eligibility, Nano unsupported-capability fallback, and first-run prompt policy tests.
4. Retrieve both APKs; verify versionCode 381, package IDs, signing identity, sizes, SHA-256 and source provenance.
5. Owner handset acceptance: first launch prompt, ordinary Q&A, Nano supported/unavailable paths, free configured cloud fallback, and model guide button layout.

## Status — refreshed 2026-12-18 21:20 UTC

- Current PR #238 exact head: `e6e103d57269208c096a69fbe68724b54523fc70`; base main `40a2357c6f42c8086fbd89515502a6fa19c1250c`. The candidate is 17 commits ahead / 0 behind at the latest comparison.
- Android CI run `50366229980`: Full/Lite unit tests, lint, release R8 minification, Full/Lite **debug** APK assembly and SBOM generation completed. The subsequent metadata step failed because the **Lite debug APK** exceeded the size gate.
- Lite debug APK: 31,203,195 bytes vs. 29,360,128-byte budget (1,843,067 bytes over). The DEX section accounts for 29,012,430 compressed bytes across 12 DEX files. Full debug APK is within its configured budget.
- Important measurement distinction: CI runs `minifyFullReleaseWithR8` and `minifyLiteReleaseWithR8`, but the size gate and upload step target `full/debug` and `lite/debug`. The measured debug package is not the minified release package.
- The candidate adds `com.google.mlkit:genai-prompt:1.0.0` for keyless Gemini Nano. Lite release R8 usage output lists GenAI implementation classes as removed, while the debug APK is unminified. This makes the GenAI dependency a plausible contributor to the debug DEX growth, but its exact byte contribution has not yet been isolated. Do not move it out of Lite or remove keyless Nano behavior without a measured alternative.
- Process-death/no-replay run `50366230053`, Docs Hygiene `50366229999`, and Agent Continuity `50366230058` passed on the exact head.
- Diagnostics artifact `17258429053` is available. It includes DEX entry sizes, APK metadata hashes, and Full/Lite release R8 mapping/usage outputs. No Full/Lite APK artifact was published because the size gate failed.
- CI-reported debug APK hashes: Full `3d3998995d8c3431bc443cec3ca0f9f1a96fcf9e5090e3dd6820a20f27204cdd`; Lite `226b483ad35c2cebff409ebfb631567b67f75c7b3ace07ccc1a301ec8e98e490`. These are diagnostic hashes, not independently inspected APK/signature verification.
- Package IDs, manifest version metadata, signing certificate, and Build380 in-place update compatibility remain unverified. No owner handset acceptance is claimed.
- Next: isolate debug DEX contribution by dependency/package, prioritizing the newly added GenAI SDK, then make a measured size reduction that preserves Lite keyless Q&A. Do not relax the 28 MiB budget. Rerun exact-head Android CI, process-death, docs and continuity; only then retrieve and verify both APKs.

No merge or release claim. Preserve the working Build380 installation and its data.


## Lite debug size-recovery experiment — 2026-12-18

- Isolated branch: `build381/lite-apk-size-recovery-20261218`, created from PR #238 head `3ef5f33a95d0e73aadc09b7bfc8dd9cc2cd4f86e`.
- Experiment commit: `5b8768a3dacd8a597ed7ab668959e217bc40e35c`.
- Change: enable R8 minification and resource shrinking for Full/Lite debug variants using the same ProGuard configuration as release. Debug variants remain debuggable; mapping outputs must be retained for symbolication.
- Why: CI's Lite size gate measures the debug APK, not the already-minified release APK. Latest measured Lite debug was 31,203,195 bytes against the unchanged 29,360,128-byte budget (1,843,067 over). The release minification task itself passed.
- Status: unvalidated experiment. It is not yet a Build381 fix. Exact-head Full/Lite tests, lint, debug R8, APK assembly/size, process-death/no-replay, docs hygiene and continuity must pass. Verify mapping retention and install/launch/Q&A before acceptance.
- Build380 remains the protected, owner-tested fallback. No merge, APK publication, signature compatibility, or owner-device acceptance is claimed.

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

## Status
Candidate source is committed at exact PR head `a2df122fdf9379cb1050a33c927d74e377052683`.

- Android CI run `50363082689`: **failed at the explicit Lite APK size gate**. Full/Lite unit tests, lint, R8 and APK assembly completed. Lite output is 31,203,195 bytes against a 29,360,128-byte budget (1,843,067 bytes over). Full output is below its 57,671,680-byte budget.
- Build-log SHA-256: Full `ded36117478268c5c0bc73b2acb878144dd9cd6b99c632d1fb5ec28c11acc2fa`; Lite `6260b51d1146c61af9342011d1f545678af4dabe37440f18c7237d7e8c5d9524`. APKs were built in CI but the size-gate failure prevented their upload.
- Diagnostics artifact `17257776531` is available. Process-death/no-replay run `50363082632` passed; artifact `17256469656`. Docs hygiene `50363083441` and continuity `50363082744` passed.
- Package IDs, manifest version metadata and signing certificate have not yet been independently verified. In-place Build380 update compatibility is not established.
- Next: reduce Lite DEX footprint without relaxing the size budget or dropping required functionality; rerun all exact-head checks. Then retrieve both APKs and verify package/version/signature/hash before owner device testing.

No merge or release claim. Preserve the working Build380 installation and its data.

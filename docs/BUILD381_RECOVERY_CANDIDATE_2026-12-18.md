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
Candidate source committed. Exact-head CI is running/pending on code head `16062dd423e967d0f77db86947772937a092d2d7`; all APK/device acceptance gates remain pending. No merge or release claim.

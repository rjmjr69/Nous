# NOUS Active Handoff — Build242 and GUI — December 4, 2026

## Current verified build
- Build241: CI run #838 passed; see Build241 status and artifact evidence.
- Build242: branch `feature/build242-secure-full-lite-local-runtime`; version 1.10.196 / code 242; CI run #842 passed.
- Build242 Full: 68 suites / 342 tests, no failures/errors/skips; 46,176,618-byte debug APK.
- Build242 Lite: 68 suites / 342 tests, no failures/errors/skips; 22,100,186-byte debug APK.
- Lite is 24,076,432 bytes smaller and excludes `liblitertlm_jni.so`; Full retains it.
- CodeQL passed; advisory lint completed.
- APK artifact #15904430767; diagnostics #15904285817; source #15904480671.
- APK hashes and detailed research are in `NOUS_BUILD242_STATUS.md` and `NOUS_RESEARCH_REPORT_BUILD242_OPTIONAL_LOCAL_RUNTIME_2026-12-04.md`.

## Branch safety
- Build242 is isolated and based on verified Build241.
- Do not merge into main or release branches without explicit owner approval.
- No production GUI changes are authorized by this handoff.
- Do not claim physical-device acceptance: owner-phone installation and inference testing remain outstanding.
- Continue the separate workstreams; do not overwrite another active branch's commits.

## GUI work
- Existing concepts: Quiet Core, Context Appears, Quiet Signal, Adaptive Presence States, Owner-Led Adaptation.
- New visual direction sheet: three alternatives, Quiet Core / Context Appears / Quiet Signal. It is a concept illustration only, not an editable Figma implementation or app build.
- Preferred next step: create semantic editable Figma screens on a separate design page/file, inspect the earlier tldraw concept board once it is actually open, and compare candidates before production adoption.
- Do not commit GUI changes to app source without owner selection.

## Research standard
Read `docs/NOUS_RESEARCH_STANDARDS.md` before each new technical research/change cycle. Research must cover official docs, source/issues, academic work, practitioner reports, counterevidence and operational test evidence. Record scope and limits. Avoid paid services or dependencies without clear need and owner authorization.

## Next engineering steps
1. Owner-phone Full/Lite side-by-side install and data isolation test.
2. Full offline local inference smoke test; Lite local-provider unavailable/fail-closed test.
3. Long-session memory and thermal/battery measurements on actual hardware.
4. Separate v0.20.0/v0.20.1 LiteRT-LM compatibility experiment; do not silently upgrade current branch.
5. Refresh README, roadmap and build history with subsequent verified work.
6. Continue parallel security, provider, task-execution, research workspace and GUI workstreams.

# Build229 Test Report

**Build:** NOUS 1.10.183 / code 229  
**Baseline:** verified Build227 / code 227  
**Current run:** #653 / 47269269886 — pending

## Regression coverage

- Trusted intent binds task ID, original request digest and owner-session digest.
- Whitespace/case normalization does not change intent; goal expansion does.
- Planner drift is blocked before any tool handler runs.
- Accessibility and web observations default to untrusted.
- Model-generated summaries cannot upgrade untrusted source provenance.
- Unknown provenance stays unknown.
- Missing parent references and duplicate observation IDs are rejected.
- Chat coordinator forwards original user-authored text into the trusted runtime.
- No tools are advertised when original user intent is missing or exceeds the bound.

## Previous CI failure and repair

Run #639 failed Kotlin compilation:
- `observationLedger` property had not been inserted into AgentTaskExecutor.
- The finally cleanup patch emitted a literal escaped newline.

The patcher was corrected in commit `4be88ec80b7252f6d22fdc74451a468852c90ae3`. Run #653 is testing the correction.

## Pending gates

Kotlin compilation, complete unit suite, CodeQL, Android Lint, APK version/hash, source archive, diagnostics archive and artifact verification. Device acceptance remains separate.


## Final CI result — December 4, 2026

**Run #653 / 47269269886: SUCCESS.** The generated source validation and patch checks passed; Kotlin/Android compilation and the full `testDebugUnitTest` task passed; CodeQL completed successfully; Android Lint completed (findings remain advisory under the configured baseline); APK, source archive and diagnostics artifacts uploaded.

- APK artifact: `15810718164`
- Diagnostics artifact: `15810552033`
- Build229 source artifact: `15810437118`
- Source archive: `15810351404`
- APK SHA-256: `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`
- APK size: approximately 44 MiB

This confirms CI only. Physical-device acceptance, restore/recovery tests on a real device, release signing and release publication remain outstanding. This section supersedes the earlier pending-gates wording above.
 

## Final CI verification — run #653
- Workflow: https://github.com/rjmjr69/Nous/actions/runs/47269269886 — SUCCESS.
- Source commit: `4be88ec80b7252f6d22fdc74451a468852c90ae3`.
- Build and unit-test task succeeded; CodeQL and Android Lint completed; artifact uploads succeeded.
- APK: 46,110,710 bytes; SHA-256 `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`.
- Artifacts: APK 15810718164; diagnostics/JUnit 15810552033; patched source 15810437118.
- Exact test count is intentionally not stated until extracted from JUnit XML. Physical-device acceptance remains pending.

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

# NOUS Build312 status — December 10, 2026

## Candidate
- Branch: `security/build312-observation-lineage-overflow-latch`
- Base: Build311 candidate branch `security/build311-provenance-overflow-latch`
- Version: 1.10.299 / versionCode 312.
- Purpose: complete the task-scoped observation-lineage resource bound with the same fail-closed semantics already applied to value provenance in Build311.

## Finding
Build309/311's AgentObservationLedger capped each task at 256 observations by silently removing the oldest entry. Missing ancestors already cause summary derivation and lineage resolution to fail closed, but later captures could continue in the same task after part of its lineage had been evicted. The cap did not explicitly represent the fact that the task's observation history had become incomplete.

## Implemented
- Added task-scoped `overflowedTasks` latch.
- At most 256 observations are accepted per task.
- On observation 257, the task's observation records are cleared and the task is latched overflowed.
- Further capture, model-summary derivation, get and lineage resolution are rejected until `clear(taskId)`.
- Clear resets both stored observations and the latch.
- Added a regression test for the 256/257 boundary, rejection of later USER_REQUEST/HOST_STATE observations, summary derivation, lineage lookup and recovery after task cleanup.
- Added Build312 to committed-source push and PR workflow branch filters.
- Version bumped to 1.10.299 / code 312.

## Security interpretation
The observation ledger is a metadata lineage layer; it is not an authorization source. The separate AgentProvenanceLedger continues to preserve direct verified source descriptors and has its own independent bounds. The new latch prevents incomplete observation ancestry from being treated as a complete lineage. It does not claim to solve prompt injection; deterministic registry authorization remains mandatory.

## Validation
- Exact-head PR CI #2019 passed. Full/Lite tests, Android Lint, Full/Lite debug APK assembly, source archive, diagnostics and artifact uploads completed successfully. No physical-device acceptance is claimed.
- Build309 exact-head push #1993 and PR #1994 passed.
- Build310 exact-head push #2014 and PR #2015 passed.
- Build311 exact-head PR #2011 passed.
- Build310's process-restart test uses a new DataStore and registry against the same persisted file; it is not an instrumented Android process-kill test.
- All PRs remain draft/unmerged. No merge, release signing, distribution or physical-device acceptance is authorized.

## Research
- OWASP LLM01:2026 Prompt Injection: https://genai.owasp.org/llm2026/llm012026-prompt-injection/
- OWASP Prompt Injection Prevention Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html
- Android process lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- Android DataStore atomic update: https://developer.android.com/reference/androidx/datastore/core/DataStore

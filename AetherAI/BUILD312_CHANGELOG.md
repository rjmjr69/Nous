# Build312 — Observation lineage overflow latch

**Version:** 1.10.299  
**Version code:** 312  
**Branch:** security/build312-observation-lineage-overflow-latch

## Change

- Replace silent oldest-record eviction in AgentObservationLedger with a task-scoped fail-closed overflow latch.
- The ledger accepts at most 256 observations per task. On the 257th observation it clears that task's in-memory lineage records, latches the task as overflowed and rejects further capture, summary derivation, lookup and lineage resolution until task cleanup.
- clear(taskId) removes both records and the overflow latch, allowing the next task lifecycle to start cleanly.
- Add regression coverage for the 256/257 boundary, blocked later host/user observations, blocked summary derivation, missing lineage, and recovery after explicit cleanup.
- No raw observation text is persisted; no new permissions, tools, provider behavior, retries or external-write capability.

## Security rationale

Silent eviction can remove ancestry needed to interpret later summaries. Missing parents already fail closed, but an explicit task-lifetime latch makes the bound behavior deterministic and prevents later observations from being attached to a partially discarded lineage. The existing separate AgentProvenanceLedger remains independently bounded and fail-closed.

## Validation

Pending exact-head Full/Lite tests, Android Lint and Full/Lite debug APK assembly.

# Build316 mainline port of Build306 — Agent action dispatch enforcement

**Version:** 1.10.303  
**Version code:** 316  
**Base:** Build305 idempotency journal foundation

## Engineering changes

- Injects the encrypted DataStore idempotency journal into the production AgentToolRegistry.
- Consequential tools fail closed when the durable journal is unavailable.
- Atomically reserves one action per task/step, preventing concurrent callers from using different UUIDs to bypass deduplication.
- Persists DISPATCH_STARTED durably before invoking a consequential handler.
- Rechecks owner session, guest mode, tool registration, capabilities and paid-use authorization after the durable dispatch boundary and immediately before handler entry.
- If a pre-handler gate changes, records CONFIRMED_NOT_APPLIED; if a handler is invoked but fails, is cancelled or returns a non-success result, records OUTCOME_UNKNOWN.
- AgentTaskExecutor records CONFIRMED_SUCCEEDED only after independent result verification.
- Verification failure, timeout or cancellation leaves the action owner-review-only; no automatic retry or resume.
- Migrates encrypted journal storage to DataStore 1.3.0 DataStore.Builder with a process/application-scoped CoroutineContext containing a SupervisorJob.

## Regression coverage

- DataStore Builder persistence/reopen tests.
- Concurrent distinct-key reservation race for one task/step.
- Registry dispatch state is DISPATCH_STARTED before handler entry.
- Executor transitions to CONFIRMED_SUCCEEDED only after result verification.
- Failed independent verification records OUTCOME_UNKNOWN and blocks replay.
- Concurrent approved dispatches for one task/step invoke the handler at most once.

## Security boundary

This remains an owner-approved agent execution path. It adds no tool definitions, Android permissions, background execution, auto-resume, automatic retry or paid-provider authorization. External APIs that do not support server-side idempotency can still have ambiguous remote outcomes; those remain OUTCOME_UNKNOWN and require owner review. Physical-device acceptance and release signing remain separate gates.

# Build316 — clean-mainline port of Build306 agent dispatch enforcement

**Version:** 1.10.303  
**Version code:** 316  
**Base:** main / Build305 commit 3a0ebf814a9b633072a39132e47e5adbdfaa4eda

## Purpose

Port the validated Build306 action-journal dispatch enforcement onto current main without importing the stale pre-merge ancestry of PR #55. This is an integration candidate, not a merge to main.

## Included

- Inject encrypted DataStore idempotency journal into production AgentToolRegistry.
- Consequential tools fail closed if the durable journal is unavailable.
- Atomically enforce one unresolved action per task/step, including concurrent callers using different UUIDs.
- Resolve stale PREPARED records as CONFIRMED_NOT_APPLIED only when no handler could have run.
- Persist DISPATCH_STARTED before consequential handler invocation.
- Recheck owner session, guest mode, registration, capability grants and paid-use authorization immediately before handler entry.
- Record CONFIRMED_NOT_APPLIED when the pre-handler authorization gate changes.
- Record OUTCOME_UNKNOWN for cancellation, handler exceptions, non-success results, failed verification or verification timeout.
- AgentTaskExecutor records CONFIRMED_SUCCEEDED only after independent host-side verification.
- DataStore 1.3.0 uses application-scoped IO + SupervisorJob context.
- Port Build306's registry, executor, persistence and concurrency tests.

## Validation

Exact-head PR CI #2075 is in progress on the clean-mainline head. Checkout, Java 21, Gradle 9.3.1 and source verification passed; Full/Lite tests, Lint and APK assembly are running. Build306 PR #55 passed #1958/#1959, but those runs do not validate this port. No APK or green validation is claimed.

## Scope

This candidate currently ports Build306 only. Build307–314 remain separate and require deliberate sequential integration; Build315 is a separate mainline feature candidate. No automatic retries, auto-resume, or new external-write permission is added.

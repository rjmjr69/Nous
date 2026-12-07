# NOUS Build306 status — December 7, 2026

## Current mainline

- PR #46 Build303 integration merged.
- PR #47 OpenRouter Fastest routing merged.
- PR #49 OpenRouter selected-provider attribution merged.
- PR #50 credential-safe Pollinations HTTP merged.
- PR #52 Build304 owner-session privacy and verified-step checkpoints merged.
- PR #54 Build305 encrypted action idempotency journal merged.
- Main version: 1.10.292 / versionCode 305.

## Build306 candidate

- PR #55: https://github.com/rjmjr69/Nous/pull/55
- Branch: security/build306-agent-dispatch-idempotency-enforcement
- Version: 1.10.293 / versionCode 306
- Draft; no merge yet.

## Implemented

- Production AgentToolRegistry receives the encrypted DataStore journal.
- Consequential tools fail closed if the durable journal is unavailable.
- One unresolved action per task/step is enforced atomically, including racing callers using different UUIDs.
- PREPARED is durably reserved; DISPATCH_STARTED is persisted before handler invocation.
- Owner session, guest mode, registration, capabilities and paid-use authorization are rechecked immediately before dispatch.
- Pre-handler gate changes become CONFIRMED_NOT_APPLIED.
- Handler cancellation, exceptions, non-success results, verification failure, timeout or cancellation become OUTCOME_UNKNOWN.
- AgentTaskExecutor only records CONFIRMED_SUCCEEDED after independent verification.
- DataStore 1.3.0 uses DataStore.Builder with an application-scoped Dispatchers.IO + SupervisorJob context.

## Validation

- Initial exact-head push #1951 and PR #1952 failed at Kotlin test compilation due to calling async without an explicit coroutine scope.
- Fixed in commit 4b9ef813a857f82d60941af5f926b86060719c03 by wrapping the two concurrent calls in coroutineScope.
- Fresh exact-head push #1953 and PR #1954 are in progress.
- No successful Build306 validation is claimed until both workflows pass Full/Lite tests, Android Lint and debug APK assembly.

## Safety limits

- No new tool definitions, permissions, background execution, automatic retries, auto-resume, paid-provider authorization or external-write scope.
- Remote providers without server-side idempotency can still have ambiguous outcomes; these remain owner-review-only.
- Physical-device acceptance and release signing remain outstanding.

## Next work

1. Confirm Build306 exact-head CI #1953/#1954.
2. Add crash-injection tests around dispatch-started and result verification.
3. Add owner-review resolution workflow for OUTCOME_UNKNOWN without permitting automatic replay.
4. Port the small AgentTasksScreen Work Center shortcut from superseded PR #31 into a clean mainline-based GUI branch.
5. Perform owner/guest transition acceptance on a physical Android device.

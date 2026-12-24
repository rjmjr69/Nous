# Jarvis storage and draft privacy hardening — 2026-12-22

## Scope

Keep connected-agent encrypted storage work off the Compose main thread and prevent owner chat drafts from being hydrated into the Connected Agents screen while locked or in guest mode.

## Changes

- The current product branch already moves A2A pairing verification, checkpoint writes, receipt writes and refresh/cancel journal access to `Dispatchers.IO`.
- Cancellation/uncertain submission outcomes are persisted under `NonCancellable + Dispatchers.IO` before cancellation is rethrown.
- The Connected Agents task field now starts empty. A chat draft is applied once only after owner unlock; locked and guest states clear the task field.
- Strengthened the cancellation regression to assert exactly one request reaches the remote mock agent and the local journal records `UNKNOWN_OUTCOME`; automatic replay is forbidden.
- The Work Center journal snapshot is already loaded asynchronously through the host runtime on `Dispatchers.IO`.

## Validation

- Docs hygiene: pass on source head `7a57bf8f01703790b5d7da1255f49889be0b3388`.
- Agent continuity gate: pass on that head.
- Emulator process-death/no-replay: pass on that head.
- Full/Lite Android CI run 50954836910 initially failed during Gradle configuration because `org.cyclonedx.bom:3.6.1` could not be resolved from configured plugin repositories; Kotlin compilation had not started and no APK was generated. Exact job retry is queued.
- New draft privacy and strengthened cancellation tests require exact-head Full/Lite CI after this commit.
- Build380 remains protected; no install recommendation without package/version/signing verification.

## Design decision

Do not copy the older PR #287 coordinator implementation wholesale. The current product branch contains newer owner-lock-safe journal receipt methods (`recordRemoteTaskAfterAuthorizedOperation`, `markUnknownOutcomeAfterAuthorizedOperation`) and already performs coordinator disk work on IO. Cherry-pick only still-needed privacy/test behavior, then revalidate the complete current branch.

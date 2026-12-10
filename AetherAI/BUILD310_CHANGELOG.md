# Build310 — agent crash-boundary and restart-safety validation

**Version:** 1.10.297  
**Version code:** 310  
**Base:** Build309 provenance-carrying summaries

## Purpose

Validate the consequential action lifecycle at the two cancellation boundaries and across a process restart. Android may terminate an application process without calling Activity.onDestroy; a durable journal, not an in-memory callback, must preserve the no-replay decision.

## Implemented in this candidate

- Cancellation while a consequential handler is suspended: assert DISPATCH_STARTED is durable before handler entry, cancellation produces OUTCOME_UNKNOWN, and a fresh approved attempt cannot invoke the handler again.
- Cancellation while independent result verification is suspended after the handler returned success: assert the journal remains DISPATCH_STARTED until verification; cancellation changes it to OUTCOME_UNKNOWN and replay remains blocked.
- Process-restart simulation with a real DataStore file: first runtime returns from the handler but is terminated before independent verification/confirmation; a new DataStore instance and new registry reopen the journal, expose the unresolved action to owner review, and refuse a replay even with a newly issued approval.
- Version increment and CI branch filters for this isolated candidate.

## Safety properties under test

- No automatic retry, replay, resume, or success inference after process loss.
- A fresh approval does not erase an unresolved dispatch record.
- Handler completion alone is not enough to record CONFIRMED_SUCCEEDED; independent verification and durable confirmation are required.
- A test-only restart simulation is not represented as an Android instrumentation test that forcibly kills a real app process.

## Research

- Android process lifecycle: https://developer.android.com/guide/components/activities/process-lifecycle
- Android saved-state guidance: https://developer.android.com/topic/libraries/architecture/saving-states
- DataStore transactional atomic update: https://developer.android.com/reference/kotlin/androidx/datastore/core/DataStore.html
- DataStore release notes: https://developer.android.com/jetpack/androidx/releases/datastore

## Validation

Exact-head Full/Lite tests, lint and debug APK assembly pending. Physical-device process-kill and owner/guest acceptance remain separate.

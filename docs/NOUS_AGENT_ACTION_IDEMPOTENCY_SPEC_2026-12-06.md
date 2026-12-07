# NOUS agent action idempotency contract — December 6, 2026

## Purpose

Prevent a consequential local or external write from being repeated after retries, duplicate dispatch, cancellation, timeout, process death, or an uncertain network response. This is a prerequisite for external writes and autonomous retries; it does not authorize either capability.

## Implemented in this branch

- A metadata-only idempotency record keyed by a host-generated UUID.
- SHA-256 request fingerprint bound to both the validated argument digest and the complete app-owned authorization-envelope digest.
- Explicit dispatch lifecycle: PREPARED → DISPATCH_STARTED → CONFIRMED_SUCCEEDED / CONFIRMED_NOT_APPLIED / OUTCOME_UNKNOWN.
- Duplicate dispatch is blocked while in flight; confirmed success is never dispatched again; an unknown outcome requires owner review; confirmed non-application requires a new key.
- Terminal states cannot transition back to dispatch.
- A persistence interface specifies atomic compare-and-set and durable-before-return semantics.

## Safety boundary

This is the domain contract and policy layer only. It is not yet wired into AgentToolRegistry dispatch and has no production journal implementation. Therefore it does not yet provide crash-safe at-most-once execution. Existing agent execution remains owner-approved and review-only on recovery; no automatic replay or external-write expansion is enabled.

A future journal must be durable, encrypted at rest, atomically compare-and-set state, and persist DISPATCH_STARTED before the handler can produce a side effect. If the process stops after DISPATCH_STARTED, recovery must classify the result as OUTCOME_UNKNOWN unless an authoritative server-side idempotency response or lookup proves otherwise. It must never infer failure from a timeout.

Do not use SharedPreferences for this journal. Android's current guidance documents that SharedPreferences lacks transactional semantics and can expose state before durable disk persistence. Evaluate Room for a bounded indexed journal or DataStore for a small whole-record store, with encryption and crash-injection tests. A remote Idempotency-Key header is useful only when the receiving API explicitly documents support; a client-generated header alone does not make a server operation idempotent.

## State policy

| Existing state | Same key + same fingerprint | Required behavior |
| --- | --- | --- |
| No record | New request | Atomically reserve PREPARED |
| PREPARED | Same request | Persist DISPATCH_STARTED, then dispatch once |
| DISPATCH_STARTED | Duplicate/concurrent request | Block duplicate; classify as uncertain |
| CONFIRMED_SUCCEEDED | Duplicate request | Do not dispatch again; present prior confirmed status |
| CONFIRMED_NOT_APPLIED | New attempt | Require a new key and fresh owner approval |
| OUTCOME_UNKNOWN | Retry request | Require owner review; no automatic retry |
| Any record | Different fingerprint | Reject key reuse |

## Research basis

- Android DataStore API: ACID guarantees and atomic, serialized read-modify-write via updateData. DataStore is intended for small state; Room is recommended for larger/relational datasets. https://developer.android.com/reference/androidx/datastore/core/DataStore
- Android SharedPreferences API: documents lack of transactional semantics and durability caveats; recommends DataStore or Room for new storage. https://developer.android.com/reference/android/content/SharedPreferences
- IETF HTTPAPI Internet-Draft, Idempotency-Key header (-09, 21 Nov 2026): key must not be reused with a different payload; fingerprinting is an optional request-identity mechanism; duplicate concurrent requests and completed retries need distinct handling. This remains an Internet-Draft, not a final RFC. https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09

## Validation and next work

- Unit tests cover reservation, one-time dispatch policy, concurrent duplicate blocking, confirmed success, unknown outcome, confirmed non-application, key/fingerprint mismatch, terminal transitions and fingerprint binding.
- Next implementation slice: choose encrypted transactional persistence, implement atomic reserve/transition/find, add crash-point and concurrent-reservation tests, then integrate with the registry. Do not enable external writes or retries until that slice passes exact-head Full/Lite CI and owner review.


## Build305 persistence implementation update — encrypted transactional journal

The next implementation slice now uses Jetpack DataStore 1.3.0 with a custom serializer encrypted through NOUS's existing Android-Keystore-backed SecureKeyVault. The journal file is placed under noBackupFilesDir. DataStore updateData provides serialized atomic read-modify-write semantics; the journal caps entries at 128 and fails closed when unresolved records fill capacity. PREPARED and terminal records have bounded retention; DISPATCH_STARTED and OUTCOME_UNKNOWN are never silently pruned.

The implementation persists metadata only (UUID, hashes, task/step/tool identifiers, state and timestamps). It contains no raw arguments, outputs, credentials, approval grants or owner-session IDs. The production store interface now implements reserve, compare-and-set transition and lookup. Registry dispatch integration remains a separate next gate: dispatch must durably move PREPARED to DISPATCH_STARTED before the handler can create a side effect.

Research refresh: AndroidX DataStore 1.3.0 became stable on 21 October 2026. Android documents ACID guarantees and atomic serialized updateData. The 1.3.0 release also includes datastore-tink AeadSerializer, although this branch reuses NOUS's existing SecureKeyVault purpose-scoped AEAD rather than introducing another keyset. https://developer.android.com/jetpack/androidx/releases/datastore ; https://developer.android.com/reference/androidx/datastore/core/DataStore

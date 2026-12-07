# NOUS agent action idempotency — Build305 implementation specification

## Purpose

Prevent consequential local or external writes from being repeated after retries, duplicate dispatch, cancellation, timeout, process death or an uncertain network response. This is a prerequisite for safer future external writes and autonomous retries; it does not authorize either capability.

## Implemented in Build305

- Metadata-only action record keyed by a host-generated UUID.
- SHA-256 fingerprint binds the validated argument digest to the complete app-owned authorization-envelope digest.
- Explicit lifecycle: PREPARED → DISPATCH_STARTED → CONFIRMED_SUCCEEDED / CONFIRMED_NOT_APPLIED / OUTCOME_UNKNOWN.
- Duplicate dispatch is blocked while in flight; confirmed success is never replayed; unknown outcomes require owner review; confirmed non-application requires a new key and fresh approval.
- Terminal states cannot transition back to dispatch.
- Encrypted transactional journal implemented with Jetpack DataStore 1.3.0 and NOUS SecureKeyVault purpose-scoped Android-Keystore-backed AEAD.
- Durable atomic reserve, compare-and-set transition, lookup by idempotency key and latest attempt by task/step.
- Bounded 128-record journal in noBackupFilesDir. PREPARED and terminal records have bounded retention; DISPATCH_STARTED and OUTCOME_UNKNOWN records are never silently pruned.
- Serialization stores only UUID, digests, task/step/tool identifiers, state and timestamps. It does not store raw arguments, outputs, credentials, approval grants or owner-session IDs.

## Explicit non-claim / integration gate

The policy and encrypted journal are implemented and tested, but they are **not yet wired into AgentToolRegistry dispatch**. Consequently, Build305 does not yet guarantee crash-safe at-most-once side effects. No automatic retry, auto-resume or new external-write capability is enabled.

The next integration must:
1. Resolve the latest attempt by task and step before allocating another key.
2. Revalidate current owner/guest session and require fresh exact-action authorization.
3. Atomically reserve PREPARED and durably transition to DISPATCH_STARTED before invoking a consequential handler.
4. Treat cancellation, timeout, process death or uncertain network response after DISPATCH_STARTED as OUTCOME_UNKNOWN unless authoritative evidence proves the action was not applied.
5. Never infer non-application from timeout alone; no automatic retry or replay.
6. Record CONFIRMED_SUCCEEDED only after independent host-side result verification.
7. Add registry-boundary duplicate concurrency tests and crash injection at each durable transition.

## State policy

| Existing state | Same key + same fingerprint | Required behavior |
| --- | --- | --- |
| No record | New request | Atomically reserve PREPARED |
| PREPARED | Same request | Persist DISPATCH_STARTED, then dispatch once |
| DISPATCH_STARTED | Duplicate/concurrent request | Block duplicate; unresolved result is uncertain |
| CONFIRMED_SUCCEEDED | Duplicate request | Do not dispatch again; present prior confirmed status |
| CONFIRMED_NOT_APPLIED | New attempt | Require a new key and fresh owner approval |
| OUTCOME_UNKNOWN | Retry request | Require owner review; no automatic retry |
| Any record | Different fingerprint | Reject key reuse |

## Storage and encryption design

- Jetpack DataStore 1.3.0 whole-snapshot storage, suitable for this small bounded journal.
- updateData serializes atomic read-modify-write operations and completes after durable persistence.
- Custom serializer encrypts/decrypts through the existing NOUS SecureKeyVault purpose agent_action_journal_v1.
- The journal file lives under noBackupFilesDir; corrupt/unreadable ciphertext fails closed rather than silently returning an empty journal.
- Capacity is 128 records. When unresolved records occupy capacity, new reservations fail closed rather than deleting evidence.
- Future migration to Room should be considered only if record volume/query requirements grow materially.

## Research basis

- Android DataStore 1.3.0 stable release notes (21 October 2026): https://developer.android.com/jetpack/androidx/releases/datastore
- DataStore updateData: ACID guarantees, serialized atomic read-modify-write and durable completion: https://developer.android.com/reference/androidx/datastore/core/DataStore
- DataStore 1.3.0 introduces DataStore.Builder as the modern alternative to DataStoreFactory; Android recommends an application-scoped CoroutineContext with a Job: https://developer.android.com/reference/androidx/datastore/core/DataStore.Builder
- IETF HTTPAPI Idempotency-Key Internet-Draft -09: key reuse with a different payload must be rejected; server-side support is necessary for remote deduplication. This is an Internet-Draft, not a final RFC: https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09

## Validation

- 10 policy tests and 7 journal/storage tests.
- The corrected Build305 code-bearing source head passed exact-head PR CI #1927 (Full/Lite tests, Android Lint, Full/Lite debug APK assembly, source archive, diagnostics and artifacts).
- The Build305 version bump and documentation reconciliation are new commits and require fresh exact-head CI.
- Registry dispatch integration and physical-device acceptance remain pending.

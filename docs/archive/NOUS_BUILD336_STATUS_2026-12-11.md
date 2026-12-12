# NOUS Build336 — encrypted agent journal corruption fail-closed

**Date:** December 11, 2026  
**Branch:** `security/build336-journal-integrity-clean-main`  
**Base:** current main (Build334)  
**Status:** Clean source/test port committed; exact-head CI pending.

## Purpose

The encrypted agent-action idempotency journal is safety-critical evidence. If unreadable bytes are silently replaced with a default empty snapshot, an unresolved `DISPATCH_STARTED` / `OUTCOME_UNKNOWN` record could disappear and a consequential side effect could become replayable.

## Included

- `AgentActionJournalSerializer` classifies empty persisted bytes, ciphertext/decryption failure, malformed decrypted payload, unsupported schema and oversized journal data as `CorruptionException`.
- DataStore's default rethrow behavior is retained; no `ReplaceFileCorruptionHandler` or empty-snapshot recovery is installed.
- Four regression tests verify tampered ciphertext preservation, malformed plaintext, unsupported schema and empty existing stream.
- Ordinary stream I/O errors remain `IOException`.

## Historical validation

The original PR #81 exact-head CI #2324/#2325 passed on commit `3c0a26447d084dcac4786d696bf542d04cef73ec`: 668 Full tests and 668 Lite tests passed, lint and Full/Lite debug APK assembly passed. That was a different, stale branch head and is not counted as validation of this clean current-main port.

## Current validation

Fresh Full/Lite tests, Android Lint and Full/Lite debug APK assembly are required on PR #100. No current-head pass is claimed yet.

## Security

No new tool, provider, permission, network behavior, paid use, retry, auto-resume, or external-write capability. Journal corruption remains visible as a failure and the original bytes are not silently replaced.

## Research

- https://developer.android.com/reference/kotlin/androidx/datastore/core/CorruptionHandler
- https://developer.android.com/reference/androidx/datastore/core/CorruptionException
- https://developer.android.com/topic/libraries/architecture/datastore

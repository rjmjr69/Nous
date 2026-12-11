# NOUS Agent Execution and Security Design — Current State December 10, 2026

## Purpose
NOUS may plan and perform owner-authorized tasks, but the model is never the authority for granting access. The host app owns policy, identity, approval, action identity, persistence, dispatch and verification.

## Current mainline
Build305 / 1.10.292 / code305 is main. PR #54 added the encrypted metadata-only action idempotency journal. Registry-level dispatch enforcement remains in draft candidates #69–#74.

## Required execution lifecycle
1. Parse a user request into a bounded task plan.
2. Resolve each requested capability to a registered host tool.
3. Validate arguments and task/step identity.
4. Re-check owner/guest session and exact-action approval.
5. Create or find the durable action attempt; do not mint a new key while an earlier attempt is unresolved.
6. Persist DISPATCH_STARTED before invoking a consequential handler.
7. Execute within bounded time/step limits and propagate cancellation.
8. Independently verify the result where possible.
9. Record confirmed success or confirmed non-application; otherwise mark OUTCOME_UNKNOWN and require owner review.
10. Preserve provenance and show truthful status to the owner.

## Idempotency journal
Build305 provides encrypted DataStore persistence using SecureKeyVault Android-Keystore-backed AEAD. Records are metadata-only and bind a host UUID to a SHA-256 fingerprint of validated arguments and the complete app-owned authorization envelope. States: PREPARED, DISPATCH_STARTED, CONFIRMED_SUCCEEDED, CONFIRMED_NOT_APPLIED and OUTCOME_UNKNOWN. Atomic reserve and compare-and-set transitions prevent duplicate reservations and invalid transitions. Unknown/in-flight records are never silently pruned.

The journal alone is not a remote at-most-once guarantee. The receiving service must support an idempotency key or authoritative lookup. Without that, a timeout or process death after dispatch-started is ambiguous and remains owner-review-only.

## Provenance and owner review
Build319/320 candidates preserve external/derived provenance and require owner acknowledgement where source lineage is incomplete. Unknown results must not be converted into success by model inference. Guests do not receive owner-private task notes, approvals, provider attribution or private history.

## Process-death proof
Build321 uses a host-controlled adb harness and a debug-only isolated service. Android CI #2220 passed. Host workflow #30 failed before app execution because Android Emulator 37 did not receive ANDROID_I_WANT_MY_TCG=yes after selecting -accel off. Fix c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4 sets the variable on the emulator action step and asserts it before launch. Host push #38 is in progress. No process-death pass is claimed yet.

## Automation boundary
WorkManager may wake or surface bounded owner-review work. It is not an autonomous agent runner and must not silently execute consequential actions. No automatic retry/resume for unknown side effects.

## Current branches
- #69 Build318 integration and dispatch candidate.
- #70 Build319 owner provenance acknowledgement.
- #72 Build320 strict privacy request wiring.
- #74 Build321 actual process-death proof.
- #78 Build325 OpenRouter cache-aware routing.
- #79 Build326 Pollinations diagnostics redaction.

## Security rules
- Owner-only actions require exact, fresh host-issued approval.
- No model self-authorization.
- No guest access to owner-private data.
- No credentials, raw action arguments, outputs or grants in journal records.
- Unknown side effects stay OUTCOME_UNKNOWN until authoritative evidence or owner resolution.
- No automatic retry or resume.
- No paid provider fallback without explicit owner authorization.

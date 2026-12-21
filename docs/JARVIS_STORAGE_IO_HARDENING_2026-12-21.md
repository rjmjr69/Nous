# Jarvis storage I/O hardening — 2026-12-21

## Scope
This follow-up removes synchronous encrypted pairing/journal operations from Compose's main thread and makes interrupted submission bookkeeping durable under coroutine cancellation.

- Branch: `feature/jarvis-storage-io-hardening-20261221`
- Base: `feature/jarvis-connected-agent-ui-20261221`
- Latest implementation commit at capture: `c979de865596635ee6efc5c670c5d62e81061bb4`
- Validation: not yet run on this branch; merge only after exact-head Full/Lite, lint, R8, APK and docs checks.

## Changes
- `A2aDelegationCoordinator`: pairing verification, submission-intent journal write, remote identity/status writes and refresh/cancel journal lookup/write now use `Dispatchers.IO`.
- When submission fails or is cancelled after the intent checkpoint, marking the result `UNKNOWN_OUTCOME` runs under `NonCancellable + Dispatchers.IO` before cancellation is rethrown. This preserves the no-auto-replay safety record without blocking the UI.
- Work Center remote-journal counts now load asynchronously in `LaunchedEffect` on `Dispatchers.IO`; locked/guest state clears the snapshot. The owner-only snapshot policy remains the display gate.
- Connected Agents screen pairing verification, pairing writes, revocation and journal reads already run on IO from the prior GUI branch.

## Safety invariants preserved
- The journal stores no raw task text, credentials, chat history, files, contacts, location or remote output.
- Unknown outcomes are never automatically replayed.
- Every operation requires owner access, exact Agent Card pairing and fresh data-egress approval.
- Remote output is not treated as independently verified.
- Build380 remains protected; no APK is an install recommendation without signing verification.

## Verification still required
1. Run Full/Lite unit tests, lint, R8 and APK assembly on the final combined head.
2. Run the dedicated process-death/no-replay workflow on an exact matching head; current PR #283 Android CI does not itself prove emulator process-death behavior.
3. Review thread and independent approval.
4. Inspect artifact package IDs, versionCode, SHA-256 and signing certificate; preserve the existing Build380 installation.
5. Physical Galaxy S23 acceptance remains owner action.

# Jarvis storage I/O hardening — 2026-12-21

## Scope
This follow-up removes synchronous encrypted A2A pairing/journal operations from Compose's main thread and makes interrupted submission bookkeeping durable under coroutine cancellation.

- Follow-up branch: `feature/jarvis-storage-io-final-20261221`
- Base PR: #283, exact base head `a5128a01c942e1c49057a41367966a29679ec5e0`
- Current follow-up code commits: `b01cd77f400259edbf68ad4e6bbe046d1bb5bf20`, `aa70f08fd47d5fcedf60908b7d5fda89d10c4c73`
- Validation: pending on combined final head.

## Changes
- `A2aDelegationCoordinator`: pairing verification, submission-intent journal write, remote identity/status writes and refresh/cancel journal lookup/write use `Dispatchers.IO`.
- If submission fails or is cancelled after the intent checkpoint, mark the journal entry `UNKNOWN_OUTCOME` under `NonCancellable + Dispatchers.IO` before rethrowing cancellation. This preserves the no-auto-replay safety record without blocking the UI.
- Work Center remote-journal counts load asynchronously in `LaunchedEffect` on `Dispatchers.IO`; locked/guest state clears the snapshot.
- Connected Agents UI already moves pairing verification/write/revocation and journal reads off the Compose main thread.

## Safety invariants
- The journal stores no raw task text, credentials, chat history, files, contacts, location or remote output.
- Unknown outcomes are never automatically replayed.
- Every operation requires owner access, exact Agent Card pairing and fresh data-egress approval.
- Remote output is not treated as independently verified.
- Build380 remains protected; no APK is an install recommendation without signing verification.

## Validation required
1. Full/Lite unit tests, lint, R8, APK assembly, SBOM/OSV and docs hygiene on the combined final head.
2. Exact-head emulator process-death/no-replay workflow.
3. Independent code review and PR #210 approval gate.
4. Inspect artifact contents, package IDs, versionCode, SHA-256 and signing certificate.
5. Physical Galaxy S23 acceptance remains owner action.


## CI trigger preservation
The follow-up also restores the two-line `pull_request.branches` filter in `.github/workflows/build.yml` for `feature/unified-capability-catalog-20261216`. The PR #283 branch was one commit behind its integration base because it lacked this filter; carrying the current base version forward prevents the combined integration from accidentally removing Full/Lite CI coverage for stacked follow-up PRs. This workflow-only change must be included in the next exact-head validation.


### Cancellation durability regression test
Added a Robolectric/MockWebServer regression test that starts an approved A2A submission, waits until the request reaches the server, cancels the coroutine while the server withholds its response, and asserts the encrypted journal retains exactly one `UNKNOWN_OUTCOME` entry with no remote task ID and the explicit retry warning. This exercises the NonCancellable + IO checkpoint path; it does not replay or retry the remote request.


### Locked-session draft handoff correction
The Connected Agents screen now applies the copied chat draft only after owner unlock. If opened while locked or as a guest, the draft is cleared; when the owner unlocks for the first time in that screen session, the bounded draft is applied once for review. A later lock clears it and does not silently repopulate it after unlock. This preserves the user-visible review-only handoff without leaving owner draft text in a locked/guest UI state.

The initial Compose state for the task text is now empty; the copied chat draft is applied only from the owner-unlocked LaunchedEffect. This prevents the draft from residing in the screen state at all while the screen first renders locked/guest content.


## Process-death evidence interpretation — run 50925678073

The exact-head emulator workflow passed on `bee8fe3a27a59a0433e31d84e6456c9111067c29`. It ran the Lite debug host probe, force-stopped the entire app process, then launched a fresh process and attempted the same consequential task/step. The second probe returned `status=UNAVAILABLE`, while `handler_count=1` and `review_count=1` remained unchanged. Its `replay=true` field means the duplicate attempt was detected as a replay; it did not execute the handler a second time. This validates the existing host agent task replay guard across process death. It is not a dedicated process-death test of the new A2A remote-task journal; that journal's recovery behavior is covered by its unit tests, and the new cancellation-persistence test still needs exact-head Full/Lite CI.


### Remaining connected-agent UX work after this integration
The pairing registry currently pins the Agent Card fingerprint and endpoint origin but does not retain the Agent Card URL/display profile for a reusable paired-agent directory. After leaving the screen, the owner may need to re-enter the card URL and rediscover the agent before another task. Next follow-up: add an encrypted, versioned paired-agent directory (card URL, display name/version, fingerprint, endpoint origin, approval timestamp), migrate v1 entries fail-closed with a rediscovery-required state, and re-fetch/compare the card fingerprint before reuse. Do not auto-connect or send a task from this list; every task still needs explicit per-request approval. Streaming/progress, artifact retrieval and independent output verification remain future work.

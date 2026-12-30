# A2A task transport milestone — 2026-12-21

## What is implemented

Added encrypted `A2aAgentPairingStore` and `A2aTaskClient` as a bounded A2A 1.0 JSON-RPC transport using the Agent Card's selected `JSONRPC` / `1.0` interface:

- `SendMessage`, `GetTask`, and `CancelTask` methods.
- The pairing store persists exact Agent Card fingerprint and canonical selected endpoint URL in encrypted app-private storage only after explicit owner confirmation. It supports owner-only exact-card verification and revocation, and verifies the exact encrypted registry contents after each committed write; corrupt or unverified state fails closed without overwriting the original ciphertext.
- Every task call requires an unlocked NOUS owner session, a matching persisted pairing, and a fresh explicit data-egress approval for every operation.
- Sends only the explicit user task text; it does not attach chat history, files, location, or other inferred context.
- Authentication is supplied per call; tokens are not persisted by this transport. Auth-required cards reject missing credentials.
- HTTPS endpoint only; validated public DNS answers; no system proxy, cookies, redirects, or automatic retries.
- Bounded task text, token, response bytes, task IDs, artifact count, and network deadlines.
- Validates JSON-RPC 2.0 response IDs and known task states. Remote state is returned as untrusted metadata and is not marked as independently verified NOUS task completion.
- A transport failure after a send explicitly reports that the remote outcome may be unknown; NOUS does not replay the send.

## Regression coverage

Added `A2aTaskClientTest`, `A2aAgentPairingStoreTest`, and `A2aRemoteTaskJournalTest` for send/status/cancel request shapes, exact task IDs, encrypted pairing, owner lock, revocation, corrupt-registry fail-closed behavior, changed card fingerprint, same-origin endpoint-path substitution, explicit data-egress approval, authentication requirements, bounded protocol validation, interrupted process recovery, unknown send outcomes, and journal identity binding. A coordinator integration test verifies that the host persists remote task identity without persisting submitted task text.

## Current UI pricing disclosure — 2026-12-27

The owner-facing connected-agent screen explicitly warns that Agent Card pricing is not verified and that the agent/provider may charge for pairing, task submission, status checks or cancellation. Pairing, task submission and each status/cancel operation require separate owner acknowledgement that charges may apply and pricing may be unverified. UI regression coverage asserts the warning and task-send acknowledgement. This does not make a paid agent free; the owner must verify provider pricing before use.

## Deliberate limitations

A durable `A2aRemoteTaskJournal` and host-authored `A2aDelegationCoordinator` are now implemented. The journal encrypts bounded task identity/status metadata, excludes raw task text and credentials, verifies writes, fails closed on corruption, and marks interrupted work for owner review without replay. The coordinator requires owner unlock, exact card pairing and fresh egress approval; it persists before send, records unknown outcomes conservatively, and supports explicit refresh/cancel. Signal Loom now includes a Jarvis execution card using only host-supplied local task/approval/review counts. However, this remains an integration foundation rather than a complete user-visible connected-agent feature: chat dispatch and task UI are not yet wired to the coordinator, pairing UI is absent, progress streaming/artifact retrieval are absent, and remote outputs are not independently verified. Do not expose generic A2A delegation as a model-callable capability. Next work is owner-facing pairing/consent UI, controlled chat/task orchestration, progress/artifact handling, and independent result verification.

## Validation and safety

Exact-head Full/Lite tests, lint, APK assembly, R8/size, SBOM/OSV, process-death/no-replay and docs/continuity checks are required before acceptance. Physical-device testing is also required. Keep Build380 installed; do not overwrite it until signing continuity is proven.


## Journal visibility and interface update

The Signal Loom Work Center now shows active, owner-review/unknown-outcome, and completed remote-task counts read from `A2aRemoteTaskJournal`. MainActivity supplies those values only when the owner session is unlocked and guest mode is off. The Jarvis card uses the original Aether Sigil and a restrained gradient. The chat top-bar Aether Sigil uses the existing finite entrance animation; it is not an infinite idle animation and respects Android animator settings. This is a UI surface for journal visibility only: no remote task is yet dispatched from the chat tool loop.

## Follow-up reliability repair — 2026-12-24

Code commits:
- Journal transaction/clock safety: `7348d7a244b6963d0e502dea892c92cce6c56b0d` plus monotonic per-entry timestamp follow-up `1fed022085b6d5c22a43215e740b891e0f53aee4`.
- Cross-instance and clock-rollback regression tests: `caff1c4468b2b1c3f97ae0b6c5336ef72f540ba3`.
- Cancellation-safe checkpoint/receipt persistence for submit, refresh and cancel: `e393cf5430aed505031ee04b8d784208f45a51c8`.

The journal now serializes complete public read/modify/write transactions with a process-wide lock shared across instances. Stored records no longer become unreadable solely because the wall clock moves backward; update/recovery timestamps are monotonic per entry. Recovery completion is published only after durable recovery succeeds, and concurrent callers wait for the first recovery attempt. Delegation captures checkpoint creation under NonCancellable and persists successful remote receipts under NonCancellable IO so cancellation cannot silently discard a known remote task identity. No automatic replay was added.

Regression tests cover concurrent writers using two journal instances over the same SharedPreferences and an hour-scale wall-clock rollback. Exact-head Full/Lite, process-death/no-replay, Docs Hygiene and Agent Continuity are pending after all follow-up changes. Additional review items (task-action consent binding, journal-load error presentation, restore routingMode rollback and independent review) remain open.

## Follow-up UI/restore safety — 2026-12-24

- Task-action consent is now remembered by the exact local journal entry plus paired agent card fingerprint/interface URL, not merely by a remote task ID. Switching agent or row invalidates the prior one-use consent.
- Initial journal-load failure is now rendered as a storage/load error, not as “No remote tasks have been recorded.” The UI explicitly avoids implying that failed storage reads mean an empty journal.
- Restore rollback snapshots now include `routingMode`; a failed restore restores it alongside `freeOnlyMode` and the other settings.
- Code commits: A2A workspace `9399f58d48322dc31d9697025807aa3e1ef9e680`; restore snapshot `fdd5f0ec940d800c3a49c323e80d5aad6b445efb`; restore UI rollback `c46aa2f8bfdf7349d6d49e2efd2ac97b8f998567`.
- Exact-head Full/Lite, process-death/no-replay, Docs Hygiene and Agent Continuity are required after synchronization. No device acceptance is claimed.

## Recovery guard regression coverage — 2026-12-24

- Added a concurrent-caller test proving a second recovery call waits until the first durable recovery completes.
- Added a fail-once decrypt test proving failed recovery does not publish completion and can be retried successfully.
- Test commit: `e48cf15dc37978cb4a5c3cec63f63fdc1d47d150`.

## Review remediation checkpoint — 2026-12-24

This section supersedes earlier statements where the review identified gaps.

- **Optional context metadata:** a remote task receipt's validated task ID is now retained even if the optional context ID exceeds the journal's 256-character bound. Oversized context is omitted rather than rejecting the whole receipt. Regression test: `oversizedOptionalContextDoesNotDiscardValidatedRemoteTaskIdentity`.
- **Duplicate remote task IDs:** if one paired endpoint returns the same remote task ID for two distinct local submissions, both records are marked `IDENTITY_AMBIGUOUS`, remain visible in the encrypted journal, and lose the status/cancel controls. Coordinator lookup also requires exactly one matching row. The owner must reconcile the reused identity with the agent provider; NOUS does not guess which task the provider means. Regression test: `duplicateRemoteTaskIdsAreQuarantinedAndCannotBeSilentlySelected`.
- **Journal error visibility:** Connected Agents keeps a separate journal-load error and clears it after a successful reload; Work Center now distinguishes an unavailable journal snapshot from a confirmed empty journal and displays an explicit warning while retaining Manage agents access.
- **Action error handling:** status, cancel and revoke actions clear stale UI errors before starting; successful journal reloads clear the stale journal-load warning without masking a remote-operation failure.
- **Review disposition:** an Agent Card replacement does not silently rebind existing task IDs to a new card fingerprint. The original approved card identity is required for status/cancel. If unavailable, the owner must use the provider's authenticated out-of-band console or restore the original paired card.


- Follow-up also centralizes every Connected Agents journal reload, clearing only the journal-load error on successful reads while preserving remote-operation errors. Work Center provides a real Retry history action and a separate Manage agents action when its journal snapshot is unavailable.

### Exact-head verification

- Source changes and regression tests are committed on `feature/jarvis-connected-agent-ui-20261221`.
- Android Full/Lite, process-death/no-replay, Docs Hygiene and Agent Continuity must pass on the final documented head before merge.
- No device acceptance, owner signing, or release readiness is implied by CI success.
- Work Center also treats a missing/uninitialized agent runtime as unavailable history rather than a successful empty snapshot; Retry history re-runs the load when runtime state changes.

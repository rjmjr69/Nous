# A2A task transport milestone — 2026-12-21

## What is implemented

Added encrypted `A2aAgentPairingStore` and `A2aTaskClient` as a bounded A2A 1.0 JSON-RPC transport using the Agent Card's selected `JSONRPC` / `1.0` interface:

- `SendMessage`, `GetTask`, and `CancelTask` methods.
- The pairing store persists exact Agent Card fingerprint and endpoint origin in encrypted app-private storage only after explicit owner confirmation. It supports owner-only exact-card verification and revocation, and verifies the exact encrypted registry contents after each committed write; corrupt or unverified state fails closed without overwriting the original ciphertext.
- Every task call requires an unlocked NOUS owner session, a matching persisted pairing, and a fresh explicit data-egress approval for every operation.
- Sends only the explicit user task text; it does not attach chat history, files, location, or other inferred context.
- Authentication is supplied per call; tokens are not persisted by this transport. Auth-required cards reject missing credentials.
- HTTPS endpoint only; validated public DNS answers; no system proxy, cookies, redirects, or automatic retries.
- Bounded task text, token, response bytes, task IDs, artifact count, and network deadlines.
- Validates JSON-RPC 2.0 response IDs and known task states. Remote state is returned as untrusted metadata and is not marked as independently verified NOUS task completion.
- A transport failure after a send explicitly reports that the remote outcome may be unknown; NOUS does not replay the send.

## Regression coverage

Added `A2aTaskClientTest`, `A2aAgentPairingStoreTest`, and `A2aRemoteTaskJournalTest` for send/status/cancel request shapes, exact task IDs, encrypted pairing, owner lock, revocation, corrupt-registry fail-closed behavior, changed card fingerprint, explicit data-egress approval, authentication requirements, bounded protocol validation, interrupted process recovery, unknown send outcomes, and journal identity binding. A coordinator integration test verifies that the host persists remote task identity without persisting submitted task text.

## Deliberate limitations

A durable `A2aRemoteTaskJournal` and host-authored `A2aDelegationCoordinator` are now implemented. The journal encrypts bounded task identity/status metadata, excludes raw task text and credentials, verifies writes, fails closed on corruption, and marks interrupted work for owner review without replay. The coordinator requires owner unlock, exact card pairing and fresh egress approval; it persists before send, records unknown outcomes conservatively, and supports explicit refresh/cancel. Signal Loom now includes a Jarvis execution card using only host-supplied local task/approval/review counts. However, this remains an integration foundation rather than a complete user-visible connected-agent feature: chat dispatch and task UI are not yet wired to the coordinator, pairing UI is absent, progress streaming/artifact retrieval are absent, and remote outputs are not independently verified. Do not expose generic A2A delegation as a model-callable capability. Next work is owner-facing pairing/consent UI, controlled chat/task orchestration, progress/artifact handling, and independent result verification.

## Validation and safety

Exact-head Full/Lite tests, lint, APK assembly, R8/size, SBOM/OSV, process-death/no-replay and docs/continuity checks are required before acceptance. Physical-device testing is also required. Keep Build380 installed; do not overwrite it until signing continuity is proven.


## Journal visibility and interface update

The Signal Loom Work Center now shows active, owner-review/unknown-outcome, and completed remote-task counts read from `A2aRemoteTaskJournal`. MainActivity supplies those values only when the owner session is unlocked and guest mode is off. The Jarvis card uses the original Aether Sigil and a restrained gradient. The chat top-bar Aether Sigil uses the existing finite entrance animation; it is not an infinite idle animation and respects Android animator settings. This is a UI surface for journal visibility only: no remote task is yet dispatched from the chat tool loop.

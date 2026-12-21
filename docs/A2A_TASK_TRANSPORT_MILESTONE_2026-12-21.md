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

Added `A2aTaskClientTest` and `A2aAgentPairingStoreTest` for send/status/cancel request shapes, exact task IDs, encrypted pairing, owner lock, revocation, corrupt-registry fail-closed behavior, changed card fingerprint, explicit data-egress approval, authentication requirements, and bounded protocol validation.

## Deliberate limitations

This is a transport layer milestone, not yet a user-visible connected-agent feature. It is not yet wired into the chat tool loop, capability catalog execution bridge, durable remote task journal, progress UI, or result-verification workflow. Do not advertise generic A2A delegation as complete or expose this client to model-authored calls. Next work must add a durable owner-paired profile and remote task journal, then connect a user-approved delegation action to the existing task executor with cancellation and independent output verification.

## Validation and safety

Exact-head Full/Lite tests, lint, APK assembly, R8/size, SBOM/OSV, process-death/no-replay and docs/continuity checks are required before acceptance. Physical-device testing is also required. Keep Build380 installed; do not overwrite it until signing continuity is proven.

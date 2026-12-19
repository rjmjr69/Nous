# Build391 — Build381 recovery with verified starter-model download

**Version:** 1.10.337  
**Version code:** 391  
**Base:** Build381 recovery candidate PR #238, source `33230aed408427a42796a25dbb22d4704dc19b78`

## Scope

- Preserve the Build381 keyless Q&A and first-run recovery implementation.
- Port the Qwen3 0.6B INT4 optional starter-model downloader from PR #237 without importing the GUI branch's unrelated changes.
- Add explicit Download Starter action to the local-model guide alongside import-existing-model and benefits actions.
- Require explicit owner action. Wi-Fi/unmetered is default; mobile data requires a separate explicit choice.
- Pin the model at 347,251,840 bytes and SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139`.
- Check free storage, clean partial/corrupt downloads, support cancellation, serialize transfers, and install into NOUS private model storage.
- Keep the existing v3 first-run prompt key and Build381 recovery behavior; do not import PR #230 GUI changes.

## Validation status

This changelog records a candidate, not a release. Exact-head Full/Lite compilation and tests, lint, APK assembly, process-death/no-replay, docs hygiene, continuity, artifact provenance, APK metadata/signature/hash verification and owner-device acceptance are required. The candidate must demonstrate ordinary Q&A plus first-run setup, Download Starter, Import Existing Model, and metered-data consent on the owner's Samsung device before replacing Build380.

## Source provenance

- Build381 base: `33230aed408427a42796a25dbb22d4704dc19b78`
- Downloader source reference: PR #237 head `bab7a5dbf4a4142ca48c5697fc5eddb03e769025`
- Port branch: `integration/build391-starter-download-20261219`

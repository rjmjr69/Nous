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


## Download safety hardening — 2026-12-19

**Work branch:** `fix/build391-model-download-safety`  
**Base:** PR #244 source `e7ec884ca8463d950c4010b65c27d4e0ef31abdd`  
**Implementation commits:** `994ac1e050230527d1adbaf0c0a0e1d429f5ffbe`, `948b2e1a587ecaf26a327b61f96a0b02d1be0fc6`.

- Removed pre-download deletion of an existing starter model. The old file is now staged only after the replacement has passed exact-length and SHA-256 checks; failed promotion attempts restore the previous file.
- Added network identity and capability checks before transfer and again before promotion. The transfer is rejected if the active network changes, loses internet validation, or becomes metered without explicit owner consent.
- Added unconditional partial-file cleanup in the `finally` path, in addition to cancellation/error cleanup.
- **Not yet validated:** exact-head Full/Lite compile/tests, lint, process-death, docs hygiene, continuity, runtime cancellation behavior and device testing. This branch is a repair candidate, not a release.
- **Still open:** the transfer uses `HttpURLConnection` and checks network identity at promotion time; this does not bind the socket to a specific Android `Network` or prove that no brief network transition occurred and returned. Provider activation must also remain separate from download completion and require a successful runtime initialization plus owner choice. These remain review gates.

- Follow-up UI correction: a successful download no longer changes the selected provider, enables local fallback, or persists `local_device` as the provider. It refreshes the model list and asks the owner to use the existing explicit **Use** action. This prevents download completion from being mistaken for successful runtime initialization.

- Network-binding correction: the HTTP connection is now opened through the exact Android `Network` whose capabilities and metered status were approved before transfer. This prevents the default network changing underneath an unbound `URL.openConnection()` transfer. The post-transfer network checks remain as defense in depth.

- Latest validation at `fe8f8252fa44628cb4f1d22917b1100030a84897`: Full/Lite Android build, unit tests, lint, APK assembly, emulator process-death/no-replay, docs hygiene and agent continuity all passed. APK artifacts were produced. The subsequent Android Network socket-binding commit and doc updates require a fresh exact-head run before this result can be attributed to the new head.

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


## Side-by-side Build391 test installation — 2026-12-20

- Debug Full/Lite APKs now use the isolated application-ID suffix `.test` and launcher label **NOUS Test**. Expected package IDs are `com.aetherai.app.test` and `com.aetherai.app.lite.test`; the release application IDs remain `com.aetherai.app` and `com.aetherai.app.lite`.
- The package-specific OAuth callback intent filter now uses `${applicationId}`, so each variant registers its own package callback scheme. The existing `aetherai://oauth/callback` route remains unchanged for compatibility.
- Added a debug-build regression test that asserts the isolated package identity.
- Purpose: permit owner-side testing of the Build391 debug APK alongside the protected Build380 app without uninstalling, replacing, or sharing its private app data.
- These are separate app installations with separate settings, credentials and model storage. Build391 testing therefore needs its own owner-approved setup or model download; it does not inherit Build380's stored provider credentials.
- This does **not** recover the Build380 signing key, make Build391 a production update, or authorize a release. Debug APKs remain DEBUG_TEST_ONLY.


## Runtime compatibility guard — 2026-12-20

- Removed the global `maxNumTokens = 2048` override from the Full LiteRT-LM engine configuration. Each imported model now uses its own metadata/default KV-cache limit.
- This is required for the optional Qwen3 0.6B INT4 no-think starter, whose published conversion recipe sets `kv_cache_max_len=1280` (https://huggingface.co/litert-community/Qwen3-0.6B-int4). Google's LiteRT-LM Kotlin EngineConfig documents that a null `maxNumTokens` uses the model or engine default (https://github.com/google-ai-edge/LiteRT-LM/blob/main/kotlin/java/com/google/ai/edge/litertlm/Config.kt).
- Added a CI source-contract regression test to prevent reintroducing the global 2048 override.
- Runtime initialization and multi-turn inference on a physical ARM64 device remain required; this source fix does not claim handset acceptance.

## Hugging Face redirect hardening — 2026-12-20

- Replaced automatic HTTP redirects with a bounded manual loop (maximum five redirects).
- Every initial and redirected URL must use HTTPS on the default/443 port and an exact approved Hugging Face download host. User-info and URL fragments are rejected.
- Each redirect response is disconnected before the next request; the downloader continues to use the same explicitly approved Android Network for every hop.
- Preserved exact content-length/byte-count checks, pinned SHA-256, cancellation disconnect, and partial-file cleanup.
- Added unit tests for the official approved host set, case-insensitive host matching, non-HTTPS/unknown hosts, nonstandard ports, and legacy/unapproved hostnames; added a CI source-contract guard against automatic redirects.
- This is a focused stacked patch for issue #250. Full/Lite Android CI and process-death validation must run after it is ported to the Build391 PR branch.
- Extracted redirect URL resolution into `resolveStarterModelRedirect()` so relative URLs, unknown hosts, HTTP destinations, nonstandard ports, URL user-info, fragments and missing Location values can be covered by deterministic JVM unit tests.
- Added a CI source-contract assertion that the downloader routes every Location through that validator.
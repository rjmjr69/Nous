# Build387 regression forensic findings — 2026-12-18

## Scope and confidence

This note records source-level findings from the Build387 branch head `acab360876118eb29a4bbbdb335b61256cfaaa50`, the first-run repair branch PR #237 head `b8c173b4df90bc40a9e139959d1ea652df63a323`, and the current main / fallback repair branch. It distinguishes directly observed code behavior from likely device-specific consequences. It does not claim owner-device reproduction.

## Confirmed first-run setup suppression path

In Build387 `MainActivity.kt`:

- The Full first-run setup `LaunchedEffect` reads `keyless_local_setup_prompt_seen_v2`.
- The provider-failure catch path calls `KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(...)`.
- When the policy returns true, the catch path writes `keyless_local_setup_prompt_seen_v2 = true` before the owner has dismissed the prompt or selected an action.
- The first-run effect and failure recovery therefore share a preference key. A failure can mark the offer as already seen and suppress the subsequent first-run offer.

PR #237 addresses this with `FULL_SETUP_PROMPT_SEEN_KEY = keyless_local_setup_prompt_seen_v3`, and removes the premature write from the catch path. The prompt is marked seen when the owner dismisses it or chooses an action. This is a source-level correction; PR #237 still needs exact-head Android CI and owner-device confirmation.

## Confirmed routing constraints

Build387 startup selection intentionally resolves to `gemini_nano` when there is no saved provider, when a saved cloud provider lacks its own credential, or when a saved provider ID is unknown. It does not silently select a different cloud provider merely because that provider has a key.

At request time, the route builder includes the selected provider as the primary route. Other API-key providers are added only when their own credential is present; a local-device route is added only when a local model file is ready. Consequently, when Gemini Nano is unavailable and the owner has neither a configured eligible cloud provider nor a ready imported local model, there may be no alternate usable route. The request can then fail. This is consistent with the reported symptom, but the precise AICore status and owner credential state on the Samsung device have not been captured, so the device-level root cause remains unproven.

Build387 already contains `ProviderException.isAutomaticFallbackEligible`, which includes unsupported-capability failures as well as quota/availability failures, and both unary and pre-first-chunk streaming router paths use it. Therefore the missing unsupported-capability fallback predicate in current main (addressed by PR #236) is not, by itself, a complete explanation for Build387's reported failure. Fallback still requires another eligible configured route.

## PR #237 recovery scope

PR #237:

- Bumps the setup-prompt preference key to v3 so a previously stored v2 value cannot suppress the revised offer after upgrade.
- Removes the premature "seen" write on provider failure.
- Restores the verified Qwen3 0.6B INT4 starter download with exact expected size `347,251,840` bytes and pinned SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139`.
- Requires explicit owner action to download; Wi-Fi/unmetered is the default, with separate explicit consent for metered/mobile data.
- Restores vertically stacked guide actions to prevent the narrow-screen bottom-button collision.

The starter model is not automatically downloaded. After it is installed, the route builder can include the local-device provider as an alternate because a verified model file is present.

## Exact-head validation evidence

- PR #230 Build387 parent head `acab360876118eb29a4bbbdb335b61256cfaaa50`: Android CI run `50325062790` passed; process-death/no-replay run `50325062579` passed; continuity run `50325062864` passed; docs hygiene run `50325063020` passed. These runs validate that parent head, not PR #237's additional changes and not owner-device behavior.
- PR #237 head `b8c173b4df90bc40a9e139959d1ea652df63a323`: docs hygiene run `50343061626` passed. Android Full/Lite, lint, APK assembly, process-death and continuity checks have not yet run on this stacked head.
- PR #236 head `61f0d0c732449f34569201a8db21e315bdbc04bf`: Android CI run `50343376984` passed; docs hygiene run `50343376962` passed. This adds equivalent unsupported-capability fallback semantics to current main and dedicated unary/streaming tests. Its produced APKs use versionName `1.10.324`, versionCode `378`; they are not an upgrade candidate over the owner-tested Build380 (versionCode 380).
- Main remains at `40a2357c6f42c8086fbd89515502a6fa19c1250c` (versionName `1.10.324`, versionCode `378`) at the time of this note.

## Release gates

Do not promote Build387 or call PR #237 validated until:

1. PR #237 is tested against a current mainline integration containing the intended parent changes.
2. Full and Lite unit tests, Android lint, APK assembly, process-death/no-replay, docs hygiene and continuity pass on the exact resulting head.
3. The generated APK version metadata, sizes and SHA-256 hashes are verified.
4. The owner tests ordinary questions, first-run setup visibility, starter-model download/import and the repaired guide layout on the Samsung device.
5. An independent review and the repository's required merge gates are satisfied.

No claim of a successful owner-device retest is made in this note.

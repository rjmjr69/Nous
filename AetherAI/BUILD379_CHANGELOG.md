# Build379 candidate changelog

**Version:** 1.10.325  
**Version code:** 379  
**Status:** candidate; not yet merged or owner-device accepted.

## User-visible changes

- Ordinary questions recover to the configured eligible provider after stale or interrupted tool-protocol markers from earlier turns; old tool calls are not replayed.
- Assistant messages retain concise route/provider/model provenance, fallback status/reason, and reported token/cost information.
- Verbose route order and per-attempt diagnostics are collapsed by default and expand with a short, accessible transition; state is saved per message.
- Actual upstream serving-provider attribution is never inferred from the responding provider. Missing upstream metadata is explicitly shown as not reported.

## Reliability and validation changes

- Regression tests cover stale marker-only assistant messages, orphaned prior tool transcripts, orphaned tool-call IDs, and ordinary Gemini route recovery when no OpenRouter tool route is eligible.
- Provider-attribution tests cover missing values, whitespace, control/bidirectional characters, and bounded labels.
- Process-death CI uses an API 30 AOSP ATD x86_64 test image for the Linux runner with animations disabled, a bounded result-file read, and an exported ADB timeout wrapper in the child probe shell.
- Existing lifecycle race coverage already includes the startup-snapshot fix; it is preserved rather than recreated.

## Security and compatibility

- No new permissions, provider endpoints, credentials, data migrations, or stored chat schema changes.
- Free Only remains fail-closed; no paid-route eligibility is added.
- The process-death emulator profile is a CI reliability profile, not an OS support matrix. Physical ARM64 owner acceptance remains required.

## Required release evidence

- [ ] Exact-head Full/Lite tests, lint, R8, APK size budgets, SBOM and OSV.
- [ ] Exact-head docs hygiene and continuity.
- [ ] Exact-head process-death/no-replay.
- [ ] Independent review/approval.
- [ ] Full/Lite APK metadata, SHA-256 and provenance.
- [ ] Physical ARM64 installation and owner acceptance.


## First validation repair

The initial combined candidate failed Kotlin compilation due to a duplicated provider badge and an extra closing brace in `MainActivity.kt`; both are corrected. Provider metadata is labelled as the responding adapter, not as the configured primary provider. The first process-death emulator never booted because its ARM64 system image was incompatible with the x86_64 hosted runner; the CI image is corrected to x86_64 AOSP ATD. Fresh exact-head validation is required.


## Keyless Android AI integration (in progress)

- Added an Android AICore-backed Gemini Nano provider using ML Kit GenAI Prompt API 1.0.0.
- The provider does not require an API key or bundle model weights; it checks system runtime availability and streams responses through the existing provider contract.
- Added Free Only/local-only classification and unified capability metadata.
- Device support remains runtime-dependent. Galaxy S23 Ultra is not on the current official published Gemini Nano direct-model-access list.
- This is a candidate integration, not a release claim. Exact-head Full/Lite validation and physical device acceptance are pending.


## Exact-head CI failure and repair — 2026-12-17

Exact-head validation for SHA 8faa32372ed41ee762785c6e92ff86d9e71e65b9 exposed a compile defect in GeminiNanoProvider.kt:
- FeatureStatus belongs to com.google.mlkit.genai.common, not com.google.mlkit.genai.prompt.
- Kotlin Sequence does not provide the List takeLast() operation; materialize the filtered history before bounding it.
- The subsequent unresolved ChatMessage lambda members were cascading inference failures from the sequence operation.

Corrected in commit 4c2c8df6cd4189411fd87da479cc9b1ff98c6b18: import the documented common-package annotation/constants and call toList() before takeLast(). Both Full and Lite compilation failed on the previous head; process-death CI also failed while compiling the same source. The process-death failure is therefore not evidence of a newly discovered lifecycle/replay defect. Fresh exact-head validation is mandatory.

Official API confirmation: https://developers.google.com/android/reference/com/google/mlkit/genai/common/FeatureStatus and https://developers.google.com/ml-kit/genai/prompt/android/get-started.


## AICore resource lifecycle hardening — 2026-12-17

The Gemini Nano provider now closes the ML Kit GenerativeModel client in a finally block after status checks/inference, including unavailable/downloadable/error paths, and fails closed on unknown future FeatureStatus values. This follows the official API lifecycle contract and avoids retaining inference resources between requests. See https://developers.google.com/android/reference/kotlin/com/google/mlkit/genai/prompt/GenerativeModel.


## Keyless local-model distribution research — 2026-12-17

Reviewed Google Play for On-device AI AI packs and current LiteRT-LM Android model delivery guidance. Recommended future Play release: on-demand model pack delivery with device/RAM targeting, model size and storage preflight, explicit Wi-Fi/cellular consent, and no model weights in the base APK. This is not available to GitHub/sideloaded APKs; the immediate test build must retain manual import until a verified model download route exists. Research and constraints are documented in docs/KEYLESS_AI_AND_KOTLIN_MODERNIZATION.md and docs/ROADMAP.md.

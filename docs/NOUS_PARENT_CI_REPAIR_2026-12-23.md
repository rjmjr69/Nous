# PR #210 Android CI repair — 2026-12-23

## Evidence

Exact parent head `85417f0df93fc6988c9c8392bc7f5205c3eccd35` failed Full unit tests in run `51444778867` / job `158971037015`: 1,152 tests executed, 9 failed. Android compilation was not the reported failure; Gradle failed at `:app:testFullDebugUnitTest`. Diagnostics artifact `17710855722` was downloaded and its JUnit XML inspected.

## Repairs and corrected contracts

1. **Local prompt privacy and bounds:** `LocalDeviceProvider.buildConversationPrompt` now excludes protocol/tool rows, preserves the newest user question, limits retained history, and reserves the separate system-prompt budget within an 8,000-character combined cap.
2. **Gemini Nano setup state:** AICore `DOWNLOADABLE` / `DOWNLOADING` now reports a distinct `ON_DEVICE_MODEL_SETUP_REQUIRED` failure. This guides the owner to finish Android's system-managed model setup instead of incorrectly offering the separate Qwen/LiteRT model setup prompt.
3. **Cloud egress safety:** `UNSUPPORTED_CAPABILITY` remains non-fallback-eligible. Tests now assert that an unsupported on-device model does not silently send the prompt to Pollinations; transient `MODEL_OR_SERVICE_UNAVAILABLE` remains eligible for the explicitly enabled automatic fallback path.
4. **Backup restore fixture:** The duplicate conversation fixture now allocates its UUID with `ConversationStore.newId` before saving. The store intentionally rejects unallocated IDs, so the old test never created the duplicate it claimed to create.
5. **Update preview isolation:** The production updater safely returns a non-installable preview/test release result for a production package; it does not throw. The test now asserts the actual safe contract.
6. **Provider auth metadata:** FreeAI uses device authorization, not web SSO. The catalog test now checks its documented device-code flow.
7. **Local capability catalog:** The test no longer assumes retired speculative Gemma/Qwen presets. It verifies only the current `auto-local` preset and exact configured local model IDs.
8. **Tool-route diagnostics:** The no-provider-route result now uses the explicit phrase asserted by the test and communicates provider eligibility rather than implying a broken tool transcript.

## Validation

These changes are a source/test repair candidate only. They require a fresh exact-head Full/Lite test, lint, R8, APK assembly, size, SBOM/OSV and relevant process-death validation. No merge, release, owner-signed APK, or physical-device acceptance is claimed.

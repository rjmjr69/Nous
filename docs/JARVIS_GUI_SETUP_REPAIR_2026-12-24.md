# Jarvis GUI first-run setup & Full CI repair — 2026-12-24

## Scope and authority

- Dedicated repair branch: `agent/jarvis-gui-setup-repair-20261224`
- Starting GUI exact head: `72ab7567284d49b92abeca9f4668f6ac689d54dc` (PR #283 exact head)
- Parent PR #210 head: `21bc8767218881974f54a7e0cded1f83f88cdfd3`; live `main`: `8e5f8c990de392563c1bb99f6de516f4b7915c40`
- No merge, no PR creation, no main change, no repository setting change, no Build380 replacement, no device acceptance claim.

## Diagnosed Full/Lite Android CI failure

Exact-head Android Full/Lite run `51449924217` (job `158988566849`, run #5355 from validation mirror `validation/jarvis-busy-mark-response-scale-20261223`, PR #307 now CLOSED) failed at `:app:testFullDebugUnitTest`: **1210 tests completed, 9 failed**. Process-death `51449924222`, Docs `51449924196`, Continuity `51449924228` and release validation `51449924256` succeeded on the same head.

The nine failing tests:

1. `AppUpdateManagerTest.productionPackageCannotSelectSideBySideTestPreviewAsset`
2. `BackupRestoreReportTest.restoreOperationReportsImportsDuplicatesMalformedAndFailedSaves`
3. `LocalDeviceProviderTest.localPromptExcludesToolProtocolAndBoundsHistory`
4. `ProviderAccountLinkerTest.allBuiltInProvidersHaveAuthMetadata`
5. `UnifiedCapabilityCatalogTest.providerCatalogReadiesOnlyConfiguredLocalModelIds`
6. `KeylessSetupPromptPolicyTest.downloadableGeminiNanoDoesNotOfferQwenSetup`
7. `OpenRouterAccountQuotaFallbackTest.streamingUnsupportedOnDeviceModelFallsBackBeforeFirstChunk`
8. `OpenRouterAccountQuotaFallbackTest.unsupportedOnDeviceModelFallsBackToFreeCloudProvider`
9. `OpenRouterChatToolLoopCoordinatorTest.emptyOrdinaryRouteListReportsProviderEligibilityNotToolTranscriptFailure`

**Root cause (verified by git graph):** PR #283 branched at merge-base `85417f0df93fc6988c9c8392bc7f5205c3eccd35`, immediately before parent PR #210's accepted Full test-contract/security repair `d09f446104c3e653dafdc47b5e2ad158a8ba8477`. The nine failures are precisely the nine contracts repaired there; #283's GUI/A2A commits did not carry that parent repair. The diagnostic artifact `17712217270` contained `source-verification.txt` and Gradle logs but no raw JUnit XML; the failing test names and line numbers were read from the CI job log.

## First-launch Full/Lite model download & setup audit

Code-verified behavior on GUI head `72ab756` (not inferred from PR prose):

- **Full first-run prompt is proactive, not Import/Continue-only.** `MainActivity.kt:3859-3870` calls `KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(localRuntimeAvailable = LocalEngineHolder.isAvailable, localModelAvailable = importedLocalModels.isNotEmpty(), alreadyPrompted = ...)` and shows `showLocalAiSetupPromptDialog` on first Full launch when no model is installed. `MainActivity.kt:4351-4364` additionally checks `GeminiNanoProvider().checkAvailability()` and opens the same dialog on `FeatureStatus.UNAVAILABLE`.
- **Full setup dialog offers direct verified download.** `MainActivity.kt:10871-10898` shows `Download Starter Model · 347 MB` and `Import an Existing .litertlm Model` when `LocalEngineHolder.isAvailable`. The starter is Qwen3 0.6B INT4 (NO-THINK), 347,251,840 bytes, pinned SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139` (`LocalDeviceProvider.kt:400-403`).
- **Explicit owner consent and verification gates.** `MainActivity.kt:10614-10789` requires owner-unlocked session, explicit Wi-Fi/unmetered or separate "Use mobile data · 347 MB" choice, storage headroom, redirect-host restriction, exact size + SHA-256 verification (`LocalDeviceProvider.downloadVerifiedStarterModel`), then Full LiteRT-LM initialization and a local-only smoke prompt before enabling the model as a route (`MainActivity.kt:10658-10712`). Cancel/failure paths unload and reject unactivated candidates.
- **Model guide also lists external catalog downloads plus import** (`MainActivity.kt:10425-10613`), and settings expose `Import .litertlm Model` (`MainActivity.kt:1452-1457`).
- **Lite intentionally has no local model installer.** `MainActivity.kt:10899-10926` explains that model installation requires NOUS Full and offers a link to Full APK builds; online providers continue to work. The guide's starter-download button is disabled when `!LocalEngineHolder.isAvailable` (`MainActivity.kt:10581`).
- **No agent-file downloader was found.** The first-run/import/download UI covers `.litertlm` model weights only; there is no in-app downloader for separate A2A/MCP agent files. Claims of agent-file downloads would be unverified.

## Narrow repair

Cherry-picked parent repair `d09f446104c3e653dafdc47b5e2ad158a8ba8477` onto `72ab756` with zero conflicts, preserving all #283 GUI/A2A code and the new `GeminiNanoProvider.checkAvailability()` readiness helper:

- `AiProvider.kt`: added `ON_DEVICE_MODEL_SETUP_REQUIRED`.
- `GeminiNanoProvider.kt`: AICore `DOWNLOADABLE` / `DOWNLOADING` now emit `ON_DEVICE_MODEL_SETUP_REQUIRED`, so system-managed Nano setup does not offer a separate Qwen setup or silently fall back to cloud.
- `LocalDeviceProvider.kt`: `buildConversationPrompt` filters tool/protocol rows and enforces a bounded 8,000-character combined prompt + system budget while retaining the newest user question.
- `OpenRouterChatToolLoopCoordinator.kt`: explicit "No provider route is eligible:" diagnostic wording.
- Five stale test files updated to the parent's existing production contracts (`AppUpdateManagerTest`, `BackupRestoreReportTest`, `ProviderAccountLinkerTest`, `UnifiedCapabilityCatalogTest`, `KeylessSetupPromptPolicyTest`, `OpenRouterAccountQuotaFallbackTest`).

Resulting repair commit: `25898573e375b89d46c7b994feac9fc8e3e27914`.

## Validation

- Local host checks: `python3 ci/check_agent_state.py`, `python3 ci/test_check_agent_state.py`, `python3 ci/check_docs_hygiene.py docs`, `python3 ci/test_check_docs_hygiene.py` all passed. Android Gradle could not run locally (no Android SDK / Gradle dependency cache in this environment).
- CI dispatch `51629762330` (workflow 431247788, job `159585914324`) on exact repair head `25898573e375b89d46c7b994feac9fc8e3e27914`: **SUCCESS**. Full/Lite unit tests, Android Lint, debug/release R8 APK assembly, APK size budgets, CycloneDX SBOM and OSV scan (0 findings) passed. Diagnostics artifact `17785913675` JUnit XML confirms `testFullDebugUnitTest` 1211 tests / 0 failures / 0 errors and `testLiteDebugUnitTest` 1202 tests / 0 failures / 0 errors. Artifacts: source archive `17786562436`, diagnostics `17785913675`, debug APKs `17785928685`, supply-chain evidence `17786647440`, ephemeral-signed release APKs `17786647460`.
- These CI artifacts are ephemeral-signed validation outputs, not owner-signed release APKs; no device acceptance is claimed.
- `REPORT.md` is the agent deliverable with final evidence and remaining risks.

## Follow-up hardening — FileProvider camera output (2026-12-24)

- Camera captures are now created under `cacheDir/camera/`, not directly under the cache root.
- `file_paths.xml` declares the matching `camera/` cache path.
- The launcher still uses the existing FileProvider authority and grants; only the output directory is narrowed to an explicitly configured provider path.
- Exact-head Android Full/Lite, process-death/no-replay, Docs Hygiene and Agent Continuity validation must be rerun after this follow-up. This is not device acceptance.

## Follow-up hardening — prompt dismissal and chat interruption (2026-12-24)

- The proactive Gemini Nano first-run setup prompt now checks and writes the versioned `KeylessSetupPromptPolicy.FULL_SETUP_PROMPT_SEEN_KEY`, while also honoring the legacy dismissal key so existing owners are not prompted again after upgrade.
- New Chat now calls `openChat(null)` directly. That path already serializes the switch, cancels and joins the active reply, saves the transcript, and then opens the new conversation. The previous callback called `interruptThinking()` first, which set the switching guard and caused the immediate `openChat(null)` call to return.
- Exact-head Full/Lite, process-death/no-replay, Docs Hygiene and Agent Continuity must be rerun after these changes. No device acceptance is claimed.

## Legacy setup dismissal compatibility — 2026-12-24

The Full first-run setup prompt now honors both the current versioned `FULL_SETUP_PROMPT_SEEN_KEY` and the legacy `keyless_local_setup_prompt_seen` preference. This prevents an owner who dismissed the older prompt from seeing it again solely because the v3 key is absent. Exact-head Android CI is required before this compatibility repair is treated as validated.
- The proactive AICore-unavailable preflight no longer writes either seen flag when it merely opens the setup dialog. The versioned dismissal flag is persisted only after an explicit owner dismissal/choice or successful model download. `REPORT.md` now records the legacy and versioned key behavior accurately.

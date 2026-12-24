# Jarvis GUI first-run setup and Full CI repair report — 2026-12-24

## Starting state

- Worktree / dedicated branch: `agent/jarvis-gui-setup-repair-20261224`
- Starting exact head: `72ab7567284d49b92abeca9f4668f6ac689d54dc` (PR #283 exact head)
- PR #283 base: `85417f0df93fc6988c9c8392bc7f5205c3eccd35`; live `main`: `8e5f8c990de392563c1bb99f6de516f4b7915c40`; parent PR #210 head: `21bc8767218881974f54a7e0cded1f83f88cdfd3`
- Starting working tree was clean (only untracked `opencode.log`), no prior commits by this agent.

## Exact-head CI evidence (before repair)

Android Full/Lite run `51449924217` / job `158988566849` (triggered by validation mirror branch `validation/jarvis-busy-mark-response-scale-20261223`, PR #307 now CLOSED, exact head identical to PR #283) **FAILED** at `:app:testFullDebugUnitTest` with 1210 tests completed, 9 failed. Process-death `51449924222`, Docs `51449924196`, Continuity `51449924228`, release validation `51449924256` succeeded. Diagnostic artifact `17712217270` included `source-verification.txt`, Gradle build log, build result and asset optimization JSON, but no raw JUnit XML; test failures were read from the job log (`/tmp/opencode/ci283/job.log`).

Failing tests:
- `AppUpdateManagerTest.productionPackageCannotSelectSideBySideTestPreviewAsset` (line 324)
- `BackupRestoreReportTest.restoreOperationReportsImportsDuplicatesMalformedAndFailedSaves` (line 45)
- `LocalDeviceProviderTest.localPromptExcludesToolProtocolAndBoundsHistory` (line 834)
- `ProviderAccountLinkerTest.allBuiltInProvidersHaveAuthMetadata` (line 50)
- `UnifiedCapabilityCatalogTest.providerCatalogReadiesOnlyConfiguredLocalModelIds` (line 749)
- `KeylessSetupPromptPolicyTest.downloadableGeminiNanoDoesNotOfferQwenSetup` (line 113)
- `OpenRouterAccountQuotaFallbackTest.streamingUnsupportedOnDeviceModelFallsBackBeforeFirstChunk` (line 135)
- `OpenRouterAccountQuotaFallbackTest.unsupportedOnDeviceModelFallsBackToFreeCloudProvider` (line 109)
- `OpenRouterChatToolLoopCoordinatorTest.emptyOrdinaryRouteListReportsProviderEligibilityNotToolTranscriptFailure` (line 630)

**Root cause:** `git merge-base 72ab756 21bc876 = 85417f0df`, which is the exact parent of parent PR #210's repair commit `d09f446104c3e653dafdc47b5e2ad158a8ba8477`. That single commit fixed these exact nine contracts; PR #283 did not contain it. Therefore the failure was stale parent-contract integration, not a GUI/A2A compile defect or a new setup feature defect.

## First-launch Full/Lite model download/setup audit (code verified)

- **Full offers direct verified download on first launch**, not only Import/Continue: `MainActivity.kt:3859-3870` (`shouldOfferFirstRunLocalModelSetup`), `MainActivity.kt:4351-4364` (proactive AICore `UNAVAILABLE` check via `GeminiNanoProvider.checkAvailability()`), and `MainActivity.kt:10871-10898` (`Download Starter Model · 347 MB` + `Import an Existing .litertlm Model`).
- Starter artifact: Qwen3 0.6B INT4 (NO-THINK), 347,251,840 bytes, pinned SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139` (`LocalDeviceProvider.kt:400-403`).
- Consent and verification: owner-unlocked gate, explicit Wi-Fi vs mobile-data choice (`MainActivity.kt:10614-10789`), unmetered/network capability check, storage headroom, pinned redirect hosts, exact size and SHA-256 verification, Full-only LiteRT-LM initialization and local-only smoke inference before enabling as a route (`MainActivity.kt:10658-10712`). Failures/cancellations reject unactivated candidates.
- **Lite intentionally has no local installer**: `MainActivity.kt:10899-10926` explains Full is required and links to Full APK builds; online providers continue working. Guide's starter button is disabled without Full runtime (`MainActivity.kt:10581`).
- **No in-app agent-file downloader exists**; the first-run/import/download surfaces cover `.litertlm` model weights only. Any claim of downloading separate agent files is UNVERIFIED / not implemented.
- Setup prompt dismissal: Full first-run and AICore preflight checks honor both the versioned `keyless_local_setup_prompt_seen_v3` preference and the legacy `keyless_local_setup_prompt_seen` preference. The AICore preflight does not persist either flag when it merely opens the dialog; the versioned flag is written only when the owner explicitly dismisses or chooses an action (or after a successful model download). The preflight does not treat an unavailable Nano runtime as a completed dismissal.

## Repair applied (narrow, evidenced)

Cherry-picked `d09f446104c3e653dafdc47b5e2ad158a8ba8477` onto `72ab756` cleanly (zero conflicts), preserving all #283 GUI/A2A changes and `GeminiNanoProvider.checkAvailability()`.

Changed files:
- `AetherAI/app/src/main/java/com/aetherai/app/data/AiProvider.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/data/GeminiNanoProvider.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/data/LocalDeviceProvider.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinator.kt`
- `AetherAI/app/src/test/java/com/aetherai/app/AppUpdateManagerTest.kt`
- `AetherAI/app/src/test/java/com/aetherai/app/BackupRestoreReportTest.kt`
- `AetherAI/app/src/test/java/com/aetherai/app/ProviderAccountLinkerTest.kt`
- `AetherAI/app/src/test/java/com/aetherai/app/agent/UnifiedCapabilityCatalogTest.kt`
- `AetherAI/app/src/test/java/com/aetherai/app/data/KeylessSetupPromptPolicyTest.kt`
- `AetherAI/app/src/test/java/com/aetherai/app/data/OpenRouterAccountQuotaFallbackTest.kt`
- `docs/NOUS_PARENT_CI_REPAIR_2026-12-23.md`

Resulting commit: `25898573e375b89d46c7b994feac9fc8e3e27914`, pushed only to `agent/jarvis-gui-setup-repair-20261224`.

## Tests / outcomes

- Local: `python3 ci/check_agent_state.py` PASS, `python3 ci/test_check_agent_state.py` PASS (18 tests), `python3 ci/check_docs_hygiene.py docs` PASS, `python3 ci/test_check_docs_hygiene.py` PASS (26 tests). Local Android Gradle execution not possible (no Android SDK or Gradle dependency cache on host).
- CI: workflow `NOUS Android CI — committed source` (`431247788`) dispatched on exact repair head `25898573e375b89d46c7b994feac9fc8e3e27914`, run `51629762330` / job `159585914324` — **SUCCESS** (16m52s Gradle, 17m26s job). Full/Lite unit tests, Android Lint, debug/release R8 APK assembly, APK size budgets, CycloneDX SBOM and OSV scan (0 findings) passed.
  - Diagnostics artifact `17785913675` JUnit XML: `testFullDebugUnitTest` 1211 tests / 0 failures / 0 errors / 0 skipped; `testLiteDebugUnitTest` 1202 tests / 0 failures / 0 errors / 0 skipped.
  - Other exact-head artifacts: source archive `17786562436`, debug APKs `17785928685`, supply-chain evidence `17786647440`, ephemeral-signed release APKs `17786647460`; `diagnostics/build-result.txt` states "Full/Lite tests, debug and ephemeral-signed release assembly, release R8, debug/release APK size budgets and CycloneDX SBOM generation passed."
  - APK metadata (`diagnostics/apk-metadata.txt`): `NOUS-v1.10.341-full-release.apk` SHA-256 `d2df5885e84bff0fbb8861c81ae949a02e6fb6de3890151a4002d0efc7a218af`, `NOUS-v1.10.341-lite-release.apk` SHA-256 `ff6ff08ecba97a4269f808a22f4adb96caade16566f3a5798615fc12224ec173` (ephemeral CI-only signing; not owner-signed or device accepted).

## Remaining risks and boundaries

- This branch is a narrow integration repair, not a merge of #283 into #210 or main. PR #283 remains `CONFLICTING` against its base and needs reconciliation plus fresh exact-head validation on the reconciled head, independent review, and owner approval before any integration.
- Device acceptance (Galaxy S23 Full/Lite first-run download/import, owner/guest A2A) remains UNVERIFIED; no physical device or Build380 replacement was used.
- CI debug APKs are not owner-signed release artifacts; no APK provenance or SHA-256 claim is made for this repair branch beyond the exact-head CI run result.
- No paid services, no credentials, no Dropbox changes.


## Live PR #331 validation checkpoint — 2026-12-24

- This repair branch is now published as draft PR [#331](https://github.com/rjmjr69/Nous/pull/331), targeting PR #283 branch `feature/jarvis-connected-agent-ui-20261221` at base SHA `72ab7567284d49b92abeca9f4668f6ac689d54dc`. Current PR head at this checkpoint: `b4d10779a8c3f56e2cdda832678c884e7e0378ec` (two commits; no merge).
- Fresh exact-head PR validation on `b4d10779...`: Android Full/Lite run `51636154335` is **IN PROGRESS**; Docs Hygiene `51636153377` is **SUCCESS** (job `159607234618`); Agent Continuity `51636153374` is **SUCCESS** (job `159607234660`). The earlier Android success `51629762330` applies only to repair commit `25898573...`, not this current PR head.
- Review status: draft, no independent review recorded yet. Keep unmerged. PR #283 remains open and GitHub currently reports its mergeable state as false; no integration is authorized.
- Scope limitation remains: Full's verified first-run download is a 347 MB Qwen3 0.6B INT4 `.litertlm` model, plus Import. Lite intentionally has no local model installer. A separate in-app downloadable agent-file flow is **not implemented** and must not be represented as complete.
- Next: finish exact-head Android CI; inspect failures/logs/artifacts if any; obtain independent review; reconcile PR #283 with its parent before any integration. Preserve Build380 and do not change main or merge.

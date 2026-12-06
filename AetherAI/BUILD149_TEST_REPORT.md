# NOUS v1.10.103 — Build 149 Test & Verification Report

## 1. Build Metadata & Environment
- **Application Name:** NOUS
- **Package / Application ID:** `com.aetherai.app`
- **Version Name:** `1.10.103` (upgraded from `1.10.102`)
- **Version Code:** `149` (upgraded from `148`)
- **Compile SDK / Target SDK / Min SDK:** `35` / `35` / `26` (`arm64-v8a`)
- **Test Execution Environment:** Containerized Linux sandbox (`java`, `javac`, `gradle`, and `ANDROID_HOME` SDK are not installed in this container; full APK compilation and JUnit execution run via `.github/workflows/build.yml` or Android Studio with JDK 17 + Android SDK 35).

## 2. Verification & Check Results

| Check / Area | Status | Notes & Evidence |
| --- | --- | --- |
| **Application ID & Version Consistency** | **PASSED** | `AetherAI/app/build.gradle.kts` verified with `applicationId = "com.aetherai.app"`, `versionCode = 149`, `versionName = "1.10.103"`. |
| **Camera URI Persistence & Cache Cleanup** | **PASSED** | Verified `nous_camera_state` (`pending_camera_uri`) persistence across camera activity return and `nous_capture_*` / `aether_capture_*` cache cleanup in `MainActivity.kt`. |
| **Conversation History Search & Ellipsis** | **PASSED** | Added search clear button, match counter (`Showing X of Y conversations`), and `TextOverflow.Ellipsis` on titles in `HistoryScreen`. |
| **Build 143–148 Fixes & Dependencies Preserved** | **PASSED** | `TextOverflow` import, Settings About diagnostics/copy, Upgrade URL clear button, Settings tabs, On-Device Local AI layout, edge-to-edge bars, keyboard dismissal, and Build 145 dependencies verified intact. |
| **XML & Kotlin Source Integrity** | **PASSED** | Parsed all `19` XML files (`0` errors) and audited all `44` Kotlin files (`0` brace mismatches). |
| **Unit Test Suite Audit** | **VERIFIED (STATIC)** | Audited `12` JUnit test suites containing `43` `@Test` methods; not executed in container due to missing JDK/Gradle toolchain. |
| **Gradle Build / JVM Test Execution** | **NOT EXECUTED IN CONTAINER** | Run `./gradlew testDebugUnitTest assembleDebug` or `.github/workflows/build.yml` in an environment with JDK 17 + Android SDK 35. |

## 3. Discovered Unit Tests (43 methods across 12 files)
- `AetherAI/app/src/test/java/com/aetherai/app/AppUpdateManagerTest.kt` (2): `generatesAndParsesSignedUpdateManifestCorrectly`, `reportsNoUpgradeWhenVersionCodeMatchesInstalledBuild`
- `AetherAI/app/src/test/java/com/aetherai/app/ConversationStoreTest.kt` (2): `saveSearchRenameDelete`, `emptyChatIsNotSaved`
- `AetherAI/app/src/test/java/com/aetherai/app/DeviceCapabilitiesTest.kt` (7): `detectsClockAndLocationPrompts`, `extractsDialNumberFromCallPrompt`, `formatsDeviceClock`, `extractsFlashlightCommands`, `detectsSystemStatusPrompts`, `parsesVoiceCommandsAcrossPhoneFeatures`, `parsesContactNameInVoiceCallAndTextCommands`
- `AetherAI/app/src/test/java/com/aetherai/app/GitHubAppBuilderTest.kt` (2): `parsesStructuredAppBundleAndSanitizesSlug`, `returnsNullForNormalChatMessages`
- `AetherAI/app/src/test/java/com/aetherai/app/LocalDeviceProviderTest.kt` (6): `catalogContainsLocalDeviceProviderWithoutApiKeyRequirement`, `backendCandidateChainFollowsRequestedAcceleratorPriority`, `formatsMultiTurnPromptCleanlyForLocalEngine`, `recognizesSupportedModelExtensionsAndSkipsQnnNpuOnNonQualcommSocs`, `matchesCatalogTiersAndRecommendsAppropriateSizeForDeviceRam`, `returnsNullForMissingModelPathDuringIntrospection`
- `AetherAI/app/src/test/java/com/aetherai/app/NousSkillPackEngineTest.kt` (5): `slashCommandMatchesPackAndStripsPrefix`, `inactivePacksDoNotInjectWhenNoSlashCommandUsed`, `enabledPackAppliesAutomatically`, `contextTruncationEnforcesBudgetCap`, `serializationRoundTripsPacksConnectorsAndPlaybooks`
- `AetherAI/app/src/test/java/com/aetherai/app/ProviderAccountLinkerTest.kt` (4): `allBuiltInProvidersHaveAuthMetadata`, `pkceChallengeIsDeterministicBase64UrlSha256`, `linkedAccountsSerializeAndDeserializeRoundTrip`, `oauthStateValidationRejectsMismatchAndMissingState`
- `AetherAI/app/src/test/java/com/aetherai/app/QuantumCircuitSimulatorTest.kt` (3): `bellCircuitProducesEqualZeroZeroAndOneOneProbabilities`, `ghzThreeQubitCircuitProducesEqualAllZeroAndAllOneStates`, `xGateFlipsZeroToOneWithCertainty`
- `AetherAI/app/src/test/java/com/aetherai/app/QuantumRouteOptimizerTest.kt` (2): `keepsPrimaryRouteFirstAndRanksFreeLinkedHealthyFallbackAheadOfUnkeyedPaid`, `penalizesNonVisionFallbackWhenImagePromptIsRequired`
- `AetherAI/app/src/test/java/com/aetherai/app/RouterAndExportTest.kt` (6): `fallsBackToNextFreeProviderOnQuotaErrorAndReportsMetadata`, `streamsTokensLiveAndFailsOverBeforeFirstChunk`, `failsOverImagePromptsToVisionCapableOpenAiCompatibleProvider`, `skipsPaidRoutesWhenFreeOnlyModeIsEnabled`, `exportsConversationInMarkdownAndJson`, `catalogIncludesBuiltInProvidersAndModelPresets`
- `AetherAI/app/src/test/java/com/aetherai/app/SocialHubHelperTest.kt` (2): `parsesSocialPostCommandsAndPlatforms`, `buildsComposeUrlsForSupportedPlatforms`
- `AetherAI/app/src/test/java/com/aetherai/app/WebSearchHelperTest.kt` (2): `parsesWeatherQueryAndOpenMeteoJson`, `extractsUrlsAndNormalizesSocialUrls`

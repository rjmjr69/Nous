# NOUS v1.10.105 — Build 151 Test & Verification Report

## 1. Build Metadata & Environment
- **Application Name:** NOUS
- **Package / Application ID:** `com.aetherai.app`
- **Version Name:** `1.10.105` (upgraded from `1.10.104`)
- **Version Code:** `151` (upgraded from `150`)
- **Compile SDK / Target SDK / Min SDK:** `35` / `35` / `26` (`arm64-v8a`)
- **Test Execution Environment:** Containerized Linux sandbox (`java`, `javac`, `gradle`, and `ANDROID_HOME` SDK are not installed in this container; full APK compilation and JUnit execution run via `.github/workflows/build.yml` or Android Studio with JDK 17 + Android SDK 35).

## 2. Verification & Check Results

| Check / Area | Status | Notes & Evidence |
| --- | --- | --- |
| **Application ID & Version Consistency** | **PASSED** | `AetherAI/app/build.gradle.kts` verified with `applicationId = "com.aetherai.app"`, `versionCode = 151`, `versionName = "1.10.105"`. |
| **Connector `POST` Schemas & Exact Argument Preview** | **PASSED** | Added `postSchema` (`JSON_ACTION`, `WEBHOOK_TEXT`, `SLACK_DISCORD_TEXT`), `buildApprovedPostPayload`, `buildApprovedConnectorPreview`, and exact payload preview in the Chat approval banner (`NousSkillPackEngine.kt`, `MainActivity.kt`). |
| **Centralized Phone-Control Authorization & Audit** | **PASSED** | Routed `PhoneCommandExecutor.execute` through `NousDeepControlGuard.authorizeAndRecord` across all phone, SMS, media, location, settings, and UI automation commands. |
| **Build 143–150 Fixes & Dependencies Preserved** | **PASSED** | Relocated Behavior/Visuals settings, 2×2 Personality Preset chips, camera URI persistence, History search clear & counters, `TextOverflow` import, Settings About diagnostics, and Build 145 dependencies verified intact. |
| **XML & Kotlin Source Integrity** | **PASSED** | Parsed all `19` XML files (`0` errors) and audited all `44` Kotlin files (`0` brace mismatches). |
| **Unit Test Suite Audit** | **VERIFIED (STATIC)** | Audited `12` JUnit test suites containing `44` `@Test` methods (including new `postSchemaBuildsValidatedServicePayloadsAndPreview`); not executed in container due to missing JDK/Gradle toolchain. |
| **Gradle Build / JVM Test Execution** | **NOT EXECUTED IN CONTAINER** | Run `./gradlew testDebugUnitTest assembleDebug` or `.github/workflows/build.yml` in an environment with JDK 17 + Android SDK 35. |

## 3. Discovered Unit Tests (44 methods across 12 files)
- `AetherAI/app/src/test/java/com/aetherai/app/AppUpdateManagerTest.kt` (2): `generatesAndParsesSignedUpdateManifestCorrectly`, `reportsNoUpgradeWhenVersionCodeMatchesInstalledBuild`
- `AetherAI/app/src/test/java/com/aetherai/app/ConversationStoreTest.kt` (2): `saveSearchRenameDelete`, `emptyChatIsNotSaved`
- `AetherAI/app/src/test/java/com/aetherai/app/DeviceCapabilitiesTest.kt` (7): `detectsClockAndLocationPrompts`, `extractsDialNumberFromCallPrompt`, `formatsDeviceClock`, `extractsFlashlightCommands`, `detectsSystemStatusPrompts`, `parsesVoiceCommandsAcrossPhoneFeatures`, `parsesContactNameInVoiceCallAndTextCommands`
- `AetherAI/app/src/test/java/com/aetherai/app/GitHubAppBuilderTest.kt` (2): `parsesStructuredAppBundleAndSanitizesSlug`, `returnsNullForNormalChatMessages`
- `AetherAI/app/src/test/java/com/aetherai/app/LocalDeviceProviderTest.kt` (6): `catalogContainsLocalDeviceProviderWithoutApiKeyRequirement`, `backendCandidateChainFollowsRequestedAcceleratorPriority`, `formatsMultiTurnPromptCleanlyForLocalEngine`, `recognizesSupportedModelExtensionsAndSkipsQnnNpuOnNonQualcommSocs`, `matchesCatalogTiersAndRecommendsAppropriateSizeForDeviceRam`, `returnsNullForMissingModelPathDuringIntrospection`
- `AetherAI/app/src/test/java/com/aetherai/app/NousSkillPackEngineTest.kt` (6): `slashCommandMatchesPackAndStripsPrefix`, `inactivePacksDoNotInjectWhenNoSlashCommandUsed`, `enabledPackAppliesAutomatically`, `contextTruncationEnforcesBudgetCap`, `serializationRoundTripsPacksConnectorsAndPlaybooks`, `postSchemaBuildsValidatedServicePayloadsAndPreview`
- `AetherAI/app/src/test/java/com/aetherai/app/ProviderAccountLinkerTest.kt` (4): `allBuiltInProvidersHaveAuthMetadata`, `pkceChallengeIsDeterministicBase64UrlSha256`, `linkedAccountsSerializeAndDeserializeRoundTrip`, `oauthStateValidationRejectsMismatchAndMissingState`
- `AetherAI/app/src/test/java/com/aetherai/app/QuantumCircuitSimulatorTest.kt` (3): `bellCircuitProducesEqualZeroZeroAndOneOneProbabilities`, `ghzThreeQubitCircuitProducesEqualAllZeroAndAllOneStates`, `xGateFlipsZeroToOneWithCertainty`
- `AetherAI/app/src/test/java/com/aetherai/app/QuantumRouteOptimizerTest.kt` (2): `keepsPrimaryRouteFirstAndRanksFreeLinkedHealthyFallbackAheadOfUnkeyedPaid`, `penalizesNonVisionFallbackWhenImagePromptIsRequired`
- `AetherAI/app/src/test/java/com/aetherai/app/RouterAndExportTest.kt` (6): `fallsBackToNextFreeProviderOnQuotaErrorAndReportsMetadata`, `streamsTokensLiveAndFailsOverBeforeFirstChunk`, `failsOverImagePromptsToVisionCapableOpenAiCompatibleProvider`, `skipsPaidRoutesWhenFreeOnlyModeIsEnabled`, `exportsConversationInMarkdownAndJson`, `catalogIncludesBuiltInProvidersAndModelPresets`
- `AetherAI/app/src/test/java/com/aetherai/app/SocialHubHelperTest.kt` (2): `parsesSocialPostCommandsAndPlatforms`, `buildsComposeUrlsForSupportedPlatforms`
- `AetherAI/app/src/test/java/com/aetherai/app/WebSearchHelperTest.kt` (2): `parsesWeatherQueryAndOpenMeteoJson`, `extractsUrlsAndNormalizesSocialUrls`

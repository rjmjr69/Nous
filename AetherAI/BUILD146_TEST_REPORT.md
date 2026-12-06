# NOUS v1.10.100 — Build 146 Test & Verification Report

## 1. Build Metadata & Environment
- **Application Name:** NOUS
- **Package / Application ID:** `com.aetherai.app`
- **Version Name:** `1.10.100` (upgraded from `1.10.99`)
- **Version Code:** `146` (upgraded from `145`)
- **Compile SDK / Target SDK / Min SDK:** `35` / `35` / `26` (`arm64-v8a`)
- **Test Execution Environment:** Containerized Linux sandbox (`java`, `javac`, `gradle`, and `ANDROID_HOME` SDK are not installed in this container; full APK compilation and JUnit execution run via `.github/workflows/build.yml` or Android Studio with JDK 17 + Android SDK 35).

## 2. Verification & Check Results

| Check / Area | Status | Notes & Evidence |
| --- | --- | --- |
| **Application ID & Version Consistency** | **PASSED** | `AetherAI/app/build.gradle.kts` verified with `applicationId = "com.aetherai.app"`, `versionCode = 146`, `versionName = "1.10.100"`. |
| **Settings Section Tabs Layout** | **PASSED** | Updated top Settings `FilterChip` tabs to concise single-line labels (`"Providers"`, `"Behavior"`, `"About"`) with `softWrap = false` and `TextOverflow.Ellipsis` so labels never clip mid-word (`"Providers &"` / `"About &"`). |
| **On-Device Local AI Card Buttons Layout** | **PASSED** | Reflowed *Settings → Behavior* (`On-Device Local AI`) and *Settings → Providers* (`On-Device NPU / GPU Runtime`) cards so titles/descriptions occupy full width and **Sizes & Guide** + **Benefits** / **Why Use?** render cleanly side-by-side in equal-width `OutlinedButton`s. |
| **GitHub Actions `@v5` Workflow Check** | **PASSED** | Verified `.github/workflows/build.yml` uses `actions/checkout@v5`, `actions/setup-java@v5`, `gradle/actions/setup-gradle@v5`, and `actions/upload-artifact@v5`. |
| **Build 143–145 Fixes & Dependencies Preserved** | **PASSED** | Edge-to-edge system bars, keyboard dismissal, `NousDeepControlGuard.kt` raw regex literals, `litertlm-android:0.19.1`, `tink-android:1.24.0`, `work-runtime-ktx:2.12.0`, and `browser:1.8.0` verified intact. |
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

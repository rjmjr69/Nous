# NOUS v1.10.99 — Build 145 Test & Verification Report

## 1. Build Metadata & Environment
- **Application Name:** NOUS
- **Package / Application ID:** `com.aetherai.app`
- **Version Name:** `1.10.99` (upgraded from `1.10.98`)
- **Version Code:** `145` (upgraded from `144`)
- **Compile SDK / Target SDK / Min SDK:** `35` / `35` / `26` (`arm64-v8a`)
- **Test Execution Environment:** Containerized Linux sandbox (`java`, `javac`, `gradle`, and `ANDROID_HOME` SDK are not installed in this container; full APK compilation and JUnit/Robolectric execution run via `.github/workflows/build.yml` or Android Studio with JDK 17 + Android SDK 35).

## 2. Verification & Check Results

| Check / Area | Status | Notes & Evidence |
| --- | --- | --- |
| **Application ID & Version Consistency** | **PASSED** | `AetherAI/app/build.gradle.kts` verified with `applicationId = "com.aetherai.app"`, `versionCode = 145`, `versionName = "1.10.99"`. |
| **Safe Drop-In Dependency Versions** | **PASSED** | Verified `litertlm-android:0.19.1`, `tink-android:1.24.0`, `work-runtime-ktx:2.12.0`, and `browser:1.8.0` alongside `compileSdk = 35`, AGP `8.7.3`, and `minSdk = 26` (avoiding `browser:1.10.0` AAR metadata requirement for `compileSdk >= 36` / AGP `>= 8.9.1`). |
| **Build 143–144 Security & UI Fixes Preserved** | **PASSED** | Edge-to-edge system bar handling (`MainActivity.kt`, `styles.xml`), keyboard auto-dismiss (`dismissComposerKeyboard()`), free-only/paid-API guardrails, and `NousDeepControlGuard` audit redaction/authorization verified intact. |
| **Kotlin Regex Escape Audit (`NousDeepControlGuard.kt`)** | **PASSED** | Fixed unescaped `\s` sequences in `sanitizeAuditTarget()` (lines 142 & 144) using Kotlin raw triple-quoted strings and verified zero remaining unescaped `\s`/`\d`/`\w` sequences across all `.kt` files. |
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

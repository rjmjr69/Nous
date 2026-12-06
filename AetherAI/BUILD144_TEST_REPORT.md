# NOUS v1.10.98 — Build 144 Test & Verification Report

## 1. Build Metadata & Environment
- **Application Name:** NOUS
- **Package / Application ID:** `com.aetherai.app`
- **Version Name:** `1.10.98` (upgraded from `1.10.97`)
- **Version Code:** `144` (upgraded from `143`)
- **Target SDK / Compile SDK / Min SDK:** `35` / `35` / `26` (`arm64-v8a`)
- **Test Execution Environment:** Containerized Linux workspace (`java`, `javac`, `gradle`, and `ANDROID_HOME` SDK are not installed in this container; full APK compilation and Robolectric/JUnit execution run via `.github/workflows/build.yml` or Android Studio with JDK 17 + Android SDK 35). Static validation, XML parsing, manifest/Gradle checks, and test-suite inspection were executed directly in this environment.

## 2. Verification & Check Results

| Check / Area | Status | Notes & Evidence |
| --- | --- | --- |
| **Application ID & Version Consistency** | **PASSED** | `AetherAI/app/build.gradle.kts` verified with `applicationId = "com.aetherai.app"`, `versionCode = 144`, `versionName = "1.10.98"`. |
| **Build 143 Fix 1 — Status / Toolbar Edge-to-Edge** | **PASSED** | `MainActivity.kt` calls `enableEdgeToEdge(...)` and `res/values/styles.xml` sets `@android:color/transparent` status/navigation bars with `windowLightStatusBar = false`. |
| **Build 143 Fix 2 — Keyboard Auto-Dismiss** | **PASSED** | `MainActivity.kt` defines `dismissComposerKeyboard()` (`focusManager.clearFocus(force = true)` + `keyboardController?.hide()`) and invokes it on message submission. |
| **Build 143 Fix 3 — Upgrade Compatibility** | **PASSED** | Preserves `com.aetherai.app`, `AETHER_KEYSTORE_PATH` release signing hook, Tink AEAD keyset (`SecureKeyVault`), and `ConversationStore` JSON storage (`filesDir/conversations`). |
| **Free-Only & Paid API Guardrail** | **PASSED** | `OpenAiCompatibleProvider.kt` (`QuotaAwareRouter`) filters non-free routes when `freeOnlyMode && !allowPaidApi`; `MainActivity.kt` preserves explicit user toggle control. |
| **HTTP 429 / Quota & Fallback Routing** | **PASSED** | `GeminiProvider.kt` and `OpenAiCompatibleProvider.kt` classify HTTP 429 / quota / rate-limit / unavailable errors into `ProviderFailureKind.QUOTA_OR_RATE_LIMIT` / `MODEL_OR_SERVICE_UNAVAILABLE` for fallback routing. |
| **Deep Control Audit Redaction & Gating** | **PASSED** | `NousDeepControlGuard.kt` redacts bearer/API tokens and secrets in `sanitizeAuditTarget()` and centralizes session/package checks via `authorizeAndRecord()`. |
| **Connector Action Payload & Audit Trail** | **PASSED** | `NousSkillPackEngine.kt` enforces non-empty approved action text and structured `POST` / MCP `tools/call` payloads; `MainActivity.kt` records audit state prior to execution. |
| **XML & Source Integrity Checks** | **PASSED** | Parsed all `19` XML files (`0` parse errors) and audited all `44` Kotlin source files (`0` brace mismatches). |
| **Unit Test Suite Audit** | **VERIFIED (STATIC)** | Audited `12` JUnit/Robolectric test classes containing `43` `@Test` methods; not executed in container due to missing JDK/Gradle toolchain. |
| **Gradle Build / JVM Unit Test Execution** | **NOT EXECUTED IN CONTAINER** | `gradle` / `java` / `javac` are not installed in the sandbox container; run `./gradlew testDebugUnitTest assembleDebug` in Android Studio or GitHub Actions (`.github/workflows/build.yml`). |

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

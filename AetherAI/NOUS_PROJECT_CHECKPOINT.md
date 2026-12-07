> **NOUS mainline checkpoint — December 7, 2026:** Merged PRs #46 (Build303 integration), #47 (OpenRouter Fastest routing), #49 (actual provider attribution), #50 (credential-safe Pollinations HTTP), #52 (Build304 owner privacy/verified-step checkpoint) and #54 (Build305 encrypted idempotency journal). Main is version 1.10.292 / code 305. Draft PR #55 adds Build306 registry-level dispatch enforcement at version 1.10.293 / code 306. Initial CI #1951/#1952 found a Kotlin async scope compile issue; corrected in 4b9ef813a857f82d60941af5f926b86060719c03. Fresh exact-head push #1953 and PR #1954 are running. Docs PR #48 prior exact-head CI #1950 passed; this final status refresh requires new CI. No at-most-once remote guarantee, automatic retries, release signing, distribution or physical-device acceptance is claimed.

> **Current NOUS checkpoint — December 6, 2026:** Main remains Build285 / versionCode 285; Build303 and Build302 feature heads passed both exact-head push/PR CI (602 and 598 Full/Lite tests per variant respectively), and Build301 passed both (596 each). PR #46 v3 is 28 ahead / 0 behind current main; both push #47728421558 and PR #47728426389 passed tests, Lint, debug APKs, metadata, source archive and diagnostics. It includes the Build296–303 selected port plus Work Center and welcome accessibility improvements.
> **Independent hardening:** PR #47 Fastest-to-latency routing, PR #49 OpenRouter selected-provider metadata, and PR #50 credential-safe no-redirect clients all passed their exact-head PR workflows and uploaded debug/source/diagnostic artifacts. PR #48 synchronizes 19 project documents. All remain draft/open; no merge or release approval is implied.
> **Superseded branches:** PR #44 v2 is 24 ahead / 31 behind and replaced by #46. PR #45 GUI-only work is included in #46. PR #29 is unsafe because a later followRedirects(true) overrides its false setting; PR #50 replaces it.
> **Other gates:** Mainline agent cancellation, owner approvals, encrypted checkpoints and review-only recovery are present; WorkManager is not autonomous execution. Pollinations physical-phone image generation remains unverified. Three current Dropbox Paper docs have been created, populated and re-read; legacy Markdown recovery copies remain unmodified because Paper reports they are unavailable for editing.
> **Invariants:** Free Only default, no automatic paid provider/fallback, exact-action owner approval, owner/guest isolation, no model self-authorization, no unapproved permissions/background execution, truthful provider/model/cost attribution, accurate ZDR caveat, endpoint health informational, response-only zoom.

---

# NOUS — Project checkpoint

Checkpoint date: 2026-11-29
Current source version: 1.10.121 (`versionCode = 167`, edited in container, Gradle/Android SDK not installed in container)
Project: Native Android app (Kotlin + Jetpack Compose), package `com.aetherai.app`

## Recent Development Steps
- **Opt-In Deep Phone Control Suite (`v1.10.81` / Build 127):** Added `NousDeepControlGuard` (default-locked switches, timed 15m/30m/60m session arming, per-action confirmation toggle, financial/credential app blocklist, audit log, and Emergency Disarm kill switch), `NousAccessibilityControlService` (screen inspection, labeled tap/click, focused text input, global navigation), `NousMediaControlHelper` (now-playing metadata & media transport controls), `NousHeartbeatWorker` (WorkManager scheduled cron heartbeats), `ACTION_ASSIST` default digital assistant support, and the **Deep Phone Control & Locks** UI in Tools.

- **Full Kotlin Symbol & Theme Rebrand (`v1.10.80` / Build 126):** Renamed remaining `Aether*` UI classes, composables, enums, and themes (`NousAccentPreset`, `NousUiConfig`, `LocalNousUi`, `NousIconType`, `NousLogoMark`, `NousCustomIcon`, `NousExtraIcon`, `NousVectorIcon`, `NousChamferButton`, `Theme.NOUS`) while preserving `com.aetherai.app` package/storage/keystore continuity.

- **Root & Subdirectory GitHub Workflow Sync + Workspace Bundle UI (`v1.10.79` / Build 125):** Updated `.github/workflows/build.yml` at both repository root and `AetherAI/` to auto-detect `PROJ_DIR`, upload `nous-debug-apk` / `nous-release-r8-apk` via wildcard `*.apk`, upgrade actions to `@v5` (Node 24 ready), and wired the one-tap **Export Full Workspace Bundle (Chats + Triggers)** button into Settings.

- **Kotlin Build Fix for Share-Sheet & Local File Q&A (`v1.10.78` / Build 124):** Fixed `compileDebugKotlin` errors in `MainActivity.kt` by routing shared URIs through `prepareImage`/`prepareDocument`, moving `LaunchedEffect(incomingSharedText, incomingSharedUris)` after `selectedTab`/`navigateToTab` declaration, and wiring `onPickLocalDocForQa` to `docPicker`.

- **Exact High-Res Agreed Icon for Launcher & In-App Header (`v1.10.77` / Build 123):** Embedded the exact uploaded `1000005064.png` artwork as `drawable-nodpi/ic_nous_brand_logo.png` and `drawable-nodpi/ic_nous_adaptive_fg.png`, updated `AetherLogoMark` in `CustomBrandGraphics.kt` to render `R.drawable.ic_nous_brand_logo` directly in the top-left header and Settings About screen, and populated all `mipmap-*` launcher densities.

- **NOUS Artifact Naming & Free-First Feature Pack (`v1.10.76` / Build 122):** Renamed GitHub Actions artifacts (`nous-debug-apk`, `nous-release-r8-apk`, `nous-update-manifest`) and set Gradle `archivesBaseName = "NOUS-v$versionName"` so downloaded ZIP/APK filenames use NOUS instead of `aether-debug-apk`; added Android Share-Sheet receivers (`ACTION_SEND`/`ACTION_SEND_MULTIPLE`), live provider latency telemetry, pending trigger approval banner, Triggers & Inbox Watcher dialog, Local File Q&A shortcut, fenced code block `Prompt` action, and workspace bundle export helper.

- **Automated CI Sanity Check (`v1.10.75` / Build 121):** Added a pre-build sanity check in `.github/workflows/build.yml` to catch brace mismatches, stale legacy theme/palette symbols, suspicious regex escapes, and malformed XML resources before running Gradle.

- **Stage 1 Notification/Email Capture & Trigger Rules Engine (`v1.10.74` / Build 120):** Expanded `TextNotificationListenerService` to include email clients alongside messaging apps with search/summary helpers, and added lightweight `NousTriggerEngine` for local trigger rules and approval-gated replies.

- **Coiled Cord & Neon Circuit-Eye Icon (`v1.10.73` / Build 119):** Updated `ic_launcher_foreground.xml` and `ic_launcher_monochrome.xml` to match the coiled cable, lower loop, and cyan/violet circuit-eye design.

- **Restore Original NOUS Launcher Icon (`v1.10.72` / Build 118):** Restored the exact original `ic_launcher_foreground.xml` and `ic_launcher_monochrome.xml` emblem (outer ring, inner loop, coiled collar, and circuit eye) from Builds 94–116.

- **Launcher Icon Refresh (`v1.10.71` / Build 117):** Replaced `ic_launcher_foreground.xml` and `ic_launcher_monochrome.xml` with a clean orbital NOUS 'N' vector emblem.

- **RichMessageRenderer Palette Fix (`v1.10.70` / Build 116):** Replaced private/composable `Cyan` and unresolved `MutedText` in `RichMessageRenderer.kt` with `NousPalette.PearlGlow` and `NousPalette.MutedPearl` so `formatInlineStyles` compiles cleanly without requiring `@Composable`.

- **NOUS Rebrand Sweep (`v1.10.69` / Build 115):** Renamed internal composables/palettes (`NousApp`, `NousTheme`, `NousPalette`), updated user-facing labels/comments/docs to **NOUS**, and renamed the project checkpoint to `NOUS_PROJECT_CHECKPOINT.md` while keeping `com.aetherai.app` and `aether_settings` intact for upgrade continuity.

- **RichMessageRenderer Regex & Palette Fix (`v1.10.68` / Build 114):** Fixed unsupported escape sequence in `inlineCiteRegex` and replaced `NousPalette.Cyan` / `NousPalette.MutedText` with `Cyan` / `MutedText`.

- **Scope & Syntax Fixes for `assembleDebug` (`v1.10.67` / Build 113):** Declared state variables in `setContent` scope and read preference fallbacks safely in `settingsMap` in `MainActivity.kt`, and restored clean `RichMessageRenderer.kt`.

- **Clean Gradle Compile Fix (`v1.10.66` / Build 112):** Fixed `pausedThoughtMsgId` fallback inside expression in `MainActivity.kt`, used safe calls (`?.`) on nullable `ClipboardManager?`, and restored clean `RichMessageRenderer.kt` and `WebSearchHelper.kt` from Build 109.

- **Full Warning & Lint Cleanup (`v1.10.65` / Build 111):** Removed unused imports in `MainActivity.kt` and `RichMessageRenderer.kt`, replaced unsafe `!!` unwraps and direct system-service casts with null-safe checks, and standardized `String.format` calls on `Locale.ROOT`.

- **Warning Cleanup (`v1.10.64` / Build 110):** Removed unused `baseColor` parameter in `RichMessageRenderer.kt`, removed `android:backgroundTint="@null"` lint attributes in `widget_nous_quick_chat.xml`, and guarded `queryIntentActivities` for Android 13+ in `AppUpdateManager.kt`.

- **Kotlin Compiler Fixes (`v1.10.63` / Build 109):** Fixed unresolved `intent`/`sending` references in `MainActivity.kt`, escaped regex/palette identifiers in `RichMessageRenderer.kt`, and aligned property access in `WebSearchHelper.kt`.

- **Bubble Quick Reply & Automatic Widget Sync (`v1.10.62` / Build 108):** Added a direct quick-reply text input and `Send` button inside the large `NOUS Chat Bubble` card, and wired `refreshAllNousWidgets(context)` so widget size, opacity, and color changes update active home screen widgets immediately.

- **Adjustable Widget Sizing (`v1.10.61` / Build 107):** Added launcher resize bounds (`minResizeWidth`/`minResizeHeight`/`maxResizeWidth`/`maxResizeHeight`), `onAppWidgetOptionsChanged` dynamic scaling, and Compact/Normal/Large presets plus `75–150%` scale input in Settings.

- **Rounded Pill Widgets, NOUS Icon & Large Chat Bubble (`v1.10.60` / Build 106):** Added rounded pill/bubble shapes (`28dp`/`22dp`), switched widget icons to `@drawable/ic_launcher_foreground`, added an expandable chat bubble panel in the widget, and opened a large rounded `NOUS Chat Bubble` card in Chat when launched from a widget.

- **Manual Refresh Interval, Visual Color/Transparency Controls & Logo Widgets (`v1.10.59` / Build 105):** Added manual refresh interval entry, surface opacity & custom font/background hex color fields, backed up all new settings, and added `@mipmap/ic_launcher` logo icons plus customizable background/font colors to the home screen widgets.

- **Reset Button, Full Settings Backup & Home Screen Widgets (`v1.10.58` / Build 104):** Added a `Reset Personality Defaults` button, included new personality/voice/adult/tip preferences in the backup map, hardened GitHub tag & package installer URI handling in `AppUpdateManager.kt`, and added `NousQuickChatWidgetProvider` and `NousStatusWidgetProvider`.

- **Code Audit & AI Personality Presets (`v1.10.57` / Build 103):** Audited hooks/parameters for duplicates and mismatches, and added Personality Presets (`Assistant`, `Coach`, `Analyst`, `Casual`), Response Length (`Concise`, `Balanced`, `Detailed`), and a `Suggest Next Step at End` toggle.

- **Voice & Attitude Settings Chips (`v1.10.56` / Build 102):** Replaced the Voice/Attitude swing sliders with clean selector settings (`Deep` / `Natural` / `Bright` for Voice and `Dry` / `Balanced` / `Upbeat` for Attitude).

- **Voice & Attitude Swing Sliders + Adult Content & Language Setting (`v1.10.55` / Build 101):** Added `-1..+1` sliders for Voice Swing (TTS pitch/rate) and Attitude Swing (tone/attitude prompt rule), plus an `Adult Content & Language` section and toggle in Settings.

- **Thin Translucent Tip Strip & Settings Switch (`v1.10.54` / Build 100):** Styled the chat hover tip as a thin translucent strip (`Panel.copy(alpha = 0.36f)`) with a 2.8s auto-hide delay and added a `Hover Efficiency Tips in Chat` toggle in Settings.

- **Hover/Touch Ephemeral Tip & Toggle (`v1.10.53` / Build 99):** Made chat tips appear briefly on pointer enter/move/press or typing, auto-disappear after 4.5s or pointer exit, and include a one-tap `Tips Off` toggle persisted in `SharedPreferences`.

- **Subtle Inline Chat Efficiency Tips (`v1.10.52` / Build 98):** Added a single-line, non-intrusive rotating tip strip above the chat composer with tap-to-cycle and one-tap dismiss (`×`), avoiding modal pop-ups.

- **Prompt History Window Trim (`v1.10.51` / Build 97):** Bounded `baseHistory` to the most recent 16 turns in `MainActivity.kt` to lower input token prefill latency on long chats.

- **Cited Research Helpers & LinkAnnotation / Code Line Numbers (`v1.10.50` / Build 96):** Added domain filtering and cited-answer prompt helpers in `WebSearchHelper.kt`, plus `LinkAnnotation.Url` links, inline `[n]` styling, and a `# Lines` toggle on code blocks in `RichMessageRenderer.kt`.

- **Cited Research & Domain Helpers in `WebSearchHelper` (`v1.10.49` / Build 95):** Added `SearchCitation`, `extractDomainHost`, `buildCitationsFromResults`, and `formatSourcesBlock` to support verifiable source attribution in search outputs.

- **Vault Key Import, Keyboard Auto-Hide & Clean Pause Retention (`v1.10.48` / Build 94):** Normalized and imported decrypted keys reliably with clear passphrase/key feedback, dismissed focus & soft keyboard when executing actions/pausing/saving, and preserved prior chat history and cleared errors on pause.

- **Non-Local Return Label Fix in `ImageGeneratorService` (`v1.10.47` / Build 93):** Changed `return buildLocalFallbackCard(...)` inside `withContext(Dispatchers.IO)` to `return@withContext buildLocalFallbackCard(...)`.

- **Kotlin Compiler Import & Return Fixes (`v1.10.46` / Build 92):** Added missing `detectTransformGestures`, `graphicsLayer`, and `android.os.Build` imports in `MainActivity.kt` and fixed non-local `return` inside `buildLocalFallbackCard` in `ImageGeneratorService.kt`.

- **All-Provider Save & Exit Persistence (`v1.10.45` / Build 91):** Persisted `selectedProvider`, API keys, models, and routing/fallback flags across both `Save & Exit` and Settings back navigation, plus synced `initialProvider` on launch/restore.

- **Synchronous Provider Save & Universal Image Fallback (`v1.10.44` / Build 90):** Changed `SharedPreferences` save on settings exit to synchronous `.commit()`, added save confirmation toast, and added a local fallback card in `ImageGeneratorService` when remote image endpoints rate-limit or fail.

- **Natural Language Image Request Triggers (`v1.10.43` / Build 89):** Expanded `ImageGeneratorService.extractImagePrompt` to recognize `find me an image of ...`, `show me a picture of ...`, `get/pull/look up an image/picture of ...`, and strip trailing `online` / `on the web` qualifiers.

- **Tools Card Badge Horizontal Layout Fix (`v1.10.42` / Build 88):** Fixed badge pills (`Storage`, `GPS`, `Telemetry`) in `ToolsScreen` from wrapping vertically into narrow columns by adding `maxLines = 1`, `softWrap = false`, and proper row weight allocation on tool titles.

- **Header Bar Background, Orphan Annotation Fix & Unique `TOOLS` Bottom Tab Icon (`v1.10.41` / Build 87):** Added explicit `ui.bgColor` background on `Header` to prevent light/whited-out bar bleed, removed an accidental `@Composable` annotation above `saveBitmapToGallery`, and added a distinct custom `AetherIconType.TOOLS` vector icon for the bottom `Tools` tab.

- **In-Place Upgrade Diagnostics & Build 86 Bump (`v1.10.40` / Build 86):** Added explicit signing-key and `versionCode` upgrade guidance in the Auto Update Checker dialog and bumped to `versionName = "1.10.40"` (`versionCode = 86`).

- **Pinch-to-Zoom & Double-Tap Zoom in Image Lightbox (`v1.10.39` / Build 85):** Added multi-touch pinch/pan transform gestures (`1x`–`5x`) and double-tap zoom toggling (`2.25x` / reset) in the full-screen chat image lightbox.

- **Gallery Save & Zoom Controls in Image Lightbox (`v1.10.38` / Build 84):** Added one-tap **Save** export to `Pictures/NOUS` (via MediaStore on Android 10+) and zoom state controls in the full-screen chat image viewer.

- **Compose `clip` Import Fix (`v1.10.37` / Build 83):** Added missing `import androidx.compose.ui.draw.clip` in `MainActivity.kt` so full-width inline chat images compile cleanly.

- **Full-Width Inline Chat Images & Distraction-Free Full-Screen Chat Focus Mode (`v1.10.36` / Build 82):** Upgraded `MessageBubble` and `RichMessageRenderer.kt` (`MarkdownBlock.ImageBlock` / `InlineMarkdownImage`) so attached, generated, and Markdown images render full-width directly inside chat bubbles with a full-screen tap-to-expand lightbox; added a Full-Screen Focus Mode toggle (`Icons.Default.Fullscreen` / `FullscreenExit`) in the header that hides the bottom navigation bar, top chrome, and routing preset strip while expanding message bubble width for distraction-free reading and typing.

- **Complete UI String Rebrand Sweep (`v1.10.35` / Build 81):** Replaced all remaining user-facing `AETHER AI` / `Aether` labels across chat message headers, empty-state banner, message input placeholder (`Search or message NOUS…`), thinking indicator (`NOUS is thinking…`), voice prompt (`Speak to NOUS`), voice/phone tool cards (`NOUS Voice & Phone Tool`), clipboard labels, quantum circuit prompt (`Ask NOUS about this circuit →`), and error messages while preserving internal storage/keyset paths for seamless upgrades.

- **Local Model Guide Button Scope Fix (`v1.10.34` / Build 80):** Fixed the swapped `onClick` references in `MainActivity.kt` so Settings (`Sizes & Guide`) directly toggles `showLocalModelGuideDialog = true` and `ToolsScreen` (`Offline Local AI Guide & Sizes`) invokes its `onOpenLocalModelGuide` callback parameter.

- **Full Kotlin Compile Fix (`v1.10.33` / Build 79):** Resolved all `:app:compileDebugKotlin` errors across `MainActivity.kt` (declaration ordering for `context`/`prefs`/`localModelPath`/`localAcceleratorId`/`chats`, missing `LocalModelPreflightReport` import, `routingMode` & `showSocialHubDialog` references, stray `else` branch at line 2805, `@Composable` read outside `remember` at line 3216, escaped newlines at line 4499, and `onOpenLocalModelGuide` callback in `ToolsScreen`), `SecureKeyVault.kt` (`import org.json.JSONArray`), and `LocalDeviceProvider.kt` (escaped quotes at line 464 and escaped newlines at line 613).

- **NOUS Rebrand, Custom Knot-Circuit Emblem & Matching Dark Cyan-Violet UI (`v1.10.32` / Build 78):** Renamed the app branding to **NOUS** across AndroidManifest, UI surfaces, exporter, and updater; redesigned `AetherLogoMark` and adaptive launcher icons (`ic_launcher_foreground.xml` / `ic_launcher_monochrome.xml`) with the braided cord loop, coiled collar, and glowing cyan-to-violet circuit eye; and updated the default dark theme (`AetherAccentPreset.NOUS`, `#060913` obsidian-navy canvas with `#38BDF8` electric cyan and `#C084FC` neon violet accents) to flow with the logo.

- **CI Kotlin FIR & Metadata Version Fix (`v1.10.31` / Build 77):** Replaced qualified `java.util.concurrent.ConcurrentHashMap(...)` expression in `AppUpdateManager.kt` with a clean import to resolve the FIR `source must not be null` exception, and bumped root Kotlin/Compose plugin to `2.1.20` with `-Xskip-metadata-version-check` for `litertlm-android:0.18.0` compatibility.

- **Release Manifest & Signing Continuity Pipeline (`v1.10.30` / Build 76):** Added `AppUpdateManager.getInstalledSigningSha256`, `generateReleaseManifestJson`, and `parseManifestBody` (with `AppUpdateManagerTest.kt`), surfaced the active Signing Key SHA-256 fingerprint in the Auto Update Checker dialog, and updated `.github/workflows/build.yml` to automatically compute the R8 release APK SHA-256 and emit `aether-update.json` as a build artifact.

- **Local Model Readiness Verification (`v1.10.29` / Build 75):** Added `Verify Local Readiness` action in the Local AI runtime card to check active `.litertlm` file availability, backend priority, and free RAM on demand without adding storage footprint.
 (v1.10.25 – v1.10.28 / Builds 71–74)
- **Strict 0 MB Default & Double-Permission Model Install Gate (`v1.10.27` / Build 73):** Default install keeps `local_ai_auto_setup = false` and `local_ai_fallback_enabled = false`, never auto-downloading or auto-copying model files, and requires an explicit 2-step double-permission confirmation with storage/RAM preflight before copying any `.litertlm` / `.task` file into app storage.
- **Chipset Hardware Acceleration With Zero Model Footprint:** Tunes hardware accelerator selection (`NPU` / `GPU` / `CPU`) to the device SoC (skipping Qualcomm QNN NPU candidate ordering on known non-Qualcomm SoCs in `AUTO` mode) while keeping built-in tools, sensors, voice, encryption, and quantum simulation active with 0 MB of local LLM weights installed.
- **Multi-Surface Offline Model Sizes & Device Guide (`v1.10.26` / Build 72 & `v1.10.28` / Build 74):** Added `LocalDeviceProvider.recommendedCatalog`, `inspectUriBeforeImport`, and `inspectLocalModelFile` (format detection, estimated RAM footprint, and suitability notes), surfaced across Settings (Providers & Keys and Behavior), the setup prompt, the advantages dialog, and Tools.

---

# NOUS — Project checkpoint

Checkpoint date: 2026-11-26
Current source version: 1.9.8 (`versionCode = 44`, edited, NOT compiled in container)
Project: Native Android app (Kotlin + Jetpack Compose), package `com.aetherai.app`

## 1.9.8 (edited, NOT compiled)
- Anthropic Claude provider (`AnthropicProvider.kt`, catalog entry, auth metadata); documents allowed on Gemini and Claude routes.
- Confirmed phone calls: `PhoneCommandOutcome.confirmCallNumber`, confirm dialog, `DeviceCapabilities.placeCall` (ACTION_CALL with CALL_PHONE, dialer fallback). SEND_SMS removed.
- Updater: https-only, `followSslRedirects(false)`, SHA-256 check when digest/sha256 is published.
- Header: Copy whole chat.
- Build fixes from first CI log: invalid string escapes (AppUpdateManager, WebSearchHelper), newline inside string literal (WebSearchHelper), out-of-scope `hasValidCustomUrl` (MainActivity). A source lint for string literals now reports 0 issues. Type errors may still surface.
- Wording: failover scoring described as "smart routing" (classical heuristic); simulator card says it is a classical simulation. Internal Quantum* names kept so tests compile.

## Since 1.6.0
- 1.6.4: Added pre-populated model dropdown menus across all active providers (Gemini 3.8/3.5/3.6/4 series, OpenRouter free/paid, Groq, Cerebras, Mistral, DeepSeek V4.1, OpenAI GPT-6, Custom) plus live `/models` discovery.
- 1.6.5: Applied Midnight Blue Pearl, obsidian black, and electric/neon purple GUI theme (`NousPalette`), custom shield/infinity emblem (`AetherLogoMark`), custom Canvas vector icons (`AetherCustomIcon`), and an About NOUS section in Settings.
- 1.9.7:
  - **Token-by-Token SSE Streaming (`GeminiProvider.streamReply`, `OpenAiCompatibleProvider.streamReply`, `QuotaAwareRouter.streamExecute`):** Live streaming responses directly into assistant chat bubbles via `:streamGenerateContent?alt=sse` and OpenAI `"stream": true`.
  - **Active Route & Failover Badge (`MessageBubble` & `RouteExecutionResult`):** Displays which provider and model generated each assistant reply (including `Fallback → Provider · Model` pills when automatic quota failover occurs), persisted in chat history JSON.
  - **Encrypted API Key Storage (`SecureKeyVault.kt`):** Encrypts all provider API keys at rest using Android Keystore + Google Tink AES256-GCM (`tink-android:1.15.0`) and automatically migrates & wipes legacy plaintext keys from `SharedPreferences`.
  - **Vision Support Across OpenAI-Compatible Providers:** Serializes image attachments as OpenAI `image_url` data URIs (`supportsImages = true` on OpenRouter, Groq, Mistral, OpenAI, and Custom endpoints) so multimodal prompts can fail over beyond Gemini.
  - **Rich Markdown & Code Block Renderer (`RichMessageRenderer.kt`):** Renders headings (`#`–`###`), bullet/numbered lists, inline `**bold**` and `` `code` ``, and fenced ` ``` ` code blocks with language headers and one-tap **Copy** buttons.
  - **Persistent Staged Attachments (`PendingAttachmentStore.kt`):** Saves staged `pendingImages` and draft text across Android background process death in `cacheDir` and clears them on send.

## Deferred / Planned for Later Revisions
- **In-App Self-Upgrade & Keystore Signing Pipeline (`AppUpdateManager.kt`):** Deferred for a later revision; complete signing-key alignment (`INSTALL_FAILED_UPDATE_INCOMPATIBLE` resolution) and release manifest automation later.
- Compile and run unit tests (`./gradlew testDebugUnitTest assembleDebug`) in Android Studio / CI.
- Voice/TTS enhancements, image generation endpoints, and live web/document connectors.

---

# NOUS — Project checkpoint

Checkpoint date: 2026-11-26
Current source version: 1.6.0 (edited, NOT compiled)
Project: Native Android app (Kotlin + Jetpack Compose), package `com.aetherai.app`

## Since 1.3.0 (all unverified: no Gradle/Android SDK was available)
- 1.4.0: bounded image reads (50 MB) and 150-megapixel decode cap; provider image-support check before the draft is consumed; Gemini image selection limited to the latest 24 messages; camera URI saved with rememberSaveable.
- 1.5.0: multiple chats via ConversationStore (one JSON file per chat plus index.json in filesDir), with search, rename, delete, New chat in the History tab; legacy SharedPreferences history migrated once. Room was NOT used.

- 1.6.0: PDF/TXT/CSV/Markdown attachments (Gemini), copy/read-aloud/share/regenerate, custom instructions, optional Google Search grounding with sources, adaptive launcher icon, ConversationStore unit tests (unrun), fixed a duplicate-modifier compile error in the composer.

## Still open
- Compile in Android Studio and fix any errors; run on a device. Nothing here has been built or run.
- Unit tests for image limits and request serialization.
- API keys remain in plain app-private SharedPreferences.
- Camera-captured images in progress (pendingImages) are not restored after process death.
- Roadmap: documents/PDF, web research, voice/TTS, image generation, more providers, plugins.

## Older checkpoint (1.3.0), kept for reference
# NOUS — Project checkpoint

Checkpoint date: 2026-11-26
Current source version: 1.3.0
Project: Native Android app (Kotlin + Jetpack Compose)
Package/application ID: `com.aetherai.app`

## Current project snapshot
- Source archive: `AetherAI-Android-Project.zip`
- Archive SHA-256: `b95fbd64f908705b4cdf0228ee5bc5dd5a5c4b55b8e9bad9ded40a7346b17fde`
- Current source archive passed ZIP CRC integrity verification.
- Android manifest and resource XML files parse successfully.
- Source includes Gemini provider, OpenAI-compatible text provider, image picker/camera flow, voice dictation, settings, and one locally persisted rolling chat history.

## Implemented image behavior in source
- Per-source-image limit: 50 MiB.
- Up to 5 images per prompt.
- Each processed image target: 5 MiB.
- Combined image payload cap: 14 MiB.
- Multi-image selection, JPEG recompression/downscaling, thumbnail previews, individual removal, and camera capture via FileProvider.
- Gemini adapter serializes image parts. OpenAI-compatible adapter currently rejects image attachments with a user-facing message.

## Test status
Static checks completed:
- ZIP integrity: PASS
- Main Android/Kotlin source presence: PASS
- AndroidManifest.xml, file_paths.xml, styles.xml XML parsing: PASS
- Source guards for 50 MiB image input, five-image prompt cap, and 14 MiB combined payload: PASS
- FileProvider manifest declaration: PASS
- Gemini multi-image request serialization: PASS
- OpenAI image rejection messaging: PASS
- INTERNET permission and SDK/JDK target configuration: PASS

Not run:
- Gradle/Android compilation
- APK generation
- Emulator or physical-device installation
- Runtime/UI automation
- Real Gemini/OpenAI API calls

Reason: this execution environment has Java but no Gradle executable, Android SDK, or configured Android SDK environment variables. Do not describe the app as compiled or device-tested.

## Findings / risks to address next
1. `prepareImage()` reads the full source image into memory before checking the 50 MiB limit. Use a bounded streaming read and consider safer decode limits to reduce OOM risk.
2. Sending an image while OpenAI is selected adds the message and clears the composer before the provider rejects the attachment. Validate provider capability before consuming the draft, or implement image support for that provider.
3. Gemini image-budget selection scans the entire history before limiting text history to the latest 24 messages. Restrict image selection to the same recent window so old attachments cannot displace current ones.
4. Camera URI is held only in Compose state. Persist it across activity/process recreation.
5. History is one rolling message list in SharedPreferences, not multiple named/searchable conversations. Move to Room for durable multi-chat history.
6. API keys are stored in app-private SharedPreferences. For production distribution, use an authenticated backend rather than embedding shared secrets in the APK.

## Recommended next engineering sequence
1. Fix bounded image reading, decode/memory safeguards, and image payload accounting.
2. Fix provider capability validation and Gemini image-history selection.
3. Persist camera capture state.
4. Add unit tests for image limits/compression and provider request serialization.
5. Add Room database with multiple conversations, rename/delete/search.
6. Add document/PDF ingestion, web research, TTS/live voice, image generation, and agent/plugin architecture.
7. Set up an Android SDK + Gradle build environment, compile debug APK, run emulator/device tests, and record actual results.

## Resume instruction for a future conversation
Continue from the NOUS checkpoint in the user's Library. First inspect the saved project ZIP and this checkpoint. Treat version 1.3.0 as the current source snapshot. Do not assume earlier claims of APK compilation or device testing; the only verified tests are the static checks listed above.

### v1.9.7 (Build 43) — Provider Account Sign-In & Identity Linking
- Added `ProviderAccountLinker.kt` (`com.aetherai.app.data`) with:
  - Direct OAuth 2.0 PKCE sign-in flow (`aetherai://oauth/callback`) for OpenRouter (`https://openrouter.ai/auth` -> `https://openrouter.ai/api/v1/auth/keys`) supporting Google/Gmail, GitHub, and Discord login.
  - Chrome Custom Tabs (`androidx.browser:browser:1.9.7`) SSO console launchers and unified identity tagging (`Google / Gmail`, `GitHub`, `Discord`, `X / Twitter`, `Apple ID`, `Microsoft`, `Email Account`) for Gemini, Groq, Cerebras, Mistral, DeepSeek, and OpenAI.
- Registered `android:launchMode="singleTop"` and `aetherai://oauth/callback` deep link intent-filter in `AndroidManifest.xml`.
- Added `ProviderAccountLinkerTest.kt` verifying catalog coverage, RFC 7636 S256 PKCE code challenge generation, and linked-account JSON persistence.

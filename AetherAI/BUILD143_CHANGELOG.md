# NOUS v1.10.97 — Build 143 Change Report

## Application Identity & Version
- **Application ID:** `com.aetherai.app` (unchanged)
- **Namespace:** `com.aetherai.app` (unchanged)
- **Version Name:** `1.10.97`
- **Version Code:** `143`

## Files Changed
1. **`AetherAI/app/src/main/res/values/styles.xml`**
   - Changed `Theme.NOUS` parent from `android:style/Theme.Material.Light.NoActionBar` to `android:style/Theme.Material.NoActionBar` so the initial window surface matches NOUS's dark `#060913` background prior to Compose rendering.
   - Set `android:statusBarColor` and `android:navigationBarColor` to `@android:color/transparent` for Android 15 (API 35) edge-to-edge compatibility.
2. **`AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt`**
   - **Toolbar & Status Bar Edge-to-Edge Fix:** Called `enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(TRANSPARENT), navigationBarStyle = SystemBarStyle.dark(TRANSPARENT))` in `MainActivity.onCreate()` before `setContent`. Added a `SideEffect` inside `NousTheme` that dynamically calls `activity.enableEdgeToEdge(...)` with `SystemBarStyle.dark(...)` or `SystemBarStyle.light(...)` based on `uiConfig.isDark` so status-bar and navigation-bar icon contrast always matches NOUS's active Dark or Light theme.
   - **Removed Duplicate/Mismatched Insets:** Replaced `.statusBarsPadding().navigationBarsPadding().imePadding()` on the root `Scaffold` with `contentWindowInsets = WindowInsets.safeDrawing` so `Scaffold` passes exact status-bar, navigation-bar, and IME insets once via `padding` without leaving an uncolored/washed-out strip above the `Header` toolbar.
   - **Central Keyboard Dismissal After Submission:** Added `dismissComposerKeyboard()` (`focusManager.clearFocus(force = true)` followed by `keyboardController?.hide()`) inside `send()` immediately after capturing `prompt` and `pendingImages` and clearing `draft = ""` (before early-return branches for image generation, local phone commands, and `requestReply()`), and wired the bubble quick-reply field and Send button to call `dismissComposerKeyboard()` as well.
3. **`AetherAI/app/build.gradle.kts`**
   - Updated `versionCode = 143` and `versionName = "1.10.97"` while keeping `applicationId = "com.aetherai.app"` and fail-closed release signing intact.
4. **`.github/workflows/build.yml` and `AetherAI/.github/workflows/build.yml`**
   - Upgraded `actions/checkout@v5`, `actions/setup-java@v5`, `gradle/actions/setup-gradle@v5`, and `actions/upload-artifact@v5` with `FORCE_JAVASCRIPT_ACTIONS_TO_NODE24: true` to resolve the GitHub Actions Node.js 20 and `setup-java@v4` deprecation warnings.
5. **`BUILD143_CHANGELOG.md` and `AetherAI/BUILD143_CHANGELOG.md`**
   - Documented all Build 143 changes, signing/upgrade findings, and verification scope.

## Signing & Android Upgrade Compatibility Findings
- Android enforces that an in-place app upgrade (`adb install -r` or package installer update) must match three criteria: identical `applicationId` (`com.aetherai.app`), a strictly higher `versionCode` (`143 > 142`), and the **exact same signing certificate**.
- Build 140–142 removed the embedded fallback keystore (`aether_persistent_2026`) for security so release builds require the four GitHub Actions secrets (`SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`), while `assembleDebug` signs with the runner's ephemeral debug keystore.
- If the currently installed NOUS build on your device was signed with a different keystore (for example, the old `aether_persistent_2026` keystore or another machine's debug keystore), Android will refuse an in-place upgrade (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`) unless Build 143 is signed with that same original keystore.
- Before switching signing certificates, export an encrypted Key Vault backup inside NOUS (Settings → Key Vault Backup with your passphrase) so you can restore all API keys, settings, and conversations cleanly.

## Verification Performed
- Verified syntax and structure across all Kotlin (`.kt`), XML (`.xml`), and shell (`.sh`) files in the archive (balanced braces, no duplicate imports, valid XML, no hardcoded credentials or keystores).
- Note: Full Gradle compilation (`assembleDebug` / `assembleRelease`) and physical Android device testing were not executed in this environment and should be verified via your GitHub Actions workflow.

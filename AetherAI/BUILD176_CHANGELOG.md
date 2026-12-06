# NOUS v1.10.130 — Build 176 Changelog

- **Build 175 Compile Fixes Carried Forward (`MainActivity.kt`, `NousMemoryStore.kt`):**
  - Verified `NousMemoryStore` and `NousAssistantPersona` state initializer placement relative to `val context = LocalContext.current` inside `NousApp`.
  - Replaced raw unescaped line breaks in `NousMemoryStore.buildMemorySystemBlock(...)` with `\n`.
- **Network & Routing Hardening (`OpenAiCompatibleProvider.kt`, `ProviderCatalog.kt`, `NousSecurityHardening.kt`):**
  - Enforced custom endpoint URL validation at request build time and disabled automatic redirect following (`followRedirects(false)`, `followSslRedirects(false)`).
  - Wired `ProviderCatalog.isModelFreeTier(...)` to `NousSecurityHardening.isAllowedInFreeOnlyMode(...)` so unknown/paid models are not treated as free-tier by default.
- **Deep Control & Social Session Isolation (`NousDeepControlGuard.kt`, `SocialHubHelper.kt`, `MainActivity.kt`):**
  - Enforced deny-by-default external app checks in `NousDeepControlGuard.isPackagePermitted(...)` when `allowedPackages` is empty.
  - Disabled third-party cookies and file/content access in the Social Session Browser `WebView`, and added `SocialHubHelper.sanitizeScrapedPreview(...)` and `NousMemoryStore.exportFactsJson`/`importFactsJson`.
  - Added an **Install / Configure Australian TTS Voice (en-AU)** button in Settings.
- **Version Bump:** `versionCode = 176`, `versionName = "1.10.130"`.

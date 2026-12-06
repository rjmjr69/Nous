# NOUS v1.10.101 — Build 147

## Summary of Changes
- **Settings About Tab Build & Signing Diagnostics (`MainActivity.kt`):**
  - Added package name display, security & audit-redaction summary, and a one-tap **Copy** action for the installed APK signing certificate SHA-256 directly inside the *Settings → About* card alongside **Check for App Updates**.
- **Version Bump:** Incremented `versionCode = 147` and `versionName = "1.10.101"` while preserving `applicationId = "com.aetherai.app"`, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, and all Build 143–146 UI, security, and dependency updates.
- **Compose `TextOverflow` Import Fix (`MainActivity.kt`):** Added `import androidx.compose.ui.text.style.TextOverflow` so `TextOverflow.Ellipsis` in the Settings navigation tabs and About signing SHA-256 row compiles cleanly.

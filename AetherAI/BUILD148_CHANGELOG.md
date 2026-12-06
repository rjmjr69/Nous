# NOUS v1.10.102 — Build 148

## Summary of Changes
- **Build 147 Compilation & About Diagnostics Included:** Retains `import androidx.compose.ui.text.style.TextOverflow`, package name display, encryption/audit summary, and one-tap signing certificate SHA-256 copy button in *Settings → About*.
- **Upgrade Checker Clear URL Action (`MainActivity.kt`):** Added a trailing **Clear** button (`Icons.Default.Clear`) on the **Upgrade Service URL** field when non-empty so users can quickly clear stale URLs and reset `pendingDownloadUrl` / status feedback.
- **Version Bump:** Incremented `versionCode = 148` and `versionName = "1.10.102"` while preserving `applicationId = "com.aetherai.app"`, `compileSdk = 35`, `targetSdk = 35`, and `minSdk = 26`.

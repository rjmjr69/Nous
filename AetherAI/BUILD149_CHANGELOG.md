# NOUS v1.10.103 — Build 149

## Summary of Changes
- **Camera Capture State Persistence & Temp Cleanup (`MainActivity.kt`):**
  - Persisted `pending_camera_uri` in `nous_camera_state` `SharedPreferences` alongside `rememberSaveable` so an active camera capture URI survives process recreation while the system camera app is in the foreground, clears automatically once the callback returns, and cleans up both `nous_capture_*` and legacy `aether_capture_*` cache files before launching a new capture.
- **Conversation History Search & Layout Polish (`MainActivity.kt`):**
  - Added a trailing **Clear** icon button on the *History* tab search bar, live conversation match counts (`Showing X of Y conversations`), `TextOverflow.Ellipsis` on conversation titles, and single-line `New chat` button sizing.
- **Build 147–148 Fixes Included:** Retains `import androidx.compose.ui.text.style.TextOverflow`, Settings → About package & signing SHA-256 diagnostics, and Upgrade Service URL quick-clear.
- **Version Bump:** Incremented `versionCode = 149` and `versionName = "1.10.103"` while preserving `applicationId = "com.aetherai.app"`, `compileSdk = 35`, `targetSdk = 35`, and `minSdk = 26`.

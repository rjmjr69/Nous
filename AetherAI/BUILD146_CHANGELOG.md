# NOUS v1.10.100 — Build 146

## Summary of Changes
- **Settings Top Navigation Tab Layout Fix (`MainActivity.kt`):**
  - Replaced clipped tab labels (`"Providers & Keys"`, `"Behavior"`, `"About & Updates"`) with clean single-line labels (`"Providers"`, `"Behavior"`, `"About"`) with `softWrap = false` and `TextOverflow.Ellipsis` so tabs never clip mid-word on narrow portrait phone screens.
- **On-Device Local AI Card Button Layout Fix (`MainActivity.kt`):**
  - Reflowed the **On-Device Local AI (Optional · 0 MB Default)** card in *Settings → Behavior* and the **On-Device NPU / GPU Runtime (LiteRT-LM)** card in *Settings → Providers* so the heading and description span the full card width instead of wrapping into a narrow left column, and placed **Sizes & Guide** and **Benefits** / **Why Use?** side-by-side as equal-width `OutlinedButton` actions underneath.
- **GitHub Actions Node 24 / `@v5` Workflow Ready (`.github/workflows/build.yml`):**
  - Confirmed `.github/workflows/build.yml` uses `actions/checkout@v5`, `actions/setup-java@v5`, `gradle/actions/setup-gradle@v5`, and `actions/upload-artifact@v5` to eliminate Node.js 20 deprecation warnings on GitHub Actions.
- **Version Bump:** Incremented `versionCode = 146` and `versionName = "1.10.100"` while preserving `applicationId = "com.aetherai.app"` and all Build 143–145 compatibility, security, and dependency updates.

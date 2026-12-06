# NOUS v1.10.104 — Build 150

## Summary of Changes
- **Moved Misplaced Controls from `GitHub App Factory` to `Settings → Behavior` (`MainActivity.kt`):**
  - Removed **Voice & Attitude Settings** (*Hover Efficiency Tips in Chat*, *Voice*, *Attitude*, *Personality Preset*, *Response Length*, *Suggest Next Step at End*, *Reset Personality Defaults*), **Refresh Intervals & Visuals** (*Refresh Interval*, *Surface Opacity*, *Custom Font/Background Color Hex*, *Widget Background Hex*, *Widget Opacity*, *Widget Font Color Hex*, *Widget Size*, *Widget Size Scale %*), and **Adult Content & Language** from the `GitHub App Factory` dialog and relocated them into dedicated cards inside *Settings → Behavior*.
  - `GitHub App Factory` now contains only standalone APK build settings (`App Factory Prompt Mode`, GitHub repo/branch/workflow/token, workflow YAML export, detected bundle status, and build dispatch).
- **Fixed `Personality Preset` Chip Clipping (`MainActivity.kt`):**
  - Reflowed the 4 **Personality Preset** chips (`Assistant`, `Coach`, `Analyst`, `Casual`) from a single crowded row (which truncated to `Assis`, `Coac`, `Analy`, `Casu`) into a clean 2×2 grid with `softWrap = false`.
- **Build 147–149 Fixes Included:** Retains `import androidx.compose.ui.text.style.TextOverflow`, Settings → About diagnostics & signing SHA-256 copy, Upgrade Service URL quick-clear, persistent camera capture URI + cache cleanup, and History search clear + match counts.
- **Version Bump:** Incremented `versionCode = 150` and `versionName = "1.10.104"` while preserving `applicationId = "com.aetherai.app"`, `compileSdk = 35`, `targetSdk = 35`, and `minSdk = 26`.

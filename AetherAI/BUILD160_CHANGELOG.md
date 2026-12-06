# NOUS v1.10.114 — Build 160

## Summary of Changes
- **Fixed `RichMessageRenderer.kt` Table Border Color:** Replaced `NousPalette.GlassBorder` with `NousPalette.NeonViolet.copy(alpha = 0.55f)`.
- **Fixed `ImageGeneratorService.kt` String Escaping:** Escaped `\"` inside double-quoted `caption` strings across preview, Gemini, and OpenRouter image outcomes.
- **Version Bump:** Incremented `versionCode = 160` and `versionName = "1.10.114"`.

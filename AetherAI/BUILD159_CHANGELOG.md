# NOUS v1.10.113 — Build 159

## Summary of Changes
- **Nano Banana 2.1 & Gemini 3.1 Image Models (`ImageGeneratorService.kt`, `ProviderCatalog.kt`):**
  - Updated Gemini native image routing to use `gemini-nano-banana-2.1`, `gemini-3.1-flash-image`, and `gemini-3.1-flash-lite-image` (with `gemini-2.5-flash-image` fallback) and removed the retired Imagen 3 predict endpoint.
  - Added `deep-research-preview-04-2026` and `gemini-nano-banana-2.1` presets to `ProviderCatalog.kt`.
- **On-Device Deterministic Code, Math & Data Sandbox (`LocalCodeSandbox.kt`, `MainActivity.kt`):**
  - Added instant offline execution for `/calc` / `/eval` / `calculate ...` (scientific expressions), `/stats ...` (count, sum, mean, median, min/max, std dev rendered as a Markdown table), `/json ...` (validation & pretty-printing), and `/hash ...` (SHA-256, MD5, Base64).
- **Rich HTML Report Export (`ConversationExporter.kt`):**
  - Added `HTML Report (.html)` export option with dark theme styling, timestamps, and embedded generated/attached images.
- **Version Bump:** Incremented `versionCode = 159` and `versionName = "1.10.113"`.

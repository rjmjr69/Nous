# NOUS v1.10.107 — Build 153 Verification Report

- **Version:** `1.10.107` (`versionCode = 153`)
- **Package ID:** `com.aetherai.app` (`compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`)
- **Source & Logic Audit:**
  - Verified `ImageAspectPreset`, `ImageStylePreset`, `parseImageRequest`, and `generateImage(..., seedOverride)` in `ImageGeneratorService.kt`.
  - Verified `continuousVoiceMode`, `UtteranceProgressListener`, `stopSpeaking()`, `generateImageVariant()`, and `MessageBubble` wiring in `MainActivity.kt`.

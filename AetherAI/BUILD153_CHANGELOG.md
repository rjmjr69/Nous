# NOUS v1.10.107 — Build 153

## Summary of Changes
- **Hands-Free Voice Continuity & TTS Stop Controls (`MainActivity.kt`):**
  - Added `continuousVoiceMode` (persisted in `SharedPreferences`) with automatic hands-free dispatch on speech recognition results, automatic reading of completed assistant replies, and automatic re-listening via `UtteranceProgressListener.onDone("nous_reply")` until toggled off.
  - Added `stopSpeaking()` and sanitized Markdown/code blocks before `TextToSpeech.speak()` so long replies read naturally and stop cleanly on demand.
- **Image Generation Aspect Ratio, Style Presets & Variant Regeneration (`ImageGeneratorService.kt`, `MainActivity.kt`):**
  - Added `ImageAspectPreset` (`1:1`, `9:16`, `16:9`) and `ImageStylePreset` (`Natural`, `Photoreal`, `Digital Art`, `Cinematic`, `Logo / Emblem`) plus inline prompt token parsing (`--ar`, `landscape`, `portrait`, `--style ...`).
  - Forwarded aspect ratio and style parameters to Pollinations Flux, Google Imagen 3, and OpenAI DALL-E 3, persisted defaults in `SharedPreferences`, added selector chips in the attachment panel, and added a **New Variant** action on generated image messages using fresh random seeds.
- **Version Bump:** Incremented `versionCode = 153` and `versionName = "1.10.107"` while keeping `applicationId = "com.aetherai.app"`, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, and signing config unchanged.

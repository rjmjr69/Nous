# NOUS v1.10.128 — Build 174

## Summary of Changes
- **Australian English (`en-AU`) Default Voice Profile (`NousAssistantPersona.kt`, `MainActivity.kt`):**
  - Set `Australian (Default)` (`en-AU`) as the default voice profile and added `Australian Deep` (`en-AU`) alongside US and UK voice profiles.
  - Updated `applyTtsVoiceProfile(...)` to set the Android `TextToSpeech` locale (`Locale.forLanguageTag("en-AU")`), select an installed offline/online `en-AU` system voice when available (falling back cleanly to English if the device has not downloaded the Australian TTS pack yet), and apply pitch/rate tuning.
- **Unit Tests (`NousAssistantPersonaTest.kt`):** Verified `au_natural` (`en-AU`) as the default profile.
- **Version Bump:** Incremented `versionCode = 174` and `versionName = "1.10.128"`.

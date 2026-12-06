# NOUS v1.10.127 — Build 173

## Summary of Changes
- **Custom Assistant Name, Voice Profiles & Wake-Phrase Normalization (`NousAssistantPersona.kt`, `MainActivity.kt`):**
  - Added customizable assistant naming (defaulting to `NOUS`), 4 selectable voice profiles (`Deep Baritone`, `Natural Alto`, `Bright Soprano`, `Calm Brisk`) with live spoken voice preview, and wake-phrase stripping so utterances like `"Nous, can you call my mom?"` cleanly route `"can you call my mom?"` to the phone & assistant router.
  - Added an optional **Direct Call Without Prompt** toggle in Settings alongside the existing confirmation dialog so matched contacts can be dialed immediately when `CALL_PHONE` permission is granted (or fall back to the dialer).
- **Unit Tests (`NousAssistantPersonaTest.kt`):** Added JUnit coverage for wake-phrase normalization and voice profile lookup.
- **Version Bump:** Incremented `versionCode = 173` and `versionName = "1.10.127"`.

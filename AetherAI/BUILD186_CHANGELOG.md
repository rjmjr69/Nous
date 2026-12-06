# NOUS Build 186 — Provider execution evidence and chat-only text zoom

- Record actual provider/model attempts, skipped routes, success, typed failure, HTTP status, and fallback reason inside the streaming router.
- Show actual attempt history separately from planned route order; provider/model badge identifies the adapter that returned the answer.
- Add a multi-provider regression test covering two Gemini model failures followed by Pollinations success.
- Add pinch-to-zoom for conversation text only (80%–240%); double-tap in the conversation window resets to 100%.
- Preserve one-finger scrolling and leave composer, navigation, buttons, and app-wide text unchanged.
- No new runtime dependencies. Version 1.10.140 (versionCode 186).

# NOUS v1.10.122 — Build 168

## Summary of Changes
- **Pollinations now needs a free key:** Pollinations stopped serving anonymous requests (HTTP 401 "A valid API key is required"). It is now marked as key-required in `ProviderCatalog.kt`, so the Settings key box is no longer "optional" and a missing key shows a clear "Add your Pollinations API key in Settings" message instead of a raw server error. Setup text in `ProviderAccountLinker.kt` and its unit test updated.
- **"Look at that picture" now works:** follow-up questions such as "does that picture show a horse?" now attach the most recent image in the chat (including images NOUS generated) to the message. Previously only photos you attached yourself were sent to the AI.
- **Honest image-generation failure:** when no image engine succeeds, the placeholder card and caption now say plainly that no real image was generated and what to do (add a free Pollinations or Gemini key).
- **Version Bump:** `versionCode = 168`, `versionName = "1.10.122"`.
- **Note:** this build was edited and checked statically only; run the GitHub Actions build to confirm it compiles.

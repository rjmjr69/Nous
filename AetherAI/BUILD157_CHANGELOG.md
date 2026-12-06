# NOUS v1.10.111 — Build 157

## Summary of Changes
- **Fixed `Unable to resolve host "text.pollinations.ai"` & `image.pollinations.ai` DNS Errors (`ProviderCatalog.kt`, `OpenAiCompatibleProvider.kt`, `ImageGeneratorService.kt`):**
  - Replaced the retired `text.pollinations.ai` and `image.pollinations.ai` hostnames with the active `https://gen.pollinations.ai/v1/chat/completions` and `https://gen.pollinations.ai/image/...` endpoints so Android no longer hits `UnknownHostException`.
- **Authenticated Key Priority & Auto-Provider Selection (`ImageGeneratorService.kt`, `MainActivity.kt`):**
  - When a Gemini, OpenRouter, or OpenAI key is saved in Key Vault / Settings, NOUS now automatically uses your authenticated key first for both chat and image generation instead of hitting unauthenticated Pollinations endpoints.
- **Upgraded Local Preview Canvas (`ImageGeneratorService.kt`):**
  - Replaced the plain black fallback text card with a layered scenic gradient preview card when offline or when no cloud image key is configured yet.
- **Version Bump:** Incremented `versionCode = 157` and `versionName = "1.10.111"`.

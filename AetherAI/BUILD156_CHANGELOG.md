# NOUS v1.10.110 — Build 156

## Summary of Changes
- **Natural-Language Image Generation Trigger Fix (`ImageGeneratorService.kt`):**
  - Expanded `extractImagePrompt(...)` so natural requests like `"make me an image of..."`, `"make me a picture of..."`, `"can you create an image..."`, `"please generate an image..."`, `"illustrate..."`, `"sketch..."`, and `"/imagine ..."` always route directly to NOUS's local image pipeline instead of falling through to a text-only LLM reply.
- **Gemini Native Image & OpenRouter Image Routing (`ImageGeneratorService.kt`):**
  - Added direct support for `gemini-2.5-flash-image` and `gemini-2.0-flash-exp-image-generation` (`generateContent` with `responseModalities = ["TEXT", "IMAGE"]`) using your standard Gemini API key, plus OpenRouter image generation (`google/gemini-2.5-flash-image-preview`), alongside Imagen 3, OpenAI DALL-E 3, and Pollinations Flux fallback.
  - Prioritizes authenticated Gemini / OpenRouter / OpenAI keys before unauthenticated public Pollinations endpoints so image generation succeeds reliably.
- **Quick `+ Create Image` Chip (`MainActivity.kt`):**
  - Added a `Create Image` chip inside the `+` Attachments bar that inserts `/imagine ` and focuses the composer.
- **Version Bump:** Incremented `versionCode = 156` and `versionName = "1.10.110"`.

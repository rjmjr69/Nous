# NOUS Build 180 — Image Generation Repair

- Recognize natural-language image requests such as “generate a horse on a cow”.
- Preserve explicit image/drawing commands and avoid routing common writing requests to image generation.
- Use authenticated free Pollinations Flux image generation only; never automatically invoke paid image providers.
- Require a connected Pollinations key and report actionable authentication, quota, and upstream errors.
- Remove synthetic placeholder-card fallback so failed requests are reported honestly.
- Add image-intent regression tests.

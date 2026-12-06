# NOUS v1.10.112 — Build 158

## Summary of Changes
- **Multi-Image Batch Generation (up to 10 images per turn) & Image Editing Context (`ImageGeneratorService.kt`, `MainActivity.kt`):**
  - Added `extractImageCount(...)` and `generateImages(...)` supporting batch requests like `"generate 3 images of..."` (1–10 images per turn with distinct seeds) as well as passing reference images when editing or refining an existing image.
- **Markdown Tables & Blockquotes (`RichMessageRenderer.kt`):**
  - Added rendering support for Markdown tables (`| col | col |`) and blockquotes (`> ...`) alongside code blocks, inline images, citations, and links.
- **Version Bump:** Incremented `versionCode = 158` and `versionName = "1.10.112"`.

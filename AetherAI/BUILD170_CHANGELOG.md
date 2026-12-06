# NOUS v1.10.124 — Build 170

## Summary of Changes
- **Interactive Live WebView Canvas (`CodeCanvasExporter.kt`, `RichMessageRenderer.kt`, `MainActivity.kt`):**
  - Fenced code blocks containing HTML, CSS, JavaScript, SVG, or XML now display a **Preview** button in the code header bar.
  - Tapping **Preview** opens a full-screen sandboxed **NOUS Live Canvas** WebView (`allowFileAccess = false`, `allowContentAccess = false`, isolated `https://nous.local/` origin) that renders live web pages, SVG graphics, CSS layouts, and JS console output directly inside the app.
- **One-Tap Code & Data File Export (`Save` / `Export`):**
  - Added a **Save** button to every fenced code block (and **Export** inside the Canvas modal) that writes the snippet to `cacheDir/exports/nous_canvas_<timestamp>.<ext>` with accurate language extensions (`.html`, `.py`, `.kt`, `.js`, `.json`, `.csv`, `.md`, `.sql`, `.sh`, `.txt`) and shares/saves it via `FileProvider`.
  - Wired the existing **Prompt** code-block action directly into `MessageBubble` so tapping **Prompt** loads the snippet into the composer for quick iteration.
- **Unit Tests (`CodeCanvasExporterTest.kt`):** Added JUnit tests covering previewable snippet detection, language-to-extension/MIME mapping, and HTML fragment wrapping.
- **Version Bump:** Incremented `versionCode = 170` and `versionName = "1.10.124"`.

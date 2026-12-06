# NOUS v1.10.116 — Build 162

## Summary of Changes
- **Multi-Angle Deep Web Research Mode (`WebSearchHelper.kt`, `MainActivity.kt`):**
  - Added `WebSearchHelper.lookupDeepResearch(...)` triggered by `/research <topic>` or `deep research <topic>`, running parallel sub-queries across overview, latest updates, and key facts/comparisons, deduplicating up to 8 citations, and enforcing cited synthesis.
- **Prompt & Command Template Library (`PromptTemplateLibrary.kt`, `MainActivity.kt`):**
  - Added built-in starter templates (Deep Web Research, Generate Image, 3 Image Variations, Debug & Optimize Code, Practice Quiz, Structured Action Plan, Math & Stats Sandbox) accessible via `/templates` and the composer `+` quick-action bar (`Deep Research` & `Templates` chips).
- **Version Bump:** Incremented `versionCode = 162` and `versionName = "1.10.116"`.

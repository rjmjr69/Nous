# NOUS v1.10.126 — Build 172

## Summary of Changes
- **Persistent Cross-Chat Memory & User Profile Rules (`NousMemoryStore.kt`, `MainActivity.kt`):**
  - Added a local persistent memory store (`nous_persistent_memory` SharedPreferences) with toggleable enable/disable state, automatic deduplication, category classification (`Preference`, `Project`, `Profile`, `General`), and up to 60 stored facts.
  - Added natural-language auto-capture in chat: typing `"Remember that ..."` or `"Save to memory: ..."` automatically saves the fact into persistent memory.
  - Injected active persistent memory facts into the system prompt across all routing modes (`Auto`, `Free-Only`, `Speed`, `Reasoning`) while preserving Custom Instructions and personality presets.
  - Added a **Persistent Cross-Chat Memory** management card inside **Settings** right below Custom Instructions so you can view, add, remove, or clear stored facts at any time.
- **Unit Tests (`NousMemoryStoreTest.kt`):** Added JUnit coverage for natural-language memory extraction, category classification, JSON serialization, and system-prompt block generation.
- **Version Bump:** Incremented `versionCode = 172` and `versionName = "1.10.126"`.

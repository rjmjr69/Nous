# NOUS Build 185 — Adaptive Interface Intelligence

- Adds private on-device usage learning for messages, voice, tools, attachments, and image generation.
- Supplies only aggregate counts (never message contents or raw interaction history) to the assistant as context.
- Automatically reprioritizes welcome-screen quick actions from repeated use.
- Shows an adaptive interface insight after sufficient evidence.
- Centers the empty-chat “How can I help?” headline; actual messages.isEmpty() remains the visibility condition.
- Corrects Build184 diagnostic wording: planned route order is not actual attempt history.
- Adds deterministic action-scoring unit tests; no new runtime dependencies.
- Version 1.10.139 (versionCode 185).

# NOUS Build382 — Keyless-first chat and setup recovery

- Version: `1.10.328`
- Version code: `382`
- Branch: `feature/gui-redesign-20261217`
- Purpose: restore the Android-managed Gemini Nano keyless route and local-model setup recovery without replacing the Build381 Adaptive Flow GUI or Copy Chat provenance work.

## Functional changes

- Restored the `gemini_nano` provider entry and Android-managed Gemini Nano implementation using ML Kit GenAI Prompt. It uses Android AICore; NOUS does not bundle or download Gemini Nano weights and does not require a cloud API key for this provider.
- Restored keyless-first startup resolution. A fresh install defaults to `gemini_nano`; a saved cloud provider with a missing key returns to the keyless route rather than silently selecting a different cloud provider. A saved local-device route falls back to Gemini Nano when the LiteRT-LM runtime is unavailable.
- Restored a one-time first-run setup offer in Full when no imported local model exists. The owner can import a model, inspect the device guide, or dismiss the prompt. No picker, download, or storage write starts automatically.
- Reconnected the chat failure handler to `KeylessSetupPromptPolicy`. When Gemini Nano is unsupported, or an imported local model is missing in Full, NOUS can offer the local-model setup dialog once.
- Restored bounded Gemini Nano conversation request construction: native user/model turns, separate system instruction, bounded history/output, and exclusion of tool transcript messages.
- Added startup-selection, request-policy and setup-prompt regression tests.
- Preserved Build381 GUI, route diagnostics, copyable provenance, Free Only safeguards and fallback-disabled provider isolation.
- Corrected a failing Free Only test: Groq static presets cannot be treated as free without account-level billing verification. The policy remains fail-closed.

## Safety and behavior boundaries

- Gemini Nano availability is determined by Android AICore at request time; not every device/OS/account supports it.
- LiteRT-LM local model import remains an explicit owner action. No silent large model download is performed.
- Free Only never interprets a configured API key as proof that a provider account is free.
- This is a candidate build until exact-head Full/Lite tests, lint, APK assembly, process-death/no-replay, docs hygiene and continuity pass. Physical-device question-answering and visual acceptance remain separate owner/device checks.

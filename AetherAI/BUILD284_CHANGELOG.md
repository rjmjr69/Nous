# Build284 — OpenRouter model capability cards

Target: versionCode 284 / versionName 1.10.247.

## Changes
- Model Manager now shows capability labels from the fresh OpenRouter model catalog: Vision, Audio, Video, Tools, context length and maximum output tokens.
- The selected model card displays verified input and output modalities.
- Model dropdown entries show compact capability summaries to make model selection more informed.
- Stale or missing catalog metadata is explicitly labeled unavailable; NOUS does not infer image/audio/video/tool capability from model names.
- Token counts use binary units (e.g. 131,072 tokens displays as 128K).

## Safety
- Capability labels are informational and do not authorize paid API use.
- Existing free-only and paid-authorization gates remain unchanged.
- Capability metadata is displayed only when the catalog is fresh.

## Acceptance
- Full/Lite tests, Lint and APK assembly: pending workflow #1242/#1243.
- Manual checks: small-screen dropdown clipping, long model IDs, stale catalog warning, custom model IDs and accessibility labels.

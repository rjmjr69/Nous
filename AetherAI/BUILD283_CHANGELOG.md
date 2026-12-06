# Build283 — OpenRouter capability intelligence

Target: versionCode 283 / versionName 1.10.243.

## Changes
- Extend the verified OpenRouter model catalog with input and output modalities, context length, maximum completion tokens and explicit model-ID-derived `:free` variant identity.
- Persist/restore capability metadata with the existing catalog snapshot.
- Add fail-closed accessors that return no capability or context claim when the catalog is stale.
- Preserve existing pricing, image-input and function-tool capability detection.
- Do not infer paid eligibility from model names; no paid route may execute without explicit owner authorization.

## Research basis
- OpenRouter Models API: https://openrouter.ai/docs/api/api-reference/models/get-models
- OpenRouter model catalog returns architecture input/output modalities, context length and top-provider maximum completion tokens.

## Acceptance
- Full/Lite unit tests, Android Lint and APK assembly: pending workflow #1200.
- Follow-up: use the capability metadata in model-picker filtering and image/audio/video task routing only after tests establish each request-format contract.

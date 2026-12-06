# Build285 — Signal Loom + OpenRouter Model Manager

Target: versionCode 285 / versionName 1.10.251.

## Integrated changes
- Build282 compact navigation: Chat, Tasks, Research and Tools remain primary; Explore and History remain available in More; adaptive rail/drawer still exposes all six.
- Build283 OpenRouter catalog intelligence: verified input/output modalities, context length, max completion tokens, image/tool support, pricing and :free variant identity.
- Build284 Model Manager capability cards: selected-model and dropdown entries show Vision, Audio, Video, Tools, context and max-output labels derived only from a fresh catalog.
- Stale catalog metadata is explicitly unavailable; no capability is inferred from model names.
- Paid API authorization and budget gates are unchanged.

## Acceptance
- Full/Lite unit tests, Lint and APK assembly: pending Build285 workflow.
- Manual: small-screen navigation and dropdown, Explore/History via More, stale-catalog warning, long model IDs, and accessibility.

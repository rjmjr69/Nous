# NOUS keyless AI bootstrap and Kotlin modernization

**Status:** implementation started on the unified capability branch; exact-head Android validation pending.
**Owner outcome:** install NOUS, open it, grant only the Android permissions needed for chosen capabilities, and start using it without manually provisioning AI API keys.

## Product contract

- API keys, provider URLs, model IDs, billing portals and developer accounts are not first-run requirements.
- Built-in Android and app-local capabilities are discoverable automatically and are preferred when eligible.
- A capability's presence never proves runtime availability, authorization, free-tier eligibility or safe data handling.
- Remote services requiring credentials are optional integrations. NOUS must not hide credential requirements or silently use paid routes.
- No credentials are embedded in the APK. A public client configuration is not a secret and does not replace backend authorization.
- The app must explain capability gaps plainly and continue with another eligible route when possible.

## Keyless Android inference

### ML Kit GenAI Prompt API / Gemini Nano

The production Prompt API is `com.google.mlkit:genai-prompt:1.0.0`. It calls Gemini Nano through Android AICore, with no user API key and no model weights bundled in NOUS. It supports custom text generation, streaming, system instructions, multi-turn context and multimodal prompts on supported devices.

Implementation started in `GeminiNanoProvider.kt`:
- Implements the existing `AiProvider` contract.
- Has no API-key requirement or cloud endpoint.
- Checks AICore feature status before inference.
- Does not automatically download a system model or silently consume mobile data.
- Bounds prompt history and excludes stale provider/tool protocol messages.
- Emits cumulative streaming text through the existing router.
- Reports unsupported, downloadable, downloading and inference-failure states explicitly.

The provider is added to the built-in provider catalog and the unified capability catalog as a local, free, built-in capability. Runtime availability remains device-specific; metadata alone never marks it ready.

### Device support limitation

The current official direct-model-access support list includes selected Pixel, Samsung, Honor, Motorola, OnePlus, OPPO, Xiaomi and other devices. It does **not** list the Galaxy S23 Ultra. The app must call AICore's runtime status API; do not infer support from Samsung branding, Android version or chipset.

The current user's Galaxy S23 Ultra therefore cannot be assumed to use this route. It remains a keyless option for supported newer devices, not a universal fallback.

### AICore behavior and privacy

- AICore manages model availability and downloads outside the APK.
- Initial setup may require network connectivity and time for Android system services to finish preparing the model.
- The API is intended for foreground, interactive requests; background assistant loops must not invoke it.
- AICore applies per-app inference quotas and device/battery constraints.
- The bootloader must be locked for supported operation.
- The model's limited context/output and device support make this a local-first route, not a replacement for every cloud model.

## Optional local starter model — Qwen3 0.6B INT4

Build380 adds an optional owner-confirmed download of the Qwen3 0.6B INT4 NO-THINK LiteRT-LM artifact. The exact file is 347,251,840 bytes and the upstream SHA-256 is pinned. It is distributed separately from the APK, stored in app-private storage, and rejected if size or digest verification fails. The user can cancel the download; cancellation disconnects the active HTTP connection and deletes the partial file.

The model card describes an embedded KV-cache limit of 1,280 tokens. The Full-flavor engine therefore selects a 1,280-token limit for this artifact instead of its generic 2,048-token context setting. LiteRT-LM model load, generation quality, memory and thermals still require physical-device validation. This is a small local Q&A option, not a universal replacement for larger reasoning models. Lite excludes the native LiteRT-LM runtime.

## Keyless interoperability options

| Option | User setup | Availability | NOUS decision |
|---|---|---|---|
| Gemini Nano via AICore | No API key; Android may prepare its model | Supported device/system image only | Implement as a local route |
| Existing LiteRT-LM local runtime | No API key, but currently requires model import | Device storage/RAM dependent | Keep optional; investigate system-managed model distribution |
| Android AppFunctions | Android role/privilege and publisher/Connected Apps gates | Android 16+; external calls require privileged permission or Connected Apps publishing | Expose NOUS functions; do not assume cross-app invocation |
| MCP / A2A | Endpoint approval and service-specific auth | Owner-connected services | Optional integration, never default trust |
| Hosted inference relay | No user key if NOUS operates the service | Requires NOUS operator infrastructure, cost controls, abuse controls and privacy policy | Research separately; do not embed a shared provider secret in the APK |
| Direct public cloud APIs | Usually user key or supported OAuth | Provider-specific | Advanced opt-in only |

## Important AppFunctions boundary

NOUS can expose its own app functions for approved system agents. That does not grant NOUS the privileged `EXECUTE_APP_FUNCTIONS` permission to discover and call arbitrary functions in other apps. Google's Connected Apps developer preview requires publisher registration, app submission and tester enrollment before Gemini can use the integration. Treat this as a platform capability, not an automatic bridge to every installed app.

## Kotlin modernization

Repository baseline on the active implementation branch:
- Kotlin Compose Gradle plugin: 2.4.21
- Android Gradle Plugin: 9.1.1
- Gradle wrapper: 9.3.1
- KSP: 2.3.15
- Java runtime/toolchain: 17

Kotlin 2.5.0 is the latest stable release (December 2, 2026). Its documented fully supported matrix is Gradle 8.14–9.8.1 and AGP 8.8.2–9.4.1. The repository's Gradle 9.3.1 and AGP 9.1.1 fit those ranges. Kotlin 2.5.0 also requires the compiler to run on JDK 17 or later; CI already uses JDK 21.

Do not combine a Kotlin compiler upgrade with the initial Gemini Nano integration. First get the new provider and unified catalog green on the existing compiler. Then test Kotlin 2.5.0 on an isolated modernization commit, including KSP, Compose compiler plugin, AGP 9.1.1, R8, Full/Lite unit tests, lint, APK size budgets and process-death tests. Check KSP 2.3.15 compatibility independently before changing it. Do not add Kotlin's optional ecosystem settings plugin; it is unrelated to the Android app's immediate needs.

## Next engineering steps

1. Finish exact-head Full/Lite compile, tests, lint, R8 and APK assembly for the keyless provider.
2. Add runtime capability status to the minimal first-run/diagnostics surface: Ready, preparing system model, unsupported device or temporarily unavailable.
3. Add an explicit, data-aware action to request AICore model preparation when status is DOWNLOADABLE; never trigger a large download silently.
4. Confirm the S23 Ultra status on the physical device. Do not claim keyless Gemini Nano availability until the runtime probe returns AVAILABLE.
5. Investigate a secure operator-hosted inference relay as the cross-device cloud option. Require per-install identity, attestation/rate limits, quotas, abuse controls, encrypted transport, server-side provider secrets and transparent cost/privacy disclosure.
6. Keep FunctionGemma as an optional tool-router experiment only; it is not a general chat model and must not require manual model import for the default experience.
7. Evaluate Kotlin 2.5.0 separately after the provider integration is stable.

## References

- Kotlin 2.5.0 release and compatibility: https://kotlinlang.org/docs/whatsnew25.html and https://kotlinlang.org/docs/gradle-configure-project.html
- ML Kit Prompt API: https://developers.google.com/ml-kit/genai/prompt/android
- Prompt API setup and streaming: https://developers.google.com/ml-kit/genai/prompt/android/get-started
- Official supported-device list and quota behavior: https://developers.google.com/ml-kit/genai/
- Android AICore and Gemini Nano: https://developer.android.com/ai/gemini-nano/
- Android AppFunctions and Connected Apps: https://developer.android.com/ai/appfunctions


## Cross-device keyless cloud fallback research — 2026-12-16

### Firebase AI Logic (recommended candidate; not yet configured)

Firebase AI Logic is the strongest documented option found for a keyless-to-the-owner hosted Gemini route on devices that cannot run Gemini Nano. The Android SDK is com.google.firebase:firebase-ai (18.3.0 in the current Firebase BoM 35.3.0 line). The Kotlin client initializes a model through Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(...).

Important distinction: Firebase AI Logic removes the need for each NOUS user to supply a Gemini API key. It does not mean there is no project configuration or service identity. A project owner must register the Android app in a Firebase project, add the Firebase client configuration, enable the AI Logic API, and configure App Check. The Firebase API key in the client config is Firebase project configuration, not a Gemini Developer API key. Gemini authorization is mediated by Google's managed proxy.

Security and cost gates:
- App Check must be configured and verified before production rollout. Use Play Integrity (or an appropriate supported attestation provider) in production. Debug App Check tokens are development-only and must never ship.
- Enforce per-install/user quotas, request-size limits, abuse controls and server-side monitoring. App Check is an abuse-resistance layer, not owner identity or billing permission.
- Firebase AI Logic service access may be free, but Gemini model inference is subject to model-specific quota and billing. The Gemini Developer API Spark free tier has limits; moving the project to Blaze can make Gemini usage billable. No paid tier or billing-enabled path may be activated without explicit owner authorization and hard budget controls.
- Remote prompts leave the device. Before sending personal context, files, images, or other owner data, the user must see the destination/data class and approve the route. Default requests should send only the minimum prompt needed.
- Firebase project configuration is developer-side one-time setup; do not ask every end user to paste an API key. The current repository has no Firebase project configuration or App Check setup, so this provider cannot be honestly enabled or validated yet.

### Recommended NOUS routing architecture

1. Built-in deterministic capabilities first for tasks that do not need generative inference.
2. Android AICore / Gemini Nano when the runtime probe reports AVAILABLE; local processing, no user key.
3. Firebase AI Logic as a possible hosted fallback only after project/App Check setup, Free Only enforcement, owner privacy consent and quotas are implemented.
4. Owner-connected providers/services as explicit optional integrations.
5. Paid/metered inference remains disabled unless the owner approves the specific service and cost.

Do not embed a shared Gemini/OpenRouter key in the APK, ship a developer App Check token, or create a hidden proxy account. These would merely move the credential problem into a less transparent and less secure place.

### Implementation status

Firebase AI Logic is research-only. There is no google-services.json, Firebase initialization, firebase-ai dependency, App Check provider, Firebase project ID or verified backend configuration in the active branch. Do not add placeholder project IDs or pretend the integration works. Next implementation gate is to obtain the owner-approved Firebase project/app configuration and configure App Check; until then, continue with the local AICore route and keep ordinary built-in app capabilities usable without AI credentials.

### References
- Firebase AI Logic architecture and managed proxy: https://firebase.google.com/docs/ai-logic
- Android setup and Kotlin client initialization: https://firebase.google.com/docs/ai-logic/get-started?api=dev
- Firebase AI Logic FAQ and API-key handling: https://firebase.google.com/docs/ai-logic/faq
- Firebase AI Logic pricing and Gemini Developer API quotas: https://firebase.google.com/docs/ai-logic/pricing
- Firebase App Check: https://firebase.google.com/docs/app-check
- Firebase Android BoM and library versions: https://firebase.google.com/support/release-notes/android


## Zero-key local-model delivery research — Google Play AI packs (2026-12-17)

The existing LiteRT-LM integration already provides a local inference engine in the Full flavor, but its current user path requires importing a .litertlm model manually. This is a major first-run friction point. Google Play's beta **Play for On-device AI** is a promising distribution path for the eventual Play release:

- Model weights are distributed as AI packs separately from the base application binary. The base APK stays small; models can be install-time, fast-follow or on-demand.
- Play provides hosting, delivery, updates and device targeting at no additional delivery charge. AI packs can be targeted to device model/RAM tiers.
- LiteRT-LM documentation states that model files are commonly hundreds of MB or larger and that Play AI packs can be up to 1.5 GB compressed.
- On-demand delivery can show download size/progress, Wi-Fi/cellular waiting states and explicit cellular consent for large packs. The user should see model name, exact download size, storage/RAM estimate and data-use consent before starting.
- AI packs contain model assets only; Kotlin/native runtime libraries remain in the app or feature modules. LiteRT-LM receives the resolved model file path from AiPackManager after the pack reaches COMPLETED.

**Important limitation:** AI packs are a Google Play App Bundle delivery feature, not a generic direct-APK or GitHub-download feature. A sideloaded app can receive REQUIRES_USER_CONFIRMATION; the Play documentation says accepting this may trigger an app update, after which the pack must be requested again. Therefore this cannot solve the immediate GitHub APK testing path by itself.

### Recommended staged delivery

1. Keep the base APK lean and do not bundle hundreds of MB of model weights.
2. For a Play release, add an on-demand AI pack for a compact, license-cleared model and use Play device targeting for compatible hardware/RAM tiers.
3. For sideloaded/GitHub test APKs, keep the existing import path until a separately hosted, cryptographically verified model-download service is implemented. Any in-app download must show the source, license, SHA-256, size, storage/RAM preflight and explicit owner consent; do not silently scan or copy external files.
4. Retain Gemini Nano/AICore as the zero-model-download local route where runtime status is AVAILABLE.
5. On devices without AICore, show the owner a simple readiness choice: use a compatible optional local model, or enable a disclosed remote fallback once a project-backed keyless service is configured. Never show a false READY state when no model is installed.

### Current NOUS implementation gap

- Full flavor contains LiteRT-LM runtime; Lite flavor does not expose the same local engine.
- LocalDeviceProvider currently requires an imported .litertlm file and its auto-detection only links already approved internal files; external Downloads discovery is metadata-only and opt-in.
- No AI pack module, Play AI Delivery Library integration, or trusted hosted model manifest/download path exists in this branch.
- Do not claim Galaxy S23 Ultra local-model compatibility until the exact model, Snapdragon backend, RAM preflight and actual device test pass.

### References
- Google Play for On-device AI: https://developer.android.com/google/play/on-device-ai
- LiteRT-LM Android guide and model delivery notes: https://developers.google.com/edge/litert-lm/android
- LiteRT-LM Kotlin API guide: https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md
- LiteRT model and runtime overview: https://developers.google.com/edge/litert


## SM8550 / Snapdragon 8 Gen 2 local-model path

Google's LiteRT-LM Android NPU guide lists a Gemma 3 1B quantized model for Qualcomm SM8550 / Snapdragon 8 Gen 2: approximately 657 MB with a 1,280-token context. The same official model family has a generic CPU/GPU LiteRT-LM file around 584 MB. The Hugging Face repository is gated by Gemma terms and requires a Hugging Face account plus one-time licence acceptance. This is not a Gemini API key and NOUS should never ask the user to paste a provider token.

**Current implementation reality:** Full flavor has LiteRT-LM and manual .litertlm import, but the app Gradle dependencies do not include the matching Qualcomm QAIRT/QNN runtime or LiteRT Qualcomm dispatch libraries. LocalEngineHolder can attempt an NPU backend and fall back, but that is not proof that the NPU backend is installed, compatible or correct. Do not claim SM8550 NPU acceleration until the exact LiteRT-LM, dispatch, QAIRT/QNN versions, model file and actual-device output are validated. The generic CPU/GPU model is the safer immediate test path.

The unified provider catalog accepts host-supplied exact configured model IDs and a per-model runtime readiness callback. Unconfigured presets remain NEEDS_MODULE; a configured local model does not make every sibling preset READY. Custom configured model IDs outside the preset list are included as separate descriptors. The current local-model catalog is not yet aligned with this source: its Gemma 3 1B size estimate is stale, and the 8-GB recommendation threshold currently selects a larger Gemma 4 E2B model. The next implementation milestone must correct the file name/size, recommend the 1B model for 6–9 GB devices, reserve E2B for higher-memory devices, and provide an in-app browser handoff to the official model page. After browser download, NOUS must still require the owner to select/import the file and confirm the internal copy. No token scraping, license bypass, silent download or automatic external-file import.

### Device-specific references
- LiteRT-LM Android/NPU model compatibility and SM8550 table: https://developers.google.com/edge/litert-lm/android
- Official gated Gemma 3 1B LiteRT-LM repository and files: https://huggingface.co/litert-community/Gemma3-1B-IT
- Google Play AI packs for a future Play Store release: https://developer.android.com/google/play/on-device-ai

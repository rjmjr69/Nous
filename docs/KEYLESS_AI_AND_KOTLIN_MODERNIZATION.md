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

Do not combine a Kotlin compiler upgrade with the initial Gemini Nano integration. First get the new provider and unified catalog green on the existing compiler. Then test Kotlin 2.5.0 on an isolated modernization commit, including KSP, Compose compiler plugin, AGP 9.1.1, R8, Full/Lite unit tests, lint, APK size budgets and process-death tests. The official KSP quickstart now demonstrates Kotlin 2.5.0 with KSP 2.3.15, so KSP 2.3.15 is a supported starting point for the isolated upgrade. Still validate the AppFunctions processor's generated sources and Full/Lite builds; processor-specific compatibility is a separate test from KSP's Kotlin compatibility. Do not add Kotlin's optional ecosystem settings plugin; it is unrelated to the Android app's immediate needs.

## Next engineering steps

1. Finish exact-head Full/Lite compile, tests, lint, R8 and APK assembly for the keyless provider.
2. Add runtime capability status to the minimal first-run/diagnostics surface: Ready, preparing system model, unsupported device or temporarily unavailable.
3. Add an explicit, data-aware action to request AICore model preparation when status is DOWNLOADABLE; never trigger a large download silently.
4. Confirm the S23 Ultra status on the physical device. Do not claim keyless Gemini Nano availability until the runtime probe returns AVAILABLE.
5. Investigate a secure operator-hosted inference relay as the cross-device cloud option. Require per-install identity, attestation/rate limits, quotas, abuse controls, encrypted transport, server-side provider secrets and transparent cost/privacy disclosure.
6. Keep FunctionGemma as an optional tool-router experiment only; it is not a general chat model and must not require manual model import for the default experience.
7. Evaluate Kotlin 2.5.0 separately after the provider integration is stable.


## New Android on-device AI options — 2026-12-17

### ML Kit GenAI Decisions API (Alpha; research candidate only)

Google published the GenAI Decisions API (com.google.mlkit:genai-decision:1.0.0-alpha1) on December 8. It exposes typed Boolean, Choice (2–26 options) and Score (2–10 levels) decisions with calibrated probabilities and confidence, using a single prefill pass rather than free-form token generation. Multiple questions can share one state pass. The API is Kotlin-first and accepts text and image state.

**Potential NOUS use:** fast intent classification, capability-category routing, deciding whether a short request can be handled by a deterministic built-in function, and deciding whether an uncertain request should be clarified or escalated to a stronger model. A confidence threshold can prevent low-confidence routing.

**Hard boundaries:** the API is Alpha, has no SLA, and the current supported-device requirement is Gemini Nano 4. It must runtime-check availability. A model decision is only a suggestion: it must never grant permissions, approve a task, choose a paid route, bypass capability policy, or execute a tool. The existing owner authorization, approval, provenance and host execution gates remain authoritative. Do not add the dependency to the production app until the Android-managed Prompt API integration is stable and a supported physical device is available for measurement.

### LiteRT runtime through Google Play services

The current Android developer guidance also offers a LiteRT CompiledModel runtime delivered by Google Play services. CPU/GPU runtime and accelerator binaries are not bundled in the APK; Google's published estimate is up to about 8 MB saved compared with bundling the LiteRT runtime and GPU accelerator. The Google Play services runtime is updated independently of NOUS releases. NPU acceleration remains available in standalone LiteRT; the Play-services NPU path is described as forthcoming.

This is a promising route for compact non-LLM models such as embeddings, classifiers and other structured local features. It is not a drop-in replacement for LiteRT-LM's Kotlin LLM runtime, and it does not automatically provide the same NPU path. Evaluate only against a concrete model/use case and benchmark CPU/GPU latency, memory, thermal behavior, API availability and APK delta. Keep the existing Full-only LiteRT-LM dependency until a tested replacement exists.

### Model delivery decision

For a future Google Play release, prefer Play for On-device AI packs for large .litertlm weights. The base app stays lean; the pack can be delivered install-time, fast-follow or on-demand and targeted to device classes. The LiteRT-LM documentation describes up to 1.5 GB compressed per AI pack. On-demand delivery can surface size/progress and connectivity consent. This is the preferred low-friction path for Play installs once the owner has configured the Play Console App Bundle and AI pack modules.

For direct GitHub APK/sideload distribution, Play AI packs are not a general download mechanism. Keep the explicit, cancellable, checksum-verified external model download/import route as a separate sideload fallback. Never bundle the 347 MB or multi-GB weights inside the base APK.

### LiteRT-LM upstream release clarification

Upstream LiteRT-LM v0.20.2 was released December 9, 2026. Its release notes describe a patch for OSS Bazel source builds and Apple Silicon Metal GPU execution; the release page states the Android x86_64 CLI prebuilt is included, while Swift XCFrameworks and C API archives remain at v0.20.1. The current Android Maven dependency in NOUS is 0.20.1. Do not change it to 0.20.2 until the Android Maven artifact is published, its POM/transitives are verified, and Full/Lite plus physical-device tests pass.

### Kotlin / KSP / AGP modernization — updated 2026-12-17

Kotlin 2.5.0 is stable (December 2). The current repository baseline is Kotlin/KGP 2.4.21, Compose compiler plugin 2.4.21, KSP 2.3.15, AGP 9.1.1 and Gradle 9.3.1. The published KGP compatibility matrix lists 2.4.21 as compatible with Gradle through 9.7.0 and AGP through 9.3.1, so the existing baseline is within range.

KSP's versioning has been decoupled from Kotlin since KSP 2.3.0. The KSP 2.3.15 release requires KGP 2.2.10+ and Gradle 8.13+, while the official quickstart explicitly shows Kotlin 2.5.0 with KSP 2.3.15. The KSP overview's narrower compatibility table currently says KGP 2.3.20–2.4.x, so official pages are inconsistent. Do not call KSP 2.3.15 a confirmed blocker; validate the exact project/processor combination in a disposable CI canary before upgrading production.

AGP 9.6.0 is the newest stable release found (December 15). It requires Gradle 9.9.3, Build Tools 37.0.0 and JDK 17+, and defaults to KGP 2.5.0. However, the Kotlin KGP compatibility matrix currently lists AGP through 9.4.1 for Kotlin 2.5.0. Treat AGP 9.6.0 as a canary candidate, not an automatic production upgrade. First test AGP 9.4.0 + Gradle 9.6.0 + Kotlin/Compose 2.5.0 + KSP 2.3.15; then test AGP 9.6.0/Gradle 9.9.3 separately if official compatibility and all processors pass.

Kotlin 2.5.0 deprecates direct Kotlin Android plugin integration; NOUS already uses AGP 9 built-in Kotlin support and the Compose compiler Gradle plugin, so no old kotlin-android plugin removal is required.

### R8 and resource-shrinking upgrade path

AGP 9.0 enabled optimized resource shrinking by default; AGP 9.3 adds the simplified optimization DSL, where enabling optimization also enables optimized resource shrinking, and introduces per-variant keep-rule source sets under src/<variant>/keepRules/*.keep. AGP 9.3 also makes default Android keep rules opt-out. The current Build380 branch already removed the broad application-wide data keep rule; do not add blanket keep rules back. When the toolchain canary is run, migrate legacy ProGuard declarations only after inspecting mapping, missing-class and reflection behavior. Measure Full and Lite release APKs independently and keep all required serialization/DI/reflection rules narrowly scoped.



## LiteRT-LM runtime lifecycle audit — 2026-12-17

A review against Google's current LiteRT-LM Kotlin Android guide and Android skill found an important lifecycle requirement: Engine and Conversation objects are thread-confined. A single owner thread must perform engine initialization, conversation creation/streaming and close. Engine and Conversation are AutoCloseable; close only after successful initialization, and do not call Engine.close() when Engine.initialize() throws. The implementation now uses one dedicated single-thread coroutine dispatcher per loaded model, serializes active generation against unload/model replacement, propagates initialization cancellation, rejects new generation after close begins, and shuts down the dispatcher after a successful engine close. The compiled-model cache is directed to app cache storage rather than next to the read-only model file.

The model vault also waits for any active conversation to finish before unloading/deleting the selected model. It clears the selected path before deletion so a new request cannot select the file while deletion is pending. Model import checks cancellation between 64 KB chunks, enforces a 6 GB ceiling and preserves 512 MB free internal storage.


## Latest Google AI Edge Gallery / Prompt API implementation patterns — 2026-12-17

Google AI Edge Gallery Android 1.0.24 (released December 8) is the current reference app release surfaced in the upstream releases page. It now includes Decision Lab, MedGemma 2 and model-management improvements. Its Android MainActivity is about 9 KB / 246 lines and delegates model management, session management, AICore integration and task-specific decisions to dedicated ViewModels and services. NOUS's MainActivity remains substantially larger; the long-term refactor should follow the same separation (UI shell, model manager, provider/session layer, feature ViewModels), not attempt another all-at-once rewrite.

The current ML Kit Prompt API 1.0.0 is GA for streaming, multi-turn content, native system instructions, thinking mode, token counting and model selection. Structured output, function calling and session/prefix caching remain Experimental. NOUS now builds native USER/MODEL Content turns, sends the owner's bounded preferences through SystemInstruction (separate and higher priority than the user message), caps the retained history to 8,000 characters / 10 messages and bounds generated output to 1,024 tokens. Tool/protocol transcripts are excluded from local chat history. This keeps the local model's instruction hierarchy explicit and prevents old tool output from being replayed as user conversation.

Do not adopt ML Kit AgentRunner or Prompt API function calling as the NOUS execution authority. Google AI Edge Gallery's examples show how to connect AppFunctions, but NOUS must continue routing every proposed action through its own capability catalog, owner approval, permission grant, provenance and idempotency gates. AICore can generate or suggest; it must not become the permission broker.

## References

- AGP 9.6.0 release notes: https://developer.android.com/build/releases/agp-9-6-0-release-notes
- AGP / R8 optimization guidance: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- AGP 9.3 optimization DSL and keep-rule source sets: https://developer.android.com/build/releases/agp-9-3-0-release-notes
- KSP 2.3.15 releases: https://github.com/google/ksp/releases

- Google AI Edge Gallery 1.0.24 release: https://github.com/google-ai-edge/gallery/releases
- Gallery AICore integration sample: https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/runtime/aicore/AICoreModelHelper.kt
- ML Kit Prompt API GA capabilities and system instructions: https://developers.google.com/ml-kit/genai/prompt/android
- ML Kit Prompt API request reference: https://developers.google.com/android/reference/kotlin/com/google/mlkit/genai/prompt/GenerateContentRequest

- LiteRT-LM Android lifecycle skill: https://developer.android.com/agents/skills/device-ai/litert/litert-lm/skill

- ML Kit GenAI Decisions API (Alpha): https://developers.google.com/ml-kit/genai/decision/android
- LiteRT on Android / Play services runtime: https://developer.android.com/ai/custom
- LiteRT-LM Kotlin API and Play AI packs: https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md
- LiteRT-LM releases: https://github.com/google-ai-edge/LiteRT-LM/releases
- KSP compatibility matrix: https://kotlinlang.org/docs/ksp-overview.html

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


## Deep research refresh — 2026-12-17

### Kotlin 2.5.0 and KSP 2.3.15: official documentation is inconsistent; run a canary

Kotlin 2.5.0 is stable (2026-12-02). The current project baseline is KGP/Compose 2.4.21, AGP 9.1.1, Gradle 9.3.1, KSP 2.3.15 and JDK 21. The existing Gradle/AGP pair is within the KGP 2.4.21 supported matrix.

The KSP evidence is contradictory:
- The official KSP quickstart explicitly shows Kotlin Gradle Plugin 2.5.0 with KSP 2.3.15.
- The KSP 2.3.15 release/tag documentation says KSP2 versioning is decoupled from Kotlin and requires KGP 2.2.10+ and Gradle 8.13+.
- The KSP overview compatibility table still lists KGP 2.3.20–2.4.x as the supported range for KSP 2.3.15.
- The KSP command-line guide also uses KSP 2.3.15 with kotlin-stdlib 2.5.0 and language/api version 2.5.

Therefore, KSP 2.3.15 is **not a confirmed blocker**, but the overview table means the exact Android project and AppFunctions processor combination still needs an integration test. Do not declare the pair incompatible or upgrade production based only on one documentation page.

**Canary plan:** after Build380 is green, test KGP + Compose compiler plugin 2.5.0 with the current AGP 9.1.1, Gradle 9.3.1, KSP 2.3.15 and JDK 21. Verify AppFunctions KSP code generation, Full/Lite compilation and unit tests, lint, R8, release APK size, SBOM/OSV and process-death. If green, promote Kotlin/Compose 2.5.0 in a dedicated modernization commit. If the AppFunctions processor or compiler fails, keep 2.4.21 and isolate the processor compatibility issue.

AGP 9.6.0 is now the newest stable AGP release and requires Gradle 9.9.3 / Build Tools 37.0.0; its release notes default built-in Kotlin to KGP 2.5.0 and set KGP 2.2.10 as the minimum. However, the KGP compatibility matrix currently lists AGP only through 9.4.1 for Kotlin 2.5.0. Do not combine AGP 9.6 / Gradle 9.9.3 with the first Kotlin canary. Test that toolchain separately after the current Android build is stable.

JDK 21 already satisfies Kotlin 2.5's JDK 17 minimum. The project already uses AGP 9 built-in Kotlin support and does not need the deprecated kotlin-android plugin removed.


### LiteRT-LM: separate upstream source release from Android Maven artifact

- The latest upstream LiteRT-LM source release observed is **v0.20.2 (2026-12-09)**. Its published notes describe OSS Bazel source-build and Apple Silicon Metal fixes; the release notes say Android CLI prebuilts are available, while the Swift/C API assets remain on v0.20.1.
- The latest Android Gradle artifact found in Google's Maven listing is **com.google.ai.edge.litertlm:litertlm-android:0.20.1**. There is no confirmed 0.20.2 Android Maven artifact in the repository at this checkpoint.
- The app already pins 0.20.1 in Full-only dependencies. Keep this explicit pin; do not use latest.release in a production build because that makes dependency resolution non-reproducible.
- LiteRT runtime 2.4.2 is a separate project/release line from LiteRT-LM 0.20.1. Do not replace the LM dependency with the core runtime version.
- LiteRT-LM Android initialization can take several seconds and must remain on a background dispatcher. Always close engines and conversations; cache reuse must be keyed to the exact model path and backend. The current LocalEngineHolder uses a mutex and caches the active engine by model path/backend.

### Model compression and distribution strategy

The Qwen3 0.6B INT4 starter remains a separate 347,251,840-byte .litertlm artifact. It is already quantized; wrapping it in another ZIP/GZIP layer does not make the model itself smaller when the inference engine needs the original file, and bundling it in the APK would increase install size. Keep model weights outside the base APK.

The owner-confirmed download now defaults to Wi-Fi/unmetered only. A separate, explicit **Use mobile data · 347 MB** action is required to proceed on a metered connection. Size, SHA-256, storage preflight, cancellation and partial-file cleanup remain mandatory.

For a future Google Play release, Play for On-device AI (beta) can deliver AI packs at install-time, fast-follow or on-demand, with device/RAM targeting and differential updates. Individual AI packs can be up to 1.5 GB compressed. AI packs contain model assets only; Kotlin/native runtime libraries stay in the base or feature modules. This is a Play App Bundle delivery path, not a solution for direct GitHub APK distribution. Keep the verified in-app download/import path for sideloaded test builds until a first-party Play distribution exists.

Model-side size/performance levers, in order:
1. Select an appropriately sized model per device tier; do not ship a 3–4 GB model to every device.
2. Use supported weight quantization (INT4 where quality permits) and verify the exact model's runtime/backend compatibility.
3. Bound context/KV cache to the model's embedded metadata; Qwen3 starter uses 1,280 tokens, not the generic 2,048-token setting.
4. Avoid loading multiple model engines simultaneously; unload/release the previous engine and cap background inference.
5. Use Play AI pack targeting for Play releases; use a pinned manifest + digest + explicit download consent for sideloaded releases.
6. Measure quality, peak RSS, first-token latency, tokens/sec, thermal throttling and battery on physical devices before declaring a model a recommended default.

### APK / DEX / native size optimization findings

The current app already enables release R8 minification and resource shrinking, and has an ARM64-only production ABI filter. The Full flavor alone includes LiteRT-LM; Lite excludes that runtime. Preserve those boundaries.

Important current R8 finding: AetherAI/app/proguard-rules.pro contains the broad rule **-keep class com.aetherai.app.data.** { *; }**. This retains every class and member in the data package and can prevent R8 from removing or optimizing otherwise unreachable code. It is a high-value audit target, but **must not be deleted blindly**: first inventory reflection, persisted class-name references, serializers, encrypted backup/restore schemas, and native/JNI entry points; replace it with narrow keep rules backed by tests; compare mapping/usage reports and run Full/Lite release tests before accepting the size change.

Current AGP 9.1 already benefits from R8 class repackaging by default. AGP 9.0+ performs optimized resource shrinking when release resource shrinking is enabled. Do not copy the newer AGP 9.3 optimization DSL into the current AGP 9.1 build; upgrade AGP separately if/when that DSL is adopted.

Further safe measurement-led levers:
- Use APK Analyzer / apkanalyzer to attribute DEX, resources, assets and native libraries; compare Full vs Lite and previous release.
- Inspect the resolved runtime dependency graph and duplicate transitive artifacts before removing any direct dependency. Ktor is currently required by the MCP SDK transport; WorkManager backs scheduled automation; DataStore, Tink, AndroidX Browser and ML Kit have active call sites.
- Keep debug symbols in diagnostic artifacts, not release native libraries; validate any native stripping against crash diagnostics and 16 KB page-size requirements.
- Consider App Bundle ABI/density/language splits for Play distribution. Continue publishing direct Full/Lite APKs for GitHub/sideload testing.
- Avoid frame-by-frame bitmap animation and oversized bitmap resources; use vector assets where practical. Do not mistake source-file byte reductions for packaged APK savings.
- Add Baseline Profiles for startup/interaction performance after the build stabilizes; this is primarily a performance improvement, not a substitute for size analysis.
- Keep printusage and printseeds evidence, but use generated R8 usage/mapping output to justify any new keep-rule narrowing.

### Firebase AI Logic and ownerless key setup

Firebase AI Logic's current Android setup uses Firebase BoM 35.3.0 and com.google.firebase:firebase-ai; the official setup also includes App Check. App Check was automatically enforced for Firebase AI Logic projects on 2026-11-02. This remains a possible managed-proxy route without per-user Gemini API keys, but requires a real owner-controlled Firebase project, app registration, production attestation, quotas, privacy controls and Free Only enforcement. No placeholder Firebase config or debug App Check token may be committed. The repository has no verified Firebase project configuration, so implementation remains blocked on owner-provided project setup.

### Primary sources

- Kotlin release history: https://kotlinlang.org/releases.html
- Kotlin Gradle compatibility matrix: https://kotlinlang.org/docs/gradle-configure-project.html
- Kotlin 2.5.0 changes: https://kotlinlang.org/docs/whatsnew25.html
- KSP supported KGP matrix: https://kotlinlang.org/docs/ksp-overview.html
- KSP releases: https://github.com/google/ksp/releases
- LiteRT-LM releases: https://github.com/google-ai-edge/LiteRT-LM/releases
- LiteRT-LM Android Gradle setup and lifecycle: https://developers.google.com/edge/litert-lm/android
- Android R8 optimization: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- Android app size reduction: https://developer.android.com/topic/performance/reduce-apk-size
- APK Analyzer: https://developer.android.com/studio/debug/apk-analyzer
- Baseline Profiles: https://developer.android.com/topic/performance/baselineprofiles/overview
- Play for On-device AI: https://developer.android.com/google/play/on-device-ai
- Firebase AI Logic Android setup: https://firebase.google.com/docs/ai-logic/get-started
- Firebase App Check: https://firebase.google.com/docs/ai-logic/app-check


## Model artifact verification and R8 update — 2026-12-17

The selected Qwen3 no-think artifact was verified against its exact Hugging Face file page:
- Repository: litert-community/Qwen3-0.6B-int4 (Apache 2.0).
- File: qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm.
- Size: 347 MB / 347,251,840 bytes.
- SHA-256: 2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139.
- Its model card describes dynamic INT4 block-32 weights, FP32 activations, a 1,280-token KV cache, multiple prefill signatures and a no-think prompt template. The no-think variant is intended for concise, fast replies rather than complex multi-step reasoning.
- Community measurements on a Galaxy S26 show 47.2–47.3 tokens/sec CPU decode and 44.2–50.0 tokens/sec GPU decode, with approximately 1.0 GB peak RSS; these are upstream measurements on a different device/runtime and must not be treated as an S23 Ultra or NOUS benchmark.

The separate litert-community/Qwen3-0.6B repository now recommends a newer 328 MiB dynamic INT4 GPU-composite model with a 4,096-token context. It requires LiteRT-LM 0.19.0+ for its GPU path and has documented template/runtime edge cases. This is a future A/B candidate, not an automatic replacement: benchmark quality, memory, startup and GPU compatibility on the target Snapdragon device before switching.

### R8 rule status

The blanket data-package keep rule was removed in commit f08fdef17bc9103b6b48247bd8966af2db21ab86. This is a measured-build experiment, not yet an accepted optimization. The exact-head pipeline runs Full/Lite release lint and R8 minification, then produces debug APKs with category-level size reports. Accept the change only if R8 completes and the complete regression suite remains green; then compare the new reports with Build378 and the pre-change Build380 checkpoint. If R8 reports a concrete missing reflective entry point, add only the narrow rule needed and a regression test.


## Exact-head CI failure record — 2026-12-17 14:47 UTC

Build380 PR #210 head `599af8255e7c2fde94967dd63085d1dfbeb27321` failed Android CI run `49988088708` (job `154085005764`). Full unit tests completed 930 tests with 3 failures:
- `LocalDeviceProviderTest.localRuntimeAvailabilityMatchesFlavorImplementation`: NullPointerException at test line 74.
- `OpenRouterAccountQuotaFallbackTest.streamingUnsupportedOnDeviceModelFallsBackBeforeFirstChunk`: ProviderException at test line 135.
- `OpenRouterAccountQuotaFallbackTest.unsupportedOnDeviceModelFallsBackToFreeCloudProvider`: ProviderException at test line 109.

The failure is test-suite failure evidence; do not infer whether the defect is test fixture or production routing until the diagnostics XML stack traces are inspected. Diagnostics artifact: `17086430675`. Exact-head process-death run `49988088671`, docs hygiene `49988088744`, and continuity `49988088784` passed. No Build380 APK is verified. Repair the underlying causes without weakening assertions and rerun the complete gate set on the new exact head.


## Build380 regression triage and repair — 2026-12-17

The first exact-head Full test run (`49988088708`, source `599af8255e7c2fde94967dd85d1dfbeb27321`) completed 930 tests with 3 failures. Diagnostics artifact `17086430675` supplied these root causes and repairs:

- `LocalDeviceProviderTest.localRuntimeAvailabilityMatchesFlavorImplementation`: Robolectric's `Config.NONE` application had null `applicationInfo.nativeLibraryDir`; `LocalDeviceProvider` now treats a missing directory as empty, so the optional QNN runtime probe safely returns unavailable instead of crashing.
- `OpenRouterAccountQuotaFallbackTest.streamingUnsupportedOnDeviceModelFallsBackBeforeFirstChunk`: streaming used a narrower quota/availability predicate than non-streaming and therefore refused `UNSUPPORTED_CAPABILITY` failover. Streaming now uses `ProviderException.isFallbackEligible`, matching non-streaming behavior and preserving the no-fallback-after-first-chunk boundary.
- `unsupportedOnDeviceModelFallsBackToFreeCloudProvider`: the test's Pollinations route omitted a credential even though the provider catalog requires one. The fake test route now supplies a dummy test credential; production credential policy is unchanged.

These source/test changes are committed on PR #210. The fixes are pending exact-head Full/Lite, lint, R8, APK, SBOM/OSV and process-death validation. They must not be described as passing until the latest branch SHA has green evidence.


## Keyless startup policy and Full/Lite runtime split — 2026-12-17

- `ProviderCatalog.resolveStartupProvider()` normalizes an invalid/unknown saved provider and any selected provider that requires a missing credential to `gemini_nano`. It does not silently select another cloud provider. Configured provider credentials remain available to the router's explicit Free Only fallback policy.
- `KeylessSetupPromptPolicy` offers setup only for unsupported Gemini Nano or a missing local_device model, only when Full's LiteRT-LM runtime is available, no model is already present, and the one-time prompt has not already been shown.
- MainActivity now opens the setup dialog after the first qualifying failed request. The dialog points to the existing Qwen3 starter guide; it does not download automatically.
- Lite's `LocalEngineHolder.isAvailable` is false by design. Lite now hides local-model controls and explains that offline model execution requires Full. The automatic setup prompt is also suppressed in Lite to avoid offering a download the Lite runtime cannot execute.
- Regression tests cover fresh install, missing saved provider credential, preservation of explicitly configured provider selection, unknown provider, prompt eligibility, existing model, repeated prompt suppression, downloadable Gemini Nano, remote provider failures and Lite runtime gating.
- The current source checkpoint is `2acd46b7d785daa28d2590c74e61bdc792931ebb`. Exact-head CI has not yet been run after this final Full/Lite gate; do not claim these new tests pass until the next Android workflow completes.

## APK size budget decision — 2026-12-17

The previous Build380 run completed Full/Lite tests, lint, R8 and all four APK assemblies. Only Lite Debug failed its old 28 MiB cap: 31,137,659 bytes versus Build378's 28,936,332. Lite Release was 4.7 MB and Full Release 25 MB. The added ML Kit GenAI Prompt client is part of the keyless Android-managed path and is largely removed/trimmed in R8 release output.

The CI policy now uses separate caps for unshrunk debug and optimized release: Lite Debug 32 MiB, Lite Release 16 MiB, Full Debug 55 MiB, Full Release 32 MiB. This is not a claim that the debug APK shrank; the release limits remain strict. The next exact-head run must verify all four size reports and upload the APK artifacts.


## Full/Lite runtime-gate compile correction — 2026-12-17

The first compile attempt after adding the Full/Lite local-model UI gate failed on an extra closing brace in MainActivity.kt at line 3085. The nesting was corrected in source commit `7beaf12e27ffb626e2ff30e11cd769e17b11ecb9`. The new exact-head Android run `50087650210` and process-death run `50087650250` are in progress; docs hygiene `50087650306` and continuity `50087650574` passed on this source head. Do not mark the new UI/runtime gate validated until both running checks complete.


## Lite provider-surface hardening — 2026-12-17

The Full/Lite audit found that Lite still displayed the `local_device` provider chip and could restore a saved `local_device` provider even though the Lite `LocalEngineHolder` stub reports `isAvailable=false`. This could expose an unusable route despite hiding local-model settings.

Source commit `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8` now:
- Hides `local_device` from provider chips and automatic fallback choices when Full's runtime is unavailable.
- Excludes local_device from route construction and offline-local preference in Lite.
- Normalizes a saved local_device selection to keyless Gemini Nano when the Full runtime is unavailable.
- Preserves local_device selection and fallback in Full when the runtime is available.
- Adds regression coverage for both Full-preserve and Lite-fallback startup selection.

This supersedes the earlier current-head workflow set on `19850934824ae0d7172f6a8a6330e7da4a5680a3`. Fresh exact-head CI is required after the handoff/ledger update.


## Gradle distribution HTTP 403 — CI infrastructure fix — 2026-12-17

The exact-head Android workflow `50089388662` failed before Gradle build startup because `AetherAI/gradlew` attempted the pinned Gradle 9.3.1 archive through `services.gradle.org`, which returned HTTP 403 on all three bounded retries. Source verification and Python contracts passed (18 Gradle bootstrap tests, 9 Build378 acceptance tests, 3 additional contracts, 4 asset tests). This is not evidence of an application source or Kotlin compilation failure.

The bootstrap is being switched to the official direct CDN `https://downloads.gradle.org/distributions/gradle-9.3.1-bin.zip`. Keep the existing independent SHA-256 `b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06`, allowlist only the official services/downloads Gradle hosts, and update `ci/test_gradle_bootstrap.py` to accept and enforce the direct host. Fresh exact-head Full/Lite and process-death validation is required after this infrastructure change.

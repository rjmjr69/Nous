# NOUS Performance, APK Size and Modular Delivery Strategy

**Last updated:** 2026-12-02 04:33:32 America/New_York (UTC-05:00)  
**Updated by:** ChatGPT AI project assistant  
**Requested by:** NOUS project owner  
**Purpose:** Grow NOUS capabilities without allowing the core APK, RAM use, startup cost, or background activity to grow unnecessarily.

## 1. Engineering policy

NOUS must be feature-rich but resource-conscious. Every material feature should be evaluated for incremental APK/AAB download size and installed size, native library and ABI footprint, RAM/CPU/battery/startup impact, storage and cache growth, network traffic and provider quota consumption, build time, dependency maintenance, security and licensing, and whether it belongs in core, an optional integration, an on-demand resource, or a separate companion app.

Do not add a dependency just because it is convenient. First inspect existing libraries and Android platform APIs. Avoid duplicating functionality already supplied by AndroidX, Kotlin, OkHttp, or dependencies already present.

## 2. Measured baseline — Build201

Artifact inspected: NOUS 1.10.155 / Build201, debug APK, 45,799,498 bytes (43.68 MiB).

Measured ZIP contents:
- DEX bytecode: 66.22 MiB uncompressed; 20.15 MiB stored in the APK.
- Native libraries: 21.65 MiB stored in the APK.
- Two large NOUS brand PNGs: 1.05 MiB stored in the APK.
- Total compressed ZIP entries: approximately 43.63 MiB.

Largest single item:
- `lib/arm64-v8a/liblitertlm_jni.so`: 21.64 MiB.

The LiteRT-LM runtime is only needed for optional on-device local LLM inference. Regular cloud-provider chat does not require the user to import a local model, but the runtime is currently bundled in the core APK because `LocalDeviceProvider.kt` imports the LiteRT-LM SDK.

The app currently targets only `arm64-v8a` via `abiFilters`, so it is already avoiding unnecessary ABI variants. The APK is a debug artifact; do not treat it as the optimized release download size.

### Asset compression experiment

Two large image assets were extracted from Build201 and tested as WebP at quality 90:
- Adaptive foreground: PNG 696,281 bytes → WebP 68,090 bytes.
- Brand logo: PNG 401,476 bytes → WebP 35,188 bytes.
- Combined: PNG 1,097,757 bytes → WebP 103,278 bytes, approximately 90.6% smaller.

The visual previews were inspected at original 512×512 and 1080×1080 pixel dimensions. No obvious visual degradation was noticed at preview scale. This is an experiment, not yet a production asset replacement. Before adopting, inspect launcher rendering/masking on actual devices and test alpha edges, color fidelity and small-size display.

## 3. Existing optimization already present

The current source uses:
- Android Gradle Plugin 9.1.1.
- Release `isMinifyEnabled = true`.
- Release `isShrinkResources = true`.
- `proguard-android-optimize.txt`.
- `arm64-v8a` ABI filter.

Android's current guidance says optimized resource shrinking is enabled by default with AGP 9.0+ when resource shrinking is enabled. Therefore, do not add a redundant flag or blindly alter R8 settings. First measure the optimized release APK and inspect its mapping/usage reports. Preserve required reflection, serialization and Android component keep rules.

Debug APK size is not a good proxy for release size. Generate and compare a release artifact signed with the approved existing release key when owner-controlled signing material is available. Do not create or rotate signing keys merely for a size test.

## 4. Recommended architecture

### Layer A — NOUS Core

Keep the always-installed core focused on owner lock, recovery and authorization; chat UI and conversation lifecycle; provider routing and quota/cost policy; secure credential storage and connector consent; memory controls and owner data boundaries; agent planning and trusted tool dispatch; capability catalog, audit history and recovery.

### Layer B — Lightweight capability adapters

Connectors such as Gmail, Drive, Calendar, Dropbox and public web research should add as little code as possible:
- Reuse existing networking, serialization and Android APIs.
- Keep OAuth scopes narrow and request consent only when the user connects a service.
- Prefer service-side APIs over embedding heavy SDKs when a small, secure HTTP adapter is sufficient.
- Do not load connector UI or background work when the connector is disconnected or disabled.
- Share common code through core interfaces; avoid duplicate HTTP clients, JSON libraries, image libraries and coroutine stacks.

### Layer C — Optional heavy capabilities

Large features should not burden every installation: on-device local LLM runtime and model files; speech recognition/synthesis packs; large image/video processing engines; optional OCR/document conversion runtimes; downloaded model weights and large offline knowledge resources.

Do not download executable DEX/JAR/native code and load it dynamically from arbitrary URLs. Downloaded executable code creates integrity, supply-chain and policy risks. Prefer Android's package manager and signed application delivery.

## 5. Delivery options and trade-offs

### Google Play distribution

Android App Bundles and Play Feature Delivery can provide device-specific APK splits and on-demand feature modules. This is the preferred option if NOUS is later distributed through Google Play. On-demand feature delivery depends on Play infrastructure and is not a universal solution for direct sideload users.

### Direct APK distribution

For NOUS's current direct-APK workflow, a practical optional-feature design is a separate, signed companion package for the LiteRT-LM runtime:
- Main NOUS APK contains a small stable interface and capability status.
- Optional NOUS Local AI companion APK contains the heavy LiteRT-LM SDK/native runtime.
- Communicate through an explicit, permission-checked Android service/Binder contract or another documented Android IPC interface.
- Verify package identity/signature and protocol version before trusting the companion.
- User explicitly installs/enables the companion; no silent installation.
- Local model files remain user-selected and stored separately.
- If the companion is absent, NOUS reports Local AI as “needs installation” and all other functionality continues normally.

This is a promising design, not yet implemented. Prototype and benchmark it before removing LiteRT-LM from the core APK. Keep the current working local AI feature until the companion has equivalent model import, accelerator selection, cancellation, streaming, error reporting, security and device tests.

### Capability packs

The Capability Manager should treat a capability as a manifest of ID/name/version/description, required NOUS API version, required permissions and owner-consent scope, required companion package/service, storage/network/runtime estimates, availability state, integrity/version checks and test status.

A capability manifest can describe metadata, settings and UI contributions. It must not execute arbitrary downloaded code or grant itself permissions.

## 6. Android and Kotlin optimization checklist

### Code and dependencies
- Enable R8 code shrinking and resource shrinking in release builds (already configured).
- Use optimized default ProGuard configuration and retain only necessary keep rules.
- Inspect `dependencies`, `dependencyInsight`, APK Analyzer and R8 usage reports before adding libraries.
- Run dependency analysis and remove only proven-unused dependencies.
- Prefer Android platform APIs and existing dependencies.
- Avoid including multiple HTTP, JSON, image, logging or DI frameworks.
- Use lazy initialization for optional subsystems; do not instantiate a local inference engine until requested.
- Avoid loading large model/catalog data into memory at startup.

### Images and media
- Use WebP/AVIF or suitable vector drawables for supported assets, after visual quality checks.
- Keep photographs and generated images as external user content, not bundled resources.
- Downsample images to the display or provider-required dimensions before decoding/uploading.
- Bound image caches; avoid duplicate bitmap copies.
- Use Coil/Glide only if the app needs a maintained image loader and one is not already present.
- Keep full-resolution attachments only when the user explicitly needs them.

### Native libraries and ABIs
- Include only the ABI(s) that the app actually supports and tests.
- Strip debug symbols from release native libraries; keep symbols separately for crash diagnosis.
- Avoid bundling optional native runtimes in the core if a safe companion/feature delivery design is viable.
- Inspect every large `.so` file and identify its originating dependency.

### Startup, RAM and battery
- Initialize providers and heavy capabilities lazily.
- Keep caches bounded and lifecycle-aware.
- Use WorkManager only for user-authorized, meaningful deferrable work; avoid persistent polling.
- Use streaming and cancellation for long requests.
- Use Baseline Profiles and Macrobenchmark to measure startup and critical chat journeys. Baseline Profiles improve execution speed, not APK size.
- Profile cold start, time to full display, scrolling, chat response rendering and memory on a physical device.

### Data and compression
- Compress backups before encryption; encrypted data is effectively incompressible.
- Keep backup archives encrypted with authenticated encryption and preserve format/version metadata.
- Use bounded retention for logs, histories, temporary media and caches.
- Avoid recompressing already-compressed media formats.
- Do not trade integrity or restore compatibility for a smaller archive.

## 7. CI improvements now introduced

A standard-library-only `ci/apk_size_report.py` reports APK file size, compressed and uncompressed totals, DEX/native/resources/assets/other categories, and the largest individual entries. The report is attached to CI diagnostics and the GitHub Actions summary for future builds. This creates a size trend and makes accidental dependency growth visible.

## 8. Proposed staged optimization work

1. Preserve the Build201 APK as the current baseline and capture the new CI size report.
2. Build an optimized release candidate using the approved signing configuration; compare against debug size and check startup/behavior.
3. Convert the two large branding PNGs to WebP only after launcher/in-app visual acceptance tests.
4. Add dependency analysis to CI; flag new native libraries and large dependency changes for review.
5. Prototype the LiteRT-LM companion package and compare core APK reduction, total install size, IPC latency, reliability and user setup.
6. Decide whether AAB/Play Feature Delivery is worth supporting in addition to direct APKs.
7. Add Macrobenchmark and Baseline Profiles for launch, empty chat, message send/stream, chat history and settings.
8. Establish size budgets only after release baseline is measured. Budgets should flag regressions rather than prevent a justified feature.

## 9. Research references

- Reduce app size: https://developer.android.com/topic/performance/reduce-apk-size
- R8 optimization and resource shrinking: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- Optimized resource shrinking announcement: https://android-developers.googleblog.com/2025/09/improve-app-performance-with-optimized-resource-shrinking.html
- Android modularization guidance: https://developer.android.com/topic/modularization
- Play Feature Delivery: https://developer.android.com/guide/playcore/feature-delivery
- Android App Bundles: https://developer.android.com/guide/app-bundle
- bundletool: https://developer.android.com/tools/bundletool
- Baseline Profiles: https://developer.android.com/topic/performance/baselineprofiles/overview
- Macrobenchmark: https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview
- Bitmap memory optimization: https://developer.android.com/topic/performance/issues/bitmap-memory-usage
- Efficient bitmap loading: https://developer.android.com/topic/performance/graphics/load-bitmap
- Now in Android reference app: https://github.com/android/nowinandroid
- Now in Android modularization guide: https://github.com/android/nowinandroid/blob/main/docs/ModularizationLearningJourney.md

## 10. Change provenance

This document records research, measurements and proposed engineering decisions. Build201 measurements and the WebP conversion experiment were performed on the available Build201 artifact in this development session. The LiteRT-LM companion package is a proposal requiring a prototype; it is not claimed as implemented.


## 11. Prior art review — Google AI Edge Gallery

The official Google AI Edge Gallery project is a particularly relevant open-source Android reference (Kotlin/Jetpack Compose, Apache-2.0). Its current app demonstrates model selection/management, Hugging Face model discovery and import, local offline inference, mobile actions, performance metrics and benchmarking.

Useful implementation patterns observed in its Android source:
- A dedicated `ModelDownloader` abstraction separates runtime-specific model download behavior.
- `LiteRtLmModelDownloader` delegates transfer work to a shared `DownloadRepository` and uses a `DownloadStorageManager` for status, deletion and storage accounting.
- `ModelDownloadPlanner` computes total and remaining bytes, reserves extra space for ZIP extraction, resumes partial `.tmp` downloads, avoids duplicate extra-data downloads, and handles batch model downloads.
- The model manager tracks download state, supports imported models, cancellation and deletion, and distinguishes the runtime from the model weights.
- Benchmarking measures first initialization separately from subsequent initialization, time-to-first-token, prefill throughput and decode throughput, and cleans temporary benchmark cache directories.
- The project organizes specialized tasks and services into distinct packages/modules, instead of putting every feature's state and UI into a single model manager.

These patterns are worth adapting to NOUS's local model system. In particular, a future Local AI Model Manager should add safe resumable downloads, free-storage preflight checks including decompression space, partial-file cleanup, cancel/resume, imported-vs-managed model distinction, bounded model storage, and per-device performance benchmarks. Model files should remain separate from the core APK.

The AI Edge Gallery source is a reference, not a dependency to copy wholesale. It has a much broader on-device ML scope and a large dependency surface. Reuse the ideas and small isolated algorithms where appropriate; avoid adding its entire framework or its dependencies to NOUS.

References:
- Google AI Edge Gallery source: https://github.com/google-ai-edge/gallery
- Google AI Edge Gallery Play Store feature overview: https://play.google.com/store/apps/details?id=com.google.ai.edge.gallery
- LiteRT-LM Android guide: https://developers.google.com/edge/litert-lm/android
- Gallery model downloader: https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/data/LiteRtLmModelDownloader.kt
- Gallery download planner: https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/ui/modelmanager/ModelDownloadPlanner.kt
- Gallery benchmark view model: https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/ui/benchmark/BenchmarkViewModel.kt


## 12. Prior art review — Google AI Edge Gallery agent architecture

The Gallery also provides a useful reference for on-device agent orchestration:
- `DefaultAgentRuntimeExecutor` separates runtime/session lifecycle, tool definitions, a tool dispatcher and conversation-scoped execution context. It emits progress/stream events through Kotlin Flow and uses an atomic active-session state for thread-safe lifecycle management.
- `ToolExecutionContext` binds an action channel and a `SensitiveDataGuard` to a conversation. The guard serializes concurrent consent prompts with a Mutex, fails closed when no UI action channel is available, supports allow-once or allow-for-the-conversation decisions, and marks when sensitive data has entered the conversation.
- The Gallery's documented executor does not implement its own outer agent loop; multi-step calls occur only when the underlying model runtime natively supports them. This is a limitation NOUS should avoid because NOUS routes across Gemini, OpenRouter and other providers. NOUS needs a provider-neutral, app-owned planner/loop with bounded steps and tool execution.
- Gallery mobile-action examples demonstrate model-generated function schemas and callback-based action handling. NOUS must add stronger authorization: external sends, purchases, deletions and consequential actions require owner approval; a model-returned “success” must never be accepted as proof that the Android action completed.

NOUS design adaptations:
1. Keep provider/model generation separate from the app-owned task planner.
2. Use immutable per-task execution context with task ID, cancellation token, progress channel, permission scope and data provenance.
3. Add conversation/task-scoped sensitive-data consent; fail closed when approval UI is unavailable.
4. Serialize concurrent permission prompts and prevent stale approvals from carrying into a different task.
5. Make the dispatcher validate typed arguments, connection state, capability availability, risk level, owner/guest state and approvals immediately before every action.
6. Require each tool handler to return a structured, independently verified outcome; only then may NOUS tell the user the action succeeded.
7. Add an outer provider-neutral loop with maximum steps, token/time budgets, retry bounds, duplicate-call detection and explicit recovery.

References:
- Gallery executor: https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/agent/DefaultAgentRuntimeExecutor.kt
- Gallery tool dispatcher: https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/tools/ToolDispatcher.kt
- Gallery execution context and tool definitions: https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/tools/ToolDefinition.kt
- Gallery conversation-scoped sensitive-data guard: https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/tools/SensitiveDataGuard.kt
- Gallery tool action channel: https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/tools/ToolAction.kt


## 2026-12-02 — Build203 size baseline

- Build203 debug APK: 45,832,266 bytes (43.71 MiB), SHA-256 `75a89448d0a8f9bc0cd8604c5b5d33418e4d58652550d7e927dc266ab258ec87`.
- Native libraries: 21.65 MiB (49.6%); DEX stored: 20.18 MiB (46.2%); Android resources: 1.77 MiB (4.1%).
- Largest item remains `lib/arm64-v8a/liblitertlm_jni.so` at 21.64 MiB.
- Build203 added only 16,384 bytes versus Build202 debug APK, despite new approval and task-state classes/tests.
- The APK size report is generated automatically by CI. These are debug APK measurements; optimized release size must be measured separately.

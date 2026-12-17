# NOUS Android runtime, model compression and modernization research

**Research date:** 2026-12-17 UTC  
**Scope:** live NOUS source, open implementation candidates, current official Android/Kotlin/ML Kit/Firebase/LiteRT releases, model formats and quantization, APK/DEX/native-library size, runtime memory, network, battery, security and next implementation assignments.  
**Source of truth:** live GitHub refs and exact-head CI; this document is research and prioritization, not proof of implementation or release.

## Executive decision

NOUS should use a **three-lane, capability-driven AI architecture**:

1. **Android-managed local AI first:** ML Kit GenAI Prompt API / AICore Gemini Nano where the runtime reports AVAILABLE. No model weights in the APK and no user Gemini key. This is the smallest-setup route, but it is not supported on every device.
2. **Optional open-weight local inference:** LiteRT-LM Full flavor, with a small owner-approved quantized model downloaded outside the APK. This preserves offline capability on devices without AICore support, but consumes storage/RAM and requires real hardware compatibility checks.
3. **Developer-managed cloud fallback:** Firebase AI Logic using the Google AI backend and App Check. This can remove user-entered Gemini API keys, but requires a one-time NOUS-owned Firebase project/configuration, abuse controls, quotas, and privacy disclosure. It must be fail-closed Free Only and never silently enable billing.

Deterministic local tools should handle tasks that do not need a model. A model may classify intent or suggest a route, but must never grant permissions, approve a paid provider, or authorize a tool. The capability catalog remains descriptive; AgentToolRegistry and host policy remain the execution authority.

**Do not combine a Kotlin/AGP/Compose upgrade with provider or model changes.** Establish a reproducible Build380 baseline first, then modernize each layer independently with exact-head tests and APK/R8 evidence.

## 1. Live code and branch audit

### 1.1 Current mainline and integration candidate

At research time:

- Main: `d0370f8b77f3202cee0d4a4c0e71b3b1c6e892ed`.
- Latest integrated app remains Build378 / 1.10.324 / versionCode 378, source `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- PR #210 is the active Build380 candidate. Current audited head: `6a72c51b2eba3c0144600478ad6ccbd2134b9ab9`, branch `feature/unified-capability-catalog-20261216`, base main. It contains the unified capability catalog, Gemini Nano, Qwen3 starter download, Full/Lite split, and cleanup of obsolete App Factory/social WebView code.
- On that exact head, Docs hygiene run `49983171927` and Continuity run `49983171734` passed. Android Full/Lite CI `49983171737` and process-death/no-replay `49983171564` were in progress at the time of the audit. No Build380 APK was verified.
- PR #208 is the documentation/mission branch. It is separate from code delivery. Its current handoff and ledger must be refreshed after this research document is committed.
- PR #211 FunctionGemma is a proposal-only tool-routing experiment; do not permit automatic tool dispatch until it passes held-out quality/safety evaluation.
- PR #212 assistant-role/AppFunctions probe is diagnostics-only; it must not request assistant role or privileged permissions.

### 1.2 Current Android build baseline

The active Build380 branch currently declares:

| Layer | Current source value | Finding |
|---|---|---|
| min / target / compile SDK | 26 / 37 / 37 | API 26 is consistent with Prompt API and current minimum. Keep API 37 until platform tests prove a reason to change. |
| AGP | 9.1.1 | Supported by current Kotlin 2.4.21; not the latest stable AGP. |
| Gradle wrapper | 9.3.1 | Required minimum for AGP 9.1; do not jump independently. |
| Kotlin Compose plugin | 2.4.21 | Current project compiler baseline. |
| KSP | 2.3.15 | AppFunctions compiler depends on KSP; verify exact compatibility before changing Kotlin. |
| CI JDK | 21 | Keep Java 21 for Android build and tests. |
| Compose BOM | 2024.12.01 | Materially stale compared with current 2026.12.00 stable BOM. Upgrade in a separate UI-only change. |
| Activity Compose / Core | 1.13.0 / 1.19.1 | Newer than the BOM snapshot; inspect the resolved graph for alignment and duplicate classes. |
| Lifecycle | 2.11.1 | Modern dependency; keep isolated from Compose compiler changes. |
| HTTP | OkHttp 5.5.1 + Ktor 3.6.2 (OkHttp engine) | Confirm Gradle resolves one compatible OkHttp line. Route all outbound traffic through one security policy; do not let Ktor bypass OkHttp DNS/redirect protections. |
| ML Kit Prompt API | 1.0.0 | GA; AICore-managed model, no bundled weights. |
| LiteRT-LM Android | 0.20.1 in Full only | Latest Android Maven artifact independently listed is 0.20.1. |
| Coroutines Android | 1.9.0 direct | Old relative to newer AndroidX and LiteRT-LM transitive versions; inspect dependencyInsight before changing. |
| R8 | release minify + resource shrink enabled | Good foundation; inspect actual mapping/usage output and keep rules. |

The current `AetherAI/app/build.gradle.kts` also defines ARM64-only normal builds and a test-only x86_64 override. Full includes `litertlm-android`; Lite intentionally omits the native inference runtime. That is a useful size and failure-isolation boundary.

### 1.3 Code review findings requiring work

**High priority — exact-head validation**
- Build380 has changed a large number of surfaces: provider routing, tool transcripts, AppFunctions/MCP catalog, credential/UI cleanup, local model loading and CI packaging. Do not infer correctness from docs/continuity green alone.
- Keep Full and Lite unit tests, lint, APK assembly, release minification, SBOM/OSV, and process-death/no-replay as separate evidence.
- A process-death runner failure must be separated from an app assertion failure. Preserve the emulator report and rerun on a known-good runner.

**Local model vault**
- The Qwen download already has explicit confirmation, unmetered-by-default network policy, progress/cancellation, app-private storage, exact byte count and SHA-256 verification.
- This audit added canonical path containment to model resolution and deletion: only direct child model files inside NOUS's private `filesDir/models` directory are eligible. A stale/tampered preference cannot make LiteRT-LM open an arbitrary path, and a deletion action cannot delete an unrelated file. Regression tests cover outside paths, traversal, managed paths and deletion.
- Exact-head Android validation is pending for this change.
- Continue to audit model import, model replacement, file size/storage preflight, cancellation cleanup and symlink/path traversal. Model files are untrusted binary input; never trust a filename extension as proof of runtime compatibility.

**LiteRT-LM lifecycle**
- The current Full implementation caches an Engine, creates a Conversation per request, and streams on coroutine IO dispatchers. The official Android LiteRT-LM skill recommends one single-thread owner for Engine and Conversation creation/streaming/cancellation/close. Review concurrency, close-vs-inference races, repeated conversation startup and session memory before adding more backends.
- Do not claim NPU support solely because `Backend.NPU` exists. Validate the actual device runtime, native libraries and model variant. For Qualcomm, missing QAIRT/QNN libraries can cause NPU initialization to fail and fall back to GPU/CPU. Report the backend actually used.
- Do not hold a multi-gigabyte engine indefinitely. Define a visible, deterministic unload policy (e.g. explicit unload, memory pressure, app lifecycle) and test it.

**Streaming and prompt cost**
- `AiProvider` currently documents cumulative text emissions. Local and Gemini Nano providers build cumulative strings as chunks arrive. Profile allocation and UI recomposition under long responses; repeated immutable string concatenation can become quadratic. Any move to delta streaming must update the shared provider/router/UI contract atomically and retain partial-response recovery tests.
- Keep system instructions separate from user content when the provider API supports it. Prompt API 1.0.0 GA supports system instructions; avoid embedding untrusted conversation text into privileged tool instructions.
- Bound input history, output tokens and tool transcript size. Keep the Qwen model's embedded 1,280-token KV-cache limit; do not raise it by changing only the app-side config.

**Dependency and security hygiene**
- Audit the two HTTP paths (Ktor/OkHttp) and broad `-dontwarn` suppressions. A warning suppression is not a fix for a missing runtime class.
- The ProGuard blanket keep for the entire `com.aetherai.app.data` package was removed on the Build380 candidate. Treat that as an experiment until R8 minification, Full/Lite tests, backup/restore serialization, AppFunctions generated code and native entry points all pass. Add narrow keep rules only for proven reflection/JNI contracts.
- Review the manifest's sensitive permissions (SMS, phone, contacts, location, camera, microphone, Bluetooth, package install). Keep each feature disabled until owner consent; request dangerous/special permissions only at the moment the corresponding capability is invoked. Verify each permission is actually needed and remove unused declarations. Store distribution policy is a separate decision from sideloaded APK functionality.
- The native LiteRT-LM runtime makes 16 KB page-size compatibility a release gate. Android 15+ supports 16 KB devices; Play's published deadline for 64-bit apps targeting API 35+ is 2027-02-01. Check every packaged `.so` and APK ZIP alignment, then test a 16 KB emulator/device.

## 2. Current platform and SDK release research

### 2.1 Kotlin / AGP / Gradle / KSP

- Kotlin 2.5.0 is the latest stable language release as of 2026-12-17 (released 2026-12-02).
- Official KGP compatibility: Kotlin 2.5.0 supports Gradle 8.14–9.8.1 and AGP 8.8.2–9.4.1. Kotlin 2.4.20–2.4.21 supports Gradle 7.6.3–9.7.0 and AGP 8.5.2–9.3.1.
- AGP 9.5.3 is the latest API reference release observed on 2026-12-15, but it is outside Kotlin 2.5.0's currently published AGP compatibility maximum. Do not pair AGP 9.5.3 with Kotlin 2.5.0 on assumption alone.
- A lower-risk Kotlin 2.5 candidate is to retain the current AGP 9.1.1 + Gradle 9.3.1 + JDK 21 and update only the Kotlin Gradle/Compose plugins to 2.5.0 while retaining KSP 2.3.15. All three current toolchain components sit inside the published KGP 2.5.0 compatibility matrix. This avoids an unnecessary simultaneous AGP/Gradle migration.
- The official Kotlin KSP quickstart now demonstrates Kotlin 2.5.0 with KSP 2.3.15. That is an explicit supported starting combination; still validate the AppFunctions processor's generated sources and NOUS Full/Lite builds because processor-specific behavior is a separate concern.
- KSP is a gating dependency because NOUS uses the AppFunctions compiler. Do not upgrade Kotlin without an exact Full/Lite clean build and KSP-generated source verification.
- AGP 9.3+ introduces the new R8 optimization DSL and configuration analyzer; AGP 9.5.3 is not automatically the correct upgrade for this codebase.

**Decision:** defer Kotlin 2.5 until Build380 is stable, then run an isolated compiler canary: keep AGP 9.1.1, Gradle 9.3.1 and JDK 21 fixed; change KGP/Compose plugin to 2.5.0; retain KSP 2.3.15; verify AppFunctions generated source, R8, Full/Lite tests, lint, APK budgets and process-death. Keep a known-good revert commit. Upgrade Compose BOM and libraries in separate changes.

### 2.2 Compose and AndroidX

- The stable Compose BOM documentation now lists `2026.12.00`; NOUS still declares `2024.12.01`.
- The BOM coordinates Compose UI, Foundation, Material and related artifacts, but does not automatically add dependencies. Update both implementation and test BOM declarations together.
- Because Activity Compose, Core and Lifecycle are independently versioned, use Gradle dependency insight to verify the resolved graph after the BOM update.
- UI acceptance must include phone, split-screen, foldable/expanded window, font scaling, TalkBack, keyboard, screen rotation and process recreation. Preserve the approved minimal conversation-first GUI; do not use a modernization PR to add dashboard clutter.

### 2.3 ML Kit GenAI and Android AICore

Current ML Kit release notes (2026-12-08) report:
- Prompt API `com.google.mlkit:genai-prompt:1.0.0` is GA. System instructions and thinking mode are GA. Prefix/session caching, structured output and function calling remain experimental and require explicit opt-in.
- GenAI Decisions API `com.google.mlkit:genai-decision:1.0.0-alpha1` is Alpha and supports Boolean, Choice and Score decisions through Gemini Nano 4 on supported devices.
- GenAI Agent API `1.0.0-alpha2` adds pluggable session persistence and conversation history compaction.
- ML Kit GenAI libraries updated in the release require Kotlin 2.0+; GenAI Agent and Prompt+AppFunctions require Kotlin 2.1.20+.

**Best use of Decisions API:** low-cost, single-pass intent classification, urgency, modality or route suggestions before invoking a larger generative model. Group multiple questions into one DecisionRequest, use explicit none-of-the-above options and inspect confidence. Never use it to approve a permission, paid service, external write, purchase or tool execution. During Alpha, it requires Gemini Nano 4 and a supported device; always call `checkStatus()`. It is not a universal route for older Samsung devices.

**Prompt API:** keep Gemini Nano requests foreground-only, check status at runtime, bound context/output, respect AICore quotas and close/reuse clients correctly. The AICore model is system-managed; NOUS does not bundle model weights. A device not on the published support list must not be represented as supported based on manufacturer or chipset.

### 2.4 LiteRT-LM

- Upstream LiteRT-LM source release `v0.20.2` was published 2026-12-09. Its release notes primarily fix OSS Bazel source builds and Apple Silicon Metal execution.
- The latest Android Maven AAR currently independently listed is `com.google.ai.edge.litertlm:litertlm-android:0.20.1` (2026-12-03). Keep the pinned Android AAR at 0.20.1 until Google Maven actually publishes 0.20.2; do not set `latest.release` in production because builds must be reproducible.
- The official Android guide recommends initializing Engine off the main thread, closing it, using a writable cache directory where useful, and requesting optional GPU native libraries in the manifest.
- The Android LiteRT-LM skill recommends a single-thread owner for Engine/Conversation lifecycle and explicitly says not to put `.litertlm` files in APK assets.
- LiteRT-LM's Android sample/skill currently documents CPU/GPU LLM use; do not advertise NPU as generally supported without a device-specific native runtime test.

### 2.5 Firebase AI Logic — cross-device no-user-key fallback

Firebase AI Logic's Android Kotlin SDK currently uses Firebase BoM `35.3.0` and `com.google.firebase:firebase-ai`. A Kotlin call is:

```kotlin
val model = Firebase.ai(backend = GenerativeBackend.googleAI())
    .generativeModel("gemini-model-id")
val response = model.generateContent(prompt)
```

This avoids asking each NOUS user for a Gemini Developer API key. It does **not** remove the need for a project owner to provision a Firebase project, register Android app identity, include public Firebase configuration, enable the AI Logic backend and configure App Check. The Firebase API key in the app config is project identification/configuration, not a private Gemini key; do not describe it as a secret. App Check enforcement for Firebase AI Logic became automatic for new projects on 2026-11-02 according to Firebase documentation.

**Required before implementation:**
1. Owner-controlled Firebase project and package registration.
2. Production App Check provider (Play Integrity where distribution permits); debug App Check tokens only in local developer builds and never committed.
3. Firebase AI Logic Google AI backend enabled and project quotas reviewed.
4. Server-side rate/abuse controls, per-install quotas and request-size caps.
5. Free Only gate with explicit no-billing default. Firebase AI Logic has no service fee, but model inference quotas and pricing are separate; Spark free tier is limited, and Blaze enables pay-as-you-go charges.
6. Explicit privacy notice before cloud transmission; local-first routing remains preferred.
7. No fallback from Free to paid model or billing plan without owner approval.

**Decision:** Firebase AI Logic is the strongest candidate for a universal cloud fallback with no user-entered Gemini key. It cannot be completed responsibly without the actual owner project and App Check configuration. Keep the provider disabled until the owner-side setup and tests are complete.

## 3. Compression and performance techniques

### 3.1 Model weights and inference memory

| Technique | Benefit | NOUS application / risk |
|---|---|---|
| INT4 weight quantization | Roughly halves storage versus INT8 and quarters versus FP16 for weight tensors, subject to metadata/packing overhead | Current Qwen3 0.6B INT4 artifact is 347,251,840 bytes. Benchmark answer quality and instruction following, not just size. |
| Block-wise quantization (e.g. Q4 block32) | Better accuracy/packing trade-off than naive global scaling | The chosen Qwen artifact uses dynamic INT4 block-32 weights and FP32 activations. |
| KV-cache sizing/quantization | Controls memory growth with conversation length | Respect embedded 1,280-token cache. A longer context can increase RAM sharply; don't override model metadata. |
| Distillation | Smaller student model approximates a larger model | Consider only if a trusted, licensed, device-ready model is available. It requires benchmarked task quality; do not train or bundle weights ad hoc. |
| Structured decision models | Single-pass Boolean/Choice/Score avoids long free-form token decoding | Use GenAI Decisions API where supported for classification only; no security decisions. |
| Prompt/context compaction | Reduces tokens, latency, and memory | Keep recent relevant turns, summarize older context only with a verified summary and retain exact task state/provenance separately. |
| Session reuse | Avoids repeated engine/model initialization | Reuse a local Engine/session within a controlled lifecycle; serialize access and unload safely. |
| CPU/GPU/NPU dispatch | Selects hardware based on actual support | Probe and record backend; fallback only after a real initialization failure; avoid claiming NPU without QNN/QAIRT libraries. |

The 328 MiB dynamic INT4 Qwen3 GPU-composite model with a 4,096-token context is a candidate for a controlled A/B test, not an automatic replacement for the current NO-THINK artifact. It has different runtime/template behavior and memory characteristics. Test on the target Snapdragon device before switching.

FunctionGemma 270M is a tool-routing model, not a general chat model. Keep it separate from conversation generation and require a held-out 300–500-example task set, explicit abstention thresholds and zero unsafe tool dispatches before promotion.

### 3.2 APK, DEX, native libraries and assets

Current strengths:
- Full/Lite variants isolate LiteRT-LM native dependencies from Lite.
- Release minification and resource shrinking are enabled.
- ARM64 is the only normal ABI; x86_64 is a host-emulator test override.
- Build380 CI converts the largest brand PNGs to lossless WebP and checks a minimum combined saving.
- R8 usage/seeds reports are emitted.
- The broad data-package keep rule was removed in Build380, pending regression and release-minification evidence.

Next steps:
1. Compare Build378 and Build380 APK Analyzer reports by DEX, native libraries, resources, assets and other ZIP entries. Never claim a saving from source line deletions alone.
2. Inspect native `.so` duplication, ABI payload, debug symbols, unused backends and 16 KB ELF/ZIP alignment. R8 cannot shrink native binaries.
3. Keep model files out of APK/AAB. Store only downloaded models in app-private model storage and offer explicit delete/unload controls.
4. Use WebP/AVIF where supported for raster artwork; prefer vector drawables for simple icons. Lossless conversion is safe for logos; use lossy only for photographic assets with visual QA.
5. Avoid `material-icons-extended` if only a small icon subset is used; verify its actual contribution before replacing it with a curated icon set.
6. Keep dependency graphs reproducible and remove unused libraries only after usage search, dependency insight and tests.
7. Keep Full/Lite APKs separate for direct download. If NOUS later uses Google Play, consider AAB configuration splits and on-demand feature modules/asset packs. Play delivery does not help direct sideload installs and must not be a requirement for the user's no-key setup.
8. Do not compress native libraries in a way that forces extraction and increases installed storage just to reduce APK download bytes. Prefer 16 KB-compatible uncompressed/aligned native libraries on modern AGP.
9. Consider baseline profiles for startup and common interactions after GUI stability. Android's official overview reports about 30% faster code execution on first launch in many apps; this is a runtime/startup optimization, not APK-size reduction. Measure with Macrobenchmark before/after.

### 3.3 Network, battery and background work

- Use one hardened outbound networking stack with consistent DNS destination checks, HTTPS-only policy, bounded redirects, connect/read/overall timeouts, response-size limits and cancellation. Current Ktor and OkHttp usage must be checked for policy bypass and dependency duplication.
- Cache model catalogs and capability metadata with ETags/TTL; avoid polling. Use bounded backoff with jitter for transient network errors.
- Download large model files only after owner confirmation, default to unmetered/Wi-Fi, show exact bytes and allow cancellation. Verify size/hash before rename into the model vault.
- Do not keep an LLM warm in background. AICore Prompt/Decisions requests should be foreground-only. Use WorkManager only for durable, deferrable work that has explicit constraints; use a foreground service only for a user-visible long-running task.
- Use a single active inference at a time per local engine unless concurrency is explicitly supported and benchmarked. Release model memory on user request, memory pressure or safe lifecycle boundary.
- Bound max output tokens and tool-loop iterations. Avoid infinite retry loops, hidden model polling and repeated full-context prompt rebuilds.
- Measure idle battery with no active task and during a fixed 10-minute local inference scenario. Record CPU/GPU utilization, thermal state, RSS, tokens/sec, first-token latency and battery delta on the actual device.

## 4. Recommended engineering sequence and task assignments

### P0 — Build380 correctness and delivery (active)

**Owner/integration lead**
- Poll PR #210 exact-head Android Full/Lite CI and process-death/no-replay.
- Repair compile, lint, test or R8 failures on the same branch; keep all docs in sync.
- Resolve the remaining capability-catalog review thread only after the regression test passes.
- Do not merge until independent approval, exact-head green checks, current-main reconciliation and owner-device acceptance are all present.

**Local runtime engineer**
- Finish model-vault path containment tests (now added on PR #210).
- Audit Engine/Conversation serialization, close-vs-stream races, cancellation and session reuse.
- Add 16 KB ELF/ZIP alignment verification to CI and inspect every native dependency.
- Add actual local model load and one ordinary question to device acceptance; record backend, RAM, thermal and output.

**CI/release engineer**
- Verify APK artifact provenance, package/versionCode, Full/Lite identity, sizes and SHA-256.
- Compare APK Analyzer reports with Build378; report per-category deltas.
- Keep SBOM/OSV and R8 reports attached to the exact code SHA.

### P1 — No-user-key cloud coverage and dependency health

**Firebase integration engineer**
- Wait for owner Firebase project/App Check configuration.
- Implement Firebase AI Logic as a separate provider with no user key field, Spark/free-only default, rate limiting, explicit consent and no paid fallback.
- Add tests for missing config, App Check failure, quota, network loss and billing gate.

**Android build engineer**
- Produce a Gradle dependency report and inspect OkHttp/Ktor/coroutines/Compose version conflicts.
- Update Compose BOM from 2024.12.01 to 2026.12.00 in a separate branch; test phone and expanded GUI.
- Keep Kotlin 2.5 upgrade as a separate toolchain spike. Require KSP explicit compatibility and AppFunctions generation tests.

### P2 — Efficient local intelligence and model options

**On-device AI engineer**
- Prototype ML Kit GenAI Decisions API alpha1 as a non-authorizing intent classifier on Gemini Nano 4 devices only.
- A/B current Qwen3 0.6B INT4 NO-THINK against the newer 328 MiB GPU-composite Qwen artifact and Gemma 3 1B; compare task quality, startup, tokens/sec, peak RSS, thermals and idle/active battery.
- Evaluate GenAI Agent persistence/compaction only after API maturity and explicit host-side task-state validation.

**Interoperability engineer**
- Keep FunctionGemma proposal-only until its evaluation passes.
- Continue A2A/MCP and AppFunctions work under endpoint pinning, least privilege, bounded payloads and explicit owner approval. Never infer outbound AppFunctions privileges from ROLE_ASSISTANT.

### P3 — Distribution and long-term footprint

**Release/distribution owner**
- Decide whether to distribute only signed Full/Lite APKs or also a Play App Bundle. Do not assume Play Asset Delivery works for sideloaded APKs.
- Consider dynamic feature delivery only if a Play distribution is approved and it measurably reduces base install size.
- Preserve offline Full/Lite direct-download paths for users without Play services where possible.

## 5. Acceptance metrics

| Metric | Required evidence |
|---|---|
| Install without user API keys | Clean install test with no provider credential fields touched; one ordinary question succeeds on supported route |
| Keyless local AI | AICore runtime check or downloaded model; no hidden cloud egress |
| Cloud fallback | Firebase project + production App Check + Spark/free quota test; no user Gemini key |
| APK size | Exact Full/Lite APK size and category report tied to SHA |
| Native compatibility | All `.so` ELF segments and APK ZIP entries 16 KB aligned; 16 KB emulator smoke test |
| Local model | Verified model digest, successful engine load, ordinary Q&A, peak RSS, tokens/sec and thermal/battery test |
| Reliability | Full/Lite unit tests, lint, release R8, process-death/no-replay and restore tests |
| Security | No permission granted by model output; no paid route without owner approval; private model vault path containment |
| Idle efficiency | No periodic inference or unnecessary network polling; measured idle battery and wakeups |
| Delivery | Exact-main CI, artifact provenance, package/versionCode, SHA-256, device acceptance and Dropbox mirror verification |

## 6. Official and primary references

- Kotlin releases: https://kotlinlang.org/releases.html
- Kotlin Gradle compatibility matrix: https://kotlinlang.org/docs/gradle-configure-project.html
- Kotlin 2.5.0 release: https://github.com/JetBrains/kotlin/releases/tag/v2.5.0
- KSP releases: https://github.com/google/ksp/releases
- KSP quickstart (official Kotlin 2.5.0 + KSP 2.3.15 example): https://kotlinlang.org/docs/ksp-quickstart.html
- Android Gradle Plugin compatibility and release versions: https://developer.android.com/build/releases/about-agp
- Compose BOM: https://developer.android.com/develop/ui/compose/bom
- Android R8 optimization: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- R8 keep rules: https://developer.android.com/topic/performance/app-optimization/add-keep-rules
- Baseline Profiles: https://developer.android.com/topic/performance/baselineprofiles/overview
- 16 KB page sizes: https://developer.android.com/guide/practices/page-sizes
- Android App Bundles and on-demand delivery: https://developer.android.com/guide/app-bundle
- ML Kit release notes (2026-12-08): https://developers.google.com/ml-kit/release-notes
- ML Kit Prompt API: https://developer.android.com/agents/skills/device-ai/ml-kit-genai-prompt-api/references/get-started
- ML Kit GenAI Decisions API: https://developers.google.com/ml-kit/genai/decision/android
- Android on-device inference / Gemini Nano 4: https://android-developers.googleblog.com/2026/07/android-on-device-inference.html
- Firebase AI Logic Android setup: https://firebase.google.com/docs/ai-logic/get-started
- Firebase AI Logic generation API: https://firebase.google.com/docs/ai-logic/generate-text?platform=android
- Firebase AI Logic App Check: https://firebase.google.com/docs/ai-logic/app-check
- LiteRT-LM Android guide: https://developers.google.com/edge/litert-lm/android
- LiteRT-LM upstream releases: https://github.com/google-ai-edge/LiteRT-LM/releases
- LiteRT-LM Android artifact versions: https://mvnrepository.com/artifact/com.google.ai.edge.litertlm/litertlm-android/versions
- Qwen3 0.6B INT4 artifact/model card: https://huggingface.co/litert-community/Qwen3-0.6B-int4

**Research discipline:** recheck release pages before changing dependencies. Pin versions; never use `latest.release` for reproducible production builds. Re-run the full acceptance suite on the exact changed SHA.


## 11. Source-level implementation audit — 2026-12-17

This section supplements the release survey with a direct comparison of the current Build380 candidate and Google's current Android sample implementations. These are engineering findings, not device-acceptance claims.

### 11.1 Existing Android sample: Google AI Edge Gallery

Reference implementation:
- https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/ui/llmchat/LlmChatModelHelper.kt
- https://github.com/google-ai-edge/gallery/blob/main/Android/src/app/src/main/java/com/google/ai/edge/gallery/common/metrics/MetricsTracker.kt
- LiteRT-LM v0.20.1 API source: https://github.com/google-ai-edge/LiteRT-LM/blob/v0.20.1/kotlin/java/com/google/ai/edge/litertlm/Conversation.kt and Config.kt

Useful patterns observed:
- One single-thread executor owns native Engine and Conversation operations; this prevents UI-thread blocking and cross-thread lifecycle races.
- A chat session keeps a Conversation alive across turns rather than creating a new native conversation for every user message.
- Cancellation calls Conversation.cancelProcess() before closing the conversation. The v0.20.1 sendMessageAsync Flow wrapper uses callbackFlow and its awaitClose block does not itself cancel native generation; host code must cancel the native process.
- The sample measures time-to-first-token, prefill throughput, decode throughput and peak memory instead of judging performance by model file size or one anecdotal response.

Build380 now has a serialized LocalEngineSessionGate, dedicated dispatcher, cancellation-to-native-cancel handling, and cancellation-safe shutdown. This addresses the most important lifecycle hazards found in the comparison. However, LocalDeviceProvider.buildConversationPrompt() still flattens recent history into one text string with literal "User:"/"Assistant:" labels, uses only the last 12 nonblank messages without a total character/token budget, and does not filter tool-protocol messages. LocalEngineHolder still creates a new Conversation per request. This is a safe first baseline but is not yet the best prefill/KV-cache design.

**Assigned runtime follow-up (P1):**
1. Replace flattened role-labelled prompt text with structured LiteRT-LM Message.user()/Message.model() entries in ConversationConfig.initialMessages, keeping the latest user turn as the actual sendMessageAsync input.
2. Filter tool-call/tool-response protocol transcripts before constructing model history.
3. Bound retained history to the model's context budget and set an explicit maxOutputToken appropriate to the 1,280-token starter model. Prefer tokenizer-derived limits if a supported tokenizer API is exposed; otherwise use conservative, tested bounds and surface truncation.
4. Benchmark a reconstructed conversation against a persistent per-chat Conversation. Preserve deterministic process-death recovery; do not add a long-lived session until chat switching, cancellation, engine eviction and process restart are tested.
5. Add low-overhead per-request metrics: engine initialization time, TTFT, prefill/decode tokens per second, response length, selected backend, and peak/available memory. Sample only around inference; do not poll continuously in the background.

### 11.2 Qwen model choices: keep the current starter, benchmark the next candidate

The active Build380 download is the Apache-2.0 no-think file:
- https://huggingface.co/litert-community/Qwen3-0.6B-int4
- `qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm`
- 347,251,840 bytes; SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139`.
- Dynamic INT4 block-32 weights, FP32 activations, 1,280-token KV cache, prefill signatures 8/64/128/256/512/1024. The no-think variant is designed for short, direct responses and avoids the thinking-on template path.

The model card reports community measurements on a Galaxy S26 (Snapdragon 8 Elite Gen 5), not the owner's S23 Ultra: no-think GPU/OpenCL prefill 1,404–1,416 tokens/s, decode 44.2–50.0 tokens/s, TTFT 0.17 s, peak RSS 761–770 MB; CPU/XNNPACK decode 47.2–47.3 tokens/s and peak RSS 1,032–1,036 MB. GPU engine initialization was 2.7–5.6 s versus 0.9–1.3 s on CPU. Treat these as upstream reference data, not a NOUS or S23 Ultra benchmark.

A second candidate is available:
- https://huggingface.co/litert-community/Qwen3-0.6B
- `Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm`, 328 MiB, dynamic INT4 block-32, 4,096-token context, GPU composite operations and external weights. Its GPU path requires LiteRT-LM 0.19.0 or newer; the project currently pins Android AAR 0.20.1, which meets that minimum.
- Community tests on a Galaxy S26 report 1,024-token prefill at 3,442 tokens/s and decode at 81.4 tokens/s on GPU, but with a 2,048-token KV cache peak RSS around 2.0–2.1 GB. It is not a free speed win: the longer context and fused GPU composites cost materially more memory, and the standard Qwen3 template has documented typed-content/empty-message edge cases.

**Decision:** do not replace the 347 MB no-think starter until both artifacts are tested on the target S23 Ultra with the exact NOUS runtime and real prompts. The current model is a smaller-memory/short-context baseline. The 328 MiB artifact is a future A/B candidate for users with more RAM and a need for longer context. A vendor-specific MediaTek MT6993 NPU artifact also exists (992 MB, A16W8, 4,096 context); support requires verified MediaTek runtime/model compatibility and must not be inferred from a generic NPU label.

### 11.3 Accelerator policy

Build380 now gates Qualcomm NPU use on three facts: a Qualcomm SoC, the required packaged QNN/QAIRT libraries in the app's nativeLibraryDir, and a model filename/variant matching the exact SM#### SoC. If those facts are absent, AUTO selects GPU then CPU. This is correct for the current Qwen starter and the Galaxy S23 Ultra: do not claim Snapdragon NPU acceleration merely because the phone has a Qualcomm chipset. The current model is not an SM8550-targeted QNN model, and no QNN runtime is packaged in the current app.

Future accelerator work must add explicit per-vendor/per-SoC model metadata, runtime-library checks, and a real device benchmark. Never infer NPU compatibility from a marketing brand, CPU architecture, or a generic `Backend.NPU` enum.

### 11.4 Android 17 local-network permission and MCP interoperability

The current app targets API 37 and declares `android.permission.ACCESS_LOCAL_NETWORK`. Android's official guidance says that starting in Android 17, apps targeting API 37+ must request this runtime permission before TCP/UDP traffic to LAN addresses; the enforcement applies to OkHttp and other networking libraries, not only raw sockets. A user-selected NSD service picker can avoid the broad permission for supported discovery flows; otherwise ask only when the owner connects a local service. Source: https://developer.android.com/privacy-and-security/local-network-permission

Source audit found two gaps in the current MCP path:
- `McpSdkConnectorClient.isSecureEndpoint()` accepts only HTTPS URLs with no explicit port. This excludes many user-hosted local MCP services that use a non-default port.
- The MCP connection path does not yet check/request ACCESS_LOCAL_NETWORK before attempting a private LAN endpoint.

**Assigned interoperability follow-up (P1):**
1. Add an explicit local-endpoint classification and a just-in-time API-37 permission gate before a LAN connection; do not request this permission on first launch.
2. Keep public endpoints HTTPS-only. Permit a local endpoint only after explicit owner selection/approval, and retain DNS rebinding protection, private-address validation, redirect blocking, endpoint pinning and timeouts.
3. Decide whether the first supported local mode is HTTPS on a custom port only, or whether a tightly scoped loopback-only HTTP exception can be supported without enabling global cleartext traffic. Do not set `usesCleartextTraffic=true` globally.
4. Consider Android 17's system-mediated NSD picker for discovery; it can grant access to a user-selected service without broad local-network permission. Do not scan the LAN silently.

### 11.5 Permission minimization and a verified SMS request-flow defect

The current Android source declares READ_SMS, RECEIVE_SMS, SEND_SMS, READ_CONTACTS and ACCESS_LOCAL_NETWORK. The phone-command UI currently nests the SMS permission request inside the contacts-permission branch: when an outcome requests SMS permission but not contacts permission, the SMS permission launcher is never invoked. This is a control-flow defect to repair with a regression test.

The current SMS permission array requests READ_SMS + RECEIVE_SMS + SEND_SMS together. Source search found no production call site for `DeviceCapabilities.sendDirectSms()`; outbound message actions use the Android SMS composer intent. Incoming notification summaries are handled by TextNotificationListenerService, not an SMS broadcast receiver. READ_SMS is used only for optional inbox context. Therefore RECEIVE_SMS and SEND_SMS appear unnecessary for the active flows and should be removed only after a full-repository call-site and manifest audit; keep READ_SMS an explicit optional capability or replace it with a notification-only experience where possible. This also reduces restricted-permission and Play policy exposure.

**Assigned permission follow-up (P1):**
- Move contacts, SMS and location permission launches into independent outcome branches and test each branch separately.
- Remove unused SEND_SMS/RECEIVE_SMS manifest declarations and the unused direct-send helper if the full call-site audit confirms no execution path depends on them.
- Preserve SMS composition through ACTION_SENDTO; request READ_SMS only when the owner explicitly asks to search the inbox.
- Prefer a system contact picker for one-off contact selection; keep broad READ_CONTACTS access an optional capability.
- Add a just-in-time local-network prompt for local MCP only. Do not add a first-run permission bundle.

### 11.6 Current branch snapshot and parallel work

Snapshot at 2026-12-17 05:42 UTC (refresh before any merge or release):
- Main: `6c360b88e494770e09a364e6989e048a12eaa951`; latest integrated app remains Build378 / 1.10.324 / code378.
- PR #210: current observed candidate head `2105b878e2cbb8ccc2d2d467ef1819256ae6a79f` at the time of the first status read; subsequent exact-head run was created after another branch update. The current PR head must be re-fetched before resuming. PR #210 remains branch-only, with Android Full/Lite and process-death checks in progress and no verified Build380 APK.
- PR #208: docs/research branch is ahead of the PR API's reported head by five commits. This ref/PR-head mismatch is a synchronization blocker; do not merge until the PR reflects the branch tip and docs/continuity pass on that exact head.
- PR #211: FunctionGemma is proposal-only and must not dispatch tools. It currently owns a separate LiteRT-LM engine; production integration must share an engine/memory arbiter or evict the chat model before loading a second model.
- PR #212: AppFunctions/assistant-role probing is diagnostics-only; it must not request assistant role or privileged cross-app permissions.

### 11.7 Assigned work queue

| Priority | Workstream | Acceptance evidence |
|---|---|---|
| P0 | Build380 exact-head Full/Lite tests, lint, R8, APK assembly, SBOM/OSV, process-death/no-replay | All exact-head checks green; APK package/version/size/SHA-256/provenance recorded |
| P0 | Repair continuity ledger and handoff to the actual live PR #210 head | agent-state.json, ACTIVE_HANDOFF and roadmap agree on main, candidate head, run IDs and status |
| P1 | Structured local-model conversation history, prompt bounds and output cap | Unit tests for role preservation, tool transcript exclusion, truncation, and real-device ordinary Q&A |
| P1 | Android 17 local MCP permission and endpoint policy | API-37 permission-denied/granted tests; HTTPS/private-address/DNS-rebinding tests; no global cleartext |
| P1 | Permission request-flow repair and dead SMS permission removal | Independent contacts/SMS/location permission tests; manifest/call-site audit |
| P1 | Firebase AI Logic managed cloud fallback | Owner-controlled Firebase project, production App Check, privacy consent, Free Only quota enforcement; no user Gemini key |
| P2 | Qwen model A/B and inference metrics | S23 Ultra measurements for TTFT, prefill/decode, peak RSS, initialization, battery/thermal and answer quality |
| P2 | FunctionGemma evaluation and memory arbitration | 300–500 held-out tasks, zero unsafe proposals, no automatic execution, bounded peak RAM |
| P2 | Kotlin/AGP/Compose modernization | Isolated canary with KSP/AppFunctions generation, R8, Full/Lite tests and size comparison |

No lane is marked complete by a research result alone. Physical-device measurements and exact-head CI remain separate acceptance gates.

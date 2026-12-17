# Android Agent Runtime Research — 2026-12-17

**Purpose:** identify dependable, no-manual-key routes for NOUS to use local Android intelligence and remote agents without surrendering owner control.

## Executive findings

1. **AICore / Gemini Nano remains the preferred zero-key local path when the device actually supports it.** Android's ML Kit GenAI stack runs Gemini Nano through the Android AICore system service. The platform manages model lifecycle and hardware acceleration; prompts are processed locally, can work offline, and do not incur per-request cloud charges. Availability is device/model dependent, so NOUS must probe runtime support rather than infer it from Android version or manufacturer.
2. **Native on-device function calling is now a real option, but not a trusted executor.** Google's current ML Kit function-calling documentation marks it experimental and requires Gemini Nano 4. The model returns structured tool-call proposals; the SDK does not validate or execute them. NOUS must route every proposal through its own typed capability catalog, authorization policy, idempotency controls, cancellation and result verification.
3. **The ML Kit Agent API is promising but preview-only.** It supplies an AgentRunner for multi-turn, goal-driven workflows with Gemini Nano. The current setup guidance requires Android 14+ and an eligible AICore Developer Preview or production Gemini Nano 4 device, Kotlin 2.1.20+, and minSdk 26+. It is not a universal baseline and must remain an optional adapter behind capability detection.
4. **LiteRT-LM is the best broad local-model fallback to evaluate.** Google's current Android documentation describes a production-oriented Kotlin runtime with GPU/NPU acceleration, multimodality and tool-use/function-calling support across Gemma, Qwen, Llama and Phi families. It still requires model downloads/storage, ABI/hardware compatibility and device benchmarking; it is not a tiny no-storage replacement for AICore.
5. **A2A and MCP should be complementary, not interchangeable.** A2A is the agent-to-agent delegation/discovery boundary; MCP exposes tools/resources to an agent. Both are remote/network surfaces and must be opt-in, authenticated, egress-restricted, capability-scoped and auditable. A discovered remote agent is not automatically trusted.

## Implications for current NOUS implementation

- Keep the current keyless-first provider selector and runtime detection. Never show Gemini Nano as ready until an actual availability probe succeeds.
- Retain a deterministic, model-independent trusted execution layer. Local Nano, LiteRT-LM, FunctionGemma, remote providers and remote agents may propose actions; none may directly execute Android actions outside the NOUS authorization/execution boundary.
- Keep Full-only LiteRT-LM/local-model support optional; Lite APK must remain lean and fully functional without bundling a large model.
- Add a device capability matrix to diagnostics: Android/API level, AICore package/service availability, model release/feature availability, AppFunctions caller eligibility, RAM/storage budget, accelerator availability, and explicit reason for each unavailable route. Avoid collecting unnecessary identifiers.
- Route simple/private/low-latency tasks to local inference when supported; use cloud/remote agents only when local capability is unavailable or the task needs remote knowledge, with clear owner-visible disclosure and network consent policy.
- Do not silently download large model files on mobile data or during idle. Ask before first large download; allow Wi-Fi-only and remove-model controls; record model size and storage footprint.
- Treat model output as untrusted input. Validate schema, allowed tool name, argument bounds, capability readiness, owner approval, replay key, cancellation and post-action verification.
- Expose no generic shell, arbitrary intent, unrestricted filesystem or unrestricted HTTP capability to a model.

## Compatibility notes

- The current published ML Kit device-support matrix does not list the Samsung Galaxy S23 among supported devices for direct Gemini Nano model access / agentic workflows; its Samsung Gemini Nano 4 list begins with Galaxy S25-family devices. Treat Gemini Nano availability on an S23 as **unconfirmed / likely unavailable for this API**, and rely on an explicit runtime feature probe rather than device-family assumptions. For an S23-class target, prioritize the existing LiteRT-LM Full-only path plus a truthful cloud fallback, while retaining a clean Lite experience. Recheck Google's matrix at build time because supported models change.

- The current mainline build configuration uses Kotlin Compose plugin 2.4.21, minSdk 26 and Android compile/target SDK 37. These meet the documented Kotlin/minSdk floors for the ML Kit Agent API, but they do **not** establish that the current device has Gemini Nano 4 or AICore preview enrollment.
- The app already includes Jetpack AppFunctions 1.0.0 and its KSP compiler. Preserve the existing runtime probe and caller-privilege distinction; AppFunctions discovery or service availability must not be represented as proof that an external caller is authorized.
- ML Kit function calling is documented as experimental and Gemini Nano 4-dependent. Keep behind a feature flag / adapter and do not make it the sole assistant route.
- The current PR #211 FunctionGemma prototype is a useful separate local proposal router, but it is not an executor and should not delay core assistant delivery.

## Research sources

- Android Developers — Gemini Nano / AICore: https://developer.android.com/ai/gemini-nano
- ML Kit GenAI overview and device support: https://developers.google.com/ml-kit/genai
- ML Kit function calling (experimental; Gemini Nano 4): https://developers.google.com/ml-kit/genai/prompt/android/function-calling
- ML Kit Agent API setup and prerequisites: https://developers.google.com/ml-kit/genai/agent/android/get-started
- Android Developers — build agentic workflows with Gemini Nano: https://developer.android.com/ai/gemini-nano/mlkit-agent-api
- Google AI Edge — LiteRT-LM overview: https://developers.google.com/edge/litert-lm/overview
- Google AI Edge — LiteRT-LM Android setup: https://developers.google.com/edge/litert-lm/android
- Google Cloud — A2A protocol overview: https://docs.cloud.google.com/agent-registry/a2a-protocol
- MCP authorization/client registration specification: https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/client-registration.mdx

## Recommended implementation order

1. Stabilize and merge the current trusted capability execution bridge and permission boundaries.
2. Finish the keyless assistant route selection and fallback regression coverage.
3. Implement a diagnostics-only AICore/Gemini Nano 4 function-calling capability probe; do not yet expose autonomous execution.
4. Prototype ML Kit Agent API behind a disabled-by-default runtime adapter and test on supported physical hardware.
5. Benchmark LiteRT-LM model sizes, cold-start, token latency, memory, battery and thermal behavior on the target ARM64 device before changing APK packaging.
6. Add A2A agent-card discovery only after remote trust, authentication, SSRF/DNS rebinding protection, egress labeling, consent and cancellation gates pass.

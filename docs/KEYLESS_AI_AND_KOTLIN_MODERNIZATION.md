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

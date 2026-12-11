# Build344 — Android library, code-size, energy and security research

**Date:** December 11, 2026  
**Base:** main / Build342, commit 94a515dfc98140321e04f41b0f5bb269f0f21be0  
**Status:** Research and staged modernization plan; no production dependencies changed.

## Executive decisions
1. Keep the verified Build342 Lite APK as inspection baseline (26,642,170 bytes); Full is 49,472,164 bytes.
2. Do not bulk-upgrade dependencies. Isolate upgrades, validate Full/Lite tests, lint, debug/release assembly, R8 evidence and device smoke tests.
3. Prioritize stale Compose BOM and AndroidX UI/runtime dependencies, then Ktor and Full-only LiteRT-LM.
4. Preserve Full/Lite separation. Heavy local model runtime stays Full-only; Lite must not acquire model runtime or weights.
5. Prefer official R8/D8/resource shrinking, dependency minimization, ABI control, baseline profiles and lazy model loading. Avoid packers and tools that rewrite DEX/R8 output.
6. Keep proactive work event-driven; no background polling, continuous sockets or always-on inference.

## Current dependencies and recommended actions

| Component | Current main | Official current evidence / recommendation | Action |
|---|---:|---|---|
| Android Gradle Plugin | 9.1.1 | Supports API 37; Gradle 9.3.1 is its default | Keep |
| Gradle wrapper | 9.3.1 | AGP 9.1.1 default | Keep |
| Kotlin Compose plugin | 2.4.21 | Current 2.4 patch; Kotlin 2.5.0 released Dec 2, 2026 | Keep 2.4.21 pending separate compatibility branch |
| Compose BOM | 2024.12.01 | Official setup recommends 2026.12.00; stable Compose UI/runtime 1.13.1, Material3 1.5.0 | Highest-priority isolated upgrade |
| Activity Compose | 1.10.0 | Official sample uses 1.13.0 | Upgrade with Compose BOM |
| Core KTX | 1.15.0 | Current stable Core 1.19.1; 1.20.0-rc01 is prerelease | Upgrade to stable 1.19.1 |
| Lifecycle | 2.8.7 | Current stable 2.11.1; 2.12.0 is alpha | Upgrade to stable 2.11.1 |
| WorkManager | 2.12.0 | Current stable 2.12.0; optional experimental work metrics and scheduler event hooks | Keep; evaluate metrics for measured telemetry |
| DataStore | 1.3.0 | Current stable 1.3.0; new datastore-tink AeadSerializer and baseline profiles | Keep; prototype datastore-tink separately before replacing custom fail-closed serializer |
| Tink Android | 1.24.0 | Current documented Android version; Tink says no app-specific ProGuard config is required | Keep; narrow app-added broad keep rule only after device crypto smoke test |
| Ktor | 3.5.2 | Official latest 3.6.2 (Nov 25, 2026) | Isolated patch upgrade; test streaming, cancellation, TLS, timeouts and tool calls |
| LiteRT-LM Android | 0.19.1 (Full only) | Upstream latest v0.20.2 (Dec 9, 2026) | Upgrade Full-only; benchmark GPU/NPU/CPU and model compatibility |
| MCP Kotlin SDK client | 0.16.0 | Official SDK supports client-only artifact, Streamable HTTP, SSE and WebSocket | Verify latest Maven tag/changelog before bump; retain client-only artifact |
| Coroutines Android | 1.9.0 | Current Kotlin toolchain has advanced | Resolve graph and test compatibility before upgrade |

## Cutting-edge Android agent integration

### AppFunctions
- Jetpack AppFunctions 1.0.0 is stable (Nov 18, 2026); 1.1.0-alpha01 exists.
- Android AppFunctions are available on Android 16+; this project already compiles SDK 37 and uses AGP 9.1.1.
- AppFunctions provide a system-discoverable on-device tool interface, analogous to an Android-native MCP surface. It complements—not replaces—the NOUS internal agent, capability registry, approval broker, MCP client and default-assistant role.
- Prototype only safe, non-destructive functions already exposed in NOUS UI: status, task-state inspection, preparing drafts and searches within explicitly selected content. Do not expose arbitrary shell, broad file access, unrestricted messaging or unapproved side effects.
- The Jetpack artifact 1.0.0 is stable, but the Android platform AppFunctions experience is still marked experimental and Connected Apps / Gemini system discovery remains preview-gated. Keep optional.
- AppFunction code runs on the UI thread by default; long-running work must be suspendable and move blocking work to an appropriate dispatcher.
- New functions should be disabled by default and enabled only after owner/session policy is verified. Disable them on lock, guest mode, owner-session expiry or emergency disarm. AppFunctions are a discovery/transport surface, not an authorization bypass.

### A2UI
- AndroidX A2UI Compose renderer is 1.0.0-alpha03 (Dec 2, 2026).
- It renders agent-described interactive surfaces through a registered native Compose component catalog without executing arbitrary agent-supplied code.
- Prototype separately with a fixed catalog, strict schema and payload limits, no arbitrary WebView/JavaScript, and owner approvals outside model-controlled UI. Do not add to Lite until size, accessibility and security tests justify it.

### Local reasoning
- LiteRT-LM v0.20.2 is a candidate Full-only runtime update. Keep model runtime and model files lazy-loaded/on-demand. Do not package large weights in either APK.
- Select CPU/GPU/NPU based on measured device capability and thermals. Record first-token latency, tokens/sec, peak native/Java memory, thermal state and energy per completed task where measurable.

## Code and APK compression
1. Preserve R8 full optimization, resource shrinking and proguard-android-optimize on release builds.
2. Narrow keep rules using R8 seeds, usage, mapping and why-kept evidence. Never remove a keep rule based only on compilation.
3. Keep arm64-v8a as the only current native ABI unless device telemetry proves another ABI is needed.
4. Keep LiteRT-LM Full-only; assert Lite dependency graph has no LiteRT-LM, native model runtime or model weights.
5. Consider replacing the broad material-icons-extended dependency with a generated icon subset only if dependency reports and APK diff prove meaningful savings.
6. Inspect runtime dependency graph and call sites for duplicate HTTP engines and redundant JSON/serialization stacks before removing OkHttp/Ktor/MCP transitive components.
7. Use Baseline Profiles for startup and critical journeys. They improve startup/runtime execution, not APK size; benchmark on a physical device.
8. Keep model weights external, quantized and opt-in; support pause/resume, hash verification, disk budget and deletion.
9. Measure release APK and installed footprint separately. Debug APK size is not representative of R8-minified release size.

## Energy strategy
- Event-driven input only: owner requests, enabled system events, durable task continuation and explicit schedules.
- Agent planner chooses a meaningful deadline or event-driven wait; no fixed heartbeat when there is no work.
- Use WorkManager for deferrable persistent tasks; it is not an exact alarm or always-running process. WorkManager 2.12 experimental metrics can measure worker duration and attempts.
- No continuous wake locks, polling sockets, frequent alarms, background model inference or automatic battery-optimization exemption.
- Active foreground session only for an explicit user-visible feature, with notification and stop control.
- Bound concurrency, context size, model tokens, retries and network bytes; use exponential backoff with jitter; cancel promptly when owner/session expires, user pauses or emergency disarm occurs.
- Measure idle drain over overnight and 24-hour windows on physical devices; report CPU time, wakeups, network bytes, job duration, process memory and battery delta against a no-NOUS baseline.

## Security and permission architecture
- Android OS permission state and NOUS owner capability grants are separate gates. Both must permit an operation.
- Preserve persistent allow, temporary allow, allow-once, persistent deny and temporary deny semantics. Deny and expiry take precedence over model/tool output. One-time grants are task-bound and consumed durably before side effects.
- Ask for Android permissions just-in-time for the capability actually used; never request every sensitive permission at first launch. Explain each permission and support NOUS-level deny/pause/expiry even where Android cannot revoke an OS permission directly.
- Re-audit manifest entries for SMS, call, contacts, camera, microphone, location, local network and REQUEST_INSTALL_PACKAGES against actual features. Restricted install-package permission needs a compelling legitimate use case.
- Review android:largeHeap=true using measured Java/native heap data; do not use it to compensate for unbounded model memory.
- Keep backup disabled for sensitive state, use Android Keystore-backed purpose-bound AES-GCM, authenticated encryption, fail-closed corruption behavior, bounded serialized input, strict schema validation and atomic one-time grant consumption.
- Keep exported components minimal; use signature/system permissions where appropriate, non-exported providers/services, explicit URI grants, package visibility allowlists, TLS, cleartext disabled and WebView origin allowlists.
- Add adversarial tests for malformed MCP responses, prompt injection, confused-deputy tool requests, path traversal, oversized payloads, replay, expired owner sessions, guest mode, duplicate delivery and corrupted encrypted state.
- Do not claim absolute hack-proof security. Target defense in depth, least privilege, auditable authorization and safe failure.

## Build and measurement gates
For each isolated dependency or shrink change:
- Full + Lite unit tests, Android Lint, debug APK assembly, release R8 assembly, dependency resolution report, SBOM, APK size/DEX/native-library diff.
- Install and smoke test Full/Lite on physical ARM64 Android.
- Verify owner login, settings, chat, assistant role, capability prompts, encrypted grants, provider streaming/tool calls, local inference, backup/restore, process restart and emergency disarm as relevant.
- Record APK hash, installed footprint, cold start, first interaction, battery delta, CPU time, memory and network.
- Merge only after exact-head CI and relevant physical-device gates pass.

## Official references
- AGP 9.1.1: https://developer.android.com/build/releases/agp-9-1-0-release-notes
- Compose setup/BOM: https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler
- Compose release notes: https://developer.android.com/jetpack/androidx/releases/compose
- Core: https://developer.android.com/jetpack/androidx/releases/core
- Lifecycle: https://developer.android.com/jetpack/androidx/releases/lifecycle
- WorkManager: https://developer.android.com/jetpack/androidx/releases/work
- DataStore: https://developer.android.com/jetpack/androidx/releases/datastore
- Ktor: https://ktor.io/docs/releases.html
- Tink: https://developers.google.com/tink/setup/java
- LiteRT-LM: https://github.com/google-ai-edge/LiteRT-LM/releases
- MCP Kotlin SDK: https://github.com/modelcontextprotocol/kotlin-sdk
- AppFunctions: https://developer.android.com/ai/appfunctions
- AppFunctions setup: https://developer.android.com/ai/appfunctions/add-appfunctions
- A2UI Compose: https://developer.android.com/jetpack/androidx/releases/a2ui-compose
- R8: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- Baseline Profiles: https://developer.android.com/topic/performance/baselineprofiles/overview
- Android security: https://developer.android.com/privacy-and-security/security-best-practices
- Network Security Config: https://developer.android.com/privacy-and-security/security-config
- Background tasks: https://developer.android.com/develop/background-work/background-tasks
- Android 16 job/FGS quotas: https://developer.android.com/develop/background-work/services/fgs/changes

# NOUS capability permissions, power and security engineering plan

**Date:** December 11, 2026  
**Status:** Research and design baseline; staged implementation required.

## 1. Product objective

NOUS is an Android-native agent. Foundation models (Gemini, OpenRouter models, local LiteRT-LM, and other providers) are replaceable reasoning engines. The differentiator is the native capability broker: it understands an owner task, selects the smallest legitimate Android capability, asks for authorization when required, performs the action within policy, and records verifiable evidence.

Broad capability is not equivalent to unrestricted authority. Android's sandbox and owner policy remain separate enforcement layers.

## 2. Permission model: OS grant plus NOUS authorization

A single Boolean permission flag is insufficient. Every capability must have two independent states:

1. **Android system state** — not declared, denied, granted, restricted, or special access enabled. This is always rechecked immediately before use because the user or OS can revoke it outside NOUS.
2. **NOUS owner policy** — denied, allowed once, allowed for a bounded session, or explicitly allowed persistently. An owner can also set a temporary or permanent NOUS-level denial.

Effective access is the intersection of both states, plus task-specific policy:
- OS grant absent => deny and explain the supported Settings/runtime path.
- NOUS policy denied => deny even if Android permission is granted.
- Session/temporary grant expired => deny and require re-authorization.
- Owner session expired, guest mode, lock, emergency disarm, package denylist or policy conflict => deny protected action.
- A grant for one capability never implies a grant for another capability.

NOUS may provide a master **Enable selected capabilities** setup flow, but it cannot silently grant Android permissions. Runtime permissions require Android system prompts; special permissions require a trip to the relevant Settings screen; accessibility and notification-listener access are separately enabled by the owner in system settings. The UI must show progress and let the owner skip any item.

## 3. Granular permission registry

Create a single typed registry as the source of truth for UI, preflight checks, audit and diagnostics. Each entry should include:
- Stable capability ID and user-readable name
- Exact Android permission(s) or special-access mechanism
- Permission class: normal, runtime, special Settings access, system-bound service, role/default-handler, or user-selected URI grant
- Minimum scope and purpose
- Data sensitivity tier
- Feature dependencies and graceful fallback
- OS grant checker / Settings intent strategy
- NOUS owner-policy state and optional expiry
- Last checked / last used timestamp, without logging private payloads
- Risk notes and whether an extra per-action approval is mandatory

Initial capability families:
- Device basics: battery, network, clock, vibration (many are permission-free)
- Location: coarse/fine; foreground first; background only for a specific justified feature
- Camera and microphone: only while user invokes capture/voice; never silently open
- Contacts: read access only when a contact-related task needs it
- Telephony/SMS: separate read, receive, send, and call capabilities; each must be independently controlled and reviewed against distribution policy
- Notifications: owner-enabled notification-listener special access, with per-app/category filters and private-preview handling
- UI automation: accessibility service enabled by owner in Settings; narrow event types, package allowlist and timed arming; never request every event by default
- Files: Storage Access Framework and per-URI grants before broad storage permissions
- Bluetooth/local network: only for a connected-device/LAN task; scan/connect permissions separated by Android version
- Alarms: prefer inexact WorkManager scheduling; exact alarms only if an explicit feature qualifies
- Install packages: isolate and justify REQUEST_INSTALL_PACKAGES; never self-install silently
- Background operation: WorkManager by default; foreground service only for a true user-visible continuous session

Do not request a permission solely because it may be useful someday. Manifest declarations themselves increase review burden and, for sensitive permissions, policy risk. Each declaration needs an owner-facing feature, code path, test and documented necessity.

## 4. Android power budget: idle and per-task

### Idle target

- No timer/polling loop, periodic network ping, always-on WebSocket, continuous model inference, sensor subscription, or partial wake lock.
- No loaded model, embedding index, browser engine, MCP transport, provider client or large cache while idle.
- Event-driven callbacks only for owner-enabled capabilities; unregister listeners as soon as their feature is disabled.
- Persist compact task metadata, not full conversation context, in scheduler input.
- Coalesce compatible maintenance and apply network/charging/battery constraints when work can wait.
- Keep heartbeat opt-in and inexact; WorkManager periodic interval remains at least 15 minutes.
- Show truthful state: Ready, Scheduled, Waiting for Android, Active session, Paused, Needs owner attention.

### Per-task target

- Use the smallest capability and minimum data needed for the task.
- Prefer cached/last-known system information when sufficiently fresh; request a fresh sensor/network operation only when task quality requires it.
- Lazy-load model/provider/MCP/browser components; close response bodies, sockets, cursors, streams and temporary buffers after each work window.
- Bound concurrency, payload size, context window, retries, worker duration and memory.
- Use exponential backoff with jitter for transient failures; do not retry permanent policy/auth failures.
- Batch network work, compress structured payloads, stream large responses, and avoid duplicate downloads.
- Use local inference only when the device/runtime supports it and measured energy/latency is better than a free remote route; do not assume local always consumes less power.
- Record task-level elapsed time, bytes transferred, provider/model, inference mode, and battery delta where available. Battery delta is noisy and must be reported as an estimate, not exact energy attribution.

### Measurement protocol

Measure at least:
- Idle after first launch and after warm-up (screen off, no active tasks)
- Idle with each optional capability enabled independently
- Same task across remote Free provider and local model
- Same task with cold and warm app/process
- Wi-Fi vs cellular, screen on/off, charging vs battery
- Doze, App Standby, Battery Saver, low battery and OEM background restriction
- CPU time, wakeups, wakelock duration, network bytes, memory PSS/RSS, startup latency, task wall time, battery percentage delta and repeat count

Use Android Studio Energy Profiler / Power Profiler where available, Perfetto traces, Battery Historian, Macrobenchmark, and repeatable device-side scripts. Do not publish battery claims without repeated same-device controlled measurements and uncertainty bounds.

## 5. App size and code compression strategy

Current project already has Full/Lite product flavors. Lite excludes the Full-only LiteRT-LM dependency; keep this boundary and ensure Lite never packages large local-model runtimes or model weights.

Priority order:
1. Measure APK/AAB contents by ABI, DEX, resources, assets and native libraries; track Full/Lite size separately.
2. Keep release R8 minification and resource shrinking enabled; use optimized ProGuard config and remove broad keep rules.
3. Use resourceConfigurations and vector/drawable resources where appropriate; remove unused assets and duplicate fonts/images.
4. Audit transitive dependencies and remove or replace libraries that add large unused code/resources; avoid adding dependencies for one trivial helper.
5. Keep native libraries ABI-scoped; current app targets arm64-v8a. Preserve device compatibility as an explicit product decision before changing ABI support.
6. Keep model weights, large templates and optional connectors out of the base APK. Use user-initiated downloads with checksum/signature verification and clear storage controls only when necessary.
7. Consider Play App Bundle delivery and dynamic feature/asset delivery if Play distribution is adopted; do not assume these apply to direct APK sideloading.
8. Add size budgets and CI regression checks for Full/Lite APKs and native library totals.
9. Evaluate Baseline Profiles for startup and frequently used journeys; these improve execution performance but add a profile asset and are not a substitute for size reduction.
10. Keep debug APKs separate from release builds; debug variants are not evidence of optimized release size.

Avoid source minification tricks that reduce readability without reducing DEX/runtime cost. R8 operates on bytecode and reachability; source file count or compressed Kotlin text is not a meaningful APK-size metric.

## 6. Security engineering baseline

Use OWASP MASVS as a living verification checklist across STORAGE, CRYPTO, AUTH, NETWORK, PLATFORM, CODE, RESILIENCE and PRIVACY. A claim of "hack-proof" is not supportable; the target is layered resistance, fast detection, containment, and safe recovery.

### Authority and agent safety
- Separate model proposals from executable capabilities. A model never directly receives Android Context or raw platform authority.
- Tool/capability broker validates typed arguments, schemas, target package, scope, owner state, policy version, expiry, and provenance immediately before execution.
- Treat model output, webpages, notifications, imported files, MCP servers, clipboard and other app content as untrusted instructions/data.
- Prompt-injection defense is enforced in code: untrusted content cannot change tool policy, grant permissions, or approve actions.
- Exact-action owner approval for sensitive writes, external messages, purchases, account/security changes, destructive operations, permission changes and new grants.
- Durable idempotency journal: unknown outcome fails closed; no replay of consequential side effects without verified reconciliation.
- Emergency disarm cancels safe pending work and blocks new protected execution.

### Android platform and data
- Keep components non-exported unless there is a documented external entry point; validate every exported intent/deep link and reject malformed/oversized input.
- Use explicit intents and immutable PendingIntents where appropriate; signature permissions for app-to-app interfaces controlled by NOUS.
- Keep backups disabled for secrets and ensure extraction rules do not reintroduce sensitive files.
- Store secrets with Android Keystore-backed keys; use hardware-backed keys where available after checking security level; do not make StrongBox mandatory because it can be slower/unavailable.
- Encrypt sensitive local data, minimize retention, redact diagnostics, and never log tokens, message bodies, notification previews or full prompt context by default.
- TLS for every network route; enforce hostname verification and modern platform defaults. Pin only endpoints under NOUS control with a rotation/recovery strategy; do not hard-pin third-party provider infrastructure blindly.
- Keep provider credentials isolated by provider/account and redact all diagnostics. Free-only policy must be enforced by routing code, not prompt text.
- Verify imported model files, connector definitions, update packages and backups with cryptographic integrity checks and bounded parsing.
- Apply dependency pinning, SBOM generation, vulnerability scanning, secret scanning, reproducible build evidence and signed release provenance.
- Keep release signing keys outside repository and CI logs; use separate debug signing identities.
- Do not claim obfuscation prevents reverse engineering; it is a deterrent, not a security boundary.

### Accessibility and notification services
- Accessibility is powerful and must only be used for a legitimate assistive/general-purpose user feature, explicitly enabled by the owner in Settings. Avoid typeAllMask; subscribe only to needed events and allowlist packages.
- Notification listener is owner-enabled special access; default to minimal capture, filter packages/categories, redact previews, and keep private notification content out of worker diagnostics.
- Both services must stop or become inert when owner policy is disabled, guest mode is active, lock/disarm is triggered, or their grant is revoked.

## 7. Current audit findings to resolve

- Manifest currently declares location, phone/SMS, camera, microphone, contacts, Bluetooth, local-network, package-install and other permissions. Build a code-to-manifest traceability table and remove declarations with no active, owner-visible feature.
- Accessibility and notification-listener services are present; verify narrow event filters, settings disclosure, and immediate disable behavior.
- Application manifest currently sets `android:largeHeap="true"`; measure whether this is needed. Remove only after Full/Lite model and memory tests prove it safe.
- Full/Lite flavors already exist; Full alone includes LiteRT-LM. Keep model assets outside Lite.
- Release build already enables R8 minification and resource shrinking. Audit keep rules and report before changing them.
- MainActivity.kt is approximately 642 KB in the current source tree. Continue extracting feature modules/screens incrementally with tests; do not perform a risky rewrite or change user-visible layout in one step.
- Existing encrypted agent journal and fail-closed corruption handling are valuable; preserve them as mandatory agent safety invariants.

## 8. Delivery sequence

- Build337-A: idempotent background lifecycle reconciliation (separate implementation PR).
- Build337-B: durable task queue wake path with owner revalidation and idempotency.
- Build338: capability/permission broker and owner permission center.
- Build339: idle/task energy instrumentation and resource budgets.
- Build340: Full/Lite APK size audit, R8 keep-rule review, size budgets and lazy-loading.
- Build341: threat model, OWASP MASVS mapping, abuse-case tests and security regression gates.
- Build342: modularize MainActivity and expose the adaptive owner dashboard / permission center.
- Build343: device power and permission acceptance on a physical Android phone.

## References

- Android background work: https://developer.android.com/develop/background-work
- Background restrictions: https://developer.android.com/develop/background-work/background-tasks/bg-work-restrictions
- WorkManager overview: https://developer.android.com/develop/background-work/background-tasks
- Android runtime permissions: https://developer.android.com/training/permissions/requesting
- Android special permissions: https://developer.android.com/training/permissions/requesting-special
- Accessibility service guidance: https://developer.android.com/guide/topics/ui/accessibility/service
- Android security best practices: https://developer.android.com/privacy-and-security/security-best-practices
- Android Keystore: https://developer.android.com/privacy-and-security/keystore
- R8 optimization: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- APK size reduction: https://developer.android.com/topic/performance/reduce-apk-size
- Baseline Profiles: https://developer.android.com/topic/performance/baselineprofiles/overview
- OWASP MASVS: https://mas.owasp.org/MASVS/03-Using_the_MASVS/
- OWASP MASVS Network: https://mas.owasp.org/MASVS/08-MASVS-NETWORK/
- OWASP MASVS Storage: https://mas.owasp.org/MASVS/05-MASVS-STORAGE/

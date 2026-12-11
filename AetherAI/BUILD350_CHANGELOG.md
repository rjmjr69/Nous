# Build350 — AppFunctions safe-exposure policy foundation

**Branch:** `integration/build350-appfunctions-safe-exposure-policy`  
**Base:** current `main`  
**Status:** policy foundation and unit tests; no Android AppFunctions service is registered.

## Scope

- Adds a pure Kotlin exposure policy for a future optional Android AppFunctions adapter.
- Requires Android 16/API 36+ at runtime, explicit owner-unlocked non-guest session, explicit feature enablement, a named allowlist, and a separate executable-tool name set derived from AgentToolRegistry entries with a non-null handler and AVAILABLE state.
- The Android integration guide currently requires compileSdk 37+ and Android Gradle Plugin 9.1.0+; current main uses compileSdk 37 and AGP 9.1.1, so the platform toolchain baseline is already met.
- Exposes only implemented, zero-cost, read-only tools with no capability requirements, Android permission requirements, or external connections.
- Filters local writes, external writes, destructive/financial actions, paid/unknown-cost tools and unavailable tools.
- Keeps AgentToolRegistry and its existing owner/session/approval checks as the execution authority.
- Adds no new manifest component, Android permission, KSP processor, AppFunctions runtime dependency, network path or background service.

## Research basis

Android documents AppFunctions as an Android-native tool-discovery and execution surface, available on Android 16+. The Jetpack AppFunctions 1.0.0 artifacts are stable, but the platform integration remains an experimental preview and Gemini Connected Apps requires separate preview enrollment. This branch intentionally starts with a dependency-free policy boundary before adding any Android service.

Official references:
- https://developer.android.com/ai/appfunctions
- https://developer.android.com/ai/appfunctions/add-appfunctions
- https://developer.android.com/jetpack/androidx/releases/appfunctions

## Required next gates

1. Full/Lite unit tests and lint.
2. Confirm whether AppFunctions KSP/compiler can be safely added without affecting Lite size or the current Kotlin/KSP toolchain.
3. Implement only status and other owner-safe read-only functions through a non-exported service, with owner/session revalidation at invocation time.
4. Add AppFunctionTestRule and API 36+ device tests; verify function registration with Android's app_function shell command.
5. Keep Connected Apps/Gemini discovery explicitly preview-gated; do not claim availability until enrolled and tested.
6. No AppFunction may bypass AgentToolRegistry, owner grants, exact-action approvals, idempotency or guest/lock invalidation.

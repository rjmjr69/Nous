# Android AppFunctions / Android MCP integration assessment — 2026-12-23

## Decision

**Evaluate AppFunctions as a narrow, optional NOUS interoperability adapter; do not make it a core execution dependency and do not assume a normal NOUS installation can invoke arbitrary third-party AppFunctions.** No application code or manifest change is proposed in this research-only checkpoint.

AppFunctions is Google's Android-native, OS-indexed tool interface. It allows an app to expose typed functions to trusted system agents and, where authorized, other callers. It is complementary to NOUS's existing MCP client and A2A transport, not a replacement for either. NOUS must remain the authorization and execution authority.

## Current state verified against official sources

- Android's AppFunctions overview describes it as an Android platform API plus Jetpack library that lets apps behave like on-device MCP tool providers. Android 16 / API 36 is the initial platform baseline; the API is not universally available on older or OEM-modified devices.
- The AndroidX AppFunctions release page lists **1.0.0 stable** and **1.1.0-alpha02** as of its December 16, 2026 update. Production evaluation should pin the stable 1.0.0 artifacts only; alpha behavior and evaluation helpers must not become a production dependency without a separate review.
- The platform API reference still characterizes App Functions as a beta/experimental preview feature. A stable Jetpack library does not mean the cross-app ecosystem or caller privileges are generally available.
- The official overview describes the discovery/execution model: provider declares functions and metadata; Android indexes schema; caller queries metadata and state; caller invokes a typed function. Discovery is not proof that a function is enabled, authorized, or safe to execute.
- The framework exposes provider-side AppFunctionService and caller-side AppFunctionManager. Jetpack's AppFunctionServiceEntryPoint/KSP approach can generate service plumbing and schema. The service is exported but protected by BIND_APP_FUNCTION_SERVICE so only the system binds it.
- Cross-package discovery/execution has permission and platform policy gates. Do not infer eligibility from a uses-permission declaration, Play installation, default-assistant selection, or Android API level alone. Treat third-party cross-app access as unavailable unless a supported target device/build explicitly grants it to the NOUS package.
- Google's Connected Apps Platform is a separate provider-publishing program for Gemini. Admission, Play Console configuration, tester eligibility and review do not grant NOUS caller privileges.

## Fit with the current NOUS architecture

NOUS already has its own capability registry, policy checks, owner-session gates, trusted executor, task journal/checkpoints, MCP client and A2A transport. Adding a second general-purpose dispatcher would create competing authorization and recovery authorities.

Recommended separation:

1. **NOUS as provider:** optionally expose a very small set of static, typed, low-risk AppFunctions that call existing NOUS handlers. Never export the internal registry, a generic execute-anything function, credentials, task replay, arbitrary shell/intent execution, or a generic agent delegation endpoint. Sensitive reads and writes must still go through the existing owner/account/confirmation policy at execution time.
2. **NOUS as caller:** keep cross-app AppFunctions off by default. Only discover a target after the OS confirms feature support; validate package, function identifier, schema and enabled state; map it to a NOUS-owned capability descriptor; re-check owner authorization immediately before invocation. Fail closed on missing, disabled, stale, revoked or unauthorized functions.
3. **MCP remains the portable protocol:** use the existing MCP client for remote/server capabilities and AppFunctions only for OS-mediated local Android interoperability. Do not label Android Studio's MCP server as a runtime API for installed NOUS.
4. **A2A remains explicit delegation:** do not turn AppFunctions into autonomous agent-to-agent proxying. NOUS still controls data disclosure, approval, task journal, idempotency and outcome reporting.

## Suggested staged experiment

- **Stage 0 — no dependency:** add a capability probe to the existing diagnostic surface only if it can be implemented without new broad permissions or destabilizing the Build380 behavior. Report supported, unsupported, or unknown; do not infer from handset model.
- **Stage 1 — provider-side proof:** on a dedicated experimental branch, expose one harmless, read-only function such as “get NOUS capability summary” using the stable Jetpack 1.0.0 API. It must return bounded, non-sensitive metadata and no credentials, conversation content or owner data. Keep it disabled unless the user explicitly enables the feature.
- **Stage 2 — caller-side proof:** only on an explicitly supported/authorized test device, discover one test app's harmless function, check live enabled state, validate its schema and call it through the existing NOUS capability authorization layer. Do not add a blanket permission request as a substitute for platform authorization.
- **Stage 3 — acceptance:** test unsupported devices, API 36/37+ behavior, profile/user restrictions, package removal/update, schema drift, disabled functions, revocation, malformed arguments, cancellation and duplicate invocation. Record the exact device/build and whether the OS actually authorized cross-app access.

## Acceptance and security invariants

- AppFunctions discovery is availability metadata, never consent.
- Function descriptions, parameters and results are untrusted input/output.
- No model-generated function call can create or elevate a NOUS permission grant.
- Owner session and per-action approval are revalidated at the execution boundary.
- Sensitive data is not exposed in function metadata or diagnostic output.
- No automatic retries for non-idempotent writes after timeout/cancellation/unknown outcome.
- No new background polling, wake locks, or always-on discovery.
- The existing MCP/A2A registries and task stores remain the only authorities for their respective domains.
- A prototype is not a shipped capability; require exact-SHA tests, size/permission review, and device acceptance.

## Sources

1. Android Developers — [Overview of AppFunctions](https://developer.android.com/ai/appfunctions)
2. Android Developers — [Add the AppFunctions API to your app](https://developer.android.com/ai/appfunctions/add-appfunctions)
3. AndroidX — [AppFunctions release notes](https://developer.android.com/jetpack/androidx/releases/appfunctions)
4. Android API reference — [android.app.appfunctions](https://developer.android.com/reference/android/app/appfunctions/package-summary)
5. AndroidX API reference — [AppFunctionManager](https://developer.android.com/reference/androidx/appfunctions/AppFunctionManager)
6. Google Developers — [Connected Apps Platform MCP server developer guide](https://developers.google.com/connected-apps/mcp)
7. Google Developers — [Connected Apps Platform policies](https://developers.google.com/connected-apps/connected-apps-policy)

Research status: official docs reviewed via Firecrawl developer index, Parallel web research, and Context7 AndroidX API snippets on 2026-12-23. This document is an architectural assessment, not proof of device availability or caller authorization.

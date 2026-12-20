# Google ADK Kotlin 2.2.0 spike results

**Status:** isolated research only. ADK is not selected for production and must not replace the existing NOUS runtime.

## Current exact-head baseline — PR #247

Baseline head before the current security/test refinement: `42846ae62360bd6067a041c88191ca097976a4fd`.

- Android CI run [50575860552](https://github.com/rjmjr69/Nous/actions/runs/50575860552) completed the Full/Lite unit tests, lint, R8, APK assembly, APK-size gates and CycloneDX generation successfully; the overall job failed at OSV because the **test-only** dependency graph contained `io.opentelemetry:opentelemetry-api:1.62.0` (GHSA-ccrj-v5v8-6x8h; fixed in 1.67.0).
- The current Lite APK was 28,952,716 bytes against 29,360,128 (407,412 bytes of headroom). Full was 50,005,126 bytes against 57,671,680 (7,666,554 bytes of headroom).
- The exact PR diff keeps ADK in `testImplementation`; there is no production Kotlin call site. The ADK and Koog test-only APKs had byte-identical ZIP entry contents, confirming the frameworks are not changing runtime APK contents in this scope.
- The original `implementation` attempt did fail at `:app:mergeFullReleaseJavaResource` due duplicate `META-INF/INDEX.LIST` resources from Google auth transitive dependencies. Moving the dependency to test scope is the correct isolation, not adding broad packaging exclusions.

The current commit pins the test-only OpenTelemetry API/context to 1.67.0 and adds a deterministic owner-approval-gate node to the workflow test. Exact-head CI is pending.

## What ADK could add to NOUS

- Stable Kotlin workflow graphs with sequential, parallel, conditional and loop nodes; sub-agents; retries/timeouts; user-input gates; and live workflow execution.
- A Kotlin Multiplatform core with an Android target. ADK 2.2.0 also provides an Android LiteRT-LM module, which is worth a separate compatibility spike because NOUS already has a LiteRT-LM runtime.
- Android session and AppSearch integrations exist, but NOUS must keep its encrypted `AgentJobStore`, `AgentTaskCheckpointStore` and `SecureKeyVault` authoritative. Do not adopt a plaintext/default Room session store as the source of truth.
- The ADK A2A module currently declares a JVM target rather than an Android target; do not count it as Android A2A interoperability. NOUS's existing A2A/MCP adapters remain the Android interoperability path until separately verified.
- ADK's Android core declares the MCP Kotlin client as compile-only, so compatibility with NOUS's existing `kotlin-sdk-client:0.16.0` must be verified before any runtime integration.

## Initial failure and source-level diagnosis

The first runtime-scoped ADK attempt failed at `:app:mergeFullReleaseJavaResource` because three Google auth-related transitive dependencies contributed duplicate `META-INF/INDEX.LIST` entries:
- `google-auth-library-oauth2-http:1.48.0`
- `api-common:2.64.0`
- `google-auth-library-credentials:1.48.0`

The current spike keeps the dependency test-scoped and does not mask the packaging conflict.

## Controlled test-scope experiment

- Keep `com.google.adk:google-adk-kotlin-core:2.2.0` on `testImplementation`.
- Pin test-only OpenTelemetry API/context to 1.67.0 pending exact-head OSV verification.
- Execute a deterministic workflow with an owner approval gate: denied execution must have zero side effects; approved execution must run exactly once.
- Do not add optional model/runtime modules yet. The next separate spike should measure the Android LiteRT-LM module's package size, startup/memory cost and model/tool behavior without changing production code.

## Acceptance

- Exact-head Full and Lite tests pass with the deterministic workflow and owner-approval gate.
- ADK does not appear in the production APK runtime dependency graph.
- APK size stays within existing budgets.
- SBOM/license/OSV checks pass.
- No production code path, credential store, permission authority, task store, approval flow or recovery policy is delegated to ADK.
- Compare the result against the existing NOUS runtime before proposing any further integration.

No production migration or merge is authorized by this experiment.

Official references:
- ADK Kotlin 2.2.0 release: https://github.com/google/adk-kotlin/releases/tag/v2.2.0
- ADK Kotlin modules: https://github.com/google/adk-kotlin/tree/v2.2.0

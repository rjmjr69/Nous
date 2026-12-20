# Google ADK Kotlin 2.2.0 spike results

**Status:** isolated research only. ADK is not selected for production and must not replace the existing NOUS runtime.

## Initial failure and source-level diagnosis

PR #247's first exact-head Android build failed at `:app:mergeFullReleaseJavaResource` because three Google auth-related transitive dependencies contributed duplicate `META-INF/INDEX.LIST` entries:
- `google-auth-library-oauth2-http:1.48.0`
- `api-common:2.64.0`
- `google-auth-library-credentials:1.48.0`

The source diff shows the only ADK use is `AdkWorkflowSpikeTest.kt` under `src/test`; there is no production Kotlin call site. The dependency was therefore incorrectly declared as `implementation`. The correct first experiment is to move it to `testImplementation`, not to exclude packaging resources from the production app.

## Controlled test-scope experiment

- Keep the deterministic ADK workflow test on the test classpath.
- Move `com.google.adk:google-adk-kotlin-core:2.2.0` to `testImplementation`.
- Do not add a packaging exclusion unless a future production integration actually requires ADK at runtime and a separate, justified packaging conflict is demonstrated.
- Rerun exact-head Full/Lite unit tests, APK assembly/size gates, SBOM/license/OSV and process-death/continuity checks.

If the test-scoped dependency cannot execute the deterministic test, record the exact missing runtime requirement and keep the spike blocked; do not promote the dependency to app runtime merely to make the test pass.

## Acceptance

- Exact-head Full and Lite tests pass with the deterministic ADK workflow test.
- ADK does not appear in the production APK runtime dependency graph.
- APK size stays within existing budgets.
- SBOM/license/OSV checks pass.
- No production code path, credential store, permission authority, task store, approval flow or recovery policy is delegated to ADK.
- Compare the result against the existing NOUS runtime before proposing any further integration.

No production migration or merge is authorized by this experiment.

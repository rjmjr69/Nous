# Google ADK Kotlin 2.2.0 spike results

**Status:** isolated research only. ADK is not selected for production and must not replace the existing NOUS runtime.

## Initial failure

PR #247's first exact-head Android build failed at `:app:mergeFullReleaseJavaResource` because three Google auth-related dependencies contributed duplicate `META-INF/INDEX.LIST` entries:
- `google-auth-library-oauth2-http:1.48.0`
- `api-common:2.64.0`
- `google-auth-library-credentials:1.48.0`

## Narrow packaging experiment

The only attempted remediation is an exact resource exclusion for `META-INF/INDEX.LIST`. It does not exclude classes, service descriptors, manifests, license notices, or other `META-INF` resources. The goal is to determine whether the conflict is only the optional JAR index metadata and whether Full/Lite packaging, tests, SBOM/license checks, OSV scan and APK size gates remain clean.

If the exclusion exposes additional duplicate resources or breaks service loading, revert it and keep the ADK experiment blocked. Do not broaden the exclusion to all of `META-INF`.

## Acceptance

- Exact-head Full and Lite builds/tests pass.
- Service descriptors and required resources remain present.
- SBOM, license and OSV checks pass.
- APK size stays within existing budgets.
- No production code path, credential store, permission authority, task store, approval flow or recovery policy is delegated to ADK.
- Compare the result against the existing NOUS runtime before proposing any further integration.

No production migration or merge is authorized by this experiment.

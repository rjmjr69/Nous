# NOUS agent framework spike results

**Status:** research only. No framework is selected for production and no existing NOUS runtime is to be replaced on the basis of these experiments.

## Decision rule

A candidate must demonstrate a measurable capability gain over the existing NOUS runtime while preserving owner authority, encrypted credentials, approval gates, task checkpoints, no-replay recovery, Free Only routing, Android compatibility and the Full/Lite size budgets. A dependency that is used only by a unit test must not be packaged into the app.

## Koog 1.4.0 — isolated API compatibility test

- PR: https://github.com/rjmjr69/Nous/pull/248
- The only Koog source use in the spike is `KoogWorkflowSpikeTest.kt`, under `src/test`; there is no production Kotlin source call site.
- Therefore `ai.koog:koog-agents:1.4.0` belongs in `testImplementation`, not `implementation`. This keeps the typed-graph API compatibility test while excluding the framework from the app runtime APK.
- Earlier PR248 Lite debug APK measurement: 33,025,438 bytes against a 29,360,128-byte budget (3,665,310 bytes over). The diagnostic report attributes 31,424,339 compressed bytes to DEX across 12 DEX files; this is a measured over-budget build, not yet a clean attribution of all excess bytes to Koog.
- Earlier PR248 SBOM: 441 components. A comparison with the Build391 candidate SBOM (316 components) found 148 component entries unique to the Koog branch, including 71 `ai.koog` entries and additional OpenTelemetry/Ktor/Kotlinx transitive components. This is a branch-to-branch comparison, not a controlled A/B size attribution.
- Next experiment: keep the Koog dependency test-scoped, rerun exact-head Full/Lite CI, and confirm both the Koog unit test and APK size gate. If a runtime integration experiment is later justified, isolate it in a dedicated research flavor/module and measure it separately.

## Google ADK Kotlin 2.2.0 — isolated Android packaging test

- PR: https://github.com/rjmjr69/Nous/pull/247
- The exact-head Android build failed at `:app:mergeFullReleaseJavaResource` because multiple Google auth dependencies contributed duplicate `META-INF/INDEX.LIST` resources.
- Do not hide the conflict with broad packaging exclusions. Any remediation must be narrow, preserve required service metadata, pass Full/Lite packaging, and include license/SBOM/OSV and APK-size review.
- No production migration is authorized.

## Production baseline and guardrails

The existing NOUS runtime remains the production baseline. The app's own `AgentJobStore`, `AgentTaskCheckpointStore`, tool registry, approval system, owner session, `SecureKeyVault`, provider router and recovery policy remain authoritative. An experimental framework may coordinate only through the existing allowlisted NOUS tools; it must not own credentials, permissions, approval or replay decisions.

## Current conclusion

Koog remains a useful API-compatibility experiment, but the current PR does not demonstrate a production integration benefit. Moving the dependency to test scope is the correct first step. ADK remains blocked on a real packaging conflict. Neither candidate is selected.

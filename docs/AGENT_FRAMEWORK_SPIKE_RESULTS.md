# NOUS agent framework spike results

**Status:** research only. No framework is selected for production and no existing NOUS runtime is to be replaced on the basis of these experiments.

## Decision rule

A candidate must demonstrate a measurable capability gain over the existing NOUS runtime while preserving owner authority, encrypted credentials, approval gates, task checkpoints, no-replay recovery, Free Only routing, Android compatibility and the Full/Lite size budgets. A dependency that is used only by a unit test must not be packaged into the app.

## Koog 1.4.0 — current exact-head baseline

- PR: https://github.com/rjmjr69/Nous/pull/248
- Baseline head before the current security/test refinement: `b3cc1341b9dc730e093572ec233e782a40b97b30`.
- Android CI run [50575775743](https://github.com/rjmjr69/Nous/actions/runs/50575775743) completed Full/Lite tests, lint, R8, APK assembly, APK-size gates and CycloneDX generation successfully; the overall job failed at OSV because the **test-only** dependency graph included Jackson 2.21.3 (multiple advisories; fixed in 2.21.7) and OpenTelemetry API 1.61.0 (fixed in 1.67.0).
- The current test-scoped Lite APK was 28,952,716 bytes against 29,360,128 (407,412 bytes of headroom). Full was 50,005,126 bytes against 57,671,680 (7,666,554 bytes of headroom).
- Earlier runtime-scoped prototype measurement was 33,025,438 Lite bytes, 3,665,310 over budget. That measurement is historical and was superseded by moving Koog to `testImplementation`; do not describe the current test-only branch as over budget.
- The ADK and Koog test-only APKs have byte-identical ZIP entry contents. The current PR diff changes only test dependencies, test code and documentation, so Koog is not present in the production APK at this scope.
- The current test only builds a graph; that is insufficient to demonstrate orchestration value. This commit adds `agents-test:1.4.0` and an actual deterministic tool-call test whose tool wrapper blocks side effects until the NOUS owner-approval gate returns true. It also pins test-only Jackson to 2.21.7 and OpenTelemetry API/context to 1.67.0. Exact-head CI is pending.

- Exact-head CI run [50593250421](https://github.com/rjmjr69/Nous/actions/runs/50593250421) exercised 878 Full unit tests and exposed one spike-test harness failure: Koog's mock tool executor could not resolve the test tool Args serializer because the app module had not applied the Kotlin serialization compiler plugin. This is a test setup gap, not a NOUS approval-gate failure. The isolated spike now applies Kotlin serialization plugin 2.4.21 at the app module; rerun Full/Lite, lint, APK and OSV gates before treating the tool test as passing.

## What Koog could add to NOUS

- Kotlin Multiplatform agent strategies and graph nodes, subgraphs, conditional/parallel routing, tool calls, retries and error handling, with a provider-neutral prompt-executor boundary.
- MCP and A2A client/server integrations are documented. Android target compatibility of the specific MCP/A2A artifacts still needs a separate compile/runtime spike; documentation presence alone is not proof that every integration artifact publishes an Android variant.
- Optional persistence can checkpoint state after nodes and supports a custom storage provider. That could help long-running Jarvis workflows, but it must adapt to NOUS's existing encrypted `AgentTaskCheckpointStore`, not create a second authoritative task store.
- Koog persistence rollback requires the application to provide rollback tools; it cannot automatically reverse SMS, calls, file writes or other external side effects. NOUS must keep its idempotency ledger and approval boundary authoritative.
- The optional persistence and MCP/A2A modules are not included in this current test dependency. Their size, Android compatibility, storage behavior and security impact remain unmeasured.

## Google ADK Kotlin 2.2.0 — comparison

- PR: https://github.com/rjmjr69/Nous/pull/247
- ADK provides Android-targeted Kotlin workflow orchestration and an optional Android LiteRT-LM module. Its current A2A module declares a JVM target only, so do not count it as Android A2A interoperability.
- The ADK core's Android session/Room and AppSearch integrations may duplicate NOUS's encrypted task/session stores; do not make them authoritative.
- ADK's first runtime-scoped attempt failed on duplicate `META-INF/INDEX.LIST`; its current test-only experiment passes packaging but still needs the test-only OpenTelemetry patch and exact-head OSV verification.

## Production baseline and guardrails

The existing NOUS runtime remains the production baseline. The app's own `AgentJobStore`, `AgentTaskCheckpointStore`, tool registry, approval system, owner session, `SecureKeyVault`, provider router and recovery policy remain authoritative. An experimental framework may coordinate only through the existing allowlisted NOUS tools; it must not own credentials, permissions, approval or replay decisions.

## Current conclusion

Koog remains a useful candidate for provider-neutral workflow orchestration, MCP/A2A interoperability and optional checkpointed execution, but the current PR does not yet demonstrate an end-to-end advantage over NOUS. The new deterministic tool-gate test and patched dependency versions are the next validation step. Keep Koog isolated; do not merge into production.

Official references:
- Koog 1.4.0 docs: https://docs.koog.ai/
- Testing and mock tool execution: https://docs.koog.ai/testing/
- Agent persistence: https://docs.koog.ai/agent-persistence/
- MCP integration: https://docs.koog.ai/integrations/model-context-protocol/
- A2A integration: https://docs.koog.ai/integrations/a2a/

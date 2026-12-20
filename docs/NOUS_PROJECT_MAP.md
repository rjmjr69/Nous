# Architecture research update — 2026-12-20

NOUS's product identity remains Jarvis. A framework may be adopted only as a replaceable execution substrate beneath the NOUS trusted control plane. NOUS retains provider routing, Free Only enforcement, owner access, capability discovery, approval grants, trusted tool dispatch, independent verification, task recovery, memory/privacy policy and UI.

The current leading framework candidate is Google ADK Kotlin 2.2.0; this is research, not a production dependency decision. MCP Kotlin client 0.16.0 is already present and remains the tool/context protocol. A2A is the remote-agent protocol. AppAuth/Custom Tabs + PKCE is the native OAuth/OIDC path. See [Jarvis runtime framework research (2026-12-20)](RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md) for the comparison, free-first assessment, known risks and staged test plan.

---

# NOUS Project Map

**Structure review:** 2026-12-15  
**Repository:** rjmjr69/Nous  
**Default branch:** main  
**Status source:** live GitHub refs, pull requests, workflow runs and artifacts. This map describes code ownership and architecture; it is not a live build dashboard.

**Current baseline:** Build378 / Android 1.10.324 / versionCode 378 / source `b3f969c62f8faea92257b52856cb43a7dbda673f`. Current open integration candidates and exact-head evidence are tracked in `docs/ACTIVE_HANDOFF.md`; forensic findings are in `docs/FORENSIC_AUDIT_2026-12-15.md`. Five PRs remain branch-only; none is currently merge-ready. Re-fetch live GitHub before acting.

## Repository layout

- **AetherAI/** — committed Android Gradle project; Full and Lite variants are built from this source tree.
- **.github/workflows/** — Android source CI, process-death/recovery validation, documentation hygiene and the read-only Penpot build.
- **ci/** — source-tree checks, APK-size auditing, supply-chain evidence generation and documentation-hygiene tests.
- **docs/** — canonical roadmap, project map, security checklist, build history and focused design/research records.
- **docs/archive/** — historical checkpoints and superseded handoffs. Archived files are evidence, not current instructions.

## Android application structure

The Android app lives in AetherAI/app/src/main/java/com/aetherai/app.

| Area | Primary responsibility | Key source |
|---|---|---|
| Application host and UI | Activity lifecycle, Compose screen composition, chat and settings entry points | MainActivity.kt |
| Agent runtime | Task planning/execution, task state machine, capability registry, tool schema/dispatch and trusted intent | agent/ |
| Owner authorization | Owner session, guest isolation, approval grants, exact-action authorization and idempotency | agent/ and data/ |
| Provider and routing | Gemini, OpenRouter, OpenAI-compatible providers, Pollinations, quota and routing policies | data/ |
| Credential and backup | Encrypted provider keys, backup envelopes, restore transactions and workspace persistence | SecureKeyVault.kt |
| Conversation persistence | Conversation storage, export and attachment handling | ConversationStore.kt, ConversationExporter.kt, PendingAttachmentStore.kt |
| Adaptive UI policy | Window-size policy, navigation destinations and adaptive attention/presentation | data/NousAdaptiveWindowLayoutPolicy.kt, data/NousNavigationPolicy.kt |
| Specialist UI | Work Center, agent tasks, research workspace and message rendering | agent/, ui/, RichMessageRenderer.kt |
| Device capabilities | Accessibility control, phone/SMS actions, notification listener and local-device providers | data/ |

## High-risk boundaries

These areas require explicit threat-model review and behavior-level tests for every change:

- **Credential vault and restore:** SecureKeyVault.kt. Unreadable or unauthenticated state must fail closed; no silent empty-store fallback or overwrite of recoverable data.
- **Owner authority:** OwnerAccessController, OwnerDataAccessGate, NousDeepControlGuard, capability grants and approval/idempotency state. UI booleans are never the authority.
- **External device actions:** PhoneCommandExecutor and NousAccessibilityControlService. Require least privilege, exact target/action approval, package allowlists, fresh state checks and durable audit evidence.
- **Network and provider credentials:** CredentialSafeHttpClient, NousEndpointDnsPolicy, MCP OAuth security and provider routing. Redirects, DNS rebinding, private-address access and secret leakage require negative tests.
- **Application updates:** AppUpdateManager. Require a digest tied to the selected release and verify bytes before installation.
- **Background work:** task/job/checkpoint stores and lifecycle coordinator. Process death, duplicate replay, cancellation and recovery require independent validation.

## UI architecture and direction

The active UI is Compose-based. The window-size and navigation policy objects and their unit tests already exist on main in `NousAdaptiveWindowLayoutPolicy` and `NousNavigationPolicy`. Build377 PR #155 adds a conversation-first header/navigation presentation and related UI refinements on top of those existing policies; it does not introduce the underlying policy objects. Continue building on the existing policies and avoid a parallel navigation system without a measured need.

The owner-approved direction is a minimal conversation-first interface: Chat and Tasks are the primary visible destinations; specialist destinations and controls are progressively disclosed through More or the active task context. Avoid a permanent dashboard, capability-card grid, crowded provider/routing chips and always-open diagnostics. Adaptive panes appear only when the current task provides useful supporting content.

## Build and verification

- **Android CI:** .github/workflows/build.yml. The workflow validates the committed AetherAI source tree, Full/Lite unit tests, lint, R8, APK assembly, size budgets, SBOM and evidence artifacts.
- **Process-death validation:** .github/workflows/agent-process-death.yml. A normal unit-test pass is not a substitute for process-death/replay evidence.
- **Documentation hygiene:** ci/check_docs_hygiene.py and ci/test_check_docs_hygiene.py, wired by .github/workflows/docs-hygiene.yml.
- **Penpot read-only bridge:** .github/workflows/penpot-readonly-plugin.yml. It must not push generated files to main or receive broader write permission than required.

A CI run proves only its exact source SHA and reported checks. After application code is merged, verify the main-branch workflow on the merge SHA, inspect the resulting Full/Lite APK metadata and checksums, and record physical-device acceptance separately.

## Canonical documentation

- [Repository entry point](../README.md)
- [Agent continuity protocol](AGENT_CONTINUITY_PROTOCOL.md)
- [Integration and acceptance policy](INTEGRATION_ACCEPTANCE_POLICY.md)
- [Machine-readable agent state](agent-state.json)
- [GUI research and direction](GUI_RESEARCH_AND_DIRECTION.md)
- [Roadmap and operating model](ROADMAP.md)
- [Security review checklist](NOUS_SECURITY_REVIEW_CHECKLIST.md)
- [Build and integration history](NOUS_BUILD_HISTORY.md)
- [GUI design-system draft](NOUS_GUI_DESIGN_SYSTEM_DRAFT.md)
- [Archive index](archive/README.md)

Older project-map snapshots are retained in docs/archive/NOUS_PROJECT_MAP_HISTORICAL_2026-12-12.md. They must not be used as current project instructions.

## Current architecture risks

- MainActivity.kt remains a large activity/composable host and is a primary source of merge conflicts. Extract independently testable UI state and feature modules incrementally; do not combine broad refactors with security remediation.
- The app has a broad device-permission surface. Keep each permission tied to a documented core capability, owner authorization and a negative test.
- The project has separate provider and MCP networking stacks. Apply the same credential, redirect, timeout and DNS policy to every stack.
- Mainline CI and GitHub branch protection are distinct. A passing workflow is not a merge barrier unless the repository rules require its check.


## 2026-12-20 research update — frameworks, existing auth and free-first safeguards

The full comparison and source audit are in docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md. The leading Android-native framework candidates are Google ADK Kotlin 2.2.0 (PR #247) and JetBrains Koog 1.4.0 (PR #248); Kiora is an architecture reference only because it has no stable release; LangGraph4j is JVM-only; Spring AI Agent is experimental/server-centric. No production framework is selected. Compare both spikes against the current NOUS runtime and choose only if they deliver a measurable net benefit.

Source audit confirms NOUS already has SecureKeyVault (Tink AES-256-GCM / Android Keystore), encrypted LinkedProviderAccount storage, ProviderAccountLinker PKCE, AgentJobStore, AgentTaskCheckpointStore and MCP Kotlin client 0.16.0. Do not add a second credential vault or task-recovery authority. PR #246's session registry remains provisional until reconciled with these existing stores.

OpenRouter identity/security findings are tracked in issue #249: preserve the returned user_id as a privacy-preserving account identity hash; correct the misleading Google badge; use exact constant-time OAuth-state comparison; verify the custom callback scheme; preserve existing Free Only/BYOK/zero-price safeguards; confirm free-router alias quota accounting. AppAuth is for standard OIDC providers, not a blind replacement for OpenRouter's provider-specific PKCE key-minting flow.

NOUS remains Jarvis and Free Only remains mandatory. A framework is only a replaceable workflow engine; NOUS retains owner authority, provider routing, Android permissions, allowlisted tools, task-scoped approvals, encrypted persistence, verification and no-replay recovery. No paid model fallback or automatic credit purchase.

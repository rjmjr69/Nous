# Current project map checkpoint — 2026-12-27

**Live main:** `112e4dbe94bca51975d0beaebeabbab14a146a21` (PR #345 merge). **Integrated application:** Build396 / 1.10.342 / versionCode 396; app source `b8192b8c1cf5da12113d2c55caa4c494c48263b3`. Exact-main Android, Docs Hygiene, Recovery Snapshot, process-death and Agent Continuity checks passed (52052733399 / 52052733371 / 52052733363 / 52052733415 / 52052733358). Build380 remains the protected owner-installed baseline; Build396 CI outputs are DEBUG_TEST_ONLY, not release or owner-device accepted.

## Current integration map

- **PR #345:** merged as `112e4dbe94bca51975d0beaebeabbab14a146a21`; Development Manager and Agent Recovery Snapshot workflows/validators are now on main.
- **PR #348:** current-main docs freshness/provenance audit; base `112e4dbe`, code checkpoint before ledger refresh `03dc572aaa2e892249626c4e2cb5f58eda5e8373`. Previous pre-README/project-map head `4f2d95b` passed Docs Hygiene and Agent Continuity; Android Full/Lite was still running. The current branch head has advanced with README/project-map reconciliation and requires fresh exact-head validation.
- **PR #347:** clean A2A/connected-agent workspace port, draft, old base `b1a036`, 5 ahead / 30 behind live main. Reconcile and rerun all exact-head checks before review/merge.
- **PR #346:** Gemini autonomous engineering worker, draft/disabled, old base `b1a036`, 76 ahead / 30 behind. Independent security approval and owner credential/billing verification remain mandatory.
- **PR #344:** narrow OpenRouter OAuth state validation, old base `b1a036`, 4 ahead / 30 behind; independent security review pending.
- **PR #337:** old-base docs gate, now draft/superseded by #348.
- **PR #283:** preserve divergent history; do not merge wholesale. Use #347 as the clean port.
- **PR #332:** SMS per-provider-attempt privacy implementation integrated; independent privacy review and Galaxy S23 acceptance remain pending.

The detailed current queue and exact run evidence are in `docs/ACTIVE_HANDOFF.md` and `docs/agent-state.json`. Earlier project-map sections below are retained as historical architecture notes; dated Build378/Build380 branch snapshots do not describe the current mainline state.

---

# NOUS Project Map

## Keyless startup and Full/Lite inference boundary — 2026-12-17

- Startup provider policy: missing credentials for the saved cloud provider fall back to keyless Gemini Nano without silently switching to another cloud service.
- On a qualifying unsupported-Nano or missing-local-model failure, Full offers a one-time owner-approved Qwen3 local setup path. It never downloads automatically.
- Full includes LiteRT-LM; Lite intentionally excludes the runtime, hides local model import/download controls and reports the limitation clearly. Gemini Nano remains runtime-gated and may work in either flavor on supported devices.
- The Qwen3 starter artifact is fixed-source, exact-size/SHA verified, app-private, Wi-Fi-first and owner-consented. The catalog remains read-only; model availability does not grant tool execution authority.


## Build380 candidate architecture — 2026-12-17

PR #210 is the active, unmerged integration candidate for keyless-first setup and unified interoperability. It introduces ML Kit Prompt API/AICore Gemini Nano as a runtime-gated local inference option, an optional owner-confirmed Qwen3 local model, a read-only catalog spanning local tools/provider metadata/Android AppFunctions/owner-reviewed MCP definitions, and serialized LiteRT-LM model lifecycle. Capability discovery does not grant permission or execution authority; the existing trusted runtime remains the only executor. Build378 remains the latest integrated release; Build380 is not yet validated for distribution.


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


## Interoperability and agent orchestration

NOUS owns capability discovery, policy, authorization, coordination and verification across local and remote systems. Existing providers, AgentToolRegistry, AgentTaskExecutor, NousAgentToolRuntime, McpSdkConnectorClient, McpToolApprovalStore, AppFunctions and Android intents are adapters or execution surfaces; they do not create independent permission authorities. The optional local agent-router candidate is FunctionGemma 270M through LiteRT-LM in PR #211, with owner-controlled model acquisition and a NOUS-specific evaluation gate; its Android CI passed but process-death infrastructure validation remains outstanding. The existing CapabilityManager.kt supplies CapabilityDescriptor and CapabilityGapAnalyzer; AgentToolRegistry.capabilityCatalog() projects local tools and NousCapabilityRegistry.kt describes Android permission surfaces. A unified read-only projection across providers, AppFunctions and MCP is implemented in PR #210 but is not yet on main; A2A and broader connected-service projection remain planned. A2A remote-agent support is also planned. Canonical mission: [Decision 0001](decisions/0001-interoperable-agent-orchestrator.md). Detailed compatibility and phased implementation: [Android Agent Bridge Research](ANDROID_AGENT_BRIDGE_RESEARCH.md).


## Live implementation checkpoint — 2026-12-17

The accepted interoperable-agent mission is documented in Decision 0001. PR #210 is the active Build380 consolidated candidate based directly on main; it includes the Build379 chat-reliability work formerly in PR #207 plus the unified capability catalog and keyless AI changes. Exact head, CI and review status are maintained in `docs/agent-state.json` and the top of `docs/ACTIVE_HANDOFF.md`. No PR #210 code is merged or device-accepted yet.

## Current live branch map — 2026-12-17

- **PR #210 — primary Build380 candidate:** includes the ordinary-chat reliability work from PR #207, unified capability catalog, Gemini Nano keyless local route, optional verified Qwen3 download, metered-data consent, R8 narrowing experiment and CI release-size measurement.
- **PR #211 — experimental FunctionGemma router:** Full-only local proposal model; no execution authority, no download UI, no license acknowledgement workflow and no physical-device validation. Cancellation and model-name checks are included; exact-head CI is running.
- **PR #212 — Android capability probe:** diagnostics-only ROLE_ASSISTANT / AppFunctions permission status. Android CI passed on source head 26b9c48; later documentation follow-up has exact-head CI running. Process-death previously failed due emulator com.android.phone ANRs, not a NOUS assertion.
- **PR #208 — accepted mission documentation:** its Decision 0001, AGENTS, README, ChatGPT instructions, continuity protocol, execution design, project map and Android bridge research were ported into PR #210. It is a documentation-only duplicate candidate for closure once final checks pass.
- **PR #204 / #205:** still contain unique security/restore and Gradle bootstrap work not included in PR #210. Keep these drafts preserved; do not close or delete until their unique changes are independently ported or superseded.
- **PR #207:** its complete head is an ancestor of PR #210. It is superseded by the consolidated PR #210 candidate.

## Unified capability catalog — PR #210

The unified catalog projects the existing AgentToolRegistry, ProviderCatalog, NOUS AppFunctions exposure policy and cached MCP definitions. It is read-only metadata: discovery does not grant execution, permission, owner approval or payment authority. AppFunctions include metadata listing plus bounded search and preview. MCP metadata is pinned by complete definition fingerprint; only host-authored Context7 and Penpot read-only workflows can be executable. Unknown or unpriced candidates remain visible for review but are not executable without a host adapter and explicit authorization. PR #209 was closed as superseded; its implementation is carried in PR #210.


## FunctionGemma local-router POC

PR #211 adds a Full-only on-demand CPU LiteRT-LM FunctionGemma inference adapter and a main-source owner-gated proposal router. It reuses the existing FunctionGemma 270M model-catalog entry, existing LiteRT-LM 0.20.1 dependency and existing AgentToolRegistry/NousAgentToolRuntime. The router never executes tools, requires one known read-only proposal and app-private model storage. Settings UI, dedicated model path persistence, download and MainActivity integration are not included yet. Exact head `cd7a0a71732897ccc4a7e8bd2f6b58305484208a`; Full/Lite CI and process-recovery tests are running.


## Live interoperability code map — 2026-12-17

- `agent/CapabilityManager.kt` — expanded capability metadata and deterministic fail-closed gap resolution (PR #210).
- `agent/UnifiedCapabilityCatalog.kt` — deterministic read-only source merge (PR #210).
- `agent/ProviderCatalogCapabilitySource.kt` — provider/model capability projection (PR #210).
- `agent/AppFunctionCapabilityCatalogSource.kt` — owner-authorized inbound NOUS AppFunctions projection (PR #210).
- `agent/McpCapabilityCatalogSource.kt` — cached MCP definition projection; only host-authored Context7/Penpot read-only adapters can be executable (PR #210).
- `agent/FunctionGemmaToolRouter.kt` — owner-gated local function proposal contract (PR #211).
- `agent/LiteRtFunctionGemmaInference.kt` and `FunctionGemmaToolRouterFactory.kt` under `src/full` — Full-only CPU LiteRT-LM inference, manual tool proposals, on-demand engine lifecycle (PR #211).
- `agent/FunctionGemmaToolRouterTest.kt` — fail-closed proposal tests (PR #211).
- A2A client adapter is not implemented yet. Evaluate the official A2A Java Android HTTP/SSE client against a minimal Ktor adapter before adding dependencies.


## Additional integration source map — 2026-12-17

- `agent/AndroidAgentCapabilityProbe.kt` (PR #212) — diagnostics-only AppFunctions API, service declaration, assistant role and permission probe; no requests or invocation.
- `agent/NousAppFunctionRuntimeBridge` — existing owner consent, AppFunctionManager enable/disable, durable revocation marker, owner session and guest checks; all functions disabled by default.
- `agent/BaseNousAppFunctionService.kt` — existing public read-only search and preview AppFunctions; routes through `NousAgentToolRuntime.executeReadOnlyCall`.
- A2A 1.0 client is not yet implemented. Initial implementation decision: use existing hardened Ktor rather than add A2A Java SDK until dependency and transport-security review is complete.

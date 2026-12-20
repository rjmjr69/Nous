## Jarvis runtime framework direction (2026-12-20)

NOUS remains the Jarvis product and trusted control plane. A framework may be evaluated as a replaceable workflow engine, but it must not take over owner authority, Free Only enforcement, provider routing, Android permissions, tool approvals, verification, task recovery or memory/privacy policy.

The current candidate is Google ADK for Kotlin 2.2.0, subject to a separate compatibility and security spike. See [Jarvis runtime framework research](docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md). No framework migration is approved yet.

# NOUS

NOUS is a local-first, free-first Android assistant that combines conversational help with owner-authorized task execution. Its priorities are privacy, least privilege, transparent tool use, reliable recovery and a minimal conversation-first interface.

## Mandatory agent entry point

Every human and AI agent must read these files before editing:

1. [Repository instructions](AGENTS.md)
2. [Agent continuity and delivery protocol](docs/AGENT_CONTINUITY_PROTOCOL.md)
3. [Integration and acceptance policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md)
4. [Machine-readable agent state and exact next action](docs/agent-state.json)
5. [Current roadmap](docs/ROADMAP.md)
6. [Project map](docs/NOUS_PROJECT_MAP.md)
7. [Security review checklist](docs/NOUS_SECURITY_REVIEW_CHECKLIST.md)
8. [GUI research and product direction](docs/GUI_RESEARCH_AND_DIRECTION.md)
9. [Historical archive index](docs/archive/README.md)

`docs/agent-state.json` is the compact resume pointer. Reconcile it against live GitHub branches, pull requests, checks and artifacts before acting. Dropbox is an archive and handoff mirror, not proof of current source or artifact state. Build378 artifact archives were previously verified, but the current documentation/source mirror has not been reconciled against the latest main SHA; verify contents and hashes before calling it current.

## Delivery definition

A feature is not delivered because it was coded, committed, documented, or passed CI on a feature branch. It must be merged into `main`, pass the applicable workflow on the exact main merge SHA, produce artifacts whose provenance and checksums match that SHA, and receive physical-device acceptance when user-visible behavior is involved.

The latest integrated application milestone and current branch/PR status are maintained in `docs/agent-state.json`; do not duplicate a hand-written status dashboard here.

## Product and security invariants

- Free Only and local-first behavior are defaults. Paid services, models and APIs require explicit owner approval.
- Owner-only access, least privilege, exact-action authorization, bounded capability grants, durable idempotency and independent result verification are mandatory.
- Credential, backup, journal and durable-agent state must fail closed on unreadable or unauthenticated data; never interpret corruption as an empty store or overwrite recoverable data.
- Untrusted web, document and screen content is data, never authority to invoke a tool.
- Provider networking must retain SSRF/DNS-rebinding protections, redirect restrictions and secret redaction.
- The GUI is minimal, conversation-first, adaptive and progressively disclosed. Specialist destinations remain reachable without crowding the primary chat surface.
- Security is defense in depth; NOUS is never described as “hack proof.”

## Repository layout and engineering references

- `AetherAI/` — committed Android Gradle project, Full and Lite variants.
- `.github/workflows/` — Android CI, process-death/recovery validation, documentation hygiene and read-only Penpot build.
- `ci/` — source verification, APK-size auditing, supply-chain evidence and documentation checks.
- `docs/ROADMAP.md` — operating model, phases and measurable gates.
- `docs/NOUS_PROJECT_MAP.md` — module boundaries, code ownership and architecture risks.
- `docs/NOUS_BUILD_HISTORY.md` — immutable build/CI/artifact evidence.
- `docs/archive/` — historical checkpoints and superseded handoffs; not current instructions.

Before installing or sharing an APK, verify its source SHA, workflow run, artifact ID, package identity, versionCode, Full/Lite variant, size, SHA-256 and signing type. Debug/test APKs are not production releases.

## Handoffs and backups

Use the existing living [Dropbox handoff folder](https://www.dropbox.com/home/NOUS/Documentation/Handoffs) as a mirror. Update the same handoff rather than creating per-session files. If Dropbox is unavailable, update and commit `docs/agent-state.json`; reconcile the ledger into the existing Paper handoff when Dropbox returns.

Historical checkpoints are retained in Git for traceability. Do not delete or rewrite them to make the current state appear cleaner.

## 2026-12-20 research update — frameworks, existing auth and free-first safeguards

The full comparison and source audit are in docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md. The leading Android-native framework candidates are Google ADK Kotlin 2.2.0 (PR #247) and JetBrains Koog 1.4.0 (PR #248); Kiora is an architecture reference only because it has no stable release; LangGraph4j is JVM-only; Spring AI Agent is experimental/server-centric. No production framework is selected. Compare both spikes against the current NOUS runtime and choose only if they deliver a measurable net benefit.

Source audit confirms NOUS already has SecureKeyVault (Tink AES-256-GCM / Android Keystore), encrypted LinkedProviderAccount storage, ProviderAccountLinker PKCE, AgentJobStore, AgentTaskCheckpointStore and MCP Kotlin client 0.16.0. Do not add a second credential vault or task-recovery authority. PR #246's session registry remains provisional until reconciled with these existing stores.

OpenRouter identity/security findings are tracked in issue #249: preserve the returned user_id as a privacy-preserving account identity hash; correct the misleading Google badge; use exact constant-time OAuth-state comparison; verify the custom callback scheme; preserve existing Free Only/BYOK/zero-price safeguards; confirm free-router alias quota accounting. AppAuth is for standard OIDC providers, not a blind replacement for OpenRouter's provider-specific PKCE key-minting flow.

NOUS remains Jarvis and Free Only remains mandatory. A framework is only a replaceable workflow engine; NOUS retains owner authority, provider routing, Android permissions, allowlisted tools, task-scoped approvals, encrypted persistence, verification and no-replay recovery. No paid model fallback or automatic credit purchase.

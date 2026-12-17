# NOUS

NOUS is an Android assistant and agent-orchestration project built around local-first, free-first, owner-controlled and privacy-preserving design. Its accepted mission is to discover legitimate capabilities, route work under explicit policy, obtain authorization, coordinate bounded execution and verify outcomes. The complete interoperable orchestration vision is a development target; availability varies by Android version, device support, configured integrations and the validation status of each feature.

## Governing product mission

The accepted mission and architecture are defined in [Decision 0001 — Interoperable Agent Orchestrator](docs/decisions/0001-interoperable-agent-orchestrator.md). The owner should not need to select a model, agent, protocol or application manually for ordinary tasks. NOUS owns capability discovery, routing, policy, authorization, coordination, verification and the unified conversation. Models and external agents are untrusted collaborators, never authorization authorities.

The implementation research and phased integration plan are in [Android Agent Bridge Research](docs/ANDROID_AGENT_BRIDGE_RESEARCH.md). The current keyless AI, Kotlin and Android runtime research is in [Keyless AI and Kotlin Modernization](docs/KEYLESS_AI_AND_KOTLIN_MODERNIZATION.md).

## Current implementation status

The current mainline app is Build378 / 1.10.324. It includes the existing Android assistant UI, provider routing, local-model import/runtime path in the Full flavor, bounded owner-approved tool execution, backup/restore and the current inbound AppFunctions/MCP foundations. Cloud-provider use may still require an optional account or credential; local model execution requires an imported compatible model. The app does not yet provide universal keyless cloud inference or unrestricted cross-app agent control.

Build380 work is in open PR #210, not main: keyless Gemini Nano where Android AICore supports it, an optional verified Qwen3 local-model download, and the unified read-only capability catalog. These are not released or device-accepted. FunctionGemma routing and outbound AppFunctions diagnostics are separate experimental PRs. See [the live handoff](docs/ACTIVE_HANDOFF.md) for exact heads and validation gates.

## 2026-12-17 development checkpoint

Build378 is still the latest verified mainline release. Build380 is being validated in PR #210. PR #211 FunctionGemma and PR #212 Android assistant/AppFunctions diagnostics remain experimental and are not enabled by default. The active handoff and machine-readable ledger are the source of truth for exact branch heads and CI runs.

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

## Keyless AI setup

New installs default to Android Gemini Nano through ML Kit GenAI where the device's AICore runtime supports it; no Gemini API key is required. Availability is checked at runtime and is not assumed for every Android phone.

For devices without Gemini Nano, **NOUS Full** includes the optional LiteRT-LM runtime and can download the verified Qwen3 0.6B INT4 starter model (about 347 MB). The owner explicitly approves setup; Wi-Fi is the default, metered downloads require separate approval, and the model is stored in app-private storage. No API key or model-hosting account is required. **NOUS Lite** excludes local model execution to keep the APK smaller; it explains this limitation rather than offering a model download it cannot run.

Cloud providers are optional advanced integrations. Credentials are never bundled, missing saved credentials fall back to the keyless route, remote data egress is disclosed, and Free Only remains the default. Physical ARM64 acceptance and exact Build380 CI/artifact verification are still required before this candidate can be called release-ready.


**Engineering checkpoint (2026-12-17):** Build380 application source checkpoint `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8`; Dropbox continuity mirrors: master revision 191, continuation revision 128. The Gradle 9.3.1 bootstrap now uses the official direct CDN after `services.gradle.org` returned HTTP 403. Check PR #210 for the live branch head and latest validation runs.

**Exact-source validation trigger:** application code checkpoint `7beaf12e27ffb626e2ff30e11cd769e17b11ecb9`; handoff/ledger checkpoint `a77b373e0c83b4ae622cea8342b7a090db58b02a`. This final README-only commit changes no application code; fresh CI must run on its resulting PR head.

**Latest validation trigger:** application-source checkpoint `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8`; handoff/ledger checkpoint `f78f935f92c703429539963251f0777e11f45cc6`. The following commit is documentation-only; fresh CI must validate this source checkpoint.

**Gradle CI repair checkpoint:** source commit `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8`; Gradle bootstrap/continuity checkpoint `b5e56f65a0fefde009b75da2a9b46fc126e3fd1e`. Gradle 9.3.1 now downloads from the official direct `downloads.gradle.org` host with the same pinned checksum; fresh CI must verify it.

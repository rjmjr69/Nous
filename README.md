# NOUS — Current Project Status

**Status date:** December 12, 2026  
**Repository:** [rjmjr69/Nous](https://github.com/rjmjr69/Nous)  
**Default branch:** `main`  
**Latest integrated app milestone:** Build376 — minimal welcome/navigation GUI merged through PR #153; Android version 1.10.322 / versionCode 335  
**Latest successful Android mainline CI:** [run #2742](https://github.com/rjmjr69/Nous/actions/runs/49006859064), on app source SHA `8e55ac3ed4d22be073891e35b7aa8b18297fa292`

> **Mandatory agent entry point:** Read [AGENTS.md](AGENTS.md), then [the Agent Continuity Protocol](docs/AGENT_CONTINUITY_PROTOCOL.md), [the Integration and Acceptance Policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md), and [the machine-readable resume ledger](docs/agent-state.json) before any work. The state ledger is the resume pointer; always reconcile it with live GitHub before acting.

## Current verified state

- Build376 is integrated, but it did not deliver the intended active-chat header. The owner reported that the installed app looked unchanged. The active-chat redesign is PR #155 / Build377, not yet integrated.
- Build376 reuses versionCode 335 / versionName 1.10.322. Build labels and Android package identity are separate facts.
- PR #155 current head `f802574cd81ec1668e93aea99a704c944d78d720`; exact-head Android CI #2807 is in progress. Prior run #2804 passed on an older head and is superseded.
- PR #156 current security P0 head `9d8af32aace3916721eca29800dd9e8593268ab7`; Android CI #2808 is in progress. Penpot bridge #74 passed. OSV previously found vulnerable Guava and JSON-java versions; verify the current SBOM/OSV result.
- PR #160 documentation archive/hygiene: Docs hygiene #8 passed; Android CI #2805 is in progress.
- PR #162 governance/GUI research overlaps with the governance files now committed on main. Preserve unique research and acceptance policy; do not duplicate or blindly merge.
- PRs #155 and #156 both edit MainActivity/build configuration. They must be reconciled in a tested integration candidate, not merged independently.
- Current main has documentation-only changes after app source SHA `8e55ac3`; no Android build is claimed for the current docs-only main head.
- Build376 GitHub Actions artifacts exist: Full/Lite APK archive #16630853316, source archive #16631131578, diagnostics #16630893074 and supply-chain evidence #16631550613. The APK archive is CI-verified but has not been downloaded and independently inspected in this session.
- Dropbox is not current: its latest verified archive set remains Build376 through run #2724. Run #2742 and Build377 run #2807 are not yet archived.

## Agent continuity and delivery rules

- Every agent must follow [AGENTS.md](AGENTS.md), [the continuity protocol](docs/AGENT_CONTINUITY_PROTOCOL.md), and [the integration acceptance policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md).
- [docs/agent-state.json](docs/agent-state.json) records the exact resume point, active PR heads, evidence gaps, owner gates and next action.
- A feature is delivered only after integration into `main`, exact-main CI, artifact provenance and applicable device acceptance.
- Never report a PR branch, stale CI, artifact filename, or planned action as a completed release.
- Every session ends with an updated state ledger and living handoff containing exact commit SHAs, evidence, unresolved issues and one executable next action.

## Product and security invariants

- Free Only is the default. Paid services, models, APIs and fallbacks require explicit owner approval.
- Owner-only access, least privilege, exact-action approval, bounded capability grants, durable idempotency and independent result verification remain mandatory.
- Credential, backup, journal and durable-agent state must fail closed on unreadable or unauthenticated data; never interpret corruption as an empty store or overwrite recoverable data.
- Provider networking must retain SSRF/DNS-rebinding protections, redirect restrictions and secret redaction.
- GUI direction is minimal, conversation-first, adaptive and context-revealed. Specialist destinations stay behind progressive disclosure.
- No claim of “hack-proof” security is made; use defense-in-depth and evidence-based security gates.

## Start here

1. [Mandatory agent instructions](AGENTS.md)
2. [Agent continuity protocol](docs/AGENT_CONTINUITY_PROTOCOL.md)
3. [Integration and acceptance policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md)
4. [Machine-readable resume ledger](docs/agent-state.json)
5. [Current universal assistant roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
6. [GUI research and acceptance direction](docs/GUI_RESEARCH_AND_DIRECTION.md)
7. [Project map](docs/NOUS_PROJECT_MAP.md)
8. [Living Dropbox handoff](https://www.dropbox.com/home/NOUS/Documentation/Handoffs)

## Build and release evidence

Build376 is the latest integrated app milestone recorded here; its CI validates source SHA `8e55ac3`, not later docs-only commits. Build377 remains a PR candidate. Build from the resulting integrated main SHA after the GUI/security integration gates pass. Record source SHA, workflow run, artifact ID, package identity, versionCode, Full/Lite variant, size and SHA-256. Physical ARM64 acceptance is separate from CI.

Historical checkpoints are historical evidence, not current status. Update canonical records rather than creating another competing status document.

## Delivery pipeline recovery — in progress

PR [#173](https://github.com/rjmjr69/Nous/pull/173) adds exact-main Full/Lite APK release delivery, provenance manifests and SHA-256 checksums, CodeRabbit advisory mode, and non-cancelling same-ref CI. Workflow validation passed on the PR; Android CI #2982 is pending on exact head `539aea95bb57132d1212e69c293464fe947e9eb3`. This is not merged and no new release/APK is published yet. Main remains `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`; latest integrated app is Build376 / 1.10.322 / versionCode 335. See [delivery recovery record](docs/DELIVERY_PIPELINE_RECOVERY.md) and [agent state](docs/agent-state.json).

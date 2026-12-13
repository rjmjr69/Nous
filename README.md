# NOUS — Current Project Status

**Status date:** December 12, 2026  
**Repository:** [rjmjr69/Nous](https://github.com/rjmjr69/Nous)  
**Default branch:** `main`  
**Latest integrated app milestone:** Build376 — minimal welcome/navigation GUI merged through PR #153; Android version 1.10.322 / versionCode 335  
**Latest successful Android mainline CI:** [run #2742](https://github.com/rjmjr69/Nous/actions/runs/49006859064), on app source SHA `8e55ac3ed4d22be073891e35b7aa8b18297fa292`

> **Mandatory agent entry point:** Read [AGENTS.md](AGENTS.md), then [the Agent Continuity Protocol](docs/AGENT_CONTINUITY_PROTOCOL.md), [the Integration and Acceptance Policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md), and [the machine-readable resume ledger](docs/agent-state.json) before any work. The state ledger is the resume pointer; always reconcile it with live GitHub before acting.

## Current verified state

- Main remains at `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`; latest integrated app source is Build376 at `8e55ac3ed4d22be073891e35b7aa8b18297fa292`, version 1.10.322 / versionCode 335. Mainline Android CI #2742 passed on that app source.
- Build376 did not change the active-chat header. This explains the owner's report that the installed GUI appeared unchanged. Do not repeat this diagnosis.
- **Combined Build377 + P0 security candidate:** PR #166, branch `integration/build377-security-p0`, exact head `1124607ef2bb3a301efa908e2afc5b3b28e9ca40`. It includes the new compact active-chat GUI, Chat/Tasks primary navigation, More destinations, routing dropdown, chat tips default off, versionCode 377 / versionName 1.10.323, vault security remediation and dependency upgrades.
- Exact-head Android CI #2832 (run `49023259362`) is still running Full/Lite tests, lint and APK assembly. Agent Continuity Gate #7 (run `49023259370`) passed. Penpot Read-Only Bridge #89 (run `49023259311`) is running. No combined candidate APK has been verified or delivered yet.
- Prior #2827 failed before Gradle because the machine-readable ledger had an invalid status enum value. This was corrected; #2828 was cancelled after subsequent documentation changes. #2832 is the current exact-head Android run.
- Original GUI PR #155 is closed unmerged/superseded; security PR #156 remains open but must not merge separately. PR #167 is an exact-content validation alias and must not merge separately. PR #166 is the sole integration candidate.
- Android AI bridge status: AppFunctions 1.0.0/KSP dependency and default-deny exposure policy are present, and NOUS has an Android assistant-role controller. No AppFunction service/metadata is registered yet. Gemini Connected Apps requires developer-preview enrollment. Samsung Automation Studio exposes Bixby/SmartThings/third-party API flows but is not a general Galaxy AI model API.
- Dropbox's latest archived APK set remains Build376. Build377 GUI branch artifacts and combined PR #166 artifacts are not yet archived/verified as a mainline release.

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


## Delivery pipeline remediation — Build378 integration

**Live audit: 2026-12-13 UTC.** Main remains `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0` with Build376 (1.10.322 / code 335) as its latest integrated app source. PR [#171](https://github.com/rjmjr69/Nous/pull/171) is the single Build378 candidate on `integration/build377-appfunctions-mcp`. Its prior exact-head SHA `e47ddea23d6b7c8ec7ef69bddb77751c6ed468b9` passed Android CI #2970, Agent Continuity #61, Penpot #162 and process-death #269. Those results do not validate later commits.

- Added `.github/workflows/release.yml`: after successful committed-source Android CI on main, it downloads that run's Full/Lite APKs, verifies package/version identity and APK signatures, writes SHA-256 and build provenance, and publishes a tagged GitHub prerelease. A manual dispatch builds/tests Full/Lite debug variants and publishes the same evidence.
- Release assets are explicitly labelled installable debug-variant previews unless a configured owner signing identity is present; they are not represented as Play Store production releases. The release tag binds the app version/build and source SHA. Existing tags are checked before assets are replaced on rerun.
- Added `.coderabbit.yaml` with `reviews.request_changes_workflow: false`. CodeRabbit continues to comment, but its review state is advisory. Findings still require independent disposition; CI and security acceptance remain mandatory.
- The connected GitHub integration cannot read or mutate branch-protection settings (the protection endpoint returns 403). No protection setting was silently changed. The owner must verify required exact-head CI checks, required conversation resolution, approval count zero for the solo-maintainer workflow, and admin enforcement in repository settings.

The release workflow is still branch-only until PR #171 merges. No GitHub Release or permanent APK download is claimed until the workflow runs successfully on a validated main commit.

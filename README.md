# NOUS — Current Project Status

**Status date:** December 12, 2026  
**Repository:** [rjmjr69/Nous](https://github.com/rjmjr69/Nous)  
**Default branch:** `main`  
**Latest verified application state recorded here:** Build365 — Android 1.10.322, versionCode 335  
**Latest successful main Android CI recorded here:** [run #2674](https://github.com/rjmjr69/Nous/actions/runs/48973248439)

> **Mandatory agent entry point:** Read [AGENTS.md](AGENTS.md), then [the Agent Continuity Protocol](docs/AGENT_CONTINUITY_PROTOCOL.md) and [the machine-readable resume ledger](docs/agent-state.json) before any work. The state ledger is the resume pointer; always reconcile it with live GitHub before acting.

## Current verified state

- The README's last recorded mainline application milestone is Build365. Do not treat later branch build numbers or Dropbox archives as integrated mainline builds.
- Main CI run #2674 is recorded as passing Full/Lite tests, lint, R8, APK assembly, size budgets and CycloneDX SBOM generation.
- Build376 Full/Lite APK, diagnostics, supply-chain evidence and source archives are present in Dropbox search results, but the current source SHA / APK hashes / archive contents have not yet been independently reconciled here.
- The GUI workstream branch `ui/build377-real-minimal-conversation-redesign` exists. Its exact head, diff, PR, checks and device acceptance must be verified before claiming delivery.
- The documentation reconciliation branch `docs/build377-build376-current-mainline-sync` exists. Reconcile it against the actual default branch before using its status claims.
- Historical roadmap and handoff checkpoints contain older build numbers and conflicting restrictions. Treat them as historical evidence unless live GitHub and the state ledger confirm them.

## Agent continuity and delivery rules

- Every agent must follow [AGENTS.md](AGENTS.md) and [docs/AGENT_CONTINUITY_PROTOCOL.md](docs/AGENT_CONTINUITY_PROTOCOL.md).
- [docs/agent-state.json](docs/agent-state.json) records the exact resume point, active branches, evidence gaps, owner gates and next action.
- A feature is delivered only after integration into `main`, exact-main CI, artifact provenance and applicable device acceptance.
- Never report a PR branch, stale CI, artifact filename, or planned action as a completed release.
- Every session ends with an updated state ledger and handoff containing exact commit SHAs, evidence, unresolved issues and one executable next action.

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
3. [Machine-readable resume ledger](docs/agent-state.json)
4. [Current universal assistant roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
5. [Project map](docs/NOUS_PROJECT_MAP.md)
6. [Development handoff](docs/NOUS_CONTINUATION_HANDOFF_2026-12-11.md)
7. [Build history](docs/NOUS_BUILD_HISTORY.md)
8. [Security review checklist](docs/NOUS_SECURITY_REVIEW_CHECKLIST.md)

## Build and release evidence

Build365 is the latest application build this README records as verified on main. Re-query GitHub Actions before producing or distributing a new APK. Record source SHA, workflow run, artifact ID, package identity, versionCode, Full/Lite variant, size and SHA-256. Physical ARM64 acceptance is separate from CI.

## Historical records

Historical build checkpoints, branch counts, CI run IDs and superseded integration plans remain in the dated documentation. They are historical evidence, not current status. Update the canonical records rather than creating another competing status document.

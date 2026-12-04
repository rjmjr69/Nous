# NOUS — Start Here

This is the canonical entry point for every NOUS development chat and branch.

## Mandatory reading

1. [Persistent Research and Evidence Standard](NOUS_RESEARCH_STANDARDS.md) — mandatory for every chat, fork and branch. Research must go beyond search snippets and prestigious sources: inspect original papers, standards, official documentation, source code, issues/PRs, industry engineering material and practitioner/community reports. Preserve minority leads, seek counterevidence and distinguish facts, research results, anecdotes, inference and hypotheses.
2. [Current master handoff](https://github.com/rjmjr69/Nous/blob/feature/build226-openrouter-endpoint-routing/docs/NOUS_MASTER_HANDOFF.md) — current branch map and build state.
3. [Universal Assistant Roadmap](https://github.com/rjmjr69/Nous/blob/feature/build226-openrouter-endpoint-routing/docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md) — product direction and engineering priorities.
4. [Build225 verification](https://github.com/rjmjr69/Nous/blob/feature/build226-openrouter-endpoint-routing/docs/NOUS_BUILD225_STATUS.md) — latest verified baseline at the time of this handoff.
5. [Build226 status](https://github.com/rjmjr69/Nous/blob/feature/build226-openrouter-endpoint-routing/docs/NOUS_BUILD226_STATUS.md) — endpoint-aware OpenRouter routing implementation and CI gate.
6. [Mobile-agent security research report](https://github.com/rjmjr69/Nous/blob/feature/build226-openrouter-endpoint-routing/docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_SECURITY_2026-12-03.md) — cross-app data exfiltration, capability authorization, source provenance and verified execution.

## Current engineering snapshot — December 3, 2026

- Latest verified build: Build225 / NOUS 1.10.179 / versionCode 225, run #601, 268 tests passed, CodeQL and Android Lint completed. APK SHA-256: 07057e2fc198cc874404ca07919d8b133bdc8177207ae785aaa35d5426df64e3. Phone acceptance remains pending.
- Active feature: Build226 endpoint-aware OpenRouter routing, branch feature/build226-openrouter-endpoint-routing, target 1.10.180 / versionCode 226. Full CI after the implementation patch is pending.
- Preserve separate workstreams for capability-aware task intake, Research Workspace encryption/source intelligence, OpenRouter tool execution, backup/restore, and durable agent jobs.
- One writer per branch. Do not overwrite parallel work. Reconcile and test before integration.
- Never claim APK/build/test success without fresh evidence. CI verification and owner phone acceptance are separate gates.
- NOUS is free-first/local-first. Paid API use requires explicit owner authorization. AI-generated add-ons are untrusted proposals and cannot grant themselves privileges or approve actions.

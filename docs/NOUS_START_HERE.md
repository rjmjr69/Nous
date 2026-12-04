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


## December 4, 2026 — Mobile-agent cross-app security research

New primary-paper research report: [MobiBound and MobileProbe](docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_EXFILTRATION_AND_TRAJECTORY_TESTING_2026-12-04.md).

Key consequences:
- Read access is not disclosure permission. Sending data to a second app, recipient or service is a distinct action requiring destination-aware authorization.
- Prompt-only constraints and task classifiers are not security boundaries. MobiBound measured residual cross-app exfiltration under every evaluated external defense.
- Security testing must verify whether data reached a receiving app independently of task completion.
- Environmental injection tests must be trajectory-aware: if a malicious surface was not encountered, classify the run as unexposed rather than resistant.
- Extend Build227 with typed provenance references, transformation-aware lineage, host-owned approval UI, destination-aware disclosure gates and cross-app outcome-oracle tests.
- Keep unknown provenance fail-closed for external destinations. Test clipboard, share sheets, URI grants, accessibility, notifications, OCR and semantic reconstruction as separate pathways.
- Context7 is now part of the persistent research protocol for version-sensitive library/API work; WorkManager scheduling delays define earliest eligibility, not exact execution time.

The report distinguishes arXiv evidence, Scite metadata-only coverage, secondary discovery results and NOUS-specific hypotheses. Do not claim complete defense until relevant adversarial tests pass.

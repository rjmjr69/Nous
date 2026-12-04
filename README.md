# nouse
Making AI Easy

## NOUS development

- Start with [docs/NOUS_START_HERE.md](docs/NOUS_START_HERE.md).
- Every development chat and branch must follow [docs/NOUS_RESEARCH_STANDARDS.md](docs/NOUS_RESEARCH_STANDARDS.md).
- The active development handoff and roadmap are maintained on the current feature branch; see Start Here for direct links.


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

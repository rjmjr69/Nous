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


## December 4, 2026 — New device-agent security findings

A second research report covers permission over-granting, Android accessibility-layer prompt injection, invisible screen content, screenshot races, authenticated ADB shell injection and trajectory-aware safety evaluation: [Mobile Agent Trust Boundaries and Device-Control Attacks](docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md).

Current build state:
- Build227 / 1.10.181: full CI passed; APK SHA-256 b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb.
- Build228 / 1.10.182: full CI passed; APK SHA-256 d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b.
- Build226 / 1.10.180: OpenRouter endpoint-routing branch remains blocked by a malformed compressed patch trailer; no APK produced by the current run.

Build229 is planned from the verified Build227 baseline: host-owned task-intent lock and untrusted-observation provenance. See Start Here for branch links and the persistent research standard.


Build229 design branch is now open: https://github.com/rjmjr69/Nous/tree/feature/build229-intent-observation-boundary. It is based on verified Build227 and is currently design-only; no runtime source changes or APK are claimed. The focus is immutable host-owned task intent, untrusted observation provenance and a production no-shell guard.


Security architecture references: [Add-on Security Model](docs/NOUS_ADDON_SECURITY_MODEL.md), [Agent Execution Design](docs/NOUS_AGENT_EXECUTION_DESIGN.md), and [Security Review Checklist](docs/NOUS_SECURITY_REVIEW_CHECKLIST.md). These now include the December 4 mobile-agent observation, permission and no-shell requirements.

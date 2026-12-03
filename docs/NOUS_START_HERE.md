# NOUS current project state — 2026-12-03

**Latest verified APK:** NOUS 1.10.168 / Build214 (versionCode 214), GitHub Actions run #463 — 48 test suites, 194 tests, zero failures/errors/skips. APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`. This is a debug build; owner phone acceptance is still pending.

**Active development:** Build215 / target NOUS 1.10.169 (versionCode 215), branch `feature/build215-tool-loop-coordinator`. Current CI run #526 is queued/running; do not call Build215 complete or install an APK until the run succeeds and the exact artifact is verified.

Build215 adds the end-to-end OpenRouter read-only tool-loop coordinator, exact advertised-tool enforcement, untrusted-source labels, signed/encrypted reasoning transcript preservation, exact model pinning, safe final synthesis with retained tool schemas and `tool_choice=none`, aggregate output budget reservation, hardened Canvas/social WebViews, and corrected Android backup-rule lint errors. See [Build215 hardening](NOUS_BUILD215_TOOL_LOOP_HARDENING.md).

**Quality/security work:** CodeRabbit is connected and has completed a real review; its findings are being addressed in Build215. Android Lint baseline and triage are documented in [NOUS_ANDROID_LINT_TRIAGE.md](NOUS_ANDROID_LINT_TRIAGE.md). The build workflow now includes advisory CodeQL analysis of the extracted/patched Kotlin source, and weekly GitHub Actions dependency updates are enabled through Dependabot. See [Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md) and [Security Review Checklist](NOUS_SECURITY_REVIEW_CHECKLIST.md). Gradle dependency automation remains deferred until the project manifests are visible outside the source ZIP.

**Owner action:** none is required for the current CI work. Phone-side install/update, provider routing, tool safety and backup/restore acceptance will be requested only after a verified Build215 APK exists.

---



## Current active engineering documents
- [Research & Engineering Workspace design](NOUS_RESEARCH_WORKSPACE_DESIGN.md) — Build207 scope, local data model, backup behavior, limitations and acceptance criteria.
- [Capability engineering design](NOUS_CAPABILITY_ENGINEERING_DESIGN.md) — safe capability discovery and controlled self-development.

As of 2026-12-02, Build205 and Build206 have successful CI/APK outputs; Build207 is the active feature branch. Always re-check the live Actions run and artifact state before claiming completion.


- [Google Workspace integration research](NOUS_GOOGLE_INTEGRATION_RESEARCH.md) — existing-code audit, Android authorization approach, Gmail/Drive scopes and owner setup requirements.


Latest verified CI build: Build207 / 1.10.161, run #425, 172 tests passed. Phone acceptance is pending. See NOUS_MASTER_HANDOFF.md for the install/test checklist and NOUS_RESEARCH_WORKSPACE_DESIGN.md for the feature boundary.


## Current active milestone — Build208
- [Research Source Intelligence design](NOUS_RESEARCH_SOURCE_INTELLIGENCE_DESIGN.md) — user-triggered source capture, provenance, redirect/response limits, migration and evidence-state semantics.
- [ChatGPT Dots capability research](NOUS_CHATGPT_DOTS_RESEARCH.md) — OpenAI's December 2 agent capabilities translated into NOUS product and architecture priorities.

Current branch: `feature/build208-research-source-intelligence`. Latest verified APK remains Build207 / 1.10.161 / run #425. Build208 awaits GitHub Actions compile/test/APK verification; phone acceptance remains pending.


- [Persistent agent jobs research](NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md) — audit of existing WorkManager heartbeat, task executor, approval grants and Build209 durable job/activity-center design.


## Latest verified milestone — Build208
- [Build208 Research Source Intelligence](NOUS_RESEARCH_SOURCE_INTELLIGENCE_DESIGN.md) — CI-verified source capture, provenance and migration.
- [ChatGPT Dots capability research](NOUS_CHATGPT_DOTS_RESEARCH.md) — persistent agent patterns and NOUS adaptation.
- [Persistent Agent Jobs research](NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md) — existing WorkManager audit and Build209 design.

Latest verified APK: NOUS 1.10.162 / Build208, run #426, 42 suites / 175 tests passed, SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. Phone acceptance pending; debug build only.


## Active development — Build209
- [OpenRouter client tool-calling design](NOUS_OPENROUTER_TOOL_CALLING_DESIGN.md) — protocol, model capability detection, streaming parser, security boundaries and Build210 runtime integration.
- Build209 CI run #427 is in progress. Latest verified APK remains Build208 / 1.10.162 / 175 tests passed.

## Current verified and active milestones — 2026-12-03
- Build211 / NOUS 1.10.165 is CI verified (run #448, 45 suites / 185 tests); owner phone API-key restore acceptance remains pending.
- Build212 / NOUS 1.10.166 is active on feature/build212-credential-restore-roundtrip; run #451 validates encrypted backup credential round-trip tests and linked-account read-back hardening.
- [OpenRouter runtime wiring audit](NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md) — source-confirmed gap between protocol parsing and actual trusted tool execution; Build213 scope and safety acceptance gates.
- [Persistent agent jobs research](NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md) and [ChatGPT Dots capability research](NOUS_CHATGPT_DOTS_RESEARCH.md) — durable job/activity center and opt-in automation design.

Latest verified APK: Build211 / NOUS 1.10.165. Do not call Build212 complete until run #451 succeeds and the APK artifact is independently verified. PIN legacy first-unlock behavior is accepted by the owner.

## Latest verified and active milestones — 2026-12-03
- Build212 / NOUS 1.10.166 is CI verified: run #451, 46 suites / 187 tests, zero failures/errors/skips. APK SHA-256 821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a. Owner phone restore acceptance is still pending.
- Build213 / target NOUS 1.10.167 is active on feature/build213-trusted-tool-runtime. It adds opaque owner-session IDs, strict tool schema generation and an app-owned runtime with two fixed read-only research tools. Run #455 is the current validation attempt.
- [Build213 implementation notes](NOUS_BUILD213_TRUSTED_TOOL_RUNTIME.md) — scope and explicit limitations.
- [OpenRouter runtime wiring audit](NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md) — why provider protocol support alone is not end-to-end execution.
- [Persistent agent jobs research](NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md) and [ChatGPT Dots capability research](NOUS_CHATGPT_DOTS_RESEARCH.md) — durable job/activity center and opt-in automation design.

Latest verified APK remains Build212. Do not call Build213 complete until run #455 succeeds and its APK is independently verified. PIN legacy first-unlock behavior remains accepted.

### Build213 validation correction — 2026-12-03

Run #455 found one failed assertion in the new schema-builder test (the implementation sorts required field names; the test expected insertion order). The assertion was corrected. Run #456 was cancelled due to the CI branch concurrency policy; run #457 is the active retry: https://github.com/rjmjr69/Nous/actions/runs/47014268348. Build212 remains the latest verified APK until run #457 passes.

### Next implementation design

The Build214 end-to-end OpenRouter client tool-call loop is now specified in [NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md](NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md). It covers transcript roles, bounded tool rounds, owner/guest/session checks, strict validation, cancellation, visible progress, capability-aware routing and tests. Build213 CI must pass before implementation proceeds.

### Build213 verified — 2026-12-03

Build213 / NOUS 1.10.167 passed run #457: 47 suites / 190 tests, zero failures/errors/skips. APK size 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`; artifact 15675078572. See [Build213 implementation notes](NOUS_BUILD213_TRUSTED_TOOL_RUNTIME.md). The next engineering milestone is Build214's bounded OpenRouter chat tool-call loop, specified in [Build214 design](NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md).

### Build214 implementation active

Build214 is now under development on `feature/build214-openrouter-chat-tool-loop`. It connects the OpenRouter client tool-call protocol to NOUS's owner-bound trusted read-only runtime, including transcript roles, capability-aware routing and bounded execution. First CI attempt: [run #458](https://github.com/rjmjr69/Nous/actions/runs/47015399637). Build213 remains the latest verified APK until Build214 CI passes.

### Build214 validation note

Initial run #458 failed at compile due to missing imports in the new Build214 code. The patcher was corrected; the latest queued validation is [run #462](https://github.com/rjmjr69/Nous/actions/runs/47015760111). Do not install any Build214 artifact until the latest run passes and its APK is verified.


## Quality engineering and security roadmap — 2026-12-03

- [NOUS Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md) — independent CodeRabbit/CodeQL review, Android Lint, dependency and SBOM checks, patch-script validation, security regression tests, and release gates. Includes NOUS-specific rules for paid-use consent, credential secrecy, owner/guest isolation and explicit approval of consequential actions.
- CodeRabbit integration is verified; use it on substantive PRs rather than creating more probe PRs.
- CodeQL and dependency scanning are planned after CI reliably exposes the actual extracted Kotlin/Gradle source. Do not claim ZIP-only repository scanning as source coverage.
- Current active implementation branch: `feature/build214-openrouter-chat-tool-loop`. Latest verified APK remains Build213 / NOUS 1.10.167 / run #457 (47 suites / 190 tests). Build214 run #462 failed Kotlin compilation; the CI log identifies malformed/misplaced imports and unresolved Build214 tool transcript/runtime symbols. Build214 must be repaired and pass the complete test/build gate before installation.
- The quality-roadmap documentation is staged on `feature/quality-engineering-roadmap`, based on the latest Build214 branch tip. It does not change application source or `main`.


## Latest verified milestone — Build214 (2026-12-03)

- **Latest CI-verified APK:** NOUS 1.10.168 / Build214 / versionCode 214.
- **Branch:** `feature/build214-openrouter-chat-tool-loop`.
- **Workflow:** [GitHub Actions run #463](https://github.com/rjmjr69/Nous/actions/runs/47036046238) — SUCCESS.
- **Tests:** 48 suites / 194 tests; zero failures, errors or skipped.
- **APK SHA-256:** `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- **APK artifact:** `15685443730`; diagnostics artifact `15685289122`; patched source artifact `15686094455`.
- **Development signer:** certificate fingerprint matches Build205–213.
- **Build214 feature notes:** [NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md](NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md).
- **Quality and security:** [NOUS_QUALITY_ENGINEERING_ROADMAP.md](NOUS_QUALITY_ENGINEERING_ROADMAP.md), now merged into this development branch and reviewed by CodeRabbit with no actionable comments.
- **Next owner action:** physical-device acceptance of the read-only OpenRouter tool loop, guest isolation, cancellation and ordinary provider fallback. Build214 is CI-verified, not yet phone-verified.
- **Next engineering work continues in parallel:** establish Android Lint/patch validation gates, prepare source-aware CodeQL/dependency scanning, and proceed with the durable Agent Job Center design. No paid services are authorized by the roadmap.

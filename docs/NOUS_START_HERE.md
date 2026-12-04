# NOUS current project state — 2026-12-03

**Latest verified APK:** NOUS 1.10.168 / Build214 (versionCode 214), GitHub Actions run #463 — 48 suites / 194 tests, zero failures/errors/skips. APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`. Debug build; phone acceptance remains pending.

**Build215 active:** branch `feature/build215-tool-loop-coordinator`, target 1.10.169 / code 215. Run #568 completed successfully with 213 unit tests, CodeQL and advisory Android Lint. Scope includes the OpenRouter read-only tool-loop coordinator, exact tool allowlisting, owner/guest/session checks, reasoning transcript integrity, exact model pinning, bounded outputs, cancellation and WebView/backup hardening.

**Build216 active in parallel:** branch `feature/build216-free-only-security-hardening`, target 1.10.170 / code 216. Run #578 passed source validation, APK compilation, 216 unit tests, CodeQL, advisory Android Lint and artifact upload. Debug APK SHA-256 `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`. See [Build216 security hardening](NOUS_BUILD216_FREE_ONLY_DNS_HARDENING.md).

**CodeRabbit review scope:** completed PR #5 review covered 11 changed workflow/patcher/documentation files, not the extracted Kotlin application source. PR #4's review attempt failed after that docs-only PR was closed. CodeRabbit's GitHub App permissions are not verified as read-only; do not enable Autofix or Contents write. Independent source review and CodeQL/Android Lint CI work continue. See [Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md).

**Owner action:** none is required for CI. The CodeRabbit permission screenshot is the only outstanding security-settings check; it does not block development. Phone-side install and acceptance will be requested only after a successful APK and artifact are independently verified.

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

**Build217 integration:** `feature/build217-integrated-from-build216` is the current combined candidate. Run #579 passed Build214–217 patch validation, APK compilation, 222 unit tests, CodeQL, Android Lint and artifact packaging. APK SHA-256 `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.

## Build228 active storage feature — December 4, 2026

Build228 is active on feature/build228-encrypted-research-workspace, targeting NOUS 1.10.182 / code 228 from verified Build225. It encrypts Research Workspace records using the existing Android Keystore-backed Tink AEAD and migrates the previous plaintext snapshot atomically. Corrupt/blank ciphertext fails closed, migration failure retains legacy data, and UI save confirmation is conditional on encrypted commit success.

- Status: docs/NOUS_BUILD228_STATUS.md
- Design and recovery caveats: docs/NOUS_BUILD228_ENCRYPTED_RESEARCH_WORKSPACE_DESIGN.md
- Changelog: BUILD228_CHANGELOG.md
- Test report: BUILD228_TEST_REPORT.md

Local patch SHA-256, zero-fuzz application, idempotency and static validator passed. Full Android CI is pending. Device-bound encryption is not portable; encrypted export/import must be added to the backup/restore workstream before release. Read docs/NOUS_RESEARCH_STANDARDS.md before every research or code task.


## Research standard and current verification

Read the canonical project-wide research standard and December 4 device-agent security report on main before every new chat: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md and https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md.

Build228 is CI-verified in run #623 (ID 47265440759). APK SHA-256: d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b. Physical-device migration and portable export/import remain pending; Dropbox archival remains pending.


## Build228 archive and research update — December 4, 2026

Correction to the earlier handoff status: Build228 run #623 artifacts are now confirmed in Dropbox: APK /NOUS/Builds/APK/Build228-debug-APK-run623.zip, diagnostics /NOUS/Builds/Diagnostics/Build228-diagnostics-run623.zip, and source /NOUS/Builds/Source-Archives/Build228-source-run623.zip. APK SHA-256: d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b. Device migration/key-invalidation tests and portable encrypted export/import remain pending.

New deep research report: docs/NOUS_RESEARCH_REPORT_AGENT_EXECUTION_AND_MOBILE_PERMISSIONS_2026-12-04.md. Keep docs/NOUS_RESEARCH_STANDARDS.md as the mandatory research instruction for every chat, branch and fork.


## 2026-12-04 — Current parallel handoff

**Build230 active:** `feature/build230-workspace-export-import`, NOUS 1.10.184 / code 230, based on CI-verified Build228. Initial CI run #664 is the first validation. Portable workspace backup is embedded inside the existing passphrase-encrypted System Backup and re-encrypted using the destination Keystore on restore. See [Build230 design](NOUS_BUILD230_PORTABLE_WORKSPACE_BACKUP_DESIGN.md) and [status](NOUS_BUILD230_STATUS.md).

**Build228/229 are separate forks:** Build228 is the encrypted Research Workspace baseline; Build229 is trusted intent/provenance on a Build227 baseline. Build230 does not contain Build229. A later integration branch must reconcile them and rerun all checks.

**Build226:** endpoint-aware OpenRouter Free Only remains in a separate branch; runs #662/#663 were last observed in progress/pending after duplicate overload correction.

**Adaptive GUI:** design-only. Read [research and concept spec](NOUS_ADAPTIVE_INTERFACE_RESEARCH_2026-12-04.md) and inspect [Figma mockups](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-%E2%80%94-GUI-Concept-Studies-%28Non-Production%29). Keep chat minimal and stable, contextual actions reversible, and NOUS's expressive marker tied to operational state—not assumed emotions. No passive biometric or mood sensing by default.

Read `docs/NOUS_RESEARCH_STANDARDS.md` before every research/code task. Use Scite and Firecrawl extensively, inspect original papers and contradictory evidence, and keep one active writer per branch.

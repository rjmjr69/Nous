## December 5, 2026 — Build256 CI result and architecture disposition

- **Build256:** NOUS 1.10.210 / versionCode 256. Corrected GitHub Actions run #884 **passed all workflow steps**, including APK build, unit tests, CodeQL, Android Lint and artifact upload.
- Artifacts: Full debug APK 46.50 MiB; Lite debug APK 24.74 MiB. These are debug artifacts, not production-signed releases or physical-device acceptance.
- Original run #882 failed at Gradle dependency resolution because the patcher declared a nonexistent separate `ktor-client-sse:3.5.2` artifact. The dependency was removed; the SSE plugin is supplied through Ktor client core. Run #884 passed.
- **Architecture disposition:** Build256 proved the official Kotlin MCP SDK/Ktor client dependencies compile in the NOUS Android project. Its Penpot-specific `PenpotMcpClient` is now a compatibility experiment, not the permanent architecture.
- A subsequent source audit found NOUS already has a generic MCP connector in `NousSkillPackEngine.kt`. Build257 upgrades that existing connector and is the preferred integration branch. Do not merge Build256 as a second permanent MCP transport.
- Build256 does not prove live Penpot OAuth, file-session connectivity, or write execution. No token was used, no production GUI changed, and no release signing/device acceptance occurred.
- See the Build257 generic MCP research and architecture documents on `feature/build257-generic-mcp-sdk-client`.

---

## Build256 status — December 5, 2026

- Read-only Penpot MCP client source and CI patch/validator staged on feature/build256-penpot-mcp-client-foundation; target version 1.10.210 / code 256.
- Uses official Kotlin MCP SDK 0.16.0, Ktor 3.5.2, Penpot SaaS endpoint and Bearer header.
- high_level_overview first, then tools/list; raw execute_code and all unknown/mutating tools excluded.
- OAuth, encrypted token storage, UI and write gateway remain future steps. No key or token was collected.
- Manual workflow_dispatch on this branch is needed to validate compilation/tests and APK size. No successful Build256 CI claim yet.

---

## Penpot MCP — December 5, 2026

- Penpot 2.20.0 now supports remote MCP OAuth and multi-file/dashboard workflows. NOUS can become a remote MCP client using the official Kotlin SDK; no local server or phone-side Node install required.
- Review docs/NOUS_PENPOT_MCP_CLIENT_ARCHITECTURE_2026-12-05.md and docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md.
- Reuse Penpot AI Kit workflows with CC BY 4.0 attribution. Do not reinvent its router, skills, tokens, audit or Suggest → Apply-with-review policy.
- ChatGPT Free/mobile currently cannot add custom MCP servers. NOUS-as-client is the route to direct design access. Never paste MCP keys into chat.
- No production GUI changes or live Penpot mutation until owner-approved NOUS connector is implemented and the host approval gate is tested.

---

## Latest security workstream — December 4, 2026

- Build254 Scorecard workflow is isolated on feature/build254-openssf-scorecard; CI-only, no app version bump. Review docs/NOUS_RESEARCH_REPORT_BUILD254_OPENSSF_SCORECARD_2026-12-04.md before any merge. No default-branch Scorecard result exists yet.
- Read docs/NOUS_RESEARCH_STANDARDS.md and docs/NOUS_SECURITY_REVIEW_CHECKLIST.md before new implementation.
- Penpot: prefer hosted OAuth MCP through a compatible client; this ChatGPT mobile session cannot attach that MCP directly. Keep using native .penpot export/import bridge for this conversation.

---

## December 5, 2026 — Build253 and parallel reliability work

### Verified builds
- **Build248:** NOUS 1.10.202 / code 248, run #859 passed; Full/Lite debug APK artifact present. [Run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- **Build249:** NOUS 1.10.203 / code 249, run #857 passed; Full/Lite debug APK artifact present. [Run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- **Build250:** NOUS 1.10.204 / code 250, run #862 passed all workflow steps; Full/Lite debug APK artifact present. [Run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)

### Active branches
- **Build251:** `feature/build251-provider-diagnostic-secret-redaction`, target 1.10.205 / code 251, run #863. Patch/validator passed; Gradle build/test stage in progress at last check.
- **Build252:** `feature/build252-openrouter-error-body-parser`, target 1.10.206 / code 252, run #864. Build251 and Build252 patch/validator stages passed; CodeQL setup in progress at last check.
- **Build253:** `feature/build253-agent-job-store-corruption-guard`, target 1.10.207 / code 253. Adds typed fail-closed handling for unreadable encrypted job state; original ciphertext is preserved and the WorkManager wake worker fails safely. Tests cover decryption failure and malformed payload. CI result pending.

### Penpot
Hosted editor: https://design.penpot.app. Export the native `.penpot` file using the dashboard file-card download option or the open workspace main-menu download option, then attach it here. Runbook: [Penpot hosted MCP connection](docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md).

Debug APK artifacts are not production-signed releases. Device acceptance remains outstanding. No production GUI changes, merges to main, or automatic paid-provider use are authorized.

---

## December 5, 2026 — parallel builds and current evidence

### Verified
- **Build248:** 1.10.202 / code 248, run #859 passed; Full/Lite debug APK artifact present. OpenRouter account-vs-upstream quota routing tests passed with valid Free Only fixtures. [Run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- **Build249:** 1.10.203 / code 249, run #857 passed; Full/Lite debug APK artifact present. Partial tool-call stream without terminal completion cannot execute tools. [Run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- **Build250:** 1.10.204 / code 250, run #862 passed all CI steps including APK/tests, CodeQL, lint, metadata and uploads. Full/Lite debug APK artifact present. [Run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)

### Active
- **Build251:** branch `feature/build251-provider-diagnostic-secret-redaction`, target 1.10.205 / code 251, run #863. Build251 patch and validator passed; environment inspection is progressing; Gradle and artifacts are not yet confirmed. It sanitizes provider-controlled error details before route trace persistence.
- **Build252:** branch `feature/build252-openrouter-error-body-parser`, target 1.10.206 / code 252. Adds direct tests for extracting `error.metadata.limit_source` from raw OpenRouter HTTP error bodies and routes production parsing through the established classifier. CI result pending.

These are debug APKs, not production-signed releases. Physical-device acceptance remains outstanding. No merges to main, production GUI changes, or automatic paid provider usage are authorized.

### Penpot
Use https://design.penpot.app. Export a native `.penpot` file from the dashboard file-card download menu or from the open design's main menu download option, then attach it here. See [Penpot Hosted MCP Connection Runbook](docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md). No credential/token required for export/import.

---

## December 5, 2026 — Build248–251 parallel development update

### Verified builds and artifacts
- **Build248 — OpenRouter Free Only quota regression:** NOUS 1.10.202 / code 248, run #859 **passed**. Full/Lite debug APK artifact is present. Account-scoped free-tier limits and upstream shared-pool limits are covered with eligible-route fixtures. [Run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- **Build249 — incomplete tool stream safety:** NOUS 1.10.203 / code 249, run #857 **passed**. Full/Lite debug APK artifact is present. A partial tool-call stream without a terminal event does not execute the proposed tool call. [Run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- **Build250 — provider response health telemetry:** NOUS 1.10.204 / code 250, run #862 **passed**. Full/Lite debug APK artifact is present. Provider success requires a known observed provider and terminal response; incomplete known-provider streams count as errors; unknown attribution does not alter provider counters. [Run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)

These are successful CI debug APK artifacts, not production-signed releases. Device installation and acceptance remain outstanding. Artifacts expire January 4, 2027.

### New workstream
- **Build251 — provider diagnostic secret redaction:** `feature/build251-provider-diagnostic-secret-redaction`, target NOUS 1.10.205 / code 251. Redacts bearer tokens, named API/access/refresh-token values, credential query parameters, common OpenAI/OpenRouter `sk-` keys and Google `AIza` keys before provider error details are persisted in route traces. Adds regression tests and a validator. CI verification pending.

### Penpot
Hosted editor: https://design.penpot.app. Official export steps: from the dashboard use the file-card download option; from an open design use the main-menu download option. Export the native `.penpot` file and attach it to this conversation. See [Penpot hosted MCP runbook](docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md). ChatGPT mobile currently has no direct Penpot connector; no token requested or stored.

### Guardrails
No merges into `main`, no production GUI code changes, no release signing, no paid provider use without explicit owner authorization. Free Only, exact owner-session checks, bounded tool execution, cancellation and truthful completion remain hard requirements.

Build251 research report: [Provider diagnostic secret redaction](docs/NOUS_RESEARCH_REPORT_BUILD251_PROVIDER_DIAGNOSTIC_REDACTION_2026-12-05.md).

---

## December 5, 2026 — Build250 provider health telemetry

**Verified baseline:** Build245 / NOUS 1.10.199 / versionCode 245; run #853 passed.

### Active parallel workstreams
- **Build250 — provider response health telemetry:** `feature/build250-provider-response-health-telemetry`, target 1.10.204 / code 250. Gates provider success counters on an actual terminal provider response; incomplete streams count as provider errors. Adds focused unit tests. CI result pending.
- **Build248 — OpenRouter Free Only quota test fixture correction:** `feature/build248-openrouter-account-quota-router-guard`, target 1.10.202 / code 248. Adds endpoint allowlist tags and BYOK-disabled confirmation to test fixtures; no production router change. Corrected run #859 is in progress.
- **Build249 — incomplete tool-loop stream safety:** `feature/build249-tool-loop-incomplete-stream-guard`, target 1.10.203 / code 249, run #857. Patch and validator passed; Gradle Full/Lite build/test stage is in progress.
- **Penpot:** hosted OAuth MCP route documented in separate research branch. Direct ChatGPT mobile connector unavailable; no token requested. Export/import bridge documented.

Do not conflate provider-response success with end-to-end task success. A terminal provider answer can still contain a tool call that NOUS safely rejects; an incomplete stream without a terminal event is a provider response failure. Free Only, explicit paid-use consent, owner-session checks, bounded tools and truthful task completion remain hard boundaries.

Research report: [Build250 provider response health](NOUS_RESEARCH_REPORT_BUILD250_PROVIDER_RESPONSE_HEALTH_2026-12-05.md).

---

# NOUS current project state — 2026-12-04

**Latest CI-verified feature build:** Build229 / NOUS 1.10.183 / versionCode 229, run [#653](https://github.com/rjmjr69/Nous/actions/runs/47269269886) passed source validation, Kotlin/Android build, unit tests, CodeQL, Android Lint and artifact uploads. APK is a debug build (46,110,710 bytes); device acceptance pending.

## Active parallel workstreams

- **Build226 — OpenRouter endpoint routing:** branch `feature/build226-openrouter-endpoint-routing`, run #677 active after fixing duplicate catalog insertion and endpoint-tagged test fixtures. Verify compile, tests and actual endpoint allowlist behavior before calling it complete.
- **Build230 — least-privilege capability necessity:** branch `feature/build230-permission-necessity`, run #660 passed CI; physical-device acceptance remains pending.
- **Build230 GUI design:** branch `feature/build230-adaptive-expressive-interface-design`, design-only. Figma mockups: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies. Research and design rules: `docs/NOUS_GUI_ADAPTIVE_EXPERIENCE_CONCEPT.md` and `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md`. No production UI changes.
- **Build231 — portable encrypted Research Workspace backup:** branch `feature/build231-encrypted-workspace-backup-portability`, run #667 had 13 Robolectric tests blocked by Maven Central HTTP 429; run #694 is active after configuring a test-only GCS mirror. Integrates Build228 encryption into the Build229 line and re-encrypts the workspace with the destination device's Keystore key during restore.
- **Build206 capability manager:** run #643 passed; capability gap analysis still needs safe task-intake integration.
- **Build227 provenance:** run #613 passed.
- **Build228 encrypted workspace:** run #623 passed on its own branch; portable export/import and physical-device Keystore tests were outstanding and are addressed by Build231 source work.

## Owner priorities / invariants

- Free-first and local-first; paid API use requires explicit owner authorization.
- Adaptive shortcuts and layout may learn stable habits but never create action permission or owner approval.
- AI add-ons cannot approve themselves, access owner credentials or modify the host authorization reference monitor.
- Keep Android app lightweight. Preserve familiar ChatGPT-like chat, response-only pinch zoom, disappearing empty-state greeting and readable persistent tips.
- No mood inference from face, voice, biometrics or message sentiment. Expressive icon/pulse states are optional metaphors for NOUS app activity, not human feelings or a physiological heartbeat.

Read `docs/NOUS_RESEARCH_STANDARDS.md` before research and `docs/NOUS_MASTER_HANDOFF.md` before making changes. Never assume parallel feature branches are integrated.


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

## Build227 active security feature — December 4, 2026

Build227 is active on feature/build227-action-provenance-envelope, targeting NOUS 1.10.181 / code 227 from the verified Build225 baseline. It implements the first runtime Action Provenance and Authorization Envelope, including exact intent/target/destination/provenance/cost binding, verified-output provenance tracking and task-scoped cleanup.

- Status: docs/NOUS_BUILD227_STATUS.md
- Design: docs/NOUS_BUILD227_ACTION_PROVENANCE_DESIGN.md
- Changelog: BUILD227_CHANGELOG.md
- Targeted test report: BUILD227_TEST_REPORT.md

31 targeted local regression tests passed. GitHub Actions run #613 passed patch/validator, Kotlin/Android compilation, full unit-test task, CodeQL, Android Lint and APK generation. APK SHA-256: `b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb`. Build227 is CI-verified, but not yet phone-tested; Dropbox archival remains pending.

Read docs/NOUS_RESEARCH_STANDARDS.md before every research or code task. The canonical copy is also on main so new chats and other branches can retrieve it.


## Persistent research standard and December 4 findings

Every future chat must read the canonical project-wide research standard: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md. New primary research on mobile agent permission over-granting, accessibility-layer injection, screen-perception attacks, ADB shell injection and trajectory verification is documented at https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md. The report includes source limitations and community/field evidence.


## Build229 active design

Branch feature/build229-intent-observation-boundary, target 1.10.183 / code 229, based on verified Build227. Design-only at this stage; no runtime code or APK is claimed. Read docs/NOUS_BUILD229_INTENT_OBSERVATION_BOUNDARY_DESIGN.md, docs/NOUS_BUILD229_STATUS.md and BUILD229_TEST_PLAN.md. The canonical research standard and December 4 report are on main and linked from the design document.


## December 4, 2026 — active parallel workstreams

The current development state is tracked in [NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md](NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md). It records the Build236/237/238 branch heads, CI runs, research reports, remaining gates and strict branch-isolation rules. Read the linked research reports before changing architecture. No feature branch is approved for merge merely because CI passes.


## Build236 verification update — December 4, 2026

Build236 run #804 passed full CI on implementation commit `d2c767325fe088899b16ff78930a4d83c5ef2a83`: 61 suites / 313 tests / zero failures, errors or skips; CodeQL passed; advisory lint completed; debug APK/source/diagnostics uploaded. See `docs/NOUS_BUILD236_STATUS.md` for exact artifact IDs and SHA-256. Device acceptance and release signing remain pending.


## December 4, 2026 — current build status and new workstream

- Build236 run #804: full CI passed, 61 suites / 313 tests, CodeQL passed, APK/source/diagnostics uploaded.
- Build237 run #808: full CI passed, 64 suites / 306 tests, CodeQL and advisory lint passed. BYOK attestation now expires after 15 minutes; remote workspace BYOK configuration remains unobservable to an inference key.
- Build238 run #806: both variants passed 64 suites / 305 tests each; CodeQL/lint passed; Lite measured 24,076,432 bytes smaller. APK upload glob and latest BYOK TTL inheritance are being revalidated in run #816.
- Build239: new independent quota-intelligence workstream; account daily counter, persisted 20 RPM guard, HTTP/SSE account-vs-provider 429 classification, fail-closed stale quota. Run #814 is in progress.
- GUI review is documentation-only: `docs/NOUS_GUI_CONCEPT_REVIEW_2026-12-04.md`. MagicPath remains untouched.

See `docs/NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md` for exact branch heads, CI links and owner/device gates.


## Latest CI update — December 4, 2026

Build238 run #816 passed: Full and Lite each 64 suites / 307 tests, CodeQL and advisory lint passed, and both APK artifacts were published. Lite is 24,076,432 bytes smaller (52.2%) and excludes `liblitertlm_jni.so`. Build239's latest run #827 has passed patcher/validator steps and is in Android build/test. See per-build status reports and the active handoff for artifact IDs and hashes.

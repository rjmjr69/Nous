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

## Build229 trusted intent — December 4, 2026

Build229 is in CI verification on feature/build229-intent-observation-boundary, targeting 1.10.183 / code 229 from verified Build227. It binds planner output to the original user-authored request, task ID and owner session; blocks goal drift before tools run; and records external observation lineage without retaining raw text or allowing model summaries to upgrade trust. Run #639 compile errors were repaired in patcher commit 4be88ec; run #653 is pending. Do not treat this build as verified until CI passes. Read docs/NOUS_RESEARCH_STANDARDS.md before research or implementation.


## Current continuation — December 4, 2026

Build229 (NOUS 1.10.183 / code 229) passed GitHub Actions run #653. APK SHA-256: `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`. It is CI-verified only; not device-tested, release-signed or released. Build226 OpenRouter endpoint routing is back in CI after fixing a missing import; run #656 is the current attempt. Continue multiple isolated workstreams: Build206 capability intake, Build226 OpenRouter endpoint routing, Build230 permission necessity, Build231 trajectory verification, Build233 encrypted research export/import. Read [Master Handoff](NOUS_MASTER_HANDOFF.md), [Universal Assistant Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md) and [Research Standards](NOUS_RESEARCH_STANDARDS.md).

Owner's adaptive minimalist GUI direction and the current non-production Figma concepts are documented in [Adaptive GUI research](NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md). No production GUI code has been changed for that exploration.


## Parallel branch coordination — December 4, 2026

This project now has several intentionally isolated forks. **Do not assume Build230 means one combined release candidate.** Different Build230 branches target the same version number but start from different baselines and contain different features; they must remain separate until a deliberate integration plan assigns unique version codes and rebases them.

| Branch | Purpose | Current evidence |
|---|---|---|
| `feature/build226-openrouter-endpoint-routing` | OpenRouter endpoint-aware routing | Run #665 queued after repairing duplicate catalog declaration guard; earlier #661 failed at a malformed regex guard. |
| `feature/build228-encrypted-research-workspace` | Device-bound encrypted research workspace | Run #623 passed CI. |
| `feature/build229-intent-observation-boundary` | Trusted user intent and observation provenance | Run #653 passed CI; APK SHA-256 recorded in Build229 report. |
| `feature/build230-permission-necessity` | Exact-scope capability requirements | Run #660 patch, APK compile and unit-test tasks passed at last check; remaining CI gates pending. |
| `feature/build230-workspace-export-import` | Portable encrypted workspace backup/restore | Existing separate branch, run #664 in progress. It is based on Build228, not Build229. |
| `feature/build230-adaptive-expressive-interface-design` | Adaptive GUI design research only | Existing design-only branch; no APK build intended. |
| `feature/build231-encrypted-workspace-backup-portability` | Follow-on workspace portability exploration | Existing branch; inspect before adding work. |
| `feature/build206-capability-manager` | Capability catalog and gap analysis | Run #643 passed CI; task-intake/route integration still needed. |

The Build230 permission branch created here must not be confused with the independent Build230 portable-workspace branch or Build230 adaptive GUI branch. Do not copy one branch's APK, source patch or docs into another without checking baseline compatibility.

### GUI study extension
The editable Figma file now has five screens: Chat Home, Task Center, Research Workspace, Adaptive Chat with contextual shortcut emergence, and Presence & Appearance with owner-selected themes and truthful NOUS activity state. The last two screens were visually checked after correcting clipping and shortcut sizing. The UI study remains design-only. See the Figma link and research report in the roadmap.

### Owner expectations
- Continue more than one existing feature branch at a time.
- Keep branches isolated and avoid two writers on the same branch.
- Update each branch's changelog, test report, status, README/Start Here, master handoff and roadmap after meaningful changes.
- Use Firecrawl and Scite routinely for deep research, but distinguish search metadata/abstract excerpts from full-paper review.
- Do not stop after writing plans: implement, run validators, launch CI, inspect failure logs and fix defects.


## December 4 continuation checkpoint — Build230 permission branch passed CI

- `feature/build230-permission-necessity` — **Build230 / NOUS 1.10.184, run #660 passed.** The new exact-scope capability requirement model and host-grant enforcement compiled; static validation passed; 285 unit tests passed (0 failures/errors/skips); CodeQL passed; Android Lint completed with advisory findings. APK SHA-256: `b8bfccfd7cdce3b2cd4e8a9e0ab70fe0c62c262c80512d901432ef720fc8b2aa`. APK, patched source and diagnostics were verified in Dropbox. See `docs/NOUS_BUILD230_STATUS.md` and `BUILD230_TEST_REPORT.md`.
- **Build230 permission limitations:** no owner-facing durable capability-grant UI/store yet. New capability requirements default-deny unless the host supplies an exact owner grant. Current existing tools with no additional requirement remain unchanged. A capability grant is not a one-time action approval.
- `feature/build226-openrouter-endpoint-routing` — current run #666 is in progress on the branch's latest patcher commit. Earlier run #661 exposed a malformed Python regex guard; a later commit replaced it with a literal function-signature check. Do not claim success until #666 finishes.
- `feature/build230-workspace-export-import` — separate Build228-based portability branch; run #664 remains in progress. Do not merge it into the Build229-based permission branch without a reviewed baseline/version reconciliation.
- `feature/build230-adaptive-expressive-interface-design` — design-only branch. The Figma study now contains five editable screens, including contextual shortcut emergence and owner-selected theme/presence concepts. No production UI code.
- Firecrawl current balance at the last check: 868 credits remaining (1,000 plan credits, billing period Dec 4 02:59 UTC–Jan 4 02:59 UTC). Scite Premium MCP usage: 130/250 used, 120 remaining, reset Dec 11 00:00 UTC; no pay-as-you-go spend reported. These are point-in-time values; recheck before future budgeting.
- Research: Firecrawl searches and scrapes plus Scite literature searches, full-text reading, DOI verification, claim checking and citation-graph screening were used. The updated GUI report includes actual full-text findings, source limitations and current Android accessibility/adaptive-window requirements.
- Immediate next actions: monitor Build226 #666; monitor Build230 workspace export/import #664; inspect Build230 permission branch artifact and device acceptance plan; then implement a host-owned durable capability grant store/UI in a follow-up branch, preserving default-deny and exact-action approval separation.

# NOUS — Current development handoff (December 4, 2026)

## Active branch matrix

| Branch | Scope | Latest verified state |
|---|---|---|
| `feature/build226-openrouter-endpoint-routing` | OpenRouter endpoint routing / Free Only allowlist | **Full CI passed** run #739. Debug APK + source + diagnostics archived in Dropbox. Not device-tested. |
| `feature/build228-encrypted-research-workspace` | Keystore-encrypted Research Workspace | **Full CI passed** run #623. Device migration/invalidation tests remain release gates. |
| `feature/build230-adaptive-expressive-interface-design` | Adaptive minimalist GUI research and mockups | Design/mockup only; no production GUI code committed. MagicPath concept board has four directions. |
| `feature/build233-portable-research-workspace-backup` | Portable workspace backup/restore + authenticated System Backup v4 | Patcher/validator pass on run #745; Android build/unit tests pending. Earlier run #742 failed test compilation; fixes committed. No verified APK yet. |
| `feature/build234-capability-explorer` | Owner-only Capability Explorer and capability catalog integration | **Full CI passed** run #741. Debug APK + source + diagnostics archived in Dropbox. Not device-tested. |

Build227 action provenance also has a recorded full CI pass. Build206 capability foundations are integrated into Build234 after Build229 trusted-intent patches. Do not assume any of these branches are merged together.

## Verified Dropbox artifacts
- Build226 APK: `/NOUS/Builds/APK/Build226-debug-APK-run739.zip`; SHA-256 `340e32129d9dbbd9fb6993e0f9eb3c59ef5a43e701fd6ad3f2e66fbebd707b78` (46,094,322 bytes).
- Build226 source: `/NOUS/Builds/Source/Build226-patched-source-run739.zip`.
- Build226 diagnostics: `/NOUS/Builds/Diagnostics/Build226-diagnostics-run739.zip`.
- Build234 APK: `/NOUS/Builds/APK/Build234-debug-APK-run741.zip`; SHA-256 `01c8aa0a6751769c71882e454f11cfdf55930f3bf3fc6dd5e18ab12dd08df367` (46,127,090 bytes).
- Build234 source: `/NOUS/Builds/Source/Build234-patched-source-run741.zip`.
- Build234 diagnostics: `/NOUS/Builds/Diagnostics/Build234-diagnostics-run741.zip`.
- Both APKs are CI-generated debug builds, not release-signed and not device-tested.

## Build233 immediate next step
Run #745 (`47276479032`) passed Build228 and Build233 patchers/validators and is pending at Android build/unit tests. If it passes, verify CodeQL/Lint and APK metadata, then archive APK/source/diagnostics to Dropbox. After CI, the owner must perform real-device export/import and replacement-confirmation testing; do not claim device verification from CI.

## GUI direction and MagicPath
MagicPath concept board: https://www.magicpath.ai/files/479465882926596096. Four directions: Quiet Core, Context Appears, Quiet Signal, Adaptive Presence States. Expressive icon/color indicates NOUS's actual system state, not inferred feelings. Adaptive shortcuts remain optional, explainable, pinnable/hideable/resettable; protected actions never gain authorization automatically. No app GUI code has been changed by this mockup work.

## Research standards and tools
All active branches now include `docs/NOUS_RESEARCH_STANDARDS.md` sections requiring Scite/Firecrawl use, primary-source and academic research, provenance/cross-checking, honest search feedback and credit accounting. Current balances: Firecrawl 783/1,000; Scite 145/250 (105 remaining, trialing; resets Dec 11); MagicPath 38/50 (12 remaining; weekly reset Dec 11). Firecrawl historical endpoint usage today: 250 scrape + 79 search credits; four feedback submissions attempted, individual refunds not confirmed. Avoid unnecessary scraping and MagicPath calls.

Firecrawl cancellation reminder is active for December 7 at approximately 11:10 p.m. Eastern; verify the actual trial billing deadline in the account.

## Working rules
- Keep one writer per branch; never merge or overwrite other feature branches without review.
- Continue parallel work across independent branches; do not let one failing build block all others.
- No paid API use automatically; owner approval required.
- Never let AI-generated add-ons self-approve or gain owner credentials.
- Distinguish patcher/validator pass, Android build/tests, CodeQL, Lint, artifact generation, device test and release signing.
- Update status, README, changelog, test report, roadmap and master handoff as each branch changes.

---

# NOUS current project state — 2026-12-04 (refreshed)

**Latest CI-verified feature:** Build229 / NOUS 1.10.183, run #653 passed. This is CI evidence, not owner phone acceptance or release signing.

**Build226:** run #656 passed compressed patch integrity, patch application and endpoint policy validation, then failed Kotlin compilation due duplicate identical `allModels()` declarations in generated `OpenRouterModelCatalog.kt`. The patch pipeline now normalizes identical duplicates; Build226 run #661 is in progress. No verified Build226 APK yet.

**Build228:** CI run #623 passed; APK, diagnostics and source archive are verified in Dropbox. Device migration/Keystore tests and portable encrypted workspace export/import remain open.

**Build230 GUI exploration:** design-only branch `feature/build230-adaptive-expressive-interface-design`. Figma: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production. MagicPath concept lab: https://www.magicpath.ai/files/479465882926596096. Current directions: Quiet Core, Context Appears and Quiet Signal. No production UI code or APK changes.

**Research:** see `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md` and `docs/NOUS_RESEARCH_STANDARDS.md`. Scite and Firecrawl are actively used; the report records full-text versus abstract-only access, preprint limitations, official Android references and point-in-time credit use.

**Parallel work remains mandatory:** continue capability manager, research/source intelligence, OpenRouter tool calling/routing, backup/restore, trusted runtime, durable jobs, free-only controls, provenance, encrypted workspace and GUI design on independent branches. One branch's blocker must not stop the others. Keep all documentation and handoffs synchronized.

**Owner constraints:** free-first, local-first, explicit paid-use approval, no add-on self-approval, no sensor-based mood inference, and no authorization-by-shortcut. Build230 remains mockup/research-only pending owner review.

---

# NOUS current project state — 2026-12-04

**Latest successful build candidate:** Build229, branch `feature/build229-intent-observation-boundary`, CI run [#653](https://github.com/rjmjr69/Nous/actions/runs/47269269886) — success. This is CI evidence, not owner phone acceptance or release signing.

**Parallel work:** Build226 run #656 passed patch integrity/application and policy validation but failed Kotlin compilation due duplicate model-catalog declarations. Run #661 exposed an over-escaped regex in the first normalizer attempt; corrected in commit `413867d9ed618d290f8d7df2ad3e5ae8cc7f483e`. Run #666 (`47271689778`) is pending. No Build226 APK is verified. Build228 encrypted research workspace passed CI #623 and its three artifacts are verified in Dropbox. Build225 and Build224 have successful recorded runs #601 and #597 respectively.

**GUI exploration:** Build230 design-only branch `feature/build230-adaptive-expressive-interface-design`; design document `docs/NOUS_ADAPTIVE_EXPRESSIVE_INTERFACE_DESIGN.md`; Figma concepts at [NOUS GUI Concept Studies](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production). This is not a production UI change. It explores a minimal chat-first surface, contextual action shelf, owner-controlled adaptive shortcuts, theme/palette adaptation and an optional system-state mark. No emotion inference and no authorization-by-shortcut.

**Research workflow:** use Scite for literature discovery, full-text reading, citation/contradiction checks and source verification; use Firecrawl for targeted official documentation, papers and implementation-source retrieval. Record what was actually read, distinguish full text from abstract-only access, and report credit use honestly. Follow `docs/NOUS_RESEARCH_STANDARDS.md`.

**Owner constraints:** preserve free-first routing, explicit approval for paid APIs, local-first privacy, no self-approval by add-ons, and branch isolation. No production GUI changes or merge are authorized by the design exploration.

---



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

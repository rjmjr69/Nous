
## Build235 verified milestone — December 4

Build235 run #753 completed full CI successfully. Build227 provenance, Build229 trusted-intent and Build235 capability-planning patchers/validators passed; Android build and unit tests passed (59 suites / 288 tests, zero failures/errors); CodeQL and Android Lint passed. Debug APK size 46,110,706 bytes; SHA-256 c70812953ebf26778f282f8f7a1c060279b49a796473cdac4bf02cc96c88de8b. APK, patched source and diagnostics are archived in verified Dropbox paths:
- /NOUS/Builds/APK/Build235-debug-APK-run753.zip
- /NOUS/Builds/Source/Build235-patched-source-run753.zip
- /NOUS/Builds/Diagnostics/Build235-diagnostics-run753.zip

The earlier 14 test failures were caused by legacy test-only AgentToolSpec fixtures omitting cost. Production correctly defaults missing cost to UNKNOWN and blocks it. The patcher now marks fake test tools explicitly FREE and the validator checks this; production UNKNOWN/PAID fail-closed behavior remains unchanged. Debug only; not release-signed or device-tested.


## December 4 research addendum

New Scite/Firecrawl report: docs/NOUS_RESEARCH_REPORT_LEAST_PRIVILEGE_AGENT_AUTHORIZATION_2026-12-04.md. It covers AuthBench, ToolPrivBench, Elastic Least Privilege and Context-to-Execution Integrity. Main implementation consequence: model-selected tool/permission scopes are proposals only; the host must enforce sufficiency, exact scope, cost, provenance, invocation binding, expiry and revocation. A transient failure must never silently escalate to a broader or paid tool.


## Parallel development refresh — December 4, 2026

- **Build233 portable Research Workspace v4:** full CI passed run #747; 56 suites / 289 tests, zero failures/errors; CodeQL and Android Lint passed. APK size 46,094,322 bytes; SHA-256 2d638efa58576176f035be97eb5dd9fd7c4a5ab173b5d36f43acf5dceccf84e9. APK/source/diagnostics verified in Dropbox under /NOUS/Builds/. Debug only; device acceptance pending.
- **Build231 portable workspace:** full CI passed run #716; 58 suites / 290 tests; CodeQL and Android Lint passed. Debug APK/source/diagnostics verified in Dropbox.
- **Build235 capability-aware task planning:** run #751 is in Android compilation/unit tests; CodeQL and Lint pending. No full pass yet.
- **Build226 OpenRouter routing:** full CI passed run #739; artifacts verified in Dropbox.
- **Build234 Capability Explorer:** full CI passed run #741; artifacts verified in Dropbox.
- **Build228 encrypted Research Workspace:** full CI passed run #623; device migration/Keystore invalidation tests remain pending.
- **Build230 adaptive GUI:** research/mockup branch only; MagicPath now has five concept directions, including Owner-Led Adaptation. No production UI code was changed.
- Research usage snapshot: Firecrawl 777/1,000 remaining; Scite 150/250 used (100 remaining); MagicPath 45/50 used (5 remaining). Reset dates and Firecrawl trial cancellation reminder are in the canonical main handoff.
- Proposed Build236 follow-on: explicit required-effect/authority scopes, sufficiency-first then tightness selection, and no privilege escalation after transient failures. It is a proposal, not Build235 implementation.
- Main branch run #749 failed on legacy Build178 source archive because MainActivity Compose generated method exceeded the JVM method-size limit; this does not invalidate the independently verified feature branches.
- All debug APKs remain unsigned for production and not device-tested. Do not merge feature branches without explicit review.


## Parallel CI update — December 4

- **Build231 portable workspace backup:** full CI passed in run #716 (58 suites / 290 tests, zero failures/errors; CodeQL and Android Lint passed). Debug APK 46,110,706 bytes, SHA-256 8f08d99e90ffb3d1a66038b47e07031ca323412f4077a9305d0c6a4ec8e2879f. APK/source/diagnostics archived in verified Dropbox paths under /NOUS/Builds/. Device tests remain pending.
- **Build233 portable workspace backup follow-on:** run #747 has passed patchers, validator, Android compilation and unit tests; CodeQL is running and Android Lint/artifact verification remain pending. The timestamped-envelope comparison defect from run #745 was fixed by comparing normalized snapshot records.
- **Build235 capability-aware task planning:** latest run #751 is active after enabling Build235/Build231 branch CI triggers on main. It is progressing through the cumulative patch chain. No Build235 pass is claimed.
- **Build226 OpenRouter routing:** full CI passed run #739; debug artifacts verified in Dropbox.
- **Build234 Capability Explorer:** full CI passed run #741; debug artifacts verified in Dropbox.
- Debug builds are not release-signed or device-tested. Do not merge branches solely because their CI passes.


## Build234 verified milestone — December 4

Build234 run #741 completed full CI successfully: capability integration, Build234 patcher/validator, Android build/unit tests, CodeQL and Android Lint passed. Debug APK size 46,127,090 bytes; SHA-256 `01c8aa0a6751769c71882e454f11cfdf55930f3bf3fc6dd5e18ab12dd08df367`. APK, patched source and diagnostics are archived in verified Dropbox paths under `/NOUS/Builds/`. Debug build only; not release-signed or device-tested.

---


## Build234 capability explorer follow-on — December 4

The Build234 branch now integrates the Build206 capability registry/catalog after Build229 trusted-intent patches. The corrected registry integration, owner-only Capability Explorer UI and validator passed in run #741; Android build/unit tests are running (`47275160963`). UNKNOWN/PAID cost classifications fail closed to owner decision; the two public web research tools are explicitly FREE_TIER_LIMITED. No full CI pass or APK is claimed yet.

---

## December 4, 2026 — Capability Explorer follow-on

Build206's integrated capability catalog is being carried into Build234 (`feature/build234-capability-explorer`) with Build229 trusted intent. The Explorer is owner-only, read-only and nested in Explore; it displays registered capability state/risk/cost/prerequisites and creates a research draft only. It does not install modules, grant permissions, enable paid use or execute tools. CI #670 is pending. Next: device test, then separately build Add-on Studio's proposal admission, isolated testing and owner-controlled install boundary.

---

# NOUS Universal Assistant — Vision and Master Capability Roadmap

**Project:** NOUS Android  
**Repository:** https://github.com/rjmjr69/Nous  
**Active development branch:** chatgpt-write-access-test  
**Product direction:** A free-first, mobile-first, modular personal AI operating assistant.

## 1. Vision

NOUS is not intended to be merely a chatbot or a wrapper around one AI provider. It is intended to combine modern multimodal AI with a trusted execution engine, personal integrations, project knowledge, automation, and a controlled capability-expansion system.

The user should be able to state an outcome. NOUS should understand it, determine what tools and permissions are needed, plan the work, request approval at the right points, execute the authorized steps, verify the result, recover where possible, and report honestly.

## 2. Non-negotiable product principles

1. **Free-first and no surprise charges.** Prioritize free tiers, open-source software, public APIs, and Android platform capabilities. No paid provider, API, cloud service, subscription, or purchase may be activated automatically. Paid use requires explicit owner authorization for that use.
2. **No false promise of unlimited free AI.** External providers control their own quotas and terms. NOUS must disclose limits, provide alternatives, and never silently route to paid usage.
3. **Mobile-first.** Optimize for Android phones, limited storage, RAM, battery, intermittent connectivity, small screens, and phone-based setup/maintenance.
4. **Small core, modular capabilities.** Keep the base APK lean. Optional features should be lazy-loaded or separately packaged where practical. Avoid bundling model weights, large datasets, development tools, or duplicate libraries.
5. **Local-first and privacy-conscious.** Use on-device storage and Android APIs when practical. Do not upload private content or usage history without a clear user-authorized purpose.
6. **Owner control.** The owner controls connections, permissions, memory, retention, sharing, paid services, guest access, and consequential actions.
7. **Honest capability states.** Clearly distinguish available, needs connection, needs permission, needs implementation, unsupported, temporarily unavailable, and blocked.
8. **Trusted execution.** The model may propose an action but cannot authorize itself. App-owned code validates the tool, arguments, permissions, risk, and execution result.
9. **Verified outcomes.** Distinguish attempted, completed, partially completed, failed, and blocked. Never claim success without evidence.
10. **Recoverability.** Protect backups, provide rollback where practical, use bounded retries, and avoid duplicate side effects.
11. **Provider portability.** NOUS must not depend on one model vendor. Keep provider adapters modular and preserve Free Only as a hard execution restriction.
12. **Continuous, controlled expansion.** NOUS may discover and propose capabilities, but new code, permissions, credentials, and sensitive actions pass review and testing.

## 3. Cost, storage, and resource budget

Every feature proposal must include an impact assessment for:
- Base APK and optional module size.
- Installed app storage and user-data growth.
- RAM and CPU use.
- Battery and background execution.
- Network traffic and external API quota.
- Any recurring or usage-based cost.
- Offline behavior and graceful degradation.

Engineering rules:
- Prefer Android platform APIs and dependencies already present.
- Add no runtime dependency without documenting why existing APIs are insufficient and measuring its cost.
- Do not download model weights by default. Local models, if later supported, are optional, user-selected downloads with size estimates, storage checks, and delete controls.
- Use bounded caches, streaming, compression where appropriate, image resizing, and deduplication.
- Give users controls for retention, cache clearing, attachment storage, and optional modules.
- Avoid unnecessary polling and always-on services. Use Android WorkManager/JobScheduler-compatible scheduling for work that can be deferred.
- No mandatory NOUS-hosted backend. Cloud execution is optional and only if a genuinely free, sustainable option exists or the owner explicitly authorizes a paid service.
- Track APK size over time and distinguish debug APK size from optimized release size.
- Keep the app useful when external providers are offline: local notes, file operations, saved projects, settings, and other platform-only functions should remain available.

## 4. Capability architecture

### Layer A — Assistant experience
Chat, voice, image/document input, conversation history, project context, accessibility, and clear progress/status presentation.

### Layer B — Intelligence and model routing
Provider adapters, model catalog, task-specific model selection, quota-aware routing, measured latency, fallback, actual provider/model reporting, usage limits, and Free Only enforcement.

### Layer C — Agent execution engine
Task understanding, acceptance criteria, plans, dependencies, capability discovery, approval gates, trusted dispatch, progress, retries, recovery, verification, and audit history.

### Layer D — Capability and integration modules
Typed tools and modular connectors for research, email, files, calendar, documents, Android actions, developer workflows, and future integrations.

### Layer E — Memory and project knowledge
Owner-controlled personal preferences, project state, approved knowledge sources, task history, and adaptive preferences with retention/export/delete controls.

### Layer F — Security and owner control
PIN/recovery, owner and guest sessions, encrypted credential storage, scoped permissions, paid-use controls, audit trail, backups, and revocation.

## 5. Master roadmap

### Phase 0 — Reliability and safe foundation
- Repair and validate the first-launch System Backup restore path.
- Route all supported backup formats through the same tested import/restore logic as Settings.
- Preserve Key Vault v1, System Backup v2/v3, and supported legacy workspace imports.
- Verify signing continuity before asking the owner to install an update.
- Keep backup export/restore, data compatibility, and recovery tests mandatory.

**Acceptance:** first-launch and Settings restore the same supported backup formats; tests cover wrong passphrase, corrupt file, cancellation, partial/selective restore, and legacy compatibility; APK builds and tests pass.

### Phase 1 — Owner-authorized guest sessions
- Add temporary guest sessions with explicit expiry and owner revocation.
- Keep guest conversations isolated and non-persistent by default.
- Block guest access to owner chat history, provider keys/settings, connected accounts, memory controls, backup/restore, security settings, and owner projects.
- Block phone commands, agent actions, sending/sharing, purchases, and other sensitive operations in guest mode.
- Show a clear guest-session indicator and remaining session duration.
- Ensure expiry and app restart return to the owner lock screen.

**Acceptance:** tests prove access is blocked at repository/service/dispatcher layers, not merely hidden in UI; no guest content or credentials leak into owner stores; expiry and revocation work.

### Phase 2 — Trusted agent execution engine
- Convert requests into task descriptions, goals, constraints, and verifiable acceptance criteria.
- Build typed tool contracts with schemas, risk classifications, connection requirements, and availability states.
- Add planner, dependency graph, execution state machine, progress events, checkpoints, cancellation, bounded retries, and recovery.
- Require explicit approval for consequential actions.
- Add idempotency and duplicate-action protections where possible.
- Verify external results and preserve a task audit record.
- Support partial completion and safe resume after interruption.

**Acceptance:** deterministic tests cover multi-step success, missing tool, denied permission, user cancellation, transient failure, duplicate prevention, partial completion, recovery, and verification failure.

### Phase 3 — Capability Manager and add-on framework
- Provide a searchable catalog of installed and available capabilities.
- Show status, description, version, prerequisites, permissions, data access, storage/network impact, cost, test status, and limitations.
- Separate built-in tools from optional integrations.
- Enable/disable optional modules without breaking the core app.
- Allow NOUS to research official APIs/SDKs and propose a capability when a request cannot be completed.
- Require review, security checks, tests, and owner approval before installation or activation.

**Acceptance:** every registered tool has a typed contract, availability state, permission/risk declaration, and tests; no model response can install code or grant itself permissions.

### Phase 4 — Personal integrations
Prioritize free, official, least-privilege integrations:
1. Google OAuth foundations and connection management.
2. Gmail search/read/thread/metadata/attachment retrieval; draft replies; send only after approval.
3. Google Drive search/read/create/update with sharing approval.
4. Google Calendar search and scheduling; confirm consequential changes.
5. Contacts and other Google services where supported.
6. Dropbox and additional file providers.

Include secure token storage, refresh, disconnect, revocation, scope explanations, and data minimization. A connector must not be described as working until end-to-end tests pass.

### Phase 5 — Research, documents, and knowledge
- Web research with evidence and citations.
- Multi-source comparison and source-quality signals.
- PDF/document extraction including scanned pages where practical.
- Create/edit/export documents, spreadsheets, presentations, and reports.
- Compare document versions and identify changes.
- Project workspaces that retain approved files, decisions, and task context.
- Local searchable knowledge library with user-controlled indexing and retention.

### Phase 6 — Memory and adaptive learning
- Separate personal preferences, project memory, operational knowledge, and task history.
- Keep sensitive information out of memory unless explicitly authorized and supported.
- Learn from corrections and repeated workflows; ask before promoting uncertain patterns into persistent preferences.
- Use privacy-preserving on-device aggregate signals for adaptive UI.
- Provide review, edit, export, and deletion controls.
- Never use raw private message content as an analytics upload.

### Phase 7 — Proactive assistance and automation
- Reminders, recurring tasks, scheduled summaries, and event-triggered workflows.
- Monitor only user-authorized sources and conditions.
- Use Android scheduling and notifications within OS limits.
- Pause gracefully under battery saver, network restrictions, or revoked permissions.
- Make background execution opt-in and transparent.

### Phase 8 — Android device assistance
- Authorized file search and management.
- App launching and supported Android intents.
- Screenshot and document understanding.
- Troubleshooting guidance and approved device automation.
- Accessibility-based interactions only with explicit informed consent and narrowly scoped use.
- Clear status and audit trail for every device action.

### Phase 9 — Developer and self-improvement workflows
- Repository browsing, source analysis, issue diagnosis, code changes, tests, and CI monitoring.
- Build APKs and other artifacts where a supported build environment exists.
- Analyze logs and propose fixes.
- Maintain project roadmaps and changelogs.
- Use branches, review, backup, tests, signing checks, and rollback.
- NOUS may improve its own source only through a controlled development pipeline; it cannot silently rewrite or deploy itself.

### Phase 10 — Optimization and distribution
- Keep debug and release builds separately measured.
- Verify R8/resource shrinking and release behavior.
- Consider Android App Bundle and optional feature delivery where it improves user experience without complicating sideloading.
- Remove dead code, duplicate assets, and unused dependencies.
- Add regression checks for APK size, startup, memory, storage, battery, and network behavior.
- Preserve a dependable APK path for phone-based installation.

## 6. Capability families — target end state

- **Intelligence:** multi-provider, multimodal, task-specific model selection and comparison.
- **Research:** web search, source evaluation, monitoring, reports.
- **Communication:** email and supported messaging workflows with approval.
- **Files:** local/cloud search, read, create, edit, organize, export, share.
- **Documents:** PDF, forms, office files, OCR, charts, presentations.
- **Planning:** tasks, projects, deadlines, dependencies, reminders.
- **Automation:** recurring and event-triggered workflows.
- **Android:** authorized device assistance and supported automation.
- **Developer:** repositories, coding, tests, CI, APK builds, diagnostics.
- **Memory:** owner-controlled context and project continuity.
- **Capabilities:** discovery, installation proposals, enablement, health and version status.
- **Control Center:** security, privacy, permissions, costs, storage, quotas, backups, audit history.

## 7. Mandatory paid-use and provider rules

- Free Only is a hard restriction at both route planning and execution.
- No paid provider or model may be used automatically.
- Paid usage requires Free Only disabled and a separate explicit owner authorization.
- Authorization should be specific, visible, revocable, and preferably bounded by a budget/limit.
- A provider's credit balance is not the same as NOUS's measured USD usage.
- Invalid, missing, or uncertain budget information must fail closed.
- No feature may silently create a subscription, cloud resource, or recurring charge.
- The user must be told when a task cannot be completed within free limits.

## 8. Definition of done for every feature/build

- Requirements and acceptance tests documented.
- Free/cost impact assessed.
- APK/storage/RAM/network/battery impact measured when relevant.
- Existing settings and user data remain compatible.
- Permissions and security risks reviewed.
- Tests cover success, failure, cancellation, permission denial, and recovery.
- Paid-route and credential safeguards remain passing.
- CI completes successfully and artifacts are retrievable.
- APK version, signing certificate, SHA-256, and size are verified.
- Device testing is requested where emulator/unit tests cannot prove behavior.
- Release notes distinguish implemented, tested, device-verified, and pending items.
- Never call a feature complete based solely on code compilation.

## 9. Immediate implementation sequence

1. Complete Build200 restore reliability: use one format-aware import path for first-launch and Settings, then validate on a real device.
2. Complete Build201 guest-session enforcement at the owner lock, repositories, conversation persistence, and tool dispatcher layers. The current GuestSessionManager is a foundation only.
3. Implement the execution engine's typed tool contracts and approval-aware dispatcher.
4. Implement Capability Manager and modular connector framework.
5. Start official Google OAuth and Gmail.
6. Expand into Drive, Calendar, documents, research, memory, and automation.

## 10. Current project status — 2026-12-02

- Master handoff: docs/NOUS_MASTER_HANDOFF.md
- Build/CI history: docs/NOUS_BUILD_HISTORY.md
- Build200 stability workflow #385 succeeded: https://github.com/rjmjr69/Nous/actions/runs/46830896213. First-launch restore still requires device validation and shared format-aware restore routing.
- Build201 guest foundation workflow #387 succeeded on feature/guest-agent-foundation: https://github.com/rjmjr69/Nous/actions/runs/46845884305. The session manager and tests compile; app-wide enforcement is not complete.
- Build201 workflow artifact naming still says Build200 and must be corrected.
- Next: fix artifact naming and restore dispatch, then integrate guest-session security into all data and action paths.



## 10. Governing principle

**Understand the task. Find a legitimate way. Obtain permission when necessary. Execute. Verify. Report honestly.**

The long-term objective is a capable, expandable personal assistant that remains as free, lightweight, private, and owner-controlled as practical.


## 2026-12-02 live build verification update

- **Build200 stability track:** Run #392 succeeded. NOUS 1.10.154 / versionCode 200; 30 suites / 114 tests passed; APK artifact, SHA-256, packaged source version, owner-security implementation, and development signing fingerprint verified. Device acceptance remains pending.
- **Build201 feature track:** Run #393 is the corrected guest-session foundation build, now applying Build189 owner security after all other source/UI patches. Compilation and tests are still in progress at the time of this update; do not mark complete until workflow and artifacts are verified.
- **CI correction:** Both branches now apply Build189 owner-only access; artifact names and source ZIP filenames derive from actual Gradle version metadata. Earlier workflow attempts failed because the owner patch was ordered before Build191; the patch was moved after the other source patches.


## 2026-12-02 — Build201 verification and guest integration plan

- **Build200:** Verified successful stability build; 114/114 tests; owner security included; APK and development signing identity inspected.
- **Build201:** Verified successful feature build; 118/118 tests; includes GuestSessionManager foundation and owner security. This does not yet constitute complete guest mode.
- **Next implementation:** Build202 should integrate temporary guest sessions end-to-end: owner-approved grant/revoke UI, duration and expiry indicator, app lifecycle handling, chat-only navigation, conversation-store non-persistence, no owner memory/history/settings/credentials access, and trusted-dispatch enforcement. Add repository and dispatcher tests for leakage, expiry, revocation, restart and race conditions.
- **After guest integration:** Continue to trusted multi-step agent execution (typed tool dispatch, task planning, approval gates, progress, recovery, and verification), then Capability Manager and official personal-service integrations.


## 2026-12-02 — Build202 guest integration verified; next phase is agent execution

- **Build200 stability:** Run #399 succeeded; APK size-report generation is now included in CI. Build200 APK hash remains `466763240312de46cd6a2ed6b2b4c7fa33749e9bafcb3706fa98272e0c121057` (see Build History for exact SHA-256).
- **Build202 feature:** Run #403 SUCCESS; NOUS 1.10.156 / code 202; 32 suites / 124 tests; 0 failures/errors/skips. Owner-only security and guest integration are in the packaged source. APK hash, signing fingerprint and APK size report verified.
- **Phase 1 status:** Guest access is code-integrated: owner approval, explicit duration, countdown, revocation, background/restart expiry, chat-only navigation, owner conversation-store isolation, non-persistence, free-only routing, hidden/blocked sensitive actions, and owner backup auto-mirror guard. Physical-device acceptance remains pending.
- **Important guest quota disclosure:** Guest chat may use the owner's configured free-tier provider keys and consume free quotas; paid routes are disabled. This is disclosed in the owner grant dialog.
- **Next phase:** Phase 2 — implement the provider-neutral trusted agent execution engine using docs/NOUS_AGENT_EXECUTION_DESIGN.md. First harden AgentToolRegistry with typed schemas and scoped one-time approval grants; then add task state machine, bounded planner/executor, progress/cancellation, idempotency, recovery and independent verification.
- **After agent execution:** Phase 3 Capability Manager/add-on framework; then Google OAuth/Gmail, Drive, Calendar and wider integrations.
- **Performance work:** APK size report is generated in CI. Build201/202 debug APKs are ~43.7 MiB; LiteRT-LM native library is ~21.64 MiB and is the primary candidate for optional companion packaging. See docs/NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md.


## 2026-12-02 — Build203 verified; provider-neutral execution is next

- **Build202:** Guest-session integration passed 124 tests; APK and signing verified. Device acceptance remains pending.
- **Build203:** Run #405 SUCCESS; NOUS 1.10.157 / code 203; 34 suites / 137 tests; 0 failures/errors/skips. APK SHA-256 `75a89448d0a8f9bc0cd8604c5b5d33418e4d58652550d7e927dc266ab258ec87`; development signing identity matches Build199–202.
- **Build203 scope:** Process-local single-use approvals bound to exact task/step/tool/argument hash/risk/owner session and expiry; owner-session revalidation in registry; app-owned task lifecycle state machine. This is a foundation only: no approval UI, provider-neutral planner/executor, production registry wiring or external tools yet.
- **Next milestone — Build204:** Implement provider-neutral task planning and bounded execution using the Build203 approval/state foundations. Add task progress events, cancellation, dependency validation, time/step/token budgets, idempotency and independent result verification. Connect owner confirmation UI only after the exact action is shown. No external side-effect tool should be enabled before this is complete.
- **Following milestone — Build205:** Capability Manager/add-on framework; then official Google OAuth/Gmail, Drive and Calendar connectors.
- **Device tests:** Build202 owner lock, guest grant/expiry/revoke, background expiry, owner history isolation and backup preservation still require real-device acceptance.


## 2026-12-02 — Build205 reliability correction (priority before Capability Manager)

- Correct the owner-lock lifecycle defect discovered during backup restore: Android document picker and other external activities trigger Activity ON_STOP, which must not be treated as the phone being locked.
- Add optional **App Lock** setting. When enabled, request the owner PIN only after the phone is actually locked (screen-off signal plus Keyguard state). When disabled, NOUS remains unlocked across normal app/screen transitions; the phone's own lock remains unchanged.
- Preserve existing PIN/recovery protection for installs that already configured an owner PIN by defaulting App Lock to enabled for those installs. New installs may leave the optional lock disabled.
- Preserve guest-session background expiry and FLAG_SECURE while the owner gate is displayed.
- Acceptance: automated tests cover preference defaults, screen-off/Keyguard gating, and Activity ON_STOP not locking; CI build/tests pass; on-device restore picker returns the selected backup and the restore dialog continues; phone lock/unlock behavior matches the toggle.
- Capability Manager is deferred until this reliability correction is built and device-tested.



## 2026-12-02 — Owner direction: NOUS should engineer missing capabilities

The owner explicitly requested that NOUS not stop at “I can't do that” when a task is blocked by a missing add-on or coding limitation. NOUS should identify what is missing, research legitimate ways to obtain or build it, explain the requirements, and proactively work on safe research, design, coding and testing. This is now a core product requirement.

**New governing capability loop:** Understand the goal → resolve installed capabilities → diagnose the exact gap → research legitimate routes → propose the safest viable solution → autonomously prepare and test safe work → obtain owner authorization at required boundaries → activate → execute the original task → independently verify → report honestly.

### Capability engineering is now a first-class roadmap stream

See **docs/NOUS_CAPABILITY_ENGINEERING_DESIGN.md** for the full architecture, security gates, UX and acceptance tests.

- **Build205 remains the immediate reliability gate:** verify the optional screen-lock-only App Lock fix through CI and device restore testing. It is not superseded by this new feature direction.
- **Build206 — Capability Manager and gap detection:** typed capability states, gap analyzer, legitimate fallback resolver, capability proposals and tests.
- **Build207 — Research and engineering workspace:** evidence-backed official API/SDK/open-source research, feasibility/license/cost/security review, isolated code workspace, bounded progress and cancellation.
- **Build208 — Build/test/supply-chain gate:** isolated CI, static/security/license/secret checks, dependency inventory/SBOM, artifact provenance and rollback.
- **Build209+ — Controlled activation and task continuation:** owner-approved install/permissions/connections, enable/disable/update/rollback, then continue the original task and verify it.

Build numbers are planning targets and may be adjusted to preserve the active build sequence. These are not claims that the capabilities already exist.

### Critical autonomy boundary

NOUS should not repeatedly ask permission for routine, reversible research and isolated prototype work covered by owner policy. It must still ask before production installation, Android special permissions, OAuth scopes, private-data transfer, paid services, external side effects, security/account changes or other consequential actions. No bypassing authentication, quotas, paywalls, licensing, platform protections or service terms. Generated code remains untrusted until it passes review and CI; it cannot install or authorize itself.

### Roadmap sequencing correction

Older roadmap text that still labels Capability Manager as Build205 or Build204 as the next execution milestone is historical. The authoritative current sequence is Build204 verified; Build205 app-lock reliability correction pending CI/device acceptance; Build206 capability catalog/gap detection; then the engineering and promotion milestones above.

## Build206 — Capability Catalog Integration (CI verified)

Build206 now connects the capability-gap analyzer to the actual trusted tool registry and task-plan validator. Registered tool capabilities expose state, risk, cost, required connections and permissions. Missing handlers are not misreported as ready, and paid capabilities without owner authorization resolve to NEEDS_OWNER_ACTION. CI run #643 passed 167 tests, CodeQL and Android Lint. The next step is a user-facing Capability Explorer and Add-on Studio proposal pipeline; this build does not itself authorize tools or install add-ons. See docs/NOUS_BUILD206_STATUS.md and docs/NOUS_RESEARCH_STANDARDS.md.

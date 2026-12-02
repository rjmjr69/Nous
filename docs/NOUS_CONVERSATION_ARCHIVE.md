# NOUS — Consolidated Conversation and Decision Archive

**Purpose:** Preserve project-relevant ideas and decisions from earlier NOUS conversations in one durable, searchable repository reference.

**Coverage note:** This is a structured consolidation of NOUS-related information available to the current assistant through project handoffs, remembered conversation summaries, and accessible prior-conversation extracts. It is **not a verbatim transcript export** and cannot guarantee that every message from every historical chat has been retrieved. Original ChatGPT threads remain separate. Add newly recovered material with its date/source and preserve disagreements or uncertainty rather than silently resolving them.

**Scope:** NOUS Android project discussions. Unrelated personal conversations are not copied into this technical archive.

## 1. Product purpose and governing idea

The owner wants NOUS to become more than a chatbot or a thin wrapper around one AI provider: a personal assistant “on steroids,” capable of everything the current ChatGPT experience can do where practical, plus an expanding set of useful capabilities and workflows.

The owner’s aspiration was expressed as wanting NOUS to be everything the assistant currently is and also the things the assistant would wish it could do. Translate that ambition into a disciplined product rule: continuously identify useful capabilities, research legitimate ways to implement them, and add them through controlled, tested, owner-approved modules.

**Governing principle:** Understand the task. Find a legitimate way. Obtain permission when necessary. Execute. Verify. Report honestly.

NOUS should:
- Understand desired outcomes rather than require users to know which tool to invoke.
- Plan multi-step work, discover suitable capabilities, request permissions, execute, verify, recover, and report.
- Expand through modular capabilities and integrations without compromising security, privacy, cost controls, or device performance.
- Keep the owner in control of access, data, memory, credentials, spending, and consequential actions.

## 2. Non-negotiable owner requirements and constraints

### Cost and provider use
- Free-first is a core requirement, not a marketing preference.
- Free Only must be a hard execution restriction, not merely a routing preference.
- Never silently use paid models, APIs, cloud services, subscriptions, or purchases.
- Paid use requires explicit owner authorization for the specific use; budget/limits should be visible and enforceable.
- Do not claim unlimited free AI. Providers control quotas, model availability, and terms.
- Prefer free tiers, open-source options, public APIs, and Android platform capabilities.
- If no free route can complete a task, explain the limit and ask before paid use.

### Size and device resources
- Keep the app and base APK as small/light as practical.
- Avoid unnecessary dependencies, bundled model weights, large assets, duplicate libraries, and always-on background services.
- Measure APK size and consider RAM, CPU, battery, storage, startup, network, and API quota impact.
- Keep setup, GitHub, signing, and installation workflows usable from an Android phone.
- Retain offline/local utility where practical.

### Owner control, privacy, and security
- Owner-only access protected by PIN/recovery.
- Temporary guest access may be granted by the owner, with expiry and revocation.
- Guest access must not expose owner history, keys, settings, connected accounts, memory, projects, backups, phone actions, or agent execution.
- Guest conversations should not persist into owner data.
- A model response cannot grant permissions or approve its own actions.
- Sensitive actions require explicit approval.
- Never expose or commit API keys, OAuth tokens, passwords, or signing material.
- Treat external content (email, web pages, attachments, tool results) as untrusted.
- Report attempts, success, partial completion, failure, and blocked actions accurately.

## 3. Assistant experience and UI ideas

- Clean, modern Android interface inspired by the clarity of ChatGPT’s chat layout.
- Keep the main chat uncluttered and lightweight.
- “How can I help?” welcome banner should appear only in an empty idle chat and disappear once a conversation begins.
- Keep the message composer persistent and usable.
- Support pinch-to-zoom in the response/message window only; do not scale the entire app.
- Tips toolbar must be readable: tips should remain visible until the user advances or closes them, rather than flashing and disappearing.
- Response text should be selectable/copyable in the intended response area.
- Make provider/model/routing diagnostics accessible and understandable.
- Show actual provider and exact model ID, selected routing mode, attempted route order, and fallback reason—not merely the requested model or a generic label.
- Include a Copy Diagnostics action.
- User asked for a project checklist and guide PDF during earlier UI work.
- Maintain accessibility and readable text without forcing global font changes.

## 4. AI provider, routing, and multimodal ideas

### Provider architecture
- Gemini was initially intended as the primary provider, with Flash-family models and quota-aware routing.
- Support additional providers through modular adapters.
- OpenRouter should be a first-class provider, not an incidental fallback. Use its OpenAI-compatible API at `https://openrouter.ai/api/v1`, catalog model IDs, streaming, tool calls, and standard response format where supported.
- Distinguish the OpenRouter gateway from the underlying serving provider/model.
- Pollinations has a separate role for image generation and should not be misreported as a normal text provider.
- Keep image generation independent from text-model routing.
- Support multimodal/image-capable fallbacks where available.
- Do not claim image generation succeeded if only a placeholder or failed response was returned.

### Routing requirements
- Respect selected routing mode and provider priorities.
- Free-first routing with Gemini preferred where healthy, then eligible free alternatives.
- Suggested route order recorded in earlier discussions: Gemini 3.8 Flash → Gemini 3.5 Flash-Lite → OpenRouter free models → additional eligible OpenRouter free models → Pollinations last for its appropriate role. Re-evaluate model availability against live provider catalogs; do not assume historical IDs remain valid.
- Detect 429/quota exhaustion and use persistent cooldowns, bounded exponential backoff, and eligible fallback.
- Skip aliases/models known to be unavailable or quota-blocked, and explain why.
- Add caching/deduplication, token/image optimization, usage monitoring, provider status, and cost controls.
- Prevent duplicate actions and accidental repeated API requests.
- Display attempted vs actual routes and measured latency accurately.
- Keep routing modes meaningfully distinct; prior tests exposed modes that appeared to produce identical answers or preserve the same primary provider despite the selected mode.

### Gemini-specific history
- Owner reported Gemini quota errors despite believing no Gemini requests had been made that day.
- A new Gemini API key was generated and tested, but Gemini still did not produce a successful response in the reported device tests.
- Diagnostics repeatedly showed 429/quota cooldown; OpenRouter fallback succeeded.
- Prior error mentioned obsolete `models/gemini-2.5-flash-lite`; Build199-era patch replaced it with `models/gemini-3.5-flash-lite`.
- GeminiDiagnostics.kt was introduced to query the models endpoint, enumerate available models/methods, and perform a small direct generation test while returning redacted quota details.
- Google Interactions API migration was discussed after Google recommended it for newer projects. A full migration is not recorded as completed. Legacy generateContent remains a supported path; implementation must be checked against current official API docs.
- Need capture exact Google error payload, project/quota configuration, model list, and supported methods before diagnosing the root cause.

### OpenRouter integration and related developer-tool opportunity
- Owner shared OpenRouter emails dated Nov 29 and Dec 1, 2026.
- Nov 29: OpenRouter provides an OpenAI-compatible endpoint; base URL and API key can be changed while retaining a compatible SDK request format; streaming, tool calls, standard responses, and model catalog IDs are supported.
- Dec 1: Ori Harness ecosystem email described use of OpenRouter with multiple coding/agent harnesses (Claude Code, Codex, OpenCode, Hermes, Grok Build, Pi, Prime Agent, DeepSeek Harness, etc.), browser auth, model selection, provider failover, and usage monitoring.
- Owner saw this as two related opportunities: first-class OpenRouter integration in NOUS, and a separate developer-tooling opportunity. Do not conflate harness tooling with the Android app's provider integration.
- OpenRouter free model results were successfully used in Build194-era owner tests; actual serving provider and model IDs were shown.

## 5. Agent execution, capabilities, and self-expansion

Long-term requirements:
- Typed tool registry with schemas and validated arguments.
- Capability catalog and state labels such as available, needs connection, needs permission, needs implementation, unsupported, temporarily unavailable, and blocked.
- Risk classification and app-owned approval gates.
- Task planner, dependency graph, execution state machine, progress updates, checkpoints, cancellation, bounded retries, idempotency, recovery, and partial completion.
- Independent verification of results.
- Task history/audit trail with privacy and retention controls.
- Discover and research new official APIs/SDKs when a request cannot be completed.
- Propose add-ons and integrations with clear prerequisites, cost, permissions, resource impact, limitations, and test status.
- No self-installing code, self-granted permission, or silent self-deployment. Owner approval and a controlled development pipeline are mandatory.

Capability families discussed or planned:
- AI providers and multimodal models.
- Web research and source-backed reports.
- Gmail and supported communications.
- Drive, Dropbox, local files, and document management.
- PDF/forms/spreadsheets/presentations.
- Calendar, contacts, reminders, task planning.
- Android device assistance and approved automation.
- Coding, GitHub, CI, diagnostics, APK builds.
- Memory, project workspaces, adaptive learning, proactive automation.
- Capability/add-on manager and control center.

## 6. Personal integrations and workflows

### Google services
- Official Google OAuth with least-privilege scopes.
- Secure token storage, refresh, disconnect, and revocation.
- Gmail search/read threads/messages, metadata and attachments.
- Draft replies; sending requires owner approval.
- Drive search/read/create/update; sharing requires approval.
- Calendar search and scheduling; consequential changes require confirmation.
- Contacts and other supported services later.

### Dropbox and other files
- Dropbox integration was included in the broader personal assistant roadmap.
- Search, inspect, read, create, organize, move, export, and share with explicit permission boundaries.
- Maintain source attribution and distinguish local files from cloud connector data.

### Documents and research
- Web research with citations and evidence quality.
- Multi-source comparison.
- PDF extraction including scans where practical.
- Fill and create forms/documents using existing templates when possible.
- Create/edit/export office documents, reports, spreadsheets, presentations.
- Compare versions and identify changes.
- Keep project-specific approved knowledge and source files searchable.

### Android/device and automation
- Use supported Android APIs/intents and user-authorized capabilities.
- Accessibility-based interactions require informed consent and narrow scope.
- Reminders, recurring tasks, scheduled summaries, event-triggered workflows.
- Background monitoring must be opt-in and respect OS scheduling/battery restrictions.

## 7. Security, owner lock, guest sessions, and backup

### Owner-only access
- Build189 introduced owner-only access foundation: first-run 6–12 digit PIN, Android Keystore-backed HMAC verifiers, one-time recovery code, PIN rotation, escalating lockout, lock on stop/restart plus manual lock, FLAG_SECURE while locked, and owner-session requirement for PhoneCommandExecutor.
- Device acceptance tests were still pending in the recorded handoff.

### Guest sessions
- Temporary guest session requested as next security step after owner-only lock.
- Owner explicitly grants session and duration; 5-minute to 8-hour range was implemented in the manager foundation.
- Low-risk allowed operations include chat, public web research, and ephemeral draft creation.
- Owner history, settings, credentials, connected accounts, memory, persistent conversations, agent tools, Android actions, sending/sharing, purchases, and deletion are blocked.
- Session expiry, owner revocation, restart behavior, UI indicator, repository-level isolation, and no-persistence enforcement all require integration and tests.
- Build201 manager alone is not a complete guest mode/security boundary.

### Backup/restore
- Backup support evolved through Key Vault v1, System Backup v2, System Backup v3, and legacy Workspace Bundle compatibility.
- Build197 System Backup v2 included provider keys, linked-account tokens, settings, conversation history, trigger rules/actions, app preferences, skill/connector data, and assistant state; Android permission grants/device-bound Keystore and some original full-resolution attachments were excluded.
- Build198 System Backup v3 introduced AES-256-GCM, PBKDF2-HMAC-SHA256 310,000 iterations for new backups, backup history, selective restore, and compatibility with older wrappers.
- Build200 first-launch restore path still had a critical gap: it used a Key Vault-only importer rather than the same format-aware restore logic as Settings. Must unify handling for Key Vault v1, System Backup v2/v3, and supported legacy Workspace Bundle.
- Test wrong passphrase, corrupt file, cancellation, selective restore, partial failure, compatibility, and real-device first launch.
- Do not uninstall/clear app data before verified external backup and signing compatibility.

## 8. Build and conversation milestones captured so far

This is a topic-level history; exact build/run metadata belongs in docs/NOUS_BUILD_HISTORY.md.

- Early project: user requested an Android Studio app and installable APK, Gemini-primary, original branding/logo, modern GUI, support for additional engines, larger image uploads, saved progress/ZIP packaging.
- Aether AI v1.4.0 era: model manager settings provider=gemini, model=flash, routing=quota, free-only=true, fallback=true; paid providers require explicit authorization.
- Builds 140 and earlier: UI, routing, image generation, and release signing planning. Signing deferred until official release.
- Build143/144 discussion (Nov 29, 2026): Build143 ZIP was available as foundation. Proposed Build144 work included conversation search/management, provider-failure tracking, Gemini quota recovery, duplicate-action prevention, task/background reliability, heartbeat reliability, and expanded tests. Build144 archive was not created because the binary ZIP could not be retrieved; assistant correctly avoided reconstructing from incomplete extracted text.
- Build181 (Dec 1): persistent tap-controlled Tips panel with Next Tip/Close; 76/76 tests reported passed; preserved image-generation fixes.
- Build182: paid-provider protection, Gemini quota/service/model fallback, credential-aware alias skipping, and routing mode correction; version 1.10.136; 80/80 tests passed.
- Builds183–186: mode-aware routing, actual route evidence, local aggregate interaction counts/adaptive welcome ordering, route attempt history, and chat-only pinch zoom.
- Build187: structured Gemini quota diagnostics and persistent cooldown details.
- Build188: ChatGPT-like chat redesign, empty state, centered messages, feedback controls, persistent composer.
- Build189: owner-only access foundation described above.
- Build194: Smart fallback ordering; 103 tests; OpenRouter actual provider/model reporting verified by owner.
- Build195: local OpenRouter usage ledger and monthly budget guard; 109 tests; not yet concurrency-safe pre-request reservation/reconciliation.
- Build197: System Backup v2 and Gemini diagnostics foundation; 111 tests.
- Build198: System Backup v3; 111 tests; temporary debug signing identity differed from later development signing.
- Build199: APK compiled but test dependency resolution blocked by Maven Central HTTP 429; signing continuity issue surfaced.
- Build200: corrected build run #385 succeeded; first-launch restore device validation and shared format-aware import path remained incomplete.
- Build201: guest-session foundation on feature branch; run #387 succeeded; manager and tests added, but not integrated across app repositories/dispatcher/lock UI. Artifact label mistakenly said Build200.
- Parallel development was adopted: stability branch and feature branch, with integration only after independent tests/review/signing/version checks.

## 9. Current project constraints and next sequence

Use the live repository and CI as source of truth; this archive may be incomplete or stale.

Immediate work:
1. Fix Build201 workflow artifact naming and inspect actual test reports/APK metadata/certificate.
2. Complete shared format-aware first-launch/Settings restore dispatch and tests.
3. Integrate guest sessions across owner lock UI, repositories, persistence, and trusted dispatcher; enforce no leakage and expiry/revocation.
4. Build typed agent execution engine, approvals, progress, recovery, verification.
5. Build Capability Manager and modular add-on framework.
6. Begin Google OAuth/Gmail, then Drive/Calendar/Dropbox.
7. Expand research, documents, memory, automation, Android assistance, developer workflows.
8. Optimize APK/resource footprint and preserve phone-based build/install path.

## 10. How to append recovered conversation material

For each recovered item, include:
- Approximate or exact date/time and source chat title/link if known.
- User request/idea in concise faithful wording.
- Decision/status: accepted, rejected, deferred, implemented, tested, device-verified, unresolved.
- Related build, file, issue, or roadmap section.
- Confidence: direct transcript, remembered summary, repository record, or inferred linkage.

Do not turn a suggestion into a committed requirement without owner confirmation. Do not erase contradictory historical ideas; record the evolution and the final decision with dates.

---
**Related documents**
- docs/NOUS_START_HERE.md
- docs/NOUS_MASTER_HANDOFF.md
- docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md
- docs/NOUS_BUILD_HISTORY.md
- docs/NOUS_CHANGELOG.md


## 11. Earlier Aether AI product history recovered from prior conversations

The following details were recovered from earlier project discussions and should remain part of NOUS's design history. They are separated into owner requirements and assistant proposals so that historical suggestions are not mistaken for final approval.

### Original project and Aether AI 2.0 / 3.0 ideas
- On 2026-11-26, the owner requested a complete Android Studio project and installable APK, original branding/logo, Gemini as the primary provider, and the ability to add/switch to other AI engines.
- Earlier architecture proposals included modular provider adapters, multi-turn context, local conversation history, per-provider model/key settings, attachments, voice, research, image generation, agents, themes, and extension support.
- A 2.0 proposal described Gemini/OpenAI switching, multi-turn context, local history (up to 300 messages in that proposal), and per-provider models/keys.
- A 3.0 proposal suggested voice, an image studio, deep research with citations, PDF/document handling, agents/workflows, multiple conversations, TTS, custom agents, and a plugin marketplace. These are historical proposals; prioritize against the current roadmap and do not assume every proposal was approved or implemented.

### Aether AI 1.5.0 conversation and persistence requirements
The owner explicitly required that a 1.5.0 effort preserve the working 1.4.0 behavior, especially:
- Image handling.
- Provider switching.
- Draft recovery.
- Camera fixes.

The owner also requested a more robust conversation system:
- Room-backed conversations and messages.
- Automatic conversation titles.
- Rename, search, delete, and reopen conversations.
- Migration of existing SharedPreferences history.
- Preserve attachment associations.
- Test database migrations, app restarts, and provider switching.

This history is relevant to future conversation-store refactoring: do not replace the current persistence implementation casually or regress attachment/history continuity. The current repository uses per-conversation JSON files; compare this against the earlier Room proposal before deciding whether a Room migration is worthwhile.

### Project checkpoint / delivery packaging
- The owner requested a ZIP containing the complete Android Studio project, project checkpoint, roadmap, test report, README, and changelog.
- The request was explicit; the earlier conversation summary indicated the ZIP had not yet been created at that time.
- Keep this as a delivery/documentation requirement when a complete source snapshot or milestone handoff is requested. Avoid confusing a source-only archive with an installable APK or a full project checkpoint.

### Attachment-size and media handling proposals
- An earlier Aether AI iteration raised the image upload cap from 5 MB to 12 MB.
- Assistant proposals included exploring 20–50 MB inputs with compression/resizing, multi-image selection, camera capture, and gallery import. Treat the larger size range as a proposal rather than a confirmed owner requirement.
- Any increase must be balanced against memory, bandwidth, API provider limits, processing time, and APK/device resource use.

### Current milestone naming captured in the earlier roadmap discussion
The 2026-12-02 roadmap discussion proposed:
- Build200: first-launch backup/restore correction.
- Build201: guest sessions.
- Build202: trusted agent execution foundation.
- Build203: Capability Manager.
- Build204 and later: Google OAuth/Gmail, Drive, Calendar and broader integrations.

These milestone numbers are planning labels, not evidence that a build is complete. Always verify current source, workflow, artifacts, and tests before marking a milestone done.

### Provenance and confidence
- The Aether AI 1.5.0 and 2.0/3.0 notes are recovered from prior-conversation summaries, not verbatim transcript exports.
- The 2026-12-02 universal assistant principle and Build200–204 roadmap are recorded from the recent planning conversation.
- Where exact timestamps, complete wording, or original thread links are unavailable, do not invent them. Add direct transcript references if they become accessible later.


## 2026-12-02 — Performance research and lightweight architecture ideas

The owner requested ongoing research into prior art, compression, modular app design and ways to add capability without bloating the core APK. A dedicated performance strategy document was created. Key finding from Build201: the optional LiteRT-LM runtime contributes a 21.64 MiB native library to the core APK. A separately signed Local AI companion package is proposed for direct-APK distribution, while Android App Bundle / Play Feature Delivery remains an option for Google Play distribution. This is a researched proposal, not an implemented feature. The two largest NOUS brand PNG assets were experimentally converted to WebP quality 90 with about 90.6% combined byte reduction; visual/device acceptance is still required.

## 2026-12-02 — Build202 guest access integration prototype

A Build202 prototype was prepared to integrate temporary guest sessions end-to-end: owner-approved grant/revoke UI, expiry indicator, chat-only navigation, conversation-store isolation, non-persistence, free-only routing, and dispatcher restrictions. The owner-data store gate blocks history reads and writes in guest mode. The backup auto-mirror effect is explicitly gated so the empty guest-visible conversation list cannot overwrite the owner's encrypted backup. The owner grant dialog discloses that configured free-tier API keys may be used and their free quotas consumed; paid routes remain blocked. The agent registry now requires a GuestSessionManager dependency, preventing callers from accidentally omitting guest policy. Local structural checks and a 12-assertion Kotlin smoke test passed; full Android Gradle CI remains pending.


## 2026-12-02 — Google AI Edge Gallery prior art

Research identified Google's open-source AI Edge Gallery as a strong reference for NOUS local AI/model management. Its Kotlin Android source separates model downloader abstractions, a LiteRT-LM downloader, storage manager and download planner. Notable ideas include resumable partial downloads, free-storage checks that account for ZIP extraction space, model import/delete/cancel, and benchmarks for initialization, TTFT, prefill throughput and decode throughput. These patterns are candidates to adapt, not a dependency to import wholesale. See docs/NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md.


## 2026-12-02 — Agent execution prior art and safety lessons

Google AI Edge Gallery separates agent runtime/session lifecycle, tool definitions, dispatcher, per-task execution context and action events. Its SensitiveDataGuard is conversation-scoped, serializes consent prompts, fails closed without an approval channel, and supports allow-once/allow-for-conversation. Its default executor does not implement a provider-neutral outer agent loop; tool-call loops depend on the underlying runtime. NOUS should reuse the separation and consent ideas but implement its own bounded provider-neutral planner/loop and stronger action verification/owner approvals. See docs/NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md.


## 2026-12-02 — Trusted agent execution design

A dedicated design specification was prepared for NOUS's provider-neutral task planner and trusted execution engine. It requires typed tool contracts, app-generated single-use approvals scoped to exact arguments, a bounded state machine, progress/cancellation, idempotency, recovery, verification and audit. The current AgentToolRegistry's Boolean `userApproved` parameter is not sufficient for real external side effects and must be replaced before those tools are enabled. The design draws on Google AI Edge Gallery's execution-context and sensitive-data consent patterns but avoids adopting its runtime dependency or relying on provider-specific agent loops. See docs/NOUS_AGENT_EXECUTION_DESIGN.md.


## 2026-11-26 — Original Aether AI project launch and Aether AI 1.2.0 history (recovered)

A further prior-conversation search recovered these details:
- At 2026-11-26 04:32:36 UTC, the owner requested a complete Android Studio project and installable APK, an original app name/logo, Gemini as the primary AI provider, and the ability to add/switch other AI engines.
- The project was branded AETHER AI and used Kotlin with Jetpack Compose and modular provider adapters. An earlier status note said a verified APK was not yet available because the initial environment lacked Android SDK/Gradle; treat this as historical context, not current build status.
- Aether AI 1.2.0 was described as adding image understanding and voice dictation. The image upload cap was initially 5 MB and the owner explicitly requested increasing it to 12 MB per image at 2026-11-26 04:40:53 UTC.
- Early assistant-generated builds were repeatedly described as uncompiled/untested. Do not treat those historical feature claims as verified implementations. The current Build/CI history and live source are authoritative for what is actually built.
- The 12 MB per-image upload requirement remains a recovered owner constraint unless superseded by a later explicit decision. Any further increase should be measured against device memory, compression, network and provider limits.


## 2026-12-02 — Build202 guest integration verified

Build202 / NOUS 1.10.156 / code 202 completed successfully on feature/guest-agent-foundation. Run #403 passed 124 tests across 32 suites with no failures, errors or skips. The APK SHA-256 is b1f2246420f9ae6ba4f7a15fe4b1236dc4745b8ce36829564a1f12a6ed5e9c8d; the development signing certificate fingerprint matches the Build199/200/201 certificate. Guest sessions are code-integrated with owner approval, expiry/revocation, chat-only UI, owner conversation-store gate, non-persistence, free-only routing and backup auto-mirror protection. Physical-device acceptance remains pending. Next phase is the trusted agent execution engine; see docs/NOUS_AGENT_EXECUTION_DESIGN.md.


## 2026-12-02 — Owner feedback: optional app lock and backup restore

- **Request:** The owner reported that selecting a backup in Android's system file picker causes NOUS to lock and lose the selected file. The owner clarified that NOUS must not lock whenever the screen/activity changes; automatic app locking should occur only when the phone itself locks. The owner also requested an on/off setting for people who do not want NOUS's extra lock, noting that they personally are not concerned about someone having the phone.
- **Accepted implementation:** Treat Android Activity ON_STOP as a normal lifecycle transition, not a lock signal. Use the device screen-off/Keyguard state for optional automatic locking. Add a persisted App Lock toggle. Preserve guest-session expiry and explicit manual Lock NOUS behavior.
- **Status:** Build205 patch committed on feature branch; CI and device verification pending.



## 2026-12-02 — Owner requirement: NOUS should develop missing capabilities

The owner agreed with the governing principle that NOUS should figure out how to accomplish a task, find a legitimate available capability, obtain authorization when needed, execute and prove what it accomplished. The owner added an important extension: when NOUS cannot do something because an add-on is missing or there is a coding limitation, it should explain what is missing, investigate legitimate ways around the limitation, and get to work developing the required capability rather than often replying “no.”

Product interpretation:
- Missing capability is an engineering/discovery problem, not an automatic terminal refusal.
- NOUS should research official APIs/SDKs, Android platform capabilities, existing tools and maintained open-source projects; assess feasibility, licensing, cost, security, privacy and device impact.
- It should proactively prepare designs, isolated prototypes and tests within bounded resource limits, with progress updates and resumability.
- It must not silently install generated code, grant itself permissions, connect accounts, transfer private data, use paid services, or perform consequential external actions.
- It must not bypass authentication, provider quotas, paywalls, licensing, platform protections or terms of service.
- Once a reviewed module is explicitly approved and activated, NOUS should return to the original task, execute it through trusted tools and independently verify the result.
- It should ask only when an owner decision, permission, credential, paid resource, device-only action or consequential approval is genuinely required; do not repeatedly interrupt routine safe research and prototype work.

Design specification: docs/NOUS_CAPABILITY_ENGINEERING_DESIGN.md.
Planned sequence: Build205 reliability verification; Build206 Capability Manager/gap detection; Build207 research and isolated engineering workspace; Build208 CI/security/supply-chain gate; Build209+ controlled activation and task continuation.

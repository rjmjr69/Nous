> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 #55–Build313 #63 passed exact-head PR CI (#1959, #1962, #1979, #2008, #2015, #2013, #2036, #2046). Build310 restart coverage recreates DataStore/registry objects against the same file, not a physical Android OS process kill. Build314 #64 passed exact-head PR CI #2072; Full/Lite tests, Lint, APKs, source archive and artifacts passed. Build315 #65 passed exact-head PR CI #2068. Build316 #66 clean-mainline dispatch port passed exact-head PR CI #2075. Build317 #68 v2 is stacked on Build316 and exact-head PR CI #2106 is running; earlier #67 is stale-base and will be superseded after #68 validates. Build314 is 126 ahead / 35 behind main; Build311 89 ahead / 35 behind. No wholesale merges; all PRs remain draft/open and no merge, signing, distribution or device acceptance is authorized.

> **Latest NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code305. Merged PRs #46, #47, #49, #50, #52 and #54. Build306–313 have exact-head PR validation passes. Build314 #64 fresh exact-head PR CI #2072 is running; prior runs cancelled after updates. Build315 #65 code-bearing head passed PR CI #2068 including Full/Lite tests, Lint, debug APK assembly and artifact uploads. Build316 #66 clean-mainline Build306 dispatch port is under PR CI #2075. Build314 is 126 ahead / 35 behind main and Build311 is 89 ahead / 35 behind; no wholesale merges. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is authorized.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code 305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 #55 passed #1958/#1959; Build307 #57 passed #1961/#1962; Build308 #58 passed #1978/#1979; Build309 #59 passed #1993/#1994; Build310 #60 passed #2014/#2015; Build311 #61 passed #2011; Build312 #62 passed #2019 (Full/Lite 637 each); Build313 #63 passed #2030 (Full/Lite 638 each). Build314 #64 corrects strict privacy request wiring and restores current mainline OpenRouter adaptive Smart/Fastest routing after finding Build311 was 35 commits behind and 89 ahead of main; fresh PR CI #2045 is running. Build312/313/314 are siblings on Build311; Build310/311 are siblings on Build309. Reconcile deliberately. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is claimed.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code 305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 PR #55 passed #1958/#1959; Build307 PR #57 passed #1961/#1962; Build308 PR #58 passed #1978/#1979; Build309 PR #59 passed #1993/#1994; Build310 PR #60 passed #2014/#2015; Build311 PR #61 passed #2011. Build312 PR #62 passed #2019: Full/Lite 637 tests each, zero failures/errors/skips, lint/APKs/artifacts passed. Build313 PR #63's first #2023 run exposed a Compose test harness issue (Build.FINGERPRINT null under plain JUnit); fixed with RobolectricTestRunner/SDK35; follow-up #2030 running. Build314 PR #64 wires owner-enabled ZDR/data-collection filters into actual OpenRouter request payloads while preserving allowlists/price caps/sort; PR #2035 running. Build312/313/314 are siblings on Build311; Build310/311 are siblings on Build309. Reconcile deliberately before integration. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is claimed.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / 1.10.292 / code 305; merged PRs #46, #47, #49, #50, #52 and #54. Build306 PR #55 passed #1958/#1959; Build307 PR #57 passed #1961/#1962; Build308 PR #58 passed #1978/#1979; Build309 PR #59 passed #1993/#1994; Build310 PR #60 passed #2014/#2015; Build311 PR #61 passed #2011. Build312 PR #62 adds a task-lifetime observation-lineage overflow latch after observation 257; PR CI #2019 is running. Build313 PR #63 fixes Tasks-screen compact-display scrolling with bounded nested lists and Compose UI tests; PR CI #2023 is running. Build310/311 are siblings on Build309; Build312/313 are siblings on Build311. Reconcile deliberately before integration. All feature PRs remain draft/open; no merge, signing, distribution or device acceptance is claimed.

> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / version 1.10.292 / code 305. Merged: #46, #47, #49, #50, #52, #54. Build306 PR #55 passed exact-head push #1958 / PR #1959. Build307 PR #57 passed #1961 / #1962. Build308 PR #58 push #1978 passed; PR #1979 is running. Build309 PR #59 push #1982 and PR #1983 are running. Docs PR #56 previously passed #1960; this refresh requires revalidation. All feature PRs remain draft/open; no merge, release signing or distribution is authorized. Physical-device owner/guest, lock, accessibility and Pollinations image acceptance remain outstanding.
>
> **Current live documents:** [Build status](NOUS_CURRENT_STATUS_2026-12-10.md) · [Build milestones](NOUS_BUILD_MILESTONES_2026-12-10.md) · [Build309 provenance research](NOUS_BUILD309_PROVENANCE_RESEARCH_2026-12-10.md).

> **NOUS mainline checkpoint — December 7, 2026:** Build303 integration #46, OpenRouter routing #47, provider attribution #49, Pollinations HTTP security #50, Build304 owner privacy #52 and Build305 encrypted action journal #54 are merged. Main version 1.10.292 / code 305. Build306 PR #55 targets main at version 1.10.293 / code 306. Initial CI #1951/#1952 found a scope-less async test compile issue, fixed in commit 4b9ef813a857f82d60941af5f926b86060719c03; fresh push #1953 and PR #1954 are running. PR #48 prior CI #1950 passed; this documentation refresh requires fresh CI. No automatic retry or at-most-once remote guarantee is claimed.

> **Combined validation checkpoint — December 6, 2026, 9:48 PM EST:** PR #52 combined Build304 head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0` includes Work Center owner-session privacy plus verified-step agent checkpoint hardening. Push #1861 and PR #1862 are in progress; earlier #1779/#1780 validated the Work Center-only head. Standalone PR #53 passed #1828/#1829; its code is ported into #52 and #53 will close as included after #52 passes.
> PR #50 safe image-error diagnostics latest head `4853a56ac5d9a6fc51a4b0340864291767dfbe87` is under PR CI #1874; prior #1813 passed redirect and prompt-path tests only. PR #47 routing precedence correction head `08dad6762df5a1cca85be49ff0385a28a809c04b` is under PR CI #1885; prior #1725 passed before the correction. PR #46 #1776 and PR #49 #1731 passed. Main remains Build285; no merge or release signing.

---

> **Combined validation checkpoint — December 6, 2026, 9:44 PM EST:** PR #52 combined Build304 head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0` includes Work Center owner-session privacy plus verified-step agent checkpoint hardening. Push #1861 and PR #1862 are in progress; previous #1779/#1780 validated the Work Center-only head and are not final combined validation. Standalone PR #53 passed #1828/#1829; its code is ported into #52 and #53 will close as included after #52 passes.
> PR #50 added safe image-error diagnostics; latest head `4853a56ac5d9a6fc51a4b0340864291767dfbe87` is under PR CI #1874. Earlier #1813 passed redirect and prompt-path tests but does not validate the new diagnostic test. PR #46 #1776, PR #47 #1725 and PR #49 #1731 passed. Main remains Build285; no merge or release signing.

---

> **Combined Build304 validation — December 6, 2026, 9:42 PM EST:** PR #52 now includes both Work Center owner-session privacy and PR #53's verified-step checkpoint fix. Combined head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0`, 8 ahead / 0 behind PR #46, Build 1.10.291 / code304. Exact-head push run #1861 is in progress. Earlier #1779/#1780 validated the Work Center-only head, not this combined head. Standalone PR #53 passed #1828/#1829; it remains open until the combined Build304 run passes, then it can be closed as included in #52.
> PR #46 current head passed #1776; PR #50 current head passed #1813; PR #47 #1725 and PR #49 #1731 passed. Main remains Build285; no feature merge or release signing.

---

> **Final CI checkpoint — December 6, 2026, 9:36 PM EST:** PR #53 final head `534e2cdb1995fbe2f345d11779b980c1e0b7bc1a` passed both push #1828 and PR #1829. The verified-step checkpoint regression now passes; Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive, diagnostics and artifacts succeeded. It is Build303 (1.10.290 / code303), stacked on PR #46—not Build304.
> PR #52 Build304 passed both #1779/#1780; PR #50 passed PR #1813; PR #46 passed #1776. Main remains Build285; no feature merge or release signing. All active PRs remain draft.

---

> **Agent checkpoint implementation — December 6, 2026, 9:24 PM EST:** PR #53 now includes the implementation after its test-first regression exposed the gap. Exact head `534e2cdb1995fbe2f345d11779b980c1e0b7bc1a` records verified step IDs immediately after independent verification and before the next step dispatch. Test-only run #1821 failed as expected (604 Full tests, one failure); final-head push #1828 and PR #1829 are in progress. Do not mark fixed until both pass. Recovery remains review-only; durable idempotency remains required before external writes or autonomous retries.
> PR #52 Build304 passed #1779/#1780; PR #46 passed #1776. PR #50 current head has HTTP redirect and image path-encoding tests; PR run #1813 passed. Main remains Build285; no merge or release signing.

---

> **Current NOUS checkpoint — December 6, 2026:** Main remains Build285 / versionCode 285; Build303 and Build302 feature heads passed both exact-head push/PR CI (602 and 598 Full/Lite tests per variant respectively), and Build301 passed both (596 each). PR #46 v3 is 28 ahead / 0 behind current main; both push #47728421558 and PR #47728426389 passed tests, Lint, debug APKs, metadata, source archive and diagnostics. It includes the Build296–303 selected port plus Work Center and welcome accessibility improvements.
> **Independent hardening:** PR #47 Fastest-to-latency routing, PR #49 OpenRouter selected-provider metadata, and PR #50 credential-safe no-redirect clients all passed their exact-head PR workflows and uploaded debug/source/diagnostic artifacts. PR #48 synchronizes 19 project documents. All remain draft/open; no merge or release approval is implied.
> **Superseded branches:** PR #44 v2 is 24 ahead / 31 behind and replaced by #46. PR #45 GUI-only work is included in #46. PR #29 is unsafe because a later followRedirects(true) overrides its false setting; PR #50 replaces it.
> **Other gates:** Mainline agent cancellation, owner approvals, encrypted checkpoints and review-only recovery are present; WorkManager is not autonomous execution. Pollinations physical-phone image generation remains unverified. Three current Dropbox Paper docs have been created, populated and re-read; legacy Markdown recovery copies remain unmodified because Paper reports they are unavailable for editing.
> **Invariants:** Free Only default, no automatic paid provider/fallback, exact-action owner approval, owner/guest isolation, no model self-authorization, no unapproved permissions/background execution, truthful provider/model/cost attribution, accurate ZDR caveat, endpoint health informational, response-only zoom.

---

# NOUS Trusted Agent Execution Engine — Design Specification

**Status:** Historical design baseline from Build222. Current implementation and remaining work are summarized in the live checkpoint above.  
**Prepared:** 2026-12-02 04:46 America/New_York (UTC-05:00).  
**Prepared by:** ChatGPT AI project assistant.  
**Owner direction:** NOUS should become a full personal assistant while remaining free-first, owner-controlled, lightweight and honest.

## 1. Objective

Create a provider-neutral, app-owned execution engine that can turn a natural-language goal into a bounded plan, request permission at the correct point, execute trusted app tools, verify outcomes, recover safely and report progress.

The model is an untrusted planner and argument proposer. It is never the authorization authority and never the source of truth for whether an external action succeeded.

## 2. Existing foundation and gaps

The current source contains:
- `AgentToolSpec`: name, description, primitive argument types, risk, availability and capability tags.
- `AgentToolRegistry`: registration, availability lookup, argument validation and dispatch.
- `GuestSessionManager`: temporary guest-session policy.
- `AgentToolResult`: status, message and output map.

The Build202 prototype makes the guest-session manager a required dependency of the registry. That is an important fail-closed improvement.

Before enabling real external tools, the registry must be hardened:
- `userApproved: Boolean` is too weak for consequential actions. A boolean is not proof that the owner approved this exact tool call and exact arguments.
- Replace it with a single-use, app-generated `ApprovalGrant` scoped to task ID, tool ID, canonical argument hash, risk, expiration and approval nonce.
- Approval must be consumed atomically immediately before dispatch. A model cannot construct or reuse it.
- Re-check owner/guest state, connection, permissions and capability status at dispatch time.
- Do not trust a tool's natural-language success message. Require structured result and independent evidence appropriate to the action.

The current registry is a foundation only; it is not yet a complete task planner, scheduler, durable executor or approval UI.

## 3. Architecture

Keep the engine in native Kotlin and reuse the app's existing coroutine stack. Do not add LangChain/LangGraph or another full agent framework merely to orchestrate a bounded mobile workflow. Borrow proven design patterns, not a heavy dependency surface.

Suggested components:

### Provider-neutral planning
- `AgentModelAdapter`: translates provider-specific tool/function-call formats into one internal plan/call representation.
- `TaskPlanner`: receives goal, constraints and capability catalog; returns a structured plan with acceptance criteria.
- `PlanValidator`: checks schema, step count, dependency graph, unknown tools, cycles, unavailable capabilities, cost policy and risk before execution.

Gemini, OpenRouter and other providers must all feed the same internal tool-call representation. Provider-specific code must not directly invoke Android or external services.

### Trusted tool layer
- `AgentToolRegistry`: immutable typed tool specifications and trusted handlers.
- `CapabilityResolver`: determines whether a tool is available, needs connection, needs permission, needs installation, is unsupported or blocked.
- `ExecutionPolicy`: evaluates owner/guest session, Free Only, cost/budget, data scope, tool risk, permissions and approvals.
- `TrustedToolDispatcher`: final app-owned authority immediately before every side effect.
- `ToolResultVerifier`: verifies the result using service response, database read-back, content URI, Android package state or another trusted signal.

### Task runtime
- `AgentTaskExecutor`: bounded provider-neutral execution loop.
- `TaskStateStore`: minimal task status/checkpoint persistence for owner tasks.
- `TaskEventStream`: progress, approval, result and error events using Kotlin Flow/StateFlow.
- `TaskRecoveryManager`: handles cancellation, retry, resume and partial completion.
- `TaskAuditRecorder`: records tool, approval, state transition and verification evidence without logging credentials or unnecessary private content.

## 4. Task state machine

```text
DRAFT
  -> PLANNING
  -> VALIDATING
  -> AWAITING_APPROVAL (only when required)
  -> READY
  -> RUNNING
  -> VERIFYING
  -> COMPLETED

RUNNING / VERIFYING may instead end as:
  PARTIALLY_COMPLETED
  FAILED
  CANCELLED
  BLOCKED
  NEEDS_USER_INPUT
```

Every transition is app-owned and recorded. A model response cannot directly set a task to COMPLETED.

## 5. Tool contracts and risk policy

A tool contract should declare:
- Stable tool ID and version.
- Typed JSON-like input schema with required/optional fields, bounds, enums and maximum string/array sizes.
- Typed output schema and verification method.
- Risk classification and required approval policy.
- Capability tags and connection requirements.
- Required Android permissions and account scopes.
- Data classes accessed (public, owner-private, sensitive).
- Timeout, retry policy, idempotency strategy and resource estimates.
- Guest-session eligibility.
- Whether the tool can be safely cancelled or resumed.

Initial risk categories:
1. Public read-only research.
2. Owner-private read (history, files, messages, contacts).
3. Local reversible write (draft, note, local file creation).
4. External write (send email/message, publish, share).
5. Destructive or security-sensitive (delete, revoke, credential/account changes).
6. Financial (purchase, subscription, payment, paid API use).

Approval rules:
- Public read-only research can run without approval when web research is enabled.
- Owner-private reads require the relevant connection/permission and may require an explicit task-scoped consent depending on the data.
- Local writes can be reversible, but still require explicit user intent and safe destination validation.
- External sends, shares, publishes, deletes, account/security changes and financial actions require owner approval for the exact action and arguments.
- Paid API use always requires explicit owner authorization and must pass the hard Free Only execution gate.
- Guest sessions may only use the explicitly allowed chat/public research paths; no trusted tools, owner data or external side effects.

## 6. Approval grant design

Do not pass a boolean such as `userApproved = true` from a model or general call site.

An app-generated approval grant should contain:
- Random, unguessable nonce.
- Task ID and step ID.
- Exact tool ID and canonical argument hash.
- Risk class and human-readable action summary.
- Created/expiry timestamps.
- One-time consumption state.
- Owner session identity/version.
- Required connection/permission scope.

At dispatch:
1. Validate current owner session and ensure not guest.
2. Recompute canonical argument hash.
3. Match task, step, tool, arguments, risk and owner session.
4. Verify the grant is unexpired and unused.
5. Atomically consume it.
6. Re-check connection and Android permission.
7. Execute with timeout/cancellation.
8. Verify outcome and record evidence.

If arguments change, the task changes, the owner locks the app, the grant expires, or approval UI is unavailable, fail closed and request a new approval.

## 7. Execution loop and resource limits

A first implementation should be deliberately bounded:
- Maximum 12 planned steps per task (configurable after measurement).
- Maximum 2 automatic retries for retryable transient failures.
- No automatic retry for sends, purchases, deletes or other non-idempotent side effects.
- Per-tool timeout based on operation type; network reads may be longer than local operations.
- Task-wide deadline and provider token/cost budget.
- Maximum tool-call output size and prompt/context size.
- Cancellation checked before planning, before every dispatch, between streamed chunks and before verification.
- Detect repeated identical tool calls and dependency cycles.
- Cache only safe idempotent public reads with explicit freshness limits.
- Never retry a paid route or switch to a paid provider without explicit authorization.

These are initial engineering limits, not a promise that every provider or tool will finish within them. Tune using real-device and provider measurements.

## 8. Idempotency, checkpoints and recovery

- Every task and step receives a stable ID.
- Side-effecting tools use an idempotency key where the target API supports it.
- Before retrying an external write, check whether the first attempt already succeeded.
- Persist only the minimum owner-task checkpoint needed for recovery.
- Do not persist guest tasks, guest chat, guest tool outputs or guest audit entries in owner history.
- On process restart, revalidate owner session, permissions, connections, grants and tool availability before resuming.
- Pending approvals never survive owner lock or process restart; require new approval.
- If a step cannot be safely retried, mark PARTIALLY_COMPLETED and explain what needs manual inspection.
- Keep recovery actions reversible where practical.

## 9. Honest verification and reporting

Tool handlers return typed outcomes such as:
- `SUCCEEDED_VERIFIED`
- `SUCCEEDED_UNVERIFIED`
- `NEEDS_APPROVAL`
- `BLOCKED`
- `FAILED_RETRYABLE`
- `FAILED_FINAL`
- `PARTIAL`
- `CANCELLED`

Verification examples:
- Email send: provider returns message/thread ID; optionally read back the sent item.
- Calendar event: API returns event ID; read it back and verify date/time/attendees.
- File write: verify file exists, expected size/hash and correct destination.
- Delete: verify target no longer exists; if uncertain, report unverified.
- Android app action: inspect PackageManager/Activity result where possible.
- Research: retain source URLs, timestamps and evidence; a model statement is not evidence.

User-facing task reports should show planned, completed, blocked and failed steps; actual provider/model used; permissions requested; any quota/cost implications; and what remains incomplete.

## 10. Prior-art lessons

Google AI Edge Gallery demonstrates useful separation of runtime executor, tool definitions, dispatcher, execution context and action channel. Its conversation-scoped SensitiveDataGuard serializes consent prompts and fails closed when an approval channel is absent. However, its default executor delegates multi-step tool loops to the underlying model runtime. NOUS should keep the separation/consent patterns but implement its own provider-neutral bounded loop.

Now in Android is a useful reference for separating app features and shared core APIs. NOUS should keep the core interfaces small and avoid creating excessive tiny modules.

## 11. Deterministic test plan

Use fake model adapters, fake clock, fake tool handlers and a fake approval UI. Do not call real external services in unit tests.

Required cases:
- One-step success and multi-step dependency order.
- Unknown tool, missing capability, missing connection and missing permission.
- Invalid, oversized, unexpected and malformed arguments.
- Owner approval required, denied, expired, replayed, wrong-task, wrong-tool and changed-argument grant.
- Guest session active, expired, revoked and started during task.
- Owner locks app while waiting for approval or while a tool is running.
- User cancellation before dispatch, during streaming and before verification.
- Transient read failure and bounded retry.
- Non-idempotent side effect must not retry blindly.
- Duplicate tool-call detection and idempotency-key reuse.
- Provider failure and provider-neutral fallback without paid-route escalation.
- Partial completion, process restart and safe resume.
- Verification succeeds, fails or is inconclusive.
- No credentials or private data appear in logs, audit records or guest stores.

## 12. Implementation order

1. Harden `AgentToolRegistry`: typed schemas, scoped one-time approval grants, execution context and mandatory guest policy.
2. Add `TaskState`, `TaskStep`, `TaskEvent` and a deterministic state machine.
3. Add provider-neutral planner interface and fake provider tests.
4. Add bounded executor with progress, cancellation, retry and recovery.
5. Add risk-aware approval UI and owner confirmation.
6. Add verification handlers and audit history.
7. Integrate only safe read-only tools first; add external write tools only after approval and recovery tests.
8. Add real Gmail/Drive/Calendar connectors only after OAuth, scope and end-to-end testing.

No new third-party runtime dependency is recommended for this phase. The current Kotlin/Compose/coroutine stack is sufficient for the first trusted execution engine.


## 13. Build203 implementation status — 2026-12-02

Implemented in NOUS 1.10.157 / Build203:
- `AgentApprovalGrantManager` with process-local, one-time grants bound to task, step, tool, canonical argument SHA-256, risk, owner session and short expiry.
- Atomic one-time grant consumption, expiry pruning, bounded pending grants and owner-session invalidation.
- `AgentToolRegistry` no longer accepts `userApproved: Boolean`; it requires guest-session policy and owner-session validation.
- `AgentTaskStateMachine` with guarded lifecycle transitions and task events.
- Deterministic tests for exact-action approval, replay, changed arguments/task, owner-session invalidation, argument canonicalization, guest restrictions and state transitions.

Still required before real external tools:
- Connect the owner-session validator to the real OwnerAccessController session identity.
- Add the owner confirmation UI and ensure only the UI confirmation path issues grants.
- Revoke all pending grants on owner lock, guest start, app stop and process restart.
- Add provider-neutral planner/executor, cancellation and per-task context.
- Add typed verification results and trusted evidence.
- Add tool-specific idempotency and recovery.
- Do not interpret Build203 as completed Gmail/Drive/Calendar actions or an operational autonomous agent.


## 2026-12-02 extension — Capability discovery and engineering subtasks

The owner requires NOUS to treat missing capabilities and coding limitations as problems to investigate and solve, rather than defaulting to a terminal refusal. See **docs/NOUS_CAPABILITY_ENGINEERING_DESIGN.md** for the full capability research, self-development, supply-chain and promotion specification.

The provider-neutral task engine should support two additional subtask types:

- **CAPABILITY_DISCOVERY:** inspect the catalog, classify the gap, research legitimate alternatives, collect evidence, evaluate cost/licensing/privacy/security/device constraints, and produce a ranked proposal.
- **CAPABILITY_DEVELOPMENT:** create an isolated engineering task/workspace, draft typed contracts and code, write tests, run bounded CI/security checks, and produce a reviewable artifact/change set.

These subtasks return a structured outcome to the parent task:
- capability found and ready;
- capability exists but needs owner connection/permission;
- proposal prepared and awaiting owner decision;
- prototype/build failed with diagnostics;
- no legitimate or feasible route found;
- blocked by policy, cost, unavailable input or resource budget.

The parent task may resume only after the capability is available and trusted policy is re-evaluated. A generated module is never trusted merely because the model created it or its own tests pass. It must pass independent security/build checks and the relevant owner-approval/promotion gate.

**No new authorization powers are granted by this extension.** The existing exact-action approval grants, owner-session validation, GuestSessionManager restrictions, Free Only enforcement and trusted dispatcher remain mandatory. Generated code cannot read production secrets, self-install, grant permissions, authorize paid usage or invoke external side effects outside the same trusted controls.


## Build221–222 implementation alignment — 2026-12-03

Build221 introduced the encrypted checkpoint schema and optional executor recorder. Source review found that the production composition root still constructed `AgentTaskExecutor` without the recorder. Build222 closes that integration gap.

Build222 adds:
- The production `NousAgentToolRuntime` constructs `AgentTaskCheckpointStore`, `AgentTaskCheckpointRecorder`, and injects the recorder into the actual executor.
- A process-scoped recovery guard prevents Activity recreation from being treated as process death. Recovery runs before the first new production task in that process.
- Recovery listing and dismissal require a live owner session and no guest session.
- A Tasks bottom-navigation destination presents only interrupted task goal, bounded safe summary, and verified-step count.
- Dismissal deletes the recovery note only. There is no resume/retry control, no automatic replay, and no restored approvals or tool payloads.

Checkpoint contents remain limited to encrypted goal/status/timestamps/progress summary/verified step IDs. The existing purpose-specific SecureKeyVault/Tink AEAD path is reused; no new crypto dependency is introduced.

Research basis:
- Android Activity lifecycle guidance distinguishes configuration-driven Activity recreation from process death and recommends persistent local storage for meaningful state: https://developer.android.com/guide/components/activities/activity-lifecycle
- Android Keystore documentation describes app-scoped key use and advises against performing cryptographic operations on the main thread: https://developer.android.com/privacy-and-security/keystore
- UC Davis provenance-based workflow recovery research uses recorded execution provenance and checkpoints to reconstruct consistent workflow state after engine failure: https://www.cs.ucdavis.edu/~ludaesch/pubs/Improving-Fault-Tolerance-through-Provenance-SSDBM-2011.pdf
- OOPSLA research on LiveDroid studies Android lifecycle volatility and state preservation across recreation: https://www.sigplan-www.sigplan.hosting.acm.org/OpenTOC/oopsla20.html

WorkManager remains a later, separate phase for deferrable persistent work. Build222 does not add a permanent foreground service, hidden background execution, or automatic task resumption.


### Build222 implementation refinement — Keystore work dispatch

Checkpoint encryption/decryption and synchronous SharedPreferences commits are dispatched to `Dispatchers.IO` in the production execution path. Coroutine-based execution alone does not guarantee that synchronous cryptographic/storage calls leave the main thread. This follows Android's guidance to keep potentially slow Keystore-backed operations away from UI work and preserves responsiveness while checkpoints are recorded.


## December 4, 2026 — Intent lock and untrusted observations

The next agent-execution increment must capture the original user request in host-owned task state before model planning. The intent record is immutable across conversation turns, retries, WorkManager wakeups and nested jobs. Model-generated plans may refine steps but cannot silently change the goal, target app, data scope or destination. A scope change requires owner clarification and a new exact-action authorization envelope.

All environmental observations are untrusted by default: accessibility text/metadata, screenshots and OCR, notifications, clipboard, web/app content, files and tool outputs. Provenance must be retained through summaries and transformations. Unknown sources remain untrusted. Sensitive password/OTP fields and credential-bearing accessibility events must not be logged or sent to cloud models.

When UI automation is added, screenshot capture must be immutable and bound to a hash plus window/package identity; stale observations invalidate pending actions. Use typed Android APIs and narrow host operations. Arbitrary adb shell, Runtime.exec, ProcessBuilder and general command execution must not become model-facing production tools. See the December 4 research report and Build229 design branch for the detailed requirements and tests.



## December 6, 2026 — current execution safety state and verified-step checkpoint review

The production runtime remains bounded and foreground-only. It validates untrusted planner output against app-owned tool definitions, binds the original user intent to the task and owner session, requires exact-action owner approval for consequential actions, consumes process-local single-use grants, verifies results independently, propagates cancellation and records provenance for external observations.

The current production action surface is deliberately narrow: read-only tools plus one app-authored local write for encrypted private-note creation. Pending approvals are process-local and are cancelled on owner logout or guest activation. Checkpoints are encrypted metadata only; they do not contain grants, credentials, session IDs, tool arguments or outputs. Process recovery is review-only; no tool or model is automatically resumed. WorkManager is a bounded inbox wake-up, not an execution service.

### Newly identified progress-recording gap

The executor records checkpoints on state transitions. After a step is independently verified, it currently appends the step to its in-memory result list but does not explicitly record the updated verified-step IDs before moving on to the next step. If the process stops while a later step is running, the encrypted recovery record can omit a step that already completed. Recovery will not auto-replay it, but the owner may see incomplete progress.

PR #53 adds a test-first regression: the second tool handler checks that the first verified step is already present in the encrypted checkpoint. The test is on branch security/agent-verified-step-progress-checkpoint, stacked on PR #46. Test-only push run #1821 failed as expected (604 Full tests, one failure at the new regression). The implementation now records verified step IDs immediately after each independently verified step and before the next step dispatch. Final-head push run #1828 and PR run #1829 both passed. The verified-step checkpoint regression is validated on the exact final head.

Intended correction: record the current status and distinct verified step IDs immediately after each successful independent verification and before dispatching the next step. If checkpoint persistence fails after a side effect, stop and report partial progress. Continue to persist metadata only; never persist tool arguments, outputs, approval grants, tokens or owner-session IDs.

Before adding external writes or autonomous retries, implement durable execution intent/idempotency and explicit owner review for uncertain side-effect outcomes. An interrupted external action must never be automatically replayed. See docs/NOUS_AGENT_PROGRESS_CHECKPOINT_REVIEW_2026-12-06.md.



## Build321 — actual Android process-death recovery test

Build321 adds an emulator-backed test that force-stops the real application package after the consequential handler returns but before independent verification. The debug-only probe service runs in a separate app process, uses the real SecureKeyVault/Tink Android-Keystore AEAD and DataStore serializer, and stores a per-test journal file plus a durable side-effect counter. The instrumentation runner waits for binder death, rebinds to a fresh service process, reopens the same encrypted journal and attempts the same task/step. Expected outcome: dispatch is rejected before handler entry, the original DISPATCH_STARTED record remains in the owner-review projection, and the side-effect counter remains one. The test service and signature permission are debug-only and absent from release APKs. Emulator CI is separate from regular Full/Lite unit tests and physical-device acceptance.


## Build321 process-death harness correction

The first instrumentation approach was discarded because Android instrumentation runs in the target app process; force-stopping the package can terminate the test runner. The final Build321 design uses a host-controlled emulator shell harness. A debug-only service runs in a separate `:agent_crash_probe` process and is protected by Android's system `android.permission.DUMP`. The GitHub Actions host starts the service with adb shell, reads metadata-only result files through `run-as`, force-stops the app package externally, verifies process exit, starts a fresh service process and checks the replay result. The probe uses the production DataStore serializer and SecureKeyVault/Tink Android-Keystore AEAD. It persists DISPATCH_STARTED before invoking the fake handler; after restart the same task/step is rejected, the owner-review item remains and the durable side-effect counter remains one. No AndroidX instrumentation dependencies or test APK are required.

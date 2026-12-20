# NOUS Trusted Agent Execution Engine — Design Specification

**Status:** Design baseline; staged implementation is progressing through Build222 runtime wiring and recovery review UI.  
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


## Build305 — action idempotency contract foundation (December 6, 2026)

Draft PR #54: https://github.com/rjmjr69/Nous/pull/54  
Branch: security/build305-agent-action-idempotency-contract  
Base: combined Build304 PR #52 head 6f99fbe6f4f51a60aec7228a58025d062ca3a9a0  
Current head at initial implementation: 47d5b53a9f0d1ea1d45fa29db775c2506335cbc4

The first roadmap slice defines a metadata-only idempotency record with a canonical host-generated UUID and a SHA-256 fingerprint bound to both the validated argument digest and the complete app-owned authorization-envelope digest. It adds explicit PREPARED, DISPATCH_STARTED, CONFIRMED_SUCCEEDED, CONFIRMED_NOT_APPLIED and OUTCOME_UNKNOWN states; duplicate dispatch is blocked, confirmed success is never replayed, uncertain outcomes require owner review, and key reuse with a different fingerprint is rejected. The journal interface requires durable atomic compare-and-set semantics.

**Scope limitation:** this is a domain contract and policy only. It is not wired into AgentToolRegistry dispatch and has no production journal implementation. It does not yet provide crash-safe at-most-once execution. No automatic retry, resume, or new external-write capability is enabled. Recovery remains owner-review-only.

**Persistence research:** Android documents ACID guarantees and serialized atomic read-modify-write operations for DataStore, while SharedPreferences lacks transactional semantics and has durability caveats. The next slice must select encrypted transactional persistence (Room vs DataStore based on measured data shape), implement reserve/transition/find atomically, and add process-death and concurrent-reservation tests before registry integration. A client-supplied HTTP Idempotency-Key is useful only when the receiving API explicitly supports it; it cannot independently guarantee server-side deduplication.

**Exact-head CI:** PR #54 has been opened as draft. Its exact-head Full/Lite workflow has not yet been observed; do not claim validation until the workflow result is checked. Build304 PR #52 passed exact-head push #1861 and PR #1862. PR #50 latest head passed PR #1874.

Research: [Android DataStore API](https://developer.android.com/reference/androidx/datastore/core/DataStore), [Android SharedPreferences API](https://developer.android.com/reference/android/content/SharedPreferences), [IETF Idempotency-Key Internet-Draft -09](https://datatracker.ietf.org/doc/html/draft-ietf-httpapi-idempotency-key-header-09).


## Build305 persistence milestone — encrypted transactional journal

The idempotency journal now has a production storage adapter in the Build305 draft branch. It uses Jetpack DataStore 1.3.0 for serialized atomic updateData operations and the existing NOUS SecureKeyVault for purpose-scoped Android-Keystore-backed authenticated encryption. The journal is stored under noBackupFilesDir and caps the record set at 128. PREPARED and terminal records have bounded retention; DISPATCH_STARTED and OUTCOME_UNKNOWN are not silently pruned. It persists only UUIDs, digests, task/step/tool identifiers, states and timestamps.

The adapter implements durable reserve, compare-and-set state transition and lookup. Tests cover concurrent reservations, reopening after DISPATCH_STARTED, terminal-state immutability and serializer metadata-only behavior. Exact-head CI is pending on Build305 push run #1904.

**Still not enabled:** AgentToolRegistry dispatch is not yet connected to the journal. The next change must durably transition PREPARED → DISPATCH_STARTED before invoking a side-effecting handler and treat cancellation/process death after that point as OUTCOME_UNKNOWN unless authoritative evidence resolves it. No automatic retry, auto-resume or external-write expansion is allowed until this integration and crash-point tests pass.

Research: [DataStore 1.3.0 release notes](https://developer.android.com/jetpack/androidx/releases/datastore), [DataStore atomic updateData API](https://developer.android.com/reference/androidx/datastore/core/DataStore), [SecureKeyVault implementation](../AetherAI/app/src/main/java/com/aetherai/app/SecureKeyVault.kt).


## Build305 — retry identity and latest-attempt lookup

The journal API now supports lookup of the latest record for a task/step, allowing the future dispatcher to find the existing attempt instead of silently generating a fresh key after restart. Policy distinguishes a confirmed-not-applied attempt from a successful, in-flight or unknown attempt: a new key is eligible only after confirmed non-application; confirmed success remains non-dispatchable; in-flight/unknown states remain blocked or owner-review-only; a changed request fingerprint is rejected. This prevents a new key from bypassing an existing unresolved record.

Exact-head push CI #1915 and PR CI #1916 are in progress. The journal remains not yet wired to AgentToolRegistry; no at-most-once side-effect guarantee is claimed until the dispatch boundary is integrated and crash-tested.


Build305 current regression coverage: 10 policy tests and 7 encrypted journal/storage tests. Latest code-bearing commit 75dbc50e816c630655f3c8554a3d51fb4ff49907 is validating in push #1915 and PR #1916; later branch commits are documentation-only.


## Build305 CI correction — invalid transition contract

Initial exact-head push run #1915 completed 624 tests with one failure. The failing case was a disallowed terminal-state transition: the journal implementation threw IllegalArgumentException even though the Boolean journal contract and test require a non-mutating false result. Corrected in commit 4e502a1170a826da3f848ea535a0f57cc285bab3; invalid transitions now return false without touching persisted state. Fresh exact-head push #1921 and PR #1922 are in progress. The previous PR run #1916 was cancelled and is not counted as a pass.


PR CI status correction: push run #1921 is the active exact-head validation. PR run #1922 was cancelled after subsequent branch updates; it is not a pass. The earlier PR run #1916 was also cancelled. No PR CI success is claimed yet.


## Build305 persistence implementation — current state (December 7, 2026)

The initial design note below predates the persistence implementation. Build305 now includes an encrypted Jetpack DataStore 1.3.0 journal using NOUS SecureKeyVault purpose-scoped AEAD. It implements durable atomic reservation, compare-and-set transitions, lookup by key and latest task/step attempt, bounded retention and fail-closed handling. Ten policy tests and seven journal/storage tests cover the contract.

The journal remains **not wired into AgentToolRegistry dispatch**. It therefore does not yet guarantee at-most-once side effects. The next implementation must persist DISPATCH_STARTED before any consequential handler runs, recheck owner/guest session and fresh exact-action approval, and classify uncertain interruption as OUTCOME_UNKNOWN. No automatic retry, auto-resume or new external-write capability is enabled.

AndroidX DataStore 1.3.0 is stable. Android recommends the new DataStore.Builder API over DataStoreFactory, with an application-scoped CoroutineContext containing a Job. The current implementation still uses DataStoreFactory; migrating to Builder is a follow-up modernization item, not a blocker to the existing passing test evidence. Sources: https://developer.android.com/jetpack/androidx/releases/datastore and https://developer.android.com/reference/androidx/datastore/core/DataStore.Builder


## Build319 — owner acknowledgement for external and derived provenance

Build319 ports the validated Build315 acknowledgement policy onto the cumulative Build318 clean-mainline candidate. Provenance counts are metadata-only. External content, connected-service data, tool output, model-generated content, unknown origin and personal/sensitive sources require an explicit owner acknowledgement. The Compose checkbox is keyed to the immutable authorization-envelope digest and resets when the action changes. The boolean is forwarded through the UI/runtime, but the controller independently rechecks it immediately before issuing the existing single-use grant. UNKNOWN origin, UNKNOWN sensitivity and SECRET sensitivity remain blocked regardless of acknowledgement. USER_DIRECT + PUBLIC remains frictionless. Acknowledgement is not a prompt-injection detector or a substitute for deterministic authorization.

Research: OWASP LLM01:2026 identifies retrieved content, tool output, memory, intermediate summaries and multimodal input as indirect prompt-injection surfaces. The recommended architecture keeps credentials and state-changing authority in application code, validates arguments and caller permissions at the tool boundary, and requires action-specific approval for consequential calls. https://genai.owasp.org/llm2026/llm012026-prompt-injection/ ; https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html

Build319 predecessor source passed exact-head PR CI #2068 on PR #65; cumulative Build318 base passed exact-head PR CI #2116 on PR #69. Build319 requires its own exact-head Full/Lite, Lint and APK validation. Physical-device acceptance remains outstanding.


Build319 also brings forward the validated Build309 provenance-integrity correction. `AgentProvenanceLedger` preserves all distinct origin/sensitivity descriptors for a shared value hash, and `AgentActionAuthorizationEnvelopeFactory` includes every descriptor in deterministic canonical hashing. `AgentTaskExecutor` records both original source descriptors and host-generated observation references across all origin classes. `AgentObservationLedger` maps connected-service/tool/model sources distinctly, inherits the most restrictive parent sensitivity/visibility for model summaries, and resolves bounded parent-first lineage. A maximum of 128 value hashes and 256 descriptors is enforced per task; descriptor overflow is now latched UNKNOWN until explicit task cleanup so later observations cannot repopulate an incomplete trust history. Regression tests cover identical public/secret values, end-to-end tool handoff, overflow persistence, restrictive summary inheritance and missing lineage.


Build319 closes the runtime wiring gap for summary lineage: the executor records the original user request as a metadata-only USER_REQUEST observation, then binds each MODEL_GENERATED output to the task's prior observation IDs. The summary inherits the most restrictive sensitivity/visibility and trust; missing or more than 32 parents fails closed to UNKNOWN. Regression coverage verifies a summary derived after a SECRET source remains SECRET and cannot be approved even when the owner acknowledges provenance. The task-scoped observation ledger is cleared in the executor's finally block.


Build319 also carries the Build310 crash-boundary regression suite: cancellation during consequential handler execution, cancellation during independent verification, and DataStore/registry recreation after handler return but before verification. These must leave unresolved outcomes and reject replay. Provenance overflow is latched for either bound (>128 value hashes or >256 descriptors); observation-lineage overflow is latched after 256 observations. Both latches clear only at explicit task cleanup, and later records cannot repopulate a partial trust history. Tests cover the 129th value hash, 257th observation and subsequent writes after overflow.


Build319 review-summary correction: the owner-facing `personalOrSensitiveCount` includes PERSONAL, SENSITIVE and SECRET provenance. SECRET remains an absolute approval block; this correction makes the summary count accurate rather than weakening the policy.


## December 11 mainline status

Build318 is now merged to main through PR #69. The encrypted DataStore action journal is wired into AgentToolRegistry; consequential dispatch persists DISPATCH_STARTED before handler entry, rechecks owner/guest/permissions, blocks unresolved replay and records CONFIRMED_SUCCEEDED only after independent verification. The owner Tasks view exposes a metadata-only review queue for DISPATCH_STARTED/OUTCOME_UNKNOWN. Build319 adds immutable-envelope-bound provenance acknowledgement; UNKNOWN origin/sensitivity and SECRET remain blocked. Build321 process-death proof remains separate and pending; do not claim crash-proof behavior until host force-stop/new-PID/no-replay test passes.


## December 11, 2026 — merged implementation status

Build318 is in main: the encrypted DataStore action journal is wired into AgentToolRegistry. Consequential dispatch persists DISPATCH_STARTED before handler entry, rechecks owner/guest/permission state, blocks unresolved replay and records CONFIRMED_SUCCEEDED only after independent verification. The owner Tasks view exposes a metadata-only review queue for DISPATCH_STARTED/OUTCOME_UNKNOWN. Build319 adds immutable authorization-envelope-bound provenance acknowledgement; UNKNOWN origin/sensitivity and SECRET remain hard blocks. Build321 process-death proof remains pending; do not claim crash-proof behavior until the host force-stop/new-PID/no-replay test passes.


## 2026-12-20 framework research addendum — Jarvis remains authoritative

Do not interpret the original “native Kotlin engine” design as a ban on evaluating established frameworks. Owner direction is to research, test and learn before recreating existing capabilities. Google ADK Kotlin 2.2.0 is the leading Android-native workflow-engine candidate, but remains unselected pending an isolated spike.

If adopted, ADK is only an execution substrate behind a replaceable adapter. NOUS remains the authority for owner session, Free Only, model/provider routing, capability resolution, tool allowlists, task IDs, scoped one-time approvals, permissions, idempotency, verification, audit and recovery. ADK workflow state is not the source of truth for side effects or approval grants. Its Room-backed session store must not hold private data unless at-rest encryption and key management are independently established. Do not expose its arbitrary file/command EnvironmentToolset to Jarvis by default.

MCP is the tool/context protocol; A2A is the remote-agent delegation protocol; AppAuth/Custom Tabs + PKCE is the native OAuth/OIDC identity path. The existing engine remains until the ADK spike proves lower maintenance or better capability without violating Free Only, security, Full/Lite size, performance or recovery requirements.

See [Jarvis runtime framework research (2026-12-20)](RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md) for detailed comparison and acceptance tests.



## 2026-12-20 research update — frameworks, existing auth and free-first safeguards

The full comparison and source audit are in docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md. The leading Android-native framework candidates are Google ADK Kotlin 2.2.0 (PR #247) and JetBrains Koog 1.4.0 (PR #248); Kiora is an architecture reference only because it has no stable release; LangGraph4j is JVM-only; Spring AI Agent is experimental/server-centric. No production framework is selected. Compare both spikes against the current NOUS runtime and choose only if they deliver a measurable net benefit.

Source audit confirms NOUS already has SecureKeyVault (Tink AES-256-GCM / Android Keystore), encrypted LinkedProviderAccount storage, ProviderAccountLinker PKCE, AgentJobStore, AgentTaskCheckpointStore and MCP Kotlin client 0.16.0. Do not add a second credential vault or task-recovery authority. PR #246's session registry remains provisional until reconciled with these existing stores.

OpenRouter identity/security findings are tracked in issue #249: preserve the returned user_id as a privacy-preserving account identity hash; correct the misleading Google badge; use exact constant-time OAuth-state comparison; verify the custom callback scheme; preserve existing Free Only/BYOK/zero-price safeguards; confirm free-router alias quota accounting. AppAuth is for standard OIDC providers, not a blind replacement for OpenRouter's provider-specific PKCE key-minting flow.

NOUS remains Jarvis and Free Only remains mandatory. A framework is only a replaceable workflow engine; NOUS retains owner authority, provider routing, Android permissions, allowlisted tools, task-scoped approvals, encrypted persistence, verification and no-replay recovery. No paid model fallback or automatic credit purchase.

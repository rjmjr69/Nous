## Current implementation status — December 4, 2026

Build206's deterministic capability gap analyzer has been integrated with the actual app-owned AgentToolRegistry on the dedicated `feature/build206-capability-manager` branch and is CI-verified (run #643). The later Build229 branch carried the analyzer source but did not carry the registry catalog integration. Build234 explicitly brings forward the integrated Build206 patcher and its catalog integration tests into the Build229 trusted-intent source chain.

Build234 adds an owner-only, read-only Capability Explorer inside the existing Explore tab. It reports registered capabilities, state, risk, cost and prerequisites. The research shortcut creates a chat draft only; it cannot install, activate, grant permissions, authorize paid use or execute tools. See `docs/NOUS_BUILD234_CAPABILITY_EXPLORER_DESIGN.md`.

CI run #670 / ID 47272576757 is in progress. Do not claim the integrated Build234 source or APK is verified until all CI gates pass. Add-on Studio proposal admission, isolated testing and host-controlled install remain future work.

---



## Build207 implementation record — 2026-12-02

Build207 begins the Research & Engineering Workspace with persistent owner-local projects, bounded research tasks, source-evidence metadata, explicit review states and a prompt handoff into Chat. It reuses the app's existing SharedPreferences/JSON persistence convention and existing encrypted System Backup preference allowlist rather than adding a database/runtime dependency. The new preference file is included in the encrypted backup export and the established assistant-data restore path.

The existing LocalCodeSandbox was inspected and is limited to math expressions, JSON formatting, hashes/encoding and basic statistics. It is not an arbitrary code runner. The existing task executor and typed tool registry remain distinct app-owned foundations. Build207 does not claim autonomous web retrieval, independent source verification, general-purpose code execution, package installation or module activation. Those remain gated by the research connector and isolated engineering/supply-chain work in subsequent milestones.


## Google Workspace capability discovery — 2026-12-02

The current app has no Gmail/Drive API adapter. The generic HTTPS connector, encrypted token store and approval-gated POST path are reusable infrastructure, not a complete Google integration. The recommended native Android approach is Google's AuthorizationClient with incremental, user-action-triggered scopes. Start with Gmail read-only and Drive `drive.file`; treat Gmail send and broader Drive access as separate scope/verification milestones. See [Google Workspace Integration Research](NOUS_GOOGLE_INTEGRATION_RESEARCH.md).


## Build207 verification status — 2026-12-02

The Research Workspace foundation is CI-verified on Build207 run #425 (41 suites / 172 tests, no failures/errors/skips). The APK is available as a debug artifact; owner phone acceptance remains pending. The next research-engineering increment should integrate source discovery and document extraction while recording provenance, retrieval time and verification state.


## Build208 — Research Source Intelligence

Build208 adds an owner-triggered source preview to saved Research evidence. It reuses existing WebSearchHelper HTML-to-readable-text extraction and existing OkHttp/coroutines dependencies. A capture records requested URL, final redirected URL, retrieval timestamp, bounded excerpt, excerpt SHA-256 and retrieval state. The user must initiate each fetch; there is no polling/background worker. Redirects are manually followed at most four hops and every hop is revalidated against local/private destinations. Response size is capped at 1 MiB. Retrieval does not set owner review status and does not prove factual accuracy. Build207 schema-v1 records remain readable with NOT_FETCHED defaults.

The next capability-engineering layers remain: compare source versions/conflicts, parse owner-selected documents with DocumentExtractor, create evidence-backed engineering proposals, then implement through isolated CI and owner approval. Arbitrary generated code must not be run in the production app or promoted without dependency, license, secret, static-analysis and test gates.

## Dots benchmark

OpenAI's December 2 Dots announcement is a useful benchmark for durable delegated work, proactive monitoring, visible task status, connected apps and subagent delegation. NOUS should implement the durable job state, activity timeline and app-owned approval ledger first, retaining free-first/local-first execution and owner-configured monitors. Do not rely on paid Dots access, a permanent cloud computer or unapproved always-on access.


## Existing persistent-work foundation audit — 2026-12-02

Before adding Dots-like background features, Build207 source was audited for existing scheduling and execution infrastructure:

- `androidx.work:work-runtime-ktx:2.12.0` is already included. Do not add another scheduler dependency.
- `NousHeartbeatWorker` already uses WorkManager periodic and one-time work. Scheduled heartbeat is opt-in and defaults off; the interval is clamped to 15–720 minutes. It reads enabled schedule rules and recent notification context, then queues draft actions for owner review. It does **not** autonomously invoke the model or run the AgentTaskExecutor.
- `NousTriggerEngine` persists trigger rules and pending actions as bounded SharedPreferences/JSON. Pending actions are capped at 25 and primarily represent notification replies/connector drafts, not general agent jobs with durable step progress.
- `AgentTaskStateMachine` keeps status/events in memory. `AgentTaskExecutor` validates plans, uses trusted tool registry dispatch, requires app-owned approval for consequential steps and independently verifies results; it has a 5-minute task budget and 30-second per-step default.
- `AgentApprovalGrantManager` grants are process-local, single-use and expire within 2 minutes. They must never be serialized to resume a task. A resumed consequential step must be revalidated and obtain a fresh owner confirmation.
- The app does not currently include Room; avoid adding it until measured transactional/concurrent data requirements justify the dependency. WorkManager itself persists scheduled work in its internal SQLite database.

### Build209 proposal — Persistent Agent Job Center

1. Add a bounded `AgentJobStore` for job metadata, current state, current step, attempt count, timestamps, idempotency key and compact event history. Keep secrets, approval grants and raw private payloads out of the store.
2. Use WorkManager unique one-time work per job. Execute bounded steps and checkpoint after each verified step rather than trying to run an entire long task inside one worker. WorkManager's worker execution limit is finite; it must not be treated as an unlimited cloud computer.
3. On process restart, reload the job, revalidate the plan against the current capability registry and current owner session, and request fresh approval for consequential steps. Never replay a non-idempotent write without a verified idempotency/reconciliation check.
4. Add an Activity Center showing queued/running/paused/blocked/awaiting approval/completed/failed/partial/cancelled, last event, next step, verification and owner decisions. Provide pause/cancel/resume controls.
5. Reuse the existing opt-in heartbeat only for user-configured checks and approval drafts. Keep it disabled by default; do not silently turn on monitoring or send messages.
6. Use WorkManager constraints for network/battery/charging where appropriate, unique work to prevent duplicate scheduling and bounded exponential backoff for transient failures.

Official Android guidance: [persistent background work](https://developer.android.com/develop/background-work/background-tasks/persistent), [defining work and backoff](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work), and [managing unique work](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/manage-work).


## Build208 verification — 2026-12-02

Build208 / NOUS 1.10.162 is CI-verified on run #426: 42 suites / 175 tests, no failures/errors/skips. APK 45,963,338 bytes; SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. The APK v2 certificate matches Build205–207. Device acceptance remains pending. Research retrieval is owner-triggered and bounded; it does not mark evidence reviewed or verified.

Next: Build209 persistent job state/activity center, reusing WorkManager and the opt-in heartbeat. See `NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md`.

# NOUS Build224 — Durable Agent Job Foundation

**Target:** NOUS 1.10.178 / versionCode 224  
**Branch:** `feature/build224-durable-agent-jobs`  
**Base:** Build223 verified head `b1618fd375d8eb8cff8b4805959ac00f2bab827a`

## Why this is next

Build223 makes existing task checkpoints visible. It does not yet provide a durable job queue, scheduler, event history, or a safe way to continue work after leaving the screen. The roadmap already identifies the next layer: persistent jobs coordinated through the WorkManager dependency already present in the app (`androidx.work:work-runtime-ktx:2.12.0`).

This is a distinct feature from Build223, not another round of checkpoint hardening.

## Research basis and engineering conclusions

### Distributed workflow recovery — UC Berkeley / USENIX OSDI 2023

Zhuang et al., *ExoFlow: A Universal Workflow System for Exactly-Once DAGs*, OSDI 2023, separates execution from recovery. Its central lesson is that durable orchestration must reason about task semantics, deterministic work, external side effects, and checkpoint frontiers. Exactly-once outcomes cannot be asserted merely because a queue de-duplicates dispatch: externally visible effects must be idempotent or transactionally/compensatingly managed.

NOUS consequence: WorkManager is the scheduler, not the source of truth for task state. The encrypted NOUS job store is authoritative. A retry must be classified by operation semantics; arbitrary model-generated tool calls must never be replayed after a process death.

Paper: https://www.usenix.org/system/files/osdi23-zhuang.pdf

### NIST AI RMF — Generative AI Profile (NIST AI 600-1, 2024)

NIST's profile treats governance, measurement, monitoring, transparency and human oversight as lifecycle concerns rather than a one-time consent prompt.

NOUS consequence: each job needs a visible state and audit trail, a clear owner decision boundary, and a verifiable outcome. Approval is not a durable job property; it is a fresh, narrowly scoped runtime authorization.

Publication: https://doi.org/10.6028/NIST.AI.600-1

### NIST manufacturing cybersecurity and human-in-the-loop research

NIST SP 1800-10 (manufacturing ICS security) emphasizes risk assessment, application allowlisting, integrity checks, change control, authentication and authorization. NIST's human-in-the-loop digital-twin architecture for smart manufacturing describes collaboration between people, software and cyber-physical systems rather than unbounded autonomous action.

NOUS consequence: capabilities should be explicitly allowlisted; authorization and verification must be separate; consequential actions require the owner to see the exact target and effect. This is especially important if NOUS later integrates with home automation, vehicle tools, business systems or industrial systems. NOUS is not to directly control safety-critical machinery under this milestone.

Sources:
- https://doi.org/10.6028/NIST.SP.1800-10
- https://www.nist.gov/publications/conceptual-architecture-digital-twins-human-loop-based-smart-manufacturing

### Android WorkManager platform constraints

Android documents WorkManager as the recommended mechanism for deferrable/persistent work across app restarts and device reboots. It supports unique work, constraints and exponential backoff. Worker execution is bounded (the API reference documents a ten-minute execution limit); it is not an unlimited cloud computer.

NOUS consequence: use unique one-time work per job, bounded execution slices, explicit constraints and bounded retries. Do not run an entire multi-hour agent task inside one Worker. Do not add another scheduler dependency.

Sources:
- https://developer.android.com/develop/background-work/background-tasks/persistent
- https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/manage-work
- https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work
- https://developer.android.com/reference/androidx/work/WorkManager

### Manufacturing digital thread and provenance

NIST's work on manufacturing information integration shows the value and difficulty of tracing as-designed, as-planned, as-executed and as-inspected data across lifecycle stages. NIST's smart-manufacturing standards work emphasizes interoperability and traceable information exchange.

NOUS consequence: job history should distinguish a proposed plan, authorized execution, actual observed result, and independently verified outcome. The record must preserve provenance without storing raw secrets or unrestricted tool outputs.

Sources:
- https://doi.org/10.1080/00207543.2021.1920057
- https://doi.org/10.6028/NIST.IR.8107
- https://doi.org/10.6028/NIST.AMS.200-2

## Build224 scope

1. Add an encrypted, bounded `AgentJobStore` for job metadata and compact event history.
2. Add an app-owned job lifecycle with explicit queued, scheduled, paused, waiting-for-owner, running, needs-review, completed, partial, failed and cancelled states.
3. Add unique WorkManager scheduling primitives using the existing dependency. Duplicate enqueue requests for the same job must not create duplicate active work.
4. Add a bounded worker contract. A worker may only perform a permitted, revalidated, idempotent slice; if owner authorization is not live, it must transition to a waiting/review state and stop.
5. Keep the store free of API keys, OAuth tokens, owner-session IDs, approval grants, raw tool arguments and raw tool outputs.
6. On process restart, do not restore approvals or blindly replay running work. Mark it for owner review; re-plan from the saved goal and revalidate against the current capability registry.
7. Add deterministic unit tests for transition validity, deduplication, expiry, bounded history, encryption boundary, owner-session absence, retry policy and cancellation.
8. Reuse the existing WorkManager and Tink dependencies. No new paid service or runtime dependency.

## Explicit non-goals for Build224

- No autonomous consequential external writes.
- No persisted approvals, owner-session tokens or credential material.
- No blind exactly-once guarantee for arbitrary tools.
- No background polling when the owner has not opted in.
- No hidden notification, screen or microphone monitoring.
- No cloud scheduler, server subscription or paid API.
- No auto-resume after a process death.
- No claim of physical-device acceptance from CI.

## Acceptance criteria

- Store is encrypted at rest with a purpose-separated AEAD context and bounded record/event counts.
- WorkManager work uses a stable unique name per job and a safe duplicate policy.
- Every worker boundary rechecks current owner/guest state and current tool availability.
- A missing/expired owner session causes a safe stop, not an implicit privilege escalation.
- Only app-owned idempotent read-only operations may be eligible for background slices initially.
- Any external write requires a fresh exact-action owner confirmation in the foreground.
- CI runs source validators, patch idempotency, Kotlin compilation, unit tests, CodeQL and advisory Android Lint.
- Phone acceptance is a separate gate.

## Parallel branches retained

Build224 does not replace or merge the existing capability-manager, research-workspace/source-intelligence, OpenRouter protocol/tool-loop, backup/restore, or quality-engineering branches. Those remain separate tracks and should be audited for independent progress and merge readiness.

### Manufacturing industry white paper — Critical Manufacturing (2025)

The vendor white paper *Welcome to the Thinking Factory: How AI is Giving MES a Brain* is useful as an industry-practice perspective, but it is not independent academic evidence. It argues that agent workflows need a shared semantic data model and structured operational context; it also identifies policy enforcement, human-in-the-loop review and decision trails as core safety mechanisms. Its discussion of the gap between a model suggesting an action and an operational system safely executing it reinforces NOUS's separation between model proposals, app-owned validation, owner authorization and verified outcomes.

NOUS consequence: the durable job record should preserve the progression from goal to planned action, owner decision, execution and verified outcome without treating model-generated reasoning as an authoritative audit record. We should keep factual source references and app-generated execution events separate from any model explanation.

Source: Critical Manufacturing, *Welcome to the Thinking Factory: How AI is Giving MES a Brain* (2025), especially pp. 7, 10–12 and 17: https://www.criticalmanufacturing.com/wp-content/uploads/2025/07/Welcome-to-The-Thinking-Factory.pdf

This is vendor-authored material and is used as an implementation perspective, not as a substitute for NIST guidance or peer-reviewed systems research.

## Cross-module source audit: additional parallel work

A source-level audit of the Build223 extracted Kotlin project found two important integration gaps:

1. `CapabilityGapAnalyzer` and its capability descriptor/proposal models currently exist as a standalone capability layer. A repository-wide reference search found no production call site invoking the analyzer. The next capability-manager branch should wire the resolver into task intake so NOUS can distinguish ready local/free options, connection/permission needs, paid routes requiring explicit authorization, and genuinely missing capabilities before planning.
2. `ResearchWorkspaceStore` currently persists its JSON snapshot directly to SharedPreferences. That snapshot includes project/task/evidence notes and bounded source excerpts. It is separate from the encrypted task checkpoint store. A dedicated research-workspace security branch should evaluate purpose-separated AEAD encryption and a recoverable one-time migration from the existing plaintext preference key. Do not overwrite or delete the old value until encrypted write/read-back verification succeeds.

These are separate tracks and must not delay Build224. Suggested sequence after Build224 passes CI:
- Build225: surface durable jobs in the Tasks center and connect foreground owner continuation.
- Parallel capability track: wire `CapabilityGapAnalyzer` into task intake and route selection, retaining free-only/owner-approval constraints.
- Parallel research track: encrypt research workspace data with safe migration and tests.

### CIDR 2026 / MIT — workflow correctness beyond durability

Stonebraker, Zhou, Kraft and Li, *Consistency and Correctness in Data-Oriented Workflow Systems* (CIDR '26), distinguishes durable progress from correct recovery. Its analysis notes that a timeout against an external service can leave the caller uncertain whether an operation happened; safe resubmission then depends on the service's idempotency support or a reliable query/reconciliation path. Irreversible steps require special placement and human intervention may be the only safe resolution. It also argues that user-intervention stalls should be separated from transactional workflow segments.

NOUS consequence: WorkManager's durable scheduling must not be described as exactly-once tool execution. The Build224 worker is intentionally a wake-up/review mechanism, not an executor. Until NOUS has per-tool idempotency contracts and a trustworthy reconciliation API, restart behavior remains review-only. Foreground owner approvals are separate workflow boundaries; no approval is held across a wait or restart.

Source: https://www.vldb.org/cidrdb/2026/consistency-and-correctness-in-data-oriented-workflow-systems.html (CIDR '26 proceedings; PDF: https://www.vldb.org/cidrdb/papers/2026/p9-stonebraker.pdf)


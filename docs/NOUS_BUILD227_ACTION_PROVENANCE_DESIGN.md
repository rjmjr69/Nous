# Build227 — Action Provenance and Authorization Envelope

**Target:** NOUS 1.10.181 / versionCode 227  
**Baseline:** verified Build225, NOUS 1.10.179 / versionCode 225  
**Branch:** feature/build227-action-provenance-envelope  
**Status:** Implemented and CI-verified in GitHub Actions run #613; 31 targeted local regression tests pass; physical-device acceptance pending.

## Problem

A model can be instructed to read one source and then send its contents to another app or service. The Android sandbox protects app-private storage, but it does not prevent an agent that legitimately reads data in one app and then uses the user's UI or integration authority to disclose it elsewhere. Approval that binds only to tool name and arguments is also incomplete if task intent, destination, data provenance or cost can change independently.

## Implemented in Build227

### 1. Host-generated envelope

AgentActionAuthorizationEnvelopeFactory creates a deterministic, typed envelope containing:
- Task and step identifiers.
- SHA-256 of the original task intent.
- Tool name and risk class.
- Canonical argument hash.
- Exact target and destination.
- Sorted, deduplicated data provenance records and provenance hash.
- Estimated cost and explicit paid-use authorization state.
- A short envelope lifetime; the approval grant itself remains separately short-lived.

The envelope constructor is internal to the app module. Models do not provide or edit envelopes.

### 2. Data provenance model

AgentDataOrigin distinguishes direct user input, app-private data, connected services, external content, tool output, model-generated values and unknown values. AgentDataSensitivity distinguishes public, personal, sensitive, secret and unknown.

AgentProvenanceLedger is in-memory and task-scoped:
- Host tool handlers attach provenance descriptors to output fields.
- AgentTaskExecutor records those descriptors only after the result verifier succeeds.
- The ledger matches exact primitive values by SHA-256 when later tool arguments reuse them.
- Unmatched values are labeled UNKNOWN rather than silently trusted.
- Provenance is cleared in a finally block at task completion, failure, cancellation or block.

The current runtime tags web-search and source-preview outputs as public external content.

### 3. Exact-action approval binding

AgentApprovalRequest now carries the envelope hash, intent hash, target, destination, provenance records and estimated cost. The grant manager validates the envelope and uses sameAction to compare the full action binding while ignoring only the regenerated envelope timestamps. The grant remains bound to:
- Owner session.
- Task and step.
- Tool and exact arguments.
- Intent, target and destination.
- Provenance and estimated cost.

The grant is short-lived and single-use. A changed recipient, target, argument, intent or provenance produces a different envelope hash and cannot reuse the previous grant.

### 4. Host policy

AgentActionAuthorizationPolicy denies execution without an active owner session, during a guest session, after envelope expiry, or when a financial action lacks explicit paid-use authorization. External writes, destructive actions and financial actions require owner approval. Sensitive, secret or unknown provenance sent to an external destination is also approval-gated.

Consequential AgentToolSpec declarations must identify the target argument. External writes and financial actions must also declare the destination. Financial actions must declare a non-negative estimated cost.

### 5. Execution lifecycle

AgentToolRegistry evaluates the envelope before dispatch. AgentTaskExecutor passes the original plan goal as intent, records provenance only after independent result verification, and clears the task ledger in a finally block. Approval cannot be carried from one task into another or replayed after consumption.

## Verification

- Five new JUnit regression cases cover envelope mutation, owner/guest checks, unknown provenance, paid financial authorization and task-scoped provenance cleanup.
- Existing approval, registry and executor tests were updated for target/destination metadata and exact envelope binding.
- 31 targeted local regression tests passed using the Kotlin compiler and coroutine runtime.
- The Build227 patch was generated from the verified Build225 source, compressed with deterministic gzip, SHA-256 pinned, decompressed successfully, applied with GNU patch using --fuzz=0, and reapplied idempotently.
- The static Build227 validator passed against the patched source.
- Full Android Gradle build, full unit suite, CodeQL, Android Lint and APK artifact verification are pending GitHub Actions.

## Known limits — do not overstate

1. Current NOUS runtime exposes read-only web/source tools. The enriched request object is ready for a trusted host approval UI, but this build does not introduce a new external-write integration or a new approval screen.
2. Provenance is currently attached to selected tool output fields. It is not yet comprehensive taint tracking for every Android app, screenshot, accessibility node, clipboard, notification, file provider or connected account.
3. Exact-value hashing cannot detect every paraphrase or semantic reconstruction. Unmatched arguments are UNKNOWN and external destinations remain approval-gated; future builds should add typed data references and broader host-side source tracking.
4. The policy is an in-process host control. It is not an OS-enforced sandbox for executable third-party add-ons. AI-generated executable code must remain outside the privileged NOUS process/package or be limited to declarative manifests.
5. The approval request carries the fields needed for informed review, but actual UI presentation of each field remains a follow-up requirement before external-write tools are enabled.

## Next work

- Add a host-owned approval review screen that renders intent, exact action, target, destination, data sources/sensitivity and cost from this request object.
- Introduce typed data-reference values so provenance survives structured workflow handoffs without relying only on exact-value matching.
- Add trajectory-aware cross-app adversarial tests based on MobiBound, MATE and MobileProbe.
- Add Android IPC boundary tests for exported components, URI grants and deep links.
- Preserve Build226 endpoint routing as a separate line; integrate only after each branch passes its own gates.

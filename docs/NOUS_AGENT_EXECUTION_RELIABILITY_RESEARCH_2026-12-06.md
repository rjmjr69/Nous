# NOUS agent execution reliability research — December 6, 2026

## Purpose
Review the next reliability work after Build270 bounded approvals and Build271 semantic duplicate-call detection. Focus: duplicate model tool requests, retries, process-death recovery, and safe future side effects.

## Findings

### 1. OpenRouter tool loops require complete, bounded call handling
OpenRouter's current tool-calling guidance confirms:
- Tool arguments may arrive across multiple streaming deltas; assemble by tool-call index and wait for stream completion before parsing/executing.
- Each tool call needs its own matching result and `tool_call_id`.
- Check model catalog `supported_parameters` for `tools`; support is not universal.
- Keep loop bounds and explicit tool-choice handling.
Source: https://openrouter.ai/blog/tutorials/tool-calling/

NOUS already implements these checks. Build271 adds an additional in-memory duplicate-call loop guard.

### 2. Semantic duplicate detection has a limited scope
Build271 hashes tool name plus a deterministic normalized JSON representation. It sorts object keys recursively, preserves array order, normalizes common equivalent numeric forms, and stores only SHA-256 fingerprints for the current bounded loop.

This is an internal duplicate-loop heuristic, **not an RFC 8785 JSON Canonicalization Scheme implementation** and not a signature or authorization mechanism. It applies to the current read-only chat tool loop only. Do not use argument equality as a universal business-action identity: two identical-looking requests may be distinct user-intended actions.

RFC 8785 explains why cryptographic operations need deterministic canonical serialization and defines stricter number/string serialization rules than this internal helper implements.
Source: https://www.rfc-editor.org/rfc/rfc8785.html

### 3. Duplicate tool IDs are not the same as idempotency
OpenAI's Agents SDK human-in-the-loop guidance explicitly warns that approval does not guarantee exactly-once execution. A side effect may complete before a process crashes or before the result is persisted. For consequential operations, it recommends a stable application-generated idempotency key accepted atomically by the destination; if the destination lacks idempotency, reconcile the outcome before retrying and mark uncertain outcomes unknown rather than replaying automatically.
Source: https://github.com/openai/openai-agents-python/blob/main/docs/human_in_the_loop.md

OpenAI's tool-execution lifecycle guidance also recommends deduplicating by invocation identity before execution and preserving model order, while keeping approval/guardrail checks at the actual invocation boundary.
Source: https://github.com/openai/openai-agents-python/blob/main/.agents/references/tool-execution-lifecycle.md

NOUS implications:
- Keep Build271 semantic duplicate detection scoped to read-only chat calls.
- Before any write/destructive/financial tool is enabled, create a stable invocation identity in app-owned task planning, not in model-provided arguments.
- Persist idempotency state safely and bind it to the owner-approved authorization envelope.
- Use destination-side idempotency where supported.
- If execution outcome is uncertain after process death, require authoritative reconciliation; never automatically replay.

### 4. Android task scheduling should be a wake-up mechanism, not an execution authority
Android's official offline-first guidance recommends local data as the source of truth, bounded queued work, connectivity-aware retries, and WorkManager for persistent deferred work. WorkManager should not be treated as a replacement for encrypted business state.
Sources:
- https://developer.android.com/topic/architecture/data-layer/offline-first
- https://developer.android.com/develop/background-work/background-tasks

NOUS already has an encrypted `AgentJobStore`, a `CoroutineWorker`, and a WorkManager scheduler. The worker intentionally only wakes a job for explicit foreground owner review; it never executes a model-generated plan. The missing product integration is an owner-facing task inbox that exposes these records and review actions. This is a better next feature than building another scheduler.

### 5. Adaptive interface remains a product-level acceptance requirement
Android window size classes are based on the app's available window, not physical device type, and can change during app lifetime due to fold/unfold, orientation, or multi-window. Layout decisions should be state-driven and preserve user/task state across reflow.
Sources:
- https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- https://developer.android.com/develop/adaptive-apps/quality-guidelines/adaptive-app-quality

## Recommended feature sequence

1. **Build271:** semantic duplicate-call loop guard (current implementation).
2. **Build272:** connect the existing encrypted AgentJobStore and WorkManager wake-up path to the Tasks screen as an owner-controlled task inbox. Queueing creates a review item only; it does not run tools or a model in the background. Provide explicit review, cancel and dismiss behavior.
3. **Build273:** owner approval surface for exact external action, destination, data, risk, cost, provenance, session, one-time grant and expiry. Coordinate grant TTL with authorization-envelope remaining lifetime.
4. **Build274:** destination-aware idempotency and uncertain-outcome reconciliation for any individually approved side-effect tool. Keep those tools unavailable until acceptance tests pass.
5. **Living Interface:** continue mockups and device-size behavior studies; production GUI remains a separate owner approval gate.

## Acceptance boundaries
- No silent execution while app is backgrounded.
- No automatic resumption after process death.
- No credentials, raw arguments, or approval grants in task checkpoints.
- No paid-provider use without explicit owner authorization.
- No argument-hash duplicate logic used as the idempotency guarantee for side effects.

# Build277 — Owner Approval Review UI implementation plan

**Target:** NOUS 1.10.231 / versionCode 277  
**Base:** Build276 commit 9680a08df1cf38c78c8a78a424457d5a9bf858e2  
**Status:** Isolated implementation workstream; no merge to main.

## Purpose
Build a reusable owner-only review surface for one consequential action. This is a presentation and approval-request workflow only. It does not enable consequential tools or paid inference.

## Existing verified foundations
- Build275 completed full CI successfully (run #1070).
- Build276 completed full CI successfully (run #1071).
- Existing approval grants are process-local, opaque, single-use and bound to exact task/step/tool/argument and provenance context.
- The read-only chat runtime supplies no approval requester and remains restricted to READ_ONLY tools.
- Existing Material 3 Compose components are sufficient; no new runtime dependency is permitted.

## Implementation slices
1. Safe presentation projection: derive visible fields from host-owned tool schemas and trusted request metadata, never arbitrary model-authored labels. Redact sensitive arguments by schema.
2. Owner-only dialog: action summary, target/destination, field preview and sensitivity, provenance, risk/reversibility, provider/service and cost when relevant, monotonic expiry.
3. Explicit decision: “Approve this exact action” or “Cancel request”. No approve-all, remember, auto-confirm or auto-send.
4. Freshness coordinator: process-local pending request only; duplicate taps, stale callbacks, changed request, timeout, logout, guest transition, cancellation and process death all fail closed.
5. Execution boundary: revalidate owner session, guest state, request digest and expiry immediately before consuming the one-time grant and dispatching.
6. Read-only invariant: do not register EXTERNAL_WRITE, DESTRUCTIVE, FINANCIAL or paid-provider tools. Keep NousAgentToolRuntime.executeReadOnlyCall unchanged.

## Acceptance tests
- Owner-only visibility; guest never sees or invokes the review surface.
- Exact action/target/destination/argument hash binding.
- Redaction and field sensitivity tests.
- Monotonic-clock expiry and no extension while dialog is open.
- Duplicate approval, stale callback, cancel, timeout, logout, guest transition and process-death denial.
- Grant replay and changed-argument denial.
- No approval nonce, raw arguments, credentials or approval payload in persistent checkpoints or diagnostics.
- Full and Lite build/test, CodeQL, lint and APK artifact gates.

## GUI direction
Use the editable Figma concept at file key hTohsme2uru1kP5M3vDXxP, frames 10:55, 10:65 and 10:102. Treat sample content as illustrative. Use the Signal Loom visual language, with readable text and explicit consequence details. No new visual SDK.

## Go/no-go
Build277 may ship a reusable review component only after all CI gates pass. Enabling consequential tools, external writes, destructive operations, financial actions or paid-provider use requires a separate owner decision and end-to-end security review.

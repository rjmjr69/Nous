# NOUS Build217 — notification and owner-session privacy hardening

Date: 2026-12-03  
Branch: `feature/build217-notification-owner-session-hardening`  
Target: NOUS 1.10.171 / versionCode 217

## Objective

Close the notification-reply lifecycle and background owner-session gaps identified during the independent source review. No model-generated response or scheduled trigger may send a notification reply without a fresh, exact owner approval and a still-active owner session.

## Build217 implementation

1. **Bounded reply-handle registry.** Replace the unbounded `ConcurrentHashMap` with a process-local registry capped at 40 handles and a 24-hour TTL. Handles are removed when notifications are removed, when the listener disconnects, when alerts age out, and when a notification update no longer exposes a direct-reply action.
2. **One-shot approval.** A reply handle is atomically consumed before the external `PendingIntent` send. This prevents replay/double-send. The send boundary checks the active owner session and exact session ID immediately before sending. Pending approval drafts older than 24 hours are rejected.
3. **Background privacy gate.** Scheduled heartbeat work skips before reading trigger rules or notification previews whenever the owner session is inactive (including guest/locked state). The skip is audited without persisting notification content.

## Regression coverage

- Registry TTL expiry, maximum capacity, oldest-entry eviction, removal and one-shot take behavior.
- Owner-session policy: locked/guest sessions skip scheduled background work; active owner sessions may run.
- Full Gradle unit suite, APK assembly, CodeQL and advisory Android Lint remain mandatory CI checks.

## Next security milestone

Build218 should address strict rejection of malformed/over-limit OpenRouter tool-call batches, owner-memory/conversation encryption at rest, and moving all owner-data loading behind authentication. Google Play SMS/Assistant role and permission compliance remains a release-readiness item.

## Live validation note — 2026-12-03

- Run #553 reached the Build217 validator and caught a patcher idempotency defect: the new `onNotificationRemoved` block retained the old `onNotificationPosted` anchor, so the second pass duplicated the callback. The patch helper now checks the completed replacement before the old anchor, and the validator requires exactly one removal callback and one heartbeat gate.
- The current branch contains that correction. The next CI attempt must pass Build217 validation before compilation proceeds; run #553 produced no APK.

## Safety note

The current UI's explicit Approve & Send action remains required. The stored `autoExecute` trigger field does not authorize direct notification sends; Build217 adds a final owner-session check at the actual `PendingIntent` boundary.

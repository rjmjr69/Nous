# NOUS Build217 — notification and owner-session privacy hardening

Date: 2026-12-03  
Branch: `feature/build217-integrated-from-build216`  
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

- Integrated run #579 completed successfully: APK compilation, 222 unit tests, CodeQL and advisory Android Lint passed; all four source patchers and idempotency validators passed. The APK is 46,028,786 bytes; SHA-256 `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.
- Original Build217 branch run #575 also passed 220 tests, but used the older Build216 patcher.
- The integrated branch is based on Build216 commit `dea581bff66f51fecdb369131a4361dac7ce9248`, preserving the newer IPv6 checks. Run #579 passed Build214/215/216/217 source validators, 222 tests, CodeQL, Android Lint and artifact uploads.
- Build215 and Build216 original branches and the original Build217 branch are preserved; no blind merge or force-push was performed.

## Safety note

The current UI's explicit Approve & Send action remains required. The stored `autoExecute` trigger field does not authorize direct notification sends; Build217 adds a final owner-session check at the actual `PendingIntent` boundary.

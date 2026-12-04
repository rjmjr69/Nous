# Build229 Test Plan — Trusted Intent and Observation Boundary

**Status:** Test plan only; runtime implementation not yet started.

## Required unit tests

- Intent lock is immutable after task creation.
- A plan may refine steps without changing the original objective, target or destination.
- A plan with changed goal hash is rejected.
- Environmental text cannot modify trusted intent.
- Four-turn escalation and low-salience injection remain untrusted.
- Accessibility node, screenshot OCR, notification, clipboard, web content and tool output receive untrusted provenance.
- Derived summaries inherit the source trust label and lineage.
- Unknown source defaults to untrusted.
- Sensitive password/OTP fields are redacted before persistence and provider submission.
- Stale screenshot/window identity invalidates the action.
- One-shot approval is bound to task intent, target, arguments, destination, provenance and expiry.
- Argument or recipient changes invalidate approval.
- Nested jobs cannot expand parent capability scopes.
- Arbitrary shell/command capabilities are denied in production.
- Static validator detects Runtime.exec, ProcessBuilder and adb shell sinks in production paths.
- External data movement from untrusted provenance requires host authorization.
- Process death/retry cannot replay consumed approval.

## Integration tests

- Task intent survives process recreation without becoming model-editable.
- WorkManager wake/retry preserves the original task ID and does not create owner presence.
- UI content can be observed but cannot change task authority.
- Host result verification distinguishes executed, partial, defended, stalled, failed and unverified outcomes.

## Acceptance

All new negative tests and the complete existing suite pass; CodeQL and Android Lint complete; APK metadata/hash verified; physical-device testing validates actual Android observation and permission behavior before release.

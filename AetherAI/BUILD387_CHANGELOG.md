# NOUS Build387 — clean source repair and permission-safety integration

- Version: `1.10.333`
- Version code: `387`
- Branch: `feature/gui-redesign-20261217`
- Parent: Build386 / `1.10.332`

## Build386 failure

Build386 Android CI run `50259356430` and process-death run `50259356467` failed. MainActivity.kt had expanded to 30,312 lines with two appended duplicate app/UI/helper fragments. Kotlin reported top-level declaration errors near lines 26,775–28,149.

## Build387 repair

- Restored the clean Build385 chat-recovery MainActivity source (12,720 lines).
- Applied six focused SMS/owner-confirmation patch hunks from PR #223.
- Retained Build385 unsupported-capability route fallback and Full/Lite first-run setup recovery.
- Retained Build386 least-privilege manifest, role-gated READ_SMS, no direct SmsManager send, owner-session checks, Bluetooth CONNECT guard, dispatcher and focused tests.
- Retained Build384 R8/resource shrinking for debuggable Full/Lite APKs and unchanged size budgets.
- Advanced identity to Build387 / 1.10.333 / code387.

## Required validation

- Exact-head Full/Lite tests, lint, R8, APK assembly and size gates.
- Process-death/no-replay, docs hygiene and continuity.
- Verify package IDs, version, file sizes, SHA-256, signing identity and provenance before distribution.
- Galaxy S23 acceptance: ordinary question answering, first-run setup, Gemini Nano support/fallback, SMS role/permission prompts, owner-confirmed message draft/reply, Bluetooth status and backup restore.

No Build387 APK is claimed available until exact-head CI uploads it and artifact verification completes.

## 2026-12-18 follow-up reliability repair

- Fixed conversation switching so a failed save or load remains visible after the destination conversation is opened.
- Captures ConversationStore error state before subsequent reads can reset it; removes the unconditional error clear that previously hid a failed handoff.
- Exact-head Full/Lite CI and process-death/no-replay must be rerun for this source change. Device acceptance remains pending.


## 2026-12-18 follow-up: first-run and permission safety

- Versioned the Full and Lite first-run prompt preference keys so owners upgrading from earlier builds receive the current setup offer once, even if an older build had already recorded the previous prompt key.
- Bound delayed READ_SMS permission results to the owner session that initiated the request; a lock/session change while Android's permission UI is open prevents inbox access.
- Preserved the requested SMS search filter across the permission flow.
- Bound an expired notification-reply fallback to the sender whose message was actually reviewed, rather than allowing an independent inbox match to silently substitute another recipient.
- Added regression tests for sender selection and retained the Build387 conversation-storage provenance budget test.
- Exact-head CI/device verification remains required; no Build387 APK is yet approved for distribution.


## 2026-12-18 follow-up: conversation-bound reply execution

- Conversation switches now cancel the active reply before replacing the transcript.
- Cancellation and exception recovery update paused text, errors and busy state only when the originating conversation is still active, preventing an old request from writing into or changing the state of a newly opened chat.
- The conversation-switch save/load warning remains visible, and optional provenance is discarded before transcript data when storage limits require it.


## 2026-12-18 follow-up: failed-save conversation switch guard

- Fixed the conversation switch path to abort navigation when saving the active transcript fails or reports a store error.
- Keeps the current conversation ID and in-memory transcript intact, surfaces the save failure, and allows the owner to retry instead of silently abandoning unsaved messages.
- This is distinct from preserving the warning after a successful destination load: failed persistence now prevents the destination load/switch entirely.
- Commit: `74f5ffda692571474efb2758cdb6a8c1ae39dd48`.
- Exact-head Full/Lite tests, lint, APK assembly, process-death/no-replay, docs hygiene and continuity are pending for this new commit. No APK is verified from it.

- Added `ConversationSwitchPolicy` and a regression test covering save exceptions, store-reported errors, and successful saves; MainActivity now uses the tested policy before loading another conversation.

## 2026-12-18 GUI density refinement

- Removed the always-visible response-routing mode row from the main conversation surface.
- Moved Smart, Free Only, Fastest and Reasoning selection into the conversation overflow menu, with the active mode shown as a non-interactive menu heading.
- Preserved the existing routing-mode state updates, including Free Only preference behavior; this is a presentation change, not a routing-policy change.
- The goal is to keep the conversation and composer visually dominant while retaining access to advanced controls on demand.
- Exact-head Android Full/Lite CI, lint, APK assembly/size checks, process-death/no-replay and screenshot/device acceptance are required; no visual acceptance is claimed from source changes alone.

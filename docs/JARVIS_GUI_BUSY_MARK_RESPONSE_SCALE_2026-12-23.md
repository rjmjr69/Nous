# Jarvis GUI refinements — 2026-12-23

## Candidate

- Product PR: #283
- Branch: `feature/jarvis-connected-agent-ui-20261221`
- Parent integration PR: #210 (must remain the integration prerequisite)
- Source checkpoint before this report: `0bd00cd33e84f5b2a3ae43b088824e9d02a09c95`
- Status: implementation committed; exact-head validation pending.

## Busy-state identity mark

The actual `if (busy)` request row now uses `NousBusyMark` instead of a generic Material progress spinner. The mark uses the existing NOUS logo mark and a restrained 950 ms alpha pulse only when the request is active and `ValueAnimator.areAnimatorsEnabled()` is true. When inactive or system animations are disabled, the same mark is static. Both render paths expose the TalkBack description `NOUS is working`. The current request text and Stop Thinking action are unchanged.

The pure `BusyMarkMotionPolicy` and unit tests cover idle/static and active/reduced-motion behavior. No dependency was added.

## Shared response text size

The compact ChatTopBar menu now exposes Response text with Smaller, Larger and Reset to 100% actions. The preference uses the separate `response_text_scale` key in `aether_settings`, is restored on recreation, and is normalized to 0.8–2.4. Invalid/non-finite stored values normalize to 1.0. It does not reuse the global appearance `text_scale` preference.

The shared scale is applied to assistant response text. Existing per-message pinch zoom and double-tap reset remain separate and multiply with the shared scale. User-authored message text is not changed by the response-only control. The existing `ChatScreenPolicy` now owns scale normalization and bounded zoom behavior; tests cover bounds and invalid values.

## Validation and constraints

- Source changes are on the existing PR #283 branch; no wholesale cherry-pick from donor PR #270.
- Fresh exact-head Full/Lite tests, lint, R8, APK assembly/size, responsive/accessibility checks, process-death/no-replay, docs hygiene and continuity are required after this report and final state-ledger update.
- Existing successful ancestor CI and artifacts do not validate this new source head.
- Preserve the existing Aether Sigil, gradient identity, compact conversation-first layout, agent workflow and Build380 baseline.
- No merge, main modification, release or device-install recommendation is authorized by this checkpoint.

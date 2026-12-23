# Jarvis GUI refinements — 2026-12-23

## Candidate

- Product PR: #283
- Branch: `feature/jarvis-connected-agent-ui-20261221`
- Parent integration PR: #210 (must remain the integration prerequisite)
- Product source checkpoint: `fdb2fa11c1cd004b5000f3c8820f384e31b1bf9d`; ledger repair checkpoint: `8e82bc0d46d22ac6063368a814127861503ee06b`
- Status: implementation committed; first validation attempt stopped before Gradle because the process registry was incomplete; ledger repair committed, fresh exact-head validation required.

## Busy-state identity mark

The actual `if (busy)` request row now uses `NousBusyMark` instead of a generic Material progress spinner. The mark uses the existing NOUS logo mark and a restrained 950 ms alpha pulse only when the request is active and `ValueAnimator.areAnimatorsEnabled()` is true. When inactive or system animations are disabled, the same mark is static. Both render paths expose the TalkBack description `NOUS is working`. The current request text and Stop Thinking action are unchanged.

The pure `BusyMarkMotionPolicy` and unit tests cover idle/static and active/reduced-motion behavior. No dependency was added.

## Shared response text size

The compact ChatTopBar menu now exposes Response text with Smaller, Larger and Reset to 100% actions. The preference uses the separate `response_text_scale` key in `aether_settings`, is restored on recreation, and is normalized to 0.8–2.4. Invalid/non-finite stored values normalize to 1.0. It does not reuse the global appearance `text_scale` preference.

The shared scale is applied to assistant response text. Existing per-message pinch zoom and double-tap reset remain separate and multiply with the shared scale. User-authored message text is not changed by the response-only control. The existing `ChatScreenPolicy` now owns scale normalization and bounded zoom behavior; tests cover bounds and invalid values.

## Validation and constraints

- Source changes are on the existing PR #283 branch; no wholesale cherry-pick from donor PR #270.
- First mirror run: docs hygiene and release-workflow identity passed; continuity failed because process_registry[86..92] lacked job IDs/timestamps. Android CI failed at the same pre-Gradle continuity check, so no Kotlin/unit-test result was produced. See run 51223058186 and continuity run 51223058129.
- The process registry was corrected in ledger commit `8e82bc0d46d22ac6063368a814127861503ee06b`; fresh exact-head Full/Lite tests, lint, R8, APK assembly/size, responsive/accessibility checks, process-death/no-replay, docs hygiene, continuity and release identity are required.
- Existing successful ancestor CI and artifacts do not validate this new source head.
- Preserve the existing Aether Sigil, gradient identity, compact conversation-first layout, agent workflow and Build380 baseline.
- No merge, main modification, release or device-install recommendation is authorized by this checkpoint.

## Follow-up source audit — 2026-12-23

A second read-only pass verified that the shared preference is loaded from `aether_settings/response_text_scale`, normalized on startup, persisted on every change, and kept separate from the app-wide appearance scale. The assistant response renderer multiplies the shared scale by the existing per-message pinch scale; user-authored messages use the unmodified font scale. Pinch updates use the same bounded policy and double-tap resets only the per-message factor.

Added explicit policy coverage for pinch zoom bounds, invalid zoom factors, and multiplication with the shared preference. Code/test checkpoint: `89f1ccafad3ab8b3e604a47e8c3a0ddd4c0eadf6`. Any earlier CI run on `535969e5ddf03b6b6b0ef95e92b716831aeaf431` is now superseded for this test addition; exact-head validation must be repeated.

## Follow-up — shared scale restricted to assistant replies

A final UI audit found that the persisted shared "Response text" preference was being passed to every chat bubble, including user-authored messages. The preference now applies only to assistant replies through `ChatScreenPolicy.sharedScaleForMessage`; user messages retain their normal base size. Existing per-message pinch zoom remains independent. Added policy tests for assistant-only scaling and invalid stored values.

Code checkpoints: policy helper and test additions precede the MainActivity wiring commit `0903215926c631d92e7e65f3940753d290fef701`. Exact-head CI on the previous source head is superseded; rerun Full/Lite and all supporting gates after docs sync.

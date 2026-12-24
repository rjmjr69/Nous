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


## Follow-up GUI acceptance fixes — 2026-12-23

Code checkpoint before parent sync: `356e1fa538916550256d1f4b79b4b4386da38014`; parent sync merge commit: `d0c21f5288168180c3715656b990bee6315d7bdd`.

- The top-bar Aether Sigil uses `BusyMarkMotionPolicy.shouldAnimateSigil(ValueAnimator.areAnimatorsEnabled())` and is static when Android animations are disabled.
- The response-mode selector is now a compact expandable group inside the ChatTopBar overflow menu (Smart, Free Only, Fastest, Reasoning), replacing the separate row below the composer.
- Response mode and response text controls collapse one another; dismissing the overflow menu resets both expanded groups.
- The selected response mode announces its selected state through Compose semantics.
- Added tests for response-mode labels/normalization and reduced-motion behavior.

Commits: `d40138d8fdf151b93ef44ff1efc9d3b62acbdc1d`, `6746112ab7a14cce636e658d1a5d7fb420723819`, `c2244a24c8aafd17f4e2166762c8405e6f653583`, `a67f7103a672b2f7149d454245e7f530a7b9cea3`, `ad9407f8bbd5773ff59614cac15cfc732993f932`, `356e1fa538916550256d1f4b79b4b4386da38014`.

The stacked process-death workflow trigger was widened on parent #210 to include feature-branch PR targets; a new child run is required after this parent-sync commit. The earlier CycloneDX plugin-resolution failure on `ad9407f` occurred before Kotlin compilation and is infrastructure evidence only; new exact-head validation is required.


## Stacked CI policy sync — 2026-12-23

The GUI branch was synced with parent #210 through merge commit `5b90f189f98d9e59164f248cf6eebc44d749bc38` (parent head `09c080aea67ea1e99583a69de0a1eb504e3c67a0`). Parent workflows now accept any PR target branch for Android Full/Lite, process-death/no-replay, agent continuity and release validation. The child `.github/workflows/build.yml` was also updated to `pull_request.branches: ['**']` while preserving its source-validation and release APK artifact upload steps. Fresh exact-head checks are required; parent-only runs do not validate the child.


## GUI CI follow-up — 2026-12-23

The exact-head Full/Lite CI run on `bef04722` found the new routing-mode policy test used `assertEquals` without importing it. Added `org.junit.Assert.assertEquals` in commit `aee64abf942190efe88fbe640f17c00bac7ef13d`. This is a test-source compile fix. On current code head `${head}`, docs hygiene `51425644941`, continuity `51425645028`, and release validation `51425644898` passed; Android `51425644848` and child process-death `51425644806` are running.

## Latest GUI correctness checkpoint — 4a208d8a

The ChatTopBar response-mode selection is now persisted in `aether_settings/routing_mode`, exported in NOUS settings backups, and restored with legacy-safe defaults. `ChatScreenPolicy` resolves stale `free_only` selections against the current Free-Tier Only switch so turning that switch off cannot silently keep forcing Free Only. The ChatTopBar label uses the effective mode; Speed/Reasoning remain selectable while the Free-Tier Only constraint continues to apply independently. Added pure policy tests for restored Smart/Free Only/Fastest/Reasoning modes, legacy defaults, guest override and Free-Tier Only toggle behavior.

- Code checkpoint: `4a208d8ae40d336988b0c8b831c9b62fcac58bb1` (359 commits ahead / 0 behind parent #210 `09c080aea67ea1e99583a69de0a1eb504e3c67a0`).
- Previous exact-head run set on `2d42dfd9666a769ed738cdc76ef26907cc2cb06e` is superseded by this source change. Fresh Full/Lite, process-death/no-replay, docs hygiene, continuity and release validation are required on the new head.
- Validation mirror PR #307 now points to the same commit `4a208d8ae40d336988b0c8b831c9b62fcac58bb1`; it remains validation-only and must never be merged.


## ChatTopBar source repair — 2026-12-23

A current-head source audit found the response-mode overflow-menu edit had left an orphaned `Column(` token, retained unused `showRoutingOptions`/close-menu state, and referenced `showResponseModeOptions` without declaring it. This is a Kotlin source defect, not a cosmetic issue.

- Removed the orphaned `Column(` and obsolete routing-menu state.
- Declared `showResponseModeOptions` as Compose state beside the text-size expansion state.
- Consolidated dismissal so it closes the menu and resets both expandable groups.
- Kept the compact overflow-menu interaction, Smart / Free Only / Fastest / Reasoning choices, selected-state semantics, persisted routing-mode callback, response-only text scaling, and reduced-motion Aether Sigil behavior.

Fix commit: `eb6dfe7a86ae416a9205fcb5f97fe92f31c82f4f`. The validation-only mirror PR #307 was fast-forwarded to the same SHA. Exact-head Android Full/Lite and A2A process-death validation are still running; no compile/test pass is claimed until those workflows finish.

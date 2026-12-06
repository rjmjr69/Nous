# NOUS Living Interface — Adaptive Experience Specification
**Date:** December 6, 2026  
**Status:** Pre-design / architecture proposal only — no production UI implementation authorized  
**Owner direction:** “The app should adjust itself to its user and situation… a living thing, without giving it a life of its own.”

## Product principle
NOUS should be *context-responsive, owner-directed, and reversible*. It can learn useful interaction preferences and adapt its presentation, but it cannot acquire authority over the owner's workspace, permissions, spending, or data.

The interface feels alive because it reacts to meaningful state changes—not because it behaves unpredictably or animates constantly.

## 1. Three independent adaptation dimensions

### A. Environment adaptation (automatic and deterministic)
Respond to actual app-window and device state:
- compact, medium, expanded, large and extra-large app-window width;
- window height and landscape constraints;
- fold/unfold posture and hinge-aware panes;
- multi-window/resizable window changes;
- available input modes (touch, keyboard, mouse, voice);
- accessibility settings and reduced-motion preference.

This layer can automatically reflow, reposition, reveal or collapse content without changing the user's navigation destination or losing task state.

### B. Situation adaptation (contextual, with confidence gates)
Candidate modes:
- **Focus / Reading:** quiet chrome, comfortable reading column, response-only pinch zoom, citations and route provenance easy to inspect.
- **Voice / On-the-go:** voice-first command surface, simplified nonessential controls, large touch targets. Never infer that the user is driving from weak signals; avoid unsafe interaction prompts.
- **Deep Work:** expanded mission thread, evidence/source panel, task checkpoints, tool scope and route details.
- **Review / Approval:** explicit action summary, impact, permissions, provider/cost information and one clear owner decision.

Low-confidence context should produce a suggestion, not an automatic switch. The owner can pin a preferred mode or disable context adaptation.

### C. Personal layout adaptation (owner-controlled)
Allow the owner to:
- reorder navigation destinations;
- move an action to a preferred position;
- pin frequently used actions;
- hide a control;
- remove a control from the current layout;
- restore defaults;
- preview a proposed layout before applying it.

These terms must not be conflated:
- **Move:** change position only.
- **Hide:** temporarily conceal; remains available in customization.
- **Remove from this layout:** remove from the current arrangement, but the feature remains installed and discoverable.
- **Delete feature:** a consequential product-level removal requiring an explicit owner confirmation, impact explanation, and recovery path where possible.

NOUS may recommend a change based on a transparent pattern (“You open Work most mornings”), but it must not silently reorder or delete the owner's interface.

## 2. Learning contract
- Local-first preference learning; avoid remote profiling and unnecessary telemetry.
- Learn only interaction preferences needed to improve interface usability.
- Do not infer or store sensitive traits.
- Every learned preference has a human-readable explanation and a control to accept, dismiss, or disable that learning.
- Owner can pause learning, reset learned preferences, or restore the original layout.
- A single use or ambiguous event is not enough to infer a lasting preference.
- The system must not equate frequency with importance: security, privacy, account, paid-use and permission controls remain protected regardless of use frequency.

## 3. Trust and protected controls
Never auto-hide, auto-delete, or bury:
- account/security controls;
- privacy and data controls;
- owner permission and approval settings;
- paid-provider authorization and spending controls;
- backup/restore and recovery controls;
- diagnostics needed to recover a broken integration.

Layout adaptation never authorizes a task, tool, provider, or purchase. An agent still needs the established permission/approval flow even if the interface has surfaced a relevant action.

## 4. Proposed internal contracts (not yet implemented)
- `AdaptiveContextSnapshot`: window-size class, posture, input mode, active task class, owner-selected situation mode, confidence and source of each signal.
- `OwnerLayoutProfile`: stable feature IDs, ordered destinations, pinned actions, hidden controls, per-mode overrides, schema version and timestamp.
- `AdaptationSuggestion`: proposed before/after diff, reason, confidence, affected controls, reversible action, expiry and source evidence.
- `AdaptationPolicy`: protected feature IDs, confirmation requirements, allowed automatic reflow, reduced-motion and context-mode rules.
- `LayoutChangeJournal`: undo/redo and restore-defaults history; record explicit owner acceptance for changes.
- `PreferenceLearningRecord`: narrow preference key, non-sensitive evidence count, owner decision, pause/disable state and retention policy.

### State and persistence rules
- Preserve the active conversation, scroll position, task ID, draft input, and pending approval across window and layout transitions.
- Use stable feature IDs rather than labels or visual positions.
- Migrate saved layout profiles by version; unknown features fall back to a safe default instead of disappearing.
- A failed preference/profile load must restore the last valid layout and never block chat or task access.
- Do not sync layout profiles to a remote service unless the owner explicitly enables backup/sync.

## 5. Visual behavior — Signal Loom
The signal line and accent field can reflect real app states:
- Idle: quiet, nearly static signal.
- Responding: subtle localized pulse near the active response.
- Researching: connected source nodes appear with provenance.
- Awaiting approval: clear stationary checkpoint, no urgency animation.
- Offline/degraded: restrained warning state with recovery action.
- Completed: line settles; task evidence remains available.

Motion must be state-driven, short, interruptible and disabled/reduced when the system setting requests it. Static alternatives must communicate the same information.

## 6. Adaptive layouts
| Window class / posture | Composition |
|---|---|
| Compact phone | Single primary pane, compact command dock, selected top-level destinations |
| Medium / foldable | Navigation rail or compact spine; optional supporting pane where posture allows |
| Expanded tablet | Navigation rail, central conversation/work surface, contextual evidence pane |
| Large / desktop window | Resizable navigation panel, focused central work area, optional inspector; keyboard and pointer support |

Adapt based on the actual app window, not a hard-coded device label. Window size can change while the app is running; retain navigation and task state rather than navigating to a different screen as a side effect.

## 7. Accessibility and ergonomics
- Minimum 48dp interactive targets.
- Labels and accessible descriptions for custom glyphs.
- Contrast and focus order remain valid across all arrangements.
- Touch, keyboard, mouse and voice paths remain available as appropriate.
- User font scaling must not be broken by custom layout profiles.
- Response pinch zoom affects only the response-reading surface, not global app typography.
- Avoid excessive motion, hidden gestures as the only way to reach features, or color-only state cues.

## 8. Research basis
- Android window size classes and runtime window changes: https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- Android adaptive navigation and dynamic rail/bar changes: https://developer.android.com/develop/adaptive-apps/guides/build-adaptive-navigation
- Android adaptive layout do's/don'ts and preserving state during window changes: https://developer.android.com/develop/ui/views/layout/build-responsive-navigation
- Adaptive app quality and testing across device/window states: https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-2
- Research review of adaptive GUI customization: https://www.tandfonline.com/doi/full/10.1080/10447318.2026.2623542
- Dropbox / Penpot integration remains separate from this UI specification.

## 9. Review gates before implementation
1. Owner reviews the two Canva concept presentations.
2. Owner selects or combines a visual direction.
3. Prototype interaction model in a disposable design file, not production app source.
4. Review every automatic adaptation and every owner-controlled change.
5. Confirm undo/restore, protected controls and preference pause/reset flows.
6. Only then create a separate implementation plan and obtain explicit approval to code production UI.

**Hard boundary:** This document does not authorize a Compose UI rewrite, navigation replacement, automatic layout learning, new permissions, or any production interface mutation.


## Prototype checkpoint — December 6, 2026

A prototype-only Figma milestone now exists in the NOUS design file: dark phone idle chat (node `16:422`) and dark expanded Work Center (node `16:464`). The file adds a separate `NOUS Signal Loom Dark Tokens` collection and reusable presence/navigation/shortcut components while preserving the existing Light-mode frames. The active-conversation phone state, landscape/foldable composition, approval review and adaptive layout editor remain unbuilt. This does not change the specification's implementation boundary: production Compose changes still require owner review and a separate implementation decision.

Figma: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP

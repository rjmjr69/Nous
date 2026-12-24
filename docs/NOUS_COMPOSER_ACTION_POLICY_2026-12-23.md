# NOUS composer action policy — 2026-12-23

## User-facing behavior

The chat composer now uses one state-aware primary action to reduce persistent controls:

- Empty draft with no attachments: voice input is the primary action.
- Nonblank text or one or more attachments: Send is the primary action.
- Active response: Stop is the primary action.
- Voice, photos, files and tools are grouped in one contextual action menu. Voice remains available even when guest mode does not allow attachments or tools.
- The contextual menu is not shown when the composer is disabled and no secondary actions are allowed.

This preserves the main-chat-first layout and avoids displaying separate always-visible voice and send buttons at the same time.

## Implementation

- Pure policy helpers: `shouldShowComposerSendAction` and `shouldShowComposerActionMenu`.
- Composer UI: state-aware primary action, one contextual menu, accessible labels, 48 dp controls, and the existing NOUS cyan/violet gradient treatment.
- Regression coverage: `ComposerActionPolicyTest` checks empty, text, attachment-only, mixed-content, guest voice-menu and disabled-menu cases.
- The policy was selectively ported from the GUI refinement workstream in PR #230 into the Jarvis product branch PR #283; the two branches are not merged wholesale.

## Validation

- Source branch: `feature/jarvis-connected-agent-ui-20261221`.
- Product PR: #283.
- Exact-head Android CI, accessibility and responsive checks remain pending on the latest branch head.
- Preserve the original `NousAetherSigil` identity mark: concept-2 flow plus concept-3 seed, no outer ring, finite 1.35-second entrance animation, static at rest.

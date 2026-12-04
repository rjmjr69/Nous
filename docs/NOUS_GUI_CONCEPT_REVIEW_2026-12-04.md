# NOUS Adaptive GUI Concept Review — December 4, 2026

**Design workspace:** [NOUS Adaptive Interface — Concept Lab](https://www.magicpath.ai/files/479465882926596096)  
**Component:** NOUS Adaptive Chat — Concept Prototype  
**Status:** read-only review. No MagicPath edits and no production UI code changes.

## What was reviewed

The MagicPath canvas contains five design directions:

1. Quiet Core
2. Context Appears
3. Quiet Signal
4. Adaptive Presence States
5. Owner-Led Adaptation

The interactive prototype is a 390 × 844 mobile chat concept with a separate concept-controls panel. The component exposes owner-selected visual tone, local shortcut learning, preview presence states, shortcut pin/dismiss, and reset controls. It explicitly labels itself a visual concept and says the controls do not change the Android app.

## Strong ideas worth preserving

- **Quiet Core:** calm, stable chat surface with low visual noise.
- **Context Appears:** contextual shortcuts appear only when useful; they remain suggestions and do not change permissions.
- **Quiet Signal:** subtle system activity indicator, with reduced-motion support. The copy correctly distinguishes NOUS activity from human emotion.
- **Adaptive Presence States:** Ready, Working, Needs clarity, Waiting for you, and Complete are system states, not inferred feelings.
- **Owner-Led Adaptation:** owner can pin, hide, defer, ask why, preview, undo, pause and reset. The prototype states that choices stay local and protected actions never gain permission automatically.
- Stable navigation should remain stable; adaptation should affect the contextual surface, not move core navigation unexpectedly.

## Gaps against existing NOUS requirements

1. **Idle greeting lifecycle:** the prototype keeps “How can I help?” visible after the user sends a message. NOUS's existing requirement is that this greeting appears only in an empty idle chat and disappears when a conversation begins. Production implementation must bind the greeting to empty-chat state.
2. **Message lifecycle:** the preview only sets a “sent” flag and changes presence to Working; it does not render a real user message or assistant response. Production must use actual chat state and must not present preview state as real work.
3. **Inert controls:** Attach and Voice are visual-only in the prototype. In production they must be wired to real functions or clearly disabled; never imply that an action occurred.
4. **Suggestion evidence:** “You often compare options before deciding” is a behavioral claim. Production should expose the local evidence and the reason for the suggestion, let the owner inspect or clear it, and avoid presenting a weak inference as fact.
5. **Theme naming:** the UI already calls this “Your visual tone” and says NOUS does not guess feelings. Keep that framing; do not turn the internal `Mood` variable into a user-facing emotional profile.
6. **Accessibility:** some microcopy is 10–11 px in the concept. Production needs readable scalable text, sufficient contrast, accessible labels, TalkBack order, and 44–48 dp touch targets. Preserve reduced-motion behavior.
7. **Zoom requirement:** response-window pinch zoom must remain scoped to the response content. Do not substitute whole-app font scaling.
8. **Protected actions:** adaptive suggestions may never grant capability, approve exact actions, authorize paid APIs, or expand access. Keep capability grant, action approval and paid-use authorization separate.

## Recommended implementation sequence (not authorized yet)

- Keep the existing production chat layout as the baseline.
- Apply the empty-chat greeting lifecycle first.
- Introduce contextual shortcuts as dismissible, explainable, owner-controlled suggestions.
- Add a truthful status indicator driven by actual runtime events, not a simulated mood or heartbeat.
- Add a settings control to pause/reset local adaptation and inspect/clear learned shortcut signals.
- Only then prototype any adaptive layout changes behind an owner-controlled preview/undo flow.

## Ownership and change boundary

This review is documentation only. The MagicPath board remains a design option, and the prototype remains untouched. No production GUI redesign is authorized by this report. The next UI code change must be a separate isolated build with explicit scope and regression tests.

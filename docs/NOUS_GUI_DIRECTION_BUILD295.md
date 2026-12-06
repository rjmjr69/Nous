# NOUS GUI Direction — Build295 and Beyond

## Visual target

The current concept direction is a dark, high-contrast NOUS interface with restrained cyan/blue/purple accents, a clear infinity mark, compact rounded cards and readable response surfaces. The interface should feel futuristic without sacrificing information density, touch usability or speed.

## Build295 implementation
- Empty-chat landing panel replaces the text-only welcome with four quick actions: Research, Plan, Create and Tools.
- A Free-first / Owner-controlled status pill communicates the core operating policy.
- Research, Plan and Create prepare prompts in the existing composer. They do not submit automatically.
- Tools opens the already existing tool shortcut area.
- The existing ChatScreenPolicy remains responsible for hiding the landing panel once chat activity begins.
- Uses theme tokens from LocalNousUi rather than hard-coded screen-wide colors.

## Proposed workspace architecture

### Phone navigation
- Chat
- Explore
- Research
- Tasks
- History
- Tools / Settings access

Keep the bottom bar compact; hide it when the keyboard is open, in guest mode, or when chat focus mode is active.

### Large-screen navigation
- Navigation rail for medium windows.
- Expanded workspace drawer for wide windows.
- Context inspector for wide chat windows, showing actual provider/model, routing mode, Free Only state, fallback state and task count.

### Planned screen concepts
1. **Home/Chat:** welcome actions, recent conversation, live route attribution, attachments and composer.
2. **Tasks:** queued, awaiting owner approval, running, blocked, completed and recoverable tasks; exact target/destination preview; cancel/review controls.
3. **Research:** source-backed workspaces, saved findings, citations, export and handoff into project notes.
4. **Projects:** project cards, milestone timeline, linked conversations/files/tasks, next action and recent update.
5. **Memory:** owner-visible notes and project context, source/provenance, retention and deletion controls.
6. **Automations:** visible schedules/triggers, last run, next run, permission scope, pause/revoke.
7. **Provider Center:** connected provider status, exact model IDs, free/paid classification, quota/usage, privacy eligibility and diagnostics.
8. **Approval Center:** exact action, target, destination, data to be sent, provider/cost if applicable, expiry and one-time approve/deny.

## Interaction rules
- Never automatically execute a prompt from a welcome card.
- Never infer consent from tapping a generic “continue” or from model output.
- Distinguish read-only actions from local writes, external writes, destructive and financial actions.
- Use explicit action labels and show what data leaves the device.
- Keep touch targets at least Android accessibility recommended size; ensure contrast and TalkBack descriptions.
- Respect system font size and dynamic scaling; response-only zoom remains independent of whole-app scaling.
- Adapt for small height, keyboard, landscape, split-screen and larger windows.
- Motion should be subtle, optional and never block actions.

## Acceptance tests
- Empty idle chat shows welcome; after the first message it disappears.
- Research/Plan/Create fill the composer but do not send.
- Tools card toggles the existing shortcut area.
- Keyboard open does not obscure composer or create navigation overlap.
- Guest mode sees no owner-only cards or actions.
- Free-first cue is informational and consistent with actual routing state.
- Actual provider/model shown on responses and copied diagnostics.
- Assistant pinch zoom does not affect user bubbles or app chrome.
- All screens are navigable with TalkBack and large text.
- Phone screenshots and owner review required before GUI milestone acceptance.

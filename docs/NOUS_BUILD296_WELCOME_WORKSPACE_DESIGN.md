# Build296 GUI Design — Welcome Workspace and Signal Loom

## Purpose

Build296 gives NOUS two complementary GUI surfaces without replacing Chat as the primary interaction:
- Welcome Workspace appears only when Chat is empty and idle.
- Signal Loom Work Center is the owner workspace overview under Tasks.

## Welcome Workspace

- Retains the familiar “How can I help?” greeting and NOUS identity.
- Four cards: Research, Plan, Create and Tools.
- Research/Plan/Create only prefill the existing composer; the user still chooses when to send.
- Tools opens the existing shortcuts panel; it does not execute any tool.
- FREE-FIRST / OWNER CONTROLLED status cue.
- Compact local width below 360 dp stacks cards vertically; wider width uses two columns.
- Cards expose button role and descriptive accessibility labels.
- Existing empty-state policy still controls visibility; first user message dismisses the welcome panel.

## Signal Loom Work Center

- Available from the owner Tasks destination.
- Host supplies task, approval and note counts; actual provider/model attribution; routing mode; Free Only and privacy state; recent task checkpoints.
- Compact layout below 600 dp; wide overview/route composition at 600 dp and above.
- Quick access to Chat, Tasks, Research and Settings/Model Manager.
- Pending approvals route into the existing owner review screen; no approval is granted from the dashboard.
- Private-note summary reveals counts only; note content remains in the encrypted owner-only Tasks screen.
- A return action takes the owner from task history/approval review back to Work Center.
- Guest sessions never render owner-only Work Center state.

## Privacy language

The dashboard labels strict privacy as **ZDR REQUESTED**, not as a verified guarantee. The OpenRouter account/workspace must also be configured ZDR-only to exclude Safety Retention endpoints. NOUS cannot verify that account-level setting.

## Gesture and accessibility requirements

- Preserve assistant-response-only pinch zoom. Never apply the gesture scale to the entire LazyColumn, user messages, or app chrome.
- Keep single-finger scrolling, text selection and image-preview gestures intact.
- Support font scaling and screen readers.
- Cards have descriptive semantics and reachable touch targets.
- Avoid horizontal overflow on 320 dp compact devices and in split-screen.

## Acceptance checklist

- [ ] Chat starts on the existing empty welcome surface; no card auto-submits.
- [ ] First message removes the welcome surface.
- [ ] 320 dp: welcome cards stack vertically without horizontal overflow.
- [ ] 360/393 dp: two-column welcome cards remain readable.
- [ ] Work Center appears only in owner Tasks mode.
- [ ] Guest mode cannot see owner counts, approvals or notes.
- [ ] Work Center route labels reflect actual provider/model metadata, or say “Not reported yet.”
- [ ] Approval card only opens review; it never approves.
- [ ] Private note card only opens owner notes; it never reveals note body.
- [ ] ZDR language is request-level and clearly states account-level verification is unavailable.
- [ ] Assistant-only pinch zoom remains bounded and isolated.
- [ ] TalkBack order, large text and split-screen are usable.
- [ ] Full/Lite CI, lint, APK and phone acceptance pass.

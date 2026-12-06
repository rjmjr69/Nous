# Build295 Proposal — Signal Loom Adaptive Work Center

**Status:** Owner review required; no implementation authorization yet.  
**Reference design:** Figma Build279 Signal Loom Dark Theme / Owner Review, node 16:422 (Dark Phone Chat) and node 16:464 (Dark Expanded Work Center).

## Intent

Evolve the current Talk / Work / Research / Tools experience into a coherent, adaptive Signal Loom interface while preserving the familiar chat-first flow. The Work Center should show real work, evidence, progress and the next owner checkpoint—not fabricated activity or decorative metrics.

## Proposed phone experience

- Dark, high-contrast NOUS wordmark and compact presence indicator.
- Idle-only greeting and contextual shortcuts; greeting disappears as soon as a conversation begins.
- A concise workspace signal card reflecting actual state (quiet, working, waiting for approval, completed, blocked).
- Composer remains easy to reach, with attachment, voice and send actions.
- Four clear destinations: Talk, Work, Research and Tools.
- Work Center phone layout: active mission, mission thread, owner boundary, latest activity, next checkpoint, approvals and private notes.
- Keep response-only pinch zoom independent of the overall app font size.

## Proposed expanded experience

- Left navigation rail for Talk, Work Center, Research, Memory, Tools and owner controls.
- Central mission workspace with progress, next step, mission thread and evidence/decisions.
- Right context inspector with current checkpoint, evidence sources and owner boundary.
- On narrower widths, collapse the inspector into a drawer and keep the central mission content readable.

## Data and interaction rules

- Every status, progress value, activity item and evidence row must be backed by actual app state, CI results, tool output or saved task records.
- Never imply that a background task is running unless a real task is active.
- Approval queue and private notes are owner-only; guest mode must not render their contents.
- Adaptive shortcuts must explain why they appeared and offer an easy dismiss/undo control.
- The user retains control of layout density and appearance; adaptive behavior may rearrange, not silently change permissions.
- Free Only, strict privacy, owner approval and no-paid-fallback rules remain visible and enforced.
- Avoid remote analytics or sending private usage details to model providers for layout personalization.

## Acceptance criteria

1. Chat idle greeting appears only in an empty idle conversation and disappears after the first message.
2. Talk, Work, Research and Tools remain reachable on phone and tablet.
3. Work Center shows active tasks, approvals, saved notes, evidence and next checkpoint from real state.
4. Guest mode shows no owner approval content, saved-note content or owner diagnostics.
5. Large-screen layout uses a rail, central workspace and context inspector; phone layout is a readable single column.
6. Dynamic content is scrollable and accessible at system font sizes.
7. Response pinch zoom remains local to each assistant response; app chrome and user messages remain unchanged.
8. No new permission, paid route, external write or background execution is introduced by the UI.

## Implementation gate

The Figma frames are owner-review proposals. The file also contains an adjacent frame explicitly marked “Exploration Notes — not approved for implementation.” Do not implement those notes or begin Build295 visual redesign until the owner approves the Work Center direction and phone/expanded layout scope.


## Privacy and execution boundary note — 6 December 2026

The Build294 OpenRouter request policy sends `provider.zdr=true` and `data_collection=deny`, but OpenRouter documents that self-serve accounts may still permit Safety Retention endpoints unless the owner configures ZDR-only privacy / disables Safety Retention at account level or via a guardrail. The app cannot verify or change those settings. The proposed Work Center must distinguish request-level privacy filters from account-level retention settings and must never label the route as guaranteed zero-retention without owner verification.

The visual direction remains a proposal. Do not replace the current chat/Work Center UI until the owner explicitly approves the Signal Loom direction.

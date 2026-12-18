# NOUS GUI Redesign Delivery Plan
**Date:** 2026-12-17  
**Status:** Active implementation workstream  
**Owner acceptance:** A materially visible GUI redesign is required; icon-only or micro-polish changes are not acceptable.

## Delivery correction

The owner reports that Build380 looks effectively unchanged except for the assistant icon. This is accepted as a failed visual-delivery milestone. Build380's Aether Seed identity, finite entrance animation, smaller welcome mark and simplified header are minor polish; they do not complete the approved Adaptive Flow specification.

## Current source findings

The current `main` chat implementation still places several controls directly in the primary conversation flow:
- Phone shortcuts and system shortcuts can render as expanded chip groups.
- A separate routing-mode row remains above the composer.
- Slash-command suggestions add another horizontal chip row.
- Composer controls, attachment previews and shortcut expansion are managed inside a very large `MainActivity.kt` composable.
- The conversation uses a `LazyColumn` with message rendering and a separate busy row; route/diagnostic details are available in message actions.
- Compact navigation uses Chat, Tasks and More, while other destinations are preserved in the overflow menu.
- An adaptive context inspector may be displayed alongside the chat on wider windows.

This creates a clear opportunity: keep the conversation as the single dominant surface, move secondary actions into contextual/intentional surfaces, and unify composer states without removing functionality.

## Work breakdown

Master tracking issue: https://github.com/rjmjr69/Nous/issues/225

- Track A — Conversation and message surface: https://github.com/rjmjr69/Nous/issues/226
- Track B — Composer, voice and input states: https://github.com/rjmjr69/Nous/issues/227
- Track C — Navigation and adaptive screen flow: https://github.com/rjmjr69/Nous/issues/228
- Track D — Runtime motion, accessibility and visual QA: https://github.com/rjmjr69/Nous/issues/229

The tracks are independently reviewable and should be developed in parallel where ownership/collaboration is available. Integration must avoid conflicting edits to the oversized MainActivity composable; prefer extracted Compose components and narrow interfaces.

## Design constraints

- Preserve the Aether Flow / Quiet Core foundation: dark graphite canvas, restrained cyan/ice-blue with violet secondary accent, readable type, intentional whitespace and original NOUS visual identity.
- Chat is primary. No persistent suggestion tile grid, provider/model chips, diagnostic rows or redundant shortcuts on the idle screen.
- Keep Chat and Tasks directly reachable on compact phones; preserve Research, Explore, History, Tools and Settings.
- Contextual surfaces appear only when relevant and remain dismissible.
- Distinguish user, assistant, system, tool, approval and execution states without heavy repeated cards.
- Composer is a compact, single coherent surface with explicit focused, attachment, voice, sending, streaming-stop and error states.
- Motion is finite or runtime-bound. No decorative endless idle loops, fake progress, flashing or motion that obscures task state.
- Respect reduced motion, animator duration, TalkBack, 48dp touch targets, contrast and large font settings.
- Do not introduce new runtime permissions, paid services, API-key requirements, bundled model files or unnecessary dependencies as part of visual work.

## Acceptance gates

1. Before/after captures of the same real app screens at identical viewport sizes; changes must be materially visible.
2. Cover idle, active conversation with a long answer, composer + keyboard, attachment, voice listening, thinking/responding, owner approval/task progress, and navigation/More.
3. Validate compact phone, medium and expanded layouts; preserve back stack, drafts and scroll state.
4. Verify TalkBack labels/order, 48dp touch targets, large font, contrast, dark/light and reduced-motion behavior.
5. Full/Lite exact-head tests, lint, R8, APK assembly and size budgets; process-death/no-replay and docs/continuity gates.
6. Inspect APK source commit, package/version, sizes and SHA-256. Physical Galaxy S23 acceptance is separate and mandatory.
7. No merge or “complete” claim until owner acceptance and applicable review/integration gates pass.

## Branch and integration policy

A clean work branch `feature/gui-redesign-20261217` was created from current main SHA `6f70a8c2a7ccaeb24b012d4a715aa7434e0065fa`. The prior Build380 PR #210 is 8 commits behind main and divergent; do not treat its current head as the clean base for this GUI-only effort. Reconcile individual safe changes deliberately; do not merge the oversized branch wholesale or bypass review.

## Honesty rule

A source diff is not proof of a visual improvement. CI is not proof of visual quality. A design mock is not app implementation. Report each separately and only claim the evidence actually obtained.

## Added functional transparency requirement — 2026-12-17

The GUI redesign includes a trustworthy capability-discovery and conversation handoff path:

- A direct "What tools does NOUS possess?" request must be answered locally from the live app registries, not sent to public web search.
- Separate executable registered agent handlers from Android permission surfaces, optional provider/model functions, unimplemented features and planned integrations.
- Show the current execution gates (owner session, guest state, Android permission, account connection, capability grant and per-action approval) without claiming that a declared capability is enabled.
- Copy Conversation must preserve the answer plus source context actually passed to the model, requested/serving provider and model, request ID, route order and attempts, fallback reason, tool proposals, actual tool outcomes and token/cost data when present.
- Missing provenance must be labelled "not recorded"; never infer an agent, source or successful tool execution from a search result or model statement.
- Tool arguments are excluded from the copy trace by default; user data should not be copied into diagnostics unnecessarily.

The implementation is on the Build381 branch. The local inventory and clipboard trace are functional source changes, but their exact-head tests, screenshot review and physical Galaxy S23 acceptance remain mandatory.

## Screen-level implementation update — 2026-12-17

Implemented on the Build381 branch:
- Shared compact workspace header across non-chat destinations, aligned with Chat's hierarchy and reduced to one contextual overflow control.
- Tools & Utilities live registry panel with current owner/guest gate state, registered handler status, approval state, declared platform access surfaces and local shortcut count.
- Collapsible category navigation and denser tool rows; all existing shortcut callbacks remain available.
- Copy Conversation + Source Trace action is discoverable from Chat and workspace menus.
- 48dp primary touch targets for top bars and composer actions.
- Public source citation metadata from agent web-search/source-preview tool calls is added to the persisted copy trace, filtered to public data.

Still not complete:
- Navigation rail/drawer/bottom-bar visual QA and compact/expanded layout testing.
- Tasks, Research, Explore, History and Work Center detailed screen-by-screen visual polish.
- Voice/listening/thinking/responding/task-progress motion states.
- TalkBack order, contrast, 200% font scale, reduced motion and screen-reader verification.
- Real same-viewport screenshots and owner Galaxy S23 acceptance.

## 2026-12-18 chat-surface decluttering update

- Removed the persistent response-routing selector row from the main chat surface.
- Retained all four routing choices (Smart, Free Only, Fastest, Reasoning) inside the conversation overflow menu; the currently active choice is displayed as a disabled heading and selecting a mode preserves the existing state/persistence behavior.
- This reduces always-visible controls without deleting a capability or changing provider routing semantics.
- Still required: exact-head Full/Lite CI and APK size gates, process-death/no-replay, same-viewport screenshots, compact/expanded layout review, accessibility checks and physical Galaxy S23 owner acceptance.

## Build388 — composer and input-state refinement (2026-12-18)

**Branch:** `feature/gui-redesign-20261217`  
**Application version:** `1.10.334` / versionCode `388`  
**Implementation:** `63291a84ce9465b0d40aafb83a495b4b88df1ae4`, `fbbac391ea1318d3487786f427048a3f5871a795`  
**Test:** `2ace06a2827a29c30d0d0d25e07f248d6cf42f44`

The composer now has one state-aware trailing primary action:
- Empty draft: Voice input.
- Draft text or pending attachments: Send.
- Active response: Stop.

Voice input remains available from the same contextual attachments/tools menu while text is being drafted. Photos, files, voice and tools stay grouped in that one menu. Primary actions expose explicit TalkBack names. Added unit coverage for the empty, text-only, attachment-only and combined states.

This is a focused interaction refinement, not a complete visual acceptance milestone. No new dependencies or permissions were introduced. Existing NOUS identity remains unchanged; assistant-face selection is intentionally deferred to the owner. Exact-head CI, visual before/after captures, adaptive-size/accessibility checks and Galaxy S23 acceptance remain pending.

- Follow-up edge case: the contextual action menu remains available in guest chat while the composer is enabled, so Voice input is not accidentally hidden when Photos, Files and Tools are restricted. Added regression coverage for guest and disabled states.


## Build389 — conversation-bound asynchronous updates (2026-12-18)

The active conversation is now checked before applying streamed response text, progress, tool-outcome callbacks, and post-coordinator results. This prevents a delayed callback from a request started in conversation A from mutating conversation B after navigation. A pure policy helper and regression tests cover current, switched and blank conversation IDs. No model routing, permissions, storage schema, or paid/free behavior changed. Exact-head Full/Lite CI and process-death validation remain required.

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

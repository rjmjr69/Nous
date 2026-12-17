# NOUS Adaptive Flow — GUI Implementation Specification
**Date:** 2026-12-17  
**Owner approval:** Approved to implement by the project owner in the current conversation.  
**Status:** Active design and implementation plan; code milestone is incremental and must pass exact-head validation.

## Product thesis

NOUS should feel like a calm, capable intelligence interface, not a chatbot template or an Android settings dashboard. The interface should become more expressive only when the user's task needs it. The conversation is the primary surface; capabilities, sources, route traces and approvals are contextual layers.

## The visual concept: Quiet Core / Adaptive Flow / Quiet Signal

1. **Quiet Core:** deep graphite/blue-black canvas, restrained cool cyan with a secondary violet, readable typography, intentional whitespace, low-contrast surface separation and no decorative card grid.
2. **Adaptive Flow:** compact screens keep one conversation column and a pinned composer; medium/expanded windows reflow around the actual window size and show a supporting pane only when meaningful task/source/document context exists.
3. **Quiet Signal:** a distinctive NOUS orbital mark communicates identity and real operating state. The empty-chat entrance can have a one-shot signal sweep. Continuous motion is reserved for actual active states and ends when the underlying state ends.

## Screen and interaction model

### Empty / idle
- A centered, modest NOUS signal mark and “How can I help?”.
- No always-visible suggestion tiles, preset chip rows, provider/model chips or diagnostics.
- Composer is the obvious starting point; attachment and voice affordances remain reachable without competing primary buttons.
- The signal entrance is finite and settles; no idle animation loop.

### Active conversation
- Messages are content-first, not each wrapped in a heavy card.
- User messages are visually distinct but quiet; assistant content is readable at a bounded line width.
- Trust metadata remains truthful: configured route, requested model, actual model/provider only when upstream-reported, usage/cost when available, fallback reason when material.
- Verbose route order and attempt traces are collapsed by default and expanded per message.
- Errors, approvals, security and cost information remain visible and legible; never hide them behind personalization.

### Voice
- Listening state uses a low-amplitude waveform only while capture is active.
- Speaking state may reflect actual playback progress; it must stop when playback stops.
- Provide visible controls and text status; do not depend on color or animation alone.

### Task execution
- Present one concise current step in the conversation or a contextual pane.
- Show queued, working, waiting-for-owner, paused, completed, partial or failed only from real app-owned state.
- Progress percentages appear only when the runtime provides a defensible measurable total.
- Approval UI names the action, target, data, permissions and cost before owner confirmation.

### Navigation and discovery
- Keep Chat and Tasks directly discoverable on compact phones; secondary destinations remain reachable through one More/secondary surface.
- Preserve Research, Explore, History, Tools and Settings; do not remove destinations merely to simplify the bar.
- On expanded windows use a navigation rail; reveal a supporting pane only when useful.
- Back behavior, selected destination, scroll position, draft and disclosure state must remain coherent across navigation and resize.

## Motion specification

| Interaction | Target | Behavior |
|---|---:|---|
| Initial NOUS signal | 600–750ms | One-shot orbit/halo sweep, then static |
| Primary destination change | 160–220ms | Interruptible spring or restrained fade-through |
| Context disclosure | 180–240ms | Fade + vertical size transition |
| Touch acknowledgement | 80–160ms | Immediate visual response; never delay action |
| Active listening/speaking | Runtime-bound | Signal reflects real audio state and stops with it |

Use spring-based motion for gesture-driven changes; use short tweens for simple appearance/disappearance. Respect Android animator-duration settings and system reduced-motion preference. No flashing, strobing, parallax, endless idle particles or fake progress.

## Shape, color and typography

- Background target: approximately #080B12; raised surfaces #111827–#172033.
- Primary text near #F4F7FC; secondary text near #AAB5C8.
- Accent cyan/ice blue, secondary violet. Amber/red are semantic warning/error colors only.
- Moderate radii: 16–22dp for message/composer surfaces, 12–16dp for compact controls. Avoid extreme pill styling for every element.
- Maintain 8dp spacing rhythm, 48dp touch targets and readable message line length.
- Validate contrast, dynamic color interactions and dark/light modes before broad rollout.

## Human-factors evidence

- Curvature meta-analysis (61 studies, 106 independent samples): average preference effect Hedges' g = 0.39; moderated by task, stimulus, expertise and presentation time. DOI/source: https://pmc.ncbi.nlm.nih.gov/articles/PMC10091794/
- Eye-tracking button-radius study (2025): moderate corner radii were preferred; attention and subjective preference were not identical. https://www.mdpi.com/2571-5577/8/2/27
- Smartphone animation fluency study (2024): perceived fluency declined as click-response delay and loading-completion duration increased. https://doi.org/10.1016/j.ijhcs.2024.103257
- Mobile animation cognition/emotion study (2026): task-relevant dynamic stimuli captured attention faster; irrelevant motion could distract. https://doi.org/10.1080/10447318.2026.2630289
- NN/g animation guidance: use clear triggers, purposeful transformations, appropriate duration/easing and accessible motion. https://www.nngroup.com/articles/animation-duration/
- Android Compose animation guide: springs preserve velocity on interruption; draw-phase animation can reduce unnecessary recomposition/layout. https://developer.android.com/develop/ui/compose/animation/quick-guide
- WCAG 2.2: color must not be the sole visual signal; nonessential interaction animation should be disableable. https://www.w3.org/TR/WCAG22/ and https://www.w3.org/WAI/WCAG22/Understanding/animation-from-interactions

## Implementation sequence

1. **Milestone A — signal polish:** one-shot orbital NOUS mark on empty chat, no new dependency, honors Android animator setting. This is the first code slice.
2. **Milestone B — conversation surface:** reduce message chrome, consistent hierarchy, route/provenance disclosure and contextual controls.
3. **Milestone C — composer and navigation:** unify composer states; make primary navigation sparse while preserving every destination.
4. **Milestone D — state-aware motion:** wire listening, speaking, generation and task motion only to actual runtime states.
5. **Milestone E — adaptive windows:** compact/medium/expanded, keyboard-open, split-screen, fold/unfold and optional contextual pane.
6. **Milestone F — accessibility and device polish:** TalkBack, 48dp targets, font scale, contrast, reduced motion, frame time, idle battery and ARM64 acceptance.

## Release gates

- Exact branch SHA Full/Lite tests, lint, R8, APK assembly and size budget.
- Docs hygiene, continuity and process-death/no-replay checks applicable to touched paths.
- Inspect the exact artifact, package, version, size and SHA-256.
- Owner physically installs the exact ARM64 artifact and checks idle, chat, voice, task, navigation, keyboard, large font and reduced motion.
- Only call the GUI integrated after merge and exact-main validation. A mockup or branch artifact is not an integrated release.

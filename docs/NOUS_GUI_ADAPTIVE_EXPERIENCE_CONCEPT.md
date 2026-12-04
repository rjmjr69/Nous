# NOUS Adaptive Minimal GUI — Concept and Research Brief

**Status:** Design exploration only. Not approved for production implementation.  
**Owner direction (2026-12-04):** sleek/minimalist; contextual controls should appear naturally as NOUS learns stable owner habits; layout, shortcuts, theme and colors may adapt to owner preference and current task; explore expressive icon shapes and a subtle activity pulse.

## Product idea

NOUS should feel quiet when nothing is needed and immediately useful when a capability becomes relevant. Keep the primary chat uncluttered. Contextual actions may appear near the composer or current response when relevant (research, compare, summarize, save, schedule, create), while a persistent “More” affordance keeps every capability discoverable.

## Adaptive surfaces

- **Contextual action constellation:** show a small number of likely actions for the current task; allow expansion, pinning and dismissal.
- **Habit-aware shortcuts:** use repeated explicit use, recency and current task relevance. Do not hide core navigation or essential controls based only on a model prediction.
- **Adaptive density:** compact/comfortable modes; preserve owner-set text size, accessibility and touch targets.
- **Theme and color:** owner-selected palettes and optional task presets (focus, night, research, creative). Never silently override accessibility contrast or reduced-motion settings.
- **Expressive NOUS identity:** optional small glyph/face-like icon states for app state (attentive, working, waiting, uncertain, completed). A subtle pulse can represent processing/activity, not a physiological heartbeat or actual emotional state.
- **Mood appearance:** only an explicit owner-selected mood/theme. Never infer emotion, mental health or physical health from face, voice, typing, message sentiment or biometrics.

## Personalization rules

1. Begin with deterministic local preference counters and owner corrections; avoid opaque behavioral profiling.
2. Offer a suggestion with its rationale and a preview before materially changing layout or theme.
3. Let the owner accept, edit, defer, pin, hide, freeze, undo and restore defaults.
4. Explain “Why am I seeing this?” and expose the preference signals behind a suggestion.
5. Store only the minimum preference data locally; provide inspect/reset/export controls.
6. Do not repeatedly interrupt with feedback prompts; use lightweight, optional feedback.
7. Never adapt away the owner’s access to settings, diagnostics, free-only status, failures or approval requests.
8. An adaptive shortcut can suggest an action; executing it still passes through host authorization and the existing owner-approval boundary.

## Visual principles

- Minimalist surface, strong typography, generous whitespace, restrained color and subtle motion.
- Chat remains the default anchor; Task Center and Research are secondary work surfaces.
- Empty-state greeting only in an empty conversation; remove it after the first message.
- Pinch zoom affects response content only, not the whole app.
- Tips remain until dismissed or acted upon.
- Distinguish running, waiting, approval-required, paused, completed and failed tasks.
- Secondary actions can live in overflow, but important actions should remain discoverable.

## Accessibility baseline

- Minimum 48dp touch targets.
- Body text no smaller than 12sp and use scalable pixels.
- Text contrast at least 4.5:1; non-text/icon contrast at least 3:1.
- TalkBack semantics and textual descriptions for meaningful icons.
- Gestures must not be the only way to complete an action.
- Use compact bottom navigation on phones and adapt navigation for larger window sizes (e.g. navigation rail).
- Respect reduced-motion, system font scaling and accessibility color settings.

## Mockups

Editable Figma file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies

- Screen 01: Chat Home empty state, contextual shortcut pills and composer.
- Screen 02: Task Center with progress, exact approval review and activity.
- Screen 03: Research Workspace with evidence and source library.
- Shared light/dark tokens and exploration notes.

These are editable options, not approved production designs or Android code changes.

## Research

See `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md` for full-text research, methodology, evidence strength, counter-evidence and source-access notes.


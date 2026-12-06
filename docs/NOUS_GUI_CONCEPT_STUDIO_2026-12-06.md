# NOUS GUI Concept Studio — Original Direction Exploration
**Date:** December 6, 2026  
**Status:** Pre-design exploration only — no Android UI implementation authorized  
**Branch:** `feature/build269-penpot-hierarchy-inspection`

## Purpose
Create an original NOUS visual language rather than selecting a generic template or copying another assistant. The three directions below are explorations, not claims of unprecedented interaction design. The distinctive value should come from NOUS's own composition, visual metaphor, task model, provenance and interaction rules.

## Three directions to compare

### A — Signal Loom (recommended first prototype)
**Metaphor:** A calm intelligence instrument panel in which work, context and provider activity are visible as a woven signal.

- Palette: ink/graphite `#10151B`, warm paper-white, ion-cyan and acid-lime used sparingly, a tiny copper/orange exception accent.
- Visual grammar: fine flowing filaments, contour-line topography, small signal nodes, hairline separators, editorial typography and generous negative space.
- Navigation: a narrow Signal Spine with original glyphs for Talk, Work, Memory and Tools; not a copied bottom-tab bar.
- Home: “What should we move forward?” with small activity traces, not a grid of rounded cards.
- Conversation: readable editorial transcript blocks and a fine vertical timeline; no chat bubbles. Route provenance appears below the answer: provider, exact model ID, selected routing mode, route order and why this route was selected.
- Work: a mission thread of linked task nodes; each step has status and evidence. Owner approval is an explicit checkpoint, not a decorative badge.
- Signature: the signal line changes meaningfully with actual app state (idle, active response, task running, approval waiting), while never becoming visual noise.

**Strengths:** Distinct identity, calm and legible, connects assistant activity with real execution.  
**Risks:** Motion and linework must remain subtle; never make decoration compete with content.

### B — Field Station
**Metaphor:** A personal workshop / field instrument for getting things done.

- Palette: warm mineral paper, charcoal, muted teal, brass/amber.
- Visual grammar: measured grid, tactile controls, compact status readouts, tabular alignment, subtle technical annotations.
- Home: a single workbench with current focus, pinned actions and a command surface.
- Conversation: clean reading surface with inline citations and compact route metadata.
- Work: task board rendered as a sequence of work orders, evidence, checkpoints and approval gates.

**Strengths:** Functional, grounded, excellent for power users and task execution.  
**Risks:** Can drift toward a generic productivity dashboard if the workbench metaphor is over-literal.

### C — Constellation
**Metaphor:** A personal capability map: tools, memories, projects and people are related nodes in a navigable system.

- Palette: deep blue-black, fog white, quiet violet, cyan and a small warm highlight.
- Visual grammar: orbital arcs, linked nodes, spatial clusters and deliberate focus transitions.
- Home: one central intent with a few relevant capability or project nodes.
- Conversation: a stable linear reading column; spatial decoration stays peripheral.
- Work: a path through connected capabilities and evidence nodes, with owner approval visibly distinct.

**Strengths:** Strong identity for a universal assistant; communicates modularity and relationships.  
**Risks:** Spatial UI can be harder to scan, navigate one-handed and adapt to small screens; use it as a secondary overview, not the core chat surface.

## Comparative decision
| Criterion | Signal Loom | Field Station | Constellation |
|---|---|---|---|
| Original visual identity | High | Medium-high | High |
| Everyday readability | High | High | Medium |
| Task-execution clarity | High | Very high | Medium |
| Risk of looking template-like | Low | Medium | Low |
| Small-screen practicality | High | High | Medium |
| Motion / visual complexity risk | Medium | Low | High |

**Recommendation:** Prototype Signal Loom first, borrow Field Station's disciplined task/evidence presentation, and reserve Constellation for a future optional capability-map view. Do not lock the choice until the owner has reviewed visual examples.

## Screen-level requirements to preserve
1. The welcome/“How can I help?” treatment appears only in a genuinely empty idle conversation and disappears once conversation starts.
2. Pinch zoom applies only to the response-reading surface, never the whole application.
3. Route transparency must show actual runtime values—not inferred labels—including provider, exact model ID, routing mode, selected route and eligible route order.
4. Provide a copy-diagnostics action that copies a safe, redacted diagnostic bundle.
5. Free-first routing remains the default; paid provider use requires explicit owner authorization.
6. Work/task execution shows evidence, provenance, bounded progress and owner approval checkpoints.
7. Tool access remains owner-controlled, least-privilege and scoped to the specific action.
8. Keep the application lightweight: avoid heavy decorative assets, continuous animation, unnecessary background polling and redundant screens.

## Interaction and accessibility principles
- Use Android window-size classes and reflow/reveal/reposition content across compact, medium and expanded windows; do not simply stretch the phone layout.
- Keep interactive targets at least 48dp, preserve clear labels and contrast, support keyboard/focus navigation where relevant, and respect reduced-motion settings.
- Motion should explain state transitions and relationships; never animate continuously merely for atmosphere.
- Keep the reading column comfortable and avoid excessively long line lengths on expanded screens.
- Use a restrained design token system for color, type, spacing, shape, elevation and motion so future implementation stays coherent.

## Research anchors
- Android adaptive layouts and window-size classes: https://developer.android.com/develop/ui/compose/layouts/adaptive
- Android accessibility guidance: https://developer.android.com/guide/topics/ui/accessibility
- Material 3 Expressive guidance: https://m3.material.io/
- Penpot official MCP documentation: https://help.penpot.dev/mcp/

## Explicit implementation boundary
This document is design theory and review material only. No Compose code, production theme, navigation rewrite, asset replacement or permanent UI change is authorized by this document. The next step is owner review of the visual concept board, then a disposable/prototype-only design file. Implementation requires a separate explicit decision.


## Living Interface — owner-directed adaptation (new owner requirement, December 6)

The interface should feel alive because it responds intelligently to the owner's context and habits, while remaining a predictable tool. It does not have autonomy over its own product design or the owner's workspace.

### Adaptation layers
1. **Environment adaptation:** react to actual available app-window size, orientation, fold posture and input mode. Keep task/navigation state continuous through reflow.
2. **Situation modes:** offer context profiles such as Focus/Reading, Voice/On-the-go and Deep Work. Activate automatically only from reliable, low-risk context signals; otherwise suggest the mode. Never assume a safety-critical situation from weak signals.
3. **Personal layout:** allow the owner to reorder, move, hide, pin, or remove controls from a layout. Distinguish hiding/removing from deleting a feature. Feature deletion requires an explicit owner confirmation, impact explanation, and recovery path where possible.
4. **Preference learning:** observe only non-sensitive interaction patterns needed to improve the UI. Present explanations such as “You often open Work first” as suggestions, not conclusions. Owner can accept, dismiss, disable a specific learning, pause learning or reset it.
5. **Contextual controls:** reveal the relevant controls for the current task while keeping core navigation stable. Never hide critical security, account, privacy, paid-use or permission controls.
6. **Motion as state:** signal filaments respond to actual states (idle, generating, researching, awaiting owner approval, offline/degraded). Provide reduced-motion/static alternatives; no perpetual animation.

### Owner control / safety contract
- No silent permanent deletion, no silent navigation takeover and no irreversible layout changes.
- Every AI-proposed change is previewable; apply only after explicit acceptance.
- Provide Undo and Restore Defaults; retain an accessible route to customization/settings.
- Distinguish “Move”, “Hide”, “Remove from this layout” and “Delete feature”.
- Preserve core navigation, security and owner-approval controls.
- Never infer or store sensitive traits for layout personalization.
- Learning can be paused, scoped, reviewed and reset by the owner.
- Layout adaptation must never authorize an agent/tool action or change provider spending permissions.

### Proposed architecture (design-stage only)
- `AdaptiveContextSnapshot`: window size class, posture, input mode, active app task, optional explicit owner-selected situation mode.
- `OwnerLayoutProfile`: ordered destinations, pinned actions, hidden controls, per-context overrides, version and timestamp.
- `AdaptationSuggestion`: proposed diff, reason, confidence, affected controls, reversible action and expiry.
- `AdaptationPolicy`: immutable protected controls, confirmation requirements, allowed low-risk auto-reflow and reduced-motion preference.
- `LayoutChangeJournal`: undo/redo and restore-defaults history; no silent writes.
- Keep the inference engine local-first and deterministic where possible. Avoid background tracking and remote profiling.

This is a pre-design architecture proposal only. No production UI or personalization code is authorized yet.


## Signal Loom prototype milestone — December 6, 2026

The first dark-theme prototype screens have been added to the existing Figma file for owner review:
- Phone idle chat, 390×844, node `16:422`.
- Expanded Work Center, 1440×960, node `16:464`.

The screens use a dedicated dark token collection, reusable navigation/presence/shortcut components, a restrained graphite/cyan/lime palette, and Google Sans Flex. The phone idle screen keeps the greeting in the empty state. The Work Center exposes task progress, evidence, owner controls and Free Only status. The active-conversation state remains a follow-up, and route metadata is deliberately labeled as not reported rather than inventing a provider/model. These Figma edits do not authorize production Compose changes.

[Figma prototype](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP)

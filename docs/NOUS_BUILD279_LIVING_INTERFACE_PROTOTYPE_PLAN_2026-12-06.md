# Build279 — Living Interface prototype workstream

**Target:** design/prototype milestone; no Android version bump until implementation is approved.  
**Base:** Build276 commit 9680a08df1cf38c78c8a78a424457d5a9bf858e2  
**Status:** Figma prototype in progress; owner review pending; no production UI mutation.

## Direction
Prototype Signal Loom as the primary visual language, borrowing Field Station's task/evidence discipline and reserving Constellation for an optional capability map.

## Prototype screens
1. Phone portrait: calm chat-first screen, empty-state greeting only before first message, response reading surface, composer and compact navigation. **Dark idle-chat frame created** in Figma (node `16:422`); active-conversation state remains next.
2. Phone landscape/split-screen: reflowed conversation and contextual inspector without losing task state.
3. Expanded workspace: persistent Signal Spine, conversation column and read-only context inspector. **Dark expanded Work Center frame created** in Figma (node `16:464`).
4. Work Center: mission thread, linked task nodes, evidence/provenance, progress and owner checkpoints.
5. Owner Approval Review: sample-only card with exact action, destination, data preview, risk, cost, expiry and explicit approve/cancel controls.
6. Adaptive layout editor: move, pin, hide, remove from this layout, restore defaults and preview/undo.
7. Capability constellation: optional secondary map view, not a replacement for linear chat/navigation.

## Visual and interaction rules
- Graphite/ink base, warm paper-white text, ion-cyan signal accents and restrained lime; exception accent only for meaningful warnings.
- Fine linework and signal filaments reflect actual states; no continuous decorative animation.
- Keep chat readable and one-handed on phones; preserve 48dp targets, keyboard/focus navigation, contrast and reduced-motion behavior.
- Pinch zoom applies only to the response-reading surface.
- Actual serving provider/model must be distinct from selected primary provider/model.
- Critical security, privacy, account, permission and payment controls cannot be hidden by adaptive reflow.
- Adaptation is previewable, reversible and owner-controlled. Layout changes never alter authorization or provider-spending policy.

## Deliverables
- Editable Figma frames for each form factor and state. Current file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP
- A component inventory and Compose mapping using dependencies already in the app.
- A token sheet for color/type/spacing/shape/motion. A separate `NOUS Signal Loom Dark Tokens` collection was added; existing Light-mode frames and token collections were preserved.
- Accessibility and responsive-state review.
- Owner review before any production UI branch changes.

## Constraints
No new runtime dependency, remote profiling, sensitive-trait inference, silent permanent deletion, production navigation rewrite or release signing.


## Prototype milestone — December 6, 2026

The Figma file now contains an editable dark Signal Loom phone idle-chat screen and an expanded dark Work Center. The visual system uses graphite surfaces, Google Sans Flex typography, cyan state signals, restrained lime completion cues, and a dedicated dark token collection. Shared shortcut, presence, mobile-navigation and rail-navigation components were created. The idle screen keeps the welcome treatment in the empty state; the active-conversation phone state has not yet been added. The expanded Work Center makes mission progress, evidence, owner controls and Free Only policy visible without turning the phone chat into a dashboard.

- [Dark phone idle frame](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP?node-id=16-422)
- [Dark expanded Work Center](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP?node-id=16-464)

These are prototype-only Figma changes. No Compose production UI, navigation rewrite, runtime dependency, permission change or provider policy change was made.

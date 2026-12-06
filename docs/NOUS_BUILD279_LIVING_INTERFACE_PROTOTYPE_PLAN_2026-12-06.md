# Build279 — Living Interface prototype workstream

**Target:** design/prototype milestone; no Android version bump until implementation is approved.  
**Base:** Build276 commit 9680a08df1cf38c78c8a78a424457d5a9bf858e2  
**Status:** Isolated design track; no production UI mutation.

## Direction
Prototype Signal Loom as the primary visual language, borrowing Field Station's task/evidence discipline and reserving Constellation for an optional capability map.

## Prototype screens
1. Phone portrait: calm chat-first screen, empty-state greeting only before first message, response reading surface, composer and compact navigation.
2. Phone landscape/split-screen: reflowed conversation and contextual inspector without losing task state.
3. Expanded workspace: persistent Signal Spine, conversation column and read-only context inspector.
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
- Editable Figma frames for each form factor and state.
- A component inventory and Compose mapping using dependencies already in the app.
- A token sheet for color/type/spacing/shape/motion.
- Accessibility and responsive-state review.
- Owner review before any production UI branch changes.

## Constraints
No new runtime dependency, remote profiling, sensitive-trait inference, silent permanent deletion, production navigation rewrite or release signing.

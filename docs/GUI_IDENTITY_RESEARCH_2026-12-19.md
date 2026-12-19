# NOUS assistant identity and motion research — 2026-12-19

## Executive recommendation

Use a purpose-built, non-anthropomorphic geometric identity for NOUS. Keep it visually stable while idle; use only short, restrained, truthful state transitions while an actual task is running. Do not make an always-looping animation the identity. Provide a static or subtle-fade reduced-motion equivalent. Preserve the dark, minimal Aether Flow / Quiet Core direction and test the chosen mark with users rather than assuming the literature proves one exact shape.

## Evidence and limits

### Peer-reviewed avatar evidence

A 2025 network meta-analysis, *Impact of virtual avatar appearance realism on perceptual interaction experience*, reports that the relationship between avatar realism and perceived experience is not linear or universal. Higher realism can improve attractiveness/trust in some comparisons, while low realism can be preferred in flat/non-VR contexts and medium realism may be associated with greater eeriness. This supports avoiding an accidental, incomplete human likeness; it does not prove that abstract geometry is always preferred.

Source: https://pmc.ncbi.nlm.nih.gov/articles/PMC12709275/

### Attention and gaze

A 2026 HCI conference contribution, *Avatar Gaze Guides Attention and Performance During Interface Interaction*, reports that avatar gaze can guide attention and task performance in interface interaction. Applying this to NOUS is an inference: if the mark is ever used to guide attention, it should orient briefly toward a real task target and stop once the user acknowledges it. It should not wander or pulse in idle state.

Source: https://abdn.elsevierpure.com/en/publications/avatar-gaze-guides-attention-and-performance-during-interface-int/

### Accessibility and status truthfulness

- WCAG 2.2 guidance on animation from interactions supports allowing non-essential interaction-triggered motion to be disabled.
- WCAG status-message guidance requires important status changes to be programmatically determinable without moving focus.
- WCAG flashing guidance warns against content exceeding the three-flashes-per-second threshold.
- WCAG contrast guidance establishes 4.5:1 for normal text and 3:1 for large text, with applicable exceptions.
- Android Compose semantics expose state descriptions, live regions, roles and progress ranges. A decorative mark should not duplicate announcements when adjacent text already communicates the state.
- A progress indicator must represent actual reported progress; use an indeterminate status when no numeric progress exists.

Sources:
- https://www.w3.org/WAI/WCAG22/Understanding/animation-from-interactions.html
- https://www.w3.org/WAI/WCAG22/Understanding/status-messages.html
- https://www.w3.org/WAI/WCAG22/Understanding/three-flashes-or-below-threshold.html
- https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html
- https://developer.android.com/develop/ui/compose/accessibility/semantics
- https://m3.material.io/components/loading-indicator/accessibility

## Low-power motion policy

1. Idle: no infinite animation. Draw the mark once and leave it stable.
2. Active task: animate only while a real operation is active and the UI is visible; stop on completion, failure, cancellation or loss of visibility.
3. Prefer one small opacity/color/shape transition over concurrent rotation, scale, blur, particles and glow.
4. Reduced motion: replace continuous movement, parallax and morphing with a static state cue or subtle fade.
5. Never show a fake percentage, timer-driven progress bar or animation that implies work the backend has not reported.

Android power guidance explicitly recommends minimizing elaborate and long-running animations (the cited page is Wear OS-specific, so apply it conservatively to phones):
https://developer.android.com/training/wearables/apps/power

## Compose implementation guidance

- Keep frequently changing animated values out of composition when possible. Use draw-phase reads such as `drawBehind` / `drawWithContent` or lambda-based modifiers so a drawing-only update need not rebuild the composition tree.
- Cache expensive paths, brushes and other drawing objects with `remember` or `drawWithCache`, keyed by their true inputs.
- Use `derivedStateOf` / `computedStateOf` only where they reduce meaningful recomposition; do not add abstractions without a measured need.
- Use `graphicsLayer` for appropriate transforms, but profile actual GPU and battery behavior; a graphics layer is not a zero-cost guarantee.
- Prefer Compose Canvas and built-in animation APIs before adding a third-party animation dependency for a few geometric primitives.
- Profile frame time and power on representative hardware. Android documents a 16 ms frame target at 60 fps and tools such as Perfetto, Profile GPU Rendering and Battery Historian.

Sources:
- https://developer.android.com/develop/ui/compose/performance/bestpractices
- https://developer.android.com/develop/ui/compose/graphics/draw/modifiers
- https://developer.android.com/develop/ui/compose/animation/quick-guide
- https://developer.android.com/topic/performance/issues/render
- https://developer.android.com/topic/performance/power/battery-historian

## Recommended NOUS state model

| State | Visual behavior | Accessible status |
|---|---|---|
| Ready | Static mark | Ready |
| Working, indeterminate | One restrained cue only while actual work runs | Working: [operation] |
| Working, determinate | Show progress only from a real measured value | [operation], [current] of [range] |
| Success / error | Finite transition, then settle | Saved / Could not connect |
| Reduced motion | Static cue or subtle fade | Same truthful status |

## Design direction for concept evaluation

Evaluate four original geometric directions as distinct, self-authored designs:
- Prism Core: a compact faceted center / refractive planes.
- Aether Aperture: an asymmetric aperture / nested opening.
- Signal Weave: a small set of interlocking signal paths.
- Quiet Monolith: a single strong, minimal silhouette.

These are concept labels, not research findings. Compare each at app-icon size, chat-header size and status-indicator size; in dark and light themes; in static and active states; with reduced motion; and with accessibility contrast/semantics. Keep source sketches and vector provenance. Do not copy an existing assistant, film prop, mascot or product mark. Obtain separate trademark review before commercial brand use.

## Specialist execution record

- Research specialist: Firecrawl research task `01a28b9f-fe4f-77ab-9cd4-03a87966793d`, completed 2026-12-19; structured findings separated evidence, design guidance, confidence and limitations.
- GUI specialist: MagicPath concept prototype `NOUS Adaptive Interface — Concept Lab`, project `479465882926596096`; component `479468880574693376`, revision `484827252207529984`. The prototype is a web concept only, not Android Compose source and not included in any APK.
- Lead disposition: use research as implementation constraints; visually inspect and compare the four concepts; accept only after Compose port, accessibility review, performance profiling and owner device acceptance.

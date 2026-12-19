# NOUS Assistant Identity, Motion and Accessibility Research

**Research agent:** Firecrawl research agent (completed 2026-12-19)  
**Purpose:** Evidence-informed direction for the original NOUS assistant mark and its Android Compose implementation.  
**Scope:** Avatar perception, attention guidance, reduced motion, accessible status/progress, Compose rendering performance and low-power behavior.  
**Disposition:** Accepted as design guidance; not a substitute for user testing, device profiling, or implementation review.

## Executive recommendation

Use a small, original geometric mark that is static at rest and animates only when a real system state is active. Motion should communicate truthful state—not simulate activity or imply progress. Provide a reduced-motion path that removes non-essential movement while retaining the same meaning through a static shape/color cue and accessible text.

This supports NOUS's minimal, non-anthropomorphic visual direction. The research does not establish one objectively best shape; the final mark should be selected through comparison and usability testing.

## Evidence and implications

### Peer-reviewed avatar evidence

A 2025 network meta-analysis included 13 studies and 2,343 participants. It found that high visual-avatar realism was rated more attractive and trustworthy than medium or low realism, while medium realism produced the strongest eeriness. The review also notes context and presentation-medium effects, with low realism sometimes preferred in flat-media contexts. Limitations include reliance on subjective ratings, limited population representation, and sparse research specifically about AI assistants.

**NOUS implication:** Avoid the assumption that an assistant must look human to feel approachable. A deliberately abstract geometric identity is preferable to an incomplete human-like face or mascot. Treat this as a design hypothesis to validate, not a universal empirical law.

Source: https://pmc.ncbi.nlm.nih.gov/articles/PMC12709275/

### Attention guidance

A 2026 BCS HCI conference study reported that avatar gaze aligned with a target improved target-selection response time. This is conference research, not a systematic review, and it studied gaze rather than geometric assistant marks.

**NOUS implication:** Borrow the attention-guiding principle without adding eyes: a small local highlight, directional wedge, or brief orientation cue may point toward a real notification or active target. Stop when the target is acknowledged. Do not have the mark wander or pulse while idle.

Source: https://abdn.elsevierpure.com/en/publications/avatar-gaze-guides-attention-and-performance-during-interface-int/

## Accessibility and truthful state

- W3C WCAG 2.2 SC 2.3.3 describes the ability to disable non-essential animation triggered by interaction (Level AAA). Material guidance recommends subtle fades rather than intense slide/scale transitions when reduced animation is enabled, and disabling decorative parallax and shape morphing.
- Avoid flashing or rapid bright/dark alternation; WCAG 2.2 SC 2.3.1 addresses content that flashes more than three times per second or exceeds defined thresholds.
- Maintain text contrast: WCAG 2.2 SC 1.4.3 requires 4.5:1 for normal text and 3:1 for large text.
- Status messages such as waiting, progress, success and error should be programmatically determinable without taking focus (WCAG 2.2 SC 4.1.3).
- Compose semantics can communicate `contentDescription`, `role`, `stateDescription`, `liveRegion`, and `progressBarRangeInfo`. Avoid duplicate announcements when visible status text already conveys the same information.
- Use a determinate progress indicator only when the system has a real current value and range. For indeterminate work, announce the operation (for example, “Working: connecting”) without inventing a percentage.

Sources:
- https://www.w3.org/WAI/WCAG22/Understanding/animation-from-interactions.html
- https://www.w3.org/WAI/WCAG22/Understanding/status-messages.html
- https://www.w3.org/WAI/WCAG22/Understanding/three-flashes-or-below-threshold.html
- https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html
- https://m3.material.io/styles/motion/transitions/applying-transitions
- https://developer.android.com/develop/ui/compose/accessibility/semantics

## Low-power animation rules

1. **Idle:** static mark; no infinite loop.
2. **Active:** at most one restrained cue, only while a real operation is active and the UI is visible.
3. **Completion/failure/cancel:** finite transition, then return to a static mark.
4. **Reduced motion:** suppress continuous motion, parallax, morphing, and large translation/scale; use an immediate state change or subtle fade.
5. **No fake progress:** never animate a percentage or filling bar from a timer when the backend has not supplied progress.
6. **No flashing:** no strobe, rapid contrast alternation, or blinking high-intensity glow.
7. **Measure:** profile frame time and power on representative Android devices; do not claim battery savings merely because an API is used.

Android power guidance cited here is Wear OS-specific and is applied conservatively as a design principle for phone UI, not as a phone-specific measured result.

Sources:
- https://developer.android.com/training/wearables/apps/power
- https://developer.android.com/topic/performance/issues/render
- https://developer.android.com/topic/performance/power/battery-historian

## Compose implementation guidance

- Prefer Compose Canvas/draw modifiers and built-in animation APIs before adding a third-party animation dependency.
- Read frequently changing draw-only values inside `drawBehind` / `drawWithContent` where possible, rather than feeding them through a frequently recomposed composable tree.
- Use lambda-based layout modifiers or `graphicsLayer` for transforms when appropriate.
- Use `remember` / `drawWithCache` for paths, brushes, shaders, and other expensive drawing objects; key caches with all inputs that should invalidate them.
- Use `derivedStateOf` or computed state to reduce recomposition when rapidly changing inputs only need to produce a coarse UI state.
- Treat `graphicsLayer` as an optimization tool, not a guarantee of zero GPU or battery cost. Validate overdraw, frame timing and power on-device.
- If an animated component communicates state, pair it with Compose semantics and an accessible status description.

Sources:
- https://developer.android.com/develop/ui/compose/performance/bestpractices
- https://developer.android.com/develop/ui/compose/graphics/draw/modifiers
- https://developer.android.com/develop/ui/compose/animation/quick-guide
- https://developer.android.com/develop/ui/compose/accessibility/semantics

## Suggested state model for the NOUS mark

| State | Visual behavior | Accessible text |
|---|---|---|
| Ready / idle | Static geometric mark | “Ready” |
| Working, indeterminate | One restrained cue while real work is active | “Working: [operation]” |
| Working, determinate | Actual progress only when the backend reports a value/range | “[operation], [current] of [range]” |
| Success | Brief finite transition, then static | “Completed” / specific result |
| Error | Static error state; no flashing | Specific failure and recovery |
| Reduced motion | Static cue or subtle fade; same semantic state | Same status text |

## Originality and provenance

Create the identity independently. Preserve sketches, vector sources, design decisions, and provenance. Avoid tracing or closely imitating existing product mascots. If the mark becomes a commercial brand asset, conduct a separate trademark review.

General source: https://www.copyright.gov/engage/visual-artists/

## Acceptance criteria for the Android GUI port

- Four distinct original geometric concepts remain available for comparison before selecting the final mark.
- No face, eyes, mouth, or mascot-like expression is introduced unless the owner explicitly chooses that direction.
- Idle state is still; motion is tied to actual work and stops on completion, error, cancellation, or loss of visibility.
- Reduced-motion behavior is implemented and manually verified.
- Status and progress are exposed through Compose semantics without duplicate announcements.
- No fake determinate progress, flashing, or low-contrast glow-only state.
- No new animation dependency unless a measured need justifies its APK and maintenance cost.
- Profile frame timing and power on representative devices before making performance claims.
- Keep the GUI minimal and chat-first; the mark must not add persistent dashboard clutter.

## Confidence and limitations

- Accessibility standards and Android Compose implementation guidance: **high confidence**.
- Recommendation for an original abstract mark over a partially human-like assistant: **moderate confidence**, supported by the avatar realism meta-analysis but not tested specifically for NOUS.
- Geometric target-orientation cue as an alternative to gaze: **moderate confidence**, an inference from a conference study.
- Exact shape, color, animation duration, and user preference: **not established by the cited evidence**; validate through owner comparison and usability testing.


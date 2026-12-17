# NOUS GUI Research and Product Direction

**Research date:** 2026-12-12 UTC  
**Status:** product direction and acceptance criteria; not a claim that the design is implemented.  
**Owner feedback:** the current interface is too crowded, offers too many visible choices, and feels too busy. The target is a sleek, calm, minimal, modern conversation experience that reveals capability only when it is relevant.

## Research conclusion

Do not invent another dashboard or copy a competitor's interface. Reuse familiar Android navigation and adaptive-layout conventions, then express NOUS through its own typography, motion restraint, color, assistant identity, and contextual behavior.

Google's current Android guidance recommends familiar navigation/layout pairings, puts infrequent actions in overflow menus, limits the highest-priority floating action to one at a time, and changes bottom navigation to a rail on larger windows. Adaptive-app guidance says to base decisions on the current app-window size, not device model or physical screen size; replace or reveal layout components instead of simply stretching them; and use multi-pane layouts only when they add useful context.

## Product decisions

### Compact phone — default experience

- One quiet conversation surface. The conversation is the product, not a launch dashboard.
- A small NOUS identity/header and one unobtrusive overflow affordance.
- One persistent composer with a single obvious send/voice interaction appropriate to current state.
- Chat and Tasks remain the only always-visible destinations, subject to usability testing. Research, Tools, History, Explore, Work Center, settings, and specialist actions remain discoverable through one secondary entry point or contextual affordances.
- No permanent capability-card grid, no row of provider/model/routing chips, no duplicate action bars, no permanent diagnostics panels, no multiple competing primary buttons.
- Reveal attachments, image creation, research controls, tools, routing detail, and task controls only when requested or when the active task needs them.
- Do not hide safety-critical approval, cost, provenance, failure, or security information behind personalization.

### Medium and expanded windows

- Adapt from actual app-window width/height classes, including split-screen, fold/unfold and resizable windows.
- Prefer a navigation rail over a phone bottom bar when the window class and ergonomics warrant it.
- Keep the main conversation width readable; do not stretch messages across a tablet/desktop width.
- Use a supporting pane only when there is meaningful active context (task steps, source list, document preview, tool result). Do not reserve an empty permanent pane.
- Preserve conversation, scroll position, composer draft, selection and task state across resizing.
- Support keyboard, mouse/trackpad, stylus, TalkBack and font scaling.

### Visual language

- Retain the established dark, restrained, premium direction: charcoal surfaces, high legibility, one restrained accent, clear hierarchy, purposeful whitespace.
- Use motion sparingly; honor system reduced-motion.
- Use semantic labels and icons; never rely on color alone.
- Maintain at least 48dp primary touch targets and readable text/contrast.
- Avoid decorative AI activity or fake progress. Activity indicators must map to real app-owned runtime state.

## Existing implementation and current integration candidate

The integrated application baseline is Build378 / version 1.10.324 / versionCode 378. The active GUI candidate is PR #203, branch `ui/message-metadata-progressive-disclosure-20261215`, current head `e465e2a9f891b7c57738e41dd5f8bcef9773afa2`. It is **branch-only** and is not included in the Build378 APKs.

The PR progressively discloses verbose route-planning and attempt traces while retaining safety- and trust-relevant execution metadata in the conversation. Provider provenance must distinguish:
- requested model;
- actual model reported by the upstream response;
- actual upstream serving provider reported by the response;
- configured route/provider used by NOUS.

Never infer the upstream serving provider from the configured route. When the upstream response omits provider identity, display “not reported” and show the configured provider separately. Do not silently present “OpenRouter” as the actual serving provider when the response did not identify it.

Previous Full/Lite, process-death, docs and continuity checks passed on ancestor `cda7393b91b2accd6f5862ea2e97bce9ef326349`; current head `72ffe74...` has no matching exact-head workflow evidence and must be revalidated. All nine PR #203 inline review threads are resolved, but the latest review submission is COMMENTED on an older commit and no approval is recorded; request fresh review on the current head. The current branch is behind main and has dirty mergeability; reconcile before integration.

Acceptance for the candidate:
- Main chat remains the primary screen; secondary controls are contextual and progressively disclosed.
- Provider/model provenance, cost, usage, failure and security details remain truthful and legible.
- Route plan and per-attempt traces can be expanded without crowding normal messages.
- Accessibility labels/state descriptions, TalkBack order, 48dp touch targets, font scaling and reduced motion work.
- Composer draft, scroll position, selected message and disclosure state survive rotation/resizing/process recreation where intended.
- Compact, medium and expanded app-window classes work, including split-screen and keyboard-open behavior.
- No decorative animation or fake progress; animation follows real state and honors reduced motion.
- Full/Lite tests, lint, R8, APK size budgets, process-death/no-replay, docs hygiene and continuity pass on the exact current head.
- Physical ARM64 owner-device acceptance is recorded separately before release.

Do not add a second navigation framework or large dependency merely to reproduce these patterns. Measure the existing adaptive implementation first. The Lite APK ceiling remains 29,360,128 bytes; report Full/Lite size deltas for any dependency or UI library change.
## Implementation acceptance checklist

- [ ] Owner confirms the direction and the active-chat screen is visibly different from the previously rejected Build376 delivery.
- [ ] Active-chat header, composer, transcript, navigation and overflow are checked in the real selected Chat path.
- [ ] No persistent capability dashboard/card grid or crowded preset-chip row.
- [ ] Chat and Tasks are clear; specialist features remain reachable and correctly selected through More.
- [ ] Compact, medium, expanded, landscape, keyboard-open, split-screen and foldable resizing tested.
- [ ] Supporting panes appear only when useful and collapse cleanly.
- [ ] TalkBack, 48dp targets, font scaling, contrast and reduced-motion behavior checked.
- [ ] Conversation and composer state survive resizing/navigation.
- [ ] Exact-head branch CI passes; after merge, mainline CI and artifact verification pass.
- [ ] Owner physically installs and accepts the exact mainline APK before device acceptance is claimed.

## Official research references

- Android adaptive do's and don'ts: https://developer.android.com/develop/adaptive-apps/guides/adaptive-dos-and-donts
- Android adaptive app fundamentals: https://developer.android.com/develop/adaptive-apps/guides/get-started-with-adaptive-apps
- Android window size classes: https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- Android mobile layout and navigation patterns: https://developer.android.com/design/ui/mobile/guides/layout-and-content/layout-and-nav-patterns
- Android adaptive layout guidance: https://developer.android.com/design/ui/mobile/guides/layout-and-content/adapt-layout
- Compose scalable content and font-only scaling: https://developer.android.com/develop/ui/compose/accessibility/scalable-content
- Compose accessibility API defaults and 48dp minimum targets: https://developer.android.com/develop/ui/compose/accessibility/api-defaults
- Android app accessibility guidance: https://developer.android.com/guide/topics/ui/accessibility/apps
- Compose accessibility testing and TalkBack: https://developer.android.com/codelabs/jetpack-compose-accessibility

## Response-only zoom

NOUS should offer pinch-to-zoom for assistant response text, not scale the entire application chrome. Keep the composer, navigation, controls and safety approvals at their normal layout size. Reflow text to the available width rather than requiring horizontal panning. Persist the selected response-text scale and restore it across navigation/relaunch. Compose guidance identifies messaging apps as reading-intensive layouts and recommends scalable text content. Do not apply density scaling to the whole screen for this requirement.


## Explicit accessibility implementation checks

- Every custom interactive target must expose at least 48dp × 48dp of touch area; inspect compact overflow rows, icon-only actions and custom composer controls for overlap.
- Test TalkBack and Switch Access, meaningful semantics/content descriptions, keyboard focus order, Android font scaling, high contrast and reduced-motion behavior. Accessibility Scanner is supplementary, not a replacement for manual testing.
- For response-only pinch zoom, use a text-only transform (for example Compose `Modifier.transformable`) and reflow to the available width. Do not scale the composer, navigation, approvals or the entire window.
- The 390dp/600dp/840dp policy tests are representative widths; also test around current window-size-class boundaries, split-screen, fold/unfold, landscape and keyboard-open states.


## 2026-12-17 owner-approved direction — NOUS Adaptive Flow

The owner approved moving from research into implementation. The new experience is **Quiet Core + Adaptive Flow + Quiet Signal**: the conversation remains the product; a distinctive but restrained identity and state-aware motion provide polish without creating a dashboard or permanent activity animation.

### Visual system and hierarchy
- Canvas: near-black graphite/blue-black; raised surfaces are subtly lighter, not glossy slabs.
- Accent: one cool cyan/ice-blue primary accent with a restrained violet secondary hue. Amber/red are reserved for warning/error semantics.
- Typography: high-legibility system typography, strong response hierarchy, generous line spacing and a readable message width. Do not use oversized headings or dense metadata.
- Geometry: moderate radii (roughly 16–22dp for message/composer surfaces; 12–16dp for compact controls); use circular geometry for the NOUS signal and small status indicators, not every component.
- Layout: one calm conversation column, a pinned composer, sparse navigation and contextual secondary controls. Do not add permanent shortcut grids, provider chips, route dashboards or always-visible diagnostics.
- Compact navigation keeps Chat and Tasks immediately discoverable. Research, Explore, History, Tools and Settings remain reachable through a single secondary entry point; no destination may be silently removed. Expanded windows use an adaptive rail and only show a supporting pane when it contains relevant task/source/document context.

### Motion language
- Use spring-based, interruptible motion for gesture-driven transitions and state changes; use short fades/expansions where a spatial relationship is weak.
- Initial identity entrance: one-shot orbit/signal sweep, approximately 600–750ms, then settle completely. Do not loop while idle.
- Primary navigation transitions: approximately 160–220ms, preserving scroll and composer state.
- Context/detail expansion: approximately 180–240ms, with content height animated and accessibility state announced.
- Immediate touch acknowledgement: approximately 80–160ms; never delay the action to finish an animation.
- Continuous animation is permitted only for a real active state (e.g. microphone capture, audio playback, or an executing operation) and must stop when that state stops.
- Respect Android's system animator-duration setting. Reduced-motion mode uses settled states or minimal fades; no parallax, flashing, strobing, or decorative particles.

### Human-factors evidence and design interpretation
- The 2022 systematic review/meta-analysis of 61 studies found a medium average preference for curvature (Hedges' g = 0.39), but meaningful moderation by task, stimulus, expertise and presentation time. Use moderate curvature, not an assumption that every control should be pill-shaped: https://pmc.ncbi.nlm.nih.gov/articles/PMC10091794/
- The 2025 eye-tracking study of button corner radius found moderate-radius buttons were preferred over fully angular buttons, while subjective preference and measured attention did not perfectly align: https://www.mdpi.com/2571-5577/8/2/27
- A 2024 smartphone-animation study found perceived fluency fell as click-response delay and loading-completion duration increased: https://doi.org/10.1016/j.ijhcs.2024.103257
- A 2026 eye-tracking/PAD study found task-relevant dynamic stimuli can capture attention faster, while irrelevant motion can distract; transition direction also influenced emotional response: https://doi.org/10.1080/10447318.2026.2630289
- Nielsen Norman Group's motion guidance recommends clear triggers, transformations, duration and easing, while warning that excessive motion can be distracting or harmful: https://www.nngroup.com/articles/animation-duration/
- Android Compose recommends physics-based springs for interruptible motion and draw-phase animation techniques to reduce recomposition/layout work: https://developer.android.com/develop/ui/compose/animation/quick-guide
- WCAG guidance says not to use color as the only carrier of meaning and to provide a way to disable nonessential interaction animation: https://www.w3.org/TR/WCAG22/ and https://www.w3.org/WAI/WCAG22/Understanding/animation-from-interactions

### Accessibility and performance
- Minimum primary touch target: 48dp; preserve TalkBack labels, focus order, font scaling and response-only pinch zoom.
- Text contrast target: WCAG AA (4.5:1 normal text, 3:1 large text); state and action are never indicated by color alone.
- Use existing Compose dependencies and existing palette. No new dependency, permission, provider, network call or persistent data format for this milestone.
- Avoid continuous idle animation and expensive blur/layer effects. Animate the Canvas/draw phase rather than forcing repeated layout when possible.
- Preserve all destinations, approvals, cost/provenance, failure/security messages and owner authorization visibility.

### Current implementation milestone
- Branch: `feature/adaptive-flow-gui-20261217`, based on live main `6c360b88e494770e09a364e6989e048a12eaa951`.
- First code slice: a finite one-shot NOUS signal entrance on the empty-chat screen. The existing logo is retained; a soft halo/orbit sweep adds identity without a persistent idle loop. Android animator-duration settings are respected.
- This is an incremental visual milestone, not a claim that all navigation, message, voice, task and adaptive-window redesign is complete.
- Required validation: exact-head Full/Lite build, tests, lint, R8, APK size budget, docs/continuity checks, process-death/no-replay where workflow triggers it, and visual review on the actual ARM64 device.

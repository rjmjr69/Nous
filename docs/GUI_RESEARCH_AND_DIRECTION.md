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

Never infer the upstream serving provider from the configured route. When the upstream response omits provider identity, display “not reported” and show the responding provider separately. Do not silently present “OpenRouter” as the actual serving provider when the response did not identify it.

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


## Progressive disclosure refinement — 2026-12-15

The active chat transcript must keep provider/model provenance, routing mode, fallback status/reason, and any reported usage/cost visible. Verbose route plans and per-attempt traces are secondary diagnostics: collapsed by default and exposed through an explicit, accessible “Show route details” control. This reduces repeated technical noise without hiding cost, provenance, fallback or failure information. The disclosure state is per message and does not change task execution, provider selection, authorization, or diagnostic-copy behavior.

Acceptance for this refinement:
- New assistant messages start with verbose route details collapsed.
- Route mode and provider/model identity remain visible.
- Reported token usage/cost and fallback reason remain visible.
- Expanding reveals planned route order and actual attempts; Copy diagnostics remains available.
- Full/Lite CI, accessibility semantics, state restoration and owner-device visual acceptance are required before integration is claimed.


## Build379 release identity — 2026-12-15

The progressive route-detail disclosure refinement is intended for the next installable owner build. Keep the version identity monotonic from Build378: versionCode 379 and versionName 1.10.325. Full/Lite APK assembly and the existing 28 MiB Lite ceiling must pass on the exact final PR head. No production signing or physical-device acceptance is implied by CI artifact creation.


## Progressive disclosure motion and accessibility — 2026-12-15

- Route details now expand/collapse with a short fade + vertical size transition (180 ms in, 120–140 ms out); the disclosure state is saved per message ID and defaults collapsed.
- The diagnostics copy action is a Material TextButton rather than a clickable text node, preserving button semantics and the framework touch target.
- The top-bar brand treatment already uses a low-frequency 2.8 s glow and two restrained glints, gated by Android's animator setting. Do not add particle effects or always-on high-frequency motion; keep this treatment lightweight and reduced-motion aware.
- The Build379 UI acceptance contract checks the collapsed default, animated disclosure and button action. Full/Lite CI and physical ARM64 visual acceptance remain required.


## Process-death CI profile — 2026-12-15

SUPERSEDED on 2026-12-16: the arm64-v8a/canary AOSP ATD profile failed on GitHub's x86_64 Linux runner before ADB became available. The current process-death/no-replay workflow uses the Android API 30 AOSP ATD x86_64 system image (stable channel default) with animations disabled, matching the runner architecture. The exact workflow profile is authoritative: .github/workflows/agent-process-death.yml. This test verifies durable replay state and is not an OS-compatibility matrix; physical ARM64 owner-device acceptance remains a separate gate. The earlier arm64/canary profile is retained here only as historical diagnosis, not as reproduction instructions.


## Route metadata legibility refinement — 2026-12-15

- Increased compact route/provenance/fallback/usage labels from 10sp to 11sp and line-height from 14sp to 15sp within the assistant-message metadata block. This is a local readability adjustment; it does not enlarge global chrome or change the deliberately compact transcript hierarchy.
- Keep the disclosure and copy actions as Material TextButtons so framework semantics and minimum touch targets remain intact. The metadata itself remains concise and route-attempt details remain collapsed by default.
- Compose guidance recommends AnimatedVisibility for content that should be removed from composition/accessibility when hidden, rather than leaving alpha-zero content present. The current route details use AnimatedVisibility, and the saved per-message state defaults to collapsed. Avoid always-running animations; short transitions only on explicit interaction.
- Reference: Android Developers, [Quick guide to Animations in Compose](https://developer.android.com/develop/ui/compose/animation/quick-guide) and [Compose accessibility API defaults](https://developer.android.com/develop/ui/compose/accessibility/api-defaults).
- Acceptance: source-contract test guards 11sp metadata and 15sp line-height; Full/Lite CI and physical ARM64 visual/TalkBack acceptance remain required.


## Build379 route metadata disclosure — 2026-12-15

The message surface should expose high-signal execution provenance without forcing verbose routing diagnostics into every answer. The current progressive-disclosure contract is:

- Keep requested model, actual model, actual serving provider, token usage and reported credit cost visible when those fields are available, regardless of provider (not OpenRouter-only).
- Keep fallback state and its reason visible because they explain a material change in execution path.
- Keep planned route order and per-attempt execution trace collapsed by default behind a clearly labeled Show route details control.
- Animate disclosure with a short fade/vertical expansion; preserve the expanded state per message ID with saveable state so list recomposition does not unexpectedly reset the user choice.
- Bound verbose trace text and retain Copy diagnostics so troubleshooting remains available without permanently consuming chat space.
- Keep controls text-labeled and keyboard/screen-reader discoverable; do not rely on color alone to convey fallback or error state. Verify actual TalkBack touch-target behavior on device before release.
- The source-contract test checks provider-agnostic provenance, usage and route disclosure conditions. It is not a substitute for a Compose interaction/accessibility test or physical-device review.

This is intentionally a refinement of the existing chat surface, not a new dashboard or a return to the crowded multi-panel GUI. Maintain the minimal conversation-first layout and the Full/Lite APK size budget.


## Route disclosure accessibility hardening — 2026-12-15

- The Show/Hide route details TextButton exposes an explicit Expanded/Collapsed state description for assistive technology.
- Both disclosure and Copy diagnostics controls enforce a minimum 48dp height despite compact horizontal padding.
- Source-contract coverage guards the minimum touch target and state description. Physical TalkBack and Switch Access verification remains required; source assertions do not prove runtime accessibility.


- Build379 metadata also retains the requested model and responding provider label when actual model/provider or usage fields are not returned. The message shows the requested values and marks actual execution metadata as not reported rather than hiding the provenance row.

## Provider attribution display-boundary audit — 2026-12-16

All user-facing provider-attribution sinks in MainActivity now use `ProviderAttributionFormatter`: assistant transcript, copied routing diagnostics, Live Context snapshot, adaptive context inspector, and route diagnostics. The responding provider remains a separate label; an upstream serving provider is shown only when the provider reports it. Missing upstream attribution remains “Not reported”. Stored `ChatMessage` metadata and serialization remain unchanged so original evidence is retained. The formatter removes ISO control and bidirectional formatting characters, collapses whitespace, and bounds labels to 80 characters. Unit tests cover missing values, whitespace, control/bidi characters, and the length bound.


## Build379 CI forensic correction — 2026-12-16

Exact-head Android logs identified a Kotlin syntax error at `MainActivity.kt:11077`: the PR #203 progressive-disclosure port duplicated the provider badge and inserted an extra closing brace, closing the message `Column` before its remaining content. The duplicate block and premature brace are removed; the original header badge is retained and raised to 11sp. The responding adapter is labelled `Responding provider` in both the bubble and copied diagnostics; `message.providerName` is not represented as the owner's configured primary provider.

The process-death log showed the emulator itself exited before ADB became available: the GitHub-hosted runner is x86_64, while the workflow installed an arm64-v8a AOSP ATD system image. QEMU explicitly rejected the architecture mismatch. The workflow now uses the API 30 AOSP ATD x86_64 image (stable channel default), appropriate to the Linux runner. This validates the CI emulator architecture only; it is not a substitute for physical ARM64 owner acceptance.


## Visual identity reset — Build380 candidate, December 17, 2026

Owner feedback is explicit: the GUI still feels stale, non-fluid, bland and visually dull. Progressive disclosure is useful but insufficient. Visual identity is now a first-class delivery track.

### Binding visual direction
- Original NOUS artwork only. Build and own primary identity marks and navigation glyphs as vector paths in CustomBrandGraphics.kt. Do not use generic Material/Lucide glyphs for primary NOUS identity or navigation. Do not copy another assistant's logo.
- Aether Sigil: a custom woven/orbital core with subtle light, orbit and sparkle. It is the primary idle-state identity mark; animate only while the welcome/idle surface is visible.
- Fluid but quiet: slow, low-frequency motion, soft radial and sweep gradients, restrained glow and purposeful transition cues. Motion must signal actual state, not fake AI work.
- Minimal chat-first composition: keep conversation central; no dashboard card grid, persistent diagnostics clutter, extra onboarding instructions or exposed configuration fields. Reveal advanced capabilities only when relevant.
- Sparkle/glow must not reduce text contrast, mask controls or communicate false online/working status.
- Battery/performance: no always-on animation outside the visible idle surface; prefer draw-phase updates, honor system reduced-motion and stop motion when off-screen/backgrounded.
- Maintain 48dp actionable targets, semantic descriptions, scalable text and clear selected/unselected states. Icons must remain recognizable without color alone.

### Build380 visual implementation checkpoint
- Added NousAetherSigil vector Canvas artwork with a low-frequency orbit/breathe/sparkle animation.
- Added NousOriginalGlyph family for Chat, Tasks, Search and More navigation symbols.
- Replaced idle welcome logo with the Aether Sigil and replaced primary Chat/Tasks/Search navigation symbols with original glyphs.
- Code is on PR #210 branch feature/unified-capability-catalog-20261216; it is not merged or validated by current-head Android CI.
- This is a first visual increment, not the completed redesign. Remaining work: custom composer controls, header and overflow icon audit, coherent surface/elevation treatment, transition choreography, reduced-motion behavior, icon contrast QA, screenshot review and physical device acceptance.

### Visual acceptance gate
1. Compact phone screenshots in idle and active conversation states.
2. Composer and keyboard-open screenshots.
3. Tasks, overflow and owner-approval screenshots.
4. 320dp/360dp/393dp widths, landscape, large font scale and dark/light theme.
5. Reduced-motion and background/foreground lifecycle checks.
6. Owner review that the result looks visibly different from the stale GUI and feels fluid without becoming busy.

## Build380 visual CI failure and correction — 2026-12-17

Exact visual source checkpoint `9146c33d035d3b80eb53211dcc6c3ba8128cf65d` failed Kotlin compilation in `CustomBrandGraphics.kt`: the `InfiniteTransition.animateFloat` extension was not imported. Source verification, repository bootstrap and signing setup passed; compilation failed before unit tests, lint, APK assembly, metadata, SBOM and Full/Lite artifacts. Android CI run `50140236781`; process-death run `50140237391` was still running at the time of this note. No APK was produced from this checkpoint. Add the missing Compose animation extension import, then rerun exact-head Full/Lite, process-death/no-replay, docs hygiene and continuity. Do not offer the prior Build380 artifact as containing this new visual work.


## Original visual references inspected — December 17, 2026

The project Library includes three owner-approved prior design references:
- NOUS Futuristic Assistant Showcase.png (2026-12-05): near-black OLED surfaces, central luminous glass orb, cyan/teal liquid reflections, restrained violet, minimal composer and tools revealed in context.
- NOUS: Three AI Assistant Design Directions.png (2026-12-05): Quiet Core, Context Appears and Quiet Signal. Adopt Quiet Core + Quiet Signal as the baseline; reveal Context Appears actions only when the task genuinely benefits.
- Three NOUS App UI Concepts.png (2026-12-05): idle prompt, simple composer, stable navigation and contextual suggestions without persistent clutter.

### Updated Build380 artwork direction
The initial thin woven Aether Sigil was a first implementation, not the intended finished focal point. It has now evolved into the original **Aether Orb**: a glass-like sphere with fluid light ribbons, radial depth, partial orbit, tiny glints and a subtle breathing highlight. It is drawn with Compose Canvas primitives; it is not a downloaded bitmap or third-party icon. Navigation glyphs remain custom-authored vector paths.

The next GUI iteration must carry the orb language into the app's visual hierarchy without turning the chat into a dashboard: subtle light field, better depth/material treatment, clear active/idle states, and context-sensitive tools. Keep the screen calm and highly legible. Do not copy the reference mockups pixel-for-pixel; use them as design intent and create NOUS-owned geometry and transitions.

Current Aether Orb source commit: ad175105755098fabce0c6625871a3bdc88039af. Exact-head Full/Lite and process-death CI are pending; do not offer an APK until they pass and artifact provenance is verified.


### Shared identity treatment
The Aether Orb is the single NOUS identity mark. Use a low-frequency animated treatment only on the visible idle welcome surface; use a static vector treatment in the app header, guest-session bar and small assistant identity surfaces. This avoids multiple concurrent animations while making the visual language consistent. A separate audit will replace remaining generic navigation/action symbols with NOUS-owned glyphs where they are part of the primary interface.


## 2026-12-17 — human-perception research and visual direction (binding)

Owner feedback supersedes the earlier "calm but restrained" visual execution: the existing GUI is still perceived as stale, bland and insufficiently fluid. Preserve the minimal interaction model, but increase the quality and personality of the visual system. Do not add more permanent controls or dashboard cards to achieve visual richness.

### Research reviewed

- Google Gemini's 2026 Neural Expressive visual language uses luminous gradients, a floating composer, rich answer layouts and a dynamic thinking state. Independent hands-on review praised the appearance and criticized burying functions in an overloaded combined menu and reported perceived lag. Sources: Android Authority, 2026-05-22, https://www.androidauthority.com/gemini-neural-expressive-android-app-hands-on-3668985/ ; Google's official presentation, https://www.youtube.com/watch?v=fQqDN-3dfB4 .
- ChatGPT and Claude current Play Store listings were reviewed as references for conversation-first composition, rich content, voice and tool discovery. NOUS must not copy their branding or icons.
- MobileHCI 2020 visual-saliency work studied 193 mobile UIs and 30 participants; expected placement, text and imagery influenced attention strongly, while color and size alone were weaker predictors. Video/presentation: https://www.youtube.com/watch?v=8Z0iLxUKUU4 .
- Eye-tracking study on mobile app attention: https://link.springer.com/article/10.1007/s11571-021-09760-4 .
- 2026 study on mobile animation and cognition/emotion found relevant dynamic stimuli can capture attention faster, but irrelevant motion distracts; transitions evoke different affective responses: https://www.tandfonline.com/doi/full/10.1080/10447318.2026.2630289 .
- Nielsen Norman Group motion guidance: https://www.nngroup.com/articles/animation-duration/ . Motion should have a trigger and purpose, natural easing and duration, and respect accessibility.
- 2026 mobile-display research found readability/comfort depend on screen luminance, ambient light and adaptation: https://library.imaging.org/ei/articles/38/10/HVEI-223 ; additional psychophysical study: https://onlinelibrary.wiley.com/doi/full/10.1002/col.22820 .

### Binding design system: Aether Flow

1. Keep the compact-phone home as one conversation surface. No permanent capability-card grid, provider chips, diagnostics dashboard or duplicate toolbars.
2. Use a dark ink/graphite base with restrained deep-blue depth, cool cyan as the primary energy, violet as the secondary spectral edge, and tiny warm-white/amber glints only for focal highlights. Keep large text and reading surfaces low-glare and high contrast.
3. Make NOUS identity original: custom vector Aether Sigil and a coherent hand-drawn glyph family. No stock icon packs, Material icons, emoji glyphs or copied competitor marks in branded identity/navigation.
4. Motion has three intentional modes: IDLE (slow organic ribbon breathing and sparse glints), THINKING (one directional luminous current with a progress cue), RESULT (brief light convergence then settle). Never continuously animate the whole screen while the user reads.
5. Transitions use continuity and spatial meaning: composer expands into voice/task modes; contextual sheets emerge from the initiating control; navigation transitions preserve orientation. Use short, eased transitions; avoid spring overshoot and long decorative travel.
6. Reduce-motion/system animator-off must produce a complete static design. Avoid flashes, rapid hue cycling, parallax and high-frequency particles.
7. Use motion to signal state, not to increase perceived waiting. The user must be able to read, copy, cancel, navigate and close without waiting for animation.
8. Adapt using window size and accessibility settings; keep touch targets, font scaling, TalkBack semantics, contrast and keyboard behavior intact.

### Current implementation checkpoint

- PR #210 contains the original Aether Sigil and original Chat/Tasks/Search/More navigation glyphs.
- Commit `f311892318eed90c92d547a670734268c15661c4` adds a slow, bounded organic ribbon morph (5.2 s ease-in-out, reverse) and softens the breathing cycle to 3.6 s. It bends the two original vector ribbons rather than rotating the entire mark. Existing 28 s orbit remains subtle. System animator disable remains honored.
- This is a source-level visual enhancement, not a claim of successful compile, frame-time validation, or physical-device acceptance. Exact-head Full/Lite, process-death, docs and continuity gates must pass. Then inspect screenshots on the actual Galaxy S23-class test handset, especially at 360–400 dp width and larger font scale.
- Generated concept reference is an exploratory mockup only; it is not a screenshot of the current APK and is not yet the final production layout.


## 2026-12-17 — research update and low-idle implementation

The owner has approved implementation. The active synthesis is **Quiet Core + Adaptive Flow + Quiet Signal**: the chat remains the primary surface; advanced capabilities appear in context; the original NOUS Aether Sigil supplies a distinctive identity without a permanent animation loop.

Additional evidence incorporated:
- Curvature preference meta-analysis (61 studies / 106 samples): medium average preference for curvature (Hedges' g = 0.39), moderated by task and stimulus. Use moderate corner radii, not universal pills: https://pmc.ncbi.nlm.nih.gov/articles/PMC10091794/
- 2025 eye-tracking button-corner study: moderate radii were preferred, but subjective preference and attention measures were not identical: https://www.mdpi.com/2571-5577/8/2/27
- 2024 smartphone animation-fluency study: delayed click response and longer loading completion reduced perceived fluency: https://doi.org/10.1016/j.ijhcs.2024.103257
- 2026 mobile animation cognition/emotion study: task-relevant motion can capture attention; irrelevant motion can distract: https://doi.org/10.1080/10447318.2026.2630289
- Compose animation guidance recommends springs for interruptible movement and draw-phase animation where possible: https://developer.android.com/develop/ui/compose/animation/quick-guide
- WCAG 2.2 requires non-color cues for meaning and provides guidance for disabling nonessential interaction animation: https://www.w3.org/TR/WCAG22/

### Owner-approved design interpretation
- Deep graphite/blue-black surfaces, restrained cyan/ice-blue with violet as a secondary accent; amber/red only for semantic warning/error states.
- Moderate 16–22dp surfaces and 12–16dp compact controls; avoid rounding every element into pills.
- One centered, modest identity signal and a pinned composer on empty chat. No persistent shortcut grid, provider chip row or always-visible diagnostics.
- Compact navigation keeps Chat and Tasks discoverable; all specialist destinations remain reachable through the existing secondary navigation. Expanded windows use the adaptive rail and only show a supporting pane when it carries useful context.
- Motion is triggered by actual state changes, immediate to user input and interruptible. Initial Aether Sigil entrance is finite (~1.45s), then fully static. No infinite idle orbit/breathing/flow loop.
- Android animator-duration preference is honored. With animations disabled, the sigil renders in its settled state.
- Listening, speaking, generation and task animation may run only while their corresponding runtime state is active; never simulate progress.
- Maintain 48dp targets, TalkBack semantics, scalable text, response-only zoom, keyboard behavior and contrast.

### Implementation checkpoint
The original `NousAetherSigil` vector artwork is retained. Its previous 28s orbit, 3.6s breathing and 5.2s ribbon-flow infinite animations are replaced by one coordinated entrance animation. Welcome artwork is reduced from 132dp to 88dp to restore whitespace and keep the composer prominent. This reuses existing Compose APIs and adds no dependency or permission.

Full screen-state map, motion timings, accessibility gates and the phased implementation sequence are in `docs/NOUS_ADAPTIVE_FLOW_GUI_SPEC_2026-12-17.md`. Exact-head Full/Lite CI and physical-device acceptance remain mandatory.


## Owner selection: ringless Aether Seed hybrid — 2026-12-17

The owner chose a combination of concepts 2 and 3, explicitly removing concept 3's outer rings. The chosen design is the **Aether Seed**: a compact asymmetric seed silhouette containing a connected three-turn ribbon current. The silhouette conveys a quiet presence and the internal current conveys responsive intelligence without anthropomorphic eyes/mouth or a generic robot/chatbot head.

Implementation commit: `3188a6a59832a98e2670069811a0c4955d591e07` (ringless Aether Seed; same public composable API). The earlier infinite orbit and external satellite glints are absent. The one-shot entrance is 1.35 seconds and settles fully. No new dependency, permission, image asset or idle loop was added.

Originality is a design objective, not a provable global fact; perform visual prior-art and trademark review before making exclusivity claims. Next: extend the visual grammar to the bespoke navigation glyphs, composer/send/voice controls and adaptive button surfaces; verify visual quality and accessibility on device. No screenshot/device acceptance is claimed from source inspection alone.


### Header refinement — 2026-12-17

The ChatTopBar no longer animates a logo glow indefinitely or encloses the Aether Seed in a decorative circle with detached glints. It uses the mark directly and replaces the generic More icon with the original NOUS three-node glyph on a 48dp target. Menu actions remain available. This continues the rule that identity motion settles and idle UI does not animate without a meaningful runtime state.


## 2026-12-22 — Expanded-window chat width implementation checkpoint

Implemented the first responsive-width increment in PR #283: the active conversation transcript is centered and capped at 820dp, the persistent composer uses the same 820dp cap, and the empty/welcome state now shares that centered width. Message bubbles retain their existing 780dp maximum. On compact phones the content continues to use the available width with the established horizontal gutters. This is a Compose layout constraint only: no dependency, navigation framework, global density scaling or behavior change was introduced. Source commits: `e8695b88d770c9e248282798178899a6012ef82d`, `b736a964269b6845d7bc90b1bfde71a4c629d9ca`, and `65bc4547b78d6ee5c0b2826748d91f6a0af1c7f8`. Exact-head build validation is pending on the final source head; physical-device acceptance is not claimed. Next GUI tasks: verify compact/medium/expanded and window-size boundaries, split-screen/landscape/keyboard-open, draft and scroll preservation, TalkBack/focus order, font scaling and reduced motion; capture real-device screenshots and compare the empty and active chat states. Keep the conversation first, with Tasks as the other primary destination and specialist features in contextual/secondary navigation.


Responsive-width modifier-order correction: after inspecting Compose constraint propagation, the active transcript now applies `widthIn(max = 820.dp)` before `fillMaxWidth()`, ensuring the cap is enforced rather than allowing fill to claim the full expanded width first. Commit: `17e7da7b5c750a4657abe742e36f3cae07132e44`. Composer and welcome state already apply the width cap outside their fill modifier. Final exact-head CI and device visual review remain required.

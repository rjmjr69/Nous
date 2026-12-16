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

## Existing implementation to build on

The repository already has a custom adaptive navigation policy and tests for compact (390dp), medium/rail (600dp), and expanded/drawer (840dp) widths. Build377 PR #155 changes the active chat header, reduces always-visible navigation to Chat and Tasks, moves secondary destinations/actions behind More, and consolidates four routing chips into a dropdown. It also corrects package identity to versionCode 377 / versionName 1.10.323. This is a candidate change on an open PR, not yet part of main.

Do not add a second navigation framework or a large dependency merely to reproduce these patterns. First measure the existing implementation. The Lite APK ceiling is 29,360,128 bytes; any dependency or design-library change must report Full/Lite size delta and retain all size gates.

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

The isolated process-death/no-replay logic probe now uses Android API 30 AOSP ATD with animations disabled. Official Android ATD guidance describes a smaller automated-test image without unrelated telephony/UI services, reducing emulator startup pressure. This test verifies durable replay state and is not an OS-compatibility matrix; API 35+ behavior and physical ARM64 owner-device acceptance remain separate gates. The same CI-only profile is being validated on PR #200 before becoming the mainline default.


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


- Build379 metadata also retains the requested model and configured provider label when actual model/provider or usage fields are not returned. The message shows the requested values and marks actual execution metadata as not reported rather than hiding the provenance row.


## Live GUI integration checkpoint — December 15, 2026

- Current GUI branch head before this checkpoint: `e465e2a9f891b7c57738e41dd5f8bcef9773afa2`; current main: `3ed7e94d3a47099a19e39064d6a8f73329429dd7`; comparison: 63 ahead / 87 behind.
- No exact-head Android Full/Lite or process-death/no-replay run was found for this head. Earlier CI is not current-head evidence.
- Changed-file scope includes a substantial MainActivity change, provider-attribution formatter, app Gradle configuration, tests, lifecycle test updates, and workflow/continuity documents. Do not reduce this to a copy-only visual patch: reconcile the UI and provider-provenance behavior with current MainActivity and current routing metadata.
- Preserve the product direction: chat-first, minimal, restrained visual hierarchy; hide advanced route/provider metadata behind progressive disclosure; never infer upstream provider attribution from a configured route; retain useful streaming/progress states without adding persistent UI clutter.
- Required validation: exact-head Full/Lite tests, lint/R8/size, attribution tests, process-death/no-replay, docs hygiene, continuity, fresh independent review, and visual/device acceptance.
- Do not merge this 84-commit-behind branch directly. Reconcile the smallest coherent UI change set against current main and rerun all affected checks.


## Provider attribution display-boundary audit — December 15, 2026

A follow-up sink audit found two remaining raw display paths in MainActivity after the first formatter integration: the Live Context snapshot and the copied route-diagnostics block. Both now call ProviderAttributionFormatter.actualServingProvider(), so untrusted upstream names are normalized, stripped of non-whitespace control characters and bounded to 80 characters consistently across transcript, live context and copied diagnostics. Serialization and stored ChatMessage metadata remain unchanged so original provider evidence is preserved for debugging.

Current source head after this repair: `06acf153f8b6802c1930c591adc6311232af4f4a`. Exact-head Android Full/Lite and process-death validation have not been found; do not treat the UI sink fix as tested.

## Live Context provider attribution sink — 2026-12-16

A subsequent review of the current branch head found one additional raw provider-label sink in the side-panel component NousAdaptiveContextInspector. Its “LATEST SERVING ROUTE” label now uses ProviderAttributionFormatter.actualServingProvider(), matching the transcript, copied route diagnostics and Live Context snapshot. Missing upstream metadata remains “Not reported”; configured provider remains a separate preference label. Original ChatMessage metadata remains unchanged for diagnostics. Existing ProviderAttributionFormatter unit tests cover missing values, whitespace/control-character removal and the 80-character bound.

This one-line sink repair is committed on the UI branch; exact-head Android Full/Lite, process-death/no-replay, docs hygiene, continuity, fresh review and current-main reconciliation remain unverified.

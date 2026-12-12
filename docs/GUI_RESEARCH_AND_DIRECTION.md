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

## December 12 visual refinement implementation checkpoint

The active-chat header has moved from a flat strip to a restrained rounded glass treatment: 22dp corner radius, low-contrast gradient edge, a slow 2.8-second logo halo, and two tiny static glints. The animation checks Android's system animator setting and uses a stable non-animated glow when system animations are disabled. It is identity decoration only, not a fake runtime/progress signal.

The composer now uses a 22dp compact / 26dp regular rounded shell with a soft cyan-to-violet edge highlight. Assistant replies use a more rounded 18dp surface with a very low-alpha panel fill and thin gradient edge; user bubbles remain distinct at 22dp. The treatment is intentionally subtle so the transcript stays readable and does not become a dashboard of cards.

Next visual pass should focus on:
- smoother enter/exit transitions for menus, More destinations and task panels, using short fades/scale only where state changes are real;
- consistent pressed, focused, disabled and selected states across primary controls;
- verifying text contrast, TalkBack names, 48dp touch targets and large font sizes after the surface changes;
- measuring frame stability and battery impact on a physical ARM64 handset;
- preserving a static state whenever Android animator motion is disabled.

No new UI framework or dependency is introduced. These changes remain branch-only until the integration candidate is merged and the resulting mainline APK is installed and accepted.


## Build378 continuation — fluid destination changes

The 170ms Crossfade between Chat, Tasks and specialist destinations is now ported into the combined PR #171 source. It uses `ValueAnimator.areAnimatorsEnabled()` to collapse to zero duration when system animations are disabled. This preserves a fluid sense of continuity without making navigation feel sluggish or implying background progress. The assistant compatibility description now says “compatible Android assistants, including Gemini where supported by your device” rather than promising direct Gemini integration on every handset.

Release validation: confirm no state reset during the transition; check navigation rapid-tap behavior, focus restoration, TalkBack announcements, 200% font scaling, landscape/resizing, reduced-motion setting and frame stability on physical ARM64 hardware. Avoid adding particle effects, large blur layers or another animation framework. Current main remains Build376; these refinements are candidate-only until PR #171 merges and a mainline APK is verified.

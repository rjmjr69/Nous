# Build276 — Signal Loom adaptive workspace

**Target:** NOUS 1.10.230 / versionCode 276  
**Base:** CI-verified Build272 (1.10.226 / code272)  
**Branch:** `feature/build276-adaptive-signal-loom`  
**Scope:** Responsive navigation and read-only context inspector. No new runtime dependencies.

## Why this feature is next
The existing app has a strong capability foundation, but its main Compose shell still uses a bottom navigation bar for every non-guest window. The product should make use of tablets, foldables, landscape and resizable windows without forcing a separate heavy UI framework into the base APK.

Android's current guidance classifies width as compact (<600dp), medium (600–839dp), expanded (840–1199dp), large (1200–1599dp), and extra-large (1600dp+). These classes can change during the app's lifetime due to rotation, folding and multi-window. Android recommends bottom navigation for compact, a navigation rail for medium, and a permanent navigation drawer for expanded layouts. See:
- https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes
- https://developer.android.com/codelabs/add-adaptive-layouts

## Layout policy
A pure Kotlin policy uses the current app-window width and height:
- **Compact:** bottom navigation. This remains the fallback for short landscape windows under 480dp tall.
- **Medium:** Material 3 navigation rail.
- **Expanded and larger:** permanent 224dp navigation drawer, matching the Signal Loom concept.
- **Large:** show the optional 288dp context inspector only at width >=1200dp and height >=600dp.
- On compact-height windows, keep the simpler bottom-navigation composition to avoid squeezing the conversation.

The policy is deterministic and unit-tested at breakpoint boundaries. It uses the existing Compose Material 3 and Android Configuration APIs; it does not add the Material3 Adaptive library.

## Signal Loom context inspector
When the user is in Chat on a sufficiently large window, the inspector displays:
- Last assistant response's actual serving provider and actual model ID, if the provider reported them.
- Selected primary provider/model preference separately, so it cannot be confused with the last actual route.
- Routing mode, eligible route count, planned route order and whether fallback was used.
- Free Only and automatic fallback settings.
- Owner task inbox count and a shortcut to the existing Tasks screen.
- A Copy diagnostics action containing route metadata and user-selected routing settings only. It does not copy API keys, OAuth tokens, prompts or full route traces.

When there is no assistant response metadata, the UI says "Not reported yet" rather than guessing. The inspector is read-only. It does not approve tasks, change provider settings or execute actions.

## State preservation
Window reflow does not reset conversation, draft, scroll, attachment, task or approval state. The adaptive policy only changes the navigation shell and optional inspector. Guest sessions retain their existing restricted navigation and do not expose the owner context inspector.

## App-size strategy
- Reuse the existing Compose Material 3 dependency, icons, theme and state.
- No new runtime SDK, image asset, network dependency or install-time module.
- Keep the policy in a tiny pure Kotlin file with unit tests.
- Do not add Play Feature Delivery just for this UI change. Play Feature Delivery requires an app bundle and additional module/refactoring work; reserve it for genuinely large optional capabilities after size measurement:
  https://developer.android.com/guide/playcore/feature-delivery
  https://developer.android.com/guide/playcore/feature-delivery/on-demand

## Design progress
An editable 1440x960 expanded-window concept was added to the existing Figma NOUS concept file:
- File key: `hTohsme2uru1kP5M3vDXxP`
- Frame: `9:48` — “08 — Signal Loom / Expanded Workspace”
- Responsive behavior notes: frame `9:121`
- Existing NOUS Concept Tokens and NOUS Adaptive Presence Tokens were reused.
- The frame is a design proposal, not a production screenshot or an approved final UI.

## Validation gates
- Pure policy tests for compact, medium, expanded, large, and compact-height behavior.
- Build276 validator checks the navigation and route metadata wiring.
- Full and Lite Android compile/unit tests.
- APK Analyzer size report; no new dependency is expected.
- CodeQL, Android Lint, package and manifest checks.
- Manual owner testing on phone, landscape, split-screen and (if available) a tablet/foldable before integration.

## Explicit non-goals
- No new external action permissions.
- No paid provider enablement.
- No silent adaptation or hidden security controls.
- No new dependency or separate downloaded executable code.
- No merge to main or release signing.

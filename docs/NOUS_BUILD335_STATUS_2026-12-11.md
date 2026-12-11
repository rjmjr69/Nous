# NOUS Build335 — clean-mainline GUI and provider integration

**Date:** December 11, 2026  
**Branch:** `integration/build335-gui-provider-clean-port`  
**Base:** Build334 clean backup preflight branch `security/build334-clean-mainline-port-v2`  
**Version:** 1.10.322 / versionCode 335  
**Status:** Selective source/test port committed; draft PR #96 opened against the clean Build334 branch; exact-head CI pending.

## Why this port exists

PR #89 contains Builds322–326 but its branch is 55 commits behind current main after Build332 and has diverged history. Its older exact-head runs do not validate a current mainline integration. Build335 selectively ports its 15 code/test files onto the clean Build333/334 chain instead of merging stale ancestry.

## Included features

- Tasks recent-history list bounded to preserve outer-screen scrolling; compact history and Work Center shortcut reachability tests.
- Work Center compact/medium/expanded breakpoints at 600dp/840dp, centered 1,440dp max width and adaptive padding.
- Accessibility headings, labeled actions, metric announcements, 48dp touch targets and owner-review semantics.
- Provenance acknowledgement uses the accessible parent-row `toggleable` pattern and a non-interactive Checkbox indicator. `AgentTasksScreen` forwards the Boolean to the owner runtime; exact-envelope acknowledgement remains mandatory.
- OpenRouter Fastest uses cache-aware soft latency preference without sorting/order overrides; Free Only, strict privacy and zero-price limits remain intact.
- Pollinations `sk_` credential redaction and sanitized provider-controlled image errors.

## Integration and validation

- Original PR #89 exact-head CI #2470 and #2475 failed the acknowledgement UI test; no pass is claimed for that branch.
- Latest attempted row-toggle/test-tag correction is ported into this clean branch and must pass fresh CI here.
- Build332 PR #90 is merged; Build333 PR #93 and Build334 PR #95 are the clean stacked base. Build334 includes the authenticated backup payload preflight port.
- Fresh exact-head Full/Lite tests, Android Lint and Full/Lite APK assembly are required on this branch and PR before merge.
- Physical TalkBack, font-scale, landscape, split-screen and owner/guest/lock acceptance remain separate owner-device gates.

## Security boundaries

No new provider, paid route, permission, agent capability or automatic paid fallback. Model output cannot grant execution authority. External/derived provenance must be acknowledged by the owner for the exact action. No release signing or distribution.

## Research

- Compose semantics: https://developer.android.com/develop/ui/compose/accessibility/semantics
- Compose selection controls and parent-row toggleable pattern: https://developer.android.com/develop/ui/compose/accessibility/api-defaults
- OpenRouter provider routing: https://openrouter.ai/docs/features/provider-routing
- Pollinations API: https://pollinations.ai/

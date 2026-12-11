# NOUS Build335 — clean current-main GUI and provider integration

**Date:** December 11, 2026  
**Branch:** `integration/build335-current-main-clean`  
**Base:** main after Build334 PR #97 merged  
**Version:** 1.10.322 / versionCode 335  
**Status:** Source/test port committed; fresh exact-head CI pending.

## Why this port exists

PR #89 contains Builds322–326 but its branch is 55 commits behind current main and is not a merge path. Earlier clean-stack PR #96 was also superseded after Build334 merged; its latest run exposed a missing `testTag` import before tests could run. Build335 is a fresh branch from current main and selectively ports only GUI/provider changes.

## Included

- Bounded Tasks history so the outer screen remains scrollable; compact history and Work Center shortcut reachability.
- Work Center compact/medium/expanded breakpoints at 600dp/840dp, centered 1,440dp max width and adaptive padding.
- Accessibility headings, labeled actions, metric announcements, 48dp touch targets and owner-review semantics.
- Owner provenance acknowledgement uses an interactive Checkbox and forwards the acknowledgement Boolean unchanged to the owner runtime. The approval action remains disabled until acknowledgement is selected.
- OpenRouter Fastest uses cache-aware soft latency preference without overriding default provider routing; Free Only, strict privacy and zero-price caps remain enforced.
- Pollinations `sk_` credential redaction and sanitized provider-controlled image errors.

## Validation

- PR #89 exact-head CI #2470/#2475 failed the acknowledgement UI test; its branch is stale.
- Prior clean-stack CI #2496/#2499 failed on earlier checkbox/semantics attempts. Run #2508 failed at compilation because the testTag import was missing; the clean current-main port includes the missing import.
- Fresh exact-head Full/Lite tests, Android Lint and Full/Lite APK assembly are required on this branch. No pass is claimed yet.
- Physical TalkBack, font-scale, landscape, split-screen and owner/guest/lock acceptance remain separate owner-device gates.

## Security

No new provider, paid route, permission, agent capability or automatic paid fallback. Model output cannot grant execution authority. External/derived provenance must be acknowledged by the owner for the exact action. No release signing or distribution.

## Research

- Compose semantics: https://developer.android.com/develop/ui/compose/accessibility/semantics
- Compose accessibility API defaults: https://developer.android.com/develop/ui/compose/accessibility/api-defaults
- OpenRouter provider routing: https://openrouter.ai/docs/features/provider-routing
- Pollinations API: https://pollinations.ai/

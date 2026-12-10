# NOUS Build314 status — December 10, 2026

- PR #64: https://github.com/rjmjr69/Nous/pull/64
- Branch: security/build314-openrouter-strict-privacy-request-wiring
- Base: Build311 PR #61.
- Version 1.10.301 / code 314.
- Finding: MainActivity passed the persisted owner-enabled strict privacy preference to ChatOptions, but OpenAiCompatibleProvider did not apply OpenRouterPrivacyRoutingPolicy to the actual request payload.
- Change: after provider config construction, apply `zdr=true` and `data_collection=deny` when the setting is enabled, preserving existing allowlists, zero-price caps, fallbacks and Fastest latency sort. Disabled remains default.
- Tests inspect actual request payload for strict Smart mode, strict Free Only + Fastest and disabled mode.
- OpenRouter Oct 28, 2026 router update: explicit sort overrides adaptive selection; provider.only restricts candidates while adaptive routing selects among remaining endpoints; warm prompt-cache conversations may stay pinned to their first provider.
- PR CI #2035 running; no Build314 APK claimed yet.
- Request-level ZDR does not prove account-level ZDR-only or override Safety Retention. No compliance guarantee.
- Research: https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/ ; https://learn.openrouter.ai/courses/control-routing/provider-selection.

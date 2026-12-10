# NOUS Build314 status — December 10, 2026

- PR #64: https://github.com/rjmjr69/Nous/pull/64
- Branch security/build314-openrouter-strict-privacy-request-wiring; base Build311 PR #61.
- Version 1.10.301 / code 314.
- Finding: owner-enabled strict privacy reached ChatOptions but was not applied to actual OpenRouter request JSON. Build314 wires zdr=true and data_collection=deny after routing config assembly.
- Cross-branch audit: Build311 base is 35 commits behind and 89 ahead of main. Its provider policy still used provider.order and allow_fallbacks=false, unlike current main's provider.only allowlist, adaptive Smart, explicit Fastest latency sort, and allowlisted failover. Initial #2035 failed because the latency sort was missing.
- Corrected by porting the current mainline-compatible policy: no order; only allowlist; allow_fallbacks true only within that allowlist; zero-price caps; Smart sort unset; Fastest sort=latency. Request privacy filters merge without replacing routing config.
- Added actual payload tests for strict Smart, strict Free Only + Fastest and disabled mode; policy tests for Smart/Fastest routing.
- Initial PR CI #2035 cancelled after new source commits. Fresh exact-head PR CI #2045 running.
- Request-level ZDR is not account-level ZDR-only and does not override Safety Retention.
- No Build314 APK claimed yet; no merge, signing or distribution.
- Research: https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/ ; https://learn.openrouter.ai/courses/control-routing/provider-selection.

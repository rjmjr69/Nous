# NOUS Build 182 — Intelligent Provider Routing & Gemini Quota Resilience

## Scope
- Enforce a hard paid-provider gate: paid routes are excluded unless **Allow Paid Fallback** is explicitly enabled, even when **Free-Tier Only** is switched off.
- Skip additional models for a provider after its API credential is rejected; continue to other eligible providers when automatic fallback is enabled.
- Treat transient network I/O errors as retryable availability failures.
- Classify Gemini quota exhaustion and unknown/unavailable model responses so the router can move to an eligible backup.
- Use the selected routing mode's computed route order and options for streaming requests.
- Add regression tests for paid authorization, missing credentials, Gemini error classification, and fallback behavior.
- Correct CI packaging so the actual patched Build 182 source archive is uploaded.
- Set Android version to 1.10.136 (versionCode 182).

## Safety requirements retained
- Gemini Flash remains the preferred provider/model direction.
- Free providers remain the default.
- Paid provider use remains blocked unless the user explicitly enables Allow Paid Fallback.
- Release signing remains deferred; this build produces a debug APK.

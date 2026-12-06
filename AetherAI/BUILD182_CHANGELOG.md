# NOUS Build 182 — Intelligent Provider Routing & Gemini Quota Resilience

- Paid routes are blocked unless Allow Paid Fallback is explicitly enabled, even when Free-Tier Only is switched off.
- Skip additional models for a provider after its API credential is rejected.
- Treat transient network I/O errors as retryable availability failures.
- Classify Gemini quota exhaustion and unknown/unavailable models for provider failover.
- Use the selected routing mode's computed routes and options for streaming requests.
- Add regression tests for paid authorization, missing credentials, Gemini error classification, and failover.
- Correct patched-source archive packaging and upload.
- Version 1.10.136 (versionCode 182).

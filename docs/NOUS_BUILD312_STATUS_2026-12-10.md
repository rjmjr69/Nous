# NOUS Build312 status — December 10, 2026

- PR #62: https://github.com/rjmjr69/Nous/pull/62
- Branch: `security/build312-observation-lineage-overflow-latch`
- Base: Build311 PR #61.
- Version: 1.10.299 / versionCode 312.
- Finding: AgentObservationLedger silently evicted its oldest entry after 256 observations. Missing parents already failed closed, but later observations could still be captured after lineage became incomplete.
- Change: observation 257 clears the task map and sets a task-lifetime overflow latch. Capture, model-summary derivation, get and lineage resolution return no result until clear(taskId) resets the task.
- Regression test covers the 256/257 boundary, later USER_REQUEST/HOST_STATE observations, summary/lineage rejection and cleanup recovery.
- Exact-head PR CI #2019 is running; no APK claimed yet.
- Metadata only; no new tool, permission, provider behavior, retries or external-write capability.
- Research: OWASP LLM01:2026 https://genai.owasp.org/llm2026/llm012026-prompt-injection/ and OWASP prevention guidance https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html.

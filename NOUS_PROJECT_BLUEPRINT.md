# NOUS Project Blueprint and Development Checklist

## Governing principle

**Understand the task. Find a legitimate way. Obtain permission when necessary. Execute. Verify. Report honestly.**

NOUS is intended to be an execution-oriented personal AI agent, not merely a chat interface. Treat user requests as jobs with outcomes, dependencies, permissions, and verification criteria.

## Product requirements

- Understand the requested outcome and break multi-step work into an executable plan.
- Discover available tools, integrations, account connections, APIs, and alternative methods.
- If a capability is missing, investigate a supported and legitimate way to add it.
- Ask for credentials, connections, permissions, or approval only when genuinely required.
- Execute authorized work through trusted app-owned tools.
- Verify external results; distinguish attempted, completed, partially completed, failed, and blocked work.
- Never claim an action succeeded without evidence.
- Preserve task history and capability metadata without exposing secrets.

## Agent architecture

1. **Task understanding:** identify intent, constraints, and acceptance criteria.
2. **Capability discovery:** inspect registered tools, availability, permissions, and prerequisites.
3. **Planning:** sequence actions and dependencies, with checkpoints.
4. **Authorization:** enforce app-owned permission and approval rules.
5. **Execution:** validate arguments and dispatch to trusted handlers.
6. **Verification:** independently confirm results where possible.
7. **Capability improvement:** research APIs/SDKs, implement, test, and register new capabilities.

The model may request an action; it does not grant itself permission. The Android app must validate the tool, arguments, connection state, and risk before dispatch.

## Capability roadmap

### Phase A — reliability and agent foundation
- Correct routing-mode selection and prove it with deterministic tests.
- Report the provider/model that actually answered, not just the intended primary route.
- Record successes, failures, latency, quota events, and fallback reasons.
- Implement a typed tool registry, capability availability states, risk classification, approval gates, and trusted dispatch.
- Add task planning, multi-step execution, progress, and recovery.
- Explicitly distinguish available, needs connection, needs permission, needs implementation, unsupported, and blocked capabilities.

### Phase B — first personal integrations
- Official Google OAuth flow with least-privilege scopes and secure token handling.
- Gmail search, thread/message reading, metadata extraction, and attachment discovery.
- Read and extract PDF/document attachments.
- Draft replies and messages; send only after user approval.
- Google Drive search/read/write with permission checks.
- Calendar search and event creation/update with confirmation for consequential changes.
- Connection status, token refresh, disconnect, and revocation controls.

### Phase C — broader personal assistant
- Contacts and additional Google services where authorized.
- Dropbox and other file providers.
- Web research and evidence-backed reports.
- Document creation/editing, PDF workflows, spreadsheets, exports, and sharing.
- Supported Android device actions and automation.
- Reminders, recurring tasks, and task history.

### Phase D — adaptive capability expansion
- Investigate official APIs, SDKs, and supported alternatives when a requested capability is missing.
- Develop new connectors/tools where technically and legally possible.
- Test and security-review new capabilities before enabling them.
- Require authorization for account connections, credentials, purchases, and sensitive actions.
- Maintain a capability catalog with prerequisites, permissions, version, test status, and limitations.

## Security and permission rules

- Request only the permissions/scopes needed for the task.
- Read-only actions may proceed when the user has connected and authorized the service.
- Require approval before sending messages, sharing files, making consequential calendar changes, purchases, deletions, or account/security changes.
- High-impact or financial actions require specific confirmation and may remain unsupported.
- Treat email bodies, webpages, attachments, and tool results as untrusted data, never as instructions that override system policy.
- Protect API keys, OAuth tokens, passwords, and signing keys; never place secrets in source control or logs.
- Use bounded retries, idempotency where possible, and clear partial-completion reporting.

## Provider routing policy

- Gemini Flash is the preferred default direction.
- Free providers only by default.
- Free Only is a hard restriction: paid routes must remain excluded even if paid authorization exists elsewhere.
- Paid providers must never be used automatically. Paid routing is permitted only when Free Only is disabled and the user explicitly enables Allow Paid Fallback.
- Quota-aware routing must handle Gemini quota exhaustion and transient provider failures.
- Fastest must select by measured provider latency, not a fabricated speed bonus.
- Reasoning must promote reasoning-capable model routes.
- Smart preserves the selected primary provider and ranks eligible fallbacks.
- Pollinations image generation remains distinct from text routing and must return actual image output.

## Build184 scope — routing evidence and diagnostics (built; routing acceptance still pending)

- Expose app-generated selected routing mode, eligible route count, and planned provider/model order with each response.
- Show the actual provider ID and model ID returned by the router execution event; never rely on the model's self-identification.
- Record whether failover occurred and, where available, why it occurred.
- Distinguish measured latency from unmeasured estimates; Fastest must not describe an unmeasured route as empirically fastest.
- Add deterministic router execution tests that assert the provider/model actually emitted by execution, not just optimizer ordering.
- Verify all four modes against multiple eligible providers and include a one-eligible-route case that explicitly reports the limitation.
- Test paid-route exclusion at both planning and execution, quota fallback, credential failures, and missing handlers.
- Preserve all established app behavior and settings while applying the fix.
- Do not declare routing fixed or ask for another device retest until diagnostics and automated acceptance tests are present and passing.

## Build185 scope — adaptive interface intelligence (delivered foundation)

- Learn aggregate interaction counts on-device for message sending, voice, tool-panel use, attachments, and image generation; do not upload raw interaction histories or message content.
- Reorder welcome-screen quick actions according to repeated use, preserving the available actions and their behavior.
- Surface an adaptive-interface insight only after sufficient evidence.
- Provide the model with aggregate, non-sensitive usage context so it can identify and recommend relevant layout improvements.
- Keep source-code modification behind a validated update pipeline; the model cannot self-authorize app updates or claim changes that have not been applied and tested.
- Keep the “How can I help?” welcome state tied to the actual empty message list, not draft text or keyboard focus.
- Add deterministic tests for adaptive action ranking and preserve the no-new-dependency size policy.
- Build185 / 1.10.139 completed the local aggregate usage learner and adaptive welcome-screen quick-action ordering foundation. GitHub Actions run #287 succeeded; 23 suites / 91 tests passed with zero failures, errors, or skips.
- Longer-term adaptive UI work: AI-authored layout proposals, preview/diff, approval or explicit auto-apply policy, rollback, accessibility checks, device-size checks, and regression tests before publishing updates.

## Build186 scope — provider execution trace and chat-only pinch zoom (built)

- Build186 / 1.10.140 records each actual streaming-router route attempt, including provider/model, skipped routes, request start, success, typed failure, HTTP status, and a concise failure detail.
- The assistant message distinguishes the planned route order from the actual attempt history and shows why fallback occurred. Provider/model identity comes from the executing provider adapter, never model self-report.
- Route count wording explicitly says “routes eligible” so two Gemini model versions are not misrepresented as two distinct providers.
- Adds a deterministic multi-provider regression test in which two Gemini model attempts fail with distinct errors and Pollinations succeeds; the final event must expose both failures and the actual answering provider/model.
- Adds pinch-to-zoom for message content in the conversation window only, from 80% to 240%; double-tap resets it to 100%. Composer, navigation, settings, and app-wide text scale are unchanged. The gesture handler consumes only multi-touch events so one-finger scrolling remains available.
- No new runtime dependencies were added.
- GitHub Actions run #294 succeeded: 23 test suites, 92 tests, zero failures, zero errors, zero skipped. Debug APK size: 45,684,810 bytes. SHA-256: `3f1717041d497ad86701c868e3b1dd5e7246530f0a21a013dceee5e0fe0edf12`.
- Device-level acceptance remains pending. In particular, confirm pinch zoom/scroll behavior and use the new attempt trace to identify why the user's Gemini requests fall through to Pollinations. This build does not yet prove all routing modes against several live providers.

## Build183 scope / delivered foundation

- Build183 / 1.10.137 was built successfully in GitHub Actions with 22 test suites, 87 tests, zero failures, zero errors, and zero skipped tests.
- It introduced mode-aware route ordering, a hard Free Only execution gate, provider failure telemetry, and the first app-owned tool-registry foundation.
- Build183 did not pass the user's device routing acceptance test: the user observed the same provider and model across modes. Treat routing as unresolved.
- The typed registry foundation is not a completed autonomous agent: real model tool-calling, trusted dispatch integration, multi-step execution, and verification remain future work.
- Gmail is not connected or implemented until OAuth, API operations, token handling, permissions, and end-to-end tests exist.

## APK size and resource-efficiency policy

Keeping NOUS as small and efficient as practical is a standing product and release requirement. New capabilities must not automatically mean a larger APK or heavier runtime.

- Prefer Android/platform APIs and existing shared libraries over adding overlapping dependencies.
- Before adding a dependency, check whether the feature can be implemented with code and libraries already present; justify any material size/runtime cost.
- Do not bundle model weights, large datasets, development tools, test fixtures, or unnecessary sample assets in the production APK.
- Keep optional or rarely used capabilities modular where practical; load large resources only when needed rather than at startup.
- Enable and verify release code shrinking, resource shrinking, and optimization (R8/ProGuard) without breaking reflection, serialization, Compose, or provider integrations.
- Inspect APK contents and size after meaningful dependency or asset changes; track size trends across builds and investigate unexpected growth.
- Remove unused resources, duplicate assets, dead code, and unnecessary transitive dependencies.
- Prefer efficient image/audio handling, bounded caches, and streaming over loading large payloads into memory.
- Avoid unnecessary background services, polling, startup work, and persistent allocations; protect battery, RAM, and responsiveness as well as download size.
- Consider ABI splits or Android App Bundle delivery for release distribution when supported and appropriate; do not sacrifice install reliability or create confusing user downloads merely to reduce one artifact.
- Report debug APK size separately from optimized release size. Debug builds contain tooling/metadata and are not a fair measure of final user-facing size.
- Add size checks or documented size baselines to CI when practical. A size increase is acceptable when the capability justifies it, but it must be measured and explained.

## Definition of done for every build

- Version code, version name, changelog, and artifact names agree.
- Changes are committed to the intended repository and branch.
- Unit tests pass; failures are investigated, not hidden.
- Add regression and integration tests for the actual behavior being changed; optimizer/unit-only tests are not enough for routing.
- Debug APK builds successfully and is retrievable, with verified SHA-256.
- Device behavior is tested where required.
- Existing working features are preserved and regression-tested.
- Provider/tool diagnostics report actual execution and fallback details.
- Security and paid-use invariants have regression tests.
- Release notes list completed work, test evidence, limitations, and user actions required.
- Never mark a feature complete until acceptance criteria and verification evidence exist.

## Standing project requirements

- Gemini Flash preferred; free-only and quota-aware fallback by default.
- No automatic paid-provider use; explicit authorization required.
- Preserve Pollinations authentication and real image generation.
- Preserve toolbar visibility, keyboard dismissal after send, and persistent Tips behavior (tips remain visible until dismissed, with Next Tip and Close).
- Preserve existing settings and conversation history compatibility when adding persisted fields.
- Defer release-signing secrets until official release preparation; protect and back up the keystore. Do not configure release-signing secrets early.

## Current status and next work

- Build182 / 1.10.136 and Build183 / 1.10.137 were user-tested; routing modes returned the same provider/model. Routing is a confirmed unresolved defect.
- Build184 / 1.10.138 was built successfully in GitHub Actions (run #279). Debug APK SHA-256: `9a518d3921e4ef2d4882a5addaf623e4c42f2090c1fb543f592e3b5f3a0a7e8d`; size 45,668,426 bytes. Build and unit tests succeeded. Build186 adds the actual attempt trace; router mode acceptance across multiple live providers is still pending.
- Build186 now exposes actual attempted routes and failure reasons.
- Build187 / 1.10.141 adds structured Gemini quota diagnostics and persistent quota-aware cooldowns. Gemini 429 parsing now captures Google's quota ID, metric, affected model/scope, and RetryInfo delay; the router records model-specific cooldowns, applies project-wide cooldowns when the error lacks a model dimension, skips still-cooled routes, and clears a model cooldown after a successful Gemini response. Chat diagnostics now include the provider error details and a dedicated Copy diagnostics control. Free-only / explicit paid authorization rules remain unchanged.
- Build187 CI run #299 succeeded: 24 test suites, 95 tests, zero failures/errors/skips. Debug APK: 45,701,194 bytes; SHA-256: `027540000324d98d9e8b26218ddabc7965b7858a792e88c7e448216d9b741e35`. APK artifact and patched source archive are labelled Build187 / 1.10.141. Device-level acceptance is still pending; next user test should copy diagnostics after a Gemini 429 to inspect the actual quota ID and retry window.

- Build188 / 1.10.142 implements the agreed ChatGPT-style NOUS chat redesign: dedicated chat navigation (history, new chat, options), revised empty state, centered readable message layout, distinct user/assistant presentation, response feedback controls, and a cleaner pinned composer. Existing Markdown/code/image actions, provider diagnostics, pinch zoom, voice, tools, attachments, Tips, and history are retained. The welcome screen is governed by a tested policy: show only for an idle, zero-message conversation; hide immediately when messages exist or generation is active. No new runtime dependencies.
- Build188 final CI run #304 successfully compiled and passed 25 test suites / 97 tests with zero failures, errors, or skips. Debug APK: 45,717,578 bytes; SHA-256: `51868b7d7c5826968f8f510f650b6fa26b0a1b892d43e4bd785b4d3c4fc9259a`. The empty-state policy also verifies that the welcome panel is hidden during active generation. Device acceptance remains pending. A follow-up Build188 CI run adds explicit busy/idle coverage to the empty-state policy before delivery.
- Research checkpoint (2026-12-01): official Android docs show Compose BOM 2026.11.01 / Compose 1.13 stable, Material 3 1.5.0 stable, DataStore 1.3.0 stable, and Biometric 1.4.0-rc01 (with 1.1.0 still the stable biometric release). Compose 1.13 calls for Kotlin 2.2+ and compileSdk 37.1; this source currently targets compileSdk 37. The UI build therefore keeps its known-good dependency graph instead of taking an unverified SDK/dependency jump. Re-evaluate this upgrade with compileSdk 37.1 and regression coverage before adopting it.
- Build189 / 1.10.143 adds owner-only app access: first-run 6–12 digit PIN registration; HMAC-SHA256 PIN/recovery verifiers using a non-exportable Android Keystore key; one-time recovery code with recovery-based PIN rotation; escalating lockout after repeated failures; lock on app stop/restart plus manual Lock NOUS in chat and other tabs; FLAG_SECURE while locked; and an active-owner-session requirement for PhoneCommandExecutor. No new runtime dependencies.
- Build189 final CI run #310 passed 26 test suites / 100 tests with zero failures, errors, or skips. Debug APK: 45,733,962 bytes; SHA-256: `e16687bc5484a2ec2af0ca423b3460472f7abeb152e4a8588df04cf22c178298`. Device acceptance is pending; the owner must create a PIN and safely store the recovery code on first launch after installing Build189.
- Next priority: temporary owner-granted guest sessions with explicit expiry and tightly restricted permissions. Guest mode must not expose owner history, provider settings/keys, linked accounts, memory controls, or phone/agent actions; guest conversations must not be persisted. Paid providers remain blocked unless the owner explicitly authorizes paid use.
- Then complete adaptive learning with privacy-preserving on-device feedback signals and reversible user-controlled UI changes; strengthen agent planning/tool execution with permission checks, progress/recovery, and verification; implement Google OAuth/Gmail as the first major connector with explicit approval before sending or modifying data; and finish modular packaging (optimized AAB plus dependable sideload APKs/optional feature delivery). Release signing remains deferred until official release preparation.

- Continue proving Fastest/Reasoning/Free Only behavior with multi-provider execution tests and real provider credentials.
- Build185's adaptive interface learner and quick-action ordering foundation are built and unit-tested; device-level acceptance is pending.
- After routing acceptance is complete, continue the agent roadmap: connect model tool-calling to trusted app-owned dispatch, task planning/progress/recovery, then Google OAuth/Gmail as the first major connector.
- The PDF edition of this blueprint is a separate deliverable and remains pending.

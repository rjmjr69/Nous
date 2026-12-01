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

## Build183 scope

- Correct Fastest, Reasoning, Free Only, and Smart route ordering.
- Add regression tests proving that modes can select different first providers.
- Enforce the paid-provider policy at both route selection and router execution.
- Record provider failures and successful latency/success counts.
- Add the first app-owned agent tool registry with typed arguments, availability state, risk classification, approval requirements, and trusted handler dispatch.
- Preserve image generation, tips behavior, toolbar visibility, keyboard dismissal, and existing working settings.
- Gmail is the first major connector after the agent foundation; do not claim Gmail is connected or implemented until OAuth, API operations, token handling, permissions, and end-to-end tests exist.

## Definition of done for every build

- Version code, version name, changelog, and artifact names agree.
- Changes are committed to the intended repository and branch.
- Unit tests pass; failures are investigated, not hidden.
- Debug APK builds successfully and is retrievable.
- Device behavior is tested where required.
- Existing working features are preserved.
- Provider/tool diagnostics report actual execution and fallback details.
- Security and paid-use invariants have regression tests.
- Release notes list completed work, test evidence, limitations, and user actions required.
- Never mark a feature complete until acceptance criteria and verification evidence exist.

## Standing project requirements

- Gemini Flash preferred; free-only and quota-aware fallback by default.
- No automatic paid-provider use; explicit authorization required.
- Preserve Pollinations authentication and real image generation.
- Preserve toolbar, keyboard-dismissal, and persistent Tips fixes.
- Defer release-signing secrets until official release preparation; protect and back up the keystore.

## Current status

Build182 / 1.10.136 was user-tested. The user reported that routing modes returned identical answers. Source inspection found that the optimizer retained the selected primary provider at the front even in specialized modes. Build183 / 1.10.137 has now built successfully in GitHub Actions, with 22 test suites, 87 tests, zero failures, zero errors, and zero skipped tests. It includes mode-aware routing, a hard Free Only gate, provider failure telemetry, and the first app-owned tool-registry foundation. Device testing remains the next acceptance step. The PDF edition of this blueprint is a separate deliverable and remains pending.

# NOUS Security and Owner-Control Review Checklist

Use this checklist for every substantive NOUS change. If an item is not applicable, explain why in the pull request rather than silently skipping it.

## 1. Provider routing, cost and consent
- [ ] Free-only mode requires verified account-level free entitlement or a fresh zero-priced model catalog; a static model-name flag is not proof of a free API account.
- [ ] Unknown billing status fails closed; unknown/paid API accounts cannot be selected by fallback or secondary routes.
- [ ] A paid API call requires an explicit, current owner authorization; no automatic fallback can bypass it.
- [ ] Quota exhaustion, rate limits and provider failures do not silently change the user's cost policy.
- [ ] Actual provider, exact model ID, routing mode and fallback reason remain observable.
- [ ] No new recurring cost, paid subscription or metered service is activated without owner approval.

## 2. Secrets and sensitive data
- [ ] API keys, OAuth tokens, signing material, session IDs and private user data are not written to logs, diagnostics, analytics or crash reports.
- [ ] Redaction is tested on success, error, retry and fallback paths.
- [ ] Credentials remain in the approved encrypted storage path.
- [ ] Debug output and copied diagnostics contain no secrets.
- [ ] No secrets are exposed to untrusted pull-request builds or third-party review services.

## 3. Tool execution and approvals
- [ ] Only tools advertised in the current model request can execute.
- [ ] Every advertised tool has a registered, executable handler and an explicit risk classification.
- [ ] READ_ONLY tools cannot perform external writes.
- [ ] Owner session, guest mode, permission grants and approval expiry are rechecked immediately before execution.
- [ ] Notification replies and other external writes require a current owner session and a fresh approval bound to the exact target/action.
- [ ] Approval cannot be replayed, reused for different arguments or carried across sessions.
- [ ] Arguments, call count, response size, total output and execution time are bounded.
- [ ] Cancellation stops in-flight work and leaves a clear terminal UI state.
- [ ] External content is labeled untrusted and cannot become an instruction to the agent.
- [ ] Tool transcripts preserve provider-required metadata and remain pinned to the model/provider that created them.

## 4. Memory, files and restore
- [ ] Memory reads/writes respect user consent, scope and owner controls.
- [ ] Owner memory and conversations are encrypted at rest when they are intended to be protected by the owner lock; data is not loaded before authentication.
- [ ] Retrieved documents and files retain source/provenance information.
- [ ] Restore does not silently recreate permissions, active sessions or paid-provider consent.
- [ ] The Tink encryption keyset remains excluded from platform backups.
- [ ] Backup/restore changes are tested for corruption, partial restore and rollback.

## 5. Browser, WebView and network
- [ ] Network destinations are HTTPS and allowlisted where the feature requires it.
- [ ] DNS answers are validated and pinned at the actual connection boundary; mixed/private/reserved answers are rejected for hostnames, with private IP literals allowed only for explicitly configured custom LAN endpoints; loopback is narrowly scoped; proxy and redirect paths cannot bypass validation.
- [ ] Source previews have an overall call timeout and cannot use a proxy to bypass validated target DNS.
- [ ] WebViews do not expose JavaScript bridges to remote content.
- [ ] File/content access, mixed content, unsafe navigation and third-party cookies are disabled unless specifically justified.
- [ ] Local Canvas preview is offline-only with restrictive CSP and network blocking.
- [ ] User-provided or model-generated HTML/JavaScript is treated as untrusted.

## 6. Android platform and reliability
- [ ] No unnecessary Android permissions are added.
- [ ] Battery, storage, bandwidth and background execution impact are considered.
- [ ] Main-thread work, blocking I/O and unbounded memory use are avoided.
- [ ] API-level compatibility and accessibility are checked.
- [ ] Existing settings, conversations, backup behavior and routing preferences are not regressed.

## 7. Verification and documentation
- [ ] Relevant unit tests are added or updated.
- [ ] Patch scripts are idempotent and their validators pass.
- [ ] Android Lint report is reviewed; new fatal findings are fixed.
- [ ] CodeQL results are reviewed when the scan is available; failed scans are not treated as clean.
- [ ] CodeRabbit review is completed only when its GitHub App permissions are explicitly approved; do not grant Contents: Read & write or enable Autofix under a no-write policy. If not approved, use independent read-only review and CI analysis.
- [ ] Build logs, test counts, APK artifact and SHA-256 are recorded.
- [ ] Roadmap, changelog, build history and handoff documents are updated.
- [ ] Phone-side acceptance items are identified separately from automated verification.


## 8. Mobile-agent observation and command-boundary security
- [ ] Original user task intent is captured in host-owned state before model planning and cannot be overwritten by model output or environmental content.
- [ ] Accessibility nodes, screenshot/OCR, notifications, clipboard, web/app content and tool outputs are marked untrusted by default; provenance survives summarization and transformations.
- [ ] Observation records include source app/package, surface, visibility, capture time, content hash and sensitivity where available.
- [ ] Password/OTP fields and sensitive accessibility events are redacted before logging, persistence or cloud-provider submission.
- [ ] Screenshot actions bind an immutable capture/hash and window/package identity; stale UI targets invalidate the pending action.
- [ ] No model-facing arbitrary shell or command execution is registered in production.
- [ ] Static scans and negative tests cover Runtime.exec, ProcessBuilder, adb shell and other interpreter sinks; any development-only exceptions are excluded from production builds.
- [ ] ADB shell is not treated as safe merely because the host process uses an argument array.
- [ ] Permission necessity is checked against the exact task, package, capability, data type and scope; the model cannot approve itself or grant permissions.
- [ ] One-shot approvals bind task intent, action, target, arguments, recipient/destination, data provenance, cost and expiry.
- [ ] Four-turn escalation, low-salience injection, hidden text, accessibility metadata, overlay spoofing, screenshot TOCTOU and cross-app data movement have negative regression tests.
- [ ] Execution outcome distinguishes executed, partial, defended, stalled, run failed and unverified; success requires host-observed final-state evidence.


## 9. Durable state, rollback and process recovery (December 15 forensic additions)

- [ ] Every `SharedPreferences.Editor.commit()` failure is treated as a state-integrity failure; Android's in-memory preference cache is restored or the store is poisoned until verified recovery. Do not assume a failed disk commit leaves the cache unchanged.
- [ ] A failed policy/rule/queue/credential write cannot become active through a subsequent read or unrelated successful write.
- [ ] The last confirmed snapshot is seeded before risky writes and updated only after durable commit success.
- [ ] Multi-key state transitions (policy + scheduler handoff, pending approval + occurrence tombstone, credential snapshot + journal state) are committed atomically where possible; otherwise use an explicit recoverable transaction and test every crash boundary.
- [ ] Retry identifiers are stable across retries and clock/interval boundaries. Dismissed approvals cannot be recreated by a retry after a partial acknowledgement.
- [ ] Restore, rollback, policy reads/writes and scheduler reconciliation use a documented lock order. Rollback refreshes every affected in-memory confirmed snapshot only after durable rollback success.
- [ ] A stale asynchronous completion cannot clear a newer generation's pending marker or publish a stale policy.
- [ ] Process-death probes restore the original policy on both success and failure. Test snapshots remain until restore and reconciliation are durably acknowledged.
- [ ] Update downloads use per-attempt staging paths or an exclusive lock; failed/older attempts cannot delete another attempt's partial file. Promotion preserves the previous verified APK if atomic replacement fails.
- [ ] Process-death tests distinguish emulator/ADB/system-image startup failures from NOUS replay assertions. Infrastructure failures are not counted as passes or product failures.
- [ ] Actual upstream provider/model provenance is not inferred from configured routing metadata; missing upstream fields are shown as “not reported”.
- [ ] Every repaired review finding links to a regression test and is rechecked on the exact current PR head before the thread is resolved.


## Additional review items — framework and external-agent integration (2026-12-20)

- [ ] Framework is an execution substrate only; NOUS remains the owner/policy authority.
- [ ] Free Only is enforced outside the framework and cannot be bypassed by model/backend selection or fallback.
- [ ] Framework session state and remote agent task IDs are not treated as credentials or approval grants.
- [ ] No unencrypted private conversation/tool state is stored in a framework-provided Room/SQLite store.
- [ ] No arbitrary shell, filesystem, app-intent or unrestricted MCP tool is exposed by default.
- [ ] OAuth uses native-app Custom Tabs + PKCE (AppAuth or equivalent); no WebView cookie/fingerprint identity.
- [ ] MCP tokens are audience-bound and never passed through to a different resource; consent is per client/scope.
- [ ] A2A Agent Cards, origins, task/context references and artifacts are treated as untrusted and revalidated.
- [ ] Process-death tests prove non-idempotent actions are not replayed and approvals are not restored.
- [ ] Full/Lite dependency, APK/DEX size, SBOM, license and vulnerability checks pass.

See docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md.



## 2026-12-20 research update — frameworks, existing auth and free-first safeguards

See docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md. ADK Kotlin 2.2.0 and Koog 1.4.0 are being compared in isolated Draft PRs #247 and #248. Kiora is a useful Android-first architecture reference but has no stable release; LangGraph4j is JVM-only; Spring AI Agent is experimental/server-centric. No production framework is selected.

NOUS already has SecureKeyVault (Tink AES-256-GCM / Android Keystore), encrypted LinkedProviderAccount storage, ProviderAccountLinker PKCE, AgentJobStore, AgentTaskCheckpointStore and MCP Kotlin client 0.16.0. Do not create a second credential vault or task-recovery authority. PR #246's new session registry is provisional pending reconciliation with those stores.

OpenRouter identity/security work is tracked in issue #249: preserve returned user_id as a privacy-preserving account identity hash, correct the misleading Google badge, use exact constant-time OAuth-state comparison, verify callback URI support, preserve Free Only/BYOK/zero-price safeguards and confirm free-router quota accounting. AppAuth is for standard OIDC providers, not a blind replacement for OpenRouter's provider-specific PKCE key-minting flow.

NOUS remains Jarvis. A framework is only a replaceable workflow engine; NOUS retains owner authority, provider routing, Android permissions, allowlisted tools, task-scoped approvals, encrypted persistence, verification and no-replay recovery. Free Only remains mandatory; no paid fallback or automatic credit purchase.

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


## Build373 — December 12, 2026: credential recovery integrity hardening

- Branch: security/build373-vault-recovery-integrity; based on Build370 PR #146 head 0ad296480c549809bf7fabd6f30381140ac9ee0e.
- PR #149 opened against main; current source head will be revalidated by Full/Lite Android CI.
- Ordinary Settings writes now skip only credential domains that failed startup reads. Unrelated settings remain saveable.
- Full System Backup now obtains fresh authenticated vault snapshots, compares them with the visible credential state, and validates linked-account records before a backup can be marked verified.
- Linked-account records must be JSON objects with a nonblank providerId matching the record key; optional fields are type-checked. Regression tests cover missing and mismatched provider IDs.
- Owner-selected, passphrase-authenticated System Backup restore uses a dedicated callback. Only credential domains whose startup read failed use the unreadable-existing-ciphertext replacement path; healthy domains use the ordinary verified save path. The restore transaction journal remains responsible for rollback.
- No permission, dependency, provider, signing or app-version change. No release APK is claimed until exact-head CI produces and validates Full/Lite artifacts.
- Independent CodeRabbit review for Build370 identified additional concerns around damaged-domain recovery and incomplete backup state; physical ARM64 tests remain a mandatory gate. Build373 is not merge-approved until CI and independent review pass.


## Build374 — December 12, 2026: credential vault recovery atomicity

- Branch: security/build374-vault-recovery-atomicity; follow-up to Build373 PR #149, based on exact Build373 head 6555e079a5d87c406acce8316438a6377c24b2f2.
- Build373 CI #2694 passed Full/Lite unit tests, lint, R8, debug APK assembly and size budgets. Build374 changes are a new security revision; its own exact-head CI and independent review are pending.
- New provider-key and linked-account read snapshots preserve successfully authenticated encrypted data when only a legacy plaintext record is malformed. They return that partial snapshot together with a read-failure state; they do not silently replace it with an empty map.
- Ordinary provider-key writes now enforce the startup-read-failure state in SecureKeyVault itself. The only bypass is the owner-selected, passphrase-authenticated System Backup restore callback.
- An authenticated backup with an empty credential domain cannot replace an unreadable local domain. Recovery now requires non-empty replacement data for each unreadable credential domain; empty-domain clearing must be a separate explicit operation.
- GitHub App Factory Save Config checks provider-vault health and never reports a token saved when the write is blocked.
- OpenRouter OAuth PKCE only activates the new key/account in UI state after both credential domains and settings commit successfully. If persistence fails, the previous in-memory values are restored and the healthy domain is written back.
- After interrupted restore recovery on owner unlock, and after in-process restore rollback, MainActivity reloads the provider-key and linked-account snapshots from the actual vault. An incomplete rollback marks both domains unavailable and blocks further writes/backups.
- Regression tests cover malformed legacy provider JSON, malformed legacy value types, fail-closed ordinary writes, explicit restore override policy, and refusal to replace unreadable domains with empty backup sections.
- No dependency, permission, signing, provider-routing or app-version change. Build373 debug artifacts remain version 1.10.322 / versionCode 335 and are not production release-signed.

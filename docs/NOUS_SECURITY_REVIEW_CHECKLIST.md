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
- [ ] DNS answers are validated and pinned to the actual connection; mixed/private/reserved answers are rejected, and every redirect is independently validated and pinned.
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


### Build255 evidence note — 2026-12-05

Build255 is implementing the owner-memory/conversation-at-rest checklist item using the existing SecureKeyVault/Android Keystore/Tink primitive. Patch application passed; run #873 exposed a validator failure caused by a stale-write bug in portable-memory backup. The patcher was corrected and run #878 is pending; Android tests and CodeQL are not yet verified, so the checklist item above remains unchecked until all automated checks and physical device upgrade/restore acceptance are complete. Build255 gates memory/conversation reads behind owner unlock and clears memory in guest/locked states. Residual follow-up: provider-key and linked-account hydration still needs a separate pre-authentication audit; legacy chat_history is migrated on first successful owner unlock.

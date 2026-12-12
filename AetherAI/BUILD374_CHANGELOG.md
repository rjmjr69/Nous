# Build374 — credential vault recovery atomicity

**Branch:** security/build374-vault-recovery-atomicity  
**Parent:** Build373 PR #149 exact head 6555e079a5d87c406acce8316438a6377c24b2f2  
**Scope:** Close the remaining Build373 independent-review findings around App Factory writes, partial legacy-read failures, empty backup replacement, owner-lock recovery after process death, and OAuth persistence reporting.

## Findings and fixes

1. **GitHub App Factory Save Config bypassed the Settings guard.** The action now checks provider-vault readability and does not write or report a token saved when the vault read failed. SecureKeyVault's ordinary provider-key writer also enforces the read-failure flag, so the guard is not only a UI convention.
2. **Malformed legacy JSON could hide a valid encrypted provider-key map.** New provider-key and linked-account snapshot readers return the authenticated encrypted data together with a failure marker when only the legacy plaintext record is malformed. UI state retains the readable encrypted credentials; ordinary writes and backup export remain blocked until recovery.
3. **An authenticated but empty backup could erase a damaged credential domain.** Recovery now validates the credential counts from the authenticated backup section before merging local entries. Existing local keys can no longer make an empty backup appear nonempty. It preserves the unreadable local domain instead of replacing it with an empty map/object.
4. **A process death after writing restored credentials but before restore commit could leave stale UI state after rollback.** Owner unlock now runs pending rollback recovery and then reloads both credential domains from the actual vault. In-process restore rollback does the same. An incomplete rollback marks both domains unavailable, blocking ordinary writes and backup export.
5. **OpenRouter OAuth could report success when persistence was skipped.** The OAuth flow now checks the durable result of both credential-domain writes and settings commit. It activates the new key/account in memory only on success; otherwise it restores the previous UI state and attempts to roll back any healthy domain that was partially written.

## Tests added

- Authenticated encrypted provider keys remain present in the snapshot when legacy JSON is malformed or contains non-string values.
- Ordinary provider-key writes are rejected while startup read failure is active.
- Only the verified restore path may override the unreadable-existing-vault guard.
- Empty backup sections cannot replace unreadable credential domains; non-empty authenticated recovery remains allowed.

## Validation gates

- Exact-head Full/Lite unit tests, lint, R8, APK assembly and size budgets.
- Confirm GitHub App Factory cannot write or report token success when provider-vault health is false.
- Confirm OpenRouter OAuth failure does not activate an in-memory token and restores any healthy partially written domain.
- Confirm process-death rollback reloads actual credential state before owner consumers resume.
- Confirm backup export remains blocked while either domain reports a read failure or the aggregate rollback state is incomplete; verify backup-only counts cannot be satisfied by local merged credentials.
- Independent CodeRabbit review and physical ARM64 testing for damaged ciphertext, backup restore, interrupted restore rollback, reboot and restart.

No dependency, permission, provider-routing, signing or app-version changes are intended.

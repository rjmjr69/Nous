# Build374 security review record — December 12, 2026

## Review source
CodeRabbit review of Build373 PR #149 after Build373 exact-head CI #2694 passed. The review identified four remaining security/reliability paths.

## Risk register

| Finding | Risk | Build374 mitigation | Verification |
| --- | --- | --- | --- |
| GitHub App Factory Save Config bypassed Settings read-failure guard | A token could be written or reported saved while the provider vault was unreadable | Vault-health callback plus SecureKeyVault-level write policy | Unit policy tests; manual App Factory failure-state test |
| Malformed legacy provider JSON could discard a valid encrypted snapshot | Existing encrypted keys could be omitted from recovery merge | Snapshot readers preserve authenticated encrypted data and return a failure marker for the malformed legacy record | Regression tests for malformed JSON and non-string legacy values |
| Empty authenticated backup could replace an unreadable domain | Restore could erase credentials when the backup section was empty | Require non-empty data for every unreadable domain; otherwise abort and preserve local data | Unit tests for empty/non-empty recovery domains |
| Process-death rollback left stale in-memory credentials | UI consumers could continue using pre-rollback state after storage was reverted | Reload provider and linked-account snapshots after owner unlock recovery and in-process rollback; mark both domains failed if rollback is incomplete | Exact-head tests plus physical process-death/owner-unlock testing |
| OAuth could claim success after a skipped/failed credential write | Token could remain only in memory and be reported as linked | Require durable success from both credential writes and settings commit before activating the token; restore prior UI state and attempt rollback on failure | Manual OAuth success/failure and vault-unreadable tests |

## Security invariants
- An unreadable vault domain is never treated as an empty domain.
- Ordinary Settings and App Factory writes cannot override an active startup read failure.
- Only the explicit owner-selected, passphrase-authenticated restore callback may replace unreadable ciphertext.
- Empty backup data cannot replace an unreadable credential domain.
- Backup export requires fresh authenticated reads and exact visible-vault snapshot agreement.
- After rollback, consumers reload the actual persisted credential state before continuing.
- OAuth success is reported only after durable encrypted persistence succeeds.

## Remaining acceptance gates
Build374 exact-head Full/Lite CI and independent review are pending. Physical ARM64 acceptance is still required for damaged vaults, empty/malformed backups, owner restore, process death between restore write/commit, rollback on unlock, OAuth persistence failure and App Factory Save Config.


## Independent-review follow-up — December 12, 2026

The latest CodeRabbit findings on PR #150 were verified and corrected on the branch:

- **Backup-only recovery counts:** `onRestoreCredentials` now receives counts from `cleanRestoredKeys` and `restoredLinked`, computed from the authenticated backup section before local maps are merged. Existing local credentials cannot satisfy the nonempty-backup requirement.
- **Incomplete rollback export:** the UI checks the aggregate credential-vault health state before reading credentials for export. An incomplete system-restore rollback blocks a "verified" backup even if both credential domains can still be read. The check is centralized in `SecureKeyVault.requireBackupExportAllowed`.
- **Regression coverage:** `SecureKeyVaultReadPolicyTest` now tests the incomplete-rollback export gate. Existing empty/nonempty recovery-domain tests continue to cover the recovery rule.
- **Documentation references:** the branch now includes the branch-pruning audit and historical README/cleanup archives referenced by its inventory and cleanup report.

The fixes are committed on the Build374 branch. Exact-head Android CI run #2703 was in progress at the latest check; CodeRabbit re-review was requested. These are not merged or device-accepted yet.


## Cold-start recovery review finding — December 12, 2026

A follow-up independent review found that the startup recovery notice was shown when App Lock was disabled, but its failure state was not copied into the aggregate vault-health predicate. Successful reads of provider keys and linked accounts could therefore make the export gate appear healthy while an interrupted system-restore journal still required recovery.

Correction:
- Added `SystemRestoreRecoveryResult(notice, incomplete)` and `recoverPendingSystemRestoreResult`, preserving the legacy notice-returning API for existing callers/tests.
- Startup now records incomplete recovery in `startupSystemRestoreRecoveryFailure` before Compose initializes, including App-Lock-disabled launches. The owner-unlock flow also consumes the typed result instead of classifying failure from notice-string fragments.
- Initial aggregate vault health and subsequent vault reloads retain this failure.
- The failure is cleared only after the authenticated restore transaction commits and its rollback snapshot is cleared.
- Added Robolectric coverage for successful rollback status and an unreadable encrypted rollback journal.

The previous review thread is addressed on this branch. Exact-head Full/Lite CI is required before merge; physical device and owner acceptance remain separate.


## Successful retry and failure-state separation — December 12, 2026

A further review found that a cold-start rollback failure could remain latched after the owner later unlocked and a retry successfully completed. The owner-unlock flow now clears the recovery-specific failure before reloading credential snapshots, then recomputes aggregate health from fresh provider-key and linked-account read results.

- System-restore rollback failure is now tracked separately from credential-domain read failures.
- Incomplete rollback continues to block credential writes and backup export.
- Successful retry clears only the rollback failure; it does not erase genuine provider/linked-account read failures.
- The same recovery result type is used for App-Lock-disabled startup and App-Lock-enabled owner unlock.

Exact-head Full/Lite CI and independent review are required before merge.

## Additional independent-review corrections — December 12, 2026

- OpenRouter key and OAuth PKCE completion record are now committed together in one encrypted SharedPreferences transaction and read back before the session is activated. This removes the prior partial-write/unchecked-compensation window between the two credential domains.
- Incomplete system-restore rollback is now applied before the credential reload. The reload returns no provider credentials while rollback health remains unresolved, preventing consumers from using values from a partially restored vault.
- A successful rollback/recovery clears the prior recovery failure before fresh credential snapshots are reloaded.
- Backup recovery nonempty counts are sourced from the decrypted backup-only maps (cleanRestoredKeys and restoredLinked), not the merged UI maps. This review item was already satisfied by the current call site and is retained as a regression invariant.
# Build233 Test / Research Report

**Status:** Design/research-only; no production source change or APK build yet.

## Research and inspection
- Read Build228 encrypted workspace design and status.
- Inspected Build197 and Build212 backup patchers and Build228 patcher/validator.
- Inspected the baseline SecureKeyVault implementation for existing PBKDF2/AES-GCM export/import parameters.
- Read NIST SP 800-132 full text through Scite (two pages).
- Read SafetyPin: Encrypted Backups with Human-Memorable Secrets full text through Scite.
- Retrieved official Android Keystore, AOSP Keystore, Tink AndroidKeysetManager, Tink keysets and AndroidX DataStore AeadSerializer sources through Firecrawl.
- Reviewed Firebase Android SDK issue #8392 as a real-world backup/keyset restoration failure report.

## Results
- Research/design: complete for architecture proposal.
- Production source validation: not run.
- Unit tests: not run.
- CodeQL / Android Lint: not run.
- APK build/artifacts: not applicable yet.
- Physical-device test: pending.

## Next gate
Inspect exact Build228 workspace-store APIs and current backup restore transaction before implementing. No assumption that the generic workspace preference payload already includes the encrypted Research Workspace snapshot.


## Authenticated backup envelope v4

The Build233 implementation now also upgrades new system backups to `nous_system_backup_v4`. The existing v3 wrapper was inspected and found to use PBKDF2-HMAC-SHA256 (310,000 iterations) and AES-256-GCM without authenticating the wrapper header as AAD. Build233 v4 binds the format, schema, backup type, KDF name/iterations, cipher, purpose, salt and nonce as GCM associated data. New exports require a 20-character passphrase; v1/v2/v3 restore remains supported.

The v4 test suite includes tampered-header rejection, KDF-bound checks, short-export-passphrase rejection and v2/v3 compatibility. See the design and research docs for NIST SP 800-132, NIST SP 800-38D and OWASP sources. CI is still running; no verification claim until all jobs pass.

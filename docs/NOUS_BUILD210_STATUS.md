# NOUS Build210 — Restore Reliability and Owner Unlock

Target: NOUS 1.10.164 / versionCode 210

## Scope
- Replace silent conversation-restore exception swallowing with a structured report: imported, duplicates, malformed, failed, total.
- Keep duplicate conversations intact and report them rather than overwriting.
- Report zero imported records as zero; never show generic success for an empty restore.
- Persist only the READ URI grant from OpenDocument import. Do not request WRITE on a read-only picker grant.
- Commit restored preference files synchronously and fail visibly if persistence fails.
- Add regression coverage for the restore report model.
- Owner PIN: persist only the PIN digit count as non-secret metadata; auto-submit only when the exact known digit count is reached. Existing installations with no length metadata use the keyboard Done action and learn the length only after successful verification. Never probe partial PINs or increase failed-attempt counters from partial input.

## Security constraints
- PIN material remains protected by the existing Android Keystore HMAC flow.
- PIN digits, hashes, salts, recovery codes and backup plaintext are never logged.
- Wrong PIN and lockout policy remain unchanged.
- Restore decryption and record import remain distinct outcomes.

## Validation status — CI passed

- Workflow run: https://github.com/rjmjr69/Nous/actions/runs/47005254337 (run #442)
- Source commit used by the build: `a286622b05c73fd011ce75f017b97b1a84c03f4d`
- Build: NOUS 1.10.164 / versionCode 210
- Unit tests: 44 suites, 182 tests, 0 failures, 0 errors, 0 skipped
- APK: 45,979,722 bytes (43.85 MiB)
- APK SHA-256: `58d5ed254bd1925933ba180bb0701b0a3a0915195f1df8a99a7d273384483113`
- APK artifact ID: `15671678373`
- Diagnostics/test-report artifact ID: `15671818200`
- Source archive artifact ID: `15672207509`

CI compilation and automated unit tests passed. This is not yet device acceptance: owner must install Build210 and verify (1) a real backup restore imports the expected records and reports accurate counts, and (2) PIN unlock works as intended. On a legacy installation without stored PIN-length metadata, the first unlock uses the keyboard Done action; after successful verification, later unlocks auto-submit at the known PIN length.


## Owner phone acceptance feedback — 2026-12-02

The owner installed Build210 and confirmed the app upgrade succeeded. Two acceptance failures remain:
- Provider API keys still do not appear after restoring the encrypted System Backup.
- The legacy PIN flow requires one initial manual submission; after that first successful unlock, subsequent correct PIN entries auto-unlock. Owner accepts this behavior; no further PIN change is required.

These are confirmed device-reported defects; Build210 CI success must not be represented as device acceptance. Build211 adds synchronous encrypted-key persistence plus read-back verification so a credential restore cannot be reported successful unless the saved provider-key map can be decrypted and compared with the restored credentials. PIN behavior is accepted as-is: the first successful unlock on a legacy installation may require manual submission; subsequent correct entries auto-unlock. No additional PIN work is planned. Existing PIN security/lockout policy is unchanged.

Build211 validation is pending. Workflow run #448: https://github.com/rjmjr69/Nous/actions/runs/47008308834

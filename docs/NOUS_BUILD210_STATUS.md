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

## Build211 verified CI result — 2026-12-03

- **Version:** NOUS 1.10.165 / versionCode 211.
- **Branch:** feature/build211-restore-keys-pin-autounlock.
- **Workflow:** [Run #448](https://github.com/rjmjr69/Nous/actions/runs/47008308834) — SUCCESS.
- **Source commit built:** 254a570513198fe4f398044ac8b4e42185fd9b93.
- **Tests:** 45 suites; 185 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,979,722 bytes (43.85 MiB); SHA-256 `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`.
- **APK artifact:** 15673432828; diagnostics artifact 15673432818; source artifact 15673574147.
- **Device acceptance:** pending owner retest of API-key restore. CI validates build and automated tests, not Android document-picker/Keystore behavior on the phone.

## Build212 — linked credential persistence hardening

Branch `feature/build212-credential-restore-roundtrip`; target NOUS 1.10.166 / versionCode 212. Adds synchronous encrypted linked-account writes, post-restore linked-account read-back verification, and encrypted System Backup credential round-trip/wrong-passphrase tests. Workflow run #451: https://github.com/rjmjr69/Nous/actions/runs/47011134722 — in progress at documentation time.

## Build212 verified CI result — 2026-12-03

- **Version:** NOUS 1.10.166 / versionCode 212.
- **Branch/source:** feature/build212-credential-restore-roundtrip; source commit f7e70a8c39cd46c6929164e07ac4d55bac945cb1.
- **Workflow:** [Run #451](https://github.com/rjmjr69/Nous/actions/runs/47011134722) — SUCCESS.
- **Tests:** 46 suites; 187 tests; 0 failures; 0 errors; 0 skipped. New encrypted backup round-trip and wrong-passphrase tests both passed.
- **APK:** 45,979,722 bytes (43.85 MiB); SHA-256 `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`.
- **Artifacts:** APK 15674259019; diagnostics 15674986310; patched source 15674139199; original source archive 15675775412.
- **Device acceptance:** owner must still test a backup containing API keys and linked accounts on the phone. CI cannot prove Android Keystore/document-picker behavior on a real device.

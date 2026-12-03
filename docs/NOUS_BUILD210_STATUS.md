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

## Validation status
Pending corrected Build210 CI. Device-level backup/restore and PIN flow acceptance remain pending.

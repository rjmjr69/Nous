# Build331 changelog — authenticated backup manifest identity

- V4 backup import now requires the authenticated payload manifest to exist.
- Require authenticated manifest `formatVersion=4`, `product=NOUS` and `backupType=FULL_SYSTEM_BACKUP` to match the authenticated envelope.
- Preserve V2/V3 legacy import compatibility.
- Add independently AES-GCM-authenticated fixtures proving mismatched product and backup type are rejected after successful authentication.
- No change to backup KDF, AES-GCM parameters, backup categories, credential export or restore side effects.

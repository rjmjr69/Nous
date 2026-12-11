# Build332 changelog — 1.10.319 (versionCode 332)

## Authenticated backup payload preflight

- Adds a metadata-only preflight report for decrypted V4 backups before any restore transaction can mutate owner data.
- Validates linked-account JSON, conversation JSON, workspace JSON and nested restore category types.
- Rejects malformed authenticated payload structures before the restore workflow begins.
- Caps imported conversation records at 500, matching the existing durable rollback journal's imported-conversation tracking limit.
- Reports category counts and malformed conversation counts without exposing credentials, connector tokens, preference values or conversation text.
- Preserves V2/V3 import compatibility; strict structural preflight is applied to authenticated V4 backups only.
- No new dependency, permission, backup type, export field, credential flow or restore side effect.

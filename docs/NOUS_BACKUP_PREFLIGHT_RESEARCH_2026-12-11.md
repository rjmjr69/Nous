# Build332 research — authenticated backup payload preflight

Date: December 11, 2026

## Finding

Build331 closes an important V4 identity gap by verifying the authenticated manifest's product, backup type and schema against the authenticated outer envelope. A further gap remains between authenticated bytes and the shape expected by downstream restore code: the outer AES-GCM authentication proves integrity relative to the passphrase and AAD, but it does not prove that every nested payload field has the type and structure the restore workflow expects.

The restore UI uses decrypted values to update credentials/settings, conversation history, trigger rules, connector tokens, preferences and Research Workspace records. The restore transaction has rollback protections, but malformed nested data should be rejected as early as possible, before mutation and before rollback work is needed.

## Research basis

OWASP recommends validating syntax and semantics, enforcing size limits before parsing, validating nested objects and arrays, and rejecting invalid data before business processing. It specifically warns against treating successful parsing or validation of only outer fields as sufficient. Android's security guidance likewise recommends validating data received from files, networks and IPC. JSON RFC 8259 permits implementations to set limits on text size, nesting depth, number range and string length.

Sources:
- https://cheatsheetseries.owasp.org/cheatsheets/Input_Validation_Cheat_Sheet.html
- https://developer.android.com/privacy-and-security/security-tips
- https://www.rfc-editor.org/rfc/rfc8259#section-9

## Design decisions

- Preserve V2/V3 compatibility by applying strict structural preflight only to authenticated V4.
- Keep validation in the decrypt/import boundary so no caller can receive a structurally invalid V4 `RestoredVaultData` object.
- Return only category counts, warnings and generic error strings. Never return or log secret values, tokens, preference values or conversation content.
- Validate nested category types that downstream restore methods consume.
- Bound conversation count to 500 because the existing durable rollback journal refuses to track more than 500 newly imported conversation IDs. A preflight rejection avoids reaching that transaction limit halfway through a restore.
- Continue to warn-and-skip malformed individual conversation records, matching existing `restoreAllConversationsDetailed` behavior; do not silently reinterpret them as valid conversations.
- Keep preflight read-only. It does not alter the existing owner confirmation, category selections or rollback transaction.

## Scope limit

This is not yet a new two-step visual preview screen. The metadata report is available to the host and is enforced before restore begins; a future UI change can present it for owner review after a separate product/design decision. No new permissions, backup types, background behavior or automatic restore are introduced.

# Build331 changelog — 1.10.318 (versionCode 331)

## Authenticated backup manifest consistency

- V4 backup import now requires the authenticated payload manifest to identify product NOUS, schema version 4 and the full-system backup type matching the authenticated envelope.
- Rejects a validly encrypted payload whose internal manifest claims another product or backup type, rather than trusting contradictory metadata.
- Preserves legacy V2/V3 import compatibility.
- Adds independently constructed AES-GCM fixture coverage for valid metadata, wrong product and mismatched backup type.
- No new dependency, permission, backup category, secret export or restore side effect.

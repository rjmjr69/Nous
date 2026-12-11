# Build334 changelog — authenticated backup payload preflight

- Add metadata-only `BackupPreflightReport` counts for credentials, linked accounts, settings, conversations, trigger rules, pending actions, connectors, preference files/values and Research Workspace records.
- Validate authenticated V4 payload object/array/string shapes before restore UI handoff or restore mutation.
- Reject malformed JSON, malformed nested categories and more than 500 conversations; report malformed individual conversation records as warnings consistent with restore behavior.
- Never include credential values, connector tokens, preference values, conversation text or workspace content in the report.
- Preserve V2/V3 compatibility and existing V4 authenticated manifest identity checks.
- No new permissions, dependencies, credential flow, restore side effects or background execution.

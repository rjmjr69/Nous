# NOUS Build319 status — December 10, 2026

## Candidate

- Branch: integration/build319-mainline-provenance-summaries
- Base: Build308 PR #58 / feature/build308-owner-action-outcome-review.
- Version: 1.10.306 / versionCode 319.
- PR will be opened after initial source and exact-head CI review.

## Implemented

- AgentProvenanceLedger now preserves every distinct origin/sensitivity descriptor for the same value hash instead of last-write-wins.
- AgentActionAuthorizationEnvelopeFactory keeps all distinct descriptors for a value and includes them in deterministic canonical hashing.
- Per-task bounds: 128 value hashes, 256 provenance descriptors; overflow clears that task's provenance so future resolution becomes UNKNOWN.
- AgentTaskExecutor captures verified provenance for USER_DIRECT, APP_PRIVATE, CONNECTED_SERVICE, EXTERNAL_CONTENT, TOOL_OUTPUT, MODEL_GENERATED and UNKNOWN sources.
- Both original source descriptor and host-generated observation reference are recorded.
- Observation references are deterministic hashes of step/field identity, not raw field names.
- Model summary inherits most restrictive parent sensitivity and visibility.
- Summary origin is MODEL_GENERATED; UNKNOWN ancestry remains UNKNOWN.
- Added bounded transitive parent-first lineage resolution, max depth 32; missing parents fail closed.

## Tests added

- Same value from PUBLIC and SECRET sources retains both descriptors independent of insertion order.
- Authorization envelope preserves multiple descriptors for one value hash.
- Descriptor overflow fails closed to UNKNOWN.
- Summary inherits SECRET sensitivity and HIDDEN visibility from parents.
- Multi-level lineage resolves parent-first.
- Connected-service origin remains distinct; missing lineage is rejected.

## Research

See docs/NOUS_BUILD309_PROVENANCE_RESEARCH_2026-12-10.md. OWASP LLM01:2026 warns that retrieved content, tool output, memory and intermediate summaries can carry indirect prompt injection; provenance labels are useful metadata but not a complete security boundary. Deterministic tool authorization and action-specific owner approval remain mandatory.

## Validation

- Build309 exact-head Full/Lite tests, Android Lint and APK assembly pending.
- Physical-device acceptance remains separate.
- No new tool, permission, provider, paid behavior, background execution, external-write scope, automatic retry or release signing.

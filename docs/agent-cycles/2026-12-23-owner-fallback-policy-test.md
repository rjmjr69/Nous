# Owner fallback preference regression coverage — 2026-12-23

## Context
Issue #263 requires AICore/GenAI failures to recover to an eligible route without treating Free Only, speed or reasoning mode as permission to override an owner's explicit fallback preference. The current #210 integration branch already uses `OwnerFallbackPolicy.resolve` in MainActivity and preserves a saved `automatic_fallback` value; this PR adds the missing focused regression coverage rather than duplicating the production implementation.

## Tests added
- Saved owner opt-out (`false`) remains false even when automatic recovery default is true.
- Saved owner opt-in (`true`) remains true even when the automatic default is false.
- An unset owner choice uses the automatic recovery default, both true and false.

## Scope
Only `ProviderStartupSelectionPolicyTest.kt` and this work note. No provider routing implementation, credentials, model downloads, permissions, or UI behavior changed.

## Validation
Parent PR #210 head: `bf58ac5eff380c2da5412e2352d3ba150400f8b5`.
Exact-head Full/Lite CI, Docs hygiene and Agent Continuity are pending after PR creation. Galaxy S23 device acceptance remains separate and is not claimed by these unit tests.

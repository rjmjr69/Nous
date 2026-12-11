# Build342 — encrypted capability grants and atomic one-time authorization

**Date:** December 11, 2026  
**Branch:** security/build342-encrypted-capability-grant-store  
**Status:** Encrypted DataStore store, policy tightening and tests added; exact-head CI pending.

## Included
- Encrypted, bounded DataStore persistence for NOUS capability grants using SecureKeyVault and a dedicated purpose key.
- Missing store defaults to no grants; existing empty, malformed, oversized, or unsupported-schema files fail closed with CorruptionException.
- Supports persistent deny, temporary deny, one-time task-bound allow, temporary allow and persistent allow.
- One-time grant is atomically marked consumed in the same DataStore transaction that authorizes it, before the caller may execute a side effect.
- Expired temporary denies remain denied until an owner changes policy.
- Android OS access is revalidated as an independent requirement; a persistent NOUS grant cannot override OS revocation.
- Tightens policy: capabilities marked requiresPerActionApproval need explicit per-action approval even with persistent grant. A valid task-bound one-time grant is itself the single-action approval.
- Tests cover serialization, corruption, default deny, temporary expiry, per-action approval, task binding, atomic one-time consumption and OS revocation.

## Security boundary
This PR adds the durable grant store and authorization transaction but does not yet route every device executor through it or provide the owner permission UI. Do not treat it as complete enforcement until every side-effect boundary consumes this API and tests prove denial there. Only an owner-authenticated UI may call setGrant or removeGrant; AI/model output must never write grants.

## Next
Build343: owner permission center UI, Android runtime/special-access status readers, and executor-level enforcement with explicit owner authentication and audit evidence.
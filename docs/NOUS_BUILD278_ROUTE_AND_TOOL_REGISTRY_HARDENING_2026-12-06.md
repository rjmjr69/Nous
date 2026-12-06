# Build278 — Route optimizer and agent tool registry hardening

**Target proposal:** NOUS 1.10.232 / versionCode 278  
**Base:** Build276 commit 9680a08df1cf38c78c8a78a424457d5a9bf858e2  
**Status:** Isolated security workstream; source findings confirmed against current ci/ Kotlin review copies. Not yet proven to be the exact production source path.

## Confirmed findings in current review copies

### ci/QuantumRouteOptimizer.kt
- FASTEST and REASONING rank all eligible provider routes without first excluding missing-key routes or text-only routes for image requests.
- SMART preserves an eligible primary, but when the configured primary is ineligible it falls back to eligible.first(), not a deterministic lowest-cost route.
- Missing telemetry defaults to RouteTelemetry(recentSuccesses=1), granting unearned reliability credit.
- Reasoning matching uses substring checks (for example, "pro" can match unrelated model IDs).
- String.format uses the process default locale.
- Quantum/Hamiltonian names are compatibility-era names for classical scoring; Boltzmann weights do not optimize the route order.
- Free-tier eligibility uses ProviderRoute.isFreeTier; its derivation from live endpoint/account price metadata must be traced before changing it.

### ci/AgentToolRegistry.kt
- execute accepts userApproved: Boolean rather than an invocation-bound approval capability.
- catch(Exception) can consume CancellationException and exposes error.message to the model.
- Registration availability is snapshotted before handler dispatch, creating a permission-revocation TOCTOU window.
- LOCAL_WRITE is not included in requiresApproval; policy needs explicit review.
- NUMBER accepts all Number values, including non-finite Float/Double values.
- STRING has no length bound; schema lacks enum/range/pattern constraints.
- AgentToolSpec has no cost classification in this copy.

## Required correction design
1. Compute hard eligibility before scoring: credential/account authorization, requested modality, free-only policy, endpoint price certainty, provider health and explicit owner authorization for paid routes.
2. Treat UNKNOWN price/billing as ineligible under Free Only. Do not equate a missing key with free access.
3. Preserve a valid configured primary in SMART; otherwise select a deterministic minimum-cost eligible route with stable provider/model tie-breaks.
4. Represent telemetry absence as unknown/neutral; do not award a success bonus without observations.
5. Match model capabilities through catalog metadata or exact normalized tokens/IDs.
6. Format diagnostics with Locale.ROOT or Locale.US.
7. Rename classical scoring in a future API-compatible migration; do not break callers in this hardening patch.
8. Replace bare approval boolean with a host-minted, opaque, one-use grant bound to invocation ID, tool, canonical argument digest, target, destination, cost/risk and monotonic expiry.
9. Rethrow CancellationException; return bounded sanitized failure codes/messages.
10. Revalidate availability and permission immediately before dispatch; handler should enforce its own protected capability as a second boundary.
11. Apply schema constraints for finite numbers, min/max, string length, enums, required/unknown keys and bounded serialized argument size.
12. Make LOCAL_WRITE policy explicit: private ephemeral local edits may be low risk; backups, workspace writes, credential changes and exports require exact approval.
13. Add explicit cost classification (FREE_VERIFIED, PAID, UNKNOWN) to tool definitions and default UNKNOWN to blocked where cost policy applies.

## Test matrix
- FASTEST/REASONING never select keyless, unauthorized, modality-incompatible or disallowed-cost routes.
- Free Only blocks UNKNOWN pricing and paid endpoints even during fallback.
- Missing telemetry is neutral; observed reliability changes score as expected.
- Substring false positives are rejected.
- Locale output uses decimal dot.
- Fallback is deterministic under input-order permutation.
- Approval replay, wrong tool, changed args, expired token, wrong invocation and concurrent double-use are denied.
- Cancellation propagates; internal exception details are not returned.
- Permission revoked between lookup and dispatch is denied.
- NaN, infinities, huge strings, out-of-range values and unknown enum values are rejected.
- LOCAL_WRITE risk tests and cost-unknown fail-closed tests.

## Integration caution
The repository's current Android source is still reconstructed from NOUS-v1.10.132-Build178.zip plus overlays/patch scripts. These ci/ Kotlin files are reviewable copies and may not be the exact source injected into the app. Before declaring any fix shipped, trace the copy-to-overlay path, patch the canonical source archive or replace the archive architecture, and add a validator that proves the production source contains the same fix. No main merge or release claim from a CI mirror-only change.

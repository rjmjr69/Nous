# OpenRouter Free Models Router quota guard

**Status:** Incorporated into consolidated Build395 candidate PR #280.  
**Base:** main at `40a2357c6f42c8086fbd89515502a6fa19c1250c`.

## Finding

The local account quota guard originally reserved requests only for model IDs ending in `:free`. OpenRouter's `openrouter/free` alias also routes only to free models, but it did not match that suffix check. Alias requests could therefore bypass NOUS's local preflight daily and 20-per-minute quota reservation even though upstream OpenRouter limits still applied.

## Repair

- Added one canonical `isFreeModelId` policy for named `:free` variants and the exact `openrouter/free` alias.
- Applied it in both the quota manager and OpenRouter request preflight.
- Added regression coverage proving the alias shares daily exhaustion and the persisted 20-RPM window with named free variants.
- Paid models remain outside the free-model quota guard and remain subject to the separate Free Only / paid-spend policy.

## Validation

Exact-head Full/Lite CI, process-death, docs hygiene, continuity, SBOM/OSV and release workflow checks are required on PR #280's final head. No separate PR #260 merge is required after this fix is validated in the consolidated candidate.

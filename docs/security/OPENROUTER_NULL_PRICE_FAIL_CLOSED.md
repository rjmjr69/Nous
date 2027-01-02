# OpenRouter null pricing component fails closed

## Security rule
For catalog-backed model IDs, a model is Free Only eligible only when the prompt and completion prices and every present additional pricing component are valid numeric zero values. An explicitly present additional pricing component whose value is JSON null is not evidence of zero cost; the model is classified UNKNOWN and blocked from catalog-backed Free Only routing. Absent additional fields are not classified as unknown. The explicit `openrouter/free` model ID is a separate higher-level classification exception and may be labelled FREE without catalog pricing; endpoint-level routing checks remain separate safeguards.

## Change
- `OpenRouterModelCatalog.parseCatalog` classifies explicitly null additional pricing values as UNKNOWN rather than skipping them. It continues scanning later fields so a positive price still classifies the model as PAID, regardless of field order.
- The existing parser already rejects malformed numeric strings and negative values; positive additional prices remain PAID.
- Regression coverage includes `future_fee: null`, a null field preceding a positive surcharge, and invalidation of persisted catalog classifications created before the new classification version.
- The persisted catalog now carries a classification version. On restore, an absent or outdated version invalidates the cached catalog so an older FREE result cannot remain trusted for the remainder of the 12-hour cache window.

## Scope
This is a focused fail-closed catalog parser fix. It does not alter owner paid authorization, quota enforcement, provider routing or OpenRouter OAuth. Exact-head CI and independent review are required before merge.

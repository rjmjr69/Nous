# OpenRouter null pricing component fails closed

## Security rule
A model is Free Only eligible only when all known pricing components are valid numeric zero values. If the catalog includes an additional pricing component whose value is JSON null, NOUS cannot prove that component is free. The model must be classified UNKNOWN and blocked from Free Only routing.

## Change
- `OpenRouterModelCatalog.parseCatalog` now classifies null/absent additional pricing values as UNKNOWN rather than skipping them.
- The existing parser already rejects malformed numeric strings and negative values; positive additional prices remain PAID.
- Regression coverage adds `future_fee: null` alongside the existing metered-string future price case.

## Scope
This is a focused fail-closed catalog parser fix. It does not alter owner paid authorization, quota enforcement, provider routing or OpenRouter OAuth. Exact-head CI and independent review are required before merge.

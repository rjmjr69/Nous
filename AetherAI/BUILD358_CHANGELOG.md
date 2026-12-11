# Build358 — OpenRouter paid-budget invalid-state hardening

**Branch:** `security/build358-openrouter-paid-budget-invalid-state-guard`  
**Base:** current main

## Finding
The paid-budget policy rejected NaN/infinite spend and invalid budgets, but a negative monthly spend was finite and could pass the below-budget comparison. Negative spend is invalid state and must never authorize paid routing.

## Change
- `OpenRouterBudgetPolicy.shouldBlockPaid` now fails closed for negative monthly spend.
- Added regression coverage for negative, NaN and infinite spend, plus NaN/infinite budget.
- Free-only and explicit paid authorization rules remain unchanged.
- No provider request, API key, model routing order, budget setting or paid-use permission is changed.

## Acceptance
Full/Lite tests, lint, APK size and source verification on exact PR head. Manual provider tests must confirm paid dispatch remains blocked on malformed/negative ledger state.

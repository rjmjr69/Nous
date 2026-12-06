# Build290 — OpenRouter provider intelligence

## Implementation
- Free-only requests use provider.only with the verified endpoint allowlist, allow_fallbacks=false and zero max_price caps. They no longer send provider.order, which bypasses OpenRouter's adaptive routing.
- OpenRouter Smart mode leaves provider selection to the default adaptive router.
- Fastest mode explicitly requests provider.sort=latency. In Free Only + Fastest, the sort applies only within the verified free endpoint allowlist.
- Requests opt in to X-OpenRouter-Metadata: enabled.
- Actual provider/model attribution now falls back to the selected endpoint in openrouter_metadata when the top-level response omits provider.
- Added regression tests for allowlist-only behavior, Smart/Fastest semantics, and selected-endpoint attribution.

## Safety
- Free-only still requires explicit BYOK-disabled confirmation.
- No provider outside the verified zero-priced endpoint allowlist can be selected in Free Only.
- allow_fallbacks=false and zero price caps remain enforced.
- Paid routes remain subject to existing explicit authorization and budget preflight.

## Validation
Run #1356 passed on exact PR head: Full/Lite tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics all succeeded. Physical-device and live-route acceptance remain required.

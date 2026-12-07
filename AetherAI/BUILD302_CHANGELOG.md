# Build302 — OpenRouter endpoint health intelligence

**Version:** 1.10.289  
**Version code:** 302  
**Base:** Build301 OpenRouter credential redirect hardening

## Changes

- Parse provider status and available endpoint health telemetry from the official OpenRouter endpoint catalog.
- Preserve 5-minute, 30-minute and 1-day uptime percentages.
- Preserve p50/p75/p90/p99 latency and throughput telemetry for the 30-minute window.
- Persist and restore optional health metadata while remaining backward-compatible with existing cached endpoint records.
- Reject invalid, non-finite, negative or out-of-range metric values without discarding otherwise valid price metadata.

## Safety and routing invariants

- Health telemetry is informational only in Build302; it does not change route ordering or provider selection.
- Health data cannot make a paid, unknown-priced, stale or tool-ineligible endpoint eligible.
- Existing complete zero-price verification remains unchanged.
- Raw provider status codes are retained without guessing undocumented enum meanings.
- Existing credential redirect rejection and timeouts remain intact.
- No new permissions, network destinations, background tasks, paid API use or external writes.

## Validation required

- Exact-head Full/Lite unit tests.
- Android Lint.
- Full/Lite debug APK assembly and version metadata verification.
- Source archive and diagnostics artifacts.
- Review Build301→Build302 stacked diff.
- Phone acceptance remains separate.

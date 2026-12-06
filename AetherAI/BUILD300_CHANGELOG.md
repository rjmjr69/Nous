# Build300 — OpenRouter privacy disclosure refinement

**Version:** 1.10.287  
**Version code:** 300  
**Base:** Build299 Signal Loom Work Center activity polish

## User-visible changes
- Explains that NOUS sends request-level ZDR and data-collection-denial preferences.
- Discloses that account-level ZDR-only settings are not verified by NOUS and Safety Retention may remain available.
- Clarifies that OpenRouter ZDR applies to inference routing, not external tools.
- Mentions the provider-documented narrow CSAM and legal-preservation exceptions.
- Keeps standard privacy mode wording distinct from strict-privacy mode.

## Tests
- Adds policy-level coverage for all material strict-privacy disclosure elements.
- Confirms standard privacy mode does not claim strict privacy.

## Safety
- No routing behavior, provider permissions, cost policy, Android permissions, external writes or background execution changed.
- Existing zdr=true and data_collection=deny request fields remain unchanged.
- No account-level privacy state is inferred or claimed.

## Validation
- Exact-head Full/Lite unit tests, Android Lint and Full/Lite debug APK assembly required.
- Phone acceptance required for readability at 320/360/393 dp, large text and TalkBack.


## Integration sync note

- Synced the latest Build299 Work Center base and its CI trigger update before continuing Build300 privacy disclosure work.


## Base synchronization note

- Integrated the latest Build299 Work Center polish and validation checkpoint before Build300 privacy disclosure testing.

# Android Intent Capability Adapter — Design

**Date:** 2026-12-17  
**Status:** Owner-approved Phase 2 implementation increment.

## Existing-code finding

DeviceCapabilities.kt already contains app-owned wrappers for ACTION_DIAL, ACTION_CALL, Maps geo search, Clock alarm list, SMS composer/direct SMS, settings, installed-app discovery and package launching. NousAgentToolRuntime.create registered only private notes, web search and bounded source preview. The interoperability gap is registry integration, not a need for another Android intent framework.

## First supported capabilities

1. nous.android.maps.open — bounded plain-text place/address query; launches the existing geo search.
2. nous.android.dialer.open — strict phone-number normalization; launches ACTION_DIAL only.
3. nous.android.clock.open — launches ACTION_SHOW_ALARMS only.

## Authorization and risk

All three capabilities are host-registered READ_ONLY and FREE. They are executed only through AgentToolRegistry and the existing owner/guest session checks. They add no manifest permission and no external dependency. The tool descriptions explicitly distinguish opening an app from performing the underlying action.

## Input and output contracts

- Maps query: trim; 1–160 characters; reject ISO control characters; treat all input as search text, never as a URL or raw Intent.
- Dialer: trim; at most 32 input characters; accept digits and standard + - ( ) . whitespace only; normalize to 3–20 digits with at most one leading plus. The dialer opens for owner review; no call is placed.
- Clock: no arguments; show the alarm list only.
- Result output records only the exact Android action and whether Android accepted the intent. It excludes phone numbers and map query contents.
- Verification checks SUCCEEDED, intentAccepted=true, and the exact expected action. This confirms Android accepted the handoff, not that the user completed navigation or a call.

## Implementation

AndroidIntentCapabilityAdapter receives injected launch functions so validation and registry behavior can be tested without mocking Android framework services. Runtime composition supplies the existing DeviceCapabilities wrappers. No dependencies or new permission declarations are required.

## Explicit exclusions

No direct calls, SMS read/send, contact access, settings changes, arbitrary package launch, document mutation, permission grants or background service execution. Each requires its own scoped risk model, owner approval, permission minimization and independent verification.

## Acceptance

- Invalid inputs never call the Android launcher.
- Valid values normalize and launch only the intended action.
- No adapter can launch a direct call or arbitrary URL.
- Owner lock/guest state blocks registry execution.
- Tool results are verified only for the matching action and accepted handoff.
- Full/Lite tests, lint, R8, process-death and size checks pass on the exact integration head.

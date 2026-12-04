# Build234 Changelog

**Target:** NOUS 1.10.188 / versionCode 234

## Added
- Owner-only, read-only Capability Explorer entry inside the existing Explore screen.
- Capability status, risk, cost, connection and permission display.
- Deterministic display policy and research-only draft prompt.
- Build234 patcher, source validator and workflow CI integration.

## Reused
- Build206 integrated capability catalog and gap resolver.
- Build229 trusted intent/observation boundary.
- Existing Compose/Material components and Explore tab.

## Security
- No capability-state mutation, permission grant, add-on installation, paid API use or tool execution from the Explorer.
- Guest/locked sessions receive no capability inventory.
- Research shortcut creates a draft requiring owner review.

## Verification
Build234 CI run #670 is in progress. No APK or full CI success is claimed yet.

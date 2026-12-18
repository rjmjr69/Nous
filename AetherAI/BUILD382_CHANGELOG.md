# NOUS Build382 — Android-native task execution foundation

**Version:** 1.10.328  
**Version code:** 382  
**Status:** Draft candidate stacked on Build381 recovery PR #238. Not merged, not owner-device accepted, and not an install-over-Build380 package.

## Mission alignment

This build advances the Android-first, free-first JARVIS mission. It adds no external AI provider, paid API, cloud dependency, model download, or Android permission. The first task adapters use Android intents already supported by the app.

## User-visible behavior

- Explicit Maps search requests are routed through the app-owned unified capability catalog and durable task executor.
- Opening the Android Clock alarm list uses the same trusted execution path.
- The UI reports the verified handoff result. It does not claim navigation began or that an alarm was created.
- Other phone commands—including calls, SMS, settings and accessibility automation—remain on their existing guarded/confirmation paths.

## Architecture and security

- Added capability origin, protocol, execution-location, data-egress, trust and modality metadata to the existing capability descriptor.
- Added a stable read-only capability snapshot over the existing AgentToolRegistry. The initial execution catalog contains only built-in local tools; remote providers, MCP/A2A and connected services are excluded.
- Added a narrow execution bridge that re-resolves current metadata, requires exact capability identity and descriptor equality, enforces local device execution and built-in trust, checks the active owner, validates arguments, and delegates to the existing AgentTaskExecutor.
- Added host-owned Maps, dialer and Clock intent adapters. This first UI route exposes only Maps and Clock; dialer execution remains on its existing call-confirmation flow.
- Maps accepts bounded plain text and launches an ACTION_VIEW search; it does not start turn-by-turn navigation or share device location.
- Clock opens the alarm list; it does not create, change or delete alarms.
- Result verification checks that Android accepted the exact expected intent action. This is not represented as proof that the user completed a downstream action.
- Owner session, guest isolation, approval inbox, task checkpointing, cancellation and result-verification authorities remain app-owned.

## Tests

- Capability analyzer tests cover explicit local-execution, source, risk and data-egress constraints.
- Unified catalog tests cover deterministic sorting, source failure reporting and duplicate-ID fail-closed behavior.
- Bridge tests cover stale metadata, exact-ID mismatch, unsupported descriptor types, owner availability and verified execution.
- Android intent adapter tests cover input validation and exact action verification.
- Router tests prove only Maps and Clock are sent through this first native bridge; calls, messages and device mutations remain on their existing paths.

## Resource and compatibility constraints

- No new dependencies or manifest permissions.
- No new AI provider calls or paid usage.
- No model download.
- No continuous background work.
- The Build380 signing incompatibility remains unresolved: Build382 inherits Build381's signing baseline and must not be installed over Build380. Keep Build380 protected until the original private signing key is recovered or the owner explicitly approves a verified migration/reinstall.

## Required validation

- [ ] Exact-head Full/Lite unit tests and Android lint.
- [ ] Exact-head APK assembly, R8, size budgets, SBOM and OSV.
- [ ] Exact-head process-death/no-replay, docs hygiene and continuity.
- [ ] Inspect APK package/version/signing identity and provenance.
- [ ] Resolve Build380 signing compatibility before any in-place update claim.
- [ ] Physical Android device acceptance of Maps/Clock handoffs and Q&A regression checks.
- [ ] Independent review and mainline integration.

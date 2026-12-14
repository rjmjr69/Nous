# Android Agent Bridge — implementation log

**Branch:** `feature/android-agent-bridge-20261212`  
**Base main:** `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`  
**Build number:** not assigned; no app source/version change yet.

## Current evidence
- Existing AppFunctions exposure policy and tests were merged previously (Build350 / PR #122).
- Existing AppFunctions 1.0.0 + KSP + testing dependency proof was merged previously (Build359 / PR #131).
- Existing MCP client dependency is already present.
- Existing NOUS tool registry includes free read-only `nous.web_search` and `nous.fetch_source_preview`.
- No generated AppFunction service or manifest registration is present in current main manifest.
- No Connected Apps preview enrollment or Gemini tester verification is claimed.

## This branch
- Adds the architecture, security contract, existing-foundation inventory, research sources, phased implementation sequence, tests and owner gates.
- Implements an API-36+ generated AppFunctions service for the two existing public read-only research tools.
- Registers the generated service behind Android's `BIND_APP_FUNCTION_SERVICE` permission; no `EXECUTE_APP_FUNCTIONS` permission is requested.
- Adds a default-off owner setting in NOUS Settings. The service rechecks the setting, owner session, registry handler, allowlist, free cost and read-only policy before dispatch and checks owner state again before returning results.
- Only bounded public web-search excerpts/citations and HTTPS source previews are returned. Private notes, chats, credentials, contacts and write tools are not exposed.

**Current code state:** implemented on this branch; exact-head CI and device registration testing are still required. No Connected Apps/Gemini preview availability is claimed.

## Next exact implementation action
Open a draft PR and run exact-head Full/Lite unit tests, lint, KSP generation, R8, APK size, SBOM/OSV and AppFunctions compile checks. Fix every compile/test/security finding on this branch, then add AppFunctions device tests for API 36+ registration, owner lock, guest session and toggle-off behavior. Do not claim Gemini availability until Connected Apps preview enrollment and tester verification.

## Phase A implementation update — 2026-12-12

### Implemented on this branch (not yet CI-verified)
- Added KSP AppFunctions entry-point service `NousAppFunctionService` with two disabled-by-default functions:
  - `searchPublicWeb(query)` → routes to the existing `nous.web_search` handler through `NousAgentToolRuntime.executeReadOnlyCall`.
  - `previewPublicSource(url)` → routes to the existing `nous.fetch_source_preview` handler through the same owner-authorized executor.
- Added serializable, bounded output types; no private chat, notes, credentials, linked accounts, contacts, local files or device actions are exposed.
- Added explicit input checks: 3–500 character query, no control characters, HTTPS only, no embedded URL credentials, default port only, 2,048 character maximum.
- Added a process bridge that reuses the Activity's existing GuestSessionManager and runtime; cold service starts lazily construct the app runtime with a fresh (non-persisted) guest manager.
- Reuses `NousAppFunctionExposurePolicy` and registry executable checks before dispatch. The executor independently repeats owner-session, guest-session, read-only, argument, result and provenance checks.
- Connected-assistant toggle now enables/disables generated AppFunctions through Jetpack `AppFunctionManager`, and the existing preference remains default-off.
- Manifest now references the KSP-generated service and app metadata; added `res/xml/app_metadata.xml`.
- Added query/URL input-policy regression tests.

### Exact commits
- `c85f99ec415ef837f11eef71fe18a98a37288954` service entry point
- `10d1fe1d180c128dd8c8255cc49687add73c16a8` manifest metadata
- `d5cbe8fbe177f98105795988a1015cae8f560547` app metadata
- `bcb962308153ed572b0381d1f2c39aa6e05c596d` Activity runtime sharing
- `1ecf5ddb0bd596fc5fd7717f443aa8f9a8134129` owner toggle to dynamic AppFunctions enablement
- `c121db188467343a6aa670aae4b07b641b86cf10` exposure policy enforced at bridge
- `76c4851ca86c7a0332457f2ce3ab412a6607e04d` input validation
- `be05368582f072a21e96935c8c11b51471a82462` input tests

### Known verification gates
- KSP-generated identifier names and service schema must be confirmed by Android CI; the toggle references generated IDs.
- Compile, unit tests, lint, Full/Lite APK build, generated assets, manifest merger and dependency/security scans are not yet confirmed.
- AppFunctions device invocation on Android 16+ is pending; no Gemini Connected Apps enrollment is claimed.
- Owner setting currently controls function metadata state and invocation gate; owner lock/guest changes always fail invocation closed. Metadata disable on every owner-lock transition remains a follow-up hardening item.

## Exact-head CI diagnosis and correction — 2026-12-12

- Android CI run `49024601931` on the previous exact head failed at Kotlin compilation: unresolved reference `BaseNousAppFunctionServiceIds`.
- Root cause: the assumed generated-ID class name was not emitted under that source-level name by the pinned AppFunctions KSP compiler.
- Correction: use the documented stable function identifier format `<fully-qualified-enclosing-service-class>#<methodName>` for `AppFunctionManager.setAppFunctionEnabled`, matching the official ADB execution identifier format. IDs now target `BaseNousAppFunctionService#listAvailableResearchFunctions`, `#searchPublicWeb`, and `#previewPublicSource`.
- This is a compile-fix only; the service remains disabled by default and runtime authorization checks are unchanged.
- New exact-head CI must verify the identifiers are accepted by AppFunctionManager and that all three functions are generated/indexed.


## Phase A security review remediation — 2026-12-12

The first exact-head Android CI #2847 and process-death recovery #206 passed before this remediation. CodeRabbit identified three inline functional issues and four architecture risks; the source was checked and the following corrections were made on the same feature branch:

- AppFunctions cancellation now propagates rather than being converted to an availability failure.
- Both known-free public research tool specs declare `estimatedCostMicros = 0L`; unknown-cost tools remain excluded by the exposure policy.
- Connected-assistant revocation is persisted before platform registration reconciliation; enablement is persisted only after platform registration succeeds.
- Revocable caller authorization is checked at the task executor's final pre-dispatch boundary and again before a bounded result is returned.
- Assistant read-only calls opt out of the owner's shared durable task checkpoint recorder, so research lookups cannot evict interrupted owner work from the 20-record recovery history.
- Added a regression test proving that a revoked dispatch guard prevents handler invocation.

Commits: `3280ee369e0f91c515039a2da74218a4926a87c5`, `e80fdf8daae4c9dc7aa20c871dd706f432e8e764`, `cd6408dbbf9d5b7325a4deeb4075b7d61ca5c8dd`, `cc69868288d6b1afc3dd6012fcb5a316670fdd49`, `5f89e8ee6beeb17e76e8737f90ae5b8717124fd7`, `2aeea02261eb3dd185334d557dded9f9d3ffcde7`, `a7f2c5a97a16f045f552d3d912cadc65a566a161`, `a65b73a3954b941af8fbf69a775af9359f0649dd`, `61210666e36917cc00d2ed7fff9329e1a655cb86`, `320f92caa5ab7c3a9a139acde5a3f3bf7a99d25e`.

### Final handler-entry revocation hardening — 2026-12-12

- Review reconciliation showed that an executor-level check immediately before calling the registry still left a narrow validation/journal interval before handler entry.
- Added `preDispatchAuthorization` to `AgentToolRegistry.execute`; the registry evaluates it after its final owner/guest/permission/availability checks and immediately before invoking the handler. Exceptions fail closed; coroutine cancellation propagates.
- `AgentTaskExecutor` passes the caller's revocable authorization callback through to the registry. Existing callers retain the default allow behavior, while AppFunctions calls supply the live owner/consent/runtime predicate.
- Added `revokedCallerAuthorizationBlocksAtFinalRegistryDispatchBoundary` to prove a revoked caller cannot enter the handler.
- Exact commits: `ce79548a62f7a2ba9d7acd704b19cadf8805d5be`, `e1027a8c593c1bb72eda0a516f089ed88eb967cd`, `293cca99bcbad5b3992fea59a5a5a0d7fe93d17c`, `3c82aa365086b72d5c3981f6ec7b64e020d00a1a`.
- Exact-head Android CI run #2872 and process-death run #222 were started for head `3c82aa365086b72d5c3981f6ec7b64e020d00a1a`; results must be checked before merge.

**Validation status:** the passing #2847 run predates these changes. New exact-head CI, KSP-generated schema/manifest inspection, Full/Lite tests, lint, R8, size budgets, SBOM/OSV and process-death tests are required. Android 16+ device registration, caller invocation, opt-out during active retrieval, guest isolation and owner-lock behavior remain owner/device gates.


### Stale enable/disable race and source-preview isolation — 2026-12-12

A follow-up CodeRabbit security review found that an older enable operation could complete after a newer disable request and restore the opt-in preference. The bridge now:
- serializes platform registration changes with a coroutine mutex;
- increments a request generation for every toggle/lifecycle reconciliation;
- immediately forces in-process authorization closed for each new request;
- persists opt-out before suspending platform operations;
- allows an enable to persist only if its generation is still current after all registrations succeed;
- ignores stale UI completions and reports failed opt-out persistence;
- clears opt-in and best-effort disables all three registrations after a current enable failure.

Also fixed source-preview checkpoint isolation (both public search and preview now opt out of owner task checkpoints) and added a regression test that free tools with missing price estimates remain hidden.

Relevant commits: `89fa2bdba245715d3027309c421a42faf50e1d54`, `d087b94a707914789c455466dcdd556c9aebd535`, `078d1c07d9f044eafbb9c812513d19a5e929bf16`, `6873c99cfc6854cbc75f8d0f7ff0570fe47570b7`, `58ce1136b9750d269b03d6d04739a373e7cd69c9`, `e510c291a7164592a4b946eb6106060cfd27566b`.

No current-head CI pass or APK is claimed until the newest commit's Android and process-death workflows finish.


### Availability race regression coverage — 2026-12-12

- Extracted the monotonic `AppFunctionAvailabilityGeneration` gate and added tests proving a newer disable invalidates an older enable completion and a newer enable invalidates an older disable completion.
- Request generations are checked by the serialized bridge before platform changes and before enabling consent is committed. The UI ignores stale completions.
- Source preview now passes `recordOwnerCheckpoint = false`, matching public search.
- The CodeRabbit inline threads for explicit zero-cost estimates, accurate return-path documentation, preview checkpoint isolation and stale enable completion were replied to and resolved after source verification.
- Exact source/test commits: `33a669bbcb3ba90114a84f7cd3129ece96d8bdb8`, `d6cae85060bb7720ab837293646b0ae41566d5ac`.
- Latest code-head Android CI #2884 and process-death run #234 are in progress; docs and ledger commits will advance the branch, so only the final exact-head run can authorize merge.

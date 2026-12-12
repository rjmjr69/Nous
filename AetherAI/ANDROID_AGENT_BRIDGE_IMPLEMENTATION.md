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

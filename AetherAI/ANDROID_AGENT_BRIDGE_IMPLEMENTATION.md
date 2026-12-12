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

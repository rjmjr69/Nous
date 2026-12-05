# Build247 Research Report — Quota Router Regression Fixture Repair

**Date:** 2026-12-05  
**Branch:** `feature/build247-quota-router-test-fixture-fix`  
**Base:** verified Build245 commit `66a7d70739126e259ff362ce985d6b00cf6faf28`  
**Target:** NOUS 1.10.201 / versionCode 247

## Build246 failure diagnosis

The Build246 workflow completed its source patch and source validator, and the APK assembly stage succeeded. The Full/Lite unit-test stage failed at Kotlin test compilation. The log identifies unresolved references to `seedFreeModels`, `FakeProvider`, `routes`, and `options` in `OpenRouterAccountQuotaFallbackTest.kt`.

Inspection of the Build246 patch shows the cause: it appended new test methods after the file's closing class brace. Those methods therefore became top-level functions and could not access the fixture class's private helpers or nested fake provider. The CI retries reproduced the same compile error, so this was deterministic source placement—not transient dependency throttling.

## Build247 correction

- Starts from the verified Build245 branch, not the failed Build246 branch.
- Reapplies the two Build246 limit-source-to-router integration tests.
- Inserts them immediately before the test class's final closing brace.
- Keeps the existing class fixture helpers and fake provider in scope.
- Adds source validation for unique test markers, placement and Free Only assertions.
- Keeps both tests explicit about `freeOnlyMode = true` and `allowPaidApi = false`.
- Does not add a paid route or relax Free Only policy.

## Verification gates

The source patch/validator are preliminary. Build247 is not verified until Full and Lite APK assembly, Full and Lite unit tests, CodeQL, and artifact metadata complete successfully. Device acceptance remains separate.

## Penpot integration note

Penpot's hosted MCP path requires a remote-MCP-capable client, owner authorization, and an open Penpot file explicitly connected to MCP. The current ChatGPT tool inventory has no Penpot MCP connector, so direct canvas operations are not currently available here. Do not expose the MCP key in chat or repository files. See official instructions: https://help.penpot.app/mcp/ and https://github.com/penpot/penpot/blob/develop/docs/mcp/index.md.

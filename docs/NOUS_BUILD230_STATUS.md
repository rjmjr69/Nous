
## Cross-branch integration note — December 4

Build235 now has a separate CI-verified capability catalog and cost-aware task planner. It does not yet implement Build230's exact-scope AgentCapabilityRequirement/grant callback. The two controls are complementary: Build230 exact-scope grants are not action approvals and do not authorize paid use. Proposed Build236 may port this branch's exact-scope requirement model into the Build235 capability planner and the Build231/Build233 backup/security baseline. This branch remains unchanged and isolated pending a reviewed integration plan.

## Run #660 — FULL CI PASSED

- Workflow run ID `47271208697` / run #660 completed successfully.
- Build229 baseline and Build230 patcher/validator passed.
- Android compilation and unit tests passed: **59 suites / 285 tests, zero failures, zero errors**.
- CodeQL passed; Android Lint completed successfully.
- Debug APK: **46,110,706 bytes**.
- APK SHA-256: `b8bfccfd7cdce3b2cd4e8a9e0ab70fe0c62c262c80512d901432ef720fc8b2aa` (verified against extracted APK).
- Dropbox artifacts verified:
  - `/NOUS/Builds/APK/Build230-Permission-NOUS-1.10.184-run660.zip`
  - `/NOUS/Builds/Source-Archives/Build230-Permission-source-run660.zip`
  - `/NOUS/Builds/Diagnostics/Build230-Permission-diagnostics-run660.zip`
- Debug build only; not release-signed or device-tested. Owner-facing grant storage/UI, Android runtime permission mapping and nested workflow/retry tests remain follow-on work.

---

# Build230 — Least-Privilege Capability Requirements

**Branch:** `feature/build230-permission-necessity`  
**Baseline:** CI-verified Build229 (1.10.183 / code 229)  
**Target:** NOUS 1.10.184 / versionCode 230  
**Purpose:** Host-owned, exact-scope capability declaration and authorization gating for agent tools.  
**Status:** Full CI passed in run #660; artifacts verified in Dropbox. Device acceptance pending.

## Implementation

- Adds `AgentCapabilityRequirement` with a narrow scope, owner-facing rationale and data sensitivity.
- Adds a bounded policy (maximum 16 requirements per tool).
- Rejects wildcard and broad scopes such as `*`, `device`, `owner`, `admin`, `root` and `system`.
- Requires a meaningful rationale for every declared capability.
- Evaluates only exact owner-granted scopes; no wildcard or implicit scope inheritance.
- Extends `AgentToolSpec` with explicit capability requirements, separate from descriptive `capabilityTags`.
- Adds an app-host-owned grant callback to `AgentToolRegistry`, default-deny for tools that declare new permission scopes.
- Blocks execution when a required scope is missing or invalid.
- Filters model-advertised read-only tool definitions by the active owner's exact grants.
- Existing registered tools with no new capability requirements remain unchanged; the patch does not silently break the current public read-only web tools.
- Adds unit tests for exact grants, missing grants, broad/wildcard denial, rationale requirements, duplicate scopes and requirement-count bounds.

## Security boundary and limitations

- The grant callback defaults to false. A future host-owned settings/approval surface must supply persisted grants; models and add-ons must never be able to mint them.
- This build does not yet provide a user-facing permission manager, Android runtime permission mapping or durable grant store.
- A capability grant is not an action approval. External writes, destructive operations, financial actions and paid use still require the existing separate exact-action approval controls.
- No add-on may request `owner`, `admin`, `system`, `device` or wildcard authority.
- The feature remains separate from the Build230 encrypted workspace portability branch and Build230 adaptive GUI exploration branch; all are isolated forks and must not be merged without review.

## CI history

- Run #657 initially failed before Kotlin compilation because the patcher wrote its regression test using an undefined `test` variable instead of `tests`. This was a patcher defect, not a Kotlin failure.
- Corrected in commit `b4b71fc0afd5526818663e389aee464c4a5a486c`.
- Run #660 / ID `47271208697` is currently in progress. At last inspection, Build230 patch application and the Android APK/unit-test tasks had passed; CodeQL, lint and artifact verification were still running.
- Do not mark CI verified until run #660 completes successfully and the artifacts are inspected.

## Next

1. Finish run #660 and inspect test/diagnostic artifacts.
2. Add the owner-facing grant store/UI only in a separate, reviewed follow-up.
3. Add negative tests for nested workflows, worker retries, guest mode, stale grants, session changes, and attempted permission widening.
4. Integrate exact capability requirements into task intake and Build206's capability-gap analyzer after a reviewed merge plan.


## Final CI verification — December 4, 2026

<badge>CI PASSED</badge> GitHub Actions run [#660](https://github.com/rjmjr69/Nous/actions/runs/47271208697) completed successfully. The workflow applied the Build230 capability patch, passed the static validator, compiled the Android APK, passed the complete unit-test task, passed CodeQL and completed Android Lint. All four artifacts uploaded successfully.

- Target: NOUS 1.10.184 / versionCode 230
- APK SHA-256: `b8bfccfd7cdce3b2cd4e8a9e0ab70fe0c62c262c80512d901432ef720fc8b2aa`
- APK size: 44 MiB (44,? bytes; diagnostics report exact file size)
- Unit tests: 285 passed; 0 failures; 0 errors; 0 skipped
- APK artifact: `15811593645`
- Diagnostics artifact: `15811900160`
- Patched source artifact: `15811930100`
- Base source archive artifact: `15810124182`
- Dropbox APK: `/NOUS/Builds/APK/Build230-Permission-NOUS-1.10.184-run660.zip`
- Dropbox source: `/NOUS/Builds/Source-Archives/Build230-Permission-source-run660.zip`
- Dropbox diagnostics: `/NOUS/Builds/Diagnostics/Build230-Permission-diagnostics-run660.zip`

Android Lint completed with advisory findings under the configured baseline. Build230 is **CI-verified only**: no physical-device acceptance, release signing or release publication has occurred. This supersedes the earlier run-in-progress status above.

# NOUS Research & Engineering Workspace — Build207 Design

**Target:** NOUS 1.10.161 / versionCode 207  
**Branch:** `feature/build207-research-workspace`  
**Status:** Implementation staged; CI verification pending.

## Purpose

Provide an owner-controlled place to organize investigations, engineering work, decisions and source evidence. This is the first practical project-workspace layer for the broader capability-engineering loop; it is not yet an autonomous web crawler, code execution environment, or module installer.

## Existing-code research and reuse

- The app already uses SharedPreferences plus org.json for small, bounded local records (for example, trigger, memory, provider-account and conversation metadata). Build207 follows that established pattern and adds no runtime dependency.
- `SecureKeyVault.serializeWorkspaceData` already supports an allowlisted set of preference files in the encrypted System Backup. Build207 extends that existing allowlist with `nous_research_workspace` so project records participate in the current backup/restore path.
- `LocalCodeSandbox` was inspected. It deliberately supports only deterministic math, JSON formatting, hashing/encoding and basic statistics; it is not a general-purpose source-code sandbox. Build207 does not misrepresent it as one.
- The existing agent task executor and tool registry are app-owned execution foundations, but the research-project checklist is not wired to autonomous tool execution in this milestone.

## Data model

- **Project:** stable ID, title, goal/description, status, created/updated timestamps.
- **Research task:** project ID, title, objective, acceptance criteria, status and timestamps.
- **Evidence record:** project ID, source title, public HTTP(S) URL, source kind, notes, review state and capture timestamp.
- **Review states:** unreviewed, reviewed, conflicted and outdated. Saving a URL never marks it verified.

## Runtime behavior

- New Research item in the owner navigation; guest sessions remain restricted to Chat by the existing navigation guard.
- Create/select projects, add tasks and acceptance criteria, track task status, record source URLs and notes, mark evidence reviewed or conflicted, open a source link, and hand the current project context into Chat.
- Collection and field limits bound local storage. URL validation accepts only HTTP/HTTPS URLs with a host and rejects embedded credentials and non-web schemes.
- Malformed stored JSON fails closed to an empty workspace. Orphaned task/evidence records are discarded during normalization.
- The workspace uses app-private SharedPreferences. These records are not encrypted at rest by this feature; users must not put credentials or secrets in notes. Existing encrypted System Backup inclusion is separate from local-at-rest encryption.

## Explicit non-goals for Build207

- No automatic source retrieval or claim of independent source verification.
- No autonomous generated-code execution, network shell, arbitrary script runner, package installation or production module activation.
- No OAuth consent, special Android permission grant, paid service, or external side effect.
- No new third-party runtime dependency.

## Acceptance criteria

1. Research tab is visible to the owner and unavailable in guest mode.
2. Projects, tasks and source evidence survive process/app restart.
3. Evidence URL validation rejects file/javascript/credential-bearing URLs.
4. Collection limits and normalization reject orphaned records and bound stored content.
5. Malformed persisted JSON does not crash the app.
6. Existing encrypted System Backup includes and restores the research preference file through its established assistant-data restore path.
7. Build206 features, Free Only and owner-approval invariants remain covered by the complete regression suite.
8. Gradle compile and tests pass; Build207 debug APK is uploaded with size, SHA-256 and signing-certificate fingerprint.
9. Device test confirms Research navigation, persistence, source opening and backup/restore behavior.

## Follow-on work

- Add evidence retrieval through supported official web/search integrations, preserving URL, retrieval time, excerpt and provenance.
- Add conflict/outdated-source comparison and feasibility, licensing, cost, permission, privacy and device-impact scoring.
- Integrate project task plans with the existing bounded agent state machine and trusted dispatcher only after exact-action approval and verification remain app-enforced.
- Add an isolated engineering workspace and CI/security/supply-chain gate before any generated code can be promoted.


### Build207 first CI attempt — run #424
- **Run:** [#424](https://github.com/rjmjr69/Nous/actions/runs/46983276163), commit `a1037b4990cc4b843bcf0a9a16042625ad3916ef`.
- **Compilation:** `assembleDebug` succeeded for NOUS 1.10.161 / versionCode 207.
- **APK:** 45,946,954 bytes (43.82 MiB); SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`; artifact ID `15660003698`.
- **Signing:** SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`, matching Build205/206.
- **Tests:** 170 completed; 169 passed; 1 failed; 0 errors; 0 skipped. Six ResearchWorkspacePolicy tests passed. ResearchWorkspaceStoreTest failed before its methods ran.
- **Cause:** Robolectric 4.14.1 max SDK 35 conflicts with NOUS targetSdkVersion 37 (`Package targetSdkVersion=37 > maxSdkVersion=35`). This is a test-runner initialization failure, not a product compile failure.
- **Fix:** replace Robolectric with an in-memory SharedPreferences test double; preserve targetSdk 37 and avoid adding/upgrading dependencies.
- **Artifacts:** diagnostics ID `15658629370`; source ID `15659783714`; APK ID `15660003698`.
- **Status:** APK produced, but Build207 is not complete until the corrected test suite passes.


## Test-runner compatibility decision

Robolectric 4.14.1 in the current test dependency set supports at most API 35, while the app targets API 37. The first store-test class therefore failed during runner initialization before executing its test methods. The test now uses a lightweight in-memory implementation of Android's SharedPreferences interface. This exercises the store's encode/decode behavior without downgrading targetSdk, upgrading Robolectric or introducing a new dependency.

## Storage decision

Build207 reuses the app's existing SharedPreferences/JSON convention and encrypted backup allowlist. Android DataStore remains a future migration candidate if concurrent writers or transactional multi-record updates become necessary; this milestone stores one bounded JSON snapshot and avoids another runtime dependency.


### Build207 — CI and APK verified (run #425)
- **Version:** NOUS 1.10.161 / versionCode 207; branch feature/build207-research-workspace; commit `1debccbbfe3fe7a0f177e87ce5b2b2f09efe59e9`.
- **Workflow:** [Run #425](https://github.com/rjmjr69/Nous/actions/runs/46984617793) — SUCCESS.
- **Tests:** 41 suites; 172 tests; zero failures, errors or skips.
- **APK:** 45,946,954 bytes (43.82 MiB); SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`.
- **Artifacts:** APK ID `15661314113`; source ID `15661915608`; diagnostics ID `15662190447`.
- **Signing:** SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`, matching Build205/206.
- **Device status:** Not yet phone-tested. This is a debug APK, not a release-signed build.


## Device acceptance checklist

- Research tab is visible for owner sessions and blocked in guest mode.
- Create a project, task and source; close/reopen NOUS and verify all records persist.
- Open a source link and verify the chat handoff includes project, tasks and source records while preserving the “not automatically verified” disclaimer.
- Export and restore the encrypted System Backup; verify the research preference file is included.
- Verify App Lock and existing owner/guest isolation behavior remain unchanged.


## Build208 extension — Research Source Intelligence

Build208 adds a user-triggered Fetch preview action to each saved evidence record. The fetch uses a dedicated OkHttp client with automatic redirects disabled, manually follows at most four redirects, validates every target, rejects local/private/link-local/loopback/shared-address destinations, rejects URL credentials and nonstandard ports, accepts text-like content and caps response bodies at 1 MiB. Connect/read timeouts are 8/12 seconds. Existing WebSearchHelper.htmlToReadableText performs HTML cleanup. Captures persist requested URL, final URL, retrieval timestamp, title, excerpt (maximum 1,800 characters), excerpt SHA-256 and retrieval state.

Retrieval is not independent verification. It does not change the evidence review state; owner review/conflict flags remain separate. No source is fetched until the owner taps Fetch preview. No background worker or polling is added. The workspace JSON schema advances to v2 while decoding Build207 v1 records with empty retrieval metadata. Existing encrypted System Backup preference allowlist is reused. The feature adds no runtime dependency.

Build208 source patch and tests are staged; CI compilation, unit tests and APK verification are pending. Local patcher syntax/idempotency passed; local Gradle distribution download was blocked by unavailable DNS/network.

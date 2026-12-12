# Build377 — actual minimal conversation-first GUI correction

**Date:** 2026-12-12 (UTC)  
**Repository:** rjmjr69/Nous  
**Branch:** ui/build377-real-minimal-conversation-redesign  
**Base:** main at 8e55ac3ed4d22be073891e35b7aa8b18297fa292  
**Current source head:** 0996ee544d233b1597d80741b334d498ee2df6a6  
**Build identity:** versionCode 377 / versionName 1.10.323  
**Requester:** Project owner  
**Author:** ChatGPT-assisted repository change

## Why this correction exists

The owner installed the previously supplied Build376 Lite APK and reported that its GUI was visually unchanged. The earlier claim that Build376 delivered the requested active-chat redesign was incorrect. Build376 CI passed, but its visible changes were limited to the idle welcome state and navigation simplification; the active chat header remained unchanged. Build376 also retained Android package metadata versionCode 335 / versionName 1.10.322 despite being called Build376.

This is an acceptance and release-identity failure, not a Gradle compile failure. Future deliveries must verify the active screen source, APK metadata, exact commit, and owner-device acceptance independently.

## Actual code changes

- Replaced the crowded chat top bar with a compact NOUS brand header, “Your assistant” label, and one overflow control.
- Moved New chat, History, Explore, Phone tools, full-screen, copy/export, Settings, guest access, and Lock into the overflow menu. Actions and callbacks remain available.
- Reduced bottom navigation to Chat and Tasks. Research, Tools, Explore, History and Work Center remain reachable through More.
- Applied the same two-destination principle to adaptive rail/drawer navigation.
- Fixed More selection state for Research and Tools, which were accessible through More but previously did not cause More to appear selected. Added regression assertions for Research, Tools, Explore, History, Work Center, Chat, Tasks and unknown destinations.
- Replaced four always-visible routing preset chips with one compact current-mode dropdown. Smart, Free Only, Fastest and Reasoning remain selectable on demand.
- Changed chat tips to default off for new installs; the existing setting can still enable them.
- Corrected Android package identity from versionCode 335 / versionName 1.10.322 to versionCode 377 / versionName 1.10.323.

## Files changed

- AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt
- AetherAI/app/src/main/java/com/aetherai/app/data/NousNavigationPolicy.kt
- AetherAI/app/src/test/java/com/aetherai/app/NousNavigationPolicyTest.kt
- AetherAI/app/build.gradle.kts
- AetherAI/BUILD377_GUI_CORRECTION.md

## Verification

- Source inspection confirmed ChatTopBar is called in the selectedTab == "Chat" active chat path.
- Source inspection confirmed versionCode 377 and versionName 1.10.323.
- More-selection defect corrected and regression assertions added.
- Routing controls consolidated into a single dropdown; chat tips default off.
- Earlier run #2757 (49010993818) was cancelled after follow-up commits triggered same-branch concurrency; this was not a test failure and produced no APK.
- Earlier run #2758 (49011651614) was superseded by further GUI simplification; do not use its result or artifacts as current-head evidence.
- **GUI branch exact-head CI:** run #2810 (`49020482055`) passed on head `29843d2ab7e0ce58c3480d018985c3730ba8c614`, including Full/Lite tests, lint, R8, APK assembly, size budgets, SBOM/OSV and artifact upload. This validates the GUI branch only; the integrated security+GUI candidate requires its own checks.
- **Owner device acceptance:** pending. CI success alone is not device acceptance.

## Security and behavior

- No permission, credential, provider routing policy, network, owner-lock, backup, or agent-authorization policy was changed.
- Routing choices and specialist destinations remain available; only their default presentation is less prominent.
- No paid provider or service is introduced.
- Never describe NOUS as “hack proof”; report concrete controls and residual risks.

## Rollback

Revert the Build377 GUI commits on this feature branch, or close the pull request without merging. Do not force-move or modify main.

## Review correction — restored chat-tip preference

- **Date:** 2026-12-12 UTC
- **Branch/commit:** `ui/build377-real-minimal-conversation-redesign` / `69dccf67c15b97164df3688ed3c124fde5a4a41b`
- **Finding:** a successful backup restore updated the `NousApp`-local chat-tip value but did not publish the restored value to the Activity-level Compose state that controls the visible tip gate.
- **Change:** capture the user's original Settings-category selection before restore begins. After every restore write and the restore transaction have committed, read the final `show_chat_tips` value from SharedPreferences and publish it through a restore-only callback. That callback updates both the `NousApp` local state and Activity Compose state without writing preferences again. The committed workspace-preference copy therefore remains authoritative if the backup contains conflicting top-level and workspace values. When Settings is excluded, no chat-tip value is published. Failed restores never invoke the callback.
- **Regression coverage:** tests cover Settings excluded, final committed false, and final committed true.
- **Verification:** exact-head Full/Lite CI is required for this commit; no physical-device restore acceptance is claimed.
- **Rollback:** revert the restore-only callback, policy and test commits together; do not revert the earlier tip default or navigation fixes.


## Review correction — chat-tip restore selection and export default

- **Date:** 2026-12-12 UTC
- **Branch:** ui/build377-real-minimal-conversation-redesign
- **Parent source head:** e1157126200dc3a44fde0752ccd7eb955068d80b
- **Findings:** the restore-success path reset the Settings-category selection before checking it, then published the local tipsEnabled snapshot instead of the authenticated backup's show_chat_tips value. A restore excluding Settings could therefore change the Activity preference. Backup export also used a true fallback while fresh installs use false.
- **Change:** capture the effective restore value before category-selection reset through ChatTipsRestorePolicy; publish it only after the restore transaction commits and only when Settings was selected; use the restored Boolean rather than stale UI state; make the backup export fallback false to match fresh-install behavior.
- **Tests:** added ChatTipsRestorePolicyTest covering excluded Settings, explicit true, explicit false, and missing preference.
- **Verification:** prior Build377 head e1157126200dc3a44fde0752ccd7eb955068d80b passed Android CI run #2782 and produced artifacts, but this correction changes the source; that CI and its artifacts do not validate the new head. New exact-head Full/Lite CI is required.
- **Owner device acceptance:** pending.
- **Rollback:** revert this correction commit; do not revert the earlier Build377 GUI redesign.

## Review correction — chat-tip backup default

- **Date:** 2026-12-12 UTC
- **Finding:** the export fallback for an absent `show_chat_tips` preference must match the fresh-install default.
- **Change:** backup export uses `false` as the fallback, preserving the effective disabled default on restore.
- **Verification:** exact-head Android CI must cover the new export and restore policy tests.


## Follow-up compile correction — restore publication argument

- **Date:** 2026-12-12 UTC
- **Parent head:** 82ca7fb653af5afbb23a04f28cd34d12ff877568
- **Finding:** Android CI run #2803 failed during Kotlin compilation because the restore publication call used the named argument committedValue, while ChatTipsRestorePolicy.restoredValue requires committedPreferenceValue.
- **Correction:** use the helper's exact committedPreferenceValue parameter name. No behavior or backup data is changed by this correction.
- **Verification:** run #2803 failed before APK assembly; its diagnostic artifact ID is 16635063382 and is not a deliverable APK. The new source head must pass Full/Lite tests, lint, R8 and APK assembly before any build claim.
- **Device acceptance:** pending.


## Review correction — validate Chat Tips before restore commit

- **Date:** 2026-12-12 UTC
- **Parent head:** abd10e40af673501eab6743e12189eb26009ca98
- **Finding:** CodeRabbit identified that authenticated workspace preference data can overwrite the top-level Chat Tips value with a non-Boolean. The previous typed SharedPreferences read occurred after the restore journal was marked COMMITTED and deleted; an exception there could incorrectly enter the rollback handler after rollback recovery was no longer available. The previous tests also did not exercise a missing preference or the export fallback despite the document claiming coverage.
- **Correction:** read the final raw preference with `prefs.all`, normalize missing/malformed values to the safe disabled default while the rollback journal remains active, and persist the normalized Boolean before marking the restore COMMITTED. UI state publication is now after commit and isolated with `runCatching`, so a presentation callback cannot trigger transactional rollback. Export reads use a type-safe helper rather than a throwing typed getter.
- **Regression tests:** valid enabled/disabled restore values; Settings excluded; missing and malformed restore values; missing/malformed export fallback; valid export values.
- **Verification:** exact-head CI run #2804 passed before this correction. It does not validate this new source head. New exact-head Full/Lite tests, lint, R8 and APK assembly are required.
- **Device acceptance:** pending, including restore with Settings excluded, conflicting workspace/top-level values, and malformed Chat Tips data.


## Exact-head CI verification — run #2807

- **Validated PR head:** `f802574cd81ec1668e93aea99a704c944d78d720`
- **Workflow:** [Android CI #2807](https://github.com/rjmjr69/Nous/actions/runs/49018995056), completed successfully.
- **PR merge-test source SHA:** `2238a69bc77ff6e63d7eb19f98f47a92b787e7c7` (GitHub's synthetic `155/merge` commit; branch head remains the SHA above).
- **Passed:** Full/Lite unit tests, Android lint, R8 release minification, APK assembly, size budgets, CycloneDX SBOM generation, source archive and artifact upload.
- **Artifacts:** APKs #16636785376; source archive #16636705828; supply-chain evidence #16636117735; diagnostics #16636093047.
- **Full debug APK:** 51,989,024 bytes; SHA-256 `90eb080c89aeb88d9408cf8a758022aac11f0a542dddec3f60f9d2ff75169eb0`.
- **Lite debug APK:** 29,142,650 bytes; SHA-256 `08e6cef20c92e2acf43217faed56b3162785351c5b3b085c3487e15b736cdf8d`.
- **Package/version:** `com.aetherai.app` (Lite suffix `.lite`), versionCode 377, versionName 1.10.323.
- **Signing:** `DEBUG_TEST_ONLY`; unsigned production release/attestation. This is a sideloadable test candidate only.
- **Acceptance:** exact-head CI passed; physical-device install, visual inspection and restore/recovery tests remain pending. The branch is not merged and is not a mainline release.
- **Next:** do not merge this GUI PR separately from security PR #156; integrate the reviewed GUI and security changes, run combined CI/OSV/process-death tests, merge, then rebuild on the exact main merge SHA.


## Navigation policy/test alignment correction

- **Finding:** the active Build377 UI rendered only Chat and Tasks persistently, but the navigation policy and its unit test still described Research and Tools as primary destinations. The UI hid them behind More, so the policy/test labels were stale and could mislead future layout changes.
- **Correction:** the policy now defines exactly two primary destinations (Chat, Tasks) and five More destinations (Research, Tools, Explore, History, Work Center). Regression tests assert this exact grouping and More-selection behavior.
- **Verification:** prior run #2807 passed on the previous head; this correction invalidates that exact-head check. Run #2810 (or the next exact-head run) must pass before the corrected policy is accepted. No APK from a prior head is proof of this latest commit.


## Combined GUI + security integration

- **Integration PR:** #166, branch `integration/build377-security-p0`.
- **Exact candidate head at documentation refresh:** `1124607ef2bb3a301efa908e2afc5b3b28e9ca40`.
- **Included GUI:** compact active-chat header, Chat and Tasks as persistent destinations, specialist destinations under More, compact routing dropdown, chat tips default off, versionCode 377 / versionName 1.10.323.
- **Included security corrections:** authenticated backup-only record counts validated before UI mutation; legacy linked-account aliases blocked from generic settings restore; sensitive preference filtering case-insensitive; vault warning moved outside Settings header; App Factory token draft refreshed after Retry; rollback guidance retains compile-required callback.
- **Combined candidate CI:** Android #2832 (run `49023259362`) in progress; Agent Continuity Gate #7 (run `49023259370`) passed; Penpot Read-Only Bridge #89 (run `49023259311`) in progress. Prior #2827 failed on the ledger enum before Gradle; #2828 was cancelled after subsequent docs updates. Only checks on the exact current head count.
- **Artifact status:** no combined candidate APK has yet been verified. Build377 GUI source run #2810 is branch-only evidence, not integrated release evidence.
- **Release identity:** Full `com.aetherai.app`; Lite `com.aetherai.app.lite`; versionCode 377 / versionName 1.10.323.
- **Acceptance:** no claim of merge, production signing or physical-device acceptance until independently verified on the resulting mainline build.


## Combined Build377 compile failure — Android CI #2848

- **Exact failed source head:** `02ffbb4957939aa46895f7839bff2681f88b6e01`.
- **Run:** [Android CI #2848](https://github.com/rjmjr69/Nous/actions/runs/49026055335), failed in Kotlin compilation before tests, lint, R8, APK assembly, SBOM and APK upload could complete.
- **Root cause:** `AppUpdateManager.kt:278` passed `null` to the non-null `UpdateCheckResult.downloadUrl: String` while rejecting direct APK endpoints that do not publish a verifiable SHA-256 digest.
- **Correction:** the rejected endpoint now returns an empty download URL while retaining `isUpdateAvailable = false` and the explicit safe-configuration message. This preserves the fail-closed install policy and satisfies the model's non-null contract.
- **Fix commit:** `c28e746b36cf3f969c091f3e8240c268fe02a8d1`.
- **Verification status:** compile correction committed to the integration branch. Exact-head CI has not yet been observed for this fix commit; do not claim APK output. Re-run Full/Lite unit tests, all lint variants, R8, APK assembly, size budgets, CycloneDX and OSV on the new exact head.


## Vault migration hardening from PR #166 review — 2026-12-12

Reviewed the current SecureKeyVault implementation against the findings:

- A present-but-blank encrypted provider or linked-account blob is no longer treated as an absent vault. Normal reads and ordinary saves fail closed; only the explicit verified-restore path may replace unreadable existing ciphertext.
- Legacy linked-account migration validates each newly merged record through `LinkedProviderAccount.fromJson` and requires its embedded provider ID to match the map key before committing encrypted state or deleting the legacy source.
- Existing encrypted account entries remain authoritative over legacy duplicates.
- Added `SecureKeyVaultMigrationValidationTest` for invalid record types, provider-ID mismatch, valid migration, encrypted-over-legacy precedence, and absent-vs-blank ciphertext semantics.

Fix commit: `eab22a6b424357f7f5f876a36e08b6ef9f47e57d`; regression tests: `18bab495db4b18eeee68f2f971e625866d9485bb`.

These changes are committed on the Build377 security integration candidate. They are not validated until exact-head Android CI, Full/Lite tests, lint, R8, APK size, SBOM/OSV and process-death tests finish. The remaining MainActivity credential transaction, rollback barrier, retry draft preservation, restore App Factory token refresh, continuity-ledger validation and CI path-filter findings remain open.

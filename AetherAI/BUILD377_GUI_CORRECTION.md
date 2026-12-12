# Build377 — actual minimal conversation-first GUI correction

**Date:** 2026-12-12 (UTC)
**Repository:** rjmjr69/Nous
**Branch:** ui/build377-real-minimal-conversation-redesign
**Base:** main at df31d810cff13178ae3494082b215d747e786321
**Implementation commit:** 9bc8064d54115b9a76116d50216b803fdbb4e3bc
**Requester:** Project owner
**Author:** ChatGPT-assisted repository change

## Why this correction exists

The owner installed the previously supplied Build376 Lite APK and reported that its GUI was visually unchanged. The earlier claim that Build376 delivered the redesign was incorrect. Source inspection confirmed that the MainActivity.kt blob on ui/build376-minimal-conversation-current-main was identical to the mainline blob (995164cd6acf00396645434c0812221053dfba72); the branch name and prior description did not represent a shipped UI implementation.

## Actual code changes

- Replaced the crowded chat top bar with a single compact brand header: NOUS mark, “Your assistant” label, and one overflow control.
- Moved New chat, History, Explore, Phone tools, full-screen, copy/export, Settings, guest access, and Lock into the overflow menu. Actions remain available; they are no longer all exposed as top-level controls.
- Reduced bottom navigation to Chat and Tasks. Research, Tools, and other specialist destinations remain accessible through More.
- Applied the same two-destination principle to adaptive rail/drawer navigation; specialist destinations remain in More.
- Corrected Android package identity from versionCode 335 / versionName 1.10.322 to versionCode 377 / versionName 1.10.323. This ensures Android can identify this package as a newer install and aligns the app's own version identity with the delivered build number.

## Files changed

- AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt

## Verification

- Source patch applied to a dedicated feature branch; main was not modified.
- Confirmed the changed header text and simplified primary destination list are present in the updated source.
- **Pending:** exact-head GitHub Actions Full/Lite unit tests, lint, R8, APK assembly, size-budget checks, artifact inspection, and confirmation that the built APK reports versionCode 377 / versionName 1.10.323.
- **Pending:** owner installation and visual acceptance on the target Android device. CI success alone is not device acceptance.

## Security and behavior

- No permission, credential, provider-routing, network, owner-lock, backup, or agent-authorization policy was changed.
- Existing specialist screens and their callbacks remain available through navigation overflow.
- No paid provider or service is introduced.

## Rollback

Revert commit 9bc8064d54115b9a76116d50216b803fdbb4e3bc on this feature branch, or close the pull request without merging. Do not force-move or modify main.

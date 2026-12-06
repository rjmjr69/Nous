# GitHub Source-of-Truth Repair — December 6, 2026

## Problem statement

The legacy `main` workflow required exactly one root-level `NOUS-*.zip`, extracted it and built the included `AetherAI/` project. Main contained the historical Build178 snapshot. The workflow did not run the newer `ci/patch_build*.py` patchers, so documentation/CI commits could trigger an obsolete build path. Build178's large Compose method also required the version-specific Compose extraction patch; changing unrelated files could not make that snapshot equivalent to later source.

## Decision

Use the two-step repair recommended in the handoff:

1. Stop main's known-bad automatic build path immediately.
2. Migrate to a committed Android source tree on a separate branch and require owner review before integration.

Option 2 (replace Build178 with another root ZIP) was rejected. It would preserve binary-only source history, hide code diffs and require another ZIP replacement for every update.

## Completed — Option 1

- Main's legacy workflow is manual-only (`workflow_dispatch`).
- The root Build178 ZIP was removed from main.
- The Build178 snapshot is preserved on `archive/build178-snapshot-2026-12-06`.
- Main contains no Android source tree and no root-level `NOUS-*.zip`.
- Main is the documentation/coordination branch until the owner approves source migration.

## Completed implementation — Option 3

Branch: `migration/build280-source-tree-ci`

- Committed `AetherAI/` as normal reviewable source files.
- Removed root-ZIP selection and extraction from the source build.
- Added direct Gradle 9.3.1 / Java 21 CI.
- Added Full/Lite unit tests, Android Lint and debug APK assembly.
- Added source verifier checks for app identity, build flavors, critical source markers and absence of root ZIP/legacy patcher workflow logic.
- Added a source archive generated from the committed Git tree, SHA-256 and build manifest.
- Synchronized main into the migration branch while preserving the direct-source workflow.

## Verification

- Build280 baseline run #1178 passed Full/Lite tests, Lint and APK assembly.
- Build277 run #1176 passed.
- Post-sync/source-archive runs #1190/#1191 are the current validation gates.
- Build280 run #1178 Full/Lite APK and diagnostics artifacts were uploaded to Dropbox.
- Source archive upload is pending the post-sync run.
- GitHub reports the migration branch mergeable after main synchronization.

## Pull requests

- [PR #7 — current Build280 source migration](https://github.com/rjmjr69/Nous/pull/7): draft, mergeable after synchronization, not merged. Owner review and explicit approval required.
- [PR #6 — older source recovery](https://github.com/rjmjr69/Nous/pull/6): uses the superseded `chore/github-ci-foundation` head and is unmergeable. Do not merge.

## Remaining gates

- [ ] Post-sync Build280 CI passes.
- [ ] Source archive, manifest and SHA-256 are uploaded to Dropbox and independently verified.
- [ ] Full/Lite APKs are installed and launched on the owner's Android device.
- [ ] Provider routing, Free Only, image generation, owner approval and backup/restore are accepted on device.
- [ ] Owner reviews PR #7's complete source/workflow diff.
- [ ] Owner explicitly approves merge.
- [ ] After an approved merge, run manual CI on main and independently verify artifacts.

## Non-negotiable safeguards

- No automatic PR merge.
- No restoration of Build178 as main's build input.
- No release signing secrets or keystore changes without owner authorization.
- A passing CI run is not proof of device acceptance.

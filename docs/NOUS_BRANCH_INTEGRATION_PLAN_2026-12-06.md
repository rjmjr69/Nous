# NOUS branch integration plan — December 6, 2026

## Current branch topology

- `main` README still identifies Build241 as its latest integration status (updated December 4).
- Verified feature baseline: `feature/build270-agent-approval-timeout-recovery`, Build270 1.10.224 / code270.
- Build271: `feature/build271-semantic-tool-loop-guard`, Build271 1.10.225 / code271, CI #1052 passed.
- Build272: `feature/build272-owner-task-inbox`, Build272 1.10.226 / code272, CI #1061 is the active verification run.
- GitHub compare reports main vs Build270 as diverged (Build270 branch 1,566 commits ahead / 76 behind). Treat these as repository-history counts, not a feature-completion measure.
- Build271 was branched before later Build270 documentation commits, so it is 24 commits ahead / 7 behind the current Build270 branch. Its source feature was independently built and tested from the same verified Build270 code baseline.
- Build272 is 28 commits ahead of the current Build270 branch and has no behind commits.

## Why no direct merge now
A direct merge to `main` would cross a large, divergent history and could introduce unrelated workflow, documentation, or generated CI commits. A successful feature-branch CI run does not establish that the branch is safely integrated with main. No merge, force-push, rebase of main, or release is authorized.

## Safe integration sequence

### Phase A — finish isolated feature acceptance
1. Complete Build272 Full/Lite CI, unit tests, CodeQL, lint and artifacts.
2. Independently verify Build272 APK/source/diagnostics/source archive in Dropbox.
3. Keep Build271 and Build272 branch artifacts and reports distinct; they are not cumulative builds.

### Phase B — produce a cumulative feature integration build
1. Create a new integration branch from the verified Build272 branch.
2. Port only Build271's source patch and regression tests, not its full divergent documentation/CI history.
3. Adapt the Build271 patcher for the combined baseline and set a new cumulative version: NOUS 1.10.227 / versionCode 273.
4. Preserve Build272's owner task inbox and process-death recovery guard.
5. Run the complete Full/Lite, unit-test, CodeQL, lint and artifact pipeline.
6. Verify combined APKs and all backup destinations before calling the integration build accepted.

### Phase C — reconcile with main
1. Audit the 76 main-only commits and the feature branch's unique commits by source path and intent.
2. Compare app source, workflow, signing, security, and backup changes separately.
3. Identify the intended canonical integration base with the owner; do not discard or overwrite either side.
4. Prepare a reviewable pull request or narrowly scoped cherry-pick series with explicit conflict resolution and full CI.
5. Ask for owner approval before merging into main or signing/publishing a release.

## Product acceptance still outstanding
Even a cumulative Build273 CI pass will not make NOUS finished. It still needs physical-device acceptance, owner approval UI, connected-service acceptance, adaptive Signal Loom UI, image generation repair, battery/storage/network tuning, and release signing/publishing decisions.

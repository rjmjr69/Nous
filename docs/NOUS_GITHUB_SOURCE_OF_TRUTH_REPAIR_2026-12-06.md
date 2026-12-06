# NOUS GitHub Source-of-Truth Repair — December 6, 2026

## Verified repository state

Repository: `rjmjr69/Nous`
Default branch: `main`
Observed main head: `7c2ca600cb7b3951b3385cf1702e72367b5884ba`
Authenticated GitHub account: `rjmjr69`
Reported repository permissions: Admin, Maintain, Push, Pull.
Visibility: Public.
Main branch protection: disabled.
Required status checks on main: none.

The root of `main` currently contains the legacy `NOUS-v1.10.132-Build178.zip`, README, `ci/`, `docs/`, and `.github/`. It does not contain a committed Android Gradle project tree. The existing Android workflow therefore extracts an archive and applies recorded patchers before building. This is a fragile legacy compatibility mechanism, not an acceptable long-term source-of-truth arrangement.

The main README and master handoff identify Build241 as the active integration line and contain older status snapshots. The Build276 feature branch contains later Build255–279 workstream documentation. Main documentation must be reconciled against the actual branch evidence before it is represented as current.

## Confirmed CI configuration defects

1. The workflow push trigger uses a fixed branch allowlist. Newer Build255–279 branches are not included.
2. The main branch is not protected and has no required checks.
3. The workflow assumes source is extracted into `source/AetherAI`; it cannot directly build a committed project tree.
4. The archive-based source pipeline and patcher chain make it difficult to review the exact app source independently of CI.
5. The legacy main source archive is Build178. The repository README records that main CI run #749 failed on the legacy Compose/JVM method-size limit. That old archive must not be treated as the latest app baseline.

## Changes in this repair branch

- Push CI is configured to match all branches instead of a manually maintained branch list.
- Pull-request validation triggers are added for app source, Gradle configuration, CI and script changes.
- Source selection prefers a committed Gradle project at `AetherAI/` or repository root.
- The ZIP extraction path remains as a clearly labeled compatibility fallback until source recovery is complete.
- All downstream build, test and APK paths use the selected project path.

Branch: `chore/github-ci-foundation`
Draft PR: #6 — Repair CI branch coverage and restore committed-source support.

These changes are not merged and have not yet been validated by a GitHub Actions run. Do not describe this PR as a passing CI repair.

## Required source-tree recovery

1. Retrieve the latest successful Build276 source artifact and identify its exact source commit, workflow run, archive digest, and project layout.
2. Inspect the artifact contents before extracting or committing anything. Confirm that it contains the complete app source, Gradle wrapper/configuration, resources, manifests, tests, and generated-file exclusions.
3. Compare Build276 source with its parent Build272 and every intervening patcher/overlay. Record the exact source delta and provenance.
4. Recover a complete, reviewable Android project tree from the newest verified source artifact—not from the stale Build178 ZIP.
5. Commit the source tree on a dedicated recovery branch. Preserve the old ZIP as a historical artifact; do not silently overwrite or delete it.
6. Build directly from the committed tree. Run unit tests, Android Lint, CodeQL, source/secret checks, and APK metadata/hash verification.
7. Keep the ZIP-based path only until the direct-source workflow is proven reproducible; then deprecate the patcher-only source pipeline in a separate reviewed change.

## GitHub repository settings still requiring owner-side configuration

The available GitHub connection can inspect repository and branch-protection state but does not expose a write action for branch protection. Configure this in GitHub repository Settings after the correct workflow check names are known:

- Protect `main`.
- Require pull requests before merging.
- Require the successful Android CI status check(s) from the direct-source workflow.
- Require branches to be up to date before merging, if the workflow is reliable and does not create excessive churn.
- Block force pushes and branch deletion on `main`.
- Do not require an unknown or unstable check name; first obtain a successful Actions run and copy the exact check name.
- Keep owner bypass limited to the repository owner.

Do not enable a ruleset with guessed check names or merge this draft PR before its workflow is validated.

## Parallel branch policy

- Do not mass-merge branches by build number.
- Do not delete or archive branches until their commit ancestry, unique changes, CI evidence and supersession status are mapped.
- Keep independent feature branches isolated while source recovery and security review proceed.
- Record one authoritative integration candidate and explicit source ancestry for each build.
- Every APK must be traceable to repository, branch, commit, workflow run, source artifact digest, test report and APK SHA-256.
- Debug APK CI success is not physical-device acceptance or release signing.

## Acceptance criteria

- [ ] Complete source tree committed and reviewable.
- [ ] CI builds the committed source tree without extracting Build178 or applying opaque patch archives.
- [ ] A clean workflow run succeeds on the source-recovery branch.
- [ ] Tests, Lint and CodeQL evidence are attached to the same commit.
- [ ] APK SHA-256 and source artifact digest are recorded.
- [ ] Main branch protection and required checks are enabled by the owner.
- [ ] README, universal roadmap, build history and handoffs are reconciled with verified current branches.
- [ ] Build255, Build262, Build236, Build276 and Build278 receive independent source/security review before integration.

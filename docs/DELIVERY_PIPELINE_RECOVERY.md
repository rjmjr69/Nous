# NOUS mainline-to-installable delivery recovery

**Decision date:** 2026-12-12 UTC  
**Branch:** fix/reliable-main-release-delivery-20261212  
**Base:** main at d4e5adbcf14ac20e2be0045ac2134fd35b4acea0

## Verified diagnosis

- The current default branch is main; its observed head at implementation start was d4e5adbcf14ac20e2be0045ac2134fd35b4acea0.
- The current mainline Android workflow is .github/workflows/build.yml. It validates committed AetherAI source and uploads Full/Lite debug APKs as expiring workflow artifacts (30 days), plus source and supply-chain artifacts. It does not create a GitHub Release.
- The repository release API returned an empty list at audit time: no versioned release was available.
- The main branch API reports protection enabled, but its exposed branch metadata showed required status-check enforcement off and no required contexts. The full protection endpoint was not readable through the connected GitHub integration (403); required-review count and conversation-resolution settings therefore remain UNVERIFIED.
- PR #171 is the current combined Build378 integration candidate. Its current head must be re-queried before any merge. The live PR review endpoint returned no submitted reviews at audit time. PR #172 is a dependent GUI crossfade follow-up targeting an integration branch; it is not a mainline candidate until its parent is validated and it is ported/rebased.
- The README and machine-readable ledger on main still contained older Build376/Build377 checkpoint prose while the current workstream had advanced to Build378. This discrepancy must be reconciled after the release workflow PR is merged; do not treat historical ledger values as live truth.
- The Dropbox search connector returned no matches for the first broad handoff/roadmap search. No claim is made that Dropbox has been fully reconciled or current.

## Changes in this PR

- Add .github/workflows/mainline-release.yml: exact-main Full/Lite build, tests, lint, release R8 when production signing is configured, strict APK size checks, source/version/build manifest, SHA-256 sums, immutable 90-day workflow evidence, and a versioned GitHub prerelease attached to the exact main commit.
- Stable release channel is manual-only and requires all production AETHER signing inputs. Automatic main pushes publish a preview prerelease; debug/development-signed APKs are labelled as previews, never production releases.
- Preview builds use production signing if configured, otherwise a dedicated NOUS development keystore if all NOUS_DEV inputs exist, otherwise Android's debug keystore. Secrets are never written to the repository or printed in logs.
- Add .coderabbit.yaml to make CodeRabbit advisory (request_changes_workflow: false); CI and security review remain authoritative.
- Branch inventory/pruning is intentionally not performed by this change. Unique branches and commits must be classified and preserved before any deletion.

## Remaining owner/admin operations

The connected GitHub integration cannot mutate branch protection and cannot read the complete rule. An owner with repository administration access must configure and verify:

1. Required status checks on main: the exact Android CI check Verify source, test, lint and build Full/Lite APKs, plus the continuity and applicable security/process-death checks that are required for the candidate class.
2. Strict up-to-date branch requirement and required conversation resolution.
3. Zero required approving reviews only if the owner deliberately chooses a CI-only gate; otherwise keep at least one independent reviewer. Never count CodeRabbit as an approving reviewer.
4. Admin enforcement and bypass policy. Do not permit routine admin bypass of failed or missing checks.
5. Enable automatic deletion of merged head branches only after confirming the archive/retention strategy. This does not authorize bulk deletion of existing branches.

Do not dismiss existing CodeRabbit reviews automatically. First inspect each review's exact head, findings, and whether the relevant fix is present. A stale review may be dismissed with a documented reason only after that comparison.

## Acceptance criteria

- PR CI validates workflow syntax, source verification, size-analysis wiring and documentation.
- A merge to main triggers a run on the exact main SHA.
- GitHub Release contains Full and Lite APKs, manifest and SHA256SUMS; release assets are downloadable and tied to exact source SHA and run ID.
- Stable release remains blocked without production signing secrets and explicit manual selection.
- main protection is separately verified in GitHub settings; this PR does not claim to enforce protection.
- Dropbox mirror is updated only after exact artifacts are independently downloaded/verified and uploaded.
- No PR or branch is described as integrated until merged and exact-main validation passes.

## Rollback

Disable .github/workflows/mainline-release.yml or revert this PR. Previously created preview releases remain clearly labelled and do not alter the Android app's installed state.

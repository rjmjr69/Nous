# Implementation Plans — Phase 0

Generated 2026-12-12 from the forensic audit of `rjmjr69/Nous` at commit `8e55ac3e`. These are the five items that make the rest of the roadmap safe to follow: one correctness bug in the credential vault, and four controls that let a mistake be caught by the repository instead of by a person reading it.

Execute in the order below. 002 is what gives the other plans teeth — do not skip it because it is "just settings".

## Execution order & status

| Plan | Title | Priority | Effort | Depends on | Status |
|------|-------|----------|--------|------------|--------|
| 001 | Unreadable provider credentials fail loudly instead of reading as an empty vault | P1 | M | — | TODO |
| 002 | Make `main` require the build check and block admin bypass | P1 | S | — | TODO |
| 003 | Cut the token and secret blast radius | P1 | S | 002 | TODO |
| 004 | Remove the workflow that can push to `main` | P2 | S | 002 | TODO |
| 005 | Make CI build through the repo's own Gradle wrapper | P2 | S | 002 | TODO |

Status values: TODO | IN PROGRESS | DONE | BLOCKED (with one-line reason) | REJECTED (with one-line rationale — finding fixed independently or approach abandoned)

## Dependency notes

- 003 depends on 002: with `enforce_admins` and a required status check in place, a settings change that breaks CI is visible immediately rather than merged silently.
- 004 depends on 002: today a push to `main` from the Penpot workflow lands without any check. Once the required check exists, removing the write path is a smaller, safer change to review.
- 005 depends on 002: the wrapper change is the one most likely to break the build job, and it should be observed as a required check.
- 001 has no dependency. It is the only plan that changes runtime behaviour, so start it first and let it soak.

## Owner-only steps (not executable by an agent)

Plan 003 contains steps that need values only the repository owner holds, or that destroy data (`DROPBOX_*`, `NOUS_DEV_SIGNING_*`). Those steps are marked **OWNER**. An executor must stop at them and report, not improvise. No plan in this set contains a secret value, and none should ever gain one.

## Findings considered and rejected

- Rewriting the cross-links that still point at `docs/archive/` paths: accurate as written, zero functional cost, and it would collide with the open document PRs. Deferred.
- Deleting archive contents outright: `git mv` preserves history and reviewer sanity; deletion can happen later by family once nothing links to it.
- Adding `required_linear_history` to `main`: only correct once the merge method is settled to squash-only; deferred rather than guessed.
- Requiring a review on `main`: with one collaborator (`rjmjr69`) this blocks every merge including good ones. Recorded in 002 as deliberately not enabled.
- `AetherAI/BUILD*_CHANGELOG.md` files: real drift, but out of scope for the documentation check and for Phase 0; they belong to a release-notes pass.

## Known overlap with open work

Open PR `#156` (`security/audit-remediation-p0`, currently `BLOCKED`) already touches `SecureKeyVault.kt`, `MainActivity.kt`, `.github/workflows/build.yml`, `.github/workflows/penpot-readonly-plugin.yml` and `AetherAI/gradlew`, and adds a `SecureKeyVaultReadPolicyTest`. That overlaps plans 001, 004 and 005.

If `#156` merges first, run each plan's drift check before executing it and treat any in-scope file it changed as a STOP condition: the plan is then either already done, or needs rewriting against the new code. Do not run 001 and `#156` in parallel — both edit the same read path, and a merge conflict there is a security regression waiting to be resolved by whoever resolves it fastest.

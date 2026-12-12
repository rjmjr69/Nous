# Implementation Plans — Phase 0

Generated 2026-12-12 from the forensic audit of `rjmjr69/Nous` at commit `8e55ac3e`. These are the five items that make the rest of the roadmap safe to follow: one correctness issue in the credential vault, and four controls that let a mistake be caught by the repository instead of by a person reading it.

Rewrite notice, 2026-12-12: plans 001 and 005 were rewritten against PR #156 (`security/audit-remediation-p0` at `785843d4`) and now assume it has merged. #156 already landed most of what they originally proposed, so they cover only the residual work. Plan 004 has the same problem and has not been rewritten yet — see "Overlap with PR #156".

Execute in the order below. 002 is what gives the other plans teeth — do not skip it because it is "just settings".

## Execution order & status

| Plan | Title | Priority | Effort | Depends on | Status |
|------|-------|----------|--------|------------|--------|
| 001 | A failed legacy migration must not discard credentials that were read successfully | P2 | S | — (needs #156) | TODO |
| 002 | Make `main` require the build check and block admin bypass | P1 | S | — | TODO |
| 003 | Cut the token and secret blast radius | P1 | S | 002 | TODO |
| 004 | Remove the workflow that can push to `main` | P2 | S | 002 | TODO |
| 005 | Restore Gradle caching after the wrapper switch, without a second version pin | P3 | S | — (needs #156) | TODO |

Status values: TODO | IN PROGRESS | DONE | BLOCKED (with one-line reason) | REJECTED (with one-line rationale — finding fixed independently or approach abandoned)

## Dependency notes

- 003 depends on 002: with `enforce_admins` and a required status check in place, a settings change that breaks CI is visible immediately rather than merged silently.
- 004 depends on 002: today a push to `main` from the Penpot workflow lands without any check. Once the required check exists, removing the write path is a smaller, safer change to review.
- 005 does not depend on 002 any more: the wrapper switch already happened in #156, so this plan only adds caching. Still observe it as a required check if 002 has landed.
- 001 has no plan dependency and now needs #156 merged. It changes runtime behaviour on one path, so land it alone.

## Owner-only steps (not executable by an agent)

Plan 003 contains steps that need values only the repository owner holds, or that destroy data (`DROPBOX_*`, `NOUS_DEV_SIGNING_*`). Those steps are marked **OWNER**. An executor must stop at them and report, not improvise. No plan in this set contains a secret value, and none should ever gain one.

## Findings considered and rejected

- Rewriting the cross-links that still point at `docs/archive/` paths: accurate as written, zero functional cost, and it would collide with the open document PRs. Deferred.
- Deleting archive contents outright: `git mv` preserves history and reviewer sanity; deletion can happen later by family once nothing links to it.
- Adding `required_linear_history` to `main`: only correct once the merge method is settled to squash-only; deferred rather than guessed.
- Requiring a review on `main`: with one collaborator (`rjmjr69`) this blocks every merge including good ones. Recorded in 002 as deliberately not enabled.
- `AetherAI/BUILD*_CHANGELOG.md` files: real drift, but out of scope for the documentation check and for Phase 0; they belong to a release-notes pass.

## Overlap with PR #156

PR #156 (`security/audit-remediation-p0`, open and `BLOCKED` on the same review requirement as everything else) changes more than the audit first assumed. At its head `785843d4`:

- `SecureKeyVault.kt` is rewritten: `decodeProviderKeysBlob` throws `SecureVaultReadException` instead of returning empty, and `getOrInitAead` no longer returns null. The original plan 001 (a `ProviderKeyReadState` enum plus a `readProviderKeys` result type) is withdrawn — #156 took the exception route. Plan 001 now covers only the case where a legacy migration failure discards keys that were already read.
- `MainActivity.kt` catches the read failure at launch, shows a toast and pauses automatic restore. Plan 001 explicitly does not touch it.
- `build.yml` drops `gradle/actions/setup-gradle` and runs `bash ./gradlew`, and `gradlew` gains a `services.gradle.org` URL allowlist. Plan 005's original switch is done; the rewritten plan only restores caching.
- `penpot-readonly-plugin.yml` shrinks from 150 to 77 lines with no `publish:` job, no `git push` and no `contents: write`. That is what plan 004 was going to do — so 004 is probably already satisfied. Verify with `grep -n "^  publish:\|git push\|contents: write" .github/workflows/penpot-readonly-plugin.yml` before running it, and mark it REJECTED if the grep is empty. Its README correction may still be needed.

Rule for all plans: run the plan's drift check first. If an in-scope file was changed by #156 after that point, treat it as a STOP condition and rewrite rather than forcing the edit. Do not run 001 and #156 in parallel on the vault — one read path, two authors.

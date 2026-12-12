# Implementation Plans — Phase 0

Generated 2026-12-12 from the forensic audit of `rjmjr69/Nous` at commit `8e55ac3e`. These are the five items that make the rest of the roadmap safe to follow: one correctness issue in the credential vault, and four controls that let a mistake be caught by the repository instead of by a person reading it.

Execution gate, 2026-12-12: PR #156 (`security/audit-remediation-p0`) is still open and has not merged. These plans describe residual work only after the current security branch has passed exact-head CI and review and is integrated into main. Current branch head at the last audit: `37f804d85616bdc1d39c459d90c6b0135e027f3a`; the preceding exact-head CI failed on an out-of-scope App Factory callback reference, which was corrected in that commit. A new exact-head run is required. Do not execute plans 001 or 005 against main before #156 is integrated. Plan 004 is likely superseded by #156's Penpot workflow change; verify on main after merge before doing any work.

Execute in the order below. 002 is what gives the other plans teeth — do not skip it because it is "just settings".

## Execution order & status

| Plan | Title | Priority | Effort | Depends on | Status |
|------|-------|----------|--------|------------|--------|
| 001 | A failed legacy migration must not discard credentials that were read successfully | P2 | S | #156 merged | TODO — blocked pending #156 |
| 002 | Make `main` require the build check and block admin bypass | P1 | S | — | TODO |
| 003 | Cut the token and secret blast radius | P1 | S | 002 | TODO |
| 004 | Remove the workflow that can push to `main` | P2 | S | #156 / 002 | BLOCKED — verify after #156 merges; reject if already satisfied |
| 005 | Restore Gradle caching after the wrapper switch, without a second version pin | P3 | S | #156 merged | TODO — blocked pending #156 |

Status values: TODO | IN PROGRESS | DONE | BLOCKED (with one-line reason) | REJECTED (with one-line rationale — finding fixed independently or approach abandoned)

## Dependency notes

- 003 depends on 002: with `enforce_admins` and a required status check in place, a settings change that breaks CI is visible immediately rather than merged silently.
- 004 was written before the latest #156 change. That branch removes the Penpot publish job, its `git push`, and its `contents: write` permission. Until #156 merges, main still has the old workflow. After merge, run the plan's drift check and mark 004 REJECTED if the write path and stale README claim are both gone.
- 005's wrapper switch exists only on the open #156 branch. After #156 merges, this plan covers caching only; do not introduce another Gradle version pin. Still observe it as a required check if 002 has landed.
- 001 must wait until #156 merges. It changes runtime behaviour on one migration-failure path, so land it alone and retain the existing fail-closed read and write-barrier behaviour.

## Owner-only steps (not executable by an agent)

Plan 003 contains steps that need values only the repository owner holds, or that destroy data (`DROPBOX_*`, `NOUS_DEV_SIGNING_*`). Those steps are marked **OWNER**. An executor must stop at them and report, not improvise. No plan in this set contains a secret value, and none should ever gain one.

## Findings considered and rejected

- Rewriting the cross-links that still point at `docs/archive/` paths: accurate as written, zero functional cost, and it would collide with the open document PRs. Deferred.
- Deleting archive contents outright: `git mv` preserves history and reviewer sanity; deletion can happen later by family once nothing links to it.
- Adding `required_linear_history` to `main`: only correct once the merge method is settled to squash-only; deferred rather than guessed.
- Requiring a review on `main`: with one collaborator (`rjmjr69`) this blocks every merge including good ones. Recorded in 002 as deliberately not enabled.
- `AetherAI/BUILD*_CHANGELOG.md` files: real drift, but out of scope for the documentation check and for Phase 0; they belong to a release-notes pass.

## Overlap with PR #156

PR #156 (`security/audit-remediation-p0`, open; not yet merge-ready) changes more than the audit first assumed. Its initial audited head was `785843d4`; follow-up review fixes now include digest-cache revocation/normalization/preflight and per-domain vault write barriers. Verify the live head and exact-head CI before using this plan:

- `SecureKeyVault.kt` is rewritten: `decodeProviderKeysBlob` throws `SecureVaultReadException` instead of returning empty, and `getOrInitAead` no longer returns null. The original plan 001 (a `ProviderKeyReadState` enum plus a `readProviderKeys` result type) is withdrawn — #156 took the exception route. Plan 001 now covers only the case where a legacy migration failure discards keys that were already read.
- `MainActivity.kt` catches provider-key and linked-account read failures independently, warns the owner, pauses automatic launch restore, blocks ordinary Settings/App Factory writes, and allows replacement only through an authenticated owner-selected backup restore with non-empty data for each unreadable domain. Plan 001 explicitly does not weaken this barrier.
- `build.yml` drops `gradle/actions/setup-gradle` and runs `bash ./gradlew`; `gradlew` gains a `services.gradle.org` URL allowlist and checksum verification. These changes are still on the open #156 branch. Plan 005's original switch is implemented there; the residual plan only restores caching after merge.
- `penpot-readonly-plugin.yml` shrinks from 150 to 77 lines with no `publish:` job, no `git push` and no `contents: write`. That is what plan 004 was going to do. It is not yet true on main. After #156 merges, verify with `grep -n "^  publish:\|git push\|contents: write" .github/workflows/penpot-readonly-plugin.yml` and check `penpot-readonly-plugin/README.md`; mark 004 REJECTED only if both are already correct.

Rule for all plans: run the plan's drift check first. If an in-scope file was changed by #156 after that point, treat it as a STOP condition and rewrite rather than forcing the edit. Do not run 001 and #156 in parallel on the vault — one read path, two authors.

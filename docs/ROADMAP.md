# NOUS Roadmap v2 — Build System That Cannot Drift

**Status:** active operating roadmap; historical checkpoint claims are labeled and must be revalidated against live GitHub state
**Last reconciled:** 2026-12-12; main SHA `b46f8ec9cadc510c4449cce568f09da967754a20`. Re-query PR heads and workflow runs before every merge or status claim.
**Owner:** repository owner
**Rule of this document:** a rule without a named owner, evidence source and enforcement path is marked proposed or blocked, never described as implemented.

---

## Current verified checkpoint — 2026-12-12

- **main:** b46f8ec9cadc510c4449cce568f09da967754a20. The latest successful Android mainline CI #2742 was on the previous SHA 8e55ac3ed4d22be073891e35b7aa8b18297fa292. The current main commit was documentation-only and has no Android check-runs; do not call #2742 a fresh build of b46f8ec9.
- **PR #155 GUI Build377:** head `f802574cd81ec1668e93aea99a704c944d78d720`; Android CI #2807 is running. Prior run #2804 passed on superseded head `abd10e40...`; the latest commit fixes a restore-transaction edge case found in review. #2803 failed on a Kotlin named-argument mismatch and was corrected before #2804. No Build377 APK is a mainline deliverable.
- **PR #156 security P0:** head `9d8af32aace3916721eca29800dd9e8593268ab7`; Android CI #2808 and Penpot bridge #74 are running. Prior #2795 failed OSV after the rest of the build passed; its SBOM identified vulnerable Guava `32.0.1-android` (CVE-2026-102554) and JSON-java `20240303` (CVE-2026-59171). Patched versions `33.7.2-android` and `20260719` are now declared; #2808 must verify the new SBOM and scan. Security architecture findings remain open; do not merge yet.
- **PR #160 documentation archive/hygiene:** head `1574e4f0f9e41281e8484ba9f82b5b7afb768e92`; Docs hygiene #8 passed and Android CI #2805 is running. Earlier #7 failed because the checker incorrectly classified `docs/decisions/README.md` as a duplicate; that regression was corrected. A new review finding remains: the Markdown-link parser must handle balanced parentheses in local filenames.
- **PR #159 implementation plans:** head `b57bfdbd7a905b9051caf0e558de58144c3133f8`; plans block branch-protection setup until an always-running integration gate is proven on docs-only and app-code PRs. It is based on the older main SHA and must be refreshed before merge.
- **PR #161:** this roadmap correction; current branch head must be re-queried after this commit. **PR #162:** agent governance/GUI research; head `790c1df639224fbe745b211d9ea2828aaf3eb981`, including a Dropbox outage fallback and owner reprioritization rule. Its docs-hygiene validation waits for PR #160 to merge.
- **PR #163:** draft OAuth/credential atomic-persistence follow-up, head `e0fb1278956a8cefdc26afcf0e015d1ba6747d38`; stacked on the security remediation line and not independently mergeable.
- PR #155 and #156 both edit MainActivity/build configuration. Integrate their unique changes on a tested feature-integration branch rather than merging overlapping branches independently. Reconcile #146/#149/#150 against #156 before closing them.

This is a point-in-time checkpoint, not a substitute for re-querying live PR heads and checks. No feature is delivered until merged and post-merge mainline validation passes.

---

## 1. Why the previous process failed

Five root causes. Each one is a design error in the process, not a lapse in effort.

| # | Root cause | Evidence | What it produced |
|---|---|---|---|
| R1 | Rules were obligations in prose, not gates in machines | Historical audit at 8e55ac3e: no required checks; current main b46f8ec9 still has no verified required integration gate | "Verified" claims that nothing verified |
| R2 | `main` was declared documentation-only, so code lived on branches | Old roadmap: "Main owns documentation and coordination only"; 264 branches besides main, 22 with zero commits ahead | 253–265 branch inventories, rebase/port cycle, no releasable trunk |
| R3 | Status was hand-written per build | 99 of last 300 commits are `docs:`; README wrong in 4 measurable ways within hours | Documentation churn that consumed the time it was meant to protect |
| R4 | No immutable artifacts | Historical audit: no tags/releases; main still needs a verified release/tag and artifact-to-source binding; Build377 remains branch work | Build labels that resolve to nothing; evidence that evaporates |
| R5 | One file held the whole app | Main's `MainActivity.kt` was 11,441 lines at the audit; GUI and security branches both edit it | Guaranteed conflicts, untestable logic, overlapping vault fixes |

The old roadmap also carried good ideas — Free Only, owner authorization, evidence over assertion, device acceptance separate from CI. Those survive below. What does not survive is the checkpoint-preparation habit, the branch-per-build model, and documentation as the source of truth.

---

## 2. Operating model

Four decisions replace the old process. Everything in Section 3 follows from them.

**M1 — Trunk-based, always releasable.** `main` is the only long-lived branch and it must always build, test and ship. Work happens on short-lived branches (target: under 3 days, one PR, one concern). No branch is named after a build number. No branch is a documentation channel. If a change cannot merge within a few days, it is split, not parked.

**M2 — Releases are the source of truth.** Every shipped state is a signed tag `vX.Y.Z` with `versionCode` bumped, plus a release carrying the APK, its SHA-256, the SBOM and the source archive. Anything not in a release is not claimed. Prose never describes a build that has no tag.

**M3 — Status is derived from evidence, not guessed.** Live GitHub refs, exact-head checks and artifact metadata are authoritative. Handoffs may record durable decisions and verified milestones, but branch counts, open-PR queues and current build status must be re-queried before being repeated.

**M4 — Decisions are recorded once, in one place.** Durable trade-offs go to `docs/decisions/NNNN-slug.md`. Change notes go in release bodies. The repo keeps a small number of canonical documents and keeps them true.

Corollary: **the documentation rule ("every change updates six documents") is repealed.** It is replaced by: every merge updates code and tests; every release updates the release body and, if a trade-off was decided, one decision record.

---

## 3. Rules and what enforces them

### 3.1 Repository and CI

| Rule | Enforced by | Current state |
|---|---|---|
| `main` requires an always-running integration gate, strict up-to-date checks and no admin bypass | Owner-managed branch protection + `NOUS integration gate` | Missing — gate implementation and owner settings required; raw build workflow is path-filtered |
| Reviews are dismissed on new pushes; conversations must resolve | Branch protection | Missing — add |
| CI runs the checksum-verified repository Gradle bootstrap, never ambient system Gradle | `build.yml` must invoke `bash ./gradlew` from `AetherAI/` | **Missing on main.** Main still installs system Gradle and runs bare `gradle -p .`; PR #156 contains a candidate wrapper-only correction, not yet merged or verified on main |
| No workflow may push to `main` | Remove Penpot publish job and review workflow write permissions | Still violated on main; PR #156 is the candidate removal, not yet merged |
| Default workflow token is read-only and cannot approve PRs | Owner-managed org/repo Actions settings | Last observed as write/approve-enabled at 8e55ac3e; current settings require owner re-read |
| Actions must be SHA-pinned and restricted to an allowlist | Owner-managed Actions settings + workflow review | Last observed unenforced at 8e55ac3e; current settings require owner re-read |
| Every merge receives applicable mainline validation on its merge SHA | Always-running gate + post-merge workflow evidence | Not enforced until the gate is merged and owner configures branch protection |
| No check may assert on literal source text | Ban patterns like `ci/verify_committed_source.py`'s composable-name and AGP-version greps; assertions test behaviour | Violated |

### 3.2 Security

| Rule | Enforced by | Current state |
|---|---|---|
| Fail closed on unreadable credential, journal or backup state | A test per store: init failure, decrypt failure, truncation, wrong AAD — each must throw, never return empty | Still a mainline risk; PR #156 is the candidate remediation and is not merged |
| Every security invariant names its test | `docs/decisions/` record links test path; PR template requires it | No numbered decision records exist yet; index is planned |
| Signing material and third-party tokens are environment-scoped, never repo-scoped | Actions environments with required reviewers; delete unused secrets | Historical audit found 7 repo secrets and 3 possible orphaned Dropbox secrets; owner must re-inventory before changes |
| A secret with no consumer is deleted within one week | Monthly secret inventory check; CI job lists secret names and fails on allowlist mismatch | Missing |
| Credential-bearing HTTP has one policy object | Single client factory; no second HTTP stack without the same redirect/credential policy | Two stacks (OkHttp + Ktor) |
| Update installs require a digest bound to the selected release result | `AppUpdateManager` carries and verifies the selected asset digest | PR #156 candidate; not yet verified on main |
| Untrusted content is data, never instruction | Tool calls authorized by app policy, not model text; injection trajectory tests for web/screen content | Partially designed, untested |
| High-consequence modules have tests before feature work resumes | `PhoneCommandExecutor`, `NousAccessibilityControlService`, install path | Coverage gap remains; re-audit after current security PR and add behavior tests before claiming closure |

### 3.3 Code shape

| Rule | Enforced by | Current state |
|---|---|---|
| No source file over 2,000 lines; no new file over 800 | `ci/check_source_limits.py` in CI with a shrinking allowlist for existing offenders | Violated, unenforced |
| UI composables do not hold credentials or authorization state | Review checklist + the gate lives in a non-UI module with its own tests | Violated (`MainActivity`) |
| Owner/authorization state has exactly one owner object | One controller; UI reads it, never mirrors booleans | Three copies |
| Risky logic is unit-testable without an Activity | New code in plain Kotlin objects; Robolectric only at the Compose boundary | Not the norm |
| Dependencies change through a version catalog, one upgrade per PR | Catalog + Dependabot grouping; size budget gate stays | No catalog, no Dependabot |
| R8 keep rules are justified per line | Keep-rule diff requires a `-printusage` reference in the PR | Broad keeps |

### 3.4 Documentation

| Rule | Enforced by | Current state |
|---|---|---|
| No dated status documents; no per-build handoffs | Delete the families listed in Section 8; a `docs` CI check rejects `*_STATUS_*`, `*_HANDOFF_*BUILD*`, `*_BRANCH_INVENTORY_*`, `RESUME_READ_ORDER*` | ~100 files in `docs/` |
| At most one roadmap, one root README, one project map, one security checklist | `ci/check_docs_hygiene.py` in PR #160 | Checker is branch-only and its current run exposed a README-role false positive; not merged or green yet |
| Release body is the only changelog | Release workflow template | No releases |
| Decision records are append-only | `docs/decisions/README.md` index; numbering check is future work | No numbered records exist; manual review until automated check is added |

---

## 4. Phases

Each phase has a hard entry condition and measurable exit criteria. Do not start the next phase early; the failure mode being fixed is exactly "start everything in parallel".

### Phase 0 — Stop the bleeding (week 1)

Goal: `main` becomes trustworthy and nothing unverified ships.

Work:
1. Land one coherent P0 vault/security remediation. PR #156 (`security/audit-remediation-p0`) is the active candidate at head 48409d7a5d786b294898586ae373986ffff567a7. Android CI #2795 and CodeRabbit review are in progress. It is not merge-ready: verify credential-only recovery from permanently unreadable ciphertext, atomic legacy migration, exact linked-account values, first-launch restore retry state and update-digest/result binding. Do not merge #146, #149 or #150 independently; compare unique tests/invariants against #156 and preserve anything missing. Exact-head CI, review findings, combined GUI/security integration and post-merge mainline CI must pass. Physical ARM64/Keystore acceptance remains separate.
2. Implement and merge an always-running integration gate that runs on every PR and main push. It must always require docs hygiene, require Android CI for application/build changes, and require process-death validation for the paths it covers. Prove it on docs-only and app-code PRs before the owner configures branch protection, strict branch freshness, stale-review dismissal, conversation resolution and no admin bypass. **Dependency clarification:** P0 remediation PRs do not have to wait for this gate to exist, because that would leave the known security defect unremediated. Until the gate and owner-side branch protection are active, each such PR must have current-main comparison, exact-head required CI after the last commit, resolved blocking review threads, manual branch-freshness verification, and post-merge mainline CI on the merge SHA. The gate is a parallel governance work item; branch protection is not to be configured against a missing or path-filtered check.
3. Set the workflow token default to read-only, disable approval of pull requests by workflows, require SHA-pinned actions and reduce the allowed-actions set.
4. Have the owner remove the three unused Dropbox secrets and move signing secrets to a `release` environment. These are owner-only secret operations; an executor must stop rather than guess or delete values.
5. Remove every workflow path that can push to `main`; PR #156 is the candidate Penpot cleanup, not yet merged. **Main still uses `gradle/actions/setup-gradle` and bare `gradle -p .`; it does not yet use `bash ./gradlew`.** PR #156 proposes the wrapper-only bootstrap. Claim this fixed only after that change merges and the post-merge main workflow proves it. Restore caching only through the separately reviewed plan; do not introduce a second Gradle version pin.
6. Tag the current known-good commit and publish the release with APK hashes and an SBOM.

Exit criteria:
- The always-running gate is required by branch protection; a red, missing, stale or cancelled applicable check blocks merge without admin bypass.
- `loadProviderKeys` has no path returning empty on failure, proven by exact-head tests and post-merge mainline validation.
- No workflow holds an unnecessary `contents: write` permission or can push to `main`.
- One release exists with a verifiable APK, source SHA, metadata, SHA-256 and SBOM.

### Phase 1 — Trust floor (weeks 2–3)

Goal: the security claims become executable.

Work:
1. Characterization tests for `PhoneCommandExecutor` (confirm-vs-act paths) and `NousAccessibilityControlService` (allowlist denials, audit records).
2. Consolidate owner/authorization state into one controller; delete mirrored booleans.
3. Require update digests on the non-interactive install path.
4. Single HTTP policy object; wrap or remove the second stack.
5. Prompt-injection trajectory tests: web page text and screen text that attempts tool use must not authorize anything.
6. `docs/decisions/0001-security-invariants.md` listing each invariant and its test path.

Exit criteria:
- Every invariant in the decision record maps to a passing test.
- No high-consequence module has zero test references.
- No duplicated authorization state.

### Phase 2 — Architecture extraction (weeks 3–6)

Goal: the app stops being one file.

Order matters; the vault and authorization work must land first or conflicts compound.

1. Extract session/credential state out of `MainActivity` into the existing controller (no behaviour change).
2. Extract TTS/audio host.
3. Split per-destination composables; introduce a screen-level state holder per destination.
4. Introduce `ci/check_source_limits.py` with an allowlist that only shrinks; no new violations.
5. Narrow R8 keeps using existing `-printusage` output; re-measure APK budgets.

Exit criteria:
- No file over 2,000 lines.
- `MainActivity` under 1,500 lines and contains no storage or crypto calls.
- Source-limit check fails the build on a new 900-line file.
- Lite APK within budget after keep-rule narrowing or a documented decision to keep the budget.

### Phase 3 — Distribution decision gate (week 6, blocking)

Goal: decide what this product is allowed to do, before building more of it.

Two viable answers, pick one and record it as a decision:

- **Sideload-first.** Keep SMS, call, install-packages and accessibility. Then the requirements are: signed-update story with digests, public threat model, explicit "installing an APK grant is a root-equivalent trust decision" warning, no store listing claims.
- **Play-first.** Drop `READ_SMS`, `SEND_SMS`, `RECEIVE_SMS`, `REQUEST_INSTALL_PACKAGES`, and reduce accessibility to declared accessibility use. Then the assistant loses phone automation and the roadmap must say what replaces it.

Exit criteria: `docs/decisions/000X-distribution.md` exists; `AndroidManifest.xml` matches it; README states distribution honestly.

Do not resume feature expansion before this gate.

### Phase 4 — Capability work (post-gate)

The product direction from the previous roadmap is preserved, re-sequenced against the gate:

1. **Provider intelligence** — Free Only enforcement, catalog-grounded eligibility, quota-source distinctions. Already largely built; needs the test and decision record trail.
2. **Agent execution** — durable tasks, idempotency, checkpoints, owner approval. Keep the app-owned tool registry and exact-action approval; add injection trajectory coverage.
3. **Interface** — minimal conversation-first, Work Center behind disclosure. Now extracted, so it can change without touching security code.
4. **Local inference** — Lite/Full split, size budgets, energy and startup measurement.
5. **Release engineering** — provenance attestation, dependency verification, reproducible artifacts. Moves earlier if Phase 0 review shows a supply-chain gap that matters more than features.

---

## 5. Product direction (retained)

NOUS is a local-first, free-first personal assistant that reasons, researches and carries out owner-authorized work, with a transparent Work Center and owner-controlled security. Free Only is the default; paid services need explicit owner approval. No "hack-proof" claims; defense in depth with evidence.

What changes is the claim discipline: a capability is "in the product" when a release contains it and a test proves its boundary. Not when a status file says so.

---

## 6. Additions worth making now

These were not in the previous roadmap and matter given what the app is.

1. **Prompt injection is the primary agent risk.** The app reads web pages, documents and screen text, then acts. App-owned tools plus approval is the right shape, but the boundary must be tested with adversarial content, and tool authorization must never be derivable from model output. Add a decision record and trajectory tests in Phase 1.
2. **Licence.** A public repo with no `LICENSE` is all-rights-reserved; "all free" is not legally true. Choose a licence in Phase 0, or make the repo private. This also determines whether contributions are possible.
3. **Vulnerability disclosure.** Add `SECURITY.md` with a private reporting route. An app with SMS and accessibility access will receive reports; without a route they go public.
4. **Diagnosability without leakage.** The codebase logs almost nothing (`android.util.Log` appears once), which makes device acceptance and field bugs hard to triage. Add a redacted structured logger with an explicit "never log credentials, message bodies or screen text" rule and a test for the redactor.
5. **Backup format versioning.** The v4 envelope accepts a KDF iteration range. Record the compatibility policy and a forward path (v5) before a second format exists, so restores never become guesswork.
6. **Secret inventory and rotation dates.** The audit found live credentials with no consumer. Add rotation dates to the secret policy; an unrotated signing key with no recorded owner is an incident waiting for a trigger.
7. **Metrics over narrative.** Leading indicators catch drift before it becomes another audit: PR age, check bypass count, branch count, files over limit, docs files added, secrets without consumer, tests per high-risk module.

---

## 7. Metrics and thresholds

Collected by CI into one generated status page. Breach is a review trigger, not a crisis.

| Metric | Healthy | Act when |
|---|---|---|
| PRs merged with a red/missing required check | 0 | Any — revert or fix forward same day |
| PR open age (p75) | under 3 days | over 7 days — split or close |
| Remote branches | under 15 | over 30 — prune zero-ahead and stale |
| Files over 2,000 lines | decreasing | any increase — block |
| High-risk modules with zero test references | 0 | any — block feature work |
| Secrets without a consumer | 0 | any — delete within a week |
| Docs files added per month | 0–2 | over 5 — something is being narrated instead of tested |
| Time from tag to release asset | under 1 day | over 3 days — release path is broken |
| Checks cancelled/failing on `main` | 0 | any on `main` — stop merging |

---

## 8. Documentation system

**Keep** (one canonical file per role; no duplicate dated status or handoff snapshots):
- `README.md` — what it is, how to build and test, where decisions live, distribution status. Under 150 lines.
- `docs/ROADMAP.md` — this document.
- `docs/NOUS_PROJECT_MAP.md` — module boundaries and ownership. Update only when structure changes.
- `docs/NOUS_SECURITY_REVIEW_CHECKLIST.md` — security invariants and review coverage.
- `docs/decisions/README.md` plus numbered decision records — append-only trade-offs; no numbered records have been migrated yet.
- A root `SECURITY.md` vulnerability-reporting policy is still planned; it is distinct from the security checklist.

**Delete or archive to a single `docs/archive/` folder, then stop referencing:**
- `NOUS_BUILD*_STATUS*.md`, `NOUS_STATUS_*`, `NOUS_BUILD239/240/241_STATUS.md`
- `NOUS_MASTER_HANDOFF*.md` and every `*_HANDOFF_*BUILD*` / `*_HANDOFF_2026-*` variant
- `NOUS_BRANCH_INVENTORY_*` (all dated copies) and `NOUS_GITHUB_CLEANUP*`
- `NOUS_RESUME_READ_ORDER_*`, `NOUS_SESSION_LOG_*`, `NOUS_ARTIFACT_VERIFICATION_*`
- `NOUS_README_HISTORICAL_CHECKPOINTS_*` and the checkpoint stack at the top of the old roadmap
- `NOUS_DOCUMENTATION_COMPLETENESS_DIRECTIVE_*` (superseded by Section 3.4)

**Keep** the active GUI direction/research note while it governs product implementation; archive superseded design drafts. A research note that changed no decision is not a decision record.

**Rule:** if deleting a document would lose information someone needs, that information belonged in a test, a decision record or a release body.

---

## 9. One-time migration checklist

Ordered; each step is independently verifiable.

1. Land the coherent Phase 0 remediation PRs only after exact-head checks, review resolution and branch-freshness gates pass. Do not plan a temporary owner bypass; any emergency exception must be explicitly authorized, narrowly scoped and recorded.
2. Create the release tag and publish the first release.
3. Keep the canonical docs at the paths listed in Section 8; archive superseded material without deleting evidence; require docs-hygiene on every PR and main push.
4. Add `LICENSE`, `SECURITY.md`, `CODEOWNERS`, PR template, issue templates.
5. Add Dependabot, CodeQL, dependency-review, SBOM scan.
6. Prune branches: zero commits ahead of `main`, no open PR, older than 14 days. Do it from the CLI; keep `archive/build178-*` and any branch with unmerged unique commits until ported or explicitly abandoned.
7. Close the PRs superseded by Phase 0 work, with a one-line reason (they are preserved by branch, not by prose).
8. Defer a generated status page until it can be generated from live GitHub checks and artifact metadata; never substitute hand-written status for evidence.

---

## 10. Open risks

| Risk | Why it matters | Where handled |
|---|---|---|
| Accessibility + SMS + install permissions | Root-equivalent surface; store-incompatible | Phase 3 gate |
| Untrusted web/screen content driving tools | Injection, exfiltration | Phase 1 trajectory tests |
| Signing key in repo-scoped secret | Any workflow can read it | Phase 0 item 4 |
| Vault silent-empty risk on main until PR #156 is merged | Credential loss, overwrite of recoverable state | Phase 0 item 1; exact-head review and post-merge tests |
| MainActivity remains a large shared edit surface; PR #155 and #156 overlap it | Conflicts, accidental regressions | Integrate branches on a tested feature-integration branch before main merge; Phase 2 modularization |
| Distribution and release signing remain unverified | Roadmap and permissions contradict | Phase 3; owner decision and release-environment setup |
| No licence | "Free" unenforceable, contributions unclear | Phase 0/section 6 |

---

## Appendix A — PR template

```
## What and why
(one paragraph, link the issue)

## Scope
- Files in scope:
- Explicitly out of scope:

## Security invariants touched
- Invariant:
- Test that proves it:

## Verification
- [ ] Full + Lite unit tests
- [ ] Lint
- [ ] R8 minify
- [ ] Lite APK within 29,360,128 bytes
- [ ] Process-death (if durable state touched)
- [ ] Device check (if UI or permissions touched) — device, Android version, result

## Rollback
(revert commit / feature flag / no data migration)
```

## Appendix B — Release checklist

- [ ] `versionCode` and `versionName` bumped in one commit
- [ ] Required checks green on the tagged commit
- [ ] Tag `vX.Y.Z` signed, pushed
- [ ] Release assets: Full APK, Lite APK, `SHA256SUMS`, SBOM, source archive
- [ ] Release body: user-visible changes, security changes, known issues, upgrade notes
- [ ] Decision records referenced from the release body, if any were added
- [ ] Device acceptance recorded (device, OS, result)

## Appendix C — Decision record template

```
# NNNN — Title
Status: proposed | accepted | superseded by NNNN
Date:
Context: (what forced a decision)
Decision: (what we will do)
Alternatives rejected: (and why)
Consequences: (what becomes harder, what becomes possible)
Enforced by: (test path, CI check, or setting)
```

## Appendix D — CI jobs the repo should have

1. `build` — tests, lint, R8, APKs, size budgets, SBOM (exists).
2. `process-death` — durable state recovery (exists, currently red; repair or drop its claims).
3. `supply-chain` — SBOM scan, dependency verification, secret-name allowlist.
4. `source-limits` — file size and banned patterns.
5. `docs-hygiene` — banned filename families, single-role documents, link check.
6. `release` — tag-triggered, produces signed artifacts with checksums and attestation.

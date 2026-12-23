## 2026-12-23 parser milestone

PR #306 parser/attachment hardening passed exact-head Full/Lite Android CI on `2eb875ff1dd2c64c54dc685b03ab7e4968aad6f9`: 910 Full tests + 910 Lite tests, zero failures, Android Lint, R8 release minification, APK assembly, size budgets, CycloneDX SBOM (296 components), and OSV scan step all passed. The largest parser stress checks completed in 0.005–0.074 seconds per variant. CI debug APK bundle artifact `17712310204` was verified with archive SHA-256 `e6b601e5443b03d7eaa27a0f22c32fdb6877e7fba2d8a2c0a2922203d89dcb5d`. The APKs retain Build378 version metadata and are not owner-signed releases or device-accepted builds. Fresh independent review and selective integration into #210 remain.

# Parser final regression checkpoint — 2026-12-23 21:40 UTC

**PR #306:** `androidharness-evaluation`
**Latest PR head:** `e10a48bae4b1929e4b5f47aa4cfd9e6de11aa075` (31 ahead / 0 behind main `40a2357c6f42c8086fbd89515502a6fa19c1250c`).
**Code/test checkpoint:** `e10a48bae4b1929e4b5f47aa4cfd9e6de11aa075`; this adds an output-cap boundary regression test. Earlier implementation checkpoint `3a02d32ff05f2e99a20a00072511931cf114e2c6` contains the parser and attachment implementation.
**Validation:** Docs hygiene `51443723199` passed; Agent Continuity `51443723182` queued; Android Full/Lite `51443723203` running.

## Parser and attachment invariants
- HTML input is bounded to 1 MiB; output including ellipsis is bounded to `maxChars`, including the one-character edge case.
- Active script/style/noscript removal occurs while segmenting CDATA in one pass; CDATA payloads remain literal.
- Raw-text close searches cache negative results per tag during monotonic scans; repeated unpaired self-closing active tags do not rescan the same suffix.
- Metadata recognizes `name` and `property` independently and applies the same self-closing active-tag rule.
- HTML attachments consume parser status results; input/output truncation propagates into `wasTruncated` and a user-visible warning, including blank retained prefixes.
- The duplicate unused active-element helper path is removed after checking callers.

## Remaining gates
- Exact-head Full/Lite tests, lint, R8, APK assembly/size and SBOM/OSV on `e10a48`.
- Fresh independent review; prior CodeRabbit review was on `fac6463`, not this latest test head.
- No merge, release or owner-device acceptance is claimed. Keep deferred PR #199 archive work separate.

**Next action:** finish exact-head CI and continuity, inspect any failures, then complete independent review and selective integration planning.

---

# Parser follow-up fixes committed — 2026-12-23

**PR #306** — [androidharness-evaluation](https://github.com/rjmjr69/Nous/pull/306)
**Latest PR head:** `94b326b733c6bdc06bcc9d412a0ae281e2659937` (31 commits ahead / 0 behind main `40a2357c6f42c8086fbd89515502a6fa19c1250c`). **Code checkpoint:** `d8d8e68325647388561d5e70d445f934a1cb7cfb`; later commits are documentation-only.
**Status:** parser/attachment fixes committed. On latest docs head, Docs hygiene `51423827902` and Agent Continuity `51423827896` passed; Android Full/Lite CI `51423827785` (job `158899156953`) is still running. Earlier green parser runs do not validate the new code checkpoint.

## Verified source changes on this checkpoint

- Raw-text close searches now cache a missing closing token per tag during monotonic scans. Repeated unpaired self-closing `script`, `style` and `noscript` tags no longer rescan the same suffix.
- Metadata extraction checks `name` and `property` independently; an unsupported `name` no longer masks `og:description`.
- Metadata scanning follows the sanitizer's self-closing active-tag rule: consume through a matching close when present; otherwise skip only the self-closing opener.
- Removed the unused duplicate `findTagToken` / `stripElementContents` / `HtmlSanitizationResult` path after confirming it had no callers.
- HTML attachment extraction now consumes `htmlToReadableTextWithStatus()`, propagates parser input/output truncation into `wasTruncated`, and emits a warning even when no readable prefix remains.
- Output ellipsis now remains within the requested parser character cap.
- Added parser regression coverage for mixed metadata identifiers, paired/unpaired self-closing active tags, repeated-tag scan bounds, output cap, and attachment-level 1 MiB truncation (including blank retained prefix).

## Commits

- Parser scan/metadata + dead helper removal: `9cda2ed7344e54b36f3531ea0bb3eb8926741733`
- DocumentExtractor truncation propagation: `4b36a08d4d94a80d3561fa75b9f769907bf81c1f`
- Parser regression tests: `191f5fb13cdfabfe2ff97e2c092ce914fb03f232`
- Attachment regression tests: `60b5e0a61f0e64c095e13b9aa8a5da2c4d01de44`
- Independent metadata identifier fix: `d8d8e68325647388561d5e70d445f934a1cb7cfb`

## Exact-head validation

- Docs hygiene run `51423827902`: **passed** on `94b326b733c6bdc06bcc9d412a0ae281e2659937`.
- Agent continuity run `51423827896`: **passed** on `94b326b733c6bdc06bcc9d412a0ae281e2659937`.
- Android Full/Lite run `51423827785`, job `158899156953`: **in progress** on `94b326b733c6bdc06bcc9d412a0ae281e2659937`; current job is running Full/Lite unit tests, lint and APK assembly.
- The code-bearing checkpoint remains `d8d8e68325647388561d5e70d445f934a1cb7cfb`; the final `94b326b` commit is docs-only.
- The earlier successful 901-test / 8,000-block timings and Build378 debug artifact hashes belong to source `fac6463ed6db5462937d03cbe2b9b2aa4ed54e22` only; they do not validate this new code.

No merge, release, or owner-device acceptance is claimed. Keep parser integration separate from PR #199's stale broad branch. Continue independent PR #280, #283 and #210 validation while Android CI runs. PR #199's unrelated archive-expansion and ResearchWorkspace work remains deferred.

---

## 2026-12-23 — parser correction exact-head validation passed

PR #306 exact head `fac6463ed6db5462937d03cbe2b9b2aa4ed54e22` passed Full/Lite CI `51219414662` (901 tests each, zero failures), including the existing 8,000-script-block performance guard (0.042 s Full / 0.035 s Lite versus a 2-second budget). Lint, R8, APK assembly/size, SBOM, OSV, docs hygiene and continuity passed. Debug Build378 artifacts are not Build380 and are not owner-signed release APKs. PR #306 is review-ready but remains unmerged.

See [parser evaluation and validation](ANDROIDHARNESS_PARSER_EVALUATION_2026-12-23.md).

---

# Live integration update — 2026-12-17 handset compatibility and APK tiers

See [HANDSET_COMPATIBILITY_AND_APK_TIERS_2026-12-17.md](HANDSET_COMPATIBILITY_AND_APK_TIERS_2026-12-17.md) for the full device matrix, market context and packaging decision.

- **Packaging:** Lite is the default universal baseline; Full is an optional enhanced edition. No large model is bundled in either APK. Full may provide separately downloaded, owner-approved local models; both flavors must retain a useful model-independent path.
- **Galaxy S23:** Google's published ML Kit direct Gemini Nano custom-generation/agent matrix does not list the S23. Galaxy AI marketing features and the Snapdragon 8 Gen 2 Hexagon NPU are not proof of AICore/Gemini Nano API access. Treat S23 as strong Android hardware that may support smaller local models through another runtime, but verify by runtime probe and benchmark.
- **Market sizing:** there is no trustworthy universal public count of active handsets that support third-party local foundation models. Google's list names dozens of models across Nano 2/3/4 generations but includes tablets/Chromebooks and conditional rollouts. Avoid extrapolating model count to installed-base share.
- **Validation:** add S23, one official Nano 4 phone, Pixel 9/Nano 3, a recent upper-midrange phone and a 4–6 GB budget phone to the physical-device matrix. Measure latency, RAM, storage, battery, thermals, offline behavior and crash recovery.
- **Current integration queue:** #204 Full/Lite CI is still running (job 154660559528) on exact head 0e1f7061452a9126ec6a9d4eb2a335448048f88a; #210/#211/#221/#222/#223 historical exact-head checks passed but branches conflict with current main and must be reconciled and revalidated. Do not merge on historical evidence alone.

---

# NOUS Roadmap v2 — Build System That Cannot Drift

**Status:** canonical roadmap; it supersedes the archived `NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md` checkpoint stack and coordinates with `README.md`
**Last synchronized against main:** `7d06a77497857bd26da3e9e8b5d0810e89c4528c` (2026-12-16)
**Owner:** repository owner
**Rule of this document:** a rule that has no enforcement mechanism is deleted, not written down.

## Live integration order — 2026-12-16 (verified current checkpoint)

**Verified release baseline:** Build378 / 1.10.324 / versionCode 378 / app source b3f969c62f8faea92257b52856cb43a7dbda673f. Full/Lite APK hashes and sizes are recorded in agent-state.json. No Build379 mainline artifact or physical ARM64 acceptance is verified.

**Current main before this roadmap commit:** ace2447c657174fc4161f5a4b795c34554a43a63. Main docs hygiene 49685054763 and recovery snapshot 49685054826 passed on parent d0e58d96ee2be1083b27fd0335f76904f5f92b32. The continuity gate must be verified on the resulting documentation commit; never infer success from a previous SHA.

1. **PR #204 — combined security/restore candidate.** Exact head 440d28c0885295b76febd6d562bcd5cfdceb038f; 54 ahead / 24 behind main. Docs hygiene 49699092307 and continuity 49699092247 passed; Android Full/Lite 49699092316 is running; process-death/no-replay 49699092336 passed. A test expectation defect was fixed: the restore policy uses Kotlin require() and therefore throws IllegalArgumentException, not IllegalStateException. PR #195 and #200 are superseded and must not be merged separately. Reconcile current-main commits and rerun all exact-head gates before merge.
2. **PR #205 — Gradle bootstrap and recovery infrastructure.** Exact head 8ff45d450813f8ed5fdfab4d5f593e10eb2a9275; 55 ahead / 20 behind main. Exact-head Linux bootstrap 49698971323, Windows bootstrap 49698971199, docs hygiene 49698971238 and continuity 49698971270 passed. POSIX installer lock now records the real PID; Windows response-body reads enforce a single deadline through per-read timeouts; verified-cache backup cleanup is outside the rollback block. Android run 49698971281 is on attempt 2 after attempt 1 could not resolve the external CycloneDX Gradle plugin marker; process-death run 49698971277 is queued. Earlier process-death attempt on older head failed due emulator Android system-service startup/foreground probe instability, not a proven NOUS assertion. Three current review threads were resolved after fixes; fresh independent review and exact-head Android/process-death evidence remain required. PR #201 is superseded.
3. **PR #199 — parser/research integrity.** Head 6a01e1395d7212dcb689efd45cfadd7b53f606e3; 121 ahead / 102 behind. No exact-head CI evidence. Preserve HTML/CDATA, malformed-input safe-prefix and bounded archive extraction changes, but port/reconcile the smallest scope against current main; do not merge the historical branch wholesale.
4. **PR #203 — GUI progressive disclosure and provider provenance.** Head 373a990a3425af20c983a007b5bbfe6810eeb308; 72 ahead / 102 behind; GitHub reports mergeable=false / dirty; all 9 review threads are resolved, but the latest provider-label sink fix has no exact-head CI. Port only minimal chat-first UI and truthful upstream-provider attribution changes onto current MainActivity. Preserve uncluttered navigation; require accessibility and physical ARM64 visual acceptance.
5. **Superseded workstreams.** PR #195/#200 remain Draft/superseded by #204; PR #201 remains Draft/superseded by #205. Keep them closed out only after their replacement candidate has passed, merged and been validated on main.

**Merge gate:** exact-head Full/Lite tests, lint, R8/APK evidence, process-death/no-replay, docs hygiene, continuity, fresh independent review and current-main reconciliation are mandatory. Resolved inline comments are not approvals. Branch-protection read returned GitHub API 403; confirm approval requirements through authorized repository settings. Do not claim branch protection was verified or changed.

**Parallel-work rule:** keep #204/#205 CI moving while independently reviewing #199/#203, research compatibility warnings, and maintain the handoff/ledger. Never wait idle for one workflow and never create a branch that is left unvalidated.

## 1. Why the previous process failed

Five root causes. Each one is a design error in the process, not a lapse in effort.

| # | Root cause | Evidence | What it produced |
|---|---|---|---|
| R1 | Rules were obligations in prose, not gates in machines | Branch protection has no required checks; PRs #139/#141/#142 each merged 6–8 s after opening | "Verified" claims that nothing verified |
| R2 | `main` was declared documentation-only, so code lived on branches | Old roadmap: "Main owns documentation and coordination only"; 264 branches besides main, 22 with zero commits ahead | 253–265 branch inventories, rebase/port cycle, no releasable trunk |
| R3 | Status was hand-written per build | 99 of last 300 commits are `docs:`; README wrong in 4 measurable ways within hours | Documentation churn that consumed the time it was meant to protect |
| R4 | No immutable artifacts | No tags, no releases; artifacts expire in 30–90 days; `versionCode` fixed at 335 while labels reached Build377 | Build numbers that resolve to nothing; evidence that evaporates |
| R5 | One file held the whole app | `MainActivity.kt` 11,441 lines; every open security PR edits it | Guaranteed conflicts, untestable logic, three competing vault fixes |

The old roadmap also carried good ideas — Free Only, owner authorization, evidence over assertion, device acceptance separate from CI. Those survive below. What does not survive is the checkpoint-preparation habit, the branch-per-build model, and documentation as the source of truth.

---

## 2. Operating model

Four decisions replace the old process. Everything in Section 3 follows from them.

**M1 — Trunk-based, always releasable.** `main` is the only long-lived branch and it must always build, test and ship. Work happens on short-lived branches (target: under 3 days, one PR, one concern). No branch is named after a build number. No branch is a documentation channel. If a change cannot merge within a few days, it is split, not parked.

**M2 — Releases are the source of truth.** Every shipped state is a signed tag `vX.Y.Z` with `versionCode` bumped, plus a release carrying the APK, its SHA-256, the SBOM and the source archive. Anything not in a release is not claimed. Prose never describes a build that has no tag.

**M3 — Status is generated, not written.** CI publishes: latest green commit on `main`, current `versionCode`, open PR queue, check status, branch count. Nobody hand-writes current state. Hand-written status files are deleted.

**M4 — Decisions are recorded once, in one place.** Durable trade-offs go to `docs/decisions/NNNN-slug.md`. Change notes go in release bodies. The repo keeps a small number of documents and keeps them true.

Corollary: **the documentation rule ("every change updates six documents") is repealed.** It is replaced by: every merge updates code and tests; every release updates the release body and, if a trade-off was decided, one decision record.

---

## 3. Rules and what enforces them

### 3.1 Repository and CI

| Rule | Enforced by | Current state |
|---|---|---|
| `main` requires the `build` and `process-death` checks, up to date, no bypass for routine merges | Branch protection / ruleset | Missing — add |
| Reviews are dismissed on new pushes; conversations must resolve | Branch protection | Missing — add |
| CI runs the repo's own entry point (`./gradlew`), not ambient `gradle` | `build.yml` uses `./gradlew`; commit `gradle-wrapper.jar` or document the bootstrap | Missing — fix |
| No workflow may push to `main` | Remove `publish` job's `git push` in `penpot-readonly-plugin.yml`; review any workflow with `contents: write` | Violated |
| Default workflow token is read-only and cannot approve PRs | Org/repo Actions settings | Violated (`write`, approve allowed) |
| Actions must be SHA-pinned and restricted to an allowlist | `sha_pinning_required: true`, `allowed_actions` reduced | Unenforced |
| Every push to `main` produces a green build or is reverted | Branch protection + a revert-by-default habit | Not enforced |
| No check may assert on literal source text | Ban patterns like `ci/verify_committed_source.py`'s composable-name and AGP-version greps; assertions test behaviour | Violated |

### 3.2 Security

| Rule | Enforced by | Current state |
|---|---|---|
| Fail closed on unreadable credential, journal or backup state | A test per store: init failure, decrypt failure, truncation, wrong AAD — each must throw, never return empty | Violated (`loadProviderKeys`) |
| Every security invariant names its test | `docs/decisions/` invariant list links test path; PR template requires it | Missing |
| Signing material and third-party tokens are environment-scoped, never repo-scoped | Actions environments with required reviewers; delete unused secrets | Violated (7 repo secrets, 3 orphaned Dropbox) |
| A secret with no consumer is deleted within one week | Monthly secret inventory check; CI job lists secret names and fails on allowlist mismatch | Missing |
| Credential-bearing HTTP has one policy object | Single client factory; no second HTTP stack without the same redirect/credential policy | Two stacks (OkHttp + Ktor) |
| Update installs require a published digest | `AppUpdateManager` rejects no-digest unless owner explicitly overrides | Not required |
| Untrusted content is data, never instruction | Tool calls authorized by app policy, not model text; injection trajectory tests for web/screen content | Partially designed, untested |
| High-consequence modules have tests before feature work resumes | `PhoneCommandExecutor`, `NousAccessibilityControlService`, install path | Zero tests today |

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
| At most one roadmap, one README, one project map, one security checklist | Same check: fail on a second file matching those roles | Duplicated |
| Release body is the only changelog | Release workflow template | No releases |
| Decision records are append-only | `docs/decisions/` numbering check | None exist |

---

## 4. Phases

Each phase has a hard entry condition and measurable exit criteria. Do not start the next phase early; the failure mode being fixed is exactly "start everything in parallel".

### Phase 0 — Stop the bleeding (week 1)

Goal: `main` becomes trustworthy and nothing unverified ships.

Work:
1. Merge one vault fix (#146), close #149/#150, carry their extra assertions forward as issues. Add the four fail-closed tests.
2. Add required checks, stale-review dismissal, conversation resolution.
3. Read-only default token, approve-reviews off, SHA pinning required, allowed-actions reduced.
4. Delete the three Dropbox secrets; move signing secrets to a `release` environment.
5. Remove the workflow push to `main`; switch CI to `./gradlew`.
6. Tag the current known-good commit and publish the release with APK hashes and SBOM.

Exit criteria:
- A red or missing check blocks merge without an explicit bypass.
- `loadProviderKeys` has no path returning empty on failure, proven by tests.
- No workflow holds `contents: write` on `main`.
- One release exists with a verifiable asset.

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

**Keep** (four roles, one file each):
- `README.md` — what it is, how to build and test, where decisions live, distribution status. Under 150 lines.
- `docs/ROADMAP.md` — this document.
- `docs/PROJECT_MAP.md` — module boundaries and ownership. Regenerated when structure changes.
- `docs/SECURITY.md` and `docs/decisions/` — invariants, threat model, one file per trade-off.

**Delete or archive to a single `docs/archive/` folder, then stop referencing:**
- `NOUS_BUILD*_STATUS*.md`, `NOUS_STATUS_*`, `NOUS_BUILD239/240/241_STATUS.md`
- `NOUS_MASTER_HANDOFF*.md` and every `*_HANDOFF_*BUILD*` / `*_HANDOFF_2026-*` variant
- `NOUS_BRANCH_INVENTORY_*` (all dated copies) and `NOUS_GITHUB_CLEANUP*`
- `NOUS_RESUME_READ_ORDER_*`, `NOUS_SESSION_LOG_*`, `NOUS_ARTIFACT_VERIFICATION_*`
- `NOUS_README_HISTORICAL_CHECKPOINTS_*` and the checkpoint stack at the top of the old roadmap
- `NOUS_DOCUMENTATION_COMPLETENESS_DIRECTIVE_*` (superseded by Section 3.4)

**Convert** design/research docs worth keeping into decision records or delete them; a research note that changed no decision is not a durable artifact.

**Rule:** if deleting a document would lose information someone needs, that information belonged in a test, a decision record or a release body.

---

## 9. One-time migration checklist

Ordered; each step is independently verifiable.

1. Land Phase 0 items 1–5 as five small PRs, each with green required checks (the first merges will need a temporary owner bypass — record them).
2. Create the release tag and publish the first release.
3. Move surviving documents into the four roles; archive the rest in one commit; add the `docs` filename check.
4. Add `LICENSE`, `SECURITY.md`, `CODEOWNERS`, PR template, issue templates.
5. Add Dependabot, CodeQL, dependency-review, SBOM scan.
6. Prune branches: zero commits ahead of `main`, no open PR, older than 14 days. Do it from the CLI; keep `archive/build178-*` and any branch with unmerged unique commits until ported or explicitly abandoned.
7. Close the PRs superseded by Phase 0 work, with a one-line reason (they are preserved by branch, not by prose).
8. Publish the generated status page and remove status updates from PR bodies.

---

## 10. Open risks

| Risk | Why it matters | Where handled |
|---|---|---|
| Accessibility + SMS + install permissions | Root-equivalent surface; store-incompatible | Phase 3 gate |
| Untrusted web/screen content driving tools | Injection, exfiltration | Phase 1 trajectory tests |
| Signing key in repo-scoped secret | Any workflow can read it | Phase 0 item 4 |
| Vault silent-empty on main today | Credential loss, overwrite of recoverable state | Phase 0 item 1 |
| God file blocking every security fix | Conflicts, no tests | Phase 2 |
| Distribution undecided | Roadmap and permissions contradict | Phase 3 |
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

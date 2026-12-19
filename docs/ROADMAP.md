# Free online model network — Build390

Add optional runtime access to eligible free online models as a first-class NOUS capability. The first adapter is Kilo anonymous free-model access; existing OpenRouter, Groq and Gemini routes remain governed by their own API-key, account-tier and quota rules. Runtime free-model access is opt-in, local-first, resource-aware, and fail-closed. See [FREE_ONLINE_MODEL_NETWORK.md](FREE_ONLINE_MODEL_NETWORK.md) for the architecture, privacy contract and acceptance gates.

# Official product direction — Android-first JARVIS

The governing mission is [NOUS Android JARVIS Mission Directive](NOUS_ANDROID_JARVIS_MISSION_DIRECTIVE.md). It supersedes earlier broad JARVIS wording and sets the practical target: an Android-native personal intelligence and task-execution system that is free-first, local/resource-aware, owner-controlled and honest about platform limits.

**Non-negotiable priorities:** preserve reliable Q&A and Build380 as the known-good fallback; use Android/local deterministic capabilities before AI; use free/open-source and eligible free AI resources; never make paid calls without explicit owner approval; minimize battery, RAM, thermal load, storage, bandwidth and APK size; respect Android permissions/background limits; verify every consequential task result.

**Execution order:** (1) reliable assistant and Full/Lite packaging; (2) permission-aware Android task execution and verification; (3) local intelligence and efficient free-provider routing; (4) low-power awareness; (5) carefully selected free integrations; (6) advanced coordinated assistance within owner-approved boundaries.

Development-time free AI assistance is documented in [FREE_AI_DEVELOPMENT_ASSISTANCE.md](FREE_AI_DEVELOPMENT_ASSISTANCE.md): use eligible free models as sanitized, read-only research and review specialists, never as autonomous repository authorities.\n\nThe cinematic JARVIS concept is inspiration, not a requirement to build cloud-heavy, multi-device or fictional capabilities. Android-first implementation governs scope. See the directive for architecture, safety, acceptance and resource rules.

---

# Live integration checkpoint — Build387 (2026-12-18)

- Build386 failed Kotlin compilation because MainActivity.kt contained two appended duplicate UI/helper fragments.
- Build387 restores the clean Build385 chat/setup implementation and applies the six focused SMS/owner-confirmation hunks from PR #223. Exact-head Kotlin compilation must prove the repair.
- Build387 identity: `1.10.333`, code `387`; Build384's R8/resource-shrunk Full/Lite debug packaging and unchanged size budgets are retained.
- Build386 permission-safety files remain: least-privilege manifest, Assistant-role + READ_SMS policy, no direct SmsManager send, owner-session-bound notification reply/Messages draft, Bluetooth CONNECT guard, tests.
- Require exact-head Android Full/Lite CI, APK size checks, process-death/no-replay, docs hygiene and continuity before merge or APK delivery.
- Build384 artifacts do not include Build385/386/387 changes. Galaxy S23 acceptance remains pending.

See [BUILD387_CHANGELOG.md](../AetherAI/BUILD387_CHANGELOG.md) and [ACTIVE_HANDOFF.md](ACTIVE_HANDOFF.md).

---
# Build386 parallel permission-safety workstream — 2026-12-18

- Prepared branch `feature/build386-permission-safety-20261218` from Build385's chat-recovery candidate. Current code head before ledger update: `7184fad2e67d09e4fb061a7daecf505961f87fe0`. It is not promoted to PR #230 yet.
- Build386 / `1.10.332` / versionCode `386` inherits Build385's unsupported-capability provider failover and Full/Lite first-run setup corrections.
- Ported the focused permission-safety slice from PR #223: remove unused SMS/audio/alarm permissions; require NOUS default Assistant role plus explicit READ_SMS permission for inbox access; remove direct SmsManager sending; require editable owner-confirmed messaging bound to the active owner session; use notification reply or an unsent Messages draft; gate Android 12+ Bluetooth state on BLUETOOTH_CONNECT.
- Added SMS access/dispatcher tests, a source-level manifest/flow contract, and emulator workflow path filters. Exact-head Build386 tests, lint, size audit, artifact upload, process-death, docs hygiene and continuity are pending.
- PR #230 Build384 process-death/no-replay passed on the minified Lite debug APK; docs hygiene and continuity passed. Its Full/Lite Android CI and APK size gate remain in progress.
- After Build384 resolves, promote Build386 to PR #230 and rerun all exact-head checks. Only then proceed to merge and retrieve verified APKs. Do not merge PR #223 or #234 wholesale.

---

# Build385 parallel chat-recovery workstream — 2026-12-18

- Prepared branch `feature/build385-chat-routing-setup-20261218` from PR #230's Build384 candidate code; current code head before ledger update `360821bdd2da15492e5d6d7853895e497ee92ad9`. It is not promoted to PR #230 yet.
- Build385 / `1.10.331` / versionCode `385` fixes a concrete failover defect: `UNSUPPORTED_CAPABILITY` from Gemini Nano now permits trying the next eligible owner-authorized route in both buffered and streaming paths. Free-only and paid authorization gates remain in force; fallback-disabled and partial-stream behavior are covered by tests.
- Build385 restores reliable Full first-run local-model setup persistence and adds a distinct Lite first-run provider setup offer when no configured provider/account or valid custom endpoint exists. The Lite offer is gated by the installed `.lite` package identity and does not initiate downloads, connections, model requests or paid use.
- PR #230 Build384 process-death/no-replay passed on the minified Lite debug APK; docs hygiene and continuity passed. Android Full/Lite tests, lint, APK assembly and size validation remain in progress.
- After Build384 gates resolve, fast-forward PR #230 to Build385 and rerun all exact-head checks. Retrieve and verify Full/Lite APKs only after upload and metadata validation.
- Permission-safety (#223/#234), capability execution/catalog (#221/#210), FunctionGemma (#232) and dependency PRs remain separate controlled integration streams; do not merge stale snapshots wholesale.

---

# Build385 parallel chat-recovery workstream — 2026-12-18

- Prepared branch `feature/build385-chat-routing-setup-20261218` from PR #230's Build384 candidate code. It is not promoted to PR #230 yet; Build384 CI remains in progress.
- Build385 / `1.10.331` / versionCode `385` fixes a concrete failover defect: `UNSUPPORTED_CAPABILITY` from Gemini Nano now permits trying the next eligible owner-authorized route in both buffered and streaming paths. Paid routes remain blocked in Free Only; fallback-disabled and partial-stream behavior remain protected by tests.
- Build385 restores reliable first-run setup: Full persists the local-model prompt flag only after owner action; Lite offers a separate provider setup explanation when no configured provider/account or valid custom endpoint exists. No automatic downloads, account connections, model requests or paid use.
- After Build384 gates complete, promote Build385 onto PR #230 and rerun Full/Lite tests, lint, R8/minified debug APK size checks, process-death/no-replay, docs hygiene and continuity. Verify uploaded APKs before delivery.
- Permission-safety (#223/#234), capability execution/catalog (#221/#210), FunctionGemma (#232) and dependency PRs remain separate controlled integration streams; do not merge stale snapshots wholesale.

---

# Live integration update — 2026-12-18 Build384 APK-size remediation

- Build383 exact-head source commit `ab1b49e6368265a39442b105761698f652793e3e`: Full/Lite tests, lint, Release R8, APK assembly and SBOM passed. The Lite debug APK failed the 28 MiB size budget at 31,203,195 bytes (1,843,067 bytes over); DEX dominates the measured size.
- Build384 advances to version `1.10.330` / versionCode `384` and enables R8 plus resource shrinking on debuggable Full/Lite APKs. The process-death workflow now watches the Gradle build file. Exact-head validation is pending; do not assume size compliance or distribute an APK before artifact verification.
- Mainline remains Build378 / `1.10.324` / versionCode `378`. PR #230 is still the candidate; do not merge on Build383 evidence because its APK metadata gate failed.
- Keep #223/#234 permission safety, #210/#221 capability work, #232 FunctionGemma, and dependency PRs as separate controlled integration streams. Reconcile and rerun exact-head checks rather than merging stale snapshots.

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

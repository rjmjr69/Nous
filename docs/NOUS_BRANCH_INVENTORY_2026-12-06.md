
## Build293 exact-head validation — run #1438

- PR #18 (`feature/build293-openrouter-privacy-response-zoom`) passed all workflow jobs on head `1e60cc443d8810b7e5da5b40a57e787ec602ca0f`.
- Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, committed source archive, diagnostics/reports and artifact uploads all succeeded.
- Build293 combines Build292 OpenRouter strict-privacy routing with assistant-response-only pinch zoom (0.8x–2.4x, double-tap reset per response). This is CI validation only; phone gesture acceptance and a real OpenRouter request remain open.
- PR #18 remains draft/unmerged pending review and device acceptance. Build289/291 encrypted note work remains a sibling branch and is not in this APK.

# NOUS Branch and PR Inventory

> **Canonical checkpoint — December 6, 2026:** Build293 (1.10.280 / versionCode 293) now passes exact-head GitHub Actions run #1438: source verification, Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics and artifact uploads. Phone acceptance and live OpenRouter request verification remain outstanding. PR #18 is still draft and unmerged. Feature branches remain stacked/sibling dependencies, not one combined APK. See [Build293 status](docs/NOUS_STATUS_2026-12-06_BUILD293.md) and [continuation handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD293.md).


**Updated:** December 6, 2026  
**Repository:** https://github.com/rjmjr69/Nous

This is the active engineering inventory, not a complete list of every historical branch. Older build-number branches and patcher snapshots remain available in GitHub history.

## Source-of-truth and integration branches

| Branch | Role | Latest evidence | Next gate |
|---|---|---|---|
| `main` | Documentation/coordination | Manual-only workflow; no root ZIP; no Android source tree | Keep docs current; do not run APK build here |
| `migration/build280-source-tree-ci` | Committed Android source and direct Gradle build | Baseline #1178 passed; main sync complete; source archive step added; #1190/#1191 pending | Verify post-sync Full/Lite, source ZIP, manifest and hashes |
| `chore/github-ci-foundation` | Earlier source migration attempt | Older head; PR #6 unmergeable | Superseded; do not merge |
| `archive/build178-snapshot-2026-12-06` | Rollback snapshot | Build178 ZIP preserved outside main | Keep immutable |

## Active Android feature branches

| Branch | Scope | Latest evidence | Next gate |
|---|---|---|---|
| `feature/build277-adaptive-accessibility-router-security` | Routing, owner-session security, adaptive navigation | CI #1176 passed | Device rendering/accessibility acceptance |
| `security/build278-route-and-tool-registry-hardening` | Route eligibility, tool registry and approval boundaries | CI failure isolated to literal escaped newline in generated test imports; patcher corrected; #1193 running | Confirm imports compile; review security tests |
| `feature/build281-pollinations-quest-only-image-fallback` | Pollinations key policy, live model catalog, image fallback and MIME handling | Code and tests added; ProviderAccountLinker test updated; #1194 queued | CI green; owner device positive/negative image tests |
| `design/build279-living-interface-prototype` | Signal Loom Figma GUI | Dark idle phone and expanded Work Center screens exist | Active-conversation phone screen; Compose implementation plan |
| `feature/build277-owner-approval-review-ui` | Owner approval review UI planning | Documentation-only implementation plan; no Android code or CI yet | Port approved design into a source-based Build282 branch |

## Design-tool and publishing branches

| Branch | Scope | Latest evidence | Next gate |
|---|---|---|---|
| `feature/penpot-readonly-plugin` | Standalone Penpot read-only plugin | CI #14 passed; generated bundle at commit `d9a4a14240d04978999e14e9dc76f4ead6410f46` | Install by pinned raw manifest URL; verify owner workspace and WSS read |
| `feature/penpot-bridge-diagnostics` | Penpot bridge connection/transport diagnostics | CI #19 passed; manifest URL corrected to current bundle | Re-run diagnostics after actual workspace install |
| `feature/penpot-least-privilege-bridge` | Earlier bridge prototype | No current CI evidence | Historical/reference branch; current plugin branch supersedes |
| `feature/dropbox-build-archive` | Dropbox refresh-token uploader | CI #1022 passed; workflow requires GitHub Dropbox app/refresh-token secrets for automatic upload | Verify secrets and an actual end-to-end Actions upload; connector upload is already working |

## Current pull requests

| PR | Head → base | State | Decision |
|---|---|---|---|
| [#7 — Build280 committed source](https://github.com/rjmjr69/Nous/pull/7) | `migration/build280-source-tree-ci` → `main` | Draft; branch synchronized and mergeable | Current review PR; owner approval required; not merged |
| [#6 — earlier source recovery](https://github.com/rjmjr69/Nous/pull/6) | `chore/github-ci-foundation` → `main` | Open; unmergeable | Superseded; do not merge |

## Latest relevant CI

- Build280 baseline: [run #1178](https://github.com/rjmjr69/Nous/actions/runs/47607210509) — passed Full/Lite tests, Lint and APK assembly.
- Build280 post-sync/source archive: runs #1190/#1191 — pending/in progress at last check.
- Build277: [run #1176](https://github.com/rjmjr69/Nous/actions/runs/47607698745) — passed.
- Build278: run #1193 — patcher import correction being validated.
- Build281: run #1194 — Quest-only metadata test correction being validated.
- Penpot plugin: run #14 — passed.
- Penpot bridge diagnostics: run #19 — passed.
- Dropbox build archive: run #1022 — passed its branch workflow checks; automatic Dropbox upload still needs a real secret-backed end-to-end test.

## Artifact and Dropbox state

Build280 run #1178 artifacts were downloaded from GitHub and uploaded to the connected Dropbox account:
- `/NOUS/Builds/APK/NOUS-Build280-Full-Lite-APKs-run1178.zip`
- `/NOUS/Builds/Diagnostics/NOUS-Build280-diagnostics-run1178.zip`

The source archive and SHA-256 manifest are now produced by the updated direct-source workflow. Upload those after the next passing run, then independently list the Dropbox destination and verify names, byte sizes and hashes.

Existing Dropbox archives for Builds269–271 remain the last previously verified source/APK/diagnostics sets.

## Integration rules

1. Main remains a coordination branch until owner-approved source migration.
2. Build280 is the source-tree candidate; do not reintroduce root ZIP selection.
3. Keep Build277, Build278 and Build281 isolated until each branch's tests and diff are reviewed.
4. Keep design and Penpot tooling separate from production Compose code until approved.
5. One writer per branch; never overwrite or force-push another branch's work.
6. Do not merge PR #6 or #7 automatically.
7. CI success is not device acceptance.
8. Release signing and keystore changes require explicit owner authorization.


## December 6 — latest parallel development checkpoint

- **Build289 / PR #13:** encrypted private-note action passed exact-head run #1364. Full/Lite: 574 tests each, zero failures/errors/skips; Lint and debug APK assembly passed. This is a draft feature branch, not merged or device-accepted.
- **Build290 / PR #14:** OpenRouter adaptive provider routing and actual provider/model attribution passed run #1356. Full/Lite: 573 tests each; Lint and debug APK assembly passed. Free Only retains verified zero-price endpoint allowlisting, no fallback and BYOK owner attestation.
- **Build291 / PR #16:** explicit-intent chat integration for one owner-approved encrypted note passed exact-head run #1372. Full/Lite CI, Lint, debug APKs and artifacts succeeded. Other write tools remain excluded; denial/timeout stops the tool loop.
- **Penpot / PR #15:** security-hardening workflow run #43 passed pinned upstream build, plugin tests, bundle validation and guarded publication job. Pages deployment was skipped because Pages is not enabled.
- **Build292 / PR #17:** in progress on `feature/build292-openrouter-privacy-routing`. Adds an explicit owner-controlled OpenRouter privacy option requesting `zdr: true` and `data_collection: "deny"`, while preserving Free Only allowlists, zero-price caps, no-fallback and Fastest sorting. It is opt-in and fails closed if no eligible endpoint exists. Latest CI run #1380 is pending.

### Current gates
1. Complete Build292 Full/Lite CI and inspect exact-head diagnostics.
2. Perform owner-controlled phone acceptance for Build287 response zoom and Build289/291 private-note approval; verify real OpenRouter provider/model attribution.
3. Validate the current PR #15 head after its workflow-generated bundle commit; keep Pages deployment unclaimed until repository Pages is enabled.
4. Keep PRs #7–#17 separate; no merge, production signing or paid-provider authorization without owner approval.


## Additional review work — December 6

- PR #7 source migration: fixed the backup export boundary so the AES-GCM 16-byte authentication tag is included in the ciphertext/Base64 size cap; removed disabled automatic vault-mirroring callers that still eagerly serialized conversation history despite an empty passphrase; launch backup discovery now recognizes v4 and reads candidates through a bounded streaming reader. New boundary/discovery tests were added. Exact-head Full/Lite CI run #1392 is in progress.
- Build292: strict OpenRouter privacy request policy passed run #1380 on source head 50aa023de37afdc31b5d9ca0c865d86c234327981b; a changelog-only follow-up is being validated in run #1393.


### Exact-head revalidation — December 6
- Build290 follow-up current PR head 049655341118ef23446b46e6a07ac6c44d8a3129 passed run #1382 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).
- Build291 follow-up current PR head 4f60dedc2f48438818e63bc7cb0a84f90f46c60d passed run #1381 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).


## PR #7 source-migration review follow-up — current scope

- Added an explicit Android Network Security Configuration: cleartext is denied by default and permitted only for localhost/loopback hosts; external HTTP remains blocked.
- Updated Android Studio minimum guidance to Panda 3 (2025.3.3 Patch 1) or newer for the API 37 / AGP 9.1.1 baseline.
- Source verifier now rejects root-level NOUS ZIP inputs and legacy ZIP/patcher workflow references.
- Restore rollback now journals each imported conversation ID before its file write and deletes only those IDs. A concurrent owner chat created during restore is not inferred as an import and is preserved.
- The same transaction-aware import callback is used for both encrypted system backups and legacy workspace bundles. Added regression coverage for concurrent chats and interrupted restore recovery.
- Exact-head Full/Lite CI run #1408 is in progress; the Windows Gradle bootstrap and remaining review findings are still open.


### Build292 exact-head validation complete
- Current PR #17 head 2bb33a7bad1e7e66903874e67beb02eacac2dbba passed run #1393. Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics succeeded. Real OpenRouter endpoint acceptance and handset UI acceptance remain open.


### Build292 diagnostics refinement — December 6
- Live Context and Copy Diagnostics now include the OpenRouter strict-privacy setting state (ZDR and data-collection denial requested) alongside actual provider/model, routing mode, eligible routes, Free Only and fallback state. This makes the owner-controlled privacy constraint visible in the same diagnostic artifact used to inspect route attribution.
- Exact-head validation of the diagnostics UI and changelog is pending in run #1410; previous Build292 source and docs head passed run #1393.


### Build292 diagnostics validation complete
- Exact PR #17 head 433f3144f2d28b8e38f8496a74e92c6cd5f48d1a passed run #1410. Strict-privacy state is visible in Live Context and Copy Diagnostics beside actual provider/model, route mode, eligible route order, Free Only and fallback state. Full/Lite tests, Lint, APK assembly, source archive and diagnostics passed.


## Build280 source-migration review reconciliation
See [NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md](NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md) for the fixes now implemented, the remaining CodeRabbit findings, current CI heads and explicit merge gate.


## Additional PR #7 review fixes — December 6
- Attachment previews now default to empty, preventing accidental persistence of full Base64 image payloads when a producer omits the thumbnail.
- Penpot token inventory enumerates only the remaining prefix that fits the 30-token output cap.
- OpenRouter reasoning-detail accumulation tracks encoded size incrementally, preserves exact final-size validation and stops immediately when the reasoning stream becomes incomplete.
- Removed the unused conflicting connector approval helper; the active approved-connector execution path remains unchanged.
- Added regression tests for attachment preview privacy, bounded Penpot token enumeration and OpenRouter reasoning delta aggregation/oversize rejection. Latest exact-head CI run #1420 is pending.


## Feature branch dependency map — verified December 6

| PR | Build | Base branch | Integration note |
|---|---|---|---|
| #10 | 286 | Build285 integrated navigation/model-manager branch | Security/approval review base |
| #11 | 287 | Build286 | Response-only zoom; sibling of Build288 |
| #12 | 288 | Build286 | Owner approval inbox foundation |
| #13 | 289 | Build288 | Encrypted private-note storage/action |
| #14 | 290 | Build288 | OpenRouter provider intelligence; sibling of Build289 |
| #16 | 291 | Build289 | Chat request → one owner-approved private note |
| #17 | 292 | Build290 | Strict OpenRouter privacy routing |

**Integration rule:** keep sibling branches separate while they are under review. Build289 and Build290 both descend from Build288; Build291 descends from Build289; Build292 descends from Build290. To produce a combined release, first integrate/rebase Build289 and Build290 onto one reviewed baseline, then rebase Build291 and Build292 onto that combined baseline and run full Full/Lite CI. Do not merge Build291 and Build292 as if they were a single linear stack. Build287 is an independent UI child of Build286. PR #15 is a follow-up to Penpot bridge PR #8. PR #7 remains a source-migration path to main, with its own review reconciliation.


> **CANONICAL STATUS OVERRIDE — December 6, 2026 (Build292)**
>
> This section supersedes older build numbers and pending-run statements elsewhere in this document. The latest documented engineering milestone is Build292 (version 1.10.279), not Build281. Feature PRs remain separate drafts; a higher build number does not imply that sibling branches have been combined into one APK.
>
> **Verified exact-head CI:** Build289 PR #13 run #1364 (574 Full + 574 Lite tests); Build290 PR #14 run #1382; Build291 PR #16 run #1381; Build292 PR #17 run #1410. Build290–292 validation includes Full/Lite tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics. Build292 run #1410 also covers strict-privacy state in Live Context and Copy Diagnostics.
>
> **Other verified work:** Penpot hardening PR #15 run #43 passed plugin build/tests, bundle validation and guarded publication; Pages deployment was skipped because Pages is not enabled. PR #7 source-migration follow-ups passed run #1411; later attachment-preview, Penpot token-cap, OpenRouter reasoning accumulator and connector-helper fixes are reported in exact-head runs #1428/#1429, whose final status must be checked before claiming completion.
>
> **Open owner/device gates:** Build287 response zoom and Build289/291 private-note flows need phone acceptance; OpenRouter provider/model attribution and strict-privacy routing need a real request; PR #7 still needs remaining CodeRabbit reconciliation and exact-head confirmation; PR #15 current head needs confirmation after its generated bundle commit. No merge, release signing or paid-provider authorization has occurred.
>
> **Integration topology:** Build289 and Build290 are siblings off Build288; Build291 continues Build289; Build292 continues Build290. Build287 continues Build286. A combined release baseline must explicitly reconcile these branches and pass a fresh full CI run. Do not equate independent PR success with a combined application.
>
> **Current owner safeguards:** Free Only remains default; paid routes require explicit owner authorization and budget preflight; strict OpenRouter privacy is opt-in and is not a legal compliance guarantee; no automatic paid fallback; model output never grants execution authority; consequential local writes require exact owner approval; no production signing or merge without explicit owner approval.


## Build293 active development — PR #18

**Branch:** feature/build293-openrouter-privacy-response-zoom  
**Base:** feature/build292-openrouter-privacy-routing  
**Version:** 1.10.280 / versionCode 293  
**CI:** Run #1438 is currently in progress; no passing result is claimed.

Build293 carries Build292's OpenRouter strict-privacy routing into a candidate that also includes Build287's assistant-response-only pinch zoom. The implementation uses independent saveable state per assistant response, clamps zoom to 80%–240%, and double-tap resets the selected response. User-message size, composer, app chrome, one-finger scrolling, text selection and image-preview gestures are intended to remain unaffected. Regression tests cover zoom bounds and invalid inputs.

Build289/291 encrypted private-note functionality is not included in Build293 and remains on its own branch. This PR is draft only; no merge, release signing or paid-provider authorization has occurred. Physical-device acceptance remains required.


## Current branch inventory — 6 December 2026

| Workstream | Branch / PR | State |
|---|---|---|
| Penpot read-only bridge | PR #8 / `feature/penpot-readonly-bridge-clean` | Merged to main; Pages disabled |
| Penpot hardening | PR #15 | Merged into PR #8 base |
| Build294 stack | PRs #20, #18, #17, #14, #12 | Merged down through Build286 |
| Owner review center | PR #10 / `feature/build286-owner-approval-review-center` | Open draft; CI #1510 pending |
| Source migration | PR #7 / `migration/build280-source-tree-ci` | Open draft; CI #1506 pending |
| Build285 source-tree port | PR #22 / `integration/build285-features-onto-build280-source-tree` | Open draft; CI #1507 pending |
| Build285 feature base | `feature/build285-integrated-navigation-model-manager` | Parent of PR #10 |

Build285 and Build280 are divergent histories. PR #22 is a file-by-file port, not a wholesale branch merge. The Build286–294 stack must be ported to the source-tree integration after PR #7/#22 pass.


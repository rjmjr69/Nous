> **Current canonical status — December 6, 2026 (Build296 in progress)**  
> The active GUI candidate is [Build296](https://github.com/rjmjr69/Nous/tree/feature/build296-welcome-workspace-dashboard), based on Build294's OpenRouter/privacy/approved-notes feature line. It adds Research, Plan, Create and Tools welcome actions plus a Free-first / Owner-controlled cue. These cards only prefill the composer or open existing tools; they do not execute actions. Exact-head CI and phone acceptance are pending.  
> **Restart first:** [Master Handoff Build296](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD296.md) → [Start Here](docs/NOUS_START_HERE.md) → [Full Project Roadmap](docs/NOUS_PROJECT_ROADMAP_2026-12-06.md) → [GUI Direction](docs/NOUS_GUI_DIRECTION_BUILD296.md).  
> PR #7 source migration is merged to main. Build293/294 feature merges are on the OpenRouter feature line, not automatically main. Do not merge Build296 to main before source-line convergence and exact-head validation.  
> 
# NOUS — Current Development Status
**Updated:** December 4, 2026, 18:45 EST  
**Active integration branch:** [Build241 — Secure OpenRouter Unified](https://github.com/rjmjr69/Nous/tree/feature/build241-secure-openrouter-unified)  
**Latest CI:** [Run #838](https://github.com/rjmjr69/Nous/actions/runs/47449222005) — pending; final validator corrections are included.

## Verified parallel build matrix

| Build | Focus | CI | Tests | APK evidence |
|---:|---|---|---:|---|
| 236 | Exact-scope permissions + authenticated backup v4 + transactional restore | #804 passed | 313 / 61 suites | 46,143,474 B |
| 237 | OpenRouter universal endpoint routing + BYOK attestation | #808 passed | 306 / 64 suites | 46,127,090 B |
| 238 | Optional local runtime; Full/Lite variants | #816 passed | 307 Full + 307 Lite | 46,127,466 B Full; 22,051,034 B Lite |
| 239 | OpenRouter account quota intelligence | #827 passed | 316 / 66 suites | 46,143,474 B |
| 240 | Attempted Build239-to-Build236 security port | #829–832 failed at integration gates | No APK/test acceptance | Superseded; not a candidate |
| 241 | Build236 security/backup base + Build237/239 OpenRouter | #838 pending | Pending | Pending |

Successful tests have zero failures, errors and skips. All listed APKs are debug builds; CI success does not establish physical-device acceptance or production signing.

### Verified APK SHA-256
- Build236: `60e1b4dcfeba566a03ec8ca0cc045a25a5a38cb5ff073d646819f652d9738a37`
- Build237: `2690d4f5161db95695753cd0ac1d43bb35ae75a26bbe1c4d943207fd081dafad`
- Build238 Full: `4edd9c49862b404709463cfd6b6b4a388b5f90708a519cbe4cdaa31ced7fc098`
- Build238 Lite: `08c0dfa04afdc0f0fae795a3eb4c5ad591f77f7048ea687f4405bb373dcf0771`
- Build239: `8d28a750d5bcfb60ae85e75ccfb29537884c669aec4adfd782915bfc8dc22950`

## Parallel workstream boundaries
- Build236: secure workspace/backup/restore and exact-scope permissions.
- Build237 + Build239: OpenRouter provider routing and quota protection.
- Build238: optional local runtime and Full/Lite packaging.
- Build241: isolated combined candidate.
- Build240: retained failed experiment only. Its Build239 base lacked Build231 encrypted ResearchWorkspace restore APIs; Build241 uses the correct Build236 base.
- No automatic merging or overwriting of feature branches.

## Next actions
1. Complete Build241 CI run #838.
2. Correct only evidence-backed failures and rerun on Build241.
3. Inspect test XML, APK metadata/hash, source ZIP, CodeQL and Android Lint.
4. After Build241 passes, prepare Build242 to port Build238's optional local-runtime Full/Lite distribution onto the secure OpenRouter line.
5. Keep device acceptance, release signing and merge approval as separate owner gates.

---

## Build236 integration plan prepared — awaiting owner direction

A detailed no-code proposal is saved at docs/superpowers/plans/2026-12-04-build236-integrated-security-backup-capability.md. It recommends a new isolated branch based on Build231, then porting Build233 authenticated backup v4 and transactional restore hardening, Build235 capability planning, and Build230 exact-scope owner grants. It preserves existing branches and keeps capability grants, exact-action approvals and paid-use authorization separate. No Build236 branch or source code has been created.

# NOUS Build History and Parallel Branch Matrix

**Last verified:** December 4, 2026  
**Repository:** https://github.com/rjmjr69/Nous

This file records CI evidence and branch isolation. A green CI run means the source patch, Android build/tests, CodeQL, Lint and artifacts passed as stated; it does not prove real-device behavior, release signing or branch integration.

## Recent authoritative candidates

| Build | Branch | CI run | Result | Scope / note |
|---|---|---:|---|---|
| 226 | feature/build226-openrouter-endpoint-routing | #739 | Full CI pass | OpenRouter endpoint routing; Dropbox APK/source/diagnostics verified |
| 227 | feature/build227-action-provenance-envelope | #613 | Full CI pass | Action provenance envelope |
| 228 | feature/build228-encrypted-research-workspace | #623 | Full CI pass | Keystore-encrypted Research Workspace; device migration/Keystore invalidation pending |
| 230 | feature/build230-permission-necessity | #660 | Full CI pass | Exact-scope capability requirements, host grant callback default-deny; no grant UI/durable grant manager yet |
| 231 | feature/build231-encrypted-workspace-backup-portability | #716 | Full CI pass | Build229 + Build228 baseline, portable workspace v3; 58 suites / 290 tests |
| 233 | feature/build233-portable-research-workspace-backup | #747 | Full CI pass | Build228 baseline, authenticated System Backup v4 and portable workspace codec; 56 suites / 289 tests |
| 234 | feature/build234-capability-explorer | #741 | Full CI pass | Build206 catalog integration and owner-only Capability Explorer UI |
| 235 | feature/build235-capability-aware-task-intake | #753 | Full CI pass | Build227 provenance + Build229 trusted intent + capability planning; 59 suites / 288 tests |

## Earlier verified core branches

| Build | Branch | Latest verified CI | Result |
|---|---|---:|---|
| 209 | feature/build209-openrouter-tool-calling | #429 | Success |
| 210 | feature/build210-backup-restore-reliability | #442 | Success; owner phone test found credential restore defect |
| 211 | feature/build211-restore-keys-pin-autounlock | #448 | Success; owner phone acceptance remains partial |
| 212 | feature/build212-credential-restore-roundtrip | #451 | Success; phone restore acceptance pending |
| 213 | feature/build213-trusted-tool-runtime | #457 | Success |
| 214 | feature/build214-openrouter-chat-tool-loop | #467 | Success |
| 215 | feature/build215-tool-loop-coordinator | #568 | Success |
| 216 | feature/build216-free-only-security-hardening | #578 | Success |
| 217 | feature/build217-notification-owner-session-hardening | #575 | Success; original fork |
| 217 integrated | feature/build217-integrated-from-build216 | #579 | Success; retains Build216 IPv6/Free Only hardening |
| 218 | feature/build218-strict-openrouter-tool-batches | #581 | Success |
| 219 | feature/build219-combined-openrouter-notification-hardening | #584 | Success |
| 220 | feature/build220-restore-navigation-ux | #585 | Success |
| 221 | feature/build221-durable-task-checkpoints | #586 | Success |
| 222 | feature/build222-agent-task-runtime-recovery | #591 | Success |
| 223 | feature/build223-agent-task-orchestration | #594 | Success |
| 224 | feature/build224-durable-agent-jobs | #597 | Success |
| 225 | feature/build225-agent-job-store-integrity | #601 | Success |

## Retained parallel experiments / supersession

- Build230 workspace export/import (run #664) passed CI, but the codec is superseded by Build231/Build233. Retain for history; do not merge.
- Build234 capability-aware task intake (run #671) passed CI, but Build235 is the newer candidate: it includes provenance/intent and defaults unpriced tools to UNKNOWN. Do not merge both.
- Build231 capability-aware task intake has no recorded CI run; superseded by Build234/Build235.
- Build230 encrypted workspace export/import has no recorded CI run or verified artifact; experimental only.
- Build230 adaptive expressive GUI is a design/mockup branch, not production code.
- feature/quality-engineering-roadmap has no recorded CI run; documentation track.
- feature/guest-agent-foundation run #422 passed; historical foundation, later task-runtime work supersedes parts of it.

## Artifact archive

All paths below were verified in Dropbox. These are ZIPs of CI artifacts; each contains a debug APK, source archive or diagnostics as named.

- Build226: /NOUS/Builds/APK/Build226-debug-APK-run739.zip; /NOUS/Builds/Source/Build226-patched-source-run739.zip; /NOUS/Builds/Diagnostics/Build226-diagnostics-run739.zip
- Build230 permission: /NOUS/Builds/APK/Build230-Permission-NOUS-1.10.184-run660.zip; /NOUS/Builds/Source-Archives/Build230-Permission-source-run660.zip; /NOUS/Builds/Diagnostics/Build230-Permission-diagnostics-run660.zip
- Build231: /NOUS/Builds/APK/Build231-debug-APK-run716.zip; /NOUS/Builds/Source/Build231-patched-source-run716.zip; /NOUS/Builds/Diagnostics/Build231-diagnostics-run716.zip
- Build233: /NOUS/Builds/APK/Build233-debug-APK-run747.zip; /NOUS/Builds/Source/Build233-patched-source-run747.zip; /NOUS/Builds/Diagnostics/Build233-diagnostics-run747.zip
- Build234: /NOUS/Builds/APK/Build234-debug-APK-run741.zip; /NOUS/Builds/Source/Build234-patched-source-run741.zip; /NOUS/Builds/Diagnostics/Build234-diagnostics-run741.zip
- Build235: /NOUS/Builds/APK/Build235-debug-APK-run753.zip; /NOUS/Builds/Source/Build235-patched-source-run753.zip; /NOUS/Builds/Diagnostics/Build235-diagnostics-run753.zip

## Important integration boundaries

Build231 and Build233 are not successive builds on the same baseline:
- Build231 includes Build229 trusted-intent/action-provenance work and portable workspace v3.
- Build233 is based on Build228 and adds the authenticated v4 backup envelope and portable workspace codec, but lacks Build229's trusted-intent additions.
- Build235 includes Build227/Build229 plus capability planning, but not Build233's v4 backup or Build230's exact-scope capability grant callback.

Proposed Build236 integration (not started): retain Build231's Build228/Build229 security baseline, port Build233's v4 backup with transactional rollback fixes, add Build235 capability planning and Build230 exact-scope grants. Keep capability grant, exact action approval and paid-use authorization as separate host-enforced checks. This requires an isolated branch and owner-approved integration direction; do not merge existing forks.

## Release and device acceptance

All APKs listed here are CI-generated debug APKs. None is release-signed. Device testing remains outstanding for cross-device Research Workspace export/import, wrong-passphrase/corrupt backup rejection, replacement confirmation, Keystore invalidation, credential restore, task recovery and GUI behavior. Do not call a debug artifact released.


## Build286 — Owner Approval Review Center (in progress)

- Branch: feature/build286-owner-approval-review-center; base Build285 commit cb3e5e91cf02b35d91bea0a067af2f13474baa7f.
- Version 1.10.255 / versionCode 286.
- Added fail-closed approval review policy and an owner-facing exact-action review card, plus optional Tasks-screen presentation hooks.
- Added deterministic tests for expiry, owner session, paid authorization/budget, unknown financial cost, missing destination and unsafe provenance.
- The UI card does not issue grants. Host callbacks default to null and controls are disabled until the app supplies explicit owner-bound approval handlers.
- Known integration limit: current runtime executes only read-only calls with a null approval requester; the new card is a presentation/policy foundation, not end-to-end consequential-action approval.
- CI run #1272 is validating Full/Lite tests, lint and APK assembly.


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

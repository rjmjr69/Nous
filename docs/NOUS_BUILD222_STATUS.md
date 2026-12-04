# NOUS Build222 — Production Agent Task Recovery

**Branch:** `feature/build222-agent-task-runtime-recovery`  
**Target:** 1.10.176 / versionCode 222  
**Commit:** `f0ea15a2d9c5cfc7daeac4eaf6cd87cd7f10bec2`  
**CI:** [Run #588](https://github.com/rjmjr69/Nous/actions/runs/47236181242) — **success**

## Implementation
- Production runtime injects the existing encrypted checkpoint recorder into the actual task executor.
- Process-scoped recovery runs once per app process, before the first new production task.
- Recovery listing and dismissal require a live owner session and no active guest session.
- Tasks bottom navigation shows interrupted task goal, safe progress summary and verified-step count.
- Dismissal deletes only the recovery note.
- Recovery, encryption/decryption and synchronous persistence run on `Dispatchers.IO`.

## Security boundaries
- No automatic resume, retry or replay.
- No persisted/restored approval grants, owner-session IDs, credentials, tool arguments or tool outputs.
- Model output remains untrusted; app-owned registry, plan validator, owner-session checks and approval gate remain authoritative.
- Checkpoints use existing purpose-specific SecureKeyVault/Tink AEAD path and bounded storage limits.
- Guest sessions cannot inspect or dismiss owner recovery records.
- No new dependency, permanent foreground service, hidden background execution or always-on process.

## Research basis
- UC Berkeley OSDI 2023 ExoFlow research: replaying workflows with externally visible effects requires application-specific recovery semantics. [USENIX paper](https://stephanie-wang.github.io/pdfs/osdi23-exoflow.pdf)
- Tink AEAD guidance: authenticated associated data provides context binding for ciphertext. [Google Tink](https://developers.google.com/tink/encrypt-data)
- Android Activity lifecycle and Keystore guidance: configuration changes differ from process death; cryptographic work should not block the UI thread. [Lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle) · [Keystore](https://developer.android.com/privacy-and-security/keystore)
- Köhler et al., UC Davis, *Improving Workflow Fault Tolerance through Provenance-Based Recovery*, SSDBM 2011. [Paper](https://www.cs.ucdavis.edu/~ludaesch/pubs/Improving-Fault-Tolerance-through-Provenance-SSDBM-2011.pdf)
- Farooq et al., OOPSLA 2020, *LiveDroid: Identifying and Preserving Mobile App State in Volatile Runtime Environments*. [Proceedings](https://www.sigplan-www.sigplan.hosting.acm.org/OpenTOC/oopsla20.html)
- Android WorkManager guidance remains the basis for a later persistent/deferrable-work phase; no always-on service is introduced. [Android Developers](https://developer.android.com/develop/background-work/background-tasks/persistent)

## Validation and CI
- Build222 source validator: **11/11 checks passed**, including production recorder wiring, process guard, recovery ordering, IO dispatch, owner/guest gate, note-only dismissal, no auto-resume UI, Tasks navigation and checkpoint data minimization.
- Android debug APK compilation: passed.
- `testDebugUnitTest`: passed.
- CodeQL: passed.
- Android Lint: passed; findings remain advisory and require review.
- APK SHA-256: `c25f20775707365c35c0b7b5710df923374caec93672d54742277e442f7b464e`.
- APK size: 46,061,554 bytes (43.93 MiB).
- APK is a debug build, not release-signed.
- Physical-device acceptance remains outstanding for Keystore persistence, owner/guest isolation, Activity recreation and actual process death.

## CI artifacts
- Debug APK ZIP: artifact `15789252326`, 33,470,823 bytes.
- Patched source archive: artifact `15789372107`, 1,784,828 bytes.
- Diagnostics: artifact `15789154058`, 299,017 bytes.
- Secondary source archive: artifact `15789058069`, 1,716,521 bytes; verify before treating as canonical.
- GitHub artifact expiry: 2027-01-03 UTC.

## Dropbox
Archive root: `/NOUS`. Existing destinations: `/NOUS/Builds/APK`, `/NOUS/Builds/Source-Archives`, `/NOUS/Builds/Diagnostics`, `/NOUS/Documentation/Build-History`, `/NOUS/Documentation/Handoffs`, `/NOUS/Research`. Build files remain pending transfer; the current Dropbox folders were checked and are empty.

## Retention workflow follow-up — 2026-12-03
- Commit `868c2b12154b4cc0d9af84e7cfa602a2c916818a` documented the archive policy but its CI run #589 failed before jobs started.
- Root cause: GitHub Actions expression syntax does not support the modulo operator used in the initial `retention-days` expression.
- Corrected in commit `e5c7d0b7e14356392e907a0131770d7a916238bd`: a Bash step validates the numeric versionCode, calculates `versionCode % 50`, and emits a 90-day retention output for x01 milestones or 30 days otherwise.
- The corrected commit is the current branch head. No workflow run has yet been observed for it, so the fix is code-reviewed but not CI-verified. The workflow already supports `workflow_dispatch`; owner-triggered run may be needed if connector-authored pushes do not start Actions.
- This workflow-only correction does not change the Build222 APK source or its successful run #588 evidence.

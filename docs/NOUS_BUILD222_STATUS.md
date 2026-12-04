# NOUS Build222 — Production Agent Task Recovery

**Branch:** `feature/build222-agent-task-runtime-recovery`  
**Target:** 1.10.176 / versionCode 222  
**Baseline:** Build221 commit `9418c96b47b6481201f8c50a01579c3d4ac79135`  
**Status at handoff:** implementation patch prepared; CI verification pending.

## Why this build exists

Build221 added the encrypted checkpoint store and an optional recorder parameter to `AgentTaskExecutor`. A post-build source review found the production `NousAgentToolRuntime` still instantiated the executor without supplying that recorder. Build222 connects the existing components and exposes safe owner review.

## Scope

1. Production runtime creates the encrypted checkpoint store and recorder and injects it into the actual executor.
2. A process-scoped guard runs recovery once per process. It is shared across Activity recreation and resets naturally when Android starts a new app process.
3. The runtime performs recovery before the first new production task executes in that process, preventing a task started earlier in the same process from being misclassified as interrupted.
4. Recovery listing and dismissal require a live owner session and no active guest session.
5. The Tasks bottom-navigation destination shows only interrupted task goal, safe progress summary and verified-step count.
6. Dismissal deletes only the recovery note.

## Security boundaries

- No automatic resume, retry or replay.
- No persisted/restored approval grants, owner-session IDs, credentials, tool arguments or tool outputs.
- Model output remains untrusted; the app-owned registry, plan validator, owner-session checks and approval gate remain authoritative.
- Checkpoints use the existing purpose-specific SecureKeyVault/Tink AEAD path and bounded storage limits.
- Guest sessions cannot inspect or dismiss owner recovery records.
- No new dependency, permanent foreground service, hidden background execution or always-on process.

## Research basis

- UC Berkeley OSDI 2023 ExoFlow research distinguishes execution from recovery and shows why tasks with externally visible side effects cannot safely be replayed without application-specific semantics: [USENIX paper](https://stephanie-wang.github.io/pdfs/osdi23-exoflow.pdf).
- Tink AEAD documentation explains authenticated associated data and its purpose-binding role: [Tink encryption guidance](https://developers.google.com/tink/encrypt-data).

- Android Activity lifecycle: configuration changes and process death are distinct lifecycle events; durable state belongs in persistent local storage, not oversized instance-state bundles. [Android Developers](https://developer.android.com/guide/components/activities/activity-lifecycle)
- Android Keystore: app-scoped key material and crypto operations; keep cryptographic work off the UI thread. [Android Developers](https://developer.android.com/privacy-and-security/keystore)
- Köhler et al., University of California, Davis, *Improving Workflow Fault Tolerance through Provenance-Based Recovery*, SSDBM 2011. The work uses execution provenance and checkpoints to reconstruct consistent state after workflow-engine failure. [Paper](https://www.cs.ucdavis.edu/~ludaesch/pubs/Improving-Fault-Tolerance-through-Provenance-SSDBM-2011.pdf)
- Farooq et al., OOPSLA 2020, *LiveDroid: Identifying and Preserving Mobile App State in Volatile Runtime Environments*. [Proceedings program](https://www.sigplan-www.sigplan.hosting.acm.org/OpenTOC/oopsla20.html)
- WorkManager is retained as the future mechanism for eligible persistent, deferrable work; it is not used to keep NOUS permanently resident. [Android Developers](https://developer.android.com/develop/background-work/background-tasks/persistent)

## Threading refinement

Recovery and executor/checkpoint persistence are dispatched through `Dispatchers.IO`; synchronous Keystore-backed crypto and preference commits must not run on the UI thread. The Build222 validator checks this requirement.

## Local validation

The independent Build222 source validator passed 10/10 checks against the exact Build221 source archive. Checks cover version metadata, production recorder wiring, process-scoped recovery, recovery-before-new-task ordering, owner/guest gating, note-only dismissal, absence of resume/retry controls, Tasks navigation, checkpoint data minimization and regression-test presence.

This is static source validation only. It does not establish Kotlin compilation, passing unit tests, APK generation, or device behavior.

## CI acceptance still required

- Android debug APK compilation.
- All unit tests, including process guard, note dismissal and executor-to-recorder persistence.
- CodeQL analysis.
- Android Lint report and warning triage.
- APK SHA-256, size, and source archive capture.
- Physical-device test of Keystore persistence, owner/guest isolation, Activity recreation and actual process death.

## Storage

Dropbox archive root: `/NOUS`. Build artifacts belong in `/NOUS/Builds/APK`, source snapshots in `/NOUS/Builds/Source-Archives`, diagnostics in `/NOUS/Builds/Diagnostics`, and this handoff/status record in `/NOUS/Documentation/Handoffs`. Uploads require confirmation of exact destination, filename and content before transfer.

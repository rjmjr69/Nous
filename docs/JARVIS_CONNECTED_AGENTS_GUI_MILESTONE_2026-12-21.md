# Jarvis Connected Agents GUI milestone — 2026-12-21

## Status
The existing A2A transport, encrypted pairing store, remote-task journal and host-owned delegation coordinator now have an owner-facing Compose screen wired into NOUS navigation.

- PR: https://github.com/rjmjr69/Nous/pull/283
- Branch: `feature/jarvis-connected-agent-ui-20261221`
- Code head at this milestone: `95b513ce24b08ac38de97f40004d4ac1fc85a29b`
- PR base: `feature/unified-capability-catalog-20261216` (the PR #210 integration branch)
- Exact-head Android CI: run [50923421731](https://github.com/rjmjr69/Nous/actions/runs/50923421731), in progress when recorded.
- Docs hygiene run: [50923421970](https://github.com/rjmjr69/Nous/actions/runs/50923421970), queued when recorded.

## GUI behavior now connected

- More > Agents opens the existing Connected Agents workspace; compact navigation still keeps Chat and Tasks as the two primary destinations.
- Work Center's Jarvis Execution card opens the Agents destination.
- Owner-only flow supports public HTTPS Agent Card discovery, identity/capability review, exact-card pairing, revocation, explicit task submission and encrypted task-journal review.
- Each task submission requires a separate explicit disclosure approval. Only the exact visible task text is sent; no chat history, attachments, contacts or location are included.
- Status refresh and cancellation require a fresh one-use approval. The task ID is sent only for that operation.
- Guest and locked owner sessions cannot use pairing/delegation or view owner journal data.
- Pairing verification, pairing writes, revocation and journal reads are moved off the Compose main thread to Dispatchers.IO. CancellationException is propagated through coroutine work.
- Unknown send outcomes and interrupted work are review-only; automatic replay remains prohibited. Remote completion is not represented as independently verified.

## CI failure investigation and correction

Earlier exact-head Android CI run 50921924726 failed during Kotlin compilation on PR #281:
- MainActivity did not supply the newly required Work Center `onOpenAgents` callback.
- SignalLoomWorkCenter was missing the Compose `background` and `Brush` imports.

The GUI integration branch now supplies the callback and imports. The PR was retargeted to the PR #210 integration branch so the existing Android CI branch filter runs against the combined change set. A follow-up code change moved encrypted pairing and journal I/O off the UI thread and triggered exact-head run 50923421731.

## Still required before merge or device installation

1. Exact-head Full and Lite unit tests, lint, R8, APK assembly, SBOM and OSV must pass.
2. Process-death/no-replay and docs/continuity gates must pass on the final combined head.
3. Inspect artifact contents, package IDs, versionCode, hashes and signing certificate. CI ephemeral-key APKs are validation artifacts, not owner release builds.
4. Preserve the currently installed Build380. Do not uninstall or overwrite it; verify signing continuity or create a side-by-side preview package before device installation.
5. Physically test Full and Lite first-run setup on the Galaxy S23, plus owner/guest A2A discovery, pairing, send, status, cancellation, lock/revoke behavior.
6. External agent results and artifacts still require independent verification and safe materialization. Streaming/progress UI and artifact retrieval remain incomplete.
7. Chat intent dispatch is not yet connected to the external A2A coordinator. Do not expose it as a generic model-callable tool.
8. PR #210 remains subject to its independent human review/approval gate. No merge to main is authorized by this milestone.

## Safety boundary
This is a user-initiated, owner-approved external-agent workspace, not unrestricted autonomous remote execution. Discovery is metadata-only; pairing is explicit; each data-egress operation requires fresh consent; the host remains responsible for task lifecycle and output verification.


## 2026-12-21 — Chat-to-agent review handoff

Added a Connected agents item to the Chat top-bar menu. Opening it navigates to the Agents workspace and pre-fills the current chat draft (bounded to 12,000 characters) into the task field for review. The UI explicitly says the draft is only copied for review; it is not sent until the owner checks the separate one-use send approval and taps Send approved task. The draft is not copied with chat history, attachments, contacts or location. This is a user-controlled handoff, not autonomous chat dispatch. Code commits: `74ee23063f39de5cb77797458901ab5e988ed825` and `2c9f7fef392ed064c83cf0f4c8aff837eff36cd5`.


## 2026-12-21 — Work Center callback test repair and validation routing

Exact-head Android CI run 50923854288 on source head `95b1503332aaf230e737d75f38b49a8943e230dd` compiled production code but failed while compiling Full/Lite UI tests: eight existing Signal Loom Work Center test call sites did not supply the newly required `onOpenAgents` callback. Added the callback to all four accessibility-test and all four responsive-configuration-test invocations. Current source head after those test repairs: `b450579bb138b9eecfee8578e6b21085ab3046a9`.

The workflow did not automatically retrigger for connector-authored follow-up commits. To obtain exact-head evidence without changing the integration PR base, create a temporary validation PR from the identical head SHA to `main`; this should trigger Android CI and the dedicated emulator process-death workflow. Close the validation-only PR after recording exact-head results. This does not authorize merge to main.

The storage-I/O follow-up is separately tracked in draft PR #284 and must be integrated and revalidated after this GUI/test repair. PR #281 is a subset of the combined PR #283 and can be closed as superseded after validation. PR #210's human approval gate remains independent.


## 2026-12-21 — Exact-head test findings and repairs

Full/Lite CI run 50924656794 on source head `a5128a01c942e1c49057a41367966a29679ec5e0` completed the production compilation but exposed three unit-test failures (1,040 tests executed):

1. `NousNavigationPolicyTest.secondaryDestinationsRemainReachable` expected the old overflow destination list. Updated the expected list and coverage to include Agents.
2. `A2aTaskClientTest.discoveryFetchesOnlyUserSuppliedHttpsCardAndDoesNotPairIt` threw ClassCastException because the test replaced MockWebServer's QueueDispatcher with a custom Dispatcher, then called `enqueue`. Replaced the enqueue with a test-local Dispatcher response.
3. `A2aTaskClientTest.discoveryRejectsRedirectsAndOversizedAgentCards` had the same QueueDispatcher/custom-Dispatcher mismatch. Replaced queue enqueues with a deterministic in-memory response deque consumed by the custom Dispatcher.

The repairs are committed on the product branch; current source head at this update is `550e416e9da75ac9d4409eb1d16743924ebe4c00`. A fresh exact-head run is required; no pass is claimed from the failed run. The validation-only PR #285 branch will be advanced to this exact head to rerun Android CI, docs/continuity and the dedicated process-death workflow.

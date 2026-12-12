# Build365 — DataStore journal test lock-release synchronization

**Branch:** `test/build365-datastore-file-lock-release`
**Base:** current main at `2082fb4883b15a2755dec09c387f301c658ae086`

The restart test `dispatchStartedSurvivesStoreRecreationAndRequiresReview` canceled the first DataStore scope and immediately opened a second store on the same file. This could race the first scope's file-lock release and fail in Android CI with `IllegalStateException at FileStorage.kt:52`.

The test now joins the first scope's Job after cancellation, matching the already-correct synchronization in `processRestartAfterHandlerReturnButBeforeVerificationBlocksReplay`. This changes test synchronization only; production journal behavior, encryption, idempotency policy and app permissions are unchanged.

Acceptance: exact-head Full/Lite unit tests, Android Lint and source CI. No app version bump or release artifact claim.

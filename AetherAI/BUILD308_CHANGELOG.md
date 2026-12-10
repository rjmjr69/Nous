# Build308 — Owner action-outcome review queue

**Version:** 1.10.295  
**Version code:** 308  
**Base:** Build307 Tasks / Work Center navigation

## Feature

- Exposes a metadata-only list of consequential actions whose state is DISPATCH_STARTED or OUTCOME_UNKNOWN.
- Adds an owner-only runtime projection; the runtime returns no entries when the owner session is unavailable or guest mode is active.
- Displays unresolved outcomes in the Tasks screen, including tool, short task reference, step, state and last-updated time.
- Explains that the destination/service must be checked manually before taking further action.

## Safety and privacy

- No idempotency keys, argument hashes, raw arguments, approval grants, credentials, target/destination data or tool outputs are exposed to the UI.
- No dismiss, retry, replay, resume or state-clearing action is offered.
- The underlying journal continues to block a new attempt while an outcome remains unresolved.
- The queue is read-only and bounded by the existing 128-record encrypted journal.
- Owner lock and guest transitions clear the UI projection.

## Regression coverage

- DataStore query returns only DISPATCH_STARTED and OUTCOME_UNKNOWN records, newest first.
- Confirmed success, confirmed non-application and PREPARED records are excluded.
- Agent executor test verifies a failed independent result verification surfaces the corresponding unknown outcome.

## Validation

- Exact-head Full/Lite unit tests, Android Lint and debug APK assembly pending.
- Physical-device owner/guest visibility acceptance pending.
- No new permissions, providers, paid behavior, background execution, external-write scope, automatic retry or release signing.

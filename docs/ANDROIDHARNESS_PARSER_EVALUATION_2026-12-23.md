# AndroidHarness parser evaluation — 2026-12-23

## Assignment and scope

- Repository: `rjmjr69/Nous`.
- Branch: `androidharness-evaluation`.
- Base: `40a2357c6f42c8086fbd89515502a6fa19c1250c`.
- Scope: bounded CDATA handling in `WebSearchHelper.htmlToReadableText`; no GUI, provider, model, vault, signing or release changes.
- No new dependencies.

## Agent contribution and independent review

- AndroidHarness created commit `bab1a722d4b93b23c72db42497c130fc9b6ae3b0`, changing only `WebSearchHelper.kt`.
- Review found the inserted helper had literal escaped newline/quote sequences in Kotlin source and no new malformed/oversized regression tests. That commit is not accepted as-is.
- Corrected the helper formatting and implementation in `15731171bc08b96815a3822b218f5b1752c3258c`.
- Added regression tests in `a5d5c1e055cbc4a4718b15313a9faab8e7163bf4`.

## Implementation

- Bound input to 200,000 characters before parsing.
- Scan CDATA open/close markers from the previous scan position; no regex extraction.
- Preserve CDATA content literally so entity-like strings are not decoded.
- Unclosed CDATA stops parsing at the safe prefix and drops the unfinished suffix.
- Use a per-call UUID-backed placeholder prefix so untrusted page content cannot collide with the temporary CDATA markers.
- Restore CDATA only after HTML tag stripping and entity decoding.

## Regression tests added

- Multiple CDATA sections remain literal and ordered.
- Unclosed CDATA keeps only the safe prefix.
- CDATA inside an HTML comment does not leak commented text.
- Placeholder-like input text does not collide with generated markers.
- Oversized HTML is bounded before parsing.
- Existing `cdataEntityReferencesRemainLiteral` test remains in place.

## Validation status

- No exact-head Gradle test/build result is claimed yet.
- Full/Lite unit tests, relevant lint and exact-head CI are pending.
- No APK was built or released from this branch.
- Do not merge until exact-head tests pass and the diff is reviewed.

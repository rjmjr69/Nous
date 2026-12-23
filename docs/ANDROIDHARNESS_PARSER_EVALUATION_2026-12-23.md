# HTML/CDATA parser evaluation and selective PR199 port — 2026-12-23

## Decision

The initial AndroidHarness parser change was useful as a prototype, but it was not sufficient for acceptance. Rather than continue ad-hoc changes, the final parser implementation now selectively ports the more comprehensive, reviewed parser work from PR #199.

## AndroidHarness evaluation history

- AndroidHarness created branch `androidharness-evaluation` from main `40a2357c6f42c8086fbd89515502a6fa19c1250c` and commit `bab1a722d4b93b23c72db42497c130fc9b6ae3b0`.
- Independent review found that the first helper block contained literal escaped newlines/quotes in Kotlin source and had no new malformed/oversized regression tests. It was corrected in `15731171bc08b96815a3822b218f5b1752c3258c`; tests were added in `a5d5c1e055cbc4a4718b15313a9faab8e7163bf4`.
- First CI run `51207842967` compiled and ran 881 Full unit tests; one existing performance guard failed: `ResearchSourceIntelligenceTest.htmlConversionHandlesManyPairedActiveContentBlocksInBoundedTime` (8,000 script blocks, 2-second budget).
- A no-CDATA fast path was added in `78472c348c006524c8d159b0ad8bcad907709342`, but the same performance test failed again in run `51209070637`. The simple helper did not solve the existing parser's broader context-aware scanning cost.

## Selective PR199 port

PR #199 is 136 commits behind current main and must not be merged wholesale. Its 17 review threads are all resolved, and its parser work includes a much broader scanner and 18 additional regression tests beyond current main.

This branch now ports only:
- `AetherAI/app/src/main/java/com/aetherai/app/data/WebSearchHelper.kt`
- `AetherAI/app/src/test/java/com/aetherai/app/WebSearchHelperTest.kt`

The port preserves current-main behavior and adds:
- Context-aware metadata parsing that ignores comments, raw-text elements and malformed boundaries.
- Quoted-attribute-safe tag scanning without regex backtracking.
- Linear raw-text closing-tag scanning that reuses candidate positions across CDATA sections.
- Segment-based parsing that preserves literal CDATA, entity references and whitespace without temporary sentinel collisions.
- Safe-prefix behavior for malformed/unclosed markup.
- Bounded HTML input (1 MiB default), bounded output, and a bounded alternate-result-link scan.
- `HtmlReadableTextResult` / `htmlToReadableTextWithStatus` flags for input truncation, malformed input and output truncation.
- 18 new tests covering malformed attributes, comments, raw-text blocks, multiple and malformed CDATA sections, exact whitespace preservation, large attributes, performance and input bounds.

## Deliberately not ported

- PR #199's DocumentExtractor archive-expansion limits and ResearchWorkspace partial-preview UI are a separate follow-up. They need their own integration review against current-main ResearchWorkspace and DocumentExtractor changes.
- PR #199's process-death workflow/script, unrelated lifecycle tests, and roadmap/state edits are not included.

## Validation

The two previous AndroidHarness-prototype CI runs failed the existing 8,000-script-block performance test. The selective PR199 parser port is now the candidate implementation. Exact-head Full/Lite tests, lint and CI are pending. No APK or release is approved from this branch.

## Follow-up correction — 2026-12-23

An independent review found a processing-order regression: `script`/`style`/`noscript` stripping ran on the whole HTML before CDATA was segmented, so literal active-content tokens inside CDATA (and unclosed raw-text tokens there) were misinterpreted, dropping or altering legitimate content.

Correction in `0c553a18e3f4fdd55555f50ac7c95256901831e0` (intermediate `85eeed38d` removed active elements per ordinary segment but regressed style/script edge cases and failed 6 tests; `0c553a18e` removes active elements while splitting CDATA in one pass):
- `htmlToReadableTextWithStatus` now segments CDATA/comments first, then applies `sanitizeOrdinarySegment` (script/style/noscript removal) only to ordinary segments.
- CDATA payloads remain literal; entity decoding still happens only on ordinary text.
- Malformed/unclosed CDATA policy unchanged (space + `malformedInput`, safe prefix).
- Added regression tests: script/style/noscript tokens in CDATA, unclosed script in CDATA followed by legitimate content, mixed comments/CDATA/active content, literal entities, unclosed-CDATA safe-prefix, and a real-vs-CDATA script isolation case.
- Input limit unchanged at 1,048,576 chars (1 MiB), not 200,000.
- Local Gradle still cannot run (Linux AArch64 native-library load failure), so Full/Lite tests and compilation remain unverified here; exact-head CI must confirm.

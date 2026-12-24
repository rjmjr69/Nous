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
- Bounded HTML input (1,048,576 Kotlin UTF-16 code units by default; not a byte/MiB limit), bounded output, and a bounded alternate-result-link scan.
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
- `stripHtmlCommentsOutsideTags` now removes active script/style/noscript bodies while segmenting CDATA in a single pass. The later ordinary-segment pass only strips markup, decodes entities, and normalizes text; CDATA payloads remain literal.
- CDATA payloads remain literal; entity decoding still happens only on ordinary text.
- Malformed/unclosed CDATA policy unchanged (space + `malformedInput`, safe prefix).
- Added regression tests: script/style/noscript tokens in CDATA, unclosed script in CDATA followed by legitimate content, mixed comments/CDATA/active content, literal entities, unclosed-CDATA safe-prefix, and a real-vs-CDATA script isolation case.
- Input limit unchanged at 1,048,576 Kotlin UTF-16 code units (Kotlin String.length), not a byte/MiB limit or 200,000.
- Local Gradle still cannot run (Linux AArch64 native-library load failure), so Full/Lite tests and compilation remain unverified here; exact-head CI must confirm.

## Exact-head validation — 2026-12-23

Final parser candidate head: `fac6463ed6db5462937d03cbe2b9b2aa4ed54e22`.

- Android CI run `51219414662`, job `158205453483`: **passed**. Full and Lite each ran 901 tests with 0 failures, 0 errors and 0 skipped.
- The pre-existing 8,000-script-block performance guard `ResearchSourceIntelligenceTest.htmlConversionHandlesManyPairedActiveContentBlocksInBoundedTime` ran in both flavors: Full **0.042 s**, Lite **0.035 s**, below its 2-second budget.
- Parser-specific `WebSearchHelperTest`: 39 tests, 0 failures in Full; included in the same exact-head suite.
- Android Lint, release R8 minification, Full/Lite APK assembly, APK size budgets, CycloneDX SBOM generation and OSV scan all passed. OSV returned an empty findings list.
- Docs hygiene `51219414622`, job `158205453465`: passed. Agent continuity `51219414694`, job `158205453792`: passed.
- Artifacts (not install recommendations): Full/Lite APK archive `17617455218` (SHA-256 `02e0cff48422ef57e171c8bacd9e898dc4d10aaa09ba586184f2018753672dc3`); diagnostics `17616807142` (SHA-256 `daa0fd17eac52b94248aea421dfa61eaf5ef373638f0fb4ff91ab27182111045`); source archive `17616378246`; supply-chain evidence `17615524009`.
- APKs are debug Build378 / 1.10.324 outputs, not Build380 and not owner-signed release APKs. Full SHA-256 `6cec776ce51a06f8b44e7137992ea13862f31b6ad10b00e881b47d9c1781886e`; Lite SHA-256 `23155ecd540137d8a36ec79a02660a09f5b9ca6d2bf87a8445e28e7cfae8fc46`. Do not install over or replace Build380.

**Result:** parser implementation and exact-head CI gates are green. PR #306 is ready for independent code review and integration planning, but it is not merged and does not change main. Keep the unrelated PR #199 changes out of this branch.


## Parser follow-up review remediation — 2026-12-23

Code checkpoint: `d8d8e68325647388561d5e70d445f934a1cb7cfb`. The review follow-up is now implemented on PR #306:

- Added per-tag negative caching to monotonic raw-text closing-tag scans, bounding repeated unpaired self-closing active tags.
- Metadata `name` and `property` identifiers are evaluated independently.
- Metadata scanning consumes through a matching close after self-closing active openers, or skips only the opener when no close exists.
- Removed the dead duplicate `findTagToken` / `stripElementContents` / `HtmlSanitizationResult` path.
- `DocumentExtractor` uses `htmlToReadableTextWithStatus`, includes input/output truncation in `wasTruncated`, and emits a warning even when no readable prefix remains.
- Parser output cap now includes the ellipsis within the requested character count.
- Added attachment, metadata, active-tag and output-cap regression tests.

Commits: `9cda2ed7344e54b36f3531ea0bb3eb8926741733`, `4b36a08d4d94a80d3561fa75b9f769907bf81c1f`, `191f5fb13cdfabfe2ff97e2c092ce914fb03f232`, `60b5e0a61f0e64c095e13b9aa8a5da2c4d01de44`, `d8d8e68325647388561d5e70d445f934a1cb7cfb`.

Exact-head validation for `d8d8e68325647388561d5e70d445f934a1cb7cfb`: continuity `51423604836` passed; docs hygiene `51423604912` and Android Full/Lite `51423605007` were running at checkpoint time. Earlier green validation and artifacts for `fac6463` are historical only. This checkpoint is not merge-ready until new exact-head Full/Lite, lint, R8/APK, size, SBOM/OSV, docs and continuity results are inspected and fresh independent review is complete.

# Live branch checkpoint — 2026-12-15

**Branch:** `security/html-cdata-linear-parser-20261214`  
**Code checkpoint inspected:** `9c639130ce4a5447c1a87c55ff522d214d41c84f` (process-death result-read hardening).  
**Exact-head CI:** no workflow run found for this SHA. Earlier green checks on `970b219482e1054b75175da2ffc2a723d18e8024` are historical and do not validate this checkpoint.  
**Review:** 17 current inline review threads remain unresolved. The source/tests contain fixes for literal CDATA entity references, exact CDATA whitespace, paragraph newlines, title/textarea CDATA, repeated closing-tag candidate reuse and bounded alternate-link extraction. Verify those tests on a fresh current head before resolving the related threads.  
**Integration:** branch remains behind main and is not merge-ready. The main handoff and forensic audit are authoritative for current queue and divergence.

# PR #199 HTML parser repair — 2026-12-14

Current parser code head before the emulator-profile update: `6961e66577cb2f7af5bbb77e379195eff5863e2f`.

- Replaced marker-based CDATA restoration with explicit `HtmlTextSegment` chunks. Literal CDATA text bypasses tag stripping and entity decoding; normal HTML segments are tag-stripped and entity-decoded separately.
- Malformed/unclosed CDATA and comments preserve only the safe prefix and terminate scanning.
- Alternate DuckDuckGo result-link extraction now scans `boundedHtml`, not the original unbounded input.
- Regression coverage includes literal entity references inside CDATA and an alternate-order result link beyond the 1 MiB input bound.
- Previous CodeRabbit findings were addressed at the source level; fresh exact-head CI and review remain required.
- Current main continuity-state schema was corrected after an earlier PR merge-commit run failed on an invalid active-candidate status. Trigger a new merge-commit run and verify the exact head and base before relying on it.
- Do not merge until Full/Lite tests, lint, size, process-death where required, docs hygiene, continuity and CodeRabbit pass.

- Follow-up review fix: all raw-text and block-tag scanners now parse complete XML element names, including underscore and period characters. Regression coverage verifies `title_card` and `title.version` preserve their visible content instead of being misclassified as `title`.

- Further review fixes: raw-text closing-tag search now skips CDATA sections so a literal `</title>` or `</textarea>` inside XHTML CDATA cannot terminate the element early. Comment scanning still strips actual HTML comments before interpreting CDATA markers.
- Ordinary HTML whitespace is normalized independently; CDATA whitespace and entity references remain literal and are not globally trimmed/collapsed. Paragraph separation uses an actual newline replacement, not the letter `n`.
- The same preservation is carried through ResearchSourceIntelligence and HTML DocumentExtractor/context assembly; downstream `.trim()` and multi-newline normalization no longer mutate literal CDATA.
- Regression tests now cover repeated spaces/tabs/newlines inside CDATA, paragraph newlines, CDATA markers inside comments, CDATA inside XHTML title/textarea, and HTML attachment context preservation.


## Host probe timeout hardening — 2026-12-14

The process-death probe is launched by a child Bash process, so the timeout-aware `adb()` shell function in its parent CI runner is not inherited. Added a local wrapper in `scripts/test-agent-process-death.sh` that resolves the adb binary and enforces `ADB_TIMEOUT_SECONDS` (10 seconds by default, 60 seconds for the foreground `am start -W` launch). This keeps direct invocation safe and ensures a stalled adb command cannot bypass the probe's own timeout. The prior CodeRabbit timeout finding is now addressed; exact-head workflow validation remains required.


## Process-death emulator profile correction — 2026-12-15

Run `49439666409` failed before installing the app: the API 35 `default` emulator raised a `PackageManagerInternal.freeStorage(...)` NullPointerException, then zygote connection failures. No app-level process-death assertion executed, so this is not evidence of a parser or app regression.

The workflow now uses the lower-overhead API 30 `aosp_atd` x86_64 image (Pixel 2 profile), copied from the credential-hardening candidate. The host probe remains API-agnostic and retains bounded ADB calls. Exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and review are required after this update.

Validation note: the API 30 AOSP ATD change must produce a new process-death workflow run tied to the final PR head. Re-running the old API 35 attempt or citing its emulator failure is not acceptable evidence.


## Process-death host verification hardening — 2026-12-15

- The host probe now requires a compatible `timeout` or `gtimeout` executable up front and reports the missing prerequisite clearly.
- Probe-file checks return PRESENT or ABSENT only after a successful ADB round-trip. ADB timeout, transport failure, run-as failure or unexpected output is an explicit ERROR, never treated as proof of absence.
- Cleanup now requires confirmed ABSENT responses for both result files before reporting success. PID and probe-file output normalize carriage returns correctly.
- The source-contract suite guards the timeout prerequisite and the three-state file check. Exact-head Full/Lite and process-death CI are still required.


## CI process-death harness correction — 2026-12-15

The exact-head API 30 AOSP ATD run exposed a harness defect before it could establish application no-replay behavior. The marker probe passed an `if … then … fi` program through `adb shell run-as … /system/bin/sh -c`, and Android's shell reported `syntax error: unexpected 'then'`. This was a shell-argument/quoting failure in the host probe, not an application parser assertion. The probe now uses `run-as … /system/bin/ls` to detect the marker file, classifies only `No such file or directory` as absent, and reports transport/permission/other failures explicitly. The process-death test must pass again on the new exact PR head before merge; this correction does not count as process-death acceptance by itself.


The committed-source acceptance contract also asserts the explicit `ERROR: unexpected probe response` diagnostic. The corrected error branch retains that required diagnostic prefix while reporting the ADB failure detail, so the test remains strict about distinguishing absent files from failed probes.


## Direct process-death probe prerequisites

Direct invocation requires GNU coreutils timeout or gtimeout with --signal and --kill-after support. The child script checks that capability before issuing ADB commands and exits with a clear prerequisite error if it is unavailable. Each ADB call then has its own deadline. Marker probes treat only an explicit ls 'No such file or directory' result as confirmed absence; timeout, transport and permission errors remain ERROR and cannot satisfy post-removal checks.


## Exact-head forensic follow-up — 2026-12-15

The fresh review of the previous parser head found one additional complexity defect and two adjacent data/CI issues. Repairs now committed on this branch:

- **CDATA raw-text scan:** `findRawTextClosingTag` retains the current closing-tag candidate while advancing through complete CDATA sections. It only searches for a new candidate when the current candidate is inside a CDATA section or is an invalid near-match. This prevents repeated searches for the same distant `</script>`/`</style>` candidate. A regression test processes 50,000 complete CDATA sections before the closing tag and verifies following visible text is preserved.
- **Excerpt integrity:** Research Workspace normalization now preserves excerpt boundary whitespace, removes only unsafe control characters, applies the storage length bound, and recomputes SHA-256 over the exact excerpt bytes that are stored and shown. The new regression test uses `" x "` and verifies both exact whitespace and digest consistency.
- **Timeout fallback:** the process-death host script probes both `timeout` and `gtimeout` for required option support before selecting one. An incompatible first executable no longer masks a compatible second executable.
- **Integration sequence:** the roadmap now requires PR #200 credential durability first, then reconciliation and exact-head revalidation of PR #195 against the merged credential writer/read fence, then parser/GUI/build work.

### Security and privacy invariants

- Malformed/unclosed markup fails closed without exposing active script/style content.
- Raw-text closing tags inside CDATA are not treated as element terminators; repeated sections are scanned without quadratic candidate re-search.
- URL retrieval remains HTTPS-only, DNS-pinned to public addresses, redirect-bounded, response-size-bounded and time-bounded; this parser work adds no network endpoint or permission.
- Stored excerpt text and its SHA-256 always describe the same exact bounded UTF-8 bytes. The digest is a content-integrity value, not a claim that the source is independently verified.
- Process-death child ADB operations remain individually bounded and transport errors are not treated as proof of marker absence.

### Exact-head verification

- Current parser branch head at the time of this note: `ffff7efcc5cde90c72f6323be3f8fca462246e7e`.
- Android Full/Lite: run `49462510857`, job `152262836962` — in progress.
- API 30 AOSP ATD process-death/no-replay: run `49462510864`, job `152262851747` — in progress.
- Docs hygiene: run `49462510916`, job `152262831261` — success.
- Agent Continuity: run `49462510827`, job `152262809596` — success.
- The latest independent review was on the previous head `10aace3a47c9400173f265f72378ca2180a76af2`; request a fresh review on the final head before integration.
- Comparison against live main `83d140504d57fe0328807e49b379a0351e5aaac2`: 100 commits ahead / 20 behind. No history rewrite or merge has been performed.


## Follow-up test-fixture correction — 2026-12-15

The first Full/Lite run on the excerpt-normalization change reached 875 tests and failed only in the existing store round-trip fixture: it supplied an arbitrary 64-character digest (`"a" * 64`) that did not match the excerpt bytes. Normalization correctly recomputed the digest, so the old fixture's full-object equality assertion was invalid. The fixture now uses the SHA-256 of its exact `"Read-only scope excerpt"` bytes. The dedicated whitespace/hash regression remains in place. This is a test-data correction, not a rollback of the content-integrity behavior.

Current source head after this correction: `f9e2f22d4359a7496d0abffdc7fa25b064fa168b`. Fresh Full/Lite, process-death/no-replay, docs hygiene, continuity and independent review are required on the final head; the prior Full/Lite failure is not a pass.


## December 15 follow-up repairs — not yet exact-head verified

- Replaced the two backtracking metadata-description regexes with a context-aware forward tag scan. Attribute parsing is bounded by the validated tag end, respects quoted values, ignores comments/CDATA/raw-text bodies, and stops at a malformed boundary. A valid description found before a later malformed boundary is retained; markup inside a rejected unterminated attribute cannot be prepended to safe-prefix output.
- Added regression coverage for valid metadata before malformed markup, metadata hidden in comments/script, and a large attribute list that previously triggered regex backtracking.
- Research preview capture now rejects warning-only results when no readable safe text was extracted. It no longer replaces a previously useful excerpt with a warning record.
- Document context warnings no longer claim the original non-image attachment remains available to a text-only model. They state that only extracted text is included and ask for missing text or page images. PDF extraction warnings use the same honest boundary.
- Added tests for warning-only capture rejection and truthful partial-document context.

### Latest verification state

- Current parser source head before the latest handoff sync: `f960ffaf89d3a6b6278601a6f1971b4fd6d42223`; this branch is 111 commits ahead / 23 behind live main comparison SHA `1581f4a729154e373353f99d5e85ad1f86a67830`, merge base `522a537ae1b07fc3fdeae6fccbf0fa0d23c59bfa`. It remains diverged; no merge or rebase is claimed.
- Earlier exact-head Full/Lite, process-death, docs and continuity runs on `970b219482e1054b75175da2ffc2a723d18e8024` passed (runs `49464094109`, `49464094173`, `49464094095`, `49464094096`); those runs do not validate these later parser/document changes.
- Fresh exact-head Full/Lite, lint, size, process-death/no-replay, docs hygiene, continuity and independent review are pending. The previous review findings on `970b219` are historical until rechecked on the final head.


## Live validation and integration checkpoint — December 15, 2026

- Current parser branch head before this checkpoint: `4a9864b145fe123b495cd588eeafb31f610d899f`; current main: `3ed7e94d3a47099a19e39064d6a8f73329429dd7`; comparison: 117 ahead / 87 behind.
- No exact-head Android Full/Lite or process-death/no-replay run was found for this current branch head. Earlier CI results documented above belong to older source heads and must not be reused as current validation.
- The branch's changed-file scope is broader than the parser alone: it includes document extraction, research workspace, web-search handling, lifecycle tests, CI scripts and process-death workflow edits. Review each dependency and avoid importing unrelated scheduler/workflow changes into a parser-only candidate without a separate rationale.
- Parser security invariants to validate: linear/bounded scanning of metadata attributes and raw-text closing tags; CDATA must not terminate script/style blocks; malformed markup fails closed; scripts/styles/noscript and comments are not exposed; only safe readable excerpts are retained; output and input budgets are enforced.
- Added regression coverage includes malformed boundaries, CDATA/raw-text near-matches, large attribute lists, excerpt normalization/digest integrity and truthful partial-document context. Exact-head CI must execute all tests before merge.
- Do not merge/rebase this 84-commit-behind branch directly into main. First obtain exact-head CI, then reconcile the minimal required code/test scope against current main and rerun.


## ZIP archive expansion hardening — December 15, 2026

Forensic review found unbounded `ZipInputStream.readBytes()` calls in DOCX/XLSX extraction. A small compressed archive could therefore expand into excessive memory during local document processing.

- Added bounded streaming reads for all archive entries, including non-XML entries that must be consumed to reach later XML entries.
- Per-XML-entry ceiling: 8 MiB.
- Total expanded archive ceiling: 64 MiB.
- Maximum entry count: 256.
- Exceeding any bound fails closed and returns an explicit extraction/truncation warning; no partial XML is presented as complete.
- Added `oversizedDocxXmlEntryFailsClosedWithinExpandedArchiveBudget`, which builds an over-limit DOCX XML entry and verifies fail-closed warning behavior.
- Current source/test head: `4170e28d5dcbaa0de09f1d51ce48b076627863fe`. No exact-head Android CI or process-death result has been found; this repair is not yet validated.

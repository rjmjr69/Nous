# PR #199 HTML parser repair — 2026-12-14

Current code head before this note: `c43f813b66f9864e5923112f88f62f6b2e405bfc`.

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

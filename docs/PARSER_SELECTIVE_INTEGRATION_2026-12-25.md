# Parser selective integration — 2026-12-25

## Source and scope

This child selectively ports the remaining parser-specific delta from PR #306 into the current NOUS integration parent PR #210. It does not merge the divergent parser branch history.

- Parent checkpoint: PR #210 head `a787dcda3f553d82d45d89d251662c17b59766af`.
- Parser source checkpoint: PR #306 head `c5caeb35ecf12f287260f0fd9c3f0b3b160d085b`.
- Ported source: explicit UTF-16 code-unit naming for the 1,048,576-character HTML input bound; accurate attachment truncation diagnostic wording.
- Ported tests: supplementary-character UTF-16 boundary, early/late DuckDuckGo result-link boundary, strict output cap including the one-character ellipsis case, and attachment diagnostic assertions.

## Preserved behavior

The parser's existing bounded scanner, CDATA handling, active-tag removal, metadata extraction and attachment truncation propagation were already present in the parent. This child changes the bound's name/documentation and adds the missing boundary regressions; it does not replace the parser implementation.

## Validation

Run Full/Lite Android CI, lint, R8, APK assembly/size, SBOM/OSV, Docs hygiene and Agent Continuity on this exact child head. No release, owner device acceptance or mainline merge is implied. After parent integration, PR #306 can be closed as superseded rather than merged wholesale.

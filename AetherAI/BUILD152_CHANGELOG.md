# NOUS v1.10.106 — Build 152

## Summary of Changes
- **Document Intelligence (`DocumentExtractor.kt`, `MainActivity.kt`):**
  - Added `DocumentExtractor` supporting local text extraction for `.docx` (`word/document.xml`), `.xlsx` (`xl/sharedStrings.xml` + `xl/worksheets/sheet*.xml`), text-stream `.pdf`, `.html`, `.xml`, `.json`, `.csv`, `.md`, and `.txt` attachments.
  - Added format badges (`DOCX`, `XLSX`, `PDF`, `JSON`, `CSV`, `MD`, `TXT`, etc.) on `DocChip` attachment pills in the composer and chat history.
  - Injected `[LOCAL DOCUMENT INTELLIGENCE — EXTRACTED FILE CONTENT]` into `requestReply()` so all providers (including OpenRouter, Groq, Mistral, OpenAI, and local models) can summarize and answer questions across attached documents, reserving the Gemini/Claude gate strictly for scanned/binary PDFs without extractable text.
- **Web Research Synthesis & Citations (`WebSearchHelper.kt`):**
  - Added `citations: List<SearchCitation>` to `WebLookupResult` and wired `buildCitationsFromResults`, `filterCitationsByDomain`, `buildResearchPromptHeader`, and `formatSourcesBlock` into `formatSystemContext()`.
  - Added automatic `site:<domain>` / `sources from <domain>` filter extraction and citation-enforcement mode (`cite sources`, `cited only`, `/research`) with numbered `[1]`, `[2]` references and `## Sources` output.
- **Expanded Unit Tests (`DocumentExtractorTest.kt`, `WebSearchHelperTest.kt`):**
  - Added unit tests covering `.docx` XML parsing, `.xlsx` shared-string/worksheet extraction, JSON document context blocks, domain filter parsing, and citation formatting.
- **Version Bump & Recovery Continuity:**
  - Incremented `versionCode = 152` and `versionName = "1.10.106"` while preserving `applicationId = "com.aetherai.app"`, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, and existing signing configuration.

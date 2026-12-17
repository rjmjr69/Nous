# NOUS Project Chat Ingestion and Continuity Protocol

Status: binding workflow for all future NOUS project agents and sessions.

## Capability boundary
ChatGPT project conversations are not exposed to an agent as a guaranteed, complete, enumerable conversation archive. Project context, memory and files can surface relevant history, but they do not prove every saved chat was opened and read. Repository tools cannot list the user's ChatGPT project chat threads. Never claim all previous chats were read unless each source has an explicit ingestion record.

The authoritative accessible source set is the ChatGPT project file library plus conversation attachments explicitly surfaced in the current session. Threads that are not surfaced as files or context must be exported by the owner as Markdown or PDF and added to project files before guaranteed review.

## Mandatory resume procedure
1. Read this protocol and PROJECT_CHAT_INGESTION_REGISTER.md.
2. Search the project Library for NOUS transcripts, handoffs, design screenshots, reports, source archives and decision documents. List the Library recursively when establishing an inventory.
3. Search current-conversation attachments too when present.
4. Read every registered source marked PENDING or PARTIAL. For PDFs, read all pages and inspect embedded images when relevant.
5. For each new source, record exact title, Library file ID or conversation reference, date, type, full/partial status, review date, owner directives, decisions, unresolved questions and related repository paths/PRs.
6. Extract durable requirements into decision records and tests. Preserve conflicts with source dates; newer explicit owner instructions supersede older ones only when they clearly address the same decision.
7. Update the register and active handoff in the same workstream. Mark superseded decisions and link replacements; never silently rewrite history.
8. Before offering an APK, trace every included feature to source commit and record version, package ID, build variant, workflow run, artifact ID, size and SHA-256.

## Export convention
Save important project chats as complete Markdown or PDF files in the ChatGPT project:
- NOUS-CHAT-YYYY-MM-DD-short-topic.md
- NOUS-CHAT-YYYY-MM-DD-short-topic.pdf

Keep attachments/screenshots referenced or embedded where possible. Never export secrets, API keys, PINs, signing passwords, personal identifiers or credentials; redact them first.

## Coverage states
- READ_FULL: every page/line read; relevant images inspected.
- READ_PARTIAL: selected pages/snippets only; source incomplete.
- PENDING: known source not reviewed.
- NOT_ACCESSIBLE: mentioned but not available as file or surfaced conversation; owner export required.
- SUPERSEDED: decision replaced by a later explicit owner decision; retain for traceability.

## Anti-drift rules
The register is an index, not a substitute for reading. A handoff is a summary, not proof that the underlying chat was read. Current code, tests, live GitHub heads and CI override stale implementation claims. A prior assistant statement that something was built is not evidence until source and artifact provenance confirm it. Keep separate states for conversation reviewed, requirement implemented, tested, merged and owner accepted.

## Complete coverage
The owner saves each important ChatGPT project conversation as a complete Markdown/PDF file in project files. The agent scans the Library, compares it with the register, reads all pending sources and records review. Automatic project-thread enumeration is not exposed to the agent through the currently available interfaces.



## Library inventory snapshot — 2026-12-17

A recursive Library listing returned 86 file/folder items in the visible user's Library, with no pagination cursor and no warnings. The folder `/Aether AI` contains 6 project artifacts (two checkpoint documents, two test reports and two source ZIPs). The root Library contains the NOUS handoff/build files and the conversation material below.

**Dedicated historical conversation exports identified:**
1. `NOUS Development Conversation Transcript (1).pdf` — 4 pages, Builds 125–139.
2. `Where's the link for addons_573692481487092549.pdf` — historical project discussion/review material, including Build241/236–255-era notes and security findings; this is a user-supplied conversation capture despite its misleading filename.

These are the two historical chat-export documents previously read in full and indexed. Other project artifacts (handoffs, code audits, changelogs, roadmap docs, build ZIPs, screenshots) are not counted as saved conversations. The Library count is not the count of actual ChatGPT Project chat threads: the project conversation list itself is not exposed through the available file interface. Do not claim every saved project chat has been read. To close that gap, owner must export each chat (or use ChatGPT's project export facility if available) as Markdown/PDF and add it to the project Library; then the ingestion register can reconcile unique conversation IDs and transcript coverage.

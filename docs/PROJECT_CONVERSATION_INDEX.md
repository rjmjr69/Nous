# Project Conversation Archive Index
**Inventory checkpoint:** 2026-12-17 19:52 UTC  
**Repository:** rjmjr69/Nous  
**Dropbox project folder:** /NOUS

## Current verified inventory

| Location | Count | What the count means |
|---|---:|---|
| GitHub repository files | 624 | Complete recursive Git tree at main SHA `6c360b88e494770e09a364e6989e048a12eaa951`; tree response was not truncated |
| GitHub files explicitly named as saved conversation/transcript archives | 0 | No transcript/archive path found by filename pattern |
| Conversation-related source/test files | 4 | `ConversationExporter.kt`, `ConversationStore.kt`, `ConversationStoreTest.kt`, `OpenRouterToolTranscriptTest.kt`; these are app implementation/tests, not ChatGPT project conversation records |
| Dropbox /NOUS recursive entries | 92 | One complete recursive listing; `has_more=false` |
| Dropbox handoff documents | 3 | Master handoff, continuation handoff, and recovery handoff |
| Dropbox files explicitly found by searches for “conversation”, “chat transcript” and “saved conversation” | 0 | No matching archive documents were returned |

**Answer:** At this checkpoint, **zero explicit saved ChatGPT/project conversation transcripts are indexed or located** in the GitHub/Dropbox project archive. This does not mean there are no prior ChatGPT conversations in the ChatGPT product; those are not automatically exported into this repository or Dropbox. It also does not prove that no unrelatedly named document contains a conversation excerpt.

## Canonical archive mechanism

- Store durable project conversation exports under `docs/conversations/`, one Markdown file per saved conversation.
- Use filenames `YYYY-MM-DD-short-topic.md`; preserve the original conversation text, timestamps and speaker boundaries. Do not put credentials, tokens, private keys or sensitive personal information in exports.
- Add every new export to this index with title, date, source chat identifier if safe, and a short topic description.
- Handoffs and status summaries are not full conversation transcripts and must not be counted as such.
- When a conversation is requested, search this index and the archive directory first. If the user wants the entire ChatGPT history archived, request an export or selected files; do not claim access to private chat history not present in project storage.
- Dropbox Paper and GitHub remain separate storage surfaces. A Dropbox listing/search is required to inventory Dropbox; GitHub CI cannot claim to have scanned Dropbox unless a supported authenticated export/integration is configured.

## Reconciliation

Re-run the GitHub recursive tree inventory and Dropbox recursive listing whenever the archive is updated. Update counts and checkpoint SHA/time. Preserve the previous checkpoint when counts change so continuity agents can explain additions/removals.

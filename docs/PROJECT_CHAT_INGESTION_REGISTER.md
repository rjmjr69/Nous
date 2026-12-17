# NOUS Project Conversation and Source Register

Last inventory: 2026-12-17. Scope: ChatGPT project Library visible to Files; 86 library items returned, including a project folder, source ZIPs, APKs, screenshots, design concepts, handoffs and reports. This is not a count of ChatGPT conversation threads.

## Sources reviewed in this session

| Source | Date / scope | Coverage | Owner directives extracted |
|---|---|---|---|
| NOUS Development Conversation Transcript (1).pdf | Saved 2026-11-29; Builds125–139; 4 pages | READ_FULL | Preserve NOUS branding/package ID; deep phone controls default locked, explicit opt-in, timed arming and emergency disarm; fix build packaging; owner wants easy hands-off setup, guided presets and advanced settings separated from everyday chat/tools. |
| NOUS_Continuation_Handoff_2026-12-11.md | 2026-12-11; Build335/336 baseline | READ_FULL | Free/local-first; no automatic paid providers; owner-only security; exact-action approval; no replay of ambiguous external writes; low idle work; responsive original GUI; parallel branches and exact-head validation; phone-friendly workflows. |
| NOUS Forensic Code and GitHub Audit.md | 2026-12-12; main SHA 8e55ac3 | READ_FULL | MainActivity size, vault fail-closed, high-risk permission testing, CI governance, artifact provenance and stale docs are material risks. |
| Where's the link for addons_573692481487092549.pdf | 2026-12-06; 6 pages | READ_FULL | Older read-only review request is superseded by later explicit authorization to code and merge validated work. Durable findings to preserve: exact approval bound to tool + argument hash + expiry + one-time use; recheck permissions at execution; rethrow coroutine cancellation; sanitize model-facing errors; validate finite numbers and bounded strings; avoid cost-unknown actions; source-of-truth and CI/artifact provenance must be auditable. Historical Build241 status is obsolete. |
| GUI_RESEARCH_AND_DIRECTION.md | Repository source; 2026-12-12 plus Build380 update | READ_FULL | Chat-first minimal surface, now expanded with custom-artwork and fluid visual acceptance. |
| FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md | Repository source; 2026-12-17 | READ_FULL | Binding local/free-first interoperability direction and Android agent project comparisons. |
| OpenAI official API docs: Responses, Agents, Java SDK, Realtime and Apps SDK | Retrieved 2026-12-17 | READ_FULL | Responses is the agentic API; Java SDK exists but no dedicated Android/Kotlin SDK is listed; Realtime uses short-lived server-issued credentials; Apps SDK runs inside ChatGPT, not as a consumer ChatGPT engine for NOUS. |

## Additional project artifacts and visual sources reviewed


| NOUS_Build140_Change_Report_ChatGPT_GPT6.pdf | 2026-11-29; 5 pages | READ_FULL | Build140 changed vault/key/connector security and signing workflow; explicitly documented no Gradle compile, no APK, no device test. Highlighted missing MCP schema discovery/validation, per-tool risk, exact argument review, phone-control call-path and emergency-disarm testing. |
| AETHER_AI_PROJECT_CHECKPOINT_v1.4.0.md | 2026-11-26; project checkpoint | READ_FULL | Earlier AetherAI baseline: Kotlin/Compose, image streaming bounded at 50MiB, provider capability contract, retry preserving composer, camera saveable state; static checks only, no Gradle build/APK/device test. |
| AetherAI-v1.4.0-TEST-REPORT.json | 2026-11-26; 12 static checks | READ_FULL | 12 static/archive/config checks passed; build_status NOT RUN. No Android build or APK evidence. |
| NOUS Futuristic Assistant Showcase.png | 2026-12-05; 1536×1024 | READ_FULL (visual) | Dark OLED-like surface, central luminous glass orb, cyan/teal liquid reflections, minimal chat-first controls. |
| NOUS: Three AI Assistant Design Directions.png | 2026-12-05; 1672×941 | READ_FULL (visual) | Quiet Core, Context Appears, Quiet Signal. Best direction is Quiet Core + Quiet Signal with Context Appears actions revealed only when task context justifies them. |
| Three NOUS App UI Concepts.png | 2026-12-05; 1536×1024 | READ_FULL (visual) | Idle prompt, simple composer and stable bottom navigation; contextual suggestions only when useful; preserve clear ready/working status. |

## Known historical source not yet read

| Source | State | Next action |
|---|---|---|
| Where's the link for addons_573692481487092549.pdf | PENDING | Read all pages; determine whether it contains further NOUS chat history or a point-in-time exchange. |
| Other project chat threads not exported as Library files | NOT_ACCESSIBLE | Owner exports complete Markdown/PDF and adds to project files; then register and read. |

## Coverage limitations
This register does not claim every ChatGPT project conversation has been enumerated or read. It does not mark every item in the 86-item Library inventory as a project decision source; APKs, ZIPs, images and duplicate assets need relevance review. A handoff is not equivalent to the chat it summarizes.


## Library inventory snapshot — 2026-12-17

A recursive Library listing returned 86 file/folder items in the visible user's Library, with no pagination cursor and no warnings. The folder `/Aether AI` contains 6 project artifacts (two checkpoint documents, two test reports and two source ZIPs). The root Library contains the NOUS handoff/build files and the conversation material below.

**Dedicated historical conversation exports identified:**
1. `NOUS Development Conversation Transcript (1).pdf` — 4 pages, Builds 125–139.
2. `Where's the link for addons_573692481487092549.pdf` — historical project discussion/review material, including Build241/236–255-era notes and security findings; this is a user-supplied conversation capture despite its misleading filename.

These are the two historical chat-export documents previously read in full and indexed. Other project artifacts (handoffs, code audits, changelogs, roadmap docs, build ZIPs, screenshots) are not counted as saved conversations. The Library count is not the count of actual ChatGPT Project chat threads: the project conversation list itself is not exposed through the available file interface. Do not claim every saved project chat has been read. To close that gap, owner must export each chat (or use ChatGPT's project export facility if available) as Markdown/PDF and add it to the project Library; then the ingestion register can reconcile unique conversation IDs and transcript coverage.

## 12. Required use of Scite and Firecrawl for NOUS research

When these connected research tools are available, use them regularly and materially—not as decorative citations.

### Scite workflow
- Discover relevant peer-reviewed literature, standards-linked research and preprints using targeted terms and DOI/title lookups.
- Read actual full text in paginated sections when available. Check the returned `source`: `fulltext` means body text was read; `abstract` means full text was not served. Never claim to have read a full paper when only the abstract or excerpts were returned.
- Use citation graphs to find foundational and follow-on work; inspect supporting and contrasting citation statements where claims matter.
- Verify references and check editorial notices/retractions before relying on important papers.
- Treat citation counts and classifier stances as discovery signals, not quality rankings or proof of consensus.
- Keep preprints, conference papers, peer-reviewed journal papers and unpublished material distinctly labeled.

### Firecrawl workflow
- Retrieve original official documentation, repository pages, source files, research papers, standards and issue discussions. Prefer primary sources over summaries.
- Use focused search requests, then scrape/open only the most relevant original pages. Inspect actual content and links; do not cite a search-result snippet as if it were a source reading.
- Capture page title, canonical URL, date/version where available, source type and the specific sections that support the implementation decision.
- Compare vendor guidance with independent research, source code, issue trackers and practitioner reports. Look for limitations, bugs and contrary evidence.
- Provide honest feedback on genuinely useful or poor search results. Never fabricate a bad result, mark good sources as bad or repeatedly submit feedback for the same search to chase credits. Record real credit/refund results only when returned by the tool.

### Research evidence log
For each high-impact design or engineering decision, maintain a concise source table in the relevant report with title, author/organization, year/version, DOI or URL, access level (full text / abstract / snippet / page), evidence type, finding, limitation and design/code consequence. Preserve uncertainty and contrary findings. The Build230 adaptive GUI design report is an example: it records Scite full-text reads separately from Firecrawl retrievals of official Android/Material documentation.

# NOUS Research and Evidence Standard

**Status:** Persistent project-wide engineering requirement  
**Applies to:** Every NOUS development chat, branch, fork, feature, security review, build, handoff, README and roadmap update.  
**Owner intent:** Research broadly and deeply. Do not dismiss a potentially useful lead merely because it is obscure, unpopular, unconventional, low-ranked or posted by an individual rather than an institution.

## 1. Research principle

NOUS engineering decisions must be evidence-seeking, not popularity-seeking. Search broadly, follow relevant links, inspect original materials, and examine contradictory evidence. A small forum post may contain a reproducible bug, a hidden compatibility detail, a field workaround or a pointer to a primary source. Preserve and investigate such leads instead of discarding them based on source prestige alone.

Source credibility affects how a claim is weighted, not whether a lead is investigated. Do not treat an anecdote as proof of a general rule; do not treat an institutional or vendor statement as automatically correct.

## 2. Required source layers

For each consequential technical question, search all applicable layers:

1. **Primary standards and specifications:** NIST, ISO/IEC, IETF RFCs, W3C, Android compatibility/security requirements, OWASP, platform API contracts and formal protocol specifications.
2. **Official implementation documentation:** Android Developers, AOSP, Kotlin, Gradle, Jetpack, provider/API documentation, release notes, migration guides and known-issue trackers.
3. **Peer-reviewed research:** journals, ACM, IEEE, USENIX, NDSS, ACL/EMNLP, CHI, SOSP/OSDI and other relevant conferences. Read methods, assumptions, limitations and appendices when available.
4. **Preprints and university/lab research:** arXiv, institutional repositories, university research groups, theses, dissertations, technical reports and lab artifact pages. Label preprints as preprints; do not silently promote them to peer-reviewed findings.
5. **Source code and engineering artifacts:** upstream repositories, commits, pull requests, issues, tests, benchmarks, sample apps, reproducible experiments, package manifests and build scripts. Prefer code evidence over a paraphrase of code.
6. **Industry and manufacturing evidence:** vendor white papers, chipset/OEM documentation, engineering blogs, implementation notes, conference talks, patents and product-specific compatibility disclosures. Record commercial incentives and conflicts.
7. **Practitioner and community evidence:** Reddit, forums, issue comments, Stack Overflow, discussion boards, user reports, independent blogs and social posts. Follow relevant threads and linked references. Preserve minority/contrary observations when they may expose edge cases or undocumented behavior.
8. **Operational evidence:** NOUS logs, CI results, test fixtures, APK metadata, crash traces, device observations, benchmark output and owner-reported behavior. Distinguish simulated, CI and physical-device evidence.

## 3. Search and reading method

- Use multiple distinct phrasings and search paths; one query or one search engine is not sufficient for a high-impact question.
- Search for both the desired capability and its failure modes, bypasses, attacks, regressions, limitations and alternatives.
- Follow citations backward to foundational work and forward to later work; inspect artifact/code links and referenced standards.
- Open the original source whenever possible. Read full text, methods, evaluation setup, limitations, appendices and relevant linked material rather than relying on titles, abstracts, snippets or search summaries.
- If full text is unavailable, state exactly what was read (abstract, excerpt, metadata only) and link the reader to the original. Never imply that an abstract is a full-paper review.
- Inspect relevant repository files, commits, issues, pull requests and tests. Search for the exact API symbols and version in use.
- For forum or social posts, read the surrounding thread and linked evidence. Capture date, platform/version, reproducibility details and whether the report is first-hand or hearsay.
- When a result is poor, record what was missing and provide search feedback where supported. Use feedback once per eligible search, not repeatedly for the same job.
- Keep an eye on paid research/API credits. Check balances before intensive retrieval, use focused calls, and record material usage changes.

## 4. Evidence handling

Every material finding must be classified:

- **Verified fact:** directly supported by authoritative documentation, reproducible source/code, or observed test/device evidence.
- **Research result:** reported by a paper or benchmark under its stated conditions; include sample, setup and limitations.
- **Corroborated observation:** independently reported by multiple credible sources, but not yet reproduced by NOUS.
- **Anecdotal lead:** potentially useful individual report that needs verification.
- **Inference:** a reasoned conclusion from stated evidence.
- **Hypothesis:** a proposed explanation or design idea that has not been demonstrated.
- **Unknown / not checked:** relevant information that could not be accessed or verified.

For important claims, record:
- Exact claim and intended scope.
- Original source URL, title, author/organization, date, version, DOI or commit where applicable.
- Evidence location (section, page, code path, test name, issue comment or timestamp).
- Whether the source is peer-reviewed, preprint, vendor-authored, community-authored or direct runtime evidence.
- Supporting evidence, contradictory evidence and known limitations.
- Confidence and the experiment needed to raise confidence.

Do not collapse correlation into causation, a benchmark into a universal guarantee, a search-result snippet into a source reading, or a CI pass into phone acceptance.

## 5. Contradictory and unconventional evidence

- Do not discard a finding because only one person reports it. Preserve it as a lead and seek reproduction.
- Do not give a claim extra weight just because it is popular, highly ranked, institutionally published or repeated by other pages that all cite the same original source.
- Look for independent corroboration and actively seek counterexamples.
- Distinguish truly independent sources from copied press releases, syndicated articles or papers citing the same underlying dataset.
- Record disagreements rather than forcing false consensus.
- If an obscure report identifies a plausible failure mode, add a regression test or a bounded experiment when safe and feasible.
- Security-sensitive claims require adversarial testing; happy-path demonstrations are insufficient.

## 6. Engineering translation

Research must produce implementation consequences, not just reading lists. For each relevant finding, decide whether it changes:
- Requirements or threat model.
- Architecture and trust boundaries.
- Data model, provenance or lifecycle.
- Permissions, capability scopes or owner approval.
- Provider/model routing and cost controls.
- Reliability, retries, idempotency or recovery.
- UI disclosure and user control.
- Test cases, CI gates, release criteria or device acceptance.
- Roadmap priority, branch ownership or non-goals.

Create tests for concrete failure modes. Use test-first development for code changes. Prefer the smallest safe implementation that closes the demonstrated gap. Do not introduce dependencies or paid services without a clear need and owner authorization where costs are involved.

## 7. NOUS security research translation

For any agent, workflow, plugin, add-on, tool, background job or device-control feature:
- Treat model output, retrieved content, app UI, tool output, generated manifests and extensions as untrusted input.
- Separate user intent from environmental instructions and content.
- Mediate every side-effecting call at a host-controlled reference monitor.
- Bind authorization to exact action, target, arguments, data provenance, destination, cost and expiry.
- A read permission is not permission to send, share, upload, grant a new permission or change settings.
- Generated add-ons cannot approve themselves, mint owner credentials, alter policy, broaden capability scopes, or access secrets.
- Delegation can only attenuate authority.
- Background execution does not prove owner presence or approval.
- Verify the observed result before reporting a task as completed.
- Log the authorization decision and execution outcome from the same trusted control path.
- Test indirect prompt injection, cross-app data movement, permission escalation, replay, argument substitution, stale approvals, task confusion, UI drift and recovery after process death.

## 8. Required continuity

This standard is project-wide and must be linked from:
- README and Start Here.
- Master handoff and every new chat handoff.
- Universal assistant roadmap.
- Relevant build status and design documents.
- Future fork/branch handoffs when work is transferred.

Every new NOUS development chat should read this document before researching or changing the project. If a branch does not yet contain it, retrieve it from the current canonical project branch and carry it forward without overwriting unrelated work.

## 9. Research log template

For each research topic, add a dated report containing:

| Field | Required content |
|---|---|
| Question | The concrete engineering question |
| Scope | Versions, platforms, constraints and exclusions |
| Search coverage | Databases, standards, repositories and community sources queried |
| Sources read | Direct links and what was actually read |
| Findings | Facts, research results, anecdotes, inferences and hypotheses separated |
| Counterevidence | Conflicting results, negative findings and unresolved concerns |
| Implementation impact | Concrete changes, tests or reason for no change |
| Confidence | High / medium / low with explanation |
| Follow-up | Experiments, source links and owner-only decisions |

**This standard is intentionally broad.** Relevance and evidence determine final prioritization; source prestige or popularity alone must never end the investigation.


## 10. Current API and library documentation (Context7)

When implementing or debugging a feature that depends on a library, framework, SDK or platform API, use Context7 if available:

1. Resolve the exact library/package name to a Context7 library ID before querying documentation, unless the user supplied a valid ID.
2. Prefer the official/high-reputation library result and match the version actually used by the project. If the installed project version differs from the latest documentation, query the installed version where available.
3. Query one concrete concept at a time: API signatures, lifecycle guarantees, cancellation, retry semantics, security properties, migration notes or test APIs.
4. Compare the documentation against the repository's dependency declarations and actual call sites. Do not copy a current example into an older dependency version without checking compatibility.
5. Treat Context7 as a documentation retrieval aid, not as proof that the implementation is correct. Verify critical behavior against upstream source, release notes, issue trackers and tests.
6. Record Context7 source links, library ID/version and the behavior relied upon in the relevant research report or build notes.
7. Avoid generic queries when source inspection or a targeted test answers the question more directly; use Context7 for version-sensitive API correctness.

Initial applied finding (December 4, 2026): current AndroidX WorkManager documentation states that initial delay and backoff establish earliest eligibility, not exact execution time; actual scheduling depends on constraints, Doze, system scheduling slots and power policy. NOUS durable jobs must therefore treat WorkManager as a wake-up/reconciliation mechanism, not a precise alarm or proof that a job ran. Kotlin coroutine documentation requires cancellation to propagate through structured concurrency; do not swallow CancellationException, and use finally for bounded cleanup.


## December 4, 2026 — New research report

Read and apply [NOUS_RESEARCH_REPORT_AGENT_EXECUTION_AND_MOBILE_PERMISSIONS_2026-12-04.md](NOUS_RESEARCH_REPORT_AGENT_EXECUTION_AND_MOBILE_PERMISSIONS_2026-12-04.md). It examines MATE, AgentCap, MiniScope and PACE from full-text indexed passages, records their limitations and translates them into NOUS build priorities. Related research leads include Conflux, ToolFence and system-level agent authorization. Do not present these arXiv preprints as peer-reviewed or treat benchmark figures as universal guarantees. Use the report to guide tests and architecture, not as a substitute for source inspection or device verification.

## 13. Research credit integrity and cost accounting

Firecrawl is a metered research service. Use it deliberately and account for it; do not optimize for refunds at the expense of source quality.

- Search charges are based on result count (the currently documented schedule has been 2 credits per 10 results, rounded up); scraping and PDF parsing can incur additional charges. Recheck current plan documentation and live usage before large jobs.
- An eligible first feedback submission for a search job may refund one credit. Feedback is idempotent per search ID and subject to a team/day cap (the currently observed default has been 100/day). Verify the current response and documentation; never assume a refund or a fixed cap.
- Submit feedback only when the result quality can be honestly assessed. Mark useful results as useful; report a bad/partial result only when there is a real defect such as missing content, irrelevant source, broken page, stale data or poor extraction. Never fabricate poor results or submit repeat feedback to farm credits.
- Record search ID, query, result rating, useful source positions, credits charged, refund returned and post-operation balance. If the tool does not return a refund, record zero.
- Avoid scraping pages when search metadata or official documentation is sufficient. Download/read only the sources needed to answer the research question.
- Track Scite usage separately; citation counts and citation stances are not evidence grades and should not be used as a substitute for reading the source.
- Report balances as point-in-time snapshots, not guarantees. Never claim a credit was refunded until the tool response confirms it.


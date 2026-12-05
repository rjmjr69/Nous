## December 5, 2026 — Build256 CI result and architecture disposition

- **Build256:** NOUS 1.10.210 / versionCode 256. Corrected GitHub Actions run #884 **passed all workflow steps**, including APK build, unit tests, CodeQL, Android Lint and artifact upload.
- Artifacts: Full debug APK 46.50 MiB; Lite debug APK 24.74 MiB. These are debug artifacts, not production-signed releases or physical-device acceptance.
- Original run #882 failed at Gradle dependency resolution because the patcher declared a nonexistent separate `ktor-client-sse:3.5.2` artifact. The dependency was removed; the SSE plugin is supplied through Ktor client core. Run #884 passed.
- **Architecture disposition:** Build256 proved the official Kotlin MCP SDK/Ktor client dependencies compile in the NOUS Android project. Its Penpot-specific `PenpotMcpClient` is now a compatibility experiment, not the permanent architecture.
- A subsequent source audit found NOUS already has a generic MCP connector in `NousSkillPackEngine.kt`. Build257 upgrades that existing connector and is the preferred integration branch. Do not merge Build256 as a second permanent MCP transport.
- Build256 does not prove live Penpot OAuth, file-session connectivity, or write execution. No token was used, no production GUI changed, and no release signing/device acceptance occurred.
- See the Build257 generic MCP research and architecture documents on `feature/build257-generic-mcp-sdk-client`.

---

## December 5, 2026 — Penpot MCP client branch

| Branch | Base | Scope | Current evidence | Merge state |
|---|---|---|---|---|
| `feature/build256-penpot-mcp-client-foundation` | Build254 Scorecard | Build256 read-only Penpot MCP client foundation; official Kotlin SDK 0.16.0, Ktor 3.5.2, Bearer transport, high_level_overview and tools/list preflight; no raw execute_code | Patch/validator and workflow steps committed; no Actions run associated with latest commit; manual workflow dispatch required | Isolated; no merge |

Build251 (#863), Build252 (#864) and Build253 (#865) are now verified CI passes with Full/Lite debug APK artifacts. Build256 has no CI result yet. Keep all workstreams isolated and do not merge to main.

---

# Current Development Status — December 5, 2026

**Repository:** https://github.com/rjmjr69/Nous  
**Current active branches:** Build254 Scorecard, Build255 owner-memory encryption research, and Build256 Penpot MCP client foundation; Builds251–253 CI passed.  
**Verified recent baseline:** Build250 / NOUS 1.10.204 / versionCode 250; Actions run #862 passed all workflow steps and uploaded Full/Lite debug APKs.

## Verified recent build matrix

| Build | Focus | Workflow | Current result |
|---:|---|---:|---|
| 248 | OpenRouter Free Only account-vs-upstream quota routing regression | #859 | Passed; Full/Lite debug APK artifact |
| 249 | Incomplete tool-call stream cannot execute a tool | #857 | Passed; Full/Lite debug APK artifact |
| 250 | Provider response health requires observed provider + terminal event | #862 | Passed all CI steps; Full/Lite debug APK artifact |
| 251 | Redact credential-shaped provider error details before route trace persistence | #863 | In progress; patch and validator passed, Gradle running |
| 252 | Extract OpenRouter limit_source from raw HTTP error body through shared classifier | #864 | In progress; Build251/252 patch and validators passed, Gradle running |
| 253 | Fail closed on unreadable encrypted agent-job state without overwriting ciphertext | #865 | Passed; Full/Lite debug APK artifact |

Successful workflow links:
- [Build248 run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- [Build249 run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- [Build250 run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)
- [Build251 run #863](https://github.com/rjmjr69/Nous/actions/runs/47477993259)
- [Build252 run #864](https://github.com/rjmjr69/Nous/actions/runs/47478147413)
- [Build253 run #865](https://github.com/rjmjr69/Nous/actions/runs/47478267810)

Build248–250 APKs are CI debug artifacts, not production-signed releases. Physical-device acceptance remains pending. Build251–253 results are not complete until their workflows finish.

## Penpot integration

Hosted editor: https://design.penpot.app. The official export route is the dashboard file-card download action or the open workspace main-menu download action. Export the native `.penpot` file and attach it to this conversation. Direct Penpot MCP is documented, but this ChatGPT mobile workspace currently has no Penpot connector/remote-MCP registration. See [Penpot hosted MCP connection runbook](NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md). No Penpot token has been requested or stored.

## Cross-audit correction — Research Workspace storage

The original Build207 source asset in `ci/build207/ResearchWorkspace.kt` is plaintext SharedPreferences, but it is not the current integrated runtime source by itself. Build231's documented source chain integrates Build228's local Keystore/Tink encryption and adds portable passphrase-encrypted workspace export/import; generic SharedPreferences backup is excluded for the workspace. Do not start a duplicate encryption patch from the old Build207 asset. Any further storage work must inspect the Build231/236 integrated source chain and preserve its migration, backup and restore guarantees.

## Branch and release guardrails

- Keep each workstream on its own branch; no concurrent writers on the same branch.
- No merge to `main`, production GUI implementation, production signing or release publishing without explicit owner approval.
- Free Only remains fail-closed; paid provider use requires explicit owner authorization.
- WorkManager is a wake-up mechanism only; it cannot approve or execute consequential model-generated actions.
- CI debug APK success is not physical-device acceptance.

---

# NOUS Parallel Branch and Pull Request Audit — 2026-12-04

This inventory is a coordination aid. It does not merge, close, rebase, delete or force-push any branch.

## Current feature branches

| Track | Latest observed head | Latest relevant CI evidence | Coordination status |
|---|---|---|---|
| Build206 capability manager | `6c5e91e13c1b8842f2fd10eac66eda17296368bb` | Run #423 succeeded | Preserve as capability workstream; Build223 pipeline also applies the Build206 patch. |
| Build207 research workspace | `698f305bcd7e2430eec8a7fc1ee23bec83c70f95` | Latest commit is documentation-only; inspect branch status doc for its earlier build gate | Preserve; research UI and Build224 job history are separate concerns. |
| Build208 research source intelligence | `d1f61dbb0f52cdd27e0cc8c18c643437a316d250` | Latest commit is documentation-only; inspect branch status doc for its earlier build gate | Preserve; source provenance is relevant to future job audit trails. |
| Build209 OpenRouter tool calling | `c9a37c4e708f9e0df2bc90a4de8cf7d99f3cf732` | Latest commit is documentation-only; protocol patch is applied in Build223 CI | Preserve provider protocol foundation. |
| Build214 OpenRouter chat tool loop | `025360df7d4cec22e55b9bc1ea338426590c8727` | Run #467 succeeded | PR #5 remains open; no merge performed. |
| Build215 tool-loop coordinator | `b552222319dbdb3c0f01306df85812af3b1adbdf` | Run #568 succeeded | Preserve coordinator track. |
| Build216 free-only/security hardening | `dea581bff66f51fecdb369131a4361dac7ce9248` | Run #578 succeeded | Preserve; do not let security hardening block feature delivery. |
| Build217 integrated hardening | `63e75f217b3a736468074f7c9fff3e33d32ea74c` | Run #582 succeeded | Contains later notification approval hardening; preserve as integration reference. |
| Build210 backup/restore reliability | `8f28741b43092d06ec0a73a10cb7ec50fad84d49` | Latest commit is documentation-only | Preserve restore track; Build223 workflow replays its patch sequence. |
| Build212 credential restore round-trip | `73cb6cab373944a1125c8fe2dbac5f43edbca192` | Latest commit is documentation-only | Preserve; Build223 workflow replays its patch sequence. |
| Build223 Agent Task Center | `3aacac03e1a8d9355533424e367bbaeb2f124818` (docs); tested source `b1618fd375d8eb8cff8b4805959ac00f2bab827a` | Run #594 succeeded; 258 tests passed | Verified source snapshot; later status-doc commit only; artifacts archived in Dropbox. |
| Build224 durable jobs | `36c308b0a5976e7a3e95152e333c933c5582b759` (branch head at Build225 fork); tested source `9d8fa21882b1c108d31f38c358adc556c46a6c14` | Run #597 succeeded; 268 tests passed; CodeQL and Android Lint completed; APK SHA recorded in status doc | CI-verified source snapshot; phone acceptance pending. |
| Build225 job-store integrity | `2af1f9f393d1d52be3c74f43257466f8c444c250` (tested source/workflow head) | Run #601 SUCCESS; 268 tests; CodeQL and Android Lint completed; APK SHA in status doc; artifacts archived in Dropbox | CI-verified source snapshot; phone acceptance pending. |
| Quality engineering | `fceaaef2ebbb9b1cf78a1fcfb4388b14d015bfda` | Documentation-only update | Release-only provenance/SBOM research recorded; implementation waits for signed release candidate. |

## Open pull requests

- **PR #5 — Build214 bounded OpenRouter read-only tool loop.** Open, based on Build213. Build223's workflow applies the Build214 patch and later tool-loop hardening, but this PR remains a separate review object. Preserve it for review/history; do not merge or close it automatically.
- **PR #3 — CodeRabbit integration probe.** Documentation-only test PR, explicitly says do not merge.
- **PR #1 — Initial repository documentation/workflow.** Draft PR; historical base and Build178 compiler issue documented. Do not merge into the current build line.

## Coordination rules

1. Never run two chats or workers against the same branch head simultaneously.
2. One active writer per feature branch; parallel work uses separate branches.
3. Before cherry-picking or merging, compare base/head, inspect patch order, replay source patchers from the exact archive, run validators, then CI.
4. Do not merge a stale branch simply because its historical CI passed.
5. The Build223/224 CI chain is the current integrated build line; isolated feature branches remain review and research tracks until explicitly reconciled.
6. Do not close PRs or delete branches without owner approval.
7. Treat documentation-only commits after a tested source head as distinct from the code snapshot that produced an APK.
8. Build226 is planned as a separate OpenRouter endpoint-aware routing branch after Build225 passes all CI gates.


## December 4, 2026 — active branch audit update

| Branch | Base | Scope | Current evidence | Merge state |
|---|---|---|---|---|
| `feature/build236-integrated-security-backup-capability` | Build231 | Integrated security, capability planning and transactional restore | Run #791 in progress; #783 exposed a Robolectric targetSdk mismatch, now pinned to API 35 | Isolated; not merged |
| `feature/build237-openrouter-universal-provider` | Build235 | OpenRouter model/endpoint catalog, free-only provider ordering and BYOK owner confirmation | Run #774 passed 301 tests / 63 suites before BYOK gate; updated gate still requires CI verification | Isolated; not merged |
| `feature/build238-optional-local-runtime` | Build237 | Full/Lite flavor split and LiteRT-LM dependency isolation | Run #793 in progress; #781 exposed a source comment extraction issue, now corrected | Isolated; not merged |

The GUI mockup workstream remains separate and unchanged. Enforce one writer per branch, compare exact base/head SHAs, replay patch order on a fresh verified source archive, and never merge based on CI alone.


## Build236 latest verification — December 4, 2026

`feature/build236-integrated-security-backup-capability` implementation head `d2c767325fe088899b16ff78930a4d83c5ef2a83` passed run #804: 61 suites / 313 tests / zero failures/errors/skips; CodeQL and advisory lint passed; APK/source/diagnostics uploaded. Debug only; physical acceptance pending. This is a CI milestone, not merge authorization.


## December 4, 2026 — latest branch audit

| Build | Branch | Latest code head | CI evidence | Current state |
|---|---|---|---|---|
| 236 | `feature/build236-integrated-security-backup-capability` | `d2c767325fe088899b16ff78930a4d83c5ef2a83` | #804 passed: 61 suites / 313 tests; CodeQL and advisory lint passed | CI-verified; physical restore/Keystore tests pending |
| 237 | `feature/build237-openrouter-universal-provider` | `91f38bb9fdd36eb2cfbbb71324b0fa951b6c15f9` | #808 passed: 64 suites / 306 tests; CodeQL and advisory lint passed | BYOK attestation expires after 15 minutes; workspace state still requires owner restriction/attestation |
| 238 | `feature/build238-optional-local-runtime` | `2b8045d534cdb2c80f0e6a8d4f3a1a3822e5ed18` | #806 passed: Full and Lite each 64 suites / 305 tests; Lite 24,076,432 bytes smaller. #816 revalidates latest BYOK and artifact upload fixes | New full CI in progress; APK artifact upload must be confirmed |
| 239 | `feature/build239-openrouter-quota-intelligence` | `e92953b494ef8de95c9028eff7daffdab0cc2f09` | #814 in progress | New quota manager, 20 RPM guard, account-vs-provider 429 and SSE error handling |

The GUI concept review is documentation-only. Preserve one writer per branch, do not merge, and do not overwrite any parallel branch.


## December 4, 2026 — Build238 passed; Build239 in progress

| Build | Branch | Latest implementation | CI | State |
|---|---|---|---|---|
| 236 | `feature/build236-integrated-security-backup-capability` | `d2c767325fe088899b16ff78930a4d83c5ef2a83` | #804 passed: 61 suites / 313 tests; CodeQL and advisory lint passed | Physical restore/Keystore acceptance pending |
| 237 | `feature/build237-openrouter-universal-provider` | `91f38bb9fdd36eb2cfbbb71324b0fa951b6c15f9` | #808 passed: 64 suites / 306 tests; CodeQL and advisory lint passed | BYOK owner attestation expires in 15 minutes; workspace state remains owner-verified |
| 238 | `feature/build238-optional-local-runtime` | `2457b87035ddaf6332f182e1df2cf7931c5db033` | #816 passed: Full/Lite 64 suites / 307 tests each; CodeQL/lint passed; APKs uploaded | Device acceptance pending |
| 239 | `feature/build239-openrouter-quota-intelligence` | `0250bab139e0b6dc651090bb9a140fb38fd93709` | #827 in progress; patcher/validator passed | Android build/test pending |

No branches are merged. GUI remains documentation-only; see `docs/NOUS_GUI_CONCEPT_REVIEW_2026-12-04.md`.

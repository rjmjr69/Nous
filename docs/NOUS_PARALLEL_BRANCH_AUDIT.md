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
| Build224 durable jobs | `84bc7047313f5be41877ab2d5cd80c7b77536717` (latest docs); tested source/workflow `ed2ebda2b53f5c64edc81866380a5686c57842e1` | Run #595 in progress; Build224 patch and validator steps passed | Active implementation track; post-run commits are documentation-only. |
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

# NOUS branch inventory — December 11, 2026

## Main
- `main`: Build305 / 1.10.292 / versionCode 305.
- Current SHA: `3a0ebf814a9b633072a39132e47e5adbdfaa4eda`.
- Merged PRs: #46, #47, #49, #50, #52 and #54.
- PR #56 is documentation-only; no feature source is imported into main.

## Cumulative agent/security chain
| PR | Build | Branch | Base | Status |
|---:|---:|---|---|---|
| #69 | 318 | `integration/build318-mainline-owner-outcome-review` | main | PR CI #2116 passed |
| #70 | 319 | `security/build319-owner-provenance-acknowledgement` | #69 | PR CI #2171 passed |
| #72 | 320 | `privacy/build320-openrouter-strict-request-policy-v3` | #70 | Code-bearing PR CI #2173 passed |
| #74 | 321 | `security/build321-android-process-death-recovery-test` | #72 | Android PR #2361 and host #67 in progress; no process-death pass |

Build321 current head: `1a662420f018fdfd12a51fd0dfbfe47dac34f16d`. Host #61 is a false positive and must not be counted: no first result file, no PID/replay assertion, child failure masked by tee. Require full host report proving new PID, unresolved DISPATCH_STARTED and handler count exactly one.

## GUI and accessibility
| PR | Build | Branch | Base | Status |
|---:|---:|---|---|---|
| #75 | 322 | `ui/build322-task-history-compact-scroll` | #69 | Push #2226 / PR #2227 passed |
| #76 | 323 | `ui/build323-workcenter-adaptive-breakpoints` | #69 | Push #2234 / PR #2235 passed |
| #77 | 324 | `ui/build324-workcenter-accessibility-semantics` | #76 | PR #2254 passed |
| #80 | 327 | `ui/build327-workcenter-config-regression` | #77 | Push #2328 / PR #2329 passed |
| #82 | 329 | `ui/build329-compact-height-owner-attention-priority` | #80 | Corrected current head push #2355 / PR #2356 passed |

#75 and #76 are siblings. #77 is stacked on #76; #80 on #77; #82 on #80. Do not merge siblings independently without cumulative integration.

## Provider and privacy candidates
| PR | Build | Branch | Base | Status |
|---:|---:|---|---|---|
| #78 | 325 | `feature/build325-openrouter-cache-aware-fastest` | #72 | Push #2278 / PR #2279 / rerun #2291 passed |
| #79 | 326 | `security/build326-pollinations-secret-redaction` | #72 | PR #2264 passed |

Build325 uses soft `preferred_max_latency.p90=3.0`, emits no explicit sort/order, and retains the verified Free Only allowlist, zero-price caps and strict privacy. No live latency/cache improvement is claimed. Build326 redacts Pollinations `sk_` credentials and sanitizes provider-controlled errors/headers; no secret was requested or exposed.

## Journal integrity and Penpot
| PR | Build | Branch | Base | Status |
|---:|---:|---|---|---|
| #81 | 328 | `security/build328-agent-journal-corruption-fail-closed` | #74 | Push #2332 / PR #2333 passed |
| #83 | 330 | `feature/build330-penpot-pin-consistency` | main | PR #2359 passed on current head; push #2358 remains in progress on earlier code commit |

Build328 treats empty existing bytes, ciphertext/decryption failure, malformed payload, unsupported schema and oversized journal as CorruptionException. It retains corrupted bytes and does not replace the journal with an empty snapshot. Build330 aligns the native manifest URL pin and readiness checker and clarifies OAuth-first setup.

## Historical/intermediate PRs #55–68
- #55 Build306 standalone dispatch idempotency integration: push #1958 / PR #1959 passed; superseded by cumulative #69.
- #57 Build307 Tasks shortcut; #58 Build308 owner outcome queue; #59 Build309 provenance summaries; #60 Build310 restart/cancellation tests; #61 Build311 provenance overflow; #62 Build312 lineage overflow; #63 Build313 Tasks scrolling; #64 Build314 privacy request wiring; #65 Build315 provenance acknowledgement; #66 Build316 clean-mainline dispatch port; #68 Build317 shortcut port.
- These are traceable history/intermediate branches represented in later cumulative candidates. Do not merge independently or close blindly; compare unique diffs and ancestry first.

## Backup/restore candidate
| PR | Build | Branch | Base | Status |
|---:|---:|---|---|---|
| #84 | 331 | `security/build331-authenticated-backup-manifest-consistency` | #83 | Push #2375 and PR #2376 both in progress; base refresh #2378 in progress |

Build331 checks that the authenticated V4 payload manifest identifies NOUS and FULL_SYSTEM_BACKUP consistently with the authenticated envelope; V2/V3 imports remain unchanged. See `NOUS_BUILD331_STATUS_2026-12-11.md`.

## Documentation and integration
- #56 `docs/2026-12-07-mainline-docs-sync` is documentation-only, based directly on main. This continuation updates it through Build330 and the December 11 CI state.
- Keep all feature PRs draft/open. No feature merge, release signing, distribution or physical-device acceptance is authorized.

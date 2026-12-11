# Build322 status — December 10, 2026

- PR #75: https://github.com/rjmjr69/Nous/pull/75
- Branch: `ui/build322-task-history-compact-scroll`
- Base: Build318 PR #69
- Version: 1.10.309 / code322
- Change: makes the Tasks history fully reachable on compact phones with scroll-to-index support and a bounded list.
- Validation: exact-head push #2226 and PR #2227 passed on code-bearing commit `bdae1edd6b52ea8fb295e51a4011d7de55b8822b`. Later docs-only PR run #2244 was cancelled; this is not a source failure.
- Device gate: test 320/360/393dp, keyboard, large fonts and TalkBack on the owner phone.
- Draft only; no merge, signing or distribution.

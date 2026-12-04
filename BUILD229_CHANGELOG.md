# Build229 Changelog — Trusted Intent and Observation Boundary

**NOUS 1.10.183 / versionCode 229**

- Added host-created task intent lock bound to original user request, task ID and owner session.
- Replaced planner-generated task IDs with host-generated UUIDs in the orchestrator.
- Blocked plan-goal drift before tool execution.
- Passed the latest user-authored chat turn into the OpenRouter tool execution runtime.
- Suppressed tool availability when no bounded original user intent exists.
- Added metadata-only observation envelopes with content hashes, source classification and parent lineage.
- Prevented model summaries from upgrading untrusted source material.
- Captured verified external tool output provenance.
- Added a static production-source audit against general-purpose shell/process execution.
- Added negative tests for intent drift, owner/session binding and observation trust.

**CI:** Run #653 pending; previous #639 compile failure was corrected in the patcher. Not yet verified.


## Verification update — December 4, 2026

- GitHub Actions run #653 passed all source validation, Kotlin/Android build, unit-test, CodeQL and Android Lint gates; APK, source and diagnostics artifacts uploaded.
- APK SHA-256: `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171` (approximately 44 MiB).
- Not device-tested, release-signed or released.
- Next: Build230 permission necessity, Build231 trajectory verification, Build232 multi-turn/UI-observation adversarial tests.
- Adaptive GUI research and mockups are design-only; see `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md`.


## CI verification — run #653
NOUS 1.10.183 / versionCode 229 passed the full GitHub Actions workflow on source commit `4be88ec80b7252f6d22fdc74451a468852c90ae3`. The APK build, unit-test task, CodeQL analysis, Android Lint and artifact uploads succeeded. APK size 46,110,710 bytes; SHA-256 `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`. APK artifact 15810718164; diagnostics/JUnit 15810552033; patched source 15810437118. Device acceptance remains pending.

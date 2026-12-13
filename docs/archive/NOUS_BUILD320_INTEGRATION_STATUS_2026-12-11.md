# NOUS Build320 status — December 11, 2026

## Mainline result
- PR #85 merged to main.
- Merge commit: dc98a7a182404c6881b7bb6b65135041c8b17fd0.
- Build version: 1.10.307 / versionCode 320.
- Backup before first integration: archive/main-pre-integration-2026-12-11 → 3a0ebf814a9b633072a39132e47e5adbdfaa4eda.

## Integrated
- Build318: durable dispatch enforcement, Tasks shortcut and owner-only outcome review.
- Build319: exact authorization-envelope-bound provenance acknowledgement; UNKNOWN and SECRET remain blocked.
- Build320: actual OpenRouter request payload applies owner-controlled zdr=true and data_collection=deny after routing configuration assembly.

## Validation
- PR #85 exact-head CI #2403 passed Full/Lite tests, Android Lint, Full/Lite APK assembly, source archive, diagnostics and report uploads.
- Artifacts: https://github.com/rjmjr69/Nous/actions/runs/48755251436
- Source archive artifact digest: sha256:6b56ff4480eb97ff03f8c2bf6d5dd0b7f4078bbbdc55451c316f6337e5480958
- Full/Lite debug APK artifact: 62,820,009 bytes compressed artifact bundle; individual APK sizes and hashes are in the uploaded metadata artifact.

## Next
- PR #74 Build321 host force-stop/restart/no-replay proof: push #79 and PR #80 in progress; Android PR #2407 in progress.
- PR #86 Build325/326 integration: exact-head PR CI #2409 in progress.
- Then integrate GUI, journal-integrity and Penpot branches in numerical build order.

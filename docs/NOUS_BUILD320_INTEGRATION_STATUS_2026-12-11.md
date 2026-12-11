# NOUS Build320 mainline integration — December 11, 2026

## Mainline and backup
- Pre-integration main backup: archive/main-pre-integration-2026-12-11
- Backup target: 3a0ebf814a9b633072a39132e47e5adbdfaa4eda
- Build318 main commit after PR #69: d4078d1c4e0ed1a1fff30b157fc644cc43d51670

## Integration candidate
- PR: https://github.com/rjmjr69/Nous/pull/85
- Branch: integration/build320-mainline-privacy-port
- Code-bearing commit: 3d68a6abf24ecf89d6118f372d651aae4189b7ce
- Documentation-only follow-up commits: 838a1f58344c2f0b031942eb7f6ce8f0955de764, 73ea2e63ca49b8ea696c7ffdb8aaf3edaf537fed, b19d6d757974bd3998cc1fabeb658721d2936cc5, 2faa2fa5b58d0e0277b49f3e40cb60c6d6a9e9c2
- Version: 1.10.307 / versionCode 320

## Included
- Build318: durable agent dispatch enforcement, Tasks → Work Center shortcut, owner-only unresolved outcome review.
- Build319: exact authorization-envelope-bound provenance acknowledgement; UNKNOWN origin/sensitivity and SECRET remain hard blocks.
- Build320: owner-enabled OpenRouter request body includes zdr=true and data_collection=deny after routing config assembly, preserving allowlists, zero-price caps, require_parameters and latency preference.
- Integration commit has current main as first parent and validated cumulative Build320 candidate as second parent. The resulting tree hash matches the candidate tree; Build318 source content is preserved.

## Validation
- Build318 exact-head PR CI #2116 passed Full/Lite tests, Android Lint, Full/Lite APK assembly and artifact uploads.
- Build319 exact-head PR CI #2171 passed.
- Build320 code-bearing exact-head PR CI #2173 passed; subsequent documentation-only run #2175 was cancelled and is not counted as a pass.
- Fresh clean-mainline code-bearing PR CI #2400 is in progress on 3d68a6abf24ecf89d6118f372d651aae4189b7ce. The follow-up commits listed above are documentation-only. No merge until exact-head code CI succeeds.

## Parallel branches
- Build321 process-death host test: host push #72 and host PR #73 in progress; standard Android PR #2393 passed. No process-death pass claimed.
- Build322–329 GUI/provider/security branches remain sequenced for mainline integration.
- Build330/331 Penpot and authenticated backup-manifest branches passed exact-head CI #2358/#2359, #2375/#2376 and Build330 refresh #2378; integration follows Builds321–329.

## Safety and release
No new paid route, permission, external-write capability, automatic retry, auto-resume, release signing or distribution. Device acceptance remains owner-gated.

# NOUS Build280/281 artifact verification — December 6, 2026

**Verification method:** Downloaded the exact GitHub Actions artifact ZIPs, recomputed each ZIP SHA-256, inspected ZIP contents, extracted the embedded Full/Lite APKs in memory, compared APK hashes with the workflow diagnostics manifest, inspected source archive manifests and Gradle version identity, and parsed JUnit XML totals.

## Build280 — workflow run #1191

- Run: https://github.com/rjmjr69/Nous/actions/runs/47609719127
- Branch: `migration/build280-source-tree-ci`
- PR head at run: `0a91da05fc82713f584e7f300a48f300a17e436e`
- GitHub PR workflow merge ref: `7/merge`, commit `9598810221d55beecf29a34cefcbd7f8a737e599`
- Source manifest: Build 277 / versionName `1.10.231`, 400 source archive entries.
- Result: Full/Lite unit tests, Lint and APK assembly passed.
- JUnit totals parsed from diagnostics: Full 1,006 tests, Lite 503 tests; zero failures, errors or skipped tests.

| Artifact | ZIP bytes | ZIP SHA-256 |
|---|---:|---|
| Full/Lite APKs | 61,926,061 | `b0ee8b7bf39feaebf07e17b1c861d894c89a498e0305d7b02792c5527c1c38a3` |
| Diagnostics | 500,311 | `82097849aaa230b47fca99dd964b0ca4f17b59c9cbbc16a5bd5cfc4eb744a950` |
| Source archive | 2,010,201 | `be0c92111fa464ecef44a62ccf964ab1f6284a6a0affb9410b03ca8cb4b33bdb` |

Embedded APK hashes verified against `diagnostics/apk-metadata.txt`:

- Full `NOUS-v1.10.231-full-debug.apk`: 48,939,084 bytes; SHA-256 `07b44204cc3b2f4a027d5399a920c4957fce4ffe185b61f57e8f4ebcc15b96f5`.
- Lite `NOUS-v1.10.231-lite-debug.apk`: 26,125,198 bytes; SHA-256 `8a82302b881d4551752746a0b612eeca18ceed186d23bf0b132e26d93af57b64`.
- Inner committed-source ZIP: 2,118,948 bytes; SHA-256 `810d1deb96c893b82bfa8f6333f46969c2560788c215d5b37b49c9418038a84f`; matches its included .sha256 file.

**Scope:** This run validates the PR merge ref at the time of run #1191, not the current later PR #7 head.

## Build281 — workflow run #1195

- Run: https://github.com/rjmjr69/Nous/actions/runs/47610408618
- Branch: `feature/build281-pollinations-quest-only-image-fallback`
- Source commit: `fc24e6a42710eb71e918492b2b613fe09fdb45c0`
- Source manifest: Build 281 / versionName `1.10.235`, 404 source archive entries.
- Result: Full/Lite unit tests, Lint and APK assembly passed.
- JUnit totals parsed from diagnostics: Full 1,032 tests, Lite 516 tests; zero failures, errors or skipped tests.

| Artifact | ZIP bytes | ZIP SHA-256 |
|---|---:|---|
| Full/Lite APKs | 61,960,095 | `dc4f918643ce081611cb92e3610f4d061c899a89098beaa52aa3e237cd8d7870` |
| Diagnostics | 509,520 | `0669cf3e244554531028f427e700d5e67a4d001435c037a534d4e2a3cdacc9f` |
| Source archive | 2,038,773 | `bfec09318d7103abf8d1bd948f6d00186b0d35d464ee790aa3fa4af4962caef9` |

Embedded APK hashes verified against `diagnostics/apk-metadata.txt`:

- Full `NOUS-v1.10.235-full-debug.apk`: 48,955,468 bytes; SHA-256 `abf9337cee2d1c079bd3ebd68b33000565608cf0b8d48691ffebf9afb7f44b67`.
- Lite `NOUS-v1.10.235-lite-debug.apk`: 26,141,582 bytes; SHA-256 `acfb86916adde439c4472e50b3cd54e4426cf281f882b0de1b678f05cb82f85b`.
- Inner committed-source ZIP: 2,148,587 bytes; SHA-256 `eead7615f9b131f916249378385b0302cebbb7d957abdc20f782cbec515439c0`; matches its included .sha256 file.

## Dropbox status and retention

- GitHub artifact ZIP hashes were recomputed locally and exactly matched the GitHub artifact digests.
- APK hashes exactly matched the diagnostics metadata.
- Source archive internal SHA-256 values exactly matched the included source archive checksum files.
- Dropbox `/NOUS/Builds/APK`, `/NOUS/Builds/Diagnostics`, `/NOUS/Builds/Source` and `/NOUS/Builds/Source-Archives` were inspected. Build280 #1191 and Build281 #1195 artifacts were not present in the checked folders at verification time.
- GitHub artifact retention expires 2027-01-05. Dropbox backup remains a separate outstanding task.
- These are debug APKs, not production-signed release packages. CI success is not physical-device acceptance.


## Build284 and Build285 artifact verification — December 6, 2026

Both integrated feature builds completed Full/Lite tests, Lint and debug APK assembly. Artifact ZIPs were downloaded independently; outer ZIP sizes/SHA-256 digests match GitHub artifact metadata. APK SHA-256 values match the diagnostics manifest. Inner source archive SHA-256 values match their embedded `.sha256` files.

### Build284 — Model Manager capability cards
- Branch: `feature/build284-model-manager-capability-cards`; commit: `ae1be2f83663a44844ebeb93151fc549c567de44`; versionCode 284 / versionName `1.10.247`.
- Run: https://github.com/rjmjr69/Nous/actions/runs/47616583612
- Tests: Full 521, Lite 521; total 1,042; failures/errors/skips 0. Lint and APK assembly passed.
- Source manifest: 130 source files. Inner source ZIP: 2,153,118 bytes; SHA-256 `6ce7454b9ec2fc07768ac48321584c3e276f77caeb47545ff234cab81ec4b231`.
- APKs: Full 48,971,852 bytes, SHA-256 `e84927e73d1ed7cad5324b5c2b6bf702e847f2e30ba3efa0b278719adf56cfe3`; Lite 26,157,966 bytes, SHA-256 `7f58fed4599b706ee45082b980a5bdf95300fb667a275eedf4062da3e21c4f8e`.
- Outer artifact ZIPs: diagnostics 514,552 bytes / `3b9183333634a12679e342b27da9e1b5f980a01a5e4555f646979d4a3b9022be`; APKs 61,981,563 bytes / `838070a43ea687bf0a11a5f2be738ad9737dd01864e1a6bf43428ed37318bf0a`; source 2,042,676 bytes / `bd68ac35a458b2623efe82c9bd2bd7994f928a7bb9ce3100ab724922739f789d`.

### Build285 — integrated Signal Loom + Model Manager
- Branch: `feature/build285-integrated-navigation-model-manager`; commit: `cb3e5e91cf02b35d91bea0a067af2f13474baa7f`; versionCode 285 / versionName `1.10.251`.
- Run: https://github.com/rjmjr69/Nous/actions/runs/47616896054
- Tests: Full 525, Lite 525; total 1,050; failures/errors/skips 0. Lint and APK assembly passed.
- Integrated Build282 compact navigation with Build283 model catalog intelligence and Build284 capability cards. Explore and History remain available in More and adaptive rail/drawer navigation.
- Source manifest: 131 source files. Inner source ZIP: 2,154,477 bytes; SHA-256 `3e7a433a0950298eb71d8ecccc0b6049b2babf06089f43964de356f5d9463f9c`.
- APKs: Full 48,971,852 bytes, SHA-256 `2a580920543e3fd5c19023f5be83a788f0af7dfc4c7ed70860fb9f51fd5e7de9`; Lite 26,157,966 bytes, SHA-256 `a38142900827295a7a6632830dd805cfa8f7928af3f90de624f65753882e900b`.
- Outer artifact ZIPs: diagnostics 518,259 bytes / `11ab28b74b49ede52f00ec1b7d7d52b2b13698f616e82b54100e2c415f9d7a5d`; APKs 61,995,423 bytes / `197030948ef2329ba3fd35b39dd2b7d02fb752a84cb41275b9a98f8fc9f6813f`; source 2,043,622 bytes / `d8688601a32eff9506985ff740d9580cd13f2609d471e3581bd473ed3397c084`.

**Release status:** These are debug APKs, not production-signed release APKs. Physical-device acceptance is still outstanding. Build284 and Build285 are separate branches; Build285 is the integrated build. Dropbox archival of these newly verified artifact ZIPs is still outstanding.


## PR #7 source-migration and security validation — December 6
- Exact reviewed branch head: `816849febfe31b101183c41a4ddd16f933448c15`; PR #7 remains draft/unmerged. CI run #1270 passed: https://github.com/rjmjr69/Nous/actions/runs/47618199969.
- Full tests: 523 passed; Lite tests: 523 passed; total 1,046; failures/errors/skips 0. Android Lint and Full/Lite debug APK assembly passed.
- Artifact ZIPs independently downloaded and verified against GitHub digests: diagnostics 576,728 bytes / SHA-256 `24308cd352887625e2add6405a939416e1164ee9efe87e420358d39da59b874d`; APKs 61,956,895 bytes / `0cf8de0ba382b53d2cd999ce3c2026bc3178a47ecc2d894d5b911acb3fdcd699`; source 2,024,840 bytes / `35cac11e65bd3241e0127f5157e30fa18212d3690f71615ce9fecd58a3a58f94`.
- Full APK `NOUS-v1.10.231-full-debug.apk`: 48,955,468 bytes, SHA-256 `8f49dfbac84527420a4f5440d4acb6b20cfdf043e7e04095f0843c84e9bddc5c`; Lite: 26,141,582 bytes, SHA-256 `9ba861b29e370327a5fcfc6c708466c4f5290b07917cd2a10da4cb0a29069767`. Inner source archive 2,133,995 bytes; SHA-256 `7a27e8242cfa75160da47987351eff8e0032f28ce0cb04d61f0fd437ac915443`, matching its embedded checksum. This migrated source manifest is Build277 / versionName `1.10.231`.
- Additional review fixes in this validated head: process-wide AgentJobStore transaction locking with concurrent-instance regression; checkpoint retention now preserves the submitted checkpoint and evicts history to fit the UTF-8 payload limit; task deadline is enforced before result verification; approval grant expiry is capped at its authorization envelope; declared action targets/destinations must be valid strings; blocked tools cannot resolve through ready siblings; read-only tools cannot declare approval-gated destinations; scheduler failures preserve saved inbox requests and do not block cancellation; public source preview requires HTTPS.
- Next: reconcile main's documentation commits into PR #7, obtain a fresh CodeRabbit review on the exact merged head, run CI again, inspect remaining findings. PR #7 is not merged.

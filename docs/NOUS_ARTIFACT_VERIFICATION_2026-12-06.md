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

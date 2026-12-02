# NOUS Research Source Intelligence — Build208 design

**Target:** NOUS 1.10.162 / versionCode 208  
**Branch:** `feature/build208-research-source-intelligence`  
**Status:** CI verified on run #426; device acceptance pending.

## Purpose

Turn Build207's saved source records into owner-invoked, bounded evidence captures while preserving the distinction between retrieval and factual verification.

## Existing code reused

- `WebSearchHelper.htmlToReadableText` for HTML cleanup and readable excerpt extraction.
- Existing OkHttp and Kotlin coroutines dependencies; no new runtime library.
- Existing ResearchWorkspace SharedPreferences/JSON store and encrypted System Backup preference allowlist.
- `DocumentExtractor` remains the route for owner-selected PDF/DOCX/XLSX and other supported local files; it is not duplicated by the URL fetcher.

## Capture fields

Requested URL, final URL after redirects, page title, retrieval timestamp, excerpt (maximum 1,800 characters), SHA-256 of that excerpt, and retrieval state (NOT_FETCHED/SUCCEEDED/FAILED). Owner review state remains UNREVIEWED/REVIEWED/CONFLICTED/OUTDATED and is never upgraded by retrieval.

## Network and resource boundaries

- Fetch only after the owner taps Fetch preview; no background polling or automatic crawling.
- 8-second connection timeout and 12-second read timeout.
- Automatic redirects disabled; manually follow at most four hops and validate each next target.
- Require HTTP/HTTPS, reject embedded credentials and nonstandard ports.
- Resolve host addresses and reject local, private, loopback, link-local, multicast, shared-address and local-domain destinations.
- Accept text-like content only; cap response bodies at 1 MiB and excerpt text at 1,800 characters.
- Failed or unsupported retrieval leaves the source unverified and records failure state.

## Persistence migration

Schema version advances from 1 to 2. Build207 records decode with null retrieval timestamp, empty final URL/title/excerpt/hash and NOT_FETCHED state. The existing backup preference allowlist remains the backup path.

## Tests and verification

Tests cover local/private destination rejection, unsupported schemes/ports/credentials, enriched metadata persistence and Build207 schema-v1 migration. Patcher syntax and two-pass idempotency passed against a clean Build207 source archive. Local Gradle distribution download was blocked by unavailable DNS/network to services.gradle.org; GitHub Actions is the authoritative next compile/test/APK gate. No Build208 APK is claimed until CI succeeds.

## Explicit non-goals

No automatic fact verification, source ranking claims, arbitrary code execution, module installation, paid provider requirement, background crawler or autonomous browser session. A retrieved excerpt is source material for owner review, not proof that the source is trustworthy or its claims are correct.


## Build208 verification result

**Status:** CI verified, device acceptance pending. Run #426 passed Gradle build and unit tests: 42 suites / 175 tests, zero failures/errors/skips. APK 45,963,338 bytes (43.83 MiB); SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. Development signing certificate matches Build205–207.

The JUnit suite covers local/private target rejection, unsupported schemes/ports/credentials, enriched evidence persistence and Build207 schema-v1 migration. No live network-fetch integration test or physical-device test is claimed. Owner should verify Fetch preview against a public page, offline failure handling, restart persistence and backup/restore.

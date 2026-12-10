> **Current NOUS checkpoint — December 10, 2026:** Main remains Build305 / version 1.10.292 / code 305. Merged: #46, #47, #49, #50, #52, #54. Build306 PR #55 passed exact-head push #1958 / PR #1959. Build307 PR #57 passed #1961 / #1962. Build308 PR #58 push #1978 passed; PR #1979 is running. Build309 PR #59 push #1982 and PR #1983 are running. Docs PR #56 previously passed #1960; this refresh requires revalidation. All feature PRs remain draft/open; no merge, release signing or distribution is authorized. Physical-device owner/guest, lock, accessibility and Pollinations image acceptance remain outstanding.
>
> **Current live documents:** [Build status](NOUS_CURRENT_STATUS_2026-12-10.md) · [Build milestones](NOUS_BUILD_MILESTONES_2026-12-10.md) · [Build309 provenance research](NOUS_BUILD309_PROVENANCE_RESEARCH_2026-12-10.md).

> **NOUS mainline checkpoint — December 7, 2026:** Merged PRs #46 (Build303 integration), #47 (OpenRouter Fastest routing), #49 (actual provider attribution), #50 (credential-safe Pollinations HTTP), #52 (Build304 owner privacy/verified-step checkpoint) and #54 (Build305 encrypted idempotency journal). Main is version 1.10.292 / code 305. Draft PR #55 adds Build306 registry-level dispatch enforcement at version 1.10.293 / code 306. Initial CI #1951/#1952 found a Kotlin async scope compile issue; corrected in 4b9ef813a857f82d60941af5f926b86060719c03. Fresh exact-head push #1953 and PR #1954 are running. Docs PR #48 prior exact-head CI #1950 passed; this final status refresh requires new CI. No at-most-once remote guarantee, automatic retries, release signing, distribution or physical-device acceptance is claimed.

> **Combined validation checkpoint — December 6, 2026, 9:48 PM EST:** PR #52 combined Build304 head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0` includes Work Center owner-session privacy plus verified-step agent checkpoint hardening. Push #1861 and PR #1862 are in progress; earlier #1779/#1780 validated the Work Center-only head. Standalone PR #53 passed #1828/#1829; its code is ported into #52 and #53 will close as included after #52 passes.
> PR #50 safe image-error diagnostics latest head `4853a56ac5d9a6fc51a4b0340864291767dfbe87` is under PR CI #1874; prior #1813 passed redirect and prompt-path tests only. PR #47 routing precedence correction head `08dad6762df5a1cca85be49ff0385a28a809c04b` is under PR CI #1885; prior #1725 passed before the correction. PR #46 #1776 and PR #49 #1731 passed. Main remains Build285; no merge or release signing.

---

> **Combined validation checkpoint — December 6, 2026, 9:44 PM EST:** PR #52 combined Build304 head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0` includes Work Center owner-session privacy plus verified-step agent checkpoint hardening. Push #1861 and PR #1862 are in progress; previous #1779/#1780 validated the Work Center-only head and are not final combined validation. Standalone PR #53 passed #1828/#1829; its code is ported into #52 and #53 will close as included after #52 passes.
> PR #50 added safe image-error diagnostics; latest head `4853a56ac5d9a6fc51a4b0340864291767dfbe87` is under PR CI #1874. Earlier #1813 passed redirect and prompt-path tests but does not validate the new diagnostic test. PR #46 #1776, PR #47 #1725 and PR #49 #1731 passed. Main remains Build285; no merge or release signing.

---

> **Combined Build304 validation — December 6, 2026, 9:42 PM EST:** PR #52 now includes both Work Center owner-session privacy and PR #53's verified-step checkpoint fix. Combined head `6f99fbe6f4f51a60aec7228a58025d062ca3a9a0`, 8 ahead / 0 behind PR #46, Build 1.10.291 / code304. Exact-head push run #1861 is in progress. Earlier #1779/#1780 validated the Work Center-only head, not this combined head. Standalone PR #53 passed #1828/#1829; it remains open until the combined Build304 run passes, then it can be closed as included in #52.
> PR #46 current head passed #1776; PR #50 current head passed #1813; PR #47 #1725 and PR #49 #1731 passed. Main remains Build285; no feature merge or release signing.

---

> **Final CI checkpoint — December 6, 2026, 9:36 PM EST:** PR #53 final head `534e2cdb1995fbe2f345d11779b980c1e0b7bc1a` passed both push #1828 and PR #1829. The verified-step checkpoint regression now passes; Full/Lite tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive, diagnostics and artifacts succeeded. It is Build303 (1.10.290 / code303), stacked on PR #46—not Build304.
> PR #52 Build304 passed both #1779/#1780; PR #50 passed PR #1813; PR #46 passed #1776. Main remains Build285; no feature merge or release signing. All active PRs remain draft.

---

> **Agent checkpoint implementation — December 6, 2026, 9:24 PM EST:** PR #53 now includes the implementation after its test-first regression exposed the gap. Exact head `534e2cdb1995fbe2f345d11779b980c1e0b7bc1a` records verified step IDs immediately after independent verification and before the next step dispatch. Test-only run #1821 failed as expected (604 Full tests, one failure); final-head push #1828 and PR #1829 are in progress. Do not mark fixed until both pass. Recovery remains review-only; durable idempotency remains required before external writes or autonomous retries.
> PR #52 Build304 passed #1779/#1780; PR #46 passed #1776. PR #50 current head has HTTP redirect and image path-encoding tests; PR run #1813 passed. Main remains Build285; no merge or release signing.

---

> **Agent execution checkpoint — December 6, 2026, 9:22 PM EST:** PR #53 is a new test-first security workstream, branch `security/agent-verified-step-progress-checkpoint`, stacked on PR #46 v3. It adds a regression test requiring the encrypted checkpoint to record each verified step before the next step starts. Exact-head push run #1821 is in progress; implementation has not yet been added, so the gap is not fixed. See `docs/NOUS_AGENT_PROGRESS_CHECKPOINT_REVIEW_2026-12-06.md` and the updated Agent Execution Design. Recovery remains owner-review-only with no automatic resume. Durable idempotency for non-idempotent actions remains a prerequisite before external writes or autonomous retries.
> PR #52 Build304 passed both exact-head runs #1779/#1780; PR #46 current head passed #1776. PR #50 current head includes HTTP redirect and image path-encoding tests; exact-head run #1813 is in progress. Main remains Build285; no merge or release signing.

---

> **PR #46 current head:** `cd281ce1923e9dec46abe01514592a742b4f985b`. This follow-up adds the pull-request workflow filter needed to validate stacked Build304 work; exact-head PR run #1776 passed on the exact current head. Earlier source head `451c5864c60984330c3cf6781daaeeef58032ddc` passed push/PR runs #1726/#1727, but those runs do not validate the updated head.
> **Build304 / PR #52:** cleanly stacked on the latest PR #46 head; version 1.10.291 / versionCode 304. It adds a synchronous Work Center owner-session snapshot gate and tests for guest, locked-owner and unlocked-owner behavior. PR run #1780 and push run #1779 both passed on the exact head. PR #51 is closed/superseded; its run #1774 was cancelled during branch replacement.
> **Independent hardening:** PR #47 Fastest routing run #1725, PR #49 selected-provider attribution run #1731 and PR #50 credential-safe HTTP client run #1732 passed their exact-head PR workflows. PR #48 docs workflow #1773 passed its prior head; this follow-up is documentation-only and does not claim a new Android build.
> **Superseded:** PR #44 v2 is stale; PR #45 GUI-only work is included in #46; PR #29 is unsafe and replaced by #50. Keep all active PRs draft/open until review. No release signing, paid-provider authorization or merge approval has occurred.
> **Owner/device gates:** Work Center/GUI acceptance, real OpenRouter provider metadata, actual Pollinations image bytes/MIME/model on phone, backup/restore and guest-to-owner transitions still require physical-device testing. CI is not device acceptance.
> **Invariants:** Free Only default; no automatic paid providers/fallbacks/purchases; exact-action owner approval; owner/guest isolation; no model self-authorization; no unapproved permissions/background execution; truthful provider/model/cost attribution; accurate ZDR caveats; endpoint health remains informational; response-only zoom.

---

> **PR #46 current head:** `cd281ce1923e9dec46abe01514592a742b4f985b`. This follow-up adds the pull-request workflow filter needed to validate stacked Build304 work; exact-head PR run #1776 passed on the exact current head. Earlier source head `451c5864c60984330c3cf6781daaeeef58032ddc` passed push/PR runs #1726/#1727, but those runs do not validate the updated head.
> **Build304 / PR #52:** cleanly stacked on the latest PR #46 head; version 1.10.291 / versionCode 304. It adds a synchronous Work Center owner-session snapshot gate and tests for guest, locked-owner and unlocked-owner behavior. PR run #1780 and push run #1779 both passed on the exact head. PR #51 is closed/superseded; its run #1774 was cancelled during branch replacement.
> **Independent hardening:** PR #47 Fastest routing run #1725, PR #49 selected-provider attribution run #1731 and PR #50 credential-safe HTTP client run #1732 passed their exact-head PR workflows. PR #48 docs workflow #1773 passed its prior head; this follow-up is documentation-only and does not claim a new Android build.
> **Superseded:** PR #44 v2 is stale; PR #45 GUI-only work is included in #46; PR #29 is unsafe and replaced by #50. Keep all active PRs draft/open until review. No release signing, paid-provider authorization or merge approval has occurred.
> **Owner/device gates:** Work Center/GUI acceptance, real OpenRouter provider metadata, actual Pollinations image bytes/MIME/model on phone, backup/restore and guest-to-owner transitions still require physical-device testing. CI is not device acceptance.
> **Invariants:** Free Only default; no automatic paid providers/fallbacks/purchases; exact-action owner approval; owner/guest isolation; no model self-authorization; no unapproved permissions/background execution; truthful provider/model/cost attribution; accurate ZDR caveats; endpoint health remains informational; response-only zoom.

---

> **Current NOUS checkpoint — December 6, 2026:** Main remains Build285 / versionCode 285; Build303 and Build302 feature heads passed both exact-head push/PR CI (602 and 598 Full/Lite tests per variant respectively), and Build301 passed both (596 each). PR #46 v3 is 28 ahead / 0 behind current main; both push #47728421558 and PR #47728426389 passed tests, Lint, debug APKs, metadata, source archive and diagnostics. It includes the Build296–303 selected port plus Work Center and welcome accessibility improvements.
> **Independent hardening:** PR #47 Fastest-to-latency routing, PR #49 OpenRouter selected-provider metadata, and PR #50 credential-safe no-redirect clients all passed their exact-head PR workflows and uploaded debug/source/diagnostic artifacts. PR #48 synchronizes 19 project documents. All remain draft/open; no merge or release approval is implied.
> **Superseded branches:** PR #44 v2 is 24 ahead / 31 behind and replaced by #46. PR #45 GUI-only work is included in #46. PR #29 is unsafe because a later followRedirects(true) overrides its false setting; PR #50 replaces it.
> **Other gates:** Mainline agent cancellation, owner approvals, encrypted checkpoints and review-only recovery are present; WorkManager is not autonomous execution. Pollinations physical-phone image generation remains unverified. Three current Dropbox Paper docs have been created, populated and re-read; legacy Markdown recovery copies remain unmodified because Paper reports they are unavailable for editing.
> **Invariants:** Free Only default, no automatic paid provider/fallback, exact-action owner approval, owner/guest isolation, no model self-authorization, no unapproved permissions/background execution, truthful provider/model/cost attribution, accurate ZDR caveat, endpoint health informational, response-only zoom.

---

# NOUS 1.10.132 — Build 178 (security and reliability hardening)

- Free-only routing now trusts only explicitly catalogued free models (plus OpenRouter model IDs explicitly ending in `:free`); unknown providers, unknown model IDs, and custom endpoints are blocked in Free-Only mode.
- Custom endpoint URLs reject embedded credentials and fragments; plaintext HTTP is limited to localhost and literal loopback IPs.
- Gemini requests do not follow redirects while carrying the API-key header.
- Audit-log redaction now uses working email/phone/secret patterns and migrates older audit targets when they are read.
- Conversation IDs require canonical UUID syntax; conversation and index writes use temporary files and atomic replacement where supported. Imported conversations with invalid IDs receive fresh local IDs.
- Android platform cloud/device backup is disabled until encrypted app data and the Tink keyset can be restored together safely. Use NOUS's explicit encrypted vault export for portable backups.
- GitHub Actions now runs tests and produces the debug APK without release-signing secrets; signed release builds run only when all four signing secrets are configured.
- Removed the Kotlin metadata-version bypass rather than masking dependency incompatibilities.

**Validation note:** The source archive passed ZIP integrity checks. Gradle tests/build could not run in this environment because `services.gradle.org` could not be resolved. Do not treat this source package as a compiled or device-tested APK.

---

# NOUS 1.9.9 changes (not compiled or device-tested)

- **Fixed Pollinations DNS endpoint:** Switched Pollinations from retired `text.pollinations.ai` to `https://gen.pollinations.ai/v1/chat/completions` so default requests no longer fail with `Unable to resolve host "text.pollinations.ai"`.
- **Added Opt-In GitHub App Factory (Explore → GitHub App Factory):** Generates standalone multi-file Android app projects in isolated `apps/<app-slug>/` folders on your own GitHub repo and triggers GitHub Actions (`workflow_dispatch`) to compile full APKs without touching NOUS's own source or setup.

# NOUS 1.9.8 changes (not compiled or device-tested)

- Added **Anthropic Claude** as a provider (API key from console.anthropic.com; paid, so it is used only when Free-Only mode is off or paid use is allowed). Reads photos, PDFs, and text files.
- **Voice and typed calls now really place calls**, after an on-screen "Place this call?" confirmation. If the Phone permission is missing the app asks for it, and falls back to opening the dialer. Texts still open the message composer so you tap Send.
- Removed the unused SEND_SMS permission.
- **Updater hardening:** https-only links, no https-to-http redirects, and SHA-256 verification whenever the release publishes a checksum.
- **Copy whole chat** button in the header, next to Export.
- **Build fixes (from the first CI log):** corrected broken string escapes in the update manager and web-search helper, and an out-of-scope variable in the route builder.
- **Routing wording:** automatic provider failover is now described as "smart routing" (a weighted-cost heuristic, not quantum computing). The qubit tool is labelled a classical on-device simulator.

# NOUS 1.6.1

A native Android AI chat workspace built with Kotlin and Jetpack Compose.

## Changes in 1.6.1

- Fixed: the message box was pushed off-screen on the welcome screen (it now scrolls and leaves room for the composer).
- Fixed: the on-screen keyboard could cover the message box.

## Changes in 1.6.0 (not yet compiled or device-tested)

- Attach PDF, TXT, CSV, or Markdown files (up to 10 MB each, 5 attachments and 14 MB combined per prompt). Gemini only. Files are not kept after the app restarts, so re-attach them to keep asking about them in an old chat.
- Reply actions: copy, read aloud, share, and regenerate the latest reply.
- Custom instructions in Settings, sent with every request.
- Optional Google Search for current information (Gemini), with sources listed under the answer.
- New adaptive launcher icon (with a themed version for Android 13+).
- Fixed a compile error in the composer (a layout row was given two modifiers).
- First unit tests, for the chat store: run with `./gradlew test`.

## Changes in 1.5.0 (not yet compiled or device-tested)

- Multiple saved chats, listed in the History tab with search, rename, delete, and New chat.
- Each chat is stored as its own file in app-private storage; your old single history is moved into the first chat automatically.

## Changes in 1.4.0 (not yet compiled or device-tested)

- Image files are read in bounded chunks and rejected as soon as they pass 50 MB; images over 150 megapixels are rejected before decoding.
- Switching to a provider without image support is caught before the message is sent, so your draft and photos are kept.
- Gemini picks images only from the latest 24 messages, the same window it sends.
- The camera capture address survives the app being recreated while the camera is open.

## Image upload improvements in 1.3.0

- Select multiple images in one picker operation (up to 5 images per prompt).
- Select source images up to 50 MB each.
- Preserve the original file bytes and resolution when the image is already within the 5 MB per-image inline payload budget and uses a supported image MIME type.
- Automatically recompress larger images to JPEG, reducing quality gradually before downscaling only when required.
- Limit the combined compressed image payload to 14 MB per prompt to leave room for request JSON and prompt text.
- Display horizontal thumbnail galleries in the composer and in chat messages.
- Remove individual selected images before sending.
- Capture a full-size photo using the device camera app through Android's secure FileProvider URI flow.
- Save lightweight thumbnails in local chat history; full image payloads are not stored in SharedPreferences and are not resent after app restart.

## AI providers

- Google Gemini is the primary provider and supports multiple image parts in one request.
- OpenAI-compatible chat provider supports text conversations. Image attachments currently require switching to Gemini.
- API keys are stored in app-private SharedPreferences for local development. For a public release, put provider credentials behind an authenticated backend; do not ship a shared secret in the APK.

## Build

Open this directory in Android Studio Panda 3 (2025.3.3 Patch 1) or newer and allow Gradle sync. Use **Build → Build Bundle(s) / APK(s) → Build APK(s)** to create a debug APK.

The project requires Android SDK 35 and JDK 17. The source archive does not include an APK; compile and test on a device/emulator in Android Studio.

## Configuration

Open Settings in the app and enter your own Gemini API key. Gemini API usage may incur charges and is subject to Google's model availability, rate limits, and terms.

## Account Sign-In & Linking (v1.9.7 · Build 43)
- **OpenRouter Direct OAuth PKCE (`aetherai://oauth/callback`)**: Launch browser sign-in (Google/Gmail, GitHub, Discord) via Chrome Custom Tabs and exchange the PKCE authorization code automatically for an encrypted API key.
- **Google / Social SSO Console Launch & Identity Tagging**: One-tap Custom Tabs sign-in portals for Google AI Studio (Gemini), GroqCloud, Cerebras, Mistral, DeepSeek, and OpenAI, plus unified identity tagging (`Google / Gmail`, `GitHub`, `Discord`, `X / Twitter`, `Apple ID`, `Microsoft`, `Email Account`) across all providers.

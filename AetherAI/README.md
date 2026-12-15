> **Current integrated application — 2026-12-15:** Mainline app identity is Build378 / Android 1.10.324 / versionCode 378, built from application source `b3f969c62f8faea92257b52856cb43a7dbda673f` by Android CI run `49412900410`. The live main documentation checkpoint was `83d140504d57fe0328807e49b379a0351e5aaac2` before the current handoff refresh; later commits in this refresh are documentation/governance updates and do not change the verified Build378 app source. Full APK: 49,988,742 bytes, SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`, package `com.aetherai.app`. Lite APK: 28,936,332 bytes, SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`, package `com.aetherai.app.lite`; Lite is below the 28 MiB budget. Exact artifacts and supply-chain evidence are archived in Dropbox under `/NOUS/Builds`. Physical ARM64 owner-device acceptance remains pending.

## Active branch candidates — not integrated

- **PR #200:** credential snapshot/rollback and shared preference read/write durability fence.
- **PR #195:** scheduler/restore, owner-action audit, heartbeat occurrence durability and Run Now approval-scope binding; depends on reconciling the #200 credential fence.
- **PR #199:** bounded HTML/raw-text parser and research excerpt/hash integrity.
- **PR #203:** GUI progressive disclosure; merge conflict and physical-device acceptance remain open.
- **PR #201:** Gradle bootstrap and recovery snapshot collector pagination/attempt binding.
- **PR #202:** closed unmerged as superseded by #201.

No Build379 APK is claimed. Branch-only candidate code is not included in the Build378 APKs above. Re-fetch `main`, exact PR heads and CI before treating this checkpoint as current.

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

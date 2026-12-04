## Follow-on Build234 — Capability Explorer

The integrated Build206 catalog is being carried into `feature/build234-capability-explorer` alongside Build229's trusted intent boundary. Build234 adds an owner-only read-only Explorer inside the existing Explore tab; it cannot install modules, grant permissions, activate paid services or execute tools. CI run #670 / 47272576757 is in progress. See `docs/NOUS_BUILD234_CAPABILITY_EXPLORER_DESIGN.md` on that branch.

---

# NOUS

**A native Android AI assistant built with Kotlin and Jetpack Compose.**

NOUS is the Android application formerly developed under the Aether AI name. This repository currently distributes the Android Studio project as a versioned ZIP archive and uses GitHub Actions to validate the archive, run unit tests, and assemble a debug APK.

> **Development status:** Build 182 (version 1.10.136, versionCode 182) completed successfully in [GitHub Actions run 268](../../actions/runs/46574327076). The debug APK was produced, and all 80 unit tests across 21 test suites passed with zero failures, errors, or skips. The Build 182 source archive is available from the run's artifacts. The repository-root ZIP remains the older Build 178 baseline; CI applies the maintained patch scripts to produce the current build.

## Current project

| Item | Value |
|---|---|
| App name | NOUS |
| Android application ID | `com.aetherai.app` |
| Repository source baseline | `NOUS-v1.10.132-Build178.zip` (Build 178) |
| Latest verified version name | `1.10.136` |
| Latest verified build number | `182` |
| Primary AI provider | Google Gemini |
| Preferred model | Gemini Flash |
| Default provider policy | Free-only; paid providers require explicit user authorization |

The source archive contains the Android Studio project under the `AetherAI/` directory.

## Core product direction

- Gemini-first AI chat with configurable provider/model support.
- Quota-aware handling and fallback when a provider is unavailable or rate-limited.
- Free-only operation by default. **Never route to a paid provider without the user's explicit authorization.**
- Image and attachment handling.
- Persistent conversation and assistant settings.
- Extensible architecture for additional tools and capabilities.

This list describes product direction and configured requirements; it is not a claim that every capability is fully implemented or verified in the current build.

## Get the source

1. Open the [repository](../../).
2. Download `NOUS-v1.10.132-Build178.zip` from the repository root.
3. Extract the archive.
4. Open the extracted `AetherAI` directory in Android Studio.
5. Allow Gradle sync to complete.

Do not rename the archive unless you also provide its exact name to the workflow's `archive_file` input.

## Build and test with GitHub Actions

The **NOUS Android CI** workflow is at [`.github/workflows/build.yml`](.github/workflows/build.yml).

1. Open **Actions → NOUS Android CI**.
2. Select **Run workflow**.
3. Choose the branch containing the source archive.
4. Optionally enter the exact root-level ZIP filename in `archive_file`. Leave it blank when there is exactly one root-level `NOUS-*.zip`.
5. Start the workflow and inspect the run.

The workflow validates the ZIP, extracts the `AetherAI` project, applies the source maintenance patches, sets up Java 21 and Gradle 9.3.1, applies the Kotlin Compose plugin compatibility adjustment in the runner workspace, then runs:

```bash
gradle assembleDebug --no-daemon --console=plain --stacktrace\ngradle testDebugUnitTest --no-daemon --console=plain --stacktrace
```

On success, the debug APK is uploaded as a workflow artifact. Diagnostics and test reports are uploaded even when the build fails. Open the run's **Artifacts** section to retrieve them.

**Important:** A workflow completing successfully proves that the CI build and configured tests passed. It does not replace installation and runtime testing on a physical Android device.

## Local development requirements

Use a current Android Studio installation compatible with the project's Gradle and Android Gradle Plugin versions, JDK 21, and the Android SDK level configured by the project. The workflow's exact Gradle/plugin setup is defined in the CI file; check the project files inside the source archive before changing toolchain versions.

## Development and contribution workflow

- Keep experimental work on a feature or development branch.
- Do not commit API keys, OAuth tokens, keystores, passwords, signing material, or private user data.
- Make focused changes and include tests where practical.
- Run the GitHub Actions workflow before proposing a merge.
- Describe user-visible behavior, files changed, validation performed, and known limitations in pull requests.
- Do not merge unverified build or signing changes into `main`.

See [CONTRIBUTING.md](CONTRIBUTING.md) for the working agreement and [SECURITY.md](SECURITY.md) for reporting security issues.

## Release signing and app updates

Production signing is intentionally a release-preparation task. Before producing an official release, first identify and preserve the signing key used by any previously distributed install. Reusing the correct key is necessary for normal in-place Android updates.

The CI workflow's debug APK is for development/testing and is not a production-signed release. Do not create or rotate release signing credentials casually. The planned GitHub Actions secrets are:

- `SIGNING_KEYSTORE_BASE64`
- `SIGNING_STORE_PASSWORD`
- `SIGNING_KEY_ALIAS`
- `SIGNING_KEY_PASSWORD`

Configure these only during deliberate release preparation, after confirming the correct keystore and securely backing it up. Never put secret values in this repository or in an issue, pull request, or chat message.

## Repository layout

```text
.
├── .github/
│   ├── ISSUE_TEMPLATE/
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── workflows/
│       └── build.yml
├── NOUS-v1.10.132-Build178.zip
├── CONTRIBUTING.md
├── SECURITY.md
└── README.md
```

The Android source currently lives inside the versioned ZIP rather than as a directly browsable root-level Gradle project. The workflow extracts it into a temporary runner directory; it does not modify the committed archive.

## Project principles

1. **User control:** paid AI usage must require explicit consent.
2. **Privacy and security:** credentials must be protected and never committed.
3. **Compatibility:** preserve the application ID and release-signing continuity for upgrades.
4. **Transparency:** distinguish source packaging, CI compilation, APK generation, and device verification.
5. **Reliability:** diagnose failures from CI logs and tests rather than claiming a build works without evidence.

---

**NOUS — Making AI Easy.**

## Build206 — Capability Catalog Integration

Build206 1.10.160 / code 206 is CI-verified on feature/build206-capability-manager. The trusted AgentToolRegistry now produces a capability catalog, and AgentTaskPlanValidator uses the capability resolver to report missing connections, permissions, implementation and owner authorization. CI run #643 passed 167 tests with zero failures/skips, CodeQL and Android Lint. APK SHA-256: `e8b9562f38d4cbe0efbcfc022f84af403686658e6f630bddcdaec08bbf30086c`. Artifacts are archived in Dropbox. See [Build206 status](docs/NOUS_BUILD206_STATUS.md), [changelog](BUILD206_CHANGELOG.md), [test report](BUILD206_TEST_REPORT.md) and [persistent research standard](docs/NOUS_RESEARCH_STANDARDS.md).

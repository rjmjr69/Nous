# Full/Lite local-model setup repair — 2026-12-21

## Scope
This repair is isolated from the owner-tested Build380 installation and does not change the working Full chat/provider execution path.

## Root cause
- The local-model setup prompt was only opened after a provider failure; there was no first-launch setup entry point for a Full install with no local model.
- The prompt policy deliberately returned false when the local inference runtime was absent. In Lite, an unsupported Gemini Nano failure therefore fell through to an opaque error instead of a useful edition-specific explanation.
- Lite excludes LiteRT-LM by design. Enabling its 347 MB Qwen download would store weights that Lite cannot execute, so the correct Lite behavior is to explain the boundary and route users to the Full build.

## Changes
- Full now offers the optional local-model setup screen once on first launch when the Full runtime is present and no usable local model is detected. Existing users with a model or a dismissed setup prompt are not repeatedly interrupted.
- The Full setup screen leads into the existing model guide and explicit download confirmation. The verified Qwen3 0.6B INT4 download remains Wi-Fi-first, requires explicit user confirmation, verifies exact size and pinned SHA-256, and only then selects the local provider.
- Lite now converts unsupported Gemini Nano and unavailable local-device runtime failures into an edition-aware upgrade dialog. It explicitly confirms online AI remains available and explains why downloading weights in Lite is not useful.
- Lite's upgrade action opens the public NOUS GitHub Actions page for the Full APK build artifacts. This is a build-artifact route, not a published GitHub Release or one-tap in-app installer.

## Tests
Added policy tests for Full first-run prompt gating, Lite Gemini Nano upgrade routing, Lite local-device upgrade routing, and ensuring Full does not show the Lite upgrade dialog. Existing setup policy tests remain.

## Acceptance still required
- Exact-head Full/Lite unit tests, lint, APK assembly, process-death/no-replay, docs hygiene and continuity workflows.
- Inspect both generated APK package IDs and signing certificates. Do not overwrite or uninstall the known-working Build380 app; the previous CI signing certificate did not match it.
- Physical-device verification of first-run prompt, Qwen download/verification, cancel/retry, model initialization, and Lite online-chat continuity.
- The GitHub Actions page link is intentionally not described as a direct APK installer. A signed, public release installer requires a separately verified release/signing path.

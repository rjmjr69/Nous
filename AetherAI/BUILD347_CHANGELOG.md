# Build347 — Full-only LiteRT-LM 0.20.2 update

Updates only the Full flavor's LiteRT-LM Android runtime from 0.19.1 to 0.20.2. The upstream v0.20.2 release is dated December 9, 2026 and follows v0.20.1, which added MedGemma 2 support and NPU executor metadata/default behavior. The runtime stays Full-only; Lite must remain free of LiteRT-LM artifacts and model weights.

Validation: Full/Lite unit tests and lint; inspect resolved dependency graph to prove Lite excludes LiteRT-LM; Full APK native library and DEX diff; model preflight; CPU/GPU/NPU backend selection; model load/unload memory; token throughput, first-token latency, cancellation, thermal throttling and fallback. Do not merge without physical ARM64 device testing and model compatibility evidence.
# Build242 Research Report — Optional Local Runtime on Android

**Date:** 2026-12-04  
**Question:** Can NOUS distribute a smaller Lite app without removing offline inference from Full, while preserving owner authorization and free-only routing?  
**Scope:** Android Gradle product flavors, application identity/data isolation, LiteRT-LM Android integration and field failure modes.  
**Decision:** Keep Full/Lite split as an isolated, additive build option. Retain LiteRT-LM 0.19.1 for this verification cycle; assess newer releases separately.

## Sources read

1. Android Developers, [Configure build variants](https://developer.android.com/build/build-variants) — official docs. Product flavors support different features, source sets, application IDs and variant-scoped dependencies while sharing common sources.
2. Android Developers, [Configure the app module](https://developer.android.com/build/configure-app-module) — official docs. Application ID uniquely identifies the installed app; flavor suffixes create separate install identities.
3. Android Developers, [Access app-specific files](https://developer.android.com/training/data-storage/app-specific) — official docs. App-specific internal data is scoped to an application installation. Separate application IDs do not share credentials or private app data automatically.
4. Google AI Edge, [LiteRT-LM Android guide](https://developers.google.com/edge/litert-lm/android) — official docs. Covers Android Maven dependency, Engine initialization, supported backends and asynchronous inference. Engine initialization can take several seconds and belongs off the UI thread; engines should be closed to release resources.
5. Google AI Edge, [LiteRT-LM overview](https://developers.google.com/edge/litert-lm/overview) — official product docs. Lists Android devices, backends, model sizes, prefill/decode and peak CPU memory measurements. These are vendor-reported examples for named devices/models, not NOUS performance promises.
6. Google AI Edge LiteRT-LM, [Issue #4567](https://github.com/google-ai-edge/LiteRT-LM/issues/4567) — practitioner issue with author measurements and maintainer discussion. Reporter described a v0.19.1 constrained-decoding ABI SIGBUS in a self-built JNI configuration and long-run Private Other growth associated with model-file mmap residency. The reporter later stated that rebuilding from v0.20.0 resolved the self-build constrained-decoding crash; memory accounting still showed stepwise model-mmap residency growth. Treat as a scoped field report, not proof of a universal leak or Maven artifact defect.
7. Google AI Edge LiteRT-LM, [Issue #2056](https://github.com/google-ai-edge/LiteRT-LM/issues/2056) — field report about multi-turn Gemma 4 E4B CPU vision crashes on a Galaxy S25+; a maintainer reported that a tested sequence succeeded on a Galaxy S24 Ultra / v0.19.1 and asked for retesting on the reporter's device. This is unresolved device-specific evidence, not a general incompatibility.
8. Google AI Edge LiteRT-LM, [Issue #1131](https://github.com/google-ai-edge/LiteRT-LM/issues/1131) — practitioner integration discussion. The maintainer recommends app-accessible model paths and setting cacheDir; API calls may raise JNI or lifecycle exceptions, so callers should handle failures.
9. OmniInfer Android troubleshooting, [pinned revision](https://github.com/omnimind-ai/omniinfer/blob/27930b453576a7130a1454f802ea754f8dcd8aed/docs/android/troubleshooting.md) — community implementation notes. Highlights ABI filtering, JNI payloads, context limits, backend selection and native-library packaging issues. Useful leads, not an upstream compatibility guarantee.
10. arXiv [MobiInfer: Accelerating On-Device GUI Agents with Workload-Aware Inference](https://arxiv.org/abs/2611.08496) (2026 preprint) — read indexed full text, including methods/results excerpts. Reports three Android devices, AndroidWorld and a real-world dataset; reported average 2.4× task-latency reduction, 31.8% peak-PSS reduction and 30% deployment-storage reduction, with task-success degradation below one percentage point. These results are specific to its MNN-based runtime, models, datasets and workload.
11. arXiv [PELM: Power Efficient On-Device LLM Inference with Speculative Decoding and Dynamic Voltage Frequency Scaling](https://arxiv.org/abs/2609.09662) (2026 preprint) — read indexed excerpts and conclusion. Its evaluation is on NVIDIA Jetson platforms and DVFS controls, not Android phones; its own limitations call for portability work before applying results to mobile SoCs.
12. arXiv [MobiBench: Benchmarking LLMs for On-Device Performance](https://arxiv.org/abs/2609.13159) (2026 preprint) — read indexed full text excerpts. Uses llama.cpp, curated task datasets and system/application metrics including latency, throughput, memory and battery; reported hardware includes laptop/desktop-class test systems, so it is a measurement-method reference rather than direct phone performance evidence.

## Findings and classification

- **Verified platform fact:** Android Gradle supports flavor-specific dependencies/source sets and application ID suffixes. This supports separate Full and Lite packages without removing the Full runtime.
- **Verified project artifact fact:** Build242's Full APK contains the LiteRT-LM JNI library; Lite does not. Both variants passed the same CI test suite.
- **Verified project artifact fact:** APK sizes differ by 24,076,432 bytes. The actual measured saving is approximately 52.1% of Full's debug APK size.
- **Vendor-reported result:** LiteRT-LM supports Android GPU/NPU/CPU paths, but the exact model/backend/device combination affects latency and peak memory.
- **Corroborated/individual field leads:** long-running memory accounting and multimodal CPU vision behavior can be device/version-specific. These warrant targeted stress tests and logs, not automatic dependency removal.
- **Research result (preprint):** GUI-agent workloads may benefit from prompt-prefix reuse and structured decoding, but MobiInfer's MNN implementation is not directly transferable to NOUS's LiteRT-LM runtime.
- **Unknown:** NOUS's real model load, latency, peak memory, battery and thermal behavior on the owner's device. CI does not measure these.

## Implementation impact

- Preserve two variants; do not remove local inference from Full.
- Keep Lite's runtime adapter fail-closed and explicit; never treat unavailable local inference as success.
- Preserve Free Only, provider allowlists, BYOK confirmation and explicit paid-use authorization in both variants.
- Do not automatically upgrade LiteRT-LM. Test v0.20.0/v0.20.1 separately against current models, Kotlin/Gradle dependencies, tool calling, multimodal turns and native lifecycle.
- Add physical-device stress measurements: model load, time-to-first-token, decode tokens/sec, peak PSS, model mmap/private-other trend over long sessions, battery/thermal behavior, process death and engine close/reopen.
- Add explicit user-facing disclosure that Lite does not contain offline inference and that Full/Lite data are separate installations.

## Confidence and limitations

- High confidence in Gradle flavor semantics and measured APK contents/sizes.
- Medium confidence in the field reports' narrow reproduction details; issue comments are practitioner evidence and do not generalize to every device.
- Low confidence in extrapolating any preprint's benchmark figures to NOUS.
- No direct owner-phone tests have been performed.

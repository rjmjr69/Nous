# NOUS Handset Compatibility and APK Tier Strategy — 2026-12-17

**Status:** research-backed product direction; implementation gates, not a claim that every listed handset has been tested.
**Decision:** Lite is the universal baseline; Full is an optional capability superset. Neither APK may require an OEM AI service or a bundled model to answer basic questions.

## Executive conclusion

There is no single, reliable public global count of handsets that can run third-party on-device generative AI. “AI phone” is not a standardized compatibility category. OEM marketing features, a chipset NPU, Google AICore/Gemini Nano eligibility, and the ability to run a downloaded quantized model are different capabilities.

The practical compatibility landscape has three tiers:

1. **Platform AI available:** Android exposes a supported AICore/Gemini Nano model and ML Kit API for that exact model/OS/runtime combination. This is the best local zero-key route, but the current Google support matrix is a selected list, not all Android flagships.
2. **Local inference possible, platform model not exposed:** modern flagship/upper-midrange SoCs may run a model through a separate runtime such as LiteRT-LM, subject to RAM, accelerator delegates, model size, OS/ABI and thermal limits. This is not equivalent to Gemini Nano support.
3. **Baseline Android:** use NOUS's lean app, capability APIs, and explicit free/keyless remote routes when available. Do not imply the handset can run a foundation model locally.

## Named device families in Google's current support matrix

Google's ML Kit GenAI support matrix currently identifies the following device families for direct Gemini Nano access / agentic workflows, grouped by model generation:

- **Gemini Nano 2:** selected POCO F7/F8, realme GT 7, Redmi Turbo 5, vivo T4 Ultra/X200 FE, and Xiaomi 15/15T/15 Ultra/17/17T/17 Ultra families.
- **Gemini Nano 3:** Pixel 9 family, selected OPPO Reno 14/15/16 Pro family, realme GT 7T, and listed Chromebook models.
- **Gemini Nano 4:** Pixel 10/11 families; Samsung Galaxy S25/S26 families and newer listed Z/Tab models; OnePlus 13/15 families; Xiaomi 15T Pro/17T Pro; selected Honor Magic, Motorola Edge/Razr, OPPO Find, vivo X, iQOO, POCO, Lenovo tablet and Sony Xperia families.

The support page includes dozens of named device models across multiple manufacturers, and the list is expanding. It is not a count of worldwide compatible active phones: it includes tablets/Chromebooks, multiple model variants, and different Nano generations. Availability can vary by RAM configuration, OS build, AICore update and model rollout. Always query runtime state.

## Samsung Galaxy S23 as the practical reference

- Samsung markets Galaxy AI features on the S23 family, but those OEM features do not prove that third-party apps can invoke Gemini Nano.
- Google's current direct custom-generation/agent support matrix does **not** list the S23. Samsung's current Gemini Nano 4 entries begin with the S25 family.
- The US S23 uses Snapdragon 8 Gen 2 for Galaxy with a Hexagon AI engine; the base S23 commonly has 8 GB RAM. That is meaningful AI hardware and can be suitable for smaller quantized local models through a compatible runtime, but it is not a guarantee of AICore model access, accelerator delegate support, acceptable tokens/sec, or sustained thermals.
- For NOUS testing, classify an S23 as **strong Android / local-runtime candidate; AICore direct-agent support unconfirmed and not on Google's published list**. Probe rather than hard-code a model whitelist.

## Market scale and why Lite matters

Omdia's 2026 outlook places global smartphone shipments around 1.097 billion units, while its price-band forecast shows the sub-$200 segment declining from 40.6% of shipments in 2025 to 25.6% in 2027; midrange devices remain around 40–41%. IDC separately describes 2026 shipment pressure, especially in Android's lower-priced portfolio. These market estimates do not reveal an exact AI-capable share, but they reinforce that NOUS cannot assume every buyer owns a flagship with abundant RAM and local-model support.

Counterpoint's 2026 specification research explicitly tracks GenAI-capable sales, DRAM, storage and chipset tiers, and notes that on-device GenAI raises baseline hardware requirements while memory costs pressure budget devices. Its public summary does not provide a free, universal count of all AI-capable handsets. Avoid inventing one.

## Recommended NOUS packaging

### Lite — default recommendation and broadest reach

- Keep APK lean; no bundled foundation model, no mandatory AICore, no large native runtime dependency unless size/performance data justify it.
- Must install and deliver the normal NOUS chat experience on Android API 26+ devices without OEM AI services.
- Include capability detection, provider routing, diagnostics, secure Android action execution and a truthful fallback when local AI is absent.
- Use Android system capabilities (speech, text recognition, AppFunctions, etc.) only when the API is available and authorized; do not equate these with a local LLM.
- Prefer optional download-on-demand components only when their size, network use and purpose are clear to the owner.

### Full — optional power-user edition

- Add optional local-model runtime and local-model management; do not bundle multi-hundred-MB models in the APK.
- Keep models as separately versioned downloads, with explicit owner approval, Wi-Fi-only option, storage estimate, checksum, uninstall/delete control and no idle downloads.
- Select model/quantization by measured free RAM, storage, supported delegate, thermal state and task class. Full must still work if no local model is installed.
- Benchmark at least the S23 (8 GB class), a current supported Gemini Nano device (e.g. S25/Pixel 10 class), a recent upper-midrange device, and a low-memory baseline handset.

### Packaging principle

Do not make Full the only useful version. Lite should be the dependable everyday assistant; Full should unlock extra local intelligence and heavier optional tools. Keep common app code shared, isolate large runtimes behind product flavors or dynamic/optional modules only where Android packaging and install flows remain reliable.

## Runtime capability ladder

1. Probe Android/API/ABI and memory class; do not collect hardware identifiers unnecessarily.
2. Probe AICore package/service and the exact ML Kit feature/model availability. Report supported / unavailable / busy / needs-download distinctly.
3. Probe AppFunctions discovery and caller authorization separately.
4. Probe local-runtime backend/delegate availability before offering downloaded models.
5. Evaluate available RAM and storage; use conservative budgets and model-specific limits.
6. If local model is unavailable, route to an approved free/keyless provider or explain the capability gap; never silently introduce a paid provider or request a manually pasted key.
7. Every AI-originated action proposal goes through NOUS's trusted typed capability executor, owner consent, idempotency/replay guard, cancellation and result verification.

## Device test matrix for release gates

| Test class | Representative target | Expected behavior |
|---|---|---|
| Owner reference / strong Android | Galaxy S23, Snapdragon 8 Gen 2 for Galaxy, 8 GB class | Lite works; AICore probe reports actual availability; Full local-model benchmark only after runtime/delegate check |
| Published Gemini Nano agent device | Galaxy S25/S26 family or Pixel 10/11 family | ML Kit support probe and agent adapter tested when model/API actually provisioned |
| Earlier supported generation | Pixel 9 family | Nano 3 support and API/version handling tested |
| Other supported OEM | OnePlus 13/15, Xiaomi 15/17 or listed OPPO/Honor/vivo family | Validate regional firmware, RAM SKU and AICore rollout |
| Upper-midrange / non-listed AI SoC | Snapdragon 7-series / Dimensity 8-series representative | Lite baseline; local inference only if benchmark proves usable |
| Budget / low-memory Android | 4–6 GB RAM class, API 26+ | Lite chat, routing, permissions and battery behavior; no bundled local model |

## Performance and quality gates before promoting local AI

Measure per device/model: cold-start time, time-to-first-token, sustained tokens/sec, peak and steady-state memory, app and model storage, battery drain per fixed task, thermal throttling, offline behavior, cancellation, crash/recovery and output/tool-call validity. Test short chat, summarization and structured tool proposal separately. A model that technically loads but heats the phone, consumes most available RAM or produces unusably slow responses is not a production capability.

## Implementation order

1. Keep the mainline Lite baseline stable and fix chat/provider routing first.
2. Merge trusted execution and Android permission safety only after exact-head CI and review gates.
3. Keep AICore/Gemini Nano diagnostics optional and accurate; S23 is a negative/unknown compatibility test, not an assumed success.
4. Prototype LiteRT-LM behind Full-only optional model download; benchmark S23 and one officially supported Nano 4 device.
5. Decide final APK split based on measured package-size delta, runtime dependency cost, user experience and device coverage—not marketing labels.
6. Add the matrix and device result to build diagnostics and the continuity ledger; rerun on each Android/ML Kit release because support changes.

## Sources

- Google ML Kit GenAI overview and current supported device/model matrix: https://developers.google.com/ml-kit/genai
- Android Developers — Gemini Nano and AICore: https://developer.android.com/ai/gemini-nano
- Samsung — Galaxy AI supported Galaxy devices/features: https://www.samsung.com/us/support/answer/ANS10001639/
- Qualcomm — Snapdragon 8 Gen 2 Mobile Platform / Hexagon AI engine: https://www.qualcomm.com/smartphones/products/8-series/snapdragon-8-gen-2-mobile-platform
- Google AI Edge — LiteRT-LM overview and Android runtime: https://developers.google.com/edge/litert-lm/overview and https://developers.google.com/edge/litert-lm/android
- Omdia — 2026 smartphone shipment and price-band outlook: https://omdia.tech.informa.com/blogs/2026/sep/global-smartphone-market-to-contract-12percent-in-2026-as-price-mix-shifts-toward-higher-price-bands
- IDC — 2026 smartphone market forecast: https://www.idc.com/technology-market-trends/smartphone-market-share/quarterly-market-share/
- Counterpoint — Smartphone Spec & Feature Trends, Q2 2026: https://counterpointresearch.com/en/reports/smartphone-spec-and-feature-trends-q2-2026

**Caveat:** vendor support lists, model rollouts and market forecasts change. The app's runtime probe and physical-device tests are authoritative for a specific handset/firmware combination.

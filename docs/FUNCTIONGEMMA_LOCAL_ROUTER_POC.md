# FunctionGemma local tool-router POC

**Status:** experimental PR #232; not merged, not enabled by default, not a chat provider, and not a production capability yet.

## Purpose

FunctionGemma is a 270M-parameter Gemma model specialized for function calling. NOUS's proposed use is narrow: let a local model suggest one registered read-only tool call from a bounded set, then pass that proposal to the existing host-owned runtime. It must never become an executor or authority source.

The LiteRT-LM Kotlin API supports manual tool calling with automaticToolCalling=false. The POC follows this pattern: the OpenApiTool execute method throws, LiteRT-LM returns the proposed tool call, and NOUS separately validates it.

## Current implementation

- Full-flavor-only LiteRT-LM adapter. Lite flavor does not gain the native inference runtime.
- CPU backend is the compatibility baseline.
- Creates an engine on demand and closes it after a proposal to avoid persistent idle RAM usage.
- Only reads tool definitions whose registered risk is READ_ONLY; caps the proposal list at two.
- Requires an active owner session both before and after inference.
- Rejects missing/out-of-scope model files, non-FunctionGemma filenames, invalid file sizes, malformed/oversized arguments, unknown tool names, write-capable tools and ambiguous multi-call responses.
- CancellationException is propagated; it is not converted into a no-proposal result.
- The host runtime remains responsible for owner/session validation, tool registration, schema, risk, original intent, approval and result verification.

## Model and licensing research

Google announced FunctionGemma on 2025-12-18 as a specialized version of Gemma 3 270M tuned for function calling. Google describes it as a base for further domain-specific fine-tuning, not as a universal assistant model. In Google's Mobile Actions evaluation, reported accuracy improved from 58% baseline to 85% after fine-tuning; this is evidence that domain-specific training matters.

The LiteRT-LM FunctionGemma model is approximately 284–289 MB with a 512-token context budget in this NOUS adapter. Google/LiteRT model pages show a 270M model benchmark on Galaxy S25 Ultra at approximately 2,238 tokens/sec prefill, 154 tokens/sec decode and about 510 MB peak RSS for the fine-tuned Mobile Actions variant. These are upstream model-card results, not NOUS or Galaxy S23 Ultra measurements.

Gemma model weights are governed by the Gemma Terms of Use and some Hugging Face model repositories are gated. NOUS must not silently download or redistribute the model. Before adding a user-facing downloader, show and record the applicable license/terms acceptance, use a pinned official artifact/revision and SHA-256, explain storage and RAM requirements, and require owner confirmation. No model weights are bundled in this POC.

## Production gates

1. Select and pin a specific official LiteRT-LM artifact/revision; verify exact file name, size and SHA-256.
2. Add an owner-visible Gemma terms acknowledgement and explicit model download/import consent before enabling the router.
3. Evaluate base and task-fine-tuned models on a NOUS-specific held-out tool-routing dataset, including no-call, wrong-tool, wrong-argument, prompt-injection and multi-call cases.
4. Test on physical ARM64 devices for peak RSS, engine initialization, first proposal latency, battery, thermal throttling and sustained responsiveness.
5. Preserve the one-read-only-proposal boundary unless a separately reviewed owner-authorized write proposal design is completed.
6. Keep the feature opt-in and disabled by default. It must never replace ordinary Q&A or the cloud/local answer provider.

## Primary references

- Google FunctionGemma announcement: https://blog.google/innovation-and-ai/technology/developers-tools/functiongemma/
- Official LiteRT-LM Android Kotlin API and manual tool calling: https://developers.google.com/edge/litert-lm/android
- FunctionGemma Mobile Actions model card: https://huggingface.co/litert-community/functiongemma-270m-ft-mobile-actions
- FunctionGemma Tiny Garden model card: https://huggingface.co/litert-community/functiongemma-270m-ft-tiny-garden
- Google base model and Gemma terms: https://huggingface.co/google/functiongemma-270m-it


## 2026-12-18 download-source validation

The current upstream deployment candidate is litert-community/functiongemma-270m-ft-mobile-actions, which lists mobile_actions_q8_ekv1024.litertlm at approximately 289 MB. The repository is gated: Hugging Face requires the downloader's user to sign in and accept the Gemma license before accessing model files. Tensor-specific G5/G6 variants are listed separately at approximately 557 MB and must not be treated as interchangeable with the generic file.

This is a Google Mobile Actions fine-tune, not a NOUS-specific fine-tune. Its benchmark numbers and tool schema do not establish correct routing for NOUS's nous.web_search, nous.fetch_source_preview, or other host-registered tools. It must not be silently installed or enabled as though it were a verified NOUS agent model.

**Downloader remains intentionally blocked** until NOUS has (a) a model fine-tuned and evaluated against the NOUS tool schema, (b) a fixed upstream revision and independently verified SHA-256/file size, (c) owner-visible Gemma terms acknowledgement and download consent, and (d) a secure staged download with cancellation, storage preflight, checksum verification and atomic promotion. Do not bundle weights or accept arbitrary executable agent packages. This POC is therefore Draft and remains disabled by default.

References:
- Official gated Mobile Actions model card and Android performance table: https://huggingface.co/litert-community/functiongemma-270m-ft-mobile-actions
- Google LiteRT-LM Android download guidance: https://developer.android.com/agents/skills/device-ai/litert/litert-lm

# Amazon Ergo 1.0 — NOUS Integration Research
**Research date:** 2026-12-02  
**Status:** Evaluated; not yet integrated or enabled  
**Recommendation:** Treat Ergo as a conditional specialist model for coding and agentic tasks. Do not classify its hosted API as free. Prefer an owner-operated self-hosted endpoint only if suitable hardware is independently available; otherwise keep it behind explicit paid-provider authorization.

## Executive finding

Amazon Ergo 1.0 is a newly released open-weight model focused on software engineering and agentic workflows. The weights are licensed for use without a licence fee, including commercial use subject to the Amazon Ergo Open-Weights License and its Acceptable Use Policy. That does **not** make hosted inference free: Amazon Bedrock lists $1.00 per million input tokens and $3.00 per million output tokens for global cross-region inference, with higher US-only rates. OpenRouter's current canonical `amazon/ergo-1.0` listing also shows paid inference at approximately those rates. No no-cost hosted inference tier was confirmed in the official sources reviewed.

The distinction matters for NOUS's Free Only guarantee:
- **Open weights:** free licence; compute, power, storage, networking and operations remain the owner's cost.
- **Amazon Bedrock / OpenRouter hosted inference:** metered paid API; must remain blocked while Free Only is enabled.
- **Self-hosted inference:** no per-token provider bill, but requires substantial external compute and infrastructure.

## Verified model facts

- Release date: December 1, 2026.
- Architecture: mixture-of-experts, 1.1 trillion total parameters, 55 billion active per token.
- Context: up to 1,048,576 tokens; maximum output 131,072 tokens.
- Primary focus: software engineering, coding agents and long-running agentic workflows.
- Modality: text input/output only in this release. It cannot directly interpret screenshots, photos or diagrams.
- Amazon reports >400 output tokens/second on Bedrock; Turbo mode is limited preview and separately priced.
- Official Hugging Face model card lists MXFP4 weights at approximately 626 GB, MXFP8 at 1.17 TB and BF16 at 2.22 TB. SGLang and vLLM are named as supported self-hosting stacks.
- Amazon's model card warns that Ergo's first-attempt accuracy trails the strongest closed models and recommends testing and verifying agent changes.

## Costs and the meaning of “free”

| Access method | Cost position | NOUS Free Only policy |
|---|---|---|
| Download/use open weights | No model licence fee; hardware/hosting costs remain | Eligible only as a genuinely owner-operated local/private endpoint, with clear resource disclosure |
| Amazon Bedrock | $1.00/M input + $3.00/M output globally; US inference $1.10/M + $3.30/M | Block unless owner explicitly authorizes paid use |
| OpenRouter `amazon/ergo-1.0` | Paid token pricing; canonical listing shows $1/M input and $3/M output | Block unless owner explicitly authorizes paid use |
| Third-party hosted endpoint | Provider-specific; do not assume free from model licence | Verify current price, data policy and tool support before listing as free |

The open-weights licence grants rights to use, run, deploy, copy, fine-tune, modify, distribute and sell copies subject to its conditions and acceptable-use policy. It includes a separate agreement condition for a Model-as-a-Service business above US$20 million aggregate gross revenue in a consecutive 12-month period. NOUS must retain the licence and comply with the acceptable-use policy if it ever bundles or distributes the weights.

## Integration findings for NOUS

### 1. OpenRouter is the lowest-friction integration route, but it is paid

NOUS already has OpenRouter provider/catalog groundwork and Build209 tool-call protocol parsing. The canonical OpenRouter listing is `amazon/ergo-1.0`. It currently describes one provider (Amazon Bedrock), paid pricing, and no support for `tools` or `response_format`. Other aliases/third-party mirrors may advertise different provider sets or capabilities. Those are not sufficient evidence to assume the canonical model supports tool calling.

**Implementation rule:** use the live OpenRouter model catalog's `supported_parameters` and provider endpoint metadata for the exact model ID. Do not hardcode tool support based on the model family name. If the selected endpoint does not advertise `tools`, NOUS must not send tool definitions to it. Preserve provider/model attribution and the existing Free Only price guard.

### 2. Direct Bedrock integration is a separate, explicitly paid provider

Amazon Bedrock supports Chat Completions, Responses, Converse and InvokeModel for Ergo, plus client-side tool use and structured outputs. A native Bedrock adapter would require AWS authentication, regional inference profile selection, request/response mapping, streaming, error handling and usage/cost accounting. This is not needed for the first integration because OpenRouter already provides a compatible gateway. Do not add AWS SDK weight or credential complexity to the Android app unless there is a clear owner-approved need.

### 3. Self-hosted integration should use an OpenAI-compatible private endpoint

The model's 626 GB MXFP4 footprint is far beyond an Android phone and impractical for ordinary consumer PCs. It is a multi-GPU/server-class deployment. If the owner later has access to suitable hardware, run SGLang or vLLM outside the phone and connect NOUS to a private OpenAI-compatible endpoint. NOUS should store only the endpoint URL and owner-provided credential, use TLS, allow explicit host configuration, and show that the endpoint is owner-operated (not automatically “free” or “private” merely because it is custom).

No model weights should be downloaded into the Android APK or app storage.

### 4. Fit with NOUS's agent architecture

Ergo's coding/agentic focus makes it a useful specialist for:
- code review, refactoring plans and test generation;
- long multi-step software engineering tasks;
- producing structured plans for the NOUS task executor.

It does not replace NOUS's trusted execution layer. The model must never gain authority from its own tool-call output. NOUS must validate tool names/JSON against the trusted registry, bind calls to the current owner session, enforce guest isolation, require owner approval for consequential writes, apply time/step/output limits, and independently verify results. Tool availability is determined by NOUS and endpoint capability metadata, not by model claims.

Because Ergo is text-only, it cannot replace the current vision-capable provider for image/screenshot input.

## Recommended implementation sequence

1. **Build211/212 architecture:** complete secure owner-session binding and tool execution independently of any model. Keep model output untrusted.
2. **Catalog discovery:** let the existing OpenRouter catalog discover `amazon/ergo-1.0`; display its current price, context, text-only modality, provider and live supported parameters. Do not add a duplicate hardcoded provider.
3. **Free Only enforcement:** mark all hosted Ergo endpoints as paid and filter them out under Free Only. Only a verified zero-cost endpoint may be considered for free routing, with a price freshness check and a hard zero-cost guard.
4. **Optional specialist routing:** if owner enables paid access, offer Ergo for coding/agentic tasks, not general chat by default. Display expected/current usage and provider/model.
5. **Future self-host mode:** support a manually configured private OpenAI-compatible endpoint only after security, TLS, reachability, compatibility and owner-controlled billing checks are implemented.

## Risks and safeguards

- **Price drift / aliases:** prices and provider capability vary by exact model ID and endpoint; refresh catalog data and fail closed on missing pricing.
- **Tool support inconsistency:** use exact endpoint metadata; no assumptions based on aliases or mirrored pages.
- **Text-only limitation:** route image requests elsewhere.
- **Hardware reality:** 626 GB MXFP4 means no on-device Android inference and no APK bundling.
- **Agent safety:** model alignment is not an authorization mechanism. NOUS's tool registry, owner session, approval ledger and verifier remain authoritative.
- **Privacy:** Bedrock's stated zero-data-retention/zero-operator-access terms apply to Bedrock service, not arbitrary third-party providers or self-hosted deployments. Verify each provider's terms.
- **License:** include the licence with any redistribution and follow the Acceptable Use Policy.

## Sources

1. Amazon official product page: https://aws.amazon.com/products/ergo/
2. Amazon Bedrock model card, specifications, modalities, APIs, pricing and regions: https://docs.aws.amazon.com/bedrock/latest/userguide/model-card-amazon-ergo-1-0.html
3. Amazon Ergo Open-Weights License: https://docs.aws.amazon.com/bedrock/latest/userguide/model-card-amazon-ergo-1-0-license.html
4. Amazon official pricing: https://aws.amazon.com/products/ergo/pricing/
5. Official Hugging Face model card, file sizes, supported serving stacks and limitations: https://huggingface.co/Amazon-FMR/Ergo
6. Official Hugging Face licence: https://huggingface.co/Amazon-FMR/Ergo/blob/main/LICENSE.md
7. OpenRouter canonical model listing and provider/pricing/tool support: https://openrouter.ai/amazon/ergo-1.0

**Decision:** Keep Ergo on the NOUS candidate-model list as a paid specialist via OpenRouter and a future optional self-hosted model. Do not mark it free, do not enable it automatically, and do not block Build210/211 progress waiting for it.

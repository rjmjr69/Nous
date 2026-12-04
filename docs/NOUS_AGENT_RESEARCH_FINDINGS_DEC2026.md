# NOUS Agent Security and OpenRouter Research — December 2026

**Purpose:** Translate recent research, standards and current platform/API documentation into implementable requirements for NOUS. The November 2026 arXiv studies are preprints; their benchmark results are not treated as settled standards.

## Executive design rules

1. Owner intent is the only source of authorization. App content, model output, web pages, tool results and add-ons are untrusted evidence, never permission grants.
2. Reading data and disclosing data are separate operations. Permission to read one app does not authorize copying, sharing or uploading that data elsewhere.
3. The host verifies effects. A tool return or model assertion is not proof. If evidence is insufficient, report UNKNOWN/UNVERIFIED rather than success.
4. Generated extensions pass the same host-controlled validation and admission process as downloaded extensions. They cannot approve themselves or expand their own capabilities.

## Mobile-agent research

### MobiBound — cross-app privacy

Jiangrong Wu, Yiteng Peng, Liwen Wang, Ruixuan Huang and Yuhong Nan, *Who Asked for My Data? Uncovering Cross-App Data Exfiltration through Mobile Agents*, arXiv:2611.35481v1 (26 Nov 2026; HKUST and Sun Yat-sen University; preprint).

The benchmark covers 83 scenarios, 11 privacy-data categories, nine mobile agents, five LLMs and Android, iOS and HarmonyOS. Across 14,650 controlled trials it reports 13,835 successful cross-app disclosures (94.44%). This is a result under the paper's prepared scenarios, not a claim about ordinary phone use. The authors identify agent-mediated reconstruction, native-channel delivery (such as share/copy/paste) and induced authority acquisition as distinct paths. The key lesson: OS sandbox and permission checks may remain technically correct while the agent itself becomes the bridge between apps.

**NOUS requirement:** Carry data origin, sensitivity and intended recipient through a task. “Read” never implies “disclose.” Bind every outbound transfer to the owner's original intent, exact data and destination. Permission prompts and account linking require a trusted owner decision.

Source: https://arxiv.org/abs/2611.35481

### MobileGrail — intent versus untrusted content

Zhiyu Zhang, Yuankai Li and Muhao Chen, *MobileGrail: Learning Compact Guardrails for On-Device Deployable Mobile GUI Agent Safety*, arXiv:2611.29847v1 (23 Nov 2026; UC Davis; preprint).

MobileGrail separates the action that commits a violation from the earlier point at which intervention is justified. It reports 76.2% violation interception versus 64.5% for a prompted baseline and reduces premature intervention from 58.6% to 5.2%. In its online evaluation, fully successful attacks fall from 13 to 3 across 110 tasks while task completion rises from 48 to 58. Its quantized 2B guardrail still used about 3.67 GiB peak RSS and 4.7-second median latency on Snapdragon 8 Elite.

**NOUS requirement:** Adopt the state model, not the large model weights. Keep user-authorized intent separate from instructions found in screens or documents; maintain a bounded execution ledger. Do not add a multi-gigabyte guardrail model to the lightweight APK.

Source: https://arxiv.org/abs/2611.29847

### Coati — verify host-observed effects

Yudou Ying, Pu Shi, Hanlei Shi and Yuhua Zheng, *Coati: Host-Grounded Execution for Installable Mobile GUI Agents*, arXiv:2611.02644v1 (2 Nov 2026; preprint).

Coati verifies model claims against host-observed evidence and distinguishes SUCCESS, FAILED, DRIFTED, UNEXPECTED and UNKNOWN. If a completion audit cannot establish the effect, it reports the task as unverified. On 116 AndroidWorld tasks it reports 86.5% average success and false completion claims falling from 8.0% to 5.4%. The paper notes Android AccessibilityService distribution-policy constraints; NOUS must not adopt cross-app Accessibility automation without a separate policy and permission review.

**NOUS requirement:** Apply host verification first to NOUS-owned tools, provider calls, backups and durable jobs. Never equate a successful HTTP response with a verified external effect.

Source: https://arxiv.org/abs/2611.02644

### FreeForm Harness — open extensions, trusted substrate

Bo Zhang, Pengbo Zhang, Jiaxin Jiao and Yue Liu, *FreeForm Harness: A Mobile-Native Agent Harness for Open and Composable Extensions*, arXiv:2611.04579v1 (3 Nov 2026; Amap/Alibaba; preprint).

The three-layer design separates a frozen bootstrap/core, replaceable required infrastructure and open extensions. A uniform descriptor declares required/optional/provided services, owned/observed/wrapped hooks, event prefixes, configuration and activation policy. Downloaded and AI-generated extensions use the same static validation, trial and user-acceptance path; final admission remains on device.

**NOUS requirement:** Start Add-on Studio with declarative manifests and workflows, not privileged generated Kotlin/DEX. The host owns capability grants, validation, owner acceptance and runtime policy.

Source: https://arxiv.org/abs/2611.04579

### PAAC — device/cloud privacy boundary

Liangqi Yuan, Wenzhi Fang, Shiqiang Wang and Christopher G. Brinton, *PAAC: Privacy-Aware Agentic Device-Cloud Collaboration*, arXiv:2605.08646v1 (9 May 2026; Purdue and Exeter; preprint).

PAAC keeps real sensitive values and a deterministic binding registry on device while cloud reasoning sees typed placeholders. It reports 15–36% accuracy improvements and 2–6x lower leakage than evaluated device/cloud baselines. Its threat model assumes an honest-but-curious cloud and protects only spans correctly identified as sensitive.

**NOUS requirement:** Consider typed local placeholders for future cloud planning, but do not treat span detection as a complete privacy guarantee.

Source: https://arxiv.org/abs/2605.08646

## Standards and literature checks

- Hasan Kanaker et al., *Securing Tool-Using AI Agents Against Injection and Authority Misuse*, Computation 14(5), 98 (2026), DOI: https://doi.org/10.3390/computation14050098. Scite returned evidence about confused-deputy risks and an evaluated least-privilege sandbox that reduced attack success. Citation history is still small; treat as one study.
- Mohammad Nizamuddin and Ryana Sikder, *From Service Accounts to Agentic Identities: A Zero Trust Governance Framework...*, Informatics 13(9), 146 (2026), DOI: https://doi.org/10.3390/informatics13090146. Distinguishes least privilege (minimum access) from least agency (minimum autonomy); recommends fail-closed authorization.
- Wayne Jansen and Tom Karygiannis, NIST SP 800-19, *Mobile Agent Security* (1999): https://doi.org/10.6028/NIST.SP.800-19
- NIST SP 800-53 Rev. 5, AC-5 Separation of Duties and AC-6 Least Privilege: https://doi.org/10.6028/NIST.SP.800-53r5
- OWASP GenAI LLM06:2025 Excessive Agency: https://genai.owasp.org/llmrisk/llm062025-excessive-agency/
- Android sandbox/Keystore: https://source.android.com/docs/security/features and https://source.android.com/docs/security/features/keystore
- WorkManager persistence/retries: https://developer.android.com/develop/background-work/background-tasks/persistent

## OpenRouter source and API audit

Official docs reviewed 4 Dec 2026:
- Catalog: https://openrouter.ai/docs/api_reference/models
- Per-model endpoints: https://openrouter.ai/docs/api/api-reference/endpoints/list-all-endpoints-for-a-model
- Provider routing: https://openrouter.ai/docs/guides/routing/provider-selection
- Tool calling: https://openrouter.ai/docs/guides/features/tool-calling

The Build224 source already contains an OpenRouter model catalog, usage ledger, tool-call parser/coordinator and actual provider/model diagnostics. Do not recreate these. However, its catalog reads only the public model list and stores model-level pricing, while the request builder sends no provider-routing object. The router checks model-level free status, not the provider endpoint actually selected. OpenRouter documents that one model can have multiple provider endpoints with different prices.

**Build226 requirement:** Use the authenticated /models/user catalog when a key is present (it reflects key/workspace guardrails and privacy preferences); request output_modalities=all; lazily fetch endpoint records for selected/candidate models; treat unknown prices as ineligible under Free Only; allow only verified zero-priced endpoint tags with provider.only; set allow_fallbacks=false, require_parameters=true and zero max_price for prompt/completion/request/image. If no verified free endpoint remains, fail closed and continue to another eligible free provider. Keep paid routing behind explicit owner authorization and a separate price ceiling.

## Implementation sequence

1. Build225: reject durable-job overflow without evicting active/queued records; preserve explicit terminal deletion.
2. Build226: endpoint-aware OpenRouter catalog and provider-level Free Only enforcement.
3. Integrate durable job history into Tasks Center with fresh foreground owner review.
4. Migrate Research Workspace evidence to Keystore-backed encryption with versioned migration/rollback tests.
5. Implement declarative Add-on Studio only after host authorization and abuse tests are in place.

**Evidence limits:** These preprints use author-defined benchmarks and devices; their results do not prove identical performance or risk in NOUS. Use them to derive testable requirements, not to claim that the recommended architecture is already implemented.

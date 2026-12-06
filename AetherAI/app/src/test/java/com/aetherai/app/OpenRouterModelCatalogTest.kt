package com.aetherai.app
import com.aetherai.app.data.ModelBillingTier
import com.aetherai.app.data.OpenRouterModelCatalog
import com.aetherai.app.data.OpenRouterModelInfo
import org.junit.Assert.*
import org.junit.Test
class OpenRouterModelCatalogTest {
 @Test fun pricesDetermineFreePaidAndUnknown(){
  val x=OpenRouterModelCatalog.parseCatalog("""{"data":[{"id":"free","pricing":{"prompt":"0","completion":"0"},"architecture":{"input_modalities":["text","image"]}},{"id":"paid","pricing":{"prompt":"0.1","completion":"0"}},{"id":"unknown","pricing":{"prompt":"0"}},{"id":"surcharge","pricing":{"prompt":"0","completion":"0","image":"0.01"}},{"id":"reasoning-surcharge","pricing":{"prompt":"0","completion":"0","reasoning":"0.0001"}},{"id":"future-surcharge","pricing":{"prompt":"0","completion":"0","internal_reasoning":"0.0001"}}]}""")
  assertEquals(ModelBillingTier.FREE,x.first{it.id=="free"}.tier);assertTrue(x.first{it.id=="free"}.supportsImages)
  assertEquals(ModelBillingTier.PAID,x.first{it.id=="paid"}.tier);assertEquals(ModelBillingTier.UNKNOWN,x.first{it.id=="unknown"}.tier);assertEquals(ModelBillingTier.PAID,x.first{it.id=="surcharge"}.tier);assertEquals(ModelBillingTier.PAID,x.first{it.id=="reasoning-surcharge"}.tier);assertEquals(ModelBillingTier.PAID,x.first{it.id=="future-surcharge"}.tier)
 }
 @Test fun toolSupportIsReadFromSupportedParameters(){
  val models=OpenRouterModelCatalog.parseCatalog("""{"data":[{"id":"tool-model","pricing":{"prompt":"0","completion":"0"},"supported_parameters":["tools"]},{"id":"plain-model","pricing":{"prompt":"0","completion":"0"},"supported_parameters":["response_format"]}]}""")
  assertTrue(models.first{it.id=="tool-model"}.supportsTools)
  assertFalse(models.first{it.id=="plain-model"}.supportsTools)
 }
 @Test fun modelImageCapabilityRequiresFreshVerifiedModalityMetadata(){
  val now=System.currentTimeMillis()
  val model=OpenRouterModelCatalog.parseCatalog("""{"data":[{"id":"vision-free","pricing":{"prompt":"0","completion":"0"},"architecture":{"input_modalities":["text","image"]}},{"id":"text-free","pricing":{"prompt":"0","completion":"0"},"architecture":{"input_modalities":["text"]}}]}""")
  OpenRouterModelCatalog.replace(model,now)
  assertTrue(OpenRouterModelCatalog.supportsImages("vision-free",now+1L))
  assertFalse(OpenRouterModelCatalog.supportsImages("text-free",now+1L))
  assertFalse(OpenRouterModelCatalog.supportsImages("missing",now+1L))
  val stale=now+OpenRouterModelCatalog.MAX_AGE_MILLIS+1L
  assertFalse(OpenRouterModelCatalog.supportsImages("vision-free",stale))
  OpenRouterModelCatalog.replace(emptyList())
 }
 @Test fun stalePricingIsNotFree(){
  OpenRouterModelCatalog.replace(listOf(OpenRouterModelInfo("m","M",ModelBillingTier.FREE,"0","0",false)),1000L)
  assertEquals(ModelBillingTier.FREE,OpenRouterModelCatalog.tierFor("m",1001L))
  val stale=1000L+OpenRouterModelCatalog.MAX_AGE_MILLIS+1L
  assertFalse(OpenRouterModelCatalog.isFresh(stale));assertEquals(ModelBillingTier.UNKNOWN,OpenRouterModelCatalog.tierFor("m",stale))
  OpenRouterModelCatalog.replace(emptyList())
 }
}
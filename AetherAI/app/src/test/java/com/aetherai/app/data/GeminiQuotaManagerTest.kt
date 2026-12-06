package com.aetherai.app.data
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit
class GeminiQuotaManagerTest {
 @Test fun parsesQuotaDimensionsAndRetryInfo(){
  val json="""{"error":{"code":429,"message":"Resource exhausted","details":[{"@type":"type.googleapis.com/google.rpc.QuotaFailure","violations":[{"quotaMetric":"generativelanguage.googleapis.com/generate_content_free_tier_requests","quotaId":"GenerateRequestsPerDayPerProjectPerModel-FreeTier","quotaDimensions":{"model":"gemini-3.5-flash","location":"global"}}]},{"@type":"type.googleapis.com/google.rpc.RetryInfo","retryDelay":"45.5s"}]}}"""
  val e=GeminiQuotaErrorParser.parse(json);assertEquals("GenerateRequestsPerDayPerProjectPerModel-FreeTier",e.quotaId);assertEquals("gemini-3.5-flash",e.model);assertEquals("model",e.scope);assertEquals(45500L,e.retryDelayMillis);assertTrue(e.diagnosticDetails.contains("Quota ID"))
 }
 @Test fun missingModelDimensionMeansProjectScope(){
  val e=GeminiQuotaErrorParser.parse("""{"error":{"message":"Quota exhausted","details":[{"@type":"type.googleapis.com/google.rpc.QuotaFailure","violations":[{"quotaId":"ProjectRequestsPerMinute","quotaMetric":"requests","quotaDimensions":{"location":"global"}}]}]}}""")
  assertEquals("project",e.scope)
 }
 @Test fun cooldownPolicyUsesRetryHintThenQuotaWindow(){
  assertEquals(12000L,GeminiQuotaPolicy.cooldownMillis("PerDay",12000L))
  assertEquals(TimeUnit.DAYS.toMillis(1),GeminiQuotaPolicy.cooldownMillis("PerDay",null))
  assertEquals(TimeUnit.MINUTES.toMillis(1),GeminiQuotaPolicy.cooldownMillis("PerMinute",null))
  assertEquals(TimeUnit.MINUTES.toMillis(5),GeminiQuotaPolicy.cooldownMillis("",null))
 }
}

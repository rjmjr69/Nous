package com.aetherai.app.data
import android.content.SharedPreferences
import org.json.JSONObject
import java.util.concurrent.TimeUnit
data class GeminiQuotaError(val message:String,val quotaId:String="",val quotaMetric:String="",val model:String="",val scope:String="model",val retryDelayMillis:Long?=null,val diagnosticDetails:String="")
object GeminiQuotaErrorParser {
 fun parse(body:String):GeminiQuotaError {
  val root=runCatching{JSONObject(body)}.getOrNull()?:return GeminiQuotaError("Unreadable Gemini error response",diagnosticDetails=body.take(1200))
  val e=root.optJSONObject("error")?:root; val msg=e.optString("message").ifBlank{"Gemini request failed"}
  var id="";var metric="";var model="";var scope="model";var retry:Long?=null
  val details=e.optJSONArray("details")
  if(details!=null) for(i in 0 until details.length()){
   val d=details.optJSONObject(i)?:continue;val type=d.optString("@type")
   if(type.contains("QuotaFailure")){
    val v=d.optJSONArray("violations")?.optJSONObject(0)
    if(v!=null){id=v.optString("quotaId");metric=v.optString("quotaMetric");model=v.optJSONObject("quotaDimensions")?.optString("model").orEmpty();scope=if(model.isBlank())"project" else "model"}
   } else if(type.contains("RetryInfo")) {
    val raw=d.optString("retryDelay");val m=Regex("^([0-9]+(?:\\.[0-9]+)?)s$").matchEntire(raw.trim())
    retry=m?.groupValues?.get(1)?.toDoubleOrNull()?.let{(it*1000).toLong().coerceIn(1000L,TimeUnit.DAYS.toMillis(1))}
   }
  }
  val diag=buildString{append("HTTP error details: ").append(msg.take(900));if(id.isNotBlank())append("\nQuota ID: ").append(id.take(180));if(metric.isNotBlank())append("\nQuota metric: ").append(metric.take(180));if(model.isNotBlank())append("\nQuota model: ").append(model.take(100));append("\nQuota scope: ").append(scope);if(retry!=null)append("\nGoogle retry delay: ").append(retry).append(" ms")}.take(1600)
  return GeminiQuotaError(msg,id,metric,model,scope,retry,diag)
 }
}
object GeminiQuotaPolicy {
 fun cooldownMillis(id:String,retry:Long?):Long {
  if(retry!=null&&retry>0)return retry.coerceAtMost(TimeUnit.DAYS.toMillis(1))
  val q=id.lowercase()
  return when { "perday" in q||"per_day" in q->TimeUnit.HOURS.toMillis(24);"perminute" in q||"per_minute" in q->TimeUnit.MINUTES.toMillis(1);"persecond" in q||"per_second" in q->TimeUnit.SECONDS.toMillis(5);else->TimeUnit.MINUTES.toMillis(5) }
 }
}
class GeminiQuotaCooldownStore(private val prefs:SharedPreferences) {
 data class Cooldown(val untilMillis:Long,val reason:String,val scope:String)
 private fun k(model:String)="cooldown_${model.ifBlank{"*"}}"
 @Synchronized fun get(model:String,now:Long=System.currentTimeMillis()):Cooldown? {
  val a=read(k("*"));val b=read(k(model));val active=listOfNotNull(a,b).filter{it.untilMillis>now}.maxByOrNull{it.untilMillis}
  if(active==null){if(a!=null&&a.untilMillis<=now)prefs.edit().remove(k("*")).apply();if(b!=null&&b.untilMillis<=now)prefs.edit().remove(k(model)).apply()}
  return active
 }
 @Synchronized fun record(model:String,e:ProviderException,now:Long=System.currentTimeMillis()):Cooldown {
  val scope=if(e.quotaScope=="project")"project" else "model";val until=now+GeminiQuotaPolicy.cooldownMillis(e.quotaId,e.retryDelayMillis)
  val reason=listOf(e.quotaId,e.quotaMetric,e.message).filter{it.isNotBlank()}.joinToString(" · ").take(500);val key=k(if(scope=="project")"*" else model)
  prefs.edit().putLong(key,until).putString("${key}_reason",reason).putString("${key}_scope",scope).apply()
  return Cooldown(until,reason,scope)
 }
 @Synchronized fun clearAll(){ prefs.edit().clear().apply() }
 @Synchronized fun clear(model:String){val key=k(model);prefs.edit().remove(key).remove("${key}_reason").remove("${key}_scope").apply()}
 private fun read(key:String):Cooldown? {val until=prefs.getLong(key,0L);if(until<=0)return null;return Cooldown(until,prefs.getString("${key}_reason","Gemini quota cooldown").orEmpty(),prefs.getString("${key}_scope","model").orEmpty())}
}

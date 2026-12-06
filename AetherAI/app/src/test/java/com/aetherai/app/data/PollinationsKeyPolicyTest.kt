package com.aetherai.app.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PollinationsKeyPolicyTest {
    private fun policy(
        questOnly: Boolean = true,
        models: String = """["image"]""",
        account: String = "[]",
        budget: String = "5.0",
        expiresIn: String = "604800",
        valid: Boolean = true,
        type: String = "secret"
    ): PollinationsKeyPolicy {
        val json = JSONObject(
            """
            {
              "valid": $valid,
              "type": "$type",
              "expiresAt": null,
              "expiresIn": $expiresIn,
              "permissions": { "models": $models, "account": $account },
              "pollenBudget": $budget,
              "questPollenOnly": $questOnly
            }
            """.trimIndent()
        )
        return PollinationsKeyPolicy.fromJson(json)
    }

    @Test
    fun questOnlySecretKeyAllowsApprovedImageModels() {
        val value = policy()
        assertNull(value.freeOnlyBlockReason(listOf(
            PollinationsImageModelCatalog.PRIMARY_MODEL,
            PollinationsImageModelCatalog.FALLBACK_MODEL
        )))
        assertTrue(value.allowsModel(PollinationsImageModelCatalog.PRIMARY_MODEL))
        assertTrue(value.allowsModel(PollinationsImageModelCatalog.FALLBACK_MODEL))
    }

    @Test
    fun keyThatCanUsePaidBalanceIsBlockedBeforeGeneration() {
        val reason = policy(questOnly = false).freeOnlyBlockReason(emptyList())
        assertNotNull(reason)
        assertTrue(reason!!.contains("paid balance"))
    }

    @Test
    fun publishableAppKeyIsNotAcceptedAsSecretCredential() {
        val reason = policy(type = "publishable").freeOnlyBlockReason(emptyList())
        assertNotNull(reason)
        assertTrue(reason!!.contains("secret key"))
    }

    @Test
    fun invalidOrExpiredKeyIsBlocked() {
        assertTrue(policy(valid = false).freeOnlyBlockReason(emptyList())!!.contains("invalid or expired"))
        assertTrue(policy(expiresIn = "0").freeOnlyBlockReason(emptyList())!!.contains("expired"))
    }

    @Test
    fun exhaustedKeyBudgetIsBlocked() {
        assertTrue(policy(budget = "0").freeOnlyBlockReason(emptyList())!!.contains("budget is exhausted"))
    }

    @Test
    fun explicitModelAllowlistIsEnforced() {
        val value = policy(models = """["black-forest-labs/flux.1-schnell"]""")
        assertNull(value.freeOnlyBlockReason(listOf(PollinationsImageModelCatalog.PRIMARY_MODEL)))
        assertTrue(value.freeOnlyBlockReason(listOf(PollinationsImageModelCatalog.FALLBACK_MODEL))!!.contains("does not permit"))
    }

    @Test
    fun imageCategoryAllowsImageModelsButNotAccountAdministration() {
        val value = policy(models = """["image"]""", account = """["usage"]""")
        assertNull(value.freeOnlyBlockReason(listOf(PollinationsImageModelCatalog.PRIMARY_MODEL)))
        val broad = policy(account = """["usage","keys"]""")
        assertTrue(broad.freeOnlyBlockReason(emptyList())!!.contains("account-management"))
    }

    @Test
    fun readOnlyAccountScopeIsWarnedButNotNeededForImageGeneration() {
        val value = policy(account = """["usage"]""")
        assertNull(value.freeOnlyBlockReason(listOf(PollinationsImageModelCatalog.PRIMARY_MODEL)))
        assertTrue(value.leastPrivilegeNotice()!!.contains("account scopes"))
    }

    @Test
    fun unrestrictedModelScopeIsReportedAsLeastPrivilegeNotice() {
        val value = policy(models = "null")
        assertNotNull(value.leastPrivilegeNotice())
        assertEquals(null, value.freeOnlyBlockReason(listOf(PollinationsImageModelCatalog.PRIMARY_MODEL)))
    }
}

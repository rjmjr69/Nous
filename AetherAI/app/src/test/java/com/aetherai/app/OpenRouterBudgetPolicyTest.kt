package com.aetherai.app

import com.aetherai.app.data.OpenRouterBudgetPolicy
import org.junit.Assert.*
import org.junit.Test

class OpenRouterBudgetPolicyTest {
    @Test fun zeroBudgetBlocksPaidEvenWithAuthorization() {
        assertTrue(OpenRouterBudgetPolicy.shouldBlockPaid(0.0, 0.0, false, true))
    }
    @Test fun freeOnlyAlwaysBlocksPaid() {
        assertTrue(OpenRouterBudgetPolicy.shouldBlockPaid(0.0, 10.0, true, true))
    }
    @Test fun missingAuthorizationBlocksPaid() {
        assertTrue(OpenRouterBudgetPolicy.shouldBlockPaid(0.0, 10.0, false, false))
    }
    @Test fun paidIsBlockedAtOrAboveBudget() {
        assertTrue(OpenRouterBudgetPolicy.shouldBlockPaid(10.0, 10.0, false, true))
        assertTrue(OpenRouterBudgetPolicy.shouldBlockPaid(12.0, 10.0, false, true))
    }
    @Test fun paidCanProceedBelowConfiguredBudget() {
        assertFalse(OpenRouterBudgetPolicy.shouldBlockPaid(4.5, 10.0, false, true))
    }
    @Test fun warningPercentUsesActualSpend() {
        assertEquals(75, OpenRouterBudgetPolicy.warningPercent(7.5, 10.0))
        assertEquals(0, OpenRouterBudgetPolicy.warningPercent(1.0, 0.0))
    }
}

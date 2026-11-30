package com.example

import com.example.data.model.FinancialCalculators
import com.example.data.model.defaultDemoPlans
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialCalculatorsTest {

    @Test
    fun defaultPlansMatchRequestedTiers() {
        val plans = defaultDemoPlans()
        assertEquals(4, plans.size)
        assertEquals(listOf(500L, 1000L, 5000L, 10000L), plans.map { it.minAmountInr })
        assertEquals(
            listOf("Starter Plan", "Weekly Plan", "Growth Plan", "Premium Plan"),
            plans.map { it.name }
        )
    }

    @Test
    fun monthlyReturnCompoundingAndSimpleWorkCorrectly() {
        val simple = FinancialCalculators.calculateMonthlyReturn(
            principalInr = 1000.0,
            monthlyRatePct = 10.0,
            months = 3,
            compoundMonthly = false
        )
        assertEquals(1300.0, simple.maturityValueInr, 0.01)
        assertEquals(300.0, simple.totalIllustrativeGainInr, 0.01)
        assertEquals(100.0, simple.illustrativeMonthlyReturnInr, 0.01)

        val compounded = FinancialCalculators.calculateMonthlyReturn(
            principalInr = 1000.0,
            monthlyRatePct = 10.0,
            months = 3,
            compoundMonthly = true
        )
        assertEquals(1331.0, compounded.maturityValueInr, 0.01)
        assertEquals(331.0, compounded.totalIllustrativeGainInr, 0.01)
    }

    @Test
    fun weeklyPlanAccumulatesContributionsAndGain() {
        val result = FinancialCalculators.calculateWeeklyPlan(
            weeklyAmountInr = 1000.0,
            weeklyRatePct = 2.0,
            weeks = 4
        )
        assertEquals(4000.0, result.totalContributedInr, 0.01)
        assertTrue(result.estimatedMaturityInr > 4000.0)
        assertEquals(4, result.schedule.size)
    }

    @Test
    fun profitAndLossHandlesProfitAndLossCases() {
        val profit = FinancialCalculators.calculateProfitLoss(
            buyPriceInr = 5000.0,
            sellPriceInr = 6000.0,
            units = 1.0,
            holdingMonths = 12,
            feePct = 0.0
        )
        assertTrue(profit.profitState)
        assertEquals(1000.0, profit.netProfitLossInr, 0.01)
        assertEquals(20.0, profit.roiPct, 0.01)

        val loss = FinancialCalculators.calculateProfitLoss(
            buyPriceInr = 5000.0,
            sellPriceInr = 4500.0,
            units = 1.0,
            holdingMonths = 6,
            feePct = 1.0
        )
        assertFalse(loss.profitState)
        assertTrue(loss.netProfitLossInr < 0.0)
    }
}

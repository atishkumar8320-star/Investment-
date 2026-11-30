package com.example.data.model

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToLong

data class MonthlyReturnScheduleRow(
    val month: Int,
    val openingBalanceInr: Double,
    val monthlyGainInr: Double,
    val closingBalanceInr: Double
)

data class MonthlyReturnResult(
    val principalInr: Double,
    val illustrativeMonthlyReturnInr: Double,
    val totalIllustrativeGainInr: Double,
    val maturityValueInr: Double,
    val effectiveReturnPct: Double,
    val schedule: List<MonthlyReturnScheduleRow>
)

data class WeeklyPlanScheduleRow(
    val week: Int,
    val totalContributedInr: Double,
    val illustrativeValueInr: Double,
    val illustrativeGainInr: Double
)

data class WeeklyPlanResult(
    val weeklyAmountInr: Double,
    val weeks: Int,
    val totalContributedInr: Double,
    val estimatedMaturityInr: Double,
    val estimatedGainInr: Double,
    val schedule: List<WeeklyPlanScheduleRow>
)

data class ProfitLossResult(
    val totalCostBasisInr: Double,
    val grossSaleValueInr: Double,
    val feeAmountInr: Double,
    val grossProfitLossInr: Double,
    val netProfitLossInr: Double,
    val roiPct: Double,
    val annualizedRoiPct: Double,
    val breakEvenValueInr: Double,
    val profitState: Boolean
)

object FinancialCalculators {

    private val indiaLocale = Locale("en", "IN")

    fun formatInr(amount: Double, includeDecimals: Boolean = false): String {
        val formatter = NumberFormat.getCurrencyInstance(indiaLocale)
        formatter.minimumFractionDigits = if (includeDecimals) 2 else 0
        formatter.maximumFractionDigits = if (includeDecimals) 2 else 0
        return formatter.format(amount)
    }

    fun formatInrCompact(amount: Double): String {
        return when {
            amount >= 10_000_000 -> String.format(indiaLocale, "₹%.2fCr", amount / 10_000_000.0)
            amount >= 100_000 -> String.format(indiaLocale, "₹%.2fL", amount / 100_000.0)
            else -> formatInr(amount)
        }
    }

    fun calculateMonthlyReturn(
        principalInr: Double,
        monthlyRatePct: Double,
        months: Int,
        compoundMonthly: Boolean
    ): MonthlyReturnResult {
        val safePrincipal = principalInr.coerceAtLeast(0.0)
        val safeMonths = months.coerceIn(1, 120)
        val rate = (monthlyRatePct.coerceAtLeast(0.0)) / 100.0

        val schedule = mutableListOf<MonthlyReturnScheduleRow>()
        var runningBalance = safePrincipal

        for (m in 1..safeMonths) {
            val gain = if (compoundMonthly) runningBalance * rate else safePrincipal * rate
            val closing = runningBalance + gain
            schedule.add(
                MonthlyReturnScheduleRow(
                    month = m,
                    openingBalanceInr = runningBalance,
                    monthlyGainInr = gain,
                    closingBalanceInr = closing
                )
            )
            runningBalance = closing
        }

        val totalGain = (runningBalance - safePrincipal).coerceAtLeast(0.0)
        val avgMonthlyReturn = totalGain / safeMonths.toDouble()
        val effectivePct = if (safePrincipal > 0.0) (totalGain / safePrincipal) * 100.0 else 0.0

        return MonthlyReturnResult(
            principalInr = safePrincipal,
            illustrativeMonthlyReturnInr = avgMonthlyReturn,
            totalIllustrativeGainInr = totalGain,
            maturityValueInr = runningBalance,
            effectiveReturnPct = effectivePct,
            schedule = schedule
        )
    }

    fun calculateWeeklyPlan(
        weeklyAmountInr: Double,
        weeklyRatePct: Double,
        weeks: Int
    ): WeeklyPlanResult {
        val safeWeekly = weeklyAmountInr.coerceAtLeast(0.0)
        val safeWeeks = weeks.coerceIn(1, 104)
        val rate = weeklyRatePct.coerceAtLeast(0.0) / 100.0

        val schedule = mutableListOf<WeeklyPlanScheduleRow>()
        var value = 0.0
        var contributed = 0.0

        for (w in 1..safeWeeks) {
            contributed += safeWeekly
            value = (value + safeWeekly) * (1.0 + rate)
            schedule.add(
                WeeklyPlanScheduleRow(
                    week = w,
                    totalContributedInr = contributed,
                    illustrativeValueInr = value,
                    illustrativeGainInr = (value - contributed).coerceAtLeast(0.0)
                )
            )
        }

        return WeeklyPlanResult(
            weeklyAmountInr = safeWeekly,
            weeks = safeWeeks,
            totalContributedInr = contributed,
            estimatedMaturityInr = value,
            estimatedGainInr = (value - contributed).coerceAtLeast(0.0),
            schedule = schedule
        )
    }

    fun calculateProfitLoss(
        buyPriceInr: Double,
        sellPriceInr: Double,
        units: Double,
        holdingMonths: Int,
        feePct: Double
    ): ProfitLossResult {
        val safeUnits = units.coerceAtLeast(1.0)
        val costBasis = buyPriceInr.coerceAtLeast(0.0) * safeUnits
        val grossSale = sellPriceInr.coerceAtLeast(0.0) * safeUnits
        val feeRate = feePct.coerceIn(0.0, 25.0) / 100.0
        val fees = grossSale * feeRate
        val grossPnl = grossSale - costBasis
        val netPnl = grossSale - fees - costBasis
        val roiPct = if (costBasis > 0.0) (netPnl / costBasis) * 100.0 else 0.0
        val safeMonths = holdingMonths.coerceIn(1, 120)
        val years = safeMonths / 12.0
        val annualized = if (costBasis > 0.0 && (costBasis + netPnl) > 0.0 && years > 0.0) {
            (((costBasis + netPnl) / costBasis).pow(1.0 / years) - 1.0) * 100.0
        } else {
            roiPct
        }
        val breakEven = if (1.0 - feeRate > 0.0) costBasis / (1.0 - feeRate) else costBasis

        return ProfitLossResult(
            totalCostBasisInr = costBasis,
            grossSaleValueInr = grossSale,
            feeAmountInr = fees,
            grossProfitLossInr = grossPnl,
            netProfitLossInr = netPnl,
            roiPct = roiPct,
            annualizedRoiPct = annualized,
            breakEvenValueInr = breakEven,
            profitState = netPnl >= 0.0
        )
    }

    fun roundTwoDecimals(value: Double): Double = (value * 100.0).roundToLong() / 100.0
}
